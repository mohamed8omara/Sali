package com.a2.sali;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import java.util.Calendar;

/** 2.3.2: the foot of the home screen, scrolled all the way down, on the tallest and the shortest screen the
 *  app supports, so the weather sentence can be seen whole and clear of the navigation bar. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BottomShotsTest {
  static long at(int h, int m) {
    Calendar cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("Africa/Cairo"));
    cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, m);
    cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
    return cal.getTimeInMillis();
  }

  static ScrollView scrollIn(View v) {
    if (v instanceof ScrollView) return (ScrollView) v;
    if (v instanceof ViewGroup) {
      ViewGroup g = (ViewGroup) v;
      for (int i = 0; i < g.getChildCount(); i++) {
        ScrollView s = scrollIn(g.getChildAt(i));
        if (s != null) return s;
      }
    }
    return null;
  }

  void shot(String name, String theme, String city, int h) throws Exception {
    new File("/tmp/shots").mkdirs();
    Context c = RuntimeEnvironment.getApplication();
    android.content.SharedPreferences.Editor e = c.getSharedPreferences("sali", 0).edit();
    e.clear();
    e.putString("theme", theme).putString("scene", "auto").putString("lang", "ar").putString("num", "ar")
      .putString("city", city).putBoolean("loc_asked", true).putBoolean("auto_loc", false);
    // a fresh reading, so the weather card is on screen: صافي, ٢٤°, ٢٧° / ١٥°
    e.putLong("wx_c", Double.doubleToLongBits(24.4));
    e.putInt("wx_code", 0);
    e.putLong("wx_max", Double.doubleToLongBits(27.1));
    e.putLong("wx_min", Double.doubleToLongBits(15.2));
    e.putLong("wx_time", System.currentTimeMillis());
    e.commit();
    Engine.testNow = at(20, 10);
    try {
      Activity a = Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      ((MainActivity) a).showTab(0);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View decor = a.getWindow().getDecorView();
      int w = a.getResources().getDisplayMetrics().widthPixels;
      decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
      decor.layout(0, 0, w, h);
      ScrollView sv = scrollIn(decor);
      if (sv != null) {
        int max = Math.max(0, sv.getChildAt(0).getHeight() - sv.getHeight());
        sv.scrollTo(0, max);
      }
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      decor.draw(new Canvas(b));
      try (FileOutputStream o = new FileOutputStream("/tmp/shots/" + name + ".png")) {
        b.compress(Bitmap.CompressFormat.PNG, 100, o);
      }
    } finally {
      Engine.testNow = 0;
    }
  }

  @Test @Config(sdk = 34, qualifiers = "w411dp-h891dp-xxhdpi")
  public void theFootOnATallScreen() throws Exception { shot("foot_tall", "dark", "طنطا", 2340); }

  @Test @Config(sdk = 34, qualifiers = "w360dp-h640dp-xxhdpi")
  public void theFootOnAShortScreen() throws Exception { shot("foot_short", "dark", "طنطا", 1920); }

  @Test @Config(sdk = 34, qualifiers = "w360dp-h640dp-xxhdpi")
  public void theFootOnAShortScreenInLight() throws Exception { shot("foot_short_light", "light", "الإسكندرية", 1920); }

  /** 2.3.2: the Settings row names the place, and an old coordinate pair stored as the city is healed. */
  @Test @Config(sdk = 34, qualifiers = "w411dp-h891dp-xxhdpi")
  public void theLocationRowNamesThePlace() throws Exception {
    Context c = RuntimeEnvironment.getApplication();
    android.content.SharedPreferences.Editor e = c.getSharedPreferences("sali", 0).edit();
    e.clear();
    e.putString("theme", "dark").putString("scene", "auto").putString("lang", "ar").putString("num", "ar")
      .putString("city", "30.79, 31.00").putBoolean("loc_asked", true).putBoolean("auto_loc", false);
    e.putString("lat", "30.7865"); // Prefs stores numbers as strings
    e.putString("lng", "31.0004");
    e.commit();
    Engine.testNow = at(20, 10);
    try {
      Activity a = Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
      SettingsView.page = 0; // the Location & times page
      ((MainActivity) a).showTab(2);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      View decor = a.getWindow().getDecorView();
      int w = a.getResources().getDisplayMetrics().widthPixels;
      decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(2340, View.MeasureSpec.EXACTLY));
      decor.layout(0, 0, w, 2340);
      Bitmap b = Bitmap.createBitmap(w, 2340, Bitmap.Config.ARGB_8888);
      decor.draw(new Canvas(b));
      try (FileOutputStream o = new FileOutputStream("/tmp/shots/settings_loc.png")) {
        b.compress(Bitmap.CompressFormat.PNG, 100, o);
      }
    } finally {
      Engine.testNow = 0;
    }
  }
}
