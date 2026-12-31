package com.a2.sali;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** 2.3.1: the countdown, drawn a digit at a time, with no sliding at all.
 *
 *  The value is set at once: the new character is the one the view holds from the moment `set` returns.
 *  A cell whose character changed fades from the old one into the new one over 85ms; nothing travels
 *  vertically, nothing overshoots, and the cell is as wide as the widest digit of the face, so the line
 *  never shifts sideways when a nine turns into a zero. A longer fade is available with `set(text, ms)`
 *  for something that changes rarely, such as a stat or a plan name; the clock does not use it. */
public class Roll extends View {
  String text = "";
  char[] shown = new char[0];
  char[] prevChars = new char[0];
  long[] changedAt = new long[0];
  int fadeMs = 85;
  Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  int col = 0xFFFFFFFF;
  float sizeSp = 21;
  boolean bold = true;
  /** Tests hold one frame: 0 is the start of a fade, 1 is settled. Negative means "use the clock". */
  public static float testProgress = -1;
  static final int MS_FADE = 85;

  public Roll(Context c) { super(c); }

  public void style(float sp, int color, boolean boldFace) {
    sizeSp = sp; col = color; bold = boldFace;
    p.setTypeface(U.font(getContext(), boldFace));
    p.setTextSize(U.dp(getContext(), sp));
    p.setColor(color);
    requestLayout();
    invalidate();
  }

  public void set(String s) { set(s, MS_FADE); }

  /** ms is the fade for a digit that changed; 0 means it appears at once. */
  public void set(String s, int ms) {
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
    fadeMs = Math.max(0, ms);
    text = s;
    invalidate();
  }

  public String text() { return text; }

  float progressAt(int i) {
    if (testProgress >= 0) return testProgress;
    if (fadeMs == 0 || Anim.still()) return 1f;
    long d = System.currentTimeMillis() - (i < changedAt.length ? changedAt[i] : 0);
    float t = Math.min(1f, Math.max(0f, d / (float) fadeMs));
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
    boolean running = false;
    int baseColor = p.getColor();
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      boolean digit = (ch >= '0' && ch <= '9') || (ch >= '\u0660' && ch <= '\u0669');
      float w = digit ? cell : p.measureText(String.valueOf(ch));
      char old = i < prevChars.length ? prevChars[i] : ch;
      float pr = progressAt(i);
      if (old == ch || pr >= 1f) {
        p.setColor(baseColor);
        cv.drawText(String.valueOf(ch), x, base, p);
      } else {
        // 2.3.1: the new digit is the only one drawn, so nothing is ever laid over anything else, and it
        // starts at a little under half its weight so the change reads as a settle rather than a blink.
        running = true;
        p.setColor(withAlpha(baseColor, (int) (255 * (0.45f + 0.55f * pr))));
        cv.drawText(String.valueOf(ch), x, base, p);
      }
      x += w;
    }
    p.setColor(baseColor);
    if (running && !Anim.still()) postInvalidateOnAnimation();
  }

  static int withAlpha(int color, int alpha) {
    return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
  }
}
