package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** 1.10.6: stopping the adhan stops that prayer's du'a with it. A du'a queued at a gap must not start
 *  playing after he has already silenced the adhan, and the next prayer is unaffected. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class DuaStopTest {
  Context c(){Context x=RuntimeEnvironment.getApplication();
    x.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("tz","Africa/Cairo").commit();
    return x;}
  static int aftersAt(Context c,long t){
    int n=0;for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Scheduler.AFTER&&e.t==t)n++;return n;
  }
  static int afters(Context c,int idx){
    int n=0;for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Scheduler.AFTER&&e.idx==idx)n++;return n;
  }
  @Test public void theGapDuaIsScheduledFirst(){
    Context c=c();
    Prefs.put(c,"dua_after_0","short");Prefs.put(c,"dua_delay_0",10);
    long due=Engine.day(c,0)[0]+10*60000L;
    assertEquals(1,aftersAt(c,due));
  }
  @Test public void stoppingTheAdhanDropsTheGapDua(){
    Context c=c();
    Prefs.put(c,"dua_after_0","short");Prefs.put(c,"dua_delay_0",10);
    long due=Engine.day(c,0)[0]+10*60000L;
    Scheduler.skipDua(c,0,due);
    assertEquals("the cancelled du'a must not be scheduled",0,aftersAt(c,due));
  }
  @Test public void onlyThatPrayersDuaGoes(){
    Context c=c();
    Prefs.put(c,"dua_after_0","short");Prefs.put(c,"dua_delay_0",10);
    Prefs.put(c,"dua_after_4","long");Prefs.put(c,"dua_delay_4",6);
    Scheduler.skipDua(c,0,Engine.day(c,0)[0]+10*60000L);
    assertEquals(0,aftersAt(c,Engine.day(c,0)[0]+10*60000L));
    assertEquals("Maghrib's du'a stays",1,aftersAt(c,Engine.day(c,0)[4]+6*60000L));
  }
  @Test public void tomorrowsAdhanIsNotAffected(){
    Context c=c();
    Prefs.put(c,"dua_after_0","short");Prefs.put(c,"dua_delay_0",10);
    Scheduler.skipDua(c,0,Engine.day(c,0)[0]+10*60000L);
    assertEquals("a fresh adhan tomorrow resets everything",1,aftersAt(c,Engine.day(c,1)[0]+10*60000L));
  }
  @Test public void theStopCarriesTheInstantTheDuaIsDue(){
    Context c=c();
    Prefs.put(c,"dua_after_2","long");Prefs.put(c,"dua_delay_2",7);
    long adhan=Engine.day(c,0)[2];
    assertEquals(adhan+7*60000L,AlertService.duaAtFor(c,2,adhan));
  }
  @Test public void withNoDuaChosenThereIsNothingToCancel(){
    Context c=c();
    Prefs.put(c,"dua_after_2","off");Prefs.put(c,"dua_delay_2",7);
    assertEquals(-1,AlertService.duaAtFor(c,2,Engine.day(c,0)[2]));
  }
  @Test public void aDuaThatFollowsTheAdhanNeedsNoSeparateCancel(){
    Context c=c();
    Prefs.put(c,"dua_after_3","short");Prefs.put(c,"dua_delay_3",0);
    // no gap: the du'a plays inside the adhan's own alert, so stopping that alert already stops it
    assertEquals(0,aftersAt(c,Engine.day(c,0)[3]+0));
  }
}
