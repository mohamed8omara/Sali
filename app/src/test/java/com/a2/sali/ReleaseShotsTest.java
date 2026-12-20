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
/** Full-page renders for the release: home, qibla and settings in both themes, nothing cut off. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class ReleaseShotsTest {
  void save(Bitmap b,String name) throws Exception{
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  Activity launch(String theme,int tab){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false)
      .putString("lang","ar").putString("theme",theme).putString("scene","night").putString("tz","Africa/Cairo")
      .putString("city","القاهرة").commit();
    SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.adhanPage=-1;SettingsView.scrollY=0;
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(tab);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    return a;
  }
  void shot(Activity a,String name,int h) throws Exception{
    int w=a.getResources().getDisplayMetrics().widthPixels;
    View v=a.getWindow().getDecorView();
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
    v.layout(0,0,w,h);
    Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    v.draw(new Canvas(b));
    save(b,name);
  }
  @Test public void release(){
    for(String th:new String[]{"light","dark"}){
      try{
        shot(launch(th,0),"final_home_"+th,2673);
        shot(launch(th,1),"final_qibla_"+th,2673);
        shot(launch(th,2),"final_settings_"+th,2673);
      }catch(Exception e){throw new RuntimeException(e);}
    }
  }
}
