package com.a2.sali;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** 2.2.9: digits that roll instead of snapping. Each character keeps its place and, when it changes, the
 *  old one leaves upward while the new one arrives from below — the whole thing in 220ms. */
public class Roll extends View {
  String text = "", prev = "";
  long changedAt = 0;
  Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  int col = 0xFFFFFFFF;
  float sizeSp = 21;
  boolean bold = true;
  /** Tests hold a single frame: 0 is the start of the roll, 1 is settled. Negative means "use the clock". */
  public static float testProgress = -1;
  static final int MS = 220;

  public Roll(Context c) { super(c); }

  public void style(float sp, int color, boolean boldFace) {
    sizeSp = sp; col = color; bold = boldFace;
    p.setTypeface(U.font(getContext(), boldFace));
    p.setTextSize(U.dp(getContext(), sp));
    p.setColor(color);
    requestLayout();
    invalidate();
  }

  public void set(String s) {
    if (s == null) s = "";
    if (s.equals(text)) return;
    prev = text;
    text = s;
    changedAt = System.currentTimeMillis();
    invalidate();
  }

  public String text() { return text; }

  float progress() {
    if (testProgress >= 0) return testProgress;
    long d = System.currentTimeMillis() - changedAt;
    float t = Math.min(1f, Math.max(0f, d / (float) MS));
    return Anim.OUT.getInterpolation(t);
  }

  @Override protected void onMeasure(int w, int h) {
    p.setTextSize(U.dp(getContext(), sizeSp));
    float width = p.measureText(text.isEmpty() ? "0" : text);
    float height = p.getFontMetrics().descent - p.getFontMetrics().ascent;
    setMeasuredDimension((int) Math.ceil(width) + U.dp(getContext(), 2), (int) Math.ceil(height));
  }

  @Override protected void onDraw(Canvas cv) {
    if (text.isEmpty()) return;
    Paint.FontMetrics fm = p.getFontMetrics();
    float base = getHeight() / 2f - (fm.ascent + fm.descent) / 2f;
    float x = 0;
    float pr = progress();
    boolean sameShape = prev.length() == text.length();
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      float w = p.measureText(String.valueOf(ch));
      char old = sameShape ? prev.charAt(i) : ch;
      if (old == ch || pr >= 1f) {
        cv.drawText(String.valueOf(ch), x, base, p);
      } else {
        // the old digit leaves upward, the new one arrives from below
        cv.drawText(String.valueOf(old), x, base - pr * getHeight(), p);
        cv.drawText(String.valueOf(ch), x, base + (1f - pr) * getHeight(), p);
      }
      x += w;
    }
  }
}
