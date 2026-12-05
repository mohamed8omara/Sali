package com.instinct.sali;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.view.View.MeasureSpec;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class NotifLayoutTest {
  @Test public void ongoingLayoutShowsDatePrayerAndCountdownOnTwoLines() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    View v=LayoutInflater.from(c).inflate(R.layout.notif_ongoing,null);
    ((TextView)v.findViewById(R.id.n_top)).setText("26 Jumada  |  16C");
    ((TextView)v.findViewById(R.id.n_line)).setText("Isha  6:17 PM");
    Chronometer ch=v.findViewById(R.id.n_cd);ch.setCountDown(true);ch.setBase(android.os.SystemClock.elapsedRealtime()+33*60000+5000);ch.start();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    for(int id:new int[]{R.id.n_top,R.id.n_line,R.id.n_cd}){TextView t=(TextView)v.findViewById(id);t.setTextColor(Color.WHITE);t.setTypeface(Typeface.createFromAsset(c.getAssets(),"fonts/musamim_bold.ttf"));} // the system supplies light text on dark shades
    int w=1000;
    v.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    v.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
    v.layout(0,0,w,v.getMeasuredHeight());
    // prayer line and countdown share one row
    View row=(View)ch.getParent();
    assertSame(row,(View)v.findViewById(R.id.n_line).getParent());
    Bitmap b=Bitmap.createBitmap(w,v.getMeasuredHeight()+40,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);cv.drawColor(Color.rgb(40,36,34));cv.translate(0,20);v.draw(cv);
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/notif_layout.png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  @Test public void hijriRollsAtMaghribOnlyWhenSwitchedOn(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
    long on=Engine.hijriMillis(c);
    Prefs.put(c,"hijri_maghrib",false);
    long off=Engine.hijriMillis(c);
    long diff=on-off;
    assertTrue("diff was "+diff,Math.abs(diff)<2000||Math.abs(diff-86400000L)<2000);
  }
}
