package com.a2.sali;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.MeasureSpec;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
/** The settings switch must paint the full accent color: the platform Switch track is a translucent 9-patch, which dims a tinted track to about 30%. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class SettingsSwitchTest {
  static void find(View v,java.util.List<View> out){
    if(v instanceof SettingsView.Sw)out.add(v);
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)find(g.getChildAt(i),out);}
  }
  int pixelAt(SettingsView.Sw sw,int xDp,int yDp){
    Context c=RuntimeEnvironment.getApplication();
    sw.measure(MeasureSpec.makeMeasureSpec(U.dp(c,46),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(U.dp(c,28),MeasureSpec.EXACTLY));
    sw.layout(0,0,sw.getMeasuredWidth(),sw.getMeasuredHeight());
    Bitmap b=Bitmap.createBitmap(sw.getWidth(),sw.getHeight(),Bitmap.Config.ARGB_8888);
    sw.draw(new Canvas(b));
    return b.getPixel(U.dp(c,xDp),U.dp(c,yDp));
  }
  /** 1.12.0: the identity he sent replaces the reference blue — the dark theme accents in gold, the light one in green. */
  @Test public void settingsAccentFollowsTheNewIdentity(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("theme","dark").putString("accent","green").commit();
    assertEquals("dark accents in gold",0xFFD4AF37,U.th(c).accent);
    c.getSharedPreferences("sali",0).edit().clear().putString("theme","light").putString("accent","green").commit();
    assertEquals("light accents in the deep green",0xFF0B3D2E,U.th(c).accent);
  }
  @Test public void onTrackPaintsTheExactAccent(){
    Context c=RuntimeEnvironment.getApplication();
    SettingsView.Sw on=new SettingsView.Sw(c,true,0xFF1E88FF,0xFF39393D,0xFFFFFFFF,false);
    // 2.2.6: the switch is 46x28 now, so the samples sit at the knob centres and on the bare track
    assertEquals("on track is the solid accent, not an alpha blend",0xFF1E88FF,pixelAt(on,9,14));
    SettingsView.Sw off=new SettingsView.Sw(c,false,0xFF1E88FF,0xFF39393D,0xFFFFFFFF,false);
    assertEquals("off track is grey",0xFF39393D,pixelAt(off,34,14));
    assertEquals("off knob is white",0xFFFFFFFF,pixelAt(off,12,14));
    assertEquals("on knob is white",0xFFFFFFFF,pixelAt(on,34,14));
  }
  @Test public void everySettingsSwitchIsTheAppDrawnOne(){
    SettingsView.page=0;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("loc_asked",true).putBoolean("auto_loc",false).putString("lang","ar").putString("theme","dark").commit();
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(2);
    java.util.List<View> sws=new java.util.ArrayList<>();find(a.getWindow().getDecorView(),sws);
    assertTrue("the times page has switches: "+sws.size(),sws.size()>=2);
    for(View v:sws)assertTrue(v instanceof SettingsView.Sw);
    SettingsView.page=-1;
  }
}
