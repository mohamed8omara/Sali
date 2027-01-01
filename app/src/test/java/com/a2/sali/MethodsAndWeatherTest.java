package com.a2.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** 1.11.3: the six calculation methods that were missing, and the full weather reading behind the home field. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class MethodsAndWeatherTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
  }

  // ---- calculation methods
  @Test public void theSixMissingAuthoritiesAreInTheList(){
    assertEquals("six old methods plus six new ones",12,Engine.METHODS.length);
    assertEquals(Engine.METHODS.length,Engine.METHOD_AR.length);
    assertEquals(Engine.METHODS.length,Engine.METHOD_EN.length);
    for(String m:new String[]{"turkey","dubai","qatar","singapore","france","tehran"}){
      boolean found=false;for(String x:Engine.METHODS)if(x.equals(m))found=true;
      assertTrue("missing method "+m,found);
    }
    for(int i=0;i<Engine.METHODS.length;i++){
      assertTrue(Engine.METHOD_AR[i]!=null&&!Engine.METHOD_AR[i].isEmpty());
      assertTrue(Engine.METHOD_EN[i]!=null&&!Engine.METHOD_EN[i].isEmpty());
    }
  }
  @Test public void everyMethodProducesOrderedTimesInCairo(){
    for(String m:Engine.METHODS){
      long[] t=Engine.calc(2026,12,19,30.0444,31.2357,m,false);
      for(int i=1;i<6;i++)assertTrue(m+": time "+i+" must come after time "+(i-1),t[i]>t[i-1]);
    }
  }
  @Test public void theAnglesAreTheOnesEachAuthorityPublishes(){
    assertEquals(18.0,Engine.fajrAngle("turkey"),0.001);assertEquals(17.0,Engine.ishaAngle("turkey"),0.001);
    assertEquals(18.2,Engine.fajrAngle("dubai"),0.001);assertEquals(18.2,Engine.ishaAngle("dubai"),0.001);
    assertEquals(18.0,Engine.fajrAngle("qatar"),0.001);assertEquals(90,Engine.ishaMinutes("qatar"));
    assertEquals(20.0,Engine.fajrAngle("singapore"),0.001);assertEquals(18.0,Engine.ishaAngle("singapore"),0.001);
    assertEquals(12.0,Engine.fajrAngle("france"),0.001);assertEquals(12.0,Engine.ishaAngle("france"),0.001);
    assertEquals(17.7,Engine.fajrAngle("tehran"),0.001);assertEquals(14.0,Engine.ishaAngle("tehran"),0.001);
    assertEquals(4.5,Engine.maghribAngle("tehran"),0.001);
  }
  @Test public void qatarPutsIshaNinetyMinutesAfterMaghrib(){
    long[] t=Engine.calc(2026,12,19,25.2854,51.5310,"qatar",false);
    assertEquals("Isha is 90 minutes after Maghrib",90,(t[5]-t[4])/60000);
  }
  @Test public void tehranTakesMaghribFromItsAngleNotFromSunset(){
    long[] teh=Engine.calc(2026,12,19,35.6892,51.3890,"tehran",false);
    long[] eg =Engine.calc(2026,12,19,35.6892,51.3890,"egypt",false); // index 4 here is sunset
    assertTrue("Maghrib at 4.5 degrees comes after sunset",teh[4]>eg[4]);
    assertTrue(teh[5]>teh[4]);
  }
  @Test public void theNewMethodsAreSelectableFromSettings(){
    Prefs.put(c,"method","qatar");
    long[] t=Engine.day(c,0);
    assertEquals(6,t.length);
    assertEquals("the chosen method is the one used","qatar",Prefs.s(c,"method","egypt"));
  }

  // ---- weather
  @Test public void aReadingCarriesTheConditionAndTodaysOutlook(){
    String js="{\"current\":{\"temperature_2m\":24.4,\"weather_code\":2},"
      +"\"daily\":{\"weather_code\":[3],\"temperature_2m_max\":[27.1],\"temperature_2m_min\":[15.2]}}";
    Weather.Reading r=Weather.read(js);
    assertNotNull(r);
    assertEquals(24.4,r.now,0.001);
    assertEquals(2,r.code);
    assertEquals(27.1,r.hi,0.001);
    assertEquals(15.2,r.lo,0.001);
    assertEquals("the old single-temperature parser still works",24.4,Weather.parse(js),0.001);
    assertNull("an answer with no current reading is not usable",Weather.read("{}"));
    assertNull("junk is not usable",Weather.read("not json"));
  }
  @Test public void theConditionReadsInTheAppLanguage(){
    Prefs.put(c,"lang","ar");
    assertEquals("صافي",Weather.label(c,0));
    assertEquals("غائم جزئيًا",Weather.label(c,2));
    assertEquals("مطر",Weather.label(c,63));
    assertEquals("ثلج",Weather.label(c,71));
    assertEquals("عاصفة رعدية",Weather.label(c,95));
    Prefs.put(c,"lang","en");
    assertEquals("Clear",Weather.label(c,0));
    assertEquals("Partly cloudy",Weather.label(c,2));
    assertEquals("Rain",Weather.label(c,63));
    assertEquals("Snow",Weather.label(c,71));
    assertEquals("Thunderstorm",Weather.label(c,95));
  }
  @Test public void everyConditionHasAGlyph(){
    assertEquals(Icons.WX_SUN,Weather.icon(0));
    assertEquals(Icons.WX_PARTLY,Weather.icon(2));
    assertEquals(Icons.WX_CLOUD,Weather.icon(3));
    assertEquals(Icons.WX_FOG,Weather.icon(45));
    assertEquals(Icons.WX_RAIN,Weather.icon(61));
    assertEquals(Icons.WX_SNOW,Weather.icon(75));
    assertEquals(Icons.WX_STORM,Weather.icon(96));
  }
  @Test public void theHomeFieldShowsTheConditionTheTemperatureAndTheOutlook(){
    Prefs.put(c,"lang","ar");Prefs.put(c,"num","ar");
    assertNull("no reading yet, so the field stays hidden",Weather.desc(c));
    store(24.4,2,27.1,15.2,System.currentTimeMillis());
    assertEquals("غائم جزئيًا",Weather.desc(c));
    assertEquals("٢٤°",Weather.text(c));
    String hl=Weather.highLow(c);
    assertNotNull(hl);
    assertTrue(hl,hl.contains("٢٧°"));
    assertTrue(hl,hl.contains("١٥°"));
  }
  @Test public void theConditionNamesTheCityItIsHappeningIn(){
    Prefs.put(c,"lang","ar");Prefs.put(c,"num","ar");
    Prefs.put(c,"city","طنطا");
    store(24.4,0,27.1,15.2,System.currentTimeMillis());
    assertEquals("صافي في طنطا",Weather.sentence(c));
    // the city setting moves the sentence with it, the same way it moves the header
    Prefs.put(c,"city","الإسكندرية");
    assertEquals("صافي في الإسكندرية",Weather.sentence(c));
    Prefs.put(c,"lang","en");Prefs.put(c,"num","en");
    assertEquals("Clear in الإسكندرية",Weather.sentence(c));
  }
  @Test public void withNoReadingThereIsNoSentence(){
    Prefs.put(c,"city","طنطا");
    assertNull(Weather.sentence(c));
  }
  @Test public void fahrenheitFollowsTheUnitSetting(){
    Prefs.put(c,"lang","en");Prefs.put(c,"num","en");Prefs.put(c,"w_unit","f");
    store(25,0,30,10,System.currentTimeMillis());
    assertEquals("77°F",Weather.text(c));
    assertTrue(Weather.highLow(c).contains("86°F"));
  }
  @Test public void anOldReadingIsNeverShown(){
    store(24.4,2,27.1,15.2,System.currentTimeMillis()-4*3600000L);
    assertNull(Weather.text(c));
    assertNull(Weather.desc(c));
    assertNull(Weather.highLow(c));
    assertEquals(-1,Weather.code(c));
  }
  @Test public void theOngoingNotificationKeepsThePlainTemperature(){
    Prefs.put(c,"lang","ar");Prefs.put(c,"num","en");
    store(24.4,2,27.1,15.2,System.currentTimeMillis());
    assertEquals("24°",Weather.text(c));
  }
  void store(double now,int code,double hi,double lo,long when){
    android.content.SharedPreferences.Editor e=Prefs.sp(c).edit();
    e.putLong("wx_c",Double.doubleToLongBits(now));
    e.putInt("wx_code",code);
    e.putLong("wx_max",Double.doubleToLongBits(hi));
    e.putLong("wx_min",Double.doubleToLongBits(lo));
    e.putLong("wx_time",when);
    e.commit();
  }
}
