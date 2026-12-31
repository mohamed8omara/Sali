package com.a2.sali;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.Interpolator;

/** 2.2.9: the app's own motion. Two curves and a handful of helpers, so every move in the app comes from
 *  the same place instead of each screen inventing its own. */
public class Anim {
  /** Decelerating, for something arriving: quick at the start, settled at the end. */
  public static final Interpolator OUT = t -> {
    double x = 1 - t;
    return (float) (1 - x * x * x);
  };
  /** Slight overshoot, for a press: it goes a touch past and comes back. */
  public static final Interpolator SPRING = t -> {
    double c = 1.70158;
    double u = t - 1;
    return (float) (1 + (c + 1) * u * u * u + c * u * u);
  };

  /** Fade and rise into place. The move is small on purpose: enough to feel, not enough to notice. */
  public static void rise(View v) { rise(v, 0, 10); }

  public static void rise(View v, int delay, int dp) {
    if (v == null) return;
    if (still()) { v.setAlpha(1f); v.setTranslationY(0f); return; }
    float d = v.getResources().getDisplayMetrics().density * dp;
    v.setAlpha(0f);
    v.setTranslationY(d);
    v.animate().alpha(1f).translationY(0f).setStartDelay(delay)
      .setDuration(260).setInterpolator(OUT).start();
  }

  /** The press: a small scale down while the finger is on it, back on release. */
  public static void press(View v) {
    if (v == null) return;
    if (still()) return;
    v.setOnTouchListener((view, e) -> {
      if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) view.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90).setInterpolator(OUT).start();
      else if (e.getAction() == android.view.MotionEvent.ACTION_UP || e.getAction() == android.view.MotionEvent.ACTION_CANCEL)
        view.animate().scaleX(1f).scaleY(1f).setDuration(180).setInterpolator(SPRING).start();
      return false;
    });
  }

  /** A page arriving: a short fade with a rise, used when the tab changes. */
  public static void page(View v) {
    if (v == null) return;
    if (still()) { v.setAlpha(1f); v.setTranslationY(0f); return; }
    v.setAlpha(0f);
    v.setTranslationY(v.getResources().getDisplayMetrics().density * 14);
    v.animate().alpha(1f).translationY(0f).setDuration(300).setInterpolator(OUT).start();
  }

  /** A sheet coming up from the bottom edge. */
  public static void sheet(View v) {
    if (v == null) return;
    if (still()) { v.setAlpha(1f); v.setTranslationY(0f); return; }
    v.setTranslationY(v.getResources().getDisplayMetrics().density * 28);
    v.setAlpha(0f);
    v.animate().translationY(0f).alpha(1f).setDuration(280).setInterpolator(OUT).start();
  }

  /** Staggered arrival for a list: each child follows the one before it by a few dozen milliseconds. */
  public static void riseEach(android.view.ViewGroup g, int stepMs, int startMs) {
    if (g == null) return;
    for (int i = 0; i < g.getChildCount(); i++) rise(g.getChildAt(i), startMs + i * stepMs, 8);
  }

  /** A held clock means a picture, not a live screen: the move is skipped and the view sits at its end state,
   *  so a rendered frame never comes out half-faded. */
  static boolean still() { return Engine.testNow > 0; }

  /** A light glass surface: the card colour, mostly see-through, with a hairline and a top highlight. */
  public static android.graphics.drawable.GradientDrawable glass(Context c, U.Th t, float radiusDp, boolean dark) {
    android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
    g.setCornerRadius(U.dp(c, radiusDp));
    g.setColor(U.alpha(t.card, dark ? 0xCC : 0xD8));
    g.setStroke(Math.max(1, U.dp(c, 1)), U.alpha(t.gold, dark ? 0x3D : 0x30));
    return g;
  }
}
