package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.util.*;
import static org.junit.Assert.*;
/** 1.10.0: the Hijri date comes from Egypt's Dar al-Ifta API, is cached per Gregorian day, and falls
 *  back to the local Umm al-Qura calculation when there is no connection. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class HijriApiTest {
  static final String REAL="{\"model\":{\"days\":29,\"months\":6,\"years\":1448,\"day30\":0,\"CurrentDate\":\"2026-12-09T00:00:00.017\",\"ID\":6,\"MonthName\":\"جُمادى الآخرة\",\"MonthNo\":6,\"LangID\":1},\"metas\":{\"result\":\"success\",\"message\":\"Returned Successfuly\"},\"errors\":{}}";

  Context app(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").putString("lang","ar").commit();
    return c;
  }
  void cache(Context c,String greg,int d,int m,int y,int len){
    Prefs.sp(c).edit().putString("hj_g",greg).putInt("hj_d",d).putInt("hj_m",m).putInt("hj_y",y)
      .putInt("hj_len",len).putInt("hj_ok",1).commit();
  }

  @Test public void parsesTheOfficialResponse(){
    int[] v=HijriApi.parse(REAL);
    assertNotNull(v);
    assertEquals(29,v[0]);assertEquals(6,v[1]);assertEquals(1448,v[2]);
    assertEquals("2026-12-09",HijriApi.gregKey(REAL));
  }
  @Test public void rejectsUnusableAnswers(){
    assertNull(HijriApi.parse("not json"));
    assertNull(HijriApi.parse("{\"model\":{\"days\":0,\"MonthNo\":6,\"years\":1448}}"));
    assertNull(HijriApi.parse("{\"model\":{\"days\":29,\"MonthNo\":13,\"years\":1448}}"));
    assertNull(HijriApi.parse("{\"model\":{\"days\":29,\"MonthNo\":6,\"years\":1448},\"metas\":{\"result\":\"error\"}}"));
    assertNull(HijriApi.parse("{\"errors\":{}}"));
  }
  @Test public void monthLengthComesFromDay30(){
    assertEquals(29,HijriApi.parse(REAL)[3]);
    String thirty=REAL.replace("\"day30\":0","\"day30\":1");
    assertEquals(30,HijriApi.parse(thirty)[3]);
  }
  @Test public void cacheIsUsedOnlyForItsOwnGregorianDay(){
    Context c=app();
    cache(c,"2026-12-09",29,6,1448,0);
    assertNotNull(HijriApi.cachedFor(c,"2026-12-09"));
    assertNull(HijriApi.cachedFor(c,"2026-12-10"));
    Prefs.put(c,"hj_api",false);
    assertNull("switch off means local calculation",HijriApi.cachedFor(c,"2026-12-09"));
  }
  @Test public void todayShowsTheOfficialDate(){
    Context c=app();
    String today=HijriApi.dayKey(c,System.currentTimeMillis());
    cache(c,today,29,6,1448,29);
    Prefs.put(c,"hijri_maghrib",false);
    Prefs.put(c,"lang","en");
    int[] v=Engine.hjYMD(c);
    assertEquals(29,v[0]);assertEquals(6,v[1]);assertEquals(1448,v[2]);
    String s=Engine.hijri(c);
    assertTrue(s.contains("Jumada II"));
    assertTrue(s.contains("1448"));
    String[] p=Engine.hijriParts(c);
    assertEquals("29",p[0]);assertEquals("Jumada II",p[1]);
  }
  @Test public void stepsToTheNextDayAfterMaghrib(){
    int[] n=HijriApi.next(new int[]{28,6,1448,30},RuntimeEnvironment.getApplication());
    assertEquals(29,n[0]);assertEquals(6,n[1]);
    n=HijriApi.next(new int[]{29,6,1448,29},RuntimeEnvironment.getApplication());
    assertEquals(1,n[0]);assertEquals(7,n[1]);assertEquals(1448,n[2]);
    n=HijriApi.next(new int[]{30,6,1448,30},RuntimeEnvironment.getApplication());
    assertEquals(1,n[0]);assertEquals(7,n[1]);
    n=HijriApi.next(new int[]{29,12,1448,29},RuntimeEnvironment.getApplication());
    assertEquals(1,n[0]);assertEquals(1,n[1]);assertEquals(1449,n[2]);
  }
  @Test public void withoutAnAnswerTheLocalCalculationStillWorks(){
    Context c=app();
    Prefs.put(c,"hj_api",false);
    int[] v=Engine.hjYMD(c);
    assertNotNull(v);
    assertTrue("plausible Hijri year, got "+v[2],v[2]>=1447&&v[2]<=1449);
    assertTrue(v[0]>=1&&v[0]<=30);
    assertTrue(v[1]>=1&&v[1]<=12);
    assertTrue(Engine.hijri(c).length()>0);
    assertNull("no official value is claimed",HijriApi.effective(c));
  }
  @Test public void aStaleCacheIsNotShownAsToday(){
    Context c=app();
    Prefs.put(c,"hijri_maghrib",false);
    cache(c,"2020-01-01",5,5,1441,0);
    int[] v=Engine.hjYMD(c);
    assertTrue("must not show the old official date",!(v[0]==5&&v[1]==5&&v[2]==1441));
  }
}
