package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** AlertService.content() feeds both the foreground alert and AlarmReceiver's fallback notification. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class AlertContentTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
  }
  @Test public void everyPrayerAlertTypeHasTitleAndText(){
    int[] types={Scheduler.PRE,Scheduler.ADHAN,Scheduler.POST_ADHAN,Scheduler.AFTER};
    for(String lang:new String[]{"ar","en"}){
      c.getSharedPreferences("sali",0).edit().putString("lang",lang).commit();
      for(int type:types)for(int idx:Scheduler.FIVE){
        String[] tt=AlertService.content(c,type,idx);
        assertEquals(2,tt.length);
        assertTrue(lang+" type="+type+" idx="+idx,tt[0]!=null&&!tt[0].isEmpty()&&tt[1]!=null&&!tt[1].isEmpty());
      }
    }
  }
  @Test public void afterPrayerAlertIsNamedAsDhikr(){
    c.getSharedPreferences("sali",0).edit().putString("lang","ar").commit();
    String[] ar=AlertService.content(c,Scheduler.AFTER,2);
    assertTrue("arabic title names the dhikr: "+ar[0],ar[0].contains("أذكار"));
    assertTrue("arabic title keeps the prayer name: "+ar[0],ar[0].contains(Engine.name(c,2)));
    c.getSharedPreferences("sali",0).edit().putString("lang","en").commit();
    String[] en=AlertService.content(c,Scheduler.AFTER,2);
    assertTrue("english title names the dhikr: "+en[0],en[0].toLowerCase().contains("dhikr"));
  }
  @Test public void adhanTitleMentionsThePrayerName(){
    c.getSharedPreferences("sali",0).edit().putString("lang","en").commit();
    String[] tt=AlertService.content(c,Scheduler.ADHAN,2);
    assertTrue(tt[0].contains(Engine.name(c,2)));
  }
  @Test public void fallbackNotifyDoesNotThrowAndPostsNotification(){
    org.robolectric.Shadows.shadowOf((android.app.Application)c).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
    AlarmReceiver.fallbackNotify(c,Scheduler.ADHAN,1);
    android.app.NotificationManager nm=(android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    assertEquals(1,org.robolectric.Shadows.shadowOf(nm).size());
  }
}
