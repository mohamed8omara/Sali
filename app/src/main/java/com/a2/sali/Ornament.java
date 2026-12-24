package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.HashMap;

/** 1.12.0: the decorative layer of the identity he sent — a faint Islamic star pattern, the mosque
 *  skyline, the rounded card with a thin gold edge, the gold divider and the pills.
 *  Everything is drawn in code (the app ships no bitmaps) and the pattern is cached per size. */
public class Ornament {
  static HashMap<String,Bitmap> cache=new HashMap<>();

  /** One 8-point star, the pattern's unit. */
  static void star(Canvas cv,float x,float y,float r,Paint p){
    Path path=new Path();
    for(int i=0;i<16;i++){
      double a=Math.PI*2*i/16;
      float rr=(i%2==0)?r:r*0.42f;
      float px=x+(float)Math.cos(a)*rr,py=y+(float)Math.sin(a)*rr;
      if(i==0)path.moveTo(px,py);else path.lineTo(px,py);
    }
    path.close();cv.drawPath(path,p);
  }

  /** A seamless tile: the page colour with the star grid at very low contrast. */
  static Bitmap tile(Context c,int bg,int ink){
    String k="t"+bg+"_"+ink;
    Bitmap b=cache.get(k);
    if(b!=null)return b;
    int s=U.dp(c,84);
    b=Bitmap.createBitmap(s,s,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);cv.drawColor(bg);
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(Math.max(1f,U.dp(c,0.7f)));p.setColor(ink);
    float q=s/2f;
    star(cv,q,q,q*0.56f,p);
    star(cv,0,0,q*0.56f,p);star(cv,s,0,q*0.56f,p);star(cv,0,s,q*0.56f,p);star(cv,s,s,q*0.56f,p);
    // a small diamond between the stars keeps the weave from looking like a grid of dots
    Paint d=new Paint(Paint.ANTI_ALIAS_FLAG);d.setColor(ink);
    cv.drawCircle(0,q,q*0.045f,d);cv.drawCircle(s,q,q*0.045f,d);cv.drawCircle(q,0,q*0.045f,d);cv.drawCircle(q,s,q*0.045f,d);
    if(cache.size()>24)cache.clear();
    cache.put(k,b);
    return b;
  }

