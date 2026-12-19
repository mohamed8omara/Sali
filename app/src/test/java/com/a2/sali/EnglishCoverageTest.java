package com.a2.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** 1.11.3: the two places that stayed Arabic in an English interface — the hadith line in the adhan
 *  notification, and the muezzin names and their places on the download page. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class EnglishCoverageTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
  }

  @Test public void theHadithLineFollowsTheAppLanguage(){
    Prefs.put(c,"lang","ar");
    assertTrue(Hadith.line(c,0).contains("الصُّبحِ"));
    Prefs.put(c,"lang","en");
    assertTrue("english alert, english line",Hadith.line(c,0).startsWith("Whoever prays the dawn prayer"));
    for(int idx:Scheduler.FIVE){
      String line=Hadith.line(c,idx);
      assertTrue("prayer "+idx+" has an english line",line!=null&&!line.isEmpty());
      for(char ch:line.toCharArray())assertFalse("no arabic left in the english line: "+line,ch>=0x0600&&ch<=0x06FF);
    }
    assertEquals("sunrise has no alert, so no line in either language",0,Hadith.line(c,1).length());
  }
  @Test public void theArabicLineIsUnchanged(){
    Prefs.put(c,"lang","ar");
    assertEquals("مَن صلَّى العِشاءَ في جماعةٍ فكأنَّما قامَ نِصفَ الليل",Hadith.line(c,5));
  }
  @Test public void everyDownloadableSoundHasAnEnglishNameAndPlace(){
    for(AdhanDL.Sound s:AdhanDL.ALL){
      assertTrue("no english name for "+s.id,s.nameEn!=null&&!s.nameEn.trim().isEmpty());
      assertTrue("no english place for "+s.id,s.placeEn!=null&&!s.placeEn.trim().isEmpty());
      for(char ch:s.nameEn.toCharArray())assertFalse("english name is still arabic: "+s.nameEn,ch>=0x0600&&ch<=0x06FF);
      for(char ch:s.placeEn.toCharArray())assertFalse("english place is still arabic: "+s.placeEn,ch>=0x0600&&ch<=0x06FF);
    }
  }
  @Test public void theDownloadPagePicksTheLanguageItIsSetTo(){
    AdhanDL.Sound q=AdhanDL.byId("400861");
    Prefs.put(c,"lang","en");
    assertEquals("Nasser Al-Qatami",AdhanDL.name(c,q));
    assertEquals("Saudi Arabia",AdhanDL.place(c,q));
    assertEquals("the prayer picker label follows too","Nasser Al-Qatami · Saudi Arabia",Snd.label(c,Snd.DL+"400861"));
    Prefs.put(c,"lang","ar");
    assertEquals("ناصر القطامي",AdhanDL.name(c,q));
    assertEquals("السعودية",AdhanDL.place(c,q));
  }
}
