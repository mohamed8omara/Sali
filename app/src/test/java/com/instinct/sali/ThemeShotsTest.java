package com.instinct.sali;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.MeasureSpec;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
/** Renders every screen in every theme so the look can be inspected before a release. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class ThemeShotsTest {
  static int H=2340;
  static final String[] THEMES={"light","dark","amoled"};
  void save(Bitmap b,String name) throws Exception{
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  Activity launch(String theme,int tab){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false)
      .putString("lang","ar").putString("theme",theme).putString("scene","night").commit();
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(tab);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    return a;
  }
  Bitmap draw(View v,int w,int h){
    v.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
    v.layout(0,0,w,h);
    Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    v.draw(new Canvas(b));
    return b;
  }
  void shot(Activity a,String name) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    save(draw(a.getWindow().getDecorView(),w,H),name);
  }
  /** First TextView in the tree whose text is exactly this, leaves included. */
  static View findText(View v,String s){
    if(v instanceof TextView&&s.contentEquals(((TextView)v).getText()))return v;
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View r=findText(g.getChildAt(i),s);if(r!=null)return r;}}
    return null;
  }
  static void walk(View v,java.util.List<View> out){
    if(v instanceof ViewGroup){out.add(v);ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)walk(g.getChildAt(i),out);}
  }
  /** The time-adjustment bottom sheet, drawn over the page it opens from. */
  void sheetShot(Activity a,String name) throws Exception{
    java.util.List<View> vs=new java.util.ArrayList<>();walk(a.getWindow().getDecorView(),vs);
    View target=null;
    for(View g:vs){if(!g.isClickable())continue;java.util.List<String> t=new java.util.ArrayList<>();collect(g,t);
      if(t.contains("ضبط أوقات الصلاة")){if(target==null||t.size()<collect(target).size())target=g;}}
    if(target==null)throw new IllegalStateException("adjust row not found");
    drawSheet(a,target,name);
  }
  /** The theme sheet opened from the home screen, drawn over it. */
  void homeSheetShot(Activity a,String name) throws Exception{
    java.util.List<View> vs=new java.util.ArrayList<>();walk(a.getWindow().getDecorView(),vs);
    View target=null;for(View g:vs)if("theme_btn".equals(g.getTag()))target=g;
    if(target==null)throw new IllegalStateException("theme button not found");
    drawSheet(a,target,name);
  }
  void drawSheet(Activity a,View target,String name) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    target.performClick();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    android.app.Dialog d=org.robolectric.shadows.ShadowDialog.getLatestDialog();
    if(d==null)throw new IllegalStateException("sheet did not open");
    Bitmap base=draw(a.getWindow().getDecorView(),w,H);
    View dv=d.getWindow().getDecorView();
    dv.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(H,MeasureSpec.AT_MOST));
    dv.layout(0,0,dv.getMeasuredWidth(),dv.getMeasuredHeight());
    Canvas cv=new Canvas(base);
    cv.translate(0,H-dv.getMeasuredHeight());
    dv.draw(cv);
    save(base,name);
    d.dismiss();
  }
  static void collect(View v,java.util.List<String> out){
    if(v instanceof TextView){CharSequence s=((TextView)v).getText();if(s!=null)out.add(s.toString());}
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collect(g.getChildAt(i),out);}
  }
  static java.util.List<String> collect(View v){java.util.List<String> o=new java.util.ArrayList<>();collect(v,o);return o;}
  /** The bottom of the adhan-sounds page, where the credit line sits. */
  @Test public void adhanSoundsBottom() throws Exception{
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=0;SettingsView.scrollY=0;
    Activity a=launch("dark",2);
    int w=a.getResources().getDisplayMetrics().widthPixels;
    draw(a.getWindow().getDecorView(),w,H);
    java.util.List<View> vs=new java.util.ArrayList<>();walk(a.getWindow().getDecorView(),vs);
    for(View v:vs)if(v instanceof android.widget.ScrollView)((android.widget.ScrollView)v).scrollTo(0,100000);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    save(draw(a.getWindow().getDecorView(),w,H),"theme_dark_adhansounds_bottom");
    SettingsView.adhanPage=-1;
  }
  /** The post-prayer du'a card on the alerts page, with the long du'a selected. */
  @Test public void duaCard() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    Activity a=launch("dark",2);
    c.getSharedPreferences("sali",0).edit().putString("dua_after_0","long").commit();
    SettingsView.page=1;SettingsView.prayerPage=0;SettingsView.adhanPage=-1;SettingsView.scrollY=0;
    a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(2);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    int w=a.getResources().getDisplayMetrics().widthPixels;
    draw(a.getWindow().getDecorView(),w,H);
    java.util.List<View> vs=new java.util.ArrayList<>();walk(a.getWindow().getDecorView(),vs);
    android.widget.ScrollView sc=null;View target=findText(a.getWindow().getDecorView(),"الدعاء بعد الأذان");
    for(View v:vs)if(v instanceof android.widget.ScrollView)sc=(android.widget.ScrollView)v;
    if(sc==null||target==null)throw new IllegalStateException("du'a card not found");
    int y=0;View cur=target;while(cur!=null&&cur!=sc){y+=cur.getTop();cur=(View)cur.getParent();}
    sc.scrollTo(0,Math.max(0,y-U.dp(c,140)));
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    save(draw(a.getWindow().getDecorView(),w,H),"theme_dark_dua_card");
    c.getSharedPreferences("sali",0).edit().putString("dua_after_0","off").commit();
  }
  /** The adhan-sounds rows with two downloaded sounds (one chosen, one not) and one downloading. */
  @Test public void adhanRows() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    for(String[] f:new String[][]{{"122662","473216"},{"122661","491648"}}){
      java.io.File x=AdhanDL.file(c,f[0]);if(!x.getParentFile().isDirectory())x.getParentFile().mkdirs();
      java.io.RandomAccessFile ra=new java.io.RandomAccessFile(x,"rw");ra.setLength(Long.parseLong(f[1]));ra.close();
    }
    SettingsView.dlBusy.add("88639");
    for(String th:new String[]{"dark","light","amoled"}){
      SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=0;SettingsView.scrollY=0;
      Activity a=launch(th,2);
      c.getSharedPreferences("sali",0).edit().putString("snd_0","dl:122661").commit();
      ((MainActivity)a).showTab(2);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      int w=a.getResources().getDisplayMetrics().widthPixels;
      draw(a.getWindow().getDecorView(),w,H);
      save(draw(a.getWindow().getDecorView(),w,H),"theme_"+th+"_adhan_top");
      java.util.List<View> vs=new java.util.ArrayList<>();walk(a.getWindow().getDecorView(),vs);
      android.widget.ScrollView sc=null;for(View v:vs)if(v instanceof android.widget.ScrollView)sc=(android.widget.ScrollView)v;
      View target=findText(a.getWindow().getDecorView(),"أبو العينين شعيشع");
      if(sc!=null&&target!=null){
        int y=0;View cur=target;while(cur!=null&&cur!=sc){y+=cur.getTop();cur=(View)cur.getParent();}
        sc.scrollTo(0,Math.max(0,y-U.dp(c,120)));
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
      }
      save(draw(a.getWindow().getDecorView(),w,H),"theme_"+th+"_adhan_rows");
    }
    SettingsView.dlBusy.clear();
    // one downloaded row in the playing state, so its button shows stop
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=0;SettingsView.scrollY=0;
    Activity p=launch("dark",2);
    c.getSharedPreferences("sali",0).edit().putString("snd_0","dl:122661").commit();
    SettingsView.prevIdx=200+17;
    ((MainActivity)p).showTab(2);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    int pw=p.getResources().getDisplayMetrics().widthPixels;
    draw(p.getWindow().getDecorView(),pw,H);
    java.util.List<View> pv=new java.util.ArrayList<>();walk(p.getWindow().getDecorView(),pv);
    android.widget.ScrollView psc=null;for(View v:pv)if(v instanceof android.widget.ScrollView)psc=(android.widget.ScrollView)v;
    View pt=findText(p.getWindow().getDecorView(),"أبو العينين شعيشع");
    if(psc!=null&&pt!=null){
      int y=0;View cur=pt;while(cur!=null&&cur!=psc){y+=cur.getTop();cur=(View)cur.getParent();}
      psc.scrollTo(0,Math.max(0,y-U.dp(c,120)));
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    save(draw(p.getWindow().getDecorView(),pw,H),"theme_dark_adhan_playing");
    SettingsView.prevIdx=-1;
  }
  @Test public void everyScreenInEveryTheme() throws Exception{
    for(String th:THEMES){
      H=2340;
      SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
      shot(launch(th,0),"theme_"+th+"_home");
      homeSheetShot(launch(th,0),"theme_"+th+"_homesheet");
      shot(launch(th,1),"theme_"+th+"_qibla");
      shot(launch(th,2),"theme_"+th+"_settings");
      SettingsView.page=3;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
      shot(launch(th,2),"theme_"+th+"_appearance");
      SettingsView.page=0;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
      shot(launch(th,2),"theme_"+th+"_times");
      SettingsView.page=1;SettingsView.prayerPage=0;SettingsView.scrollY=0;
      shot(launch(th,2),"theme_"+th+"_prayer");
      SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=0;SettingsView.scrollY=0;
      shot(launch(th,2),"theme_"+th+"_adhansounds");
      SettingsView.adhanPage=-1;SettingsView.page=0;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
      sheetShot(launch(th,2),"theme_"+th+"_sheet");
      SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    }
  }
}