  /** The page backdrop: the page colour, the faint pattern over it, tiled. */
  static Drawable page(Context c,U.Th th){
    BitmapDrawable d=new BitmapDrawable(c.getResources(),tile(c,th.bg,U.alpha(th.gold,th.dark?0x0E:0x0B)));
    d.setTileModeXY(Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
    return d;
  }

  /** A mosque skyline (domes, two minarets, a crescent) drawn along the bottom edge of [w,h]. */
  static void skyline(Canvas cv,float w,float h,int col){
    Paint f=new Paint(Paint.ANTI_ALIAS_FLAG);f.setColor(col);
    float base=h;
    // two domes
    domeShape(cv,f,w*0.62f,base,w*0.20f,h*0.52f);
    domeShape(cv,f,w*0.86f,base,w*0.12f,h*0.34f);
    // minarets
    minaretShape(cv,f,w*0.40f,base,w*0.028f,h*0.92f);
    minaretShape(cv,f,w*0.74f,base,w*0.022f,h*0.72f);
    // low front wall
    cv.drawRect(w*0.30f,base-h*0.16f,w,base,f);
    // crescent and star in the sky above the small dome
    float mx=w*0.80f,my=base-h*0.74f,mr=h*0.10f;
    Path m=new Path();m.addCircle(mx,my,mr,Path.Direction.CW);
    Path cut=new Path();cut.addCircle(mx+mr*0.42f,my-mr*0.30f,mr*0.92f,Path.Direction.CW);
    m.op(cut,Path.Op.DIFFERENCE);cv.drawPath(m,f);
    star(cv,w*0.90f,base-h*0.86f,h*0.035f,f);
  }
  static void domeShape(Canvas cv,Paint f,float cx,float base,float r,float hh){
    Path d=new Path();
    d.moveTo(cx-r,base);d.lineTo(cx-r,base-hh*0.42f);
    d.cubicTo(cx-r*1.06f,base-hh*0.86f,cx-r*0.44f,base-hh*0.99f,cx,base-hh);
    d.cubicTo(cx+r*0.44f,base-hh*0.99f,cx+r*1.06f,base-hh*0.86f,cx+r,base-hh*0.42f);
    d.lineTo(cx+r,base);d.close();
    cv.drawPath(d,f);
    cv.drawRect(cx-r*1.10f,base-hh*0.46f,cx+r*1.10f,base-hh*0.38f,f);
    // finial
    cv.drawRect(cx-r*0.03f,base-hh*1.14f,cx+r*0.03f,base-hh*1.0f,f);
  }
  static void minaretShape(Canvas cv,Paint f,float cx,float base,float r,float hh){
    cv.drawRect(cx-r,base-hh*0.78f,cx+r,base,f);
    cv.drawRect(cx-r*1.9f,base-hh*0.80f,cx+r*1.9f,base-hh*0.76f,f);
    cv.drawRect(cx-r*0.72f,base-hh*0.96f,cx+r*0.72f,base-hh*0.80f,f);
    cv.drawRect(cx-r*1.5f,base-hh*0.97f,cx+r*1.5f,base-hh*0.94f,f);
    Path c=new Path();
    c.moveTo(cx-r*0.85f,base-hh*0.96f);
    c.cubicTo(cx-r*0.7f,base-hh*1.06f,cx-r*0.2f,base-hh*1.12f,cx,base-hh*1.18f);
    c.cubicTo(cx+r*0.2f,base-hh*1.12f,cx+r*0.7f,base-hh*1.06f,cx+r*0.85f,base-hh*0.96f);
    c.close();cv.drawPath(c,f);
  }

  /** The rounded card of the new identity: a lifted surface, a faint pattern, a thin gold edge. */
  static class Plate extends FrameLayout{
    U.Th th;boolean hero;float radius;int[] cols;
    Plate(Context c,U.Th t,boolean hero){
      super(c);th=t;this.hero=hero;radius=U.dp(c,26);setWillNotDraw(false);
    }
    /** Overrides the surface with a pair of colours (the next-prayer card keeps the user's palette). */
    void setColors(int a,int b){cols=new int[]{a,b};invalidate();}
    Path shape(int w,int h){
      Path p=new Path();p.addRoundRect(new RectF(0,0,w,h),radius,radius,Path.Direction.CW);return p;
    }
    @Override protected void onDraw(Canvas cv){
      int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
      Path p=shape(w,h);
      Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
      int c0=cols!=null?cols[0]:th.card2,c1=cols!=null?cols[1]:th.card;
      fill.setShader(new LinearGradient(0,0,0,h,c0,c1,Shader.TileMode.CLAMP));
      cv.drawPath(p,fill);
      cv.save();cv.clipPath(p);
      if(hero){
        Paint soft=new Paint(Paint.ANTI_ALIAS_FLAG);
        soft.setShader(new RadialGradient(w*0.72f,0,U.dp(getContext(),170),U.alpha(th.gold,th.dark?0x2A:0x1E),U.alpha(th.gold,0),Shader.TileMode.CLAMP));
        cv.drawRect(0,0,w,h,soft);
        skyline(cv,w,h,U.alpha(th.gold,th.dark?0x14:0x1C));
      }else{
        Bitmap t=tile(getContext(),0x00000000,U.alpha(th.gold,th.dark?0x10:0x0C));
        Paint pt=new Paint();pt.setShader(new BitmapShader(t,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT));
        cv.drawRect(0,0,w,h,pt);
      }
      cv.restore();
      Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);edge.setStyle(Paint.Style.STROKE);
      edge.setStrokeWidth(Math.max(1f,U.dp(getContext(),1f)));edge.setColor(th.edge);
      Path in=new Path();float i=edge.getStrokeWidth()/2f;
      in.addRoundRect(new RectF(i,i,w-i,h-i),radius-i,radius-i,Path.Direction.CW);
      cv.drawPath(in,edge);
    }
  }

