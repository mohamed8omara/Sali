package com.instinct.sali;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import java.util.*;
import static org.junit.Assert.*;
/** Tapping a prayer in تخصيص التنبيهات must open that prayer's own page, not expand it inline. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class PrayerPageTest {
  static void collect(View v,List<TextView> out){
    if(v instanceof TextView)out.add((TextView)v);
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collect(g.getChildAt(i),out);}
  }
  static List<String> texts(View v){
    List<TextView> t=new ArrayList<>();collect(v,t);List<String> o=new ArrayList<>();
    for(TextView x:t)if(x.getText()!=null)o.add(x.getText().toString());return o;
  }
  static List<String> texts(Activity a){return texts(a.getWindow().getDecorView());}
  static void groups(View v,List<View> out){
    if(v instanceof ViewGroup){out.add(v);ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)groups(g.getChildAt(i),out);}
  }
  /** The smallest clickable row whose texts include the given markers. */
  static View row(Activity a,String... markers){
    List<View> gs=new ArrayList<>();groups(a.getWindow().getDecorView(),gs);View best=null;int bestN=Integer.MAX_VALUE;
    for(View g:gs){if(!g.isClickable())continue;List<String> t=texts(g);if(!t.containsAll(Arrays.asList(markers)))continue;
      if(t.size()<bestN){bestN=t.size();best=g;}}
    return best;
  }
  Activity launch(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false).putString("lang","ar").commit();
    return Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
  }
  @Test public void prayerRowOpensItsOwnPage(){
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    Activity a=launch();
    SettingsView.page=1;((MainActivity)a).showTab(2);
    List<String> list=texts(a);
    assertTrue("the card lists الفجر",list.contains("الفجر"));
    assertTrue("the row still shows the prayer state",list.contains("مفعّل"));
    assertFalse("prayer rows are no longer expanded inline",list.contains("تنبيه وقت الأذان"));
    assertFalse("no inline enable row either",list.contains("تفعيل تنبيهات هذه الصلاة"));

    View fajr=row(a,"الفجر","مفعّل","›");
    assertNotNull("Fajr row exists in تخصيص التنبيهات",fajr);
    assertTrue("the row is clickable",fajr.performClick());
    assertEquals("tapping الفجر opens its page",0,SettingsView.prayerPage);
    assertEquals("the alerts page stays underneath",1,SettingsView.page);

    List<String> page=texts(a);
    assertTrue(page.contains("تفعيل تنبيهات هذه الصلاة"));
    assertTrue(page.contains("تنبيه وقت الأذان"));
    assertTrue(page.contains("الاهتزاز"));
    assertTrue(page.contains("تكرار الأذان"));
    assertTrue("the prayer name is the page title",page.contains("الفجر"));
    assertFalse("other prayers are not on this page",page.contains("العشاء"));
    SettingsView.prayerPage=-1;SettingsView.page=-1;
  }
  @Test public void disablingThePrayerHidesItsRows(){
    SettingsView.page=-1;SettingsView.prayerPage=0;SettingsView.scrollY=0;
    Activity a=launch();
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().putBoolean("en_0",false).commit();
    ((MainActivity)a).showTab(2);
    List<String> page=texts(a);
    assertTrue(page.contains("تفعيل تنبيهات هذه الصلاة"));
    assertFalse("rows hide while the prayer is off",page.contains("تنبيه وقت الأذان"));
    SettingsView.prayerPage=-1;SettingsView.page=-1;
  }
}
