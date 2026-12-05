package com.instinct.sali;
import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** The post-prayer du'a: which file plays, when, and what the alert says. */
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
}
