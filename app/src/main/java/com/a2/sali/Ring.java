package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.view.View;

/** The countdown dial of the home card: a gold arc that fills as the interval runs out, a dot riding the
 *  arc's tip, and the remaining time inside in fixed-width digit slots so the line never jitters.
 *  The arc starts at the top and moves clockwise. */
public class Ring extends View{
  U.Th th;String text="00:00:00",caption="";
  float frac=0,digitsDp=38,captionDp=9;int ink=0xFFF6F1E3,inkSub=0x99F6F1E3;
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Ring(Context c,U.Th t){super(c);th=t;p.setTypeface(U.font(c,false));}
  void set(String text,float frac){this.text=text;this.frac=Math.max(0,Math.min(1,frac));invalidate();}
  void setCaption(String s){caption=s;invalidate();}
  /** The text colours of the surface the dial sits on (the next-prayer card keeps its own palette). */
  void setInk(int text,int sub){ink=text;inkSub=sub;invalidate();}
  void setDigitSize(float dp){digitsDp=dp;invalidate();}
  @Override protected void onMeasure(int w,int h){
    int s=MeasureSpec.getSize(w);
    if(MeasureSpec.getMode(w)==MeasureSpec.UNSPECIFIED)s=U.dp(getContext(),200);
    setMeasuredDimension(s,s);
  }
  @Override protected void onDraw(Canvas cv){
    int w=getWidth(),h=getHeight();float size=Math.min(w,h);
    float stroke=U.dp(getContext(),9),r=size/2f-stroke/2f-U.dp(getContext(),2);
    float cx=w/2f,cy=h/2f;
    // the ring the arc runs on
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke);
    p.setColor(U.alpha(th.dark?th.gold:th.goldText,0x38));
    cv.drawCircle(cx,cy,r,p);
    p.setStyle(Paint.Style.FILL);
    // 2.2.4: the dial sits on a light card in the light themes, so its inner wash is white there
    int inkSum=Color.red(ink)+Color.green(ink)+Color.blue(ink);
    p.setColor(U.alpha(inkSum<384?0xFFFFFF:0x000000,inkSum<384?0x3D:0x26));
    cv.drawCircle(cx,cy,r-stroke*0.9f,p);
    // progress: from the top, clockwise
    RectF box=new RectF(cx-r,cy-r,cx+r,cy+r);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.ROUND);
    float sweep=360f*frac;
    if(sweep>0.6f){
      p.setColor(U.alpha(th.gold,0x33));p.setStrokeWidth(stroke+U.dp(getContext(),7));
      cv.drawArc(box,-90f,Math.min(359.4f,sweep),false,p);
      p.setColor(th.gold);p.setStrokeWidth(stroke);
      cv.drawArc(box,-90f,Math.min(359.4f,sweep),false,p);
    }
    // the tip dot
    double a=Math.toRadians(-90+sweep);
    float dx=cx+(float)Math.cos(a)*r,dy=cy+(float)Math.sin(a)*r;
    p.setStyle(Paint.Style.FILL);
    p.setColor(0xFFFBF6E8);
    cv.drawCircle(dx,dy,stroke*0.52f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(U.dp(getContext(),1.2f));p.setColor(th.gold);
    cv.drawCircle(dx,dy,stroke*0.52f,p);
    // digits, one fixed slot each so nothing shifts as the seconds change
    p.setStyle(Paint.Style.FILL);p.setShader(null);
    float ts=U.dp(getContext(),digitsDp);
    // 2.2.5: the digits stay in the app's own face, the one the date above the dial is set in. Its Arabic
    // zero is a diamond, so a round dot is drawn in its place below.
    p.setTextSize(ts);p.setTypeface(U.font(getContext(),false));p.setTextAlign(Paint.Align.CENTER);
    float slot=0;
    for(int i=0;i<text.length();i++){char ch=text.charAt(i);if(ch==':')continue;slot=Math.max(slot,p.measureText(String.valueOf(ch)));}
    float sep=slot*0.34f,total=0;
    for(int i=0;i<text.length();i++)total+=text.charAt(i)==':'?sep:slot;
    float x=cx-total/2f;
    Paint.FontMetrics fm=p.getFontMetrics();
    float baseline=cy-(fm.ascent+fm.descent)/2f-(caption.length()==0?0:U.dp(getContext(),captionDp)*0.85f);
    for(int i=0;i<text.length();i++){
      char ch=text.charAt(i);float wslot=ch==':'?sep:slot;
      if(ch==':'){ // the font's colon sits high and wide; two small dots read better at this size
        p.setColor(U.alpha(th.gold,0xCC));
        cv.drawCircle(x+wslot/2f,baseline-ts*0.50f,ts*0.05f,p);
        cv.drawCircle(x+wslot/2f,baseline-ts*0.30f,ts*0.05f,p);
      }else if(ch=='\u0660'){ // the app font draws its Arabic zero as a diamond; a round dot is the shape a zero has
        p.setColor(ink);
        cv.drawCircle(x+wslot/2f,baseline-ts*0.33f,ts*0.062f,p);
      }else{
        p.setColor(ink);
        cv.drawText(String.valueOf(ch),x+wslot/2f,baseline,p);
      }
      x+=wslot;
    }
    if(caption.length()>0){
      Paint c2=new Paint(Paint.ANTI_ALIAS_FLAG);c2.setTypeface(U.font(getContext(),false));
      c2.setTextSize(U.dp(getContext(),captionDp+1.2f));c2.setTextAlign(Paint.Align.CENTER);
      c2.setColor(U.alpha(ink,0xCC));
      cv.drawText(caption,cx,baseline+U.dp(getContext(),captionDp)*1.9f,c2);
    }
  }
}
