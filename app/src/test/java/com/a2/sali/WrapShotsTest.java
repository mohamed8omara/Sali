package com.a2.sali;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;

/** 2.3.0: the countdown roll, frame by frame, so the fix can be looked at and filmed. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34, qualifiers="w411dp-h891dp-xxhdpi")
public class WrapShotsTest {
  static void save(Bitmap b, String name) throws Exception {
    new File("/tmp/roll").mkdirs();
    new File("/tmp/rollseq").mkdirs();
    try (FileOutputStream o = new FileOutputStream("/tmp/roll/" + name + ".png")) {
      b.compress(Bitmap.CompressFormat.PNG, 100, o);
    }
  }

  static Bitmap frame(Context c, Roll r, int w, int h) {
    r.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
      View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
    r.layout(0, 0, w, h);
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas cv = new Canvas(b);
    cv.drawColor(0xFF0E241C);
    r.draw(cv);
    return b;
  }

  @Test public void theRollOfASecond() throws Exception {
    Context c = RuntimeEnvironment.getApplication();
    Roll r = new Roll(c);
    r.style(40, 0xFFFFFFFF, true);
    int w = 1000, h = 160;
    // settled: 07:00:00
    r.set("07:00:00");
    Roll.testProgress = 1f;
    save(frame(c, r, w, h), "settled_070000");
    // then the minute is taken: 06:59:59, filmed across the roll
    r.set("06:59:59");
    int steps = 13;
    for (int i = 0; i < steps; i++) {
      Roll.testProgress = i / (float) (steps - 1);
      save(frame(c, r, w, h), String.format("roll_%02d", i));
    }
    Roll.testProgress = -1f;
    save(frame(c, r, w, h), "settled_065959");
  }

  /** 2.3.1: three seconds of the countdown as the phone would draw them, for the video. */
  @Test public void threeSecondsOfTheCountdown() throws Exception {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().putString("lang", "ar").putString("num", "ar").commit();
    Roll r = new Roll(c);
    r.style(40, 0xFFFFFFFF, true);
    int w = 1000, h = 160;
    String[] values = {"07:00:02", "07:00:01", "07:00:00", "06:59:59"};
    new File("/tmp/rollseq").mkdirs();
    for (int k = 0; k < values.length; k++) {
      r.set(values[k]);
      int steps = 5;
      for (int i = 0; i < steps; i++) {
        Roll.testProgress = i / (float) (steps - 1);
        save(frame(c, r, w, h), "v" + k + "_f" + i);
      }
      Roll.testProgress = 1f;
      save(frame(c, r, w, h), "v" + k + "_still");
    }
    Roll.testProgress = -1f;
  }
}
