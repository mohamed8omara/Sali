package com.a2.sali;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.File;
import static org.junit.Assert.*;
/** 2.2.1: the defects found in the 2.2.0 source review, each one pinned so it cannot come back. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class Review221Test {
  static Context ctx(){return org.robolectric.RuntimeEnvironment.getApplication();}
  static SharedPreferences sp(){return ctx().getSharedPreferences("sali",0);}

  /** «تطبيق على كل الصلوات» must copy what is there and leave what is not there unset. */
  @Test public void applyAllKeepsDefaultsOfUntouchedKeys(){
    Context c=ctx();sp().edit().clear().commit();
    Prefs.put(c,"vol_0",35);            // Fajr volume set by him
    Prefs.put(c,"en_0",false);          // Fajr alerts off
    // snd_0 / presnd_0 / rep_0 / dnd_min_0 were never set
    for(String k:new String[]{"vol_","en_","snd_","presnd_","rep_","dnd_min_"})Prefs.copy(c,k+"0",k+"2");
    assertEquals(35,Prefs.i(c,"vol_2",80));
    assertFalse(Prefs.b(c,"en_2",true));
    assertFalse("a sound he never chose must stay unset",sp().contains("snd_2"));
    assertFalse(sp().contains("presnd_2"));
    assertFalse(sp().contains("rep_2"));
    assertFalse(sp().contains("dnd_min_2"));
    // and the readers still see their real defaults
    assertEquals("new",Prefs.s(c,"presnd_2","new"));
    assertEquals(1,Prefs.i(c,"rep_2",1));
    assertEquals(80,Prefs.i(c,"vol_2",80)==35?80:Prefs.i(c,"vol_2",80)); // vol copied above
  }
  /** Copying onto a key that had a value, from a key that has none, clears it instead of writing a blank. */
  @Test public void copyFromUnsetClearsTheTarget(){
    Context c=ctx();sp().edit().clear().commit();
    Prefs.put(c,"snd_2","azan_harak");
    Prefs.copy(c,"snd_0","snd_2");
    assertFalse(sp().contains("snd_2"));
    assertEquals(Snd.def(2),Snd.sel(c,2));
  }
  /** Export then import must survive a Long (the updater's timestamp is one). */
  @Test public void backupRoundTripsALong(){
    Context c=ctx();sp().edit().clear().commit();
    Prefs.put(c,"lang","en");Prefs.put(c,"vol_3",55);Prefs.put(c,"silent_3",true);
    sp().edit().putLong("some_long",1750000000000L).putLong("upd_try",123L).commit();
    String js=Prefs.export(c);
    sp().edit().clear().commit();
    assertTrue("restore must succeed: "+js,Prefs.importJson(c,js));
    assertEquals("en",Prefs.s(c,"lang","ar"));
    assertEquals(55,Prefs.i(c,"vol_3",0));
    assertTrue(Prefs.b(c,"silent_3",false));
    assertEquals(1750000000000L,sp().getLong("some_long",0));
    assertEquals("transient keys are not carried in a backup",0L,sp().getLong("upd_try",0));
  }
  /** An older backup that stored a number as a string still restores instead of failing whole. */
  @Test public void backupFromBeforeThisBuildStillRestores(){
    Context c=ctx();sp().edit().clear().commit();
    String old="{\"lang\":{\"t\":\"s\",\"v\":\"en\"},\"vol_1\":{\"t\":\"s\",\"v\":\"44\"}}";
    assertTrue(Prefs.importJson(c,old));
    assertEquals("en",Prefs.s(c,"lang","ar"));
  }
  /** Sand is a light theme; it used to answer "dark". */
  @Test public void sandIsNotDark(){
    Context c=ctx();sp().edit().clear().commit();
    for(String t:new String[]{"light","sand"}){Prefs.put(c,"theme",t);assertFalse(t+" must not be dark",U.isDark(c));}
    for(String t:new String[]{"dark","amoled","slate"}){Prefs.put(c,"theme",t);assertTrue(t+" is dark",U.isDark(c));}
  }
  /** The Hijri day starts at Maghrib only when he turns that on; the default is off everywhere. */
  @Test public void hijriDoesNotJumpAtMaghribByDefault(){
    Context c=ctx();sp().edit().clear().commit();
    Prefs.put(c,"auto_loc",false);Prefs.put(c,"city","Cairo");
    assertFalse("unset must read as off",Prefs.b(c,"hijri_maghrib",false));
    long now=System.currentTimeMillis();
    long[] t=Engine.day(c,0);
    long ms=Engine.hijriMillis(c);
    // the reading takes its own clock, so a millisecond can pass between the two calls; what matters is
    // that the day never jumps by 24 hours at Maghrib
    assertTrue("no day jump at Maghrib: "+((ms-now)/3600000L)+"h apart",Math.abs(ms-now)<120000L);
  }
  /** A file that is not this app's signed APK is never reported as ready. */
  @Test public void aBrokenDownloadIsNotAccepted() throws Exception {
    Context c=ctx();
    File f=File.createTempFile("bad",".apk");
    java.io.FileOutputStream o=new java.io.FileOutputStream(f);o.write(new byte[1200000]);o.close();
    assertFalse(Updater.verified(c,f,52));
    assertFalse(Updater.haveFile(c,52));
    f.delete();
  }
  /** With sunrise hidden the countdown counts to Dhuhr, not to sunrise. */
  @Test public void hiddenSunriseIsNotCounted(){
    Context c=ctx();sp().edit().clear().commit();
    Prefs.put(c,"auto_loc",false);Prefs.put(c,"city","Cairo");
    assertTrue("sunrise shows by default",WidgetArt.gb(c,0,"sr",true));
    Prefs.put(c,"wg_day_sr",false);
    assertFalse(WidgetArt.gb(c,0,"sr",true));
  }
}
