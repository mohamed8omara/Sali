package com.a2.sali;
import android.app.AlarmManager;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;
import java.util.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class SchedulerTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
  }
  @Test public void eventsAreSortedAndCoverFiveAdhansPerDay(){
    List<Scheduler.Ev> l=Scheduler.events(c);
    for(int i=1;i<l.size();i++)assertTrue(l.get(i).t>=l.get(i-1).t);
    int adhan=0;for(Scheduler.Ev e:l)if(e.type==Scheduler.ADHAN)adhan++;
    assertEquals(4*5,adhan); // days -1..+2, five prayers
  }
  @Test public void disabledPrayerHasNoAlerts(){
    c.getSharedPreferences("sali",0).edit().putBoolean("en_3",false).commit();
    for(Scheduler.Ev e:Scheduler.events(c))if(e.idx==3)assertEquals(Scheduler.REFRESH,e.type);
  }
  @Test public void preAlertComesBeforeAdhanByConfiguredMinutes(){
    c.getSharedPreferences("sali",0).edit().putInt("pre_0",25).commit();
    long pre=-1,ad=-1;long[] t=Engine.day(c,0);
    for(Scheduler.Ev e:Scheduler.events(c)){if(e.idx==0&&e.type==Scheduler.PRE&&e.t==t[0]-25*60000L)pre=e.t;if(e.idx==0&&e.type==Scheduler.ADHAN&&e.t==t[0])ad=e.t;}
    assertTrue(pre>0&&ad>0);assertEquals(25*60000L,ad-pre);
  }
  @Test public void dndEndFollowsDndStart(){
    c.getSharedPreferences("sali",0).edit().putBoolean("dnd_on_2",true).putInt("dnd_min",30).commit();
    long[] t=Engine.day(c,0);boolean found=false;
    for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Scheduler.DND_END&&e.idx==2&&e.t==t[2]+30*60000L)found=true;
    assertTrue(found);
  }
  @Test public void dstOffsetShiftsEvents(){
    long[] a=Engine.day(c,0);
    c.getSharedPreferences("sali",0).edit().putInt("dst",1).commit();
    long[] b=Engine.day(c,0);
    for(int i=0;i<6;i++)assertEquals(3600000L,b[i]-a[i]);
  }
  @Test public void midnightCrossingDayKeepsOrder(){ // Isha may land after local midnight at far-east longitudes; day() must still be ordered
    c.getSharedPreferences("sali",0).edit().putString("lat","35.0").putString("lng","139.7").putString("tz","Asia/Tokyo").commit();
    long[] t=Engine.day(c,0);for(int i=1;i<6;i++)assertTrue(t[i]>t[i-1]);
  }
  @Test public void scheduleNextSetsOneAlarmAtNextEvent(){
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    Scheduler.scheduleNext(c);
    ShadowAlarmManager.ScheduledAlarm a=Shadows.shadowOf(am).getNextScheduledAlarm();
    assertNotNull(a);
    // one clock read for the expectation: the scheduler takes its own, so a boundary crossed between the
    // two would compare different instants. The alarm must be the earliest event still ahead.
    long now=System.currentTimeMillis(),first=-1;
    for(Scheduler.Ev e:Scheduler.events(c))if(e.t>now+5000){first=e.t;break;}
    assertTrue("an alarm is set ahead of now",a.triggerAtTime>now);
    assertTrue("the alarm is the next event, within a few seconds: "+first+" vs "+a.triggerAtTime,
      first<0||Math.abs(first-a.triggerAtTime)<=5000L);
  }
  @Test public void scheduleNextStillSchedulesWithoutExactAlarmPermission(){
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    Shadows.shadowOf(am).setCanScheduleExactAlarms(false);
    assertFalse(Scheduler.exactOk(c));
    Scheduler.scheduleNext(c);
    assertNotNull(Shadows.shadowOf(am).getNextScheduledAlarm());
  }
  @Test public void refreshNeverPrecedesAdhanAtSameInstant(){ // regression: REFRESH used to sort first and swallow the adhan slot
    List<Scheduler.Ev> l=Scheduler.events(c);
    int ties=0;
    for(int i=1;i<l.size();i++)if(l.get(i).t==l.get(i-1).t){
      assertFalse("REFRESH before real event at "+l.get(i).t,l.get(i-1).type==Scheduler.REFRESH&&l.get(i).type!=Scheduler.REFRESH);
      ties++;
    }
    assertTrue("expected adhan/refresh ties",ties>=5);
  }
  @Test public void nextEventAtAPrayerInstantIsTheAdhanNotRefresh(){
    long[] t=Engine.day(c,1);
    for(int k:Scheduler.FIVE){
      Scheduler.Ev first=null;
      for(Scheduler.Ev e:Scheduler.events(c))if(e.t>=t[k]-1&&e.t<=t[k]+1){first=e;break;}
      assertNotNull(first);assertEquals(Scheduler.ADHAN,first.type);assertEquals(k,first.idx);
    }
  }
  @Test public void adhanAlarmStartsForegroundServiceAndAfterwardsNextAlarmIsSet(){
    c.getSharedPreferences("sali",0).edit().putBoolean("silent_1",true).commit();
    long now=System.currentTimeMillis();
    android.content.Intent in=new android.content.Intent(c,AlarmReceiver.class).putExtra("type",Scheduler.ADHAN).putExtra("idx",2).putExtra("t",now);
    new AlarmReceiver().onReceive(c,in);
    android.content.Intent started=Shadows.shadowOf((android.app.Application)c).getNextStartedService();
    assertNotNull(started);assertEquals(AlertService.class.getName(),started.getComponent().getClassName());
    assertEquals(Scheduler.ADHAN,started.getIntExtra("type",-1));assertEquals(2,started.getIntExtra("idx",-1));
    assertNotNull(Shadows.shadowOf((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).getNextScheduledAlarm());
  }
  @Test public void alertServiceGoesForegroundWithStopActionAndStopsOnRequest(){
    c.getSharedPreferences("sali",0).edit().putBoolean("silent_2",true).commit();
    org.robolectric.android.controller.ServiceController<AlertService> sc=Robolectric.buildService(AlertService.class,new android.content.Intent(c,AlertService.class).putExtra("type",Scheduler.ADHAN).putExtra("idx",2));
    AlertService svc=sc.create().startCommand(0,1).get();
    org.robolectric.shadows.ShadowService ss=Shadows.shadowOf(svc);
    assertNotNull(ss.getLastForegroundNotification());
    android.app.Notification n=ss.getLastForegroundNotification();
    assertNotNull(n);assertNotNull(n.actions);assertEquals(1,n.actions.length);
    svc.onStartCommand(new android.content.Intent(c,AlertService.class).setAction("stop"),0,2);
    assertTrue(ss.isStoppedBySelf());
  }
  @Test @Config(sdk=29) public void alertServiceForegroundOnApi29(){
    c.getSharedPreferences("sali",0).edit().putBoolean("silent_2",true).commit();
    AlertService svc=Robolectric.buildService(AlertService.class,new android.content.Intent(c,AlertService.class).putExtra("type",Scheduler.PRE).putExtra("idx",2)).create().startCommand(0,1).get();
    assertNotNull(Shadows.shadowOf(svc).getLastForegroundNotification());
  }
  @Test public void refreshAlarmAtPrayerInstantStillDispatchesAdhan(){ // regression for the REFRESH/ADHAN timestamp collision
    c.getSharedPreferences("sali",0).edit().putBoolean("silent_2",true).commit();
    long now=System.currentTimeMillis();
    int delta=(int)((now-Engine.day(c,0)[2])/60000L)-1; // shift dhuhr to one minute ago via the manual offset
    c.getSharedPreferences("sali",0).edit().putInt("off_2",delta).commit();
    long t=Engine.day(c,0)[2];
    assertTrue(now-t>0&&now-t<5*60000L);
    android.content.Intent in=new android.content.Intent(c,AlarmReceiver.class).putExtra("type",Scheduler.REFRESH).putExtra("idx",2).putExtra("t",t);
    new AlarmReceiver().onReceive(c,in);
    android.content.Intent started=Shadows.shadowOf((android.app.Application)c).getNextStartedService();
    assertNotNull("adhan was not dispatched",started);
    assertEquals(Scheduler.ADHAN,started.getIntExtra("type",-1));assertEquals(2,started.getIntExtra("idx",-1));
  }
}
