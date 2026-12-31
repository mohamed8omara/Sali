package com.a2.sali;

import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;

/** 2.3.0: the countdown must borrow from the minute when the seconds leave zero, and from the hour when the
 *  minutes leave zero. He filmed 7:00:00 turning into 7:00:59 instead of 6:59:59, so this pins the carry. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34, qualifiers="w411dp-h891dp-xxhdpi")
public class CountdownTest {
  static long ms(int h, int m, int s) { return ((h * 3600L) + m * 60L + s) * 1000L; }

  @Test public void secondsLeavingZeroBorrowsAMinute() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "en").putString("num", "latin").commit();
    assertEquals("07:00:00", Engine.countdown(c, ms(7, 0, 0)));
    assertEquals("06:59:59", Engine.countdown(c, ms(7, 0, 0) - 1000));
    assertEquals("06:59:58", Engine.countdown(c, ms(7, 0, 0) - 2000));
  }

  @Test public void minutesLeavingZeroBorrowsAnHour() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "en").putString("num", "latin").commit();
    assertEquals("01:00:00", Engine.countdown(c, ms(1, 0, 0)));
    assertEquals("00:59:59", Engine.countdown(c, ms(1, 0, 0) - 1000));
    assertEquals("00:00:01", Engine.countdown(c, ms(0, 0, 1)));
    assertEquals("00:00:00", Engine.countdown(c, 0));
  }

  @Test public void theWholeSpanIsReadFromOneTotal() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "en").putString("num", "latin").commit();
    // walking the last ten seconds across a minute boundary, one second at a time
    long start = ms(2, 3, 10);
    String[] want = {"02:03:10","02:03:09","02:03:08","02:03:07","02:03:06","02:03:05","02:03:04","02:03:03","02:03:02","02:03:01","02:03:00","02:02:59"};
    for (int i = 0; i < want.length; i++) assertEquals("second " + i, want[i], Engine.countdown(c, start - i * 1000L));
  }

  @Test public void arabicNumeralsWhenTheAppIsArabic() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "ar").putString("num", "ar").commit();
    assertEquals("٠٦:٥٩:٥٩", Engine.countdown(c, ms(7, 0, 0) - 1000));
  }

  @Test public void theDisplayTakesTheNewValueAtOnce() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "ar").putString("num", "ar").commit();
    Roll r = new Roll(c);
    r.set(Engine.countdown(c, ms(7, 0, 0)));
    assertEquals("٠٧:٠٠:٠٠", r.text());
    // the second turns over: the view already holds the new value, before any frame is drawn
    r.set(Engine.countdown(c, ms(7, 0, 0) - 1000));
    assertEquals("٠٦:٥٩:٥٩", r.text());
    r.set(Engine.countdown(c, ms(7, 0, 0) - 2000));
    assertEquals("٠٦:٥٩:٥٨", r.text());
  }
}
