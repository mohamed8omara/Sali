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
/** Proof renders: a setting changed -> the home screen right after, the four scenes, and the page end. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class SettingsProofTest {
  void save(Bitmap b,String name) throws Exception{
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  Activity launch(String theme,String scene,String style){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false)
      .putString("lang","ar").putString("theme",theme).putString("scene",scene).putString("style",style)
      .putString("tz","Africa/Cairo").putString("city","القاهرة").commit();
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=-1;SettingsView.scrollY=0;
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    return a;
  }
  void draw(Activity a,String name) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    View v=a.getWindow().getDecorView();
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2673,View.MeasureSpec.EXACTLY));
    v.layout(0,0,w,2673);
    Bitmap b=Bitmap.createBitmap(w,2673,Bitmap.Config.ARGB_8888);
    v.draw(new Canvas(b));
    save(b,name);
  }
  void shot(Activity a,String name) throws Exception{ draw(a,name); }
  /** The same screen scrolled to its end, so the last card sits fully above the tab bar. */
  void shotBottom(Activity a,String name) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    View v=a.getWindow().getDecorView();
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2673,View.MeasureSpec.EXACTLY));
    v.layout(0,0,w,2673);
    android.widget.ScrollView sv=((MainActivity)a).home.sv;
    int max=Math.max(0,sv.getChildAt(0).getHeight()-sv.getHeight());
    sv.scrollTo(0,max);
    v.layout(0,0,w,2673);
    Bitmap b=Bitmap.createBitmap(w,2673,Bitmap.Config.ARGB_8888);
    v.draw(new Canvas(b));
    save(b,name);
  }

  /** Scrolled so the prayer card's last row sits fully above the tab bar. */
  void shotPrayerEnd(Activity a,String name) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    View v=a.getWindow().getDecorView();
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2673,View.MeasureSpec.EXACTLY));
    v.layout(0,0,w,2673);
    HomeView h=((MainActivity)a).home;
    android.widget.ScrollView sv=h.sv;
    int y=0;View q=h.rows;while(q!=sv.getChildAt(0)&&q!=null){y+=q.getTop();q=(View)q.getParent();}
    int target=y+h.rows.getHeight()+dp(a,26)-sv.getHeight();
    sv.scrollTo(0,Math.max(0,target));
    v.layout(0,0,w,2673);
    Bitmap b=Bitmap.createBitmap(w,2673,Bitmap.Config.ARGB_8888);
    v.draw(new Canvas(b));
    save(b,name);
  }
  static int dp(Context c,float v){return Math.round(v*c.getResources().getDisplayMetrics().density);}

  @Test public void proof(){
    try{
      shot(launch("light","night","list"),"proof_a_light");
      shot(launch("dark","night","list"),"proof_a_dark");
      shot(launch("light","night","grid"),"proof_b_cards");
      shot(launch("light","dawn","list"),"scene_dawn");
      shot(launch("light","day","list"),"scene_day");
      shot(launch("light","sunset","list"),"scene_sunset");
      shot(launch("light","night","list"),"scene_night");
      shot(launch("dark","dawn","list"),"scened_dawn");
      shot(launch("dark","day","list"),"scened_day");
      shot(launch("dark","sunset","list"),"scened_sunset");
      shot(launch("dark","night","list"),"scened_night");
      shotBottom(launch("light","night","list"),"bottom_list");
      shotBottom(launch("light","night","grid"),"bottom_cards");
      shotPrayerEnd(launch("light","night","list"),"end_list");
      shotPrayerEnd(launch("light","night","grid"),"end_cards");
    }catch(Exception e){throw new RuntimeException(e);}
  }
}