  /** The thin gold rule with a diamond in the middle that sits under the date. */
  static class Rule extends View{
    U.Th th;Rule(Context c,U.Th t){super(c);th=t;}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),U.dp(getContext(),12));}
    @Override protected void onDraw(Canvas cv){
      float w=getWidth(),y=getHeight()/2f,gap=U.dp(getContext(),9),g=U.dp(getContext(),4);
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(U.alpha(th.gold,0x66));p.setStrokeWidth(Math.max(1f,U.dp(getContext(),0.9f)));
      cv.drawLine(U.dp(getContext(),2),y,w/2f-gap,y,p);
      cv.drawLine(w/2f+gap,y,w-U.dp(getContext(),2),y,p);
      Paint f=new Paint(Paint.ANTI_ALIAS_FLAG);f.setColor(U.alpha(th.gold,0xB0));
      Path d=new Path();d.moveTo(w/2f,y-g);d.lineTo(w/2f+g,y);d.lineTo(w/2f,y+g);d.lineTo(w/2f-g,y);d.close();
      cv.drawPath(d,f);
      cv.drawCircle(w/2f-gap*2.4f,y,g*0.45f,f);cv.drawCircle(w/2f+gap*2.4f,y,g*0.45f,f);
    }
  }

  /** A round icon badge: a tinted circle with the icon inside, as on every row of his screenshots. */
  static class Badge extends FrameLayout{
    U.Th th;int icon;boolean filled;float size;
    Badge(Context c,U.Th t,int icon,float dp,boolean filled){
      super(c);th=t;this.icon=icon;this.filled=filled;size=U.dp(c,dp);
      setWillNotDraw(false);
      int inner=icon<0?0:1;
      if(inner==1){
        Icons.V v=new Icons.V(c,icon,dp*0.52f,filled?th.onAccent:th.gold,filled?th.onAccent:th.gold);
        addView(v,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
      }
    }
    @Override protected void onMeasure(int w,int h){
      int s=(int)size;int ex=MeasureSpec.makeMeasureSpec(s,MeasureSpec.EXACTLY);
      super.onMeasure(ex,ex);setMeasuredDimension(s,s);
    }
    @Override protected void onDraw(Canvas cv){
      float s=Math.min(getWidth(),getHeight()),cx=s/2f,cy=s/2f;
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      if(filled){p.setColor(th.gold);cv.drawCircle(cx,cy,cx,p);}
      else{
        p.setColor(U.alpha(th.gold,th.dark?0x24:0x1C));cv.drawCircle(cx,cy,cx,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,U.dp(getContext(),0.9f)));
        p.setColor(U.alpha(th.gold,th.dark?0x66:0x59));cv.drawCircle(cx,cy,cx-p.getStrokeWidth()/2f,p);
      }
    }
  }

  /** A pill button. `filled` is the gold one, the outline one is the quiet action. */
  static LinearLayout pill(Context c,U.Th th,String label,boolean filled,int icon){
    LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER);
    int ph=U.dp(c,14),pv=U.dp(c,9);l.setPadding(ph,pv,ph,pv);
    GradientDrawable g=new GradientDrawable();g.setCornerRadius(U.dp(c,40));
    // 2.2.5: on the light page the outline pill takes the deeper gold, so its label reads
    int goldPill=th.dark?th.gold:th.goldText;
    if(filled){g.setColor(th.gold);}
    else{g.setColor(th.dark?U.alpha(0xFFFFFF,0x0D):0x00000000);g.setStroke(Math.max(1,U.dp(c,1)),U.alpha(goldPill,th.dark?0x77:0x88));}
    l.setBackground(g);
    int fg=filled?th.onAccent:goldPill;
    if(icon>=0){Icons.V v=new Icons.V(c,icon,15,fg,fg);l.addView(v);
      TextView t=U.tv(c,th,label,13,fg,true);t.setPadding(U.dp(c,6),0,0,0);t.setSingleLine(true);l.addView(t);}
    else{TextView t=U.tv(c,th,label,13,fg,true);t.setSingleLine(true);l.addView(t);}
    return l;
  }
}
