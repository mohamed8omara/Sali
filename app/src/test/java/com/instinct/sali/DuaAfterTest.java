package com.instinct.sali;
import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** The post-prayer du'a: which file plays, when, and what the alert says.
 *  1.10.3: with no gap set, the du'a starts the moment the adhan sound ends. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class DuaAfterTest {
  Context c(){return RuntimeEnvironment.getApplication();}
  @Test public void offByDefault(){assertEquals("off",Prefs.s(c(),"dua_after","off"));}
  @Test public void choiceIsStored(){Prefs.put(c(),"dua_after","long");assertEquals("long",Prefs.s(c(),"dua_after","off"));}
  long len(String n) throws Exception{
    int id=c().getResources().getIdentifier(n,"raw",c().getPackageName());
    if(id==0)return 0;
    java.io.InputStream in=c().getResources().openRawResource(id);
    long l=0;byte[] b=new byte[8192];int r;while((r=in.read(b))>0)l+=r;in.close();return l;
  }
  @Test public void bothFilesAreBundled() throws Exception{
    long sh=len("dua_short"),lo=len("dua_long");
    // The two recordings are not redistributed in the public repository; without them this test is skipped.
    org.junit.Assume.assumeTrue("the du'a recordings are not in this source tree",sh>0&&lo>0);
    assertTrue("short du'a missing or too small: "+sh,sh>40000);
    assertTrue("long du'a missing or too small: "+lo,lo>150000);
    assertTrue("long must be clearly longer than short",lo>sh*2);
  }
  @Test public void notificationNamesTheDuaWhenChosen(){
    Prefs.put(c(),"dua_after","short");
    String[] t=AlertService.content(c(),Scheduler.AFTER,0);
    assertTrue(t[0],t[0].contains("دعاء"));
    assertTrue(t[1],t[1].contains("الشعراوي"));
  }
  @Test public void notificationStaysDhikrWhenOff(){
    Prefs.put(c(),"dua_after","off");
    String[] t=AlertService.content(c(),Scheduler.AFTER,0);
    assertTrue(t[0],t[0].contains("أذكار"));
    assertFalse(t[1],t[1].contains("الشعراوي"));
  }
  @Test public void otherAlertsAreNotAffected(){
    Prefs.put(c(),"dua_after","long");
    String[] adhan=AlertService.content(c(),Scheduler.ADHAN,1);
    assertFalse(adhan[1],adhan[1].contains("الشعراوي"));
    String[] pre=AlertService.content(c(),Scheduler.PRE,1);
    assertFalse(pre[1],pre[1].contains("الشعراوي"));
  }
  @Test public void playbackNamesResolveToRawFiles(){
    org.junit.Assume.assumeTrue("the du'a recordings are not in this source tree",
      c().getResources().getIdentifier("dua_short","raw",c().getPackageName())!=0);
    for(String n:new String[]{"dua_short","dua_long"})
      assertTrue(n,c().getResources().getIdentifier(n,"raw",c().getPackageName())!=0);
  }
  // ---- 1.10.2: choosing a du'a used to play nothing, because the alert that plays it only existed when
  // the per-prayer «تنبيه أذكار بعد الصلاة» minutes were above 0, and those default to 0.
  static int afters(Context c,int idx){
    int n=0;
    for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Scheduler.AFTER&&e.idx==idx)n++;
    return n;
  }
  static boolean afterAt(Context c,int idx,long offsetMin){
    for(int d=-1;d<=2;d++){long[] t=Engine.day(c,d);
      for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Scheduler.AFTER&&e.idx==idx&&e.t==t[idx]+offsetMin*60000L)return true;}
    return false;
  }
  @Test public void theDefaultIsTheMomentTheAdhanEnds(){
    assertEquals(0,Scheduler.duaDelay(c(),0));
    Prefs.put(c(),"dua_after","short");
    for(int i:Scheduler.FIVE)assertTrue("prayer "+i,Scheduler.duaFollowsAdhan(c(),i));
  }
  @Test public void aDuaThatFollowsTheAdhanNeedsNoSeparateEvent(){
    Prefs.put(c(),"dua_after","short");
    for(int i:Scheduler.FIVE)assertEquals("prayer "+i+" plays inside the adhan alert",0,afters(c(),i));
  }
  @Test public void withoutAnAdhanSoundTheDuaStartsAtThePrayerTime(){
    Prefs.put(c(),"dua_after","short");
    Prefs.put(c(),"at_2",false); // no adhan alert for Dhuhr: nothing to follow
    assertFalse(Scheduler.duaFollowsAdhan(c(),2));
    assertTrue(afterAt(c(),2,0));
    assertTrue("one event per day in the window",afters(c(),2)>0);
  }
  @Test public void aSilentPrayerDoesNotChainTheDua(){
    Prefs.put(c(),"dua_after","short");
    Prefs.put(c(),"silent_3",true);
    assertFalse(Scheduler.duaFollowsAdhan(c(),3));
  }
  @Test public void aGapCanStillBeSetInMinutes(){
    Prefs.put(c(),"dua_after","long");Prefs.put(c(),"dua_delay_0",12);
    assertEquals(12,Scheduler.duaDelay(c(),0));
    assertFalse(Scheduler.duaFollowsAdhan(c(),0));
    assertTrue(afterAt(c(),0,12));
    assertFalse("not the default any more",afterAt(c(),0,0));
  }
  @Test public void aChosenDuaUsesItsOwnTimeNotTheDhikrMinutes(){
    Prefs.put(c(),"dua_after","short");Prefs.put(c(),"dua_delay",12);
    Prefs.put(c(),"af_0",25);
    assertTrue(afterAt(c(),0,12));
    assertFalse(afterAt(c(),0,25));
  }
  @Test public void noDuaAndNoMinutesStillMeansNoPostPrayerAlert(){
    Prefs.put(c(),"dua_after","off");
    for(int i:Scheduler.FIVE)assertEquals(0,afters(c(),i));
  }
  @Test public void dhikrAlertWithoutTheDuaStillWorksAsBefore(){
    Prefs.put(c(),"dua_after","off");Prefs.put(c(),"af_3",20);
    assertTrue(afterAt(c(),3,20));
    assertEquals(0,afters(c(),0));
  }
  @Test public void theDelayIsReadPerPrayer(){
    Prefs.put(c(),"dua_after","short");
    Prefs.put(c(),"dua_delay_4",9);
    assertEquals(9,Scheduler.duaDelay(c(),4));
    assertEquals(0,Scheduler.duaDelay(c(),0));
    assertTrue(afterAt(c(),4,9));
  }
  // ---- the du'a is chosen per prayer now; a prayer nobody touched keeps the global value
  @Test public void eachPrayerCanHaveItsOwnDua(){
    Prefs.put(c(),"dua_after","off");
    Prefs.put(c(),"dua_after_0","short");
    assertEquals("short",Scheduler.duaSel(c(),0));
    assertEquals("off",Scheduler.duaSel(c(),2));
    assertTrue(Scheduler.duaFollowsAdhan(c(),0));
    assertFalse(Scheduler.duaFollowsAdhan(c(),2));
    assertEquals(0,afters(c(),2));
  }
  @Test public void aPrayerLeftAloneFollowsTheGlobalChoice(){
    Prefs.put(c(),"dua_after","long");
    Prefs.put(c(),"dua_after_2","off");
    assertEquals("long",Scheduler.duaSel(c(),0));
    assertEquals("off",Scheduler.duaSel(c(),2));
    assertTrue(Scheduler.duaFollowsAdhan(c(),0));
    assertEquals(0,afters(c(),2));
  }
  @Test public void theNotificationUsesThatPrayersChoice(){
    Prefs.put(c(),"dua_after","off");Prefs.put(c(),"dua_after_4","short");
    assertTrue(AlertService.content(c(),Scheduler.AFTER,4)[0].contains("دعاء"));
    assertTrue(AlertService.content(c(),Scheduler.AFTER,2)[0].contains("أذكار"));
  }
  @Test public void theOldFiveMinuteDefaultBecomesZeroOnce(){
    Prefs.put(c(),"dua_delay_0",5);
    Scheduler.migrate(c());
    assertEquals("the du'a now starts as the adhan ends",0,Scheduler.duaDelay(c(),0));
    Prefs.put(c(),"dua_delay_0",5); // a deliberate five later on must stay five
    Scheduler.migrate(c());
    assertEquals(5,Scheduler.duaDelay(c(),0));
  }
}
