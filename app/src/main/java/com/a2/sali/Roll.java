package com.a2.sali;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** 2.3.0: the countdown, drawn a digit at a time.
 *
 *  Every character keeps its own cell, and the cell is as wide as the widest digit of the face, so the
 *  string never shifts sideways when a nine turns into a zero. A cell whose character changed rolls: the
 *  old one leaves upward, the new one arrives from below. The seconds are quick and settle at once; the
 *  minutes and the hours take a little longer, because they change once a minute and once an hour and a
 *  small move there reads as a beat rather than a stutter. Drawing is clipped to the cell, so a digit in
 *  flight can never bleed into its neighbour. */
public class Roll extends View {
  String text = "";
  char[] shown = new char[0];
  char[] prevChars = new char[0];
  long[] changedAt = new long[0];
  Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  int col = 0xFFFFFFFF;
  float sizeSp = 21;
  boolean bold = true;
  /** Tests hold one frame: 0 is the start of a roll, 1 is settled. Negative means "use the clock". */
  public static float testProgress = -1;
  static final int MS_SECONDS = 110, MS_SLOW = 220;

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
    long now = System.currentTimeMillis();
    char[] next = s.toCharArray();
    long[] times = new long[next.length];
    for (int i = 0; i < next.length; i++) {
      boolean same = i < shown.length && shown[i] == next[i];
      times[i] = same ? (i < changedAt.length ? changedAt[i] : 0) : now;
    }
    prevChars = shown.clone();
    shown = next;
    changedAt = times;
    text = s;
    invalidate();
  }

  public String text() { return text; }

  /** Seconds tick every second, so their move is short; minutes and hours take the longer one. */
  int durationFor(int index, int length) {
    int fromEnd = length - 1 - index;
    return fromEnd <= 1 ? MS_SECONDS : MS_SLOW;
  }

  float progressAt(int i, int length) {
    if (testProgress >= 0) return testProgress;
    long d = System.currentTimeMillis() - (i < changedAt.length ? changedAt[i] : 0);
    float t = Math.min(1f, Math.max(0f, d / (float) durationFor(i, length)));
    return Anim.OUT.getInterpolation(t);
  }

  float cellWidth() {
    float w = 0;
    for (char d = '0'; d <= '9'; d++) w = Math.max(w, p.measureText(String.valueOf(d)));
    return w;
  }

  @Override protected void onMeasure(int w, int h) {
    p.setTextSize(U.dp(getContext(), sizeSp));
    float width = 0;
    if (text.isEmpty()) width = p.measureText("0");
    else {
      float cell = cellWidth();
      for (int i = 0; i < text.length(); i++) {
        char ch = text.charAt(i);
        width += (ch >= '0' && ch <= '9') || (ch >= '\u0660' && ch <= '\u0669') ? cell : p.measureText(String.valueOf(ch));
      }
    }
    Paint.FontMetrics fm = p.getFontMetrics();
    setMeasuredDimension((int) Math.ceil(width) + U.dp(getContext(), 2),
      (int) Math.ceil(fm.descent - fm.ascent));
  }

  @Override protected void onDraw(Canvas cv) {
    if (text.isEmpty()) return;
    Paint.FontMetrics fm = p.getFontMetrics();
    float base = getHeight() / 2f - (fm.ascent + fm.descent) / 2f;
    float cell = cellWidth();
    float x = 0;
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      boolean digit = (ch >= '0' && ch <= '9') || (ch >= '\u0660' && ch <= '\u0669');
      float w = digit ? cell : p.measureText(String.valueOf(ch));
      char old = i < prevChars.length ? prevChars[i] : ch;
      float pr = progressAt(i, text.length());
      if (old == ch || pr >= 1f) {
        cv.drawText(String.valueOf(ch), x, base, p);
      } else {
        cv.save();
        cv.clipRect(x, 0, x + w, getHeight());
        cv.drawText(String.valueOf(old), x, base - pr * getHeight(), p);
        cv.drawText(String.valueOf(ch), x, base + (1f - pr) * getHeight(), p);
        cv.restore();
      }
      x += w;
    }
  }
}
