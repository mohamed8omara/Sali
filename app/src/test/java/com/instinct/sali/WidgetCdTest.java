package com.instinct.sali;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.View.MeasureSpec;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.TextView;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import static org.junit.Assert.*;
/** 1.9.10: every widget size carries the countdown as a RemoteViews Chronometer, so the seconds tick in
 *  the launcher. These tests check the views the launcher receives and render each size for inspection. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class WidgetCdTest {
  static final int[][] SZ={{250,330},{110,110},{250,110},{250,250},{110,250}}; // day, small, medium, large, vert
  static final String[] NM={"day","small","medium","large","vert"};
  Context app(String prefs){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
    if(prefs!=null)for(String kv:prefs.split(";")){
      String[] p=kv.split("=");
      if(p[1].equals("true")||p[1].equals("false"))c.getSharedPreferences("sali",0).edit().putBoolean(p[0],p[1].equals("true")).commit();
      else c.getSharedPreferences("sali",0).edit().putString(p[0],p[1]).commit();
    }
    return c;
  }
  View inflate(Context c,int k) {
    RemoteViews rv=W.build(c,k,SZ[k][0],SZ[k][1]);
    return rv.apply(c,new FrameLayout(c));
  }
  @Test public void everySizeGetsALiveCountdownChronometer(){
    Context c=app("lang=ar");
    for(int k=0;k<4;k++){ // the tall widget is a clock only
      View v=inflate(c,k);
      LinearLayout row=v.findViewById(R.id.cdrow);
      Chronometer cd=v.findViewById(R.id.cd);
      assertNotNull("kind "+NM[k]+" has no countdown view",cd);
      assertEquals("kind "+NM[k]+" row hidden",View.VISIBLE,row.getVisibility());
      assertTrue("kind "+NM[k]+" not a countdown",cd.isCountDown());
      assertTrue("kind "+NM[k]+" base not in the future",cd.getBase()>SystemClock.elapsedRealtime());
      assertTrue("kind "+NM[k]+" top padding "+row.getPaddingTop(),row.getPaddingTop()>0);

      assertTrue("kind "+NM[k]+" text size",cd.getTextSize()>0);
      // the row must sit inside the widget it was measured for
      int hpx=Math.round(SZ[k][1]*c.getResources().getDisplayMetrics().density);
      assertTrue("kind "+NM[k]+" row off the bottom: "+row.getPaddingTop(),row.getPaddingTop()<hpx);
      // the label is only on the widgets that have room for it
      TextView lbl=v.findViewById(R.id.cdlbl);
      boolean wantLabel=k==0||k==2||k==3;
      assertEquals("kind "+NM[k]+" label",wantLabel?View.VISIBLE:View.GONE,lbl.getVisibility());
      if(wantLabel)assertTrue("kind "+NM[k]+" label text",lbl.getText().toString().startsWith("باقي لأذان"));
    }
  }
  @Test public void theTallWidgetHasNoCountdownRow(){
    Context c=app("lang=ar");
    View v=inflate(c,4);
    assertEquals(View.GONE,((View)v.findViewById(R.id.cdrow)).getVisibility());
    assertFalse(WidgetArt.cdShown);
  }
  @Test public void everySizeShowsHoursMinutesAndSeconds(){
    Context c=app("lang=ar");
    for(int k=0;k<4;k++){
      View v=inflate(c,k);
      android.widget.TextView h=v.findViewById(R.id.cdh);
      assertEquals("kind "+NM[k]+" hours field",View.VISIBLE,h.getVisibility());
      String pre=h.getText().toString();
      assertTrue("kind "+NM[k]+" prefix was "+pre,pre.isEmpty()||pre.equals("0:"));
    }
  }
  /** 1.10.1 regression: 1.9.10 always prefixed the hours, so anything over an hour read "1:1:04:26".
   *  The platform Chronometer prints H:MM:SS by itself from an hour up, so the field must be empty then. */
  @Test public void theHoursFieldNeverRepeatsTheChronometerHours(){
    Context c=app("lang=ar");
    for(int k=0;k<4;k++){
      View v=inflate(c,k);
      android.widget.Chronometer cd=v.findViewById(R.id.cd);
      android.widget.TextView h=v.findViewById(R.id.cdh);
      long rem=cd.getBase()-android.os.SystemClock.elapsedRealtime();
      String pre=h.getText().toString();
      if(rem>=3600000L)assertEquals("kind "+NM[k]+": the chronometer already prints the hour",pre,"");
      else assertEquals("kind "+NM[k]+": a zero hour keeps the field",pre,"0:");
    }
  }
  @Test public void turningTheCountdownOffLeavesNoRow(){
    Context c=app("lang=ar;wg_day_cd=false;wg_small_cd=false;wg_medium_cd=false;wg_large_cd=false;wg_vert_cd=false");
    for(int k=0;k<4;k++)assertEquals("kind "+NM[k],View.GONE,((View)inflate(c,k).findViewById(R.id.cdrow)).getVisibility());
  }
  @Test public void rendersEverySize() throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=app("lang=ar;theme=dark");
    for(int k=0;k<5;k++)shot(c,k,NM[k]+"_ar",null);
    shot(app("lang=en;theme=dark"),0,"day_en",null);
    shot(app("lang=ar;num=en"),2,"medium_latin",null);
  }
  void shot(Context c,int k,String name,String ignored) throws Exception{
    View v=inflate(c,k);
    float d=c.getResources().getDisplayMetrics().density;
    int w=Math.round(SZ[k][0]*d),h=Math.round(SZ[k][1]*d);
    v.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
    v.layout(0,0,w,h);
    Bitmap b=Bitmap.createBitmap(w+40,h+40,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);
    cv.drawColor(0xFF2A5E9E);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    cv.translate(20,20);v.draw(cv);
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/wcd_"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
}
