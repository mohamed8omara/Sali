package com.instinct.sali;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
/** The theme button on the home screen and the sheet it opens. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class HomeThemeSheetTest {
  Context app(){return RuntimeEnvironment.getApplication();}
  Activity launch(String theme){
    Context c=app();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false)
      .putString("lang","ar").putString("theme",theme).putString("scene","night").commit();
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    return a;
  }
  static void walk(View v,java.util.List<View> out){
    out.add(v);
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)walk(g.getChildAt(i),out);}
  }
  static View findTag(View root,String tag){
    java.util.List<View> vs=new java.util.ArrayList<>();walk(root,vs);
    for(View v:vs)if(tag.equals(v.getTag()))return v;
    return null;
  }
  static void collect(View v,java.util.List<String> out){
    if(v instanceof TextView){CharSequence s=((TextView)v).getText();if(s!=null&&s.length()>0)out.add(s.toString());}
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collect(g.getChildAt(i),out);}
  }
  static java.util.List<String> texts(View v){java.util.List<String> o=new java.util.ArrayList<>();collect(v,o);return o;}
  android.app.Dialog open(Activity a){
    View btn=findTag(a.getWindow().getDecorView(),"theme_btn");
    assertNotNull("the home screen has no theme button",btn);
    btn.performClick();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    android.app.Dialog d=org.robolectric.shadows.ShadowDialog.getLatestDialog();
    assertNotNull("tapping the theme button opened nothing",d);
    return d;
  }
  @Test public void homeButtonOpensTheSheetWithEveryTheme(){
    Activity a=launch("dark");android.app.Dialog d=open(a);
    java.util.List<String> t=texts(d.getWindow().getDecorView());
    assertTrue("title missing: "+t,t.contains("الوضع"));
    for(String l:U.themeLabels(app()))assertTrue("row missing: "+l+" in "+t,t.contains(l));
  }
  @Test public void theCurrentThemeIsTheOnlyOneMarked(){
    Activity a=launch("amoled");android.app.Dialog d=open(a);
    java.util.List<View> vs=new java.util.ArrayList<>();walk(d.getWindow().getDecorView(),vs);
    int marks=0;for(View v:vs)if(v instanceof TextView&&"\u2713".equals(((TextView)v).getText().toString()))marks++;
    assertEquals("exactly one theme should be marked",1,marks);
    View row=findTag(d.getWindow().getDecorView(),"theme_row_amoled");
    assertNotNull(row);assertTrue("the current theme is not the marked row: "+texts(row),texts(row).contains("\u2713"));
    View light=findTag(d.getWindow().getDecorView(),"theme_row_light");
    assertNotNull(light);assertFalse("a theme that is not current is marked",texts(light).contains("\u2713"));
  }
  @Test public void pickingDeepBlackSavesTheThemeAndClosesTheSheet(){
    Activity a=launch("dark");android.app.Dialog d=open(a);
    View row=findTag(d.getWindow().getDecorView(),"theme_row_amoled");
    assertNotNull("no row for the deep black theme",row);
    row.performClick();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    assertEquals("amoled",Prefs.s(app(),"theme","auto"));
    assertFalse("the sheet stayed open after picking a theme",d.isShowing());
  }
}
