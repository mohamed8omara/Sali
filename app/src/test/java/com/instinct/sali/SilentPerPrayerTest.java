package com.instinct.sali;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.util.*;
import static org.junit.Assert.*;
/** 1.10.2: every prayer has one page of its own holding that prayer's alerts, sounds, silent mode and du'a.
 *  A prayer nobody touched follows the old global values, so an existing install behaves exactly as before. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class SilentPerPrayerTest {
  static void collect(View v,List<String> out){
    if(v instanceof TextView){CharSequence t=((TextView)v).getText();if(t!=null)out.add(t.toString());}
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collect(g.getChildAt(i),out);}
  }
  static List<String> texts(View v){List<String> o=new ArrayList<>();collect(v,o);return o;}
  Context app(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("tz","Africa/Cairo").commit();
    return c;
  }
  @Test public void aPrayerNobodyTouchedFollowsTheOldGlobalValues(){
    Context c=app();
    Prefs.put(c,"dnd_min",35);Prefs.put(c,"dnd_calls",false);
    assertEquals(35,Dnd.mins(c,0));
    assertFalse(Dnd.calls(c,0));
    assertEquals(NotificationManager.INTERRUPTION_FILTER_ALARMS,Dnd.filter(c,0));
  }
  @Test public void eachPrayerKeepsItsOwnDurationAndCallsChoice(){
    Context c=app();
    Prefs.put(c,"dnd_min",35);
    Prefs.put(c,"dnd_min_0",10);Prefs.put(c,"dnd_calls_0",true);
    Prefs.put(c,"dnd_min_4",7);Prefs.put(c,"dnd_calls_4",false);
    assertEquals("Fajr",10,Dnd.mins(c,0));
    assertEquals("Maghrib",7,Dnd.mins(c,4));
    assertEquals("Dhuhr keeps the fallback",35,Dnd.mins(c,2));
    assertEquals("Asr keeps the fallback",35,Dnd.mins(c,3));
    assertTrue(Dnd.calls(c,0));
    assertFalse(Dnd.calls(c,4));
    assertEquals(NotificationManager.INTERRUPTION_FILTER_PRIORITY,Dnd.filter(c,0));
    assertEquals(NotificationManager.INTERRUPTION_FILTER_ALARMS,Dnd.filter(c,4));
  }
  @Test public void theSilentEndUsesThatPrayersOwnMinutes(){
    Context c=app();
    Prefs.put(c,"dnd_on_0",true);Prefs.put(c,"dnd_min_0",10);
    Prefs.put(c,"dnd_on_2",true);Prefs.put(c,"dnd_min_2",45);
    List<Scheduler.Ev> ev=Scheduler.events(c);
    int seenFajr=0,seenDhuhr=0;
    for(Scheduler.Ev e:ev){
      if(e.type!=Scheduler.DND_END)continue;
      for(int d=-1;d<=2;d++){
        long[] t=Engine.day(c,d);
        if(e.idx==0&&e.t==t[0]+10*60000L)seenFajr++;
        if(e.idx==2&&e.t==t[2]+45*60000L)seenDhuhr++;
      }
    }
    assertTrue("Fajr silent ends after its own 10 minutes",seenFajr>0);
    assertTrue("Dhuhr silent ends after its own 45 minutes",seenDhuhr>0);
  }
  Activity open(int page,int prayer){
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false).putString("lang","ar").putString("tz","Africa/Cairo").commit();
    Prefs.put(c,"dnd_on_0",true);
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    SettingsView.page=page;SettingsView.prayerPage=prayer;((MainActivity)a).showTab(2);
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    return a;
  }
  @Test public void thePrayerPageHoldsEverythingThatBelongsToThatPrayer(){
    List<String> p=texts(open(1,0).getWindow().getDecorView());
    assertTrue("alerts",p.contains("تنبيه وقت الأذان"));
    assertTrue("before-prayer choice",p.contains("تنبيه قبل الصلاة"));
    assertFalse("the custom minutes row moved into the sheet",p.contains("تنبيه قبل بمدة مخصصة"));
    assertTrue("its own sound",p.contains("صوت الأذان"));
    assertTrue("before-prayer sound",p.contains("صوت التنبيه قبل الصلاة"));
    assertTrue("silent switch",p.contains("تفعيل الصامت وقت هذه الصلاة"));
    assertTrue("silent duration",p.contains("مدة الصامت"));
    assertTrue("allow calls",p.contains("السماح بالمكالمات أثناء الصامت"));
    assertTrue("du'a choice",p.contains("الدعاء بعد الأذان"));
    assertTrue("du'a rows",p.contains("دعاء قصير · ١٩ ثانية"));
    assertTrue("dhikr alert",p.contains("تنبيه أذكار بعد الصلاة (0 = بدون)"));
  }
  @Test public void thePhonePageKeepsOnlyAppWideThings(){
    List<String> p=texts(open(6,-1).getWindow().getDecorView());
    assertFalse("the global duration moved into the prayer pages",p.contains("مدة الصامت وقت الصلاة"));
    assertFalse("the global calls switch moved too",p.contains("السماح بالمكالمات أثناء الصامت"));
    assertFalse("the five silent toggles moved too",p.contains("وضع صامت وقت الفجر"));
    assertTrue("the Do Not Disturb permission row stays",p.contains("صلاحية وضع عدم الإزعاج"));
    assertTrue("background work stays",p.contains("العمل في الخلفية (البطارية)"));
    assertTrue("exact alarms stay",p.contains("صلاحية المنبهات الدقيقة"));
  }
  @Test public void theAlertsPageListsTheFivePrayersAndTheGeneralCard(){
    List<String> p=texts(open(1,-1).getWindow().getDecorView());
    for(int i:Scheduler.FIVE)assertTrue(Engine.name(RuntimeEnvironment.getApplication(),i),p.contains(Engine.name(RuntimeEnvironment.getApplication(),i)));
    assertTrue("general card",p.contains("إعدادات عامة"));
    assertTrue("test-alert row",p.contains("تجربة تنبيه الآن"));
    assertFalse("the du'a is not global any more",p.contains("الدعاء بعد الأذان"));
  }
  /** renders the pages so they can be looked at, not just asserted */
  @Test public void rendersTheSettingsPages() throws Exception{
    new java.io.File("/tmp/shots").mkdirs();
    shot(open(-1,-1),"set_root");
    Activity sand=open(-1,-1);Prefs.put(RuntimeEnvironment.getApplication(),"theme","sand");((MainActivity)sand).showTab(2);
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();shot(sand,"set_root_sand");
    Activity slate=open(-1,-1);Prefs.put(RuntimeEnvironment.getApplication(),"theme","slate");((MainActivity)slate).showTab(2);
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();shot(slate,"set_root_slate");
    shot(open(1,-1),"set_alerts");
    shot(open(1,0),"set_fajr");
    Activity dua=open(1,0);
    Prefs.put(RuntimeEnvironment.getApplication(),"dua_after_0","short");
    ((MainActivity)dua).showTab(2);
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    shot(dua,"set_fajr_dua");
    shot(open(1,4),"set_maghrib");
    shot(open(6,-1),"set_phone");
  }
  static void shot(Activity a,String name) throws Exception{
    View sv=((MainActivity)a).settings.sv;
    int W=1080;
    sv.measure(View.MeasureSpec.makeMeasureSpec(W,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
    int H=Math.min(Math.max(sv.getMeasuredHeight(),1200),6000);
    sv.layout(0,0,W,H);
    android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(W,H,android.graphics.Bitmap.Config.ARGB_8888);
    android.graphics.Canvas cv=new android.graphics.Canvas(b);
    cv.drawColor(0xFF111111);
    sv.draw(cv);
    java.io.FileOutputStream fo=new java.io.FileOutputStream("/tmp/shots/"+name+".png");
    b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,fo);fo.close();
  }
}
