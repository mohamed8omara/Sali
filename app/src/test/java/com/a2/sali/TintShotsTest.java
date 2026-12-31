package com.a2.sali;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import java.util.Calendar;
/** 2.2.3: the home screen at four times of day in both themes, for the visual check. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class TintShotsTest {
  static int H=2340;
  static long at(int h,int m){
    Calendar cal=Calendar.getInstance(java.util.TimeZone.getTimeZone("Africa/Cairo"));
    cal.set(Calendar.HOUR_OF_DAY,h);cal.set(Calendar.MINUTE,m);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
    return cal.getTimeInMillis();
  }
  void shot(String name,String theme,int h,int m) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(h,m);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  void shotTab(String name,String theme,int h,int m,int tab) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(h,m);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(tab);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  void shotGrid(String name,String theme,int h,int m) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putString("style","grid").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(h,m);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  void shotStates(String name,String theme) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putBoolean("loc_asked",true).putBoolean("auto_loc",false)
      .putBoolean("en_0",true).putBoolean("silent_0",false).putBoolean("vib_0",true)
      .putBoolean("en_2",true).putBoolean("silent_2",false).putBoolean("vib_2",false)
      .putBoolean("en_3",true).putBoolean("silent_3",true).putBoolean("vib_3",true)
      .putBoolean("en_4",false)
      .commit();
    Engine.testNow=at(17,45);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  @Test public void morningDark() throws Exception{shot("t_morning_dark","dark",9,4);}
  @Test public void morningLight() throws Exception{shot("t_morning_light","light",9,4);}
  void shotFont(String name,String theme,int h,int m,String font,int tab) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putString("font",font).putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(h,m);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(tab);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  @Test public void fontXL() throws Exception{shotFont("t_font_xl","dark",9,4,"1.3",0);}
  @Test public void fontXLSet() throws Exception{shotFont("t_font_xl_set","dark",9,4,"1.3",2);}
  /** 2.2.8: the whole page, not just the viewport. */
  void longShot(String name,String theme,int h,int m,String font) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putString("font",font).putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(h,m);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View root=a.getWindow().getDecorView();
      int w=a.getResources().getDisplayMetrics().widthPixels;
      android.widget.ScrollView sv=findScroll(root);
      View page=sv!=null?sv.getChildAt(0):root;
      page.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
      page.layout(0,0,w,page.getMeasuredHeight());
      Bitmap b=Bitmap.createBitmap(w,page.getMeasuredHeight(),Bitmap.Config.ARGB_8888);
      Canvas cv=new Canvas(b);cv.drawColor(U.th(c).bg);page.draw(cv);
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Engine.testNow=0; }
  }
  static android.widget.ScrollView findScroll(View v){
    if(v instanceof android.widget.ScrollView)return (android.widget.ScrollView)v;
    if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;
      for(int i=0;i<g.getChildCount();i++){android.widget.ScrollView r=findScroll(g.getChildAt(i));if(r!=null)return r;}}
    return null;
  }
  @Test public void longDark() throws Exception{longShot("t_long_dark","dark",9,4,"1");}
  @Test public void longDarkXL() throws Exception{longShot("t_long_dark_xl","dark",9,4,"1.3");}
  /** 2.2.9: a frame of the rolling countdown, held mid-roll so a still picture can show the motion. */
  void rollShot(String name,String theme,float progress) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    c.getSharedPreferences("sali",0).edit().putString("theme",theme).putString("scene","auto")
      .putString("lang","ar").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Engine.testNow=at(9,4);
    try{
      Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity)a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      MainActivity ma=(MainActivity)a;
      if(ma.home!=null&&ma.home.tvClock!=null){
        ma.home.tvClock.set("٠٢:٥٤:٣٠");
        ma.home.tvClock.set("٠٢:٥٣:٠٠");
      }
      Roll.testProgress=progress;
      View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels;
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,H);
      Bitmap b=Bitmap.createBitmap(w,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
      try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    } finally { Roll.testProgress=-1; Engine.testNow=0; }
  }
  @Test public void rollMid() throws Exception{rollShot("t_roll_mid","dark",0.45f);}
  @Test public void rollMidLight() throws Exception{rollShot("t_roll_mid_light","light",0.45f);}
  @Test public void afternoonDark() throws Exception{shot("t_afternoon_dark","dark",14,20);}
  @Test public void statesDark() throws Exception{shotStates("t_states_dark","dark");}
  @Test public void statesLight() throws Exception{shotStates("t_states_light","light");}
  @Test public void gridDark() throws Exception{shotGrid("t_grid_dark","dark",17,45);}
  @Test public void gridLight() throws Exception{shotGrid("t_grid_light","light",17,45);}
  @Test public void settingsDarkNoon() throws Exception{shotTab("t_set_dark_noon","dark",12,0,2);}
  @Test public void settingsDarkNight() throws Exception{shotTab("t_set_dark_night","dark",21,0,2);}
  @Test public void settingsLightNoon() throws Exception{shotTab("t_set_light_noon","light",12,0,2);}
  @Test public void settingsLightNight() throws Exception{shotTab("t_set_light_night","light",21,0,2);}
  @Test public void qiblaDark() throws Exception{shotTab("t_qibla_dark","dark",17,45,1);}
  @Test public void qiblaLight() throws Exception{shotTab("t_qibla_light","light",6,0,1);}
  @Test public void darkDawn() throws Exception{shot("t_dark_dawn","dark",5,10);}
  @Test public void darkNoon() throws Exception{shot("t_dark_noon","dark",12,0);}
  @Test public void darkSunset() throws Exception{shot("t_dark_sunset","dark",17,45);}
  @Test public void darkNight() throws Exception{shot("t_dark_night","dark",21,0);}
  @Test public void lightDawn() throws Exception{shot("t_light_dawn","light",5,10);}
  @Test public void lightNoon() throws Exception{shot("t_light_noon","light",12,0);}
  @Test public void lightSunset() throws Exception{shot("t_light_sunset","light",17,45);}
  @Test public void lightNight() throws Exception{shot("t_light_night","light",21,0);}
}
