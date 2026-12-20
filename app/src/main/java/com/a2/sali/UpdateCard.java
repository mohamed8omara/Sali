package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
/** 1.12.2: the update download as a rounded card with a circular progress ring and the percentage inside it. */
public class UpdateCard {
  final Context c;final U.Th th;
  final LinearLayout root;final Arc arc;final TextView pct,cap,title,sub;
  /** Draws the ring: a quiet track and a gold arc that runs from the top clockwise. */
  static class Arc extends View{
    final U.Th th;final Context c;float frac;
    Arc(Context c,U.Th th){super(c);this.c=c;this.th=th;}
    void set(float f){frac=Math.max(0f,Math.min(1f,f));invalidate();}
    @Override protected void onDraw(Canvas cv){
      int w=getWidth(),h=getHeight();float pad=U.dp(c,5);float sw=U.dp(c,7);
      RectF r=new RectF(pad,pad,w-pad,h-pad);
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(sw);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(U.alpha(th.text,th.dark?0x22:0x1C));cv.drawArc(r,0,360,false,p);
      if(frac>0){
        Paint gl=new Paint(Paint.ANTI_ALIAS_FLAG);gl.setStyle(Paint.Style.STROKE);gl.setStrokeWidth(sw+U.dp(c,5));gl.setStrokeCap(Paint.Cap.ROUND);
        gl.setColor(U.alpha(th.gold,0x33));cv.drawArc(r,-90,360f*frac,false,gl);
        p.setColor(th.gold);cv.drawArc(r,-90,360f*frac,false,p);
        double a=Math.toRadians(-90+360f*frac);float cx=(float)(r.centerX()+Math.cos(a)*r.width()/2f),cy=(float)(r.centerY()+Math.sin(a)*r.height()/2f);
        Paint d=new Paint(Paint.ANTI_ALIAS_FLAG);d.setColor(th.gold);cv.drawCircle(cx,cy,sw*0.85f,d);
        Paint dc=new Paint(Paint.ANTI_ALIAS_FLAG);dc.setColor(0xFFFFFFFF);cv.drawCircle(cx,cy,sw*0.4f,dc);
      }
    }
  }
  UpdateCard(Context c,U.Th th,String version){
    this.c=c;this.th=th;
    root=U.col(c);
    root.setLayoutDirection(Prefs.ar(c)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
    GradientDrawable bg=new GradientDrawable();bg.setColor(th.card);bg.setCornerRadius(U.dp(c,22));
    bg.setStroke(Math.max(1,U.dp(c,1)),U.alpha(th.gold,th.dark?0x44:0x3A));
    root.setBackground(bg);root.setPadding(U.dp(c,20),U.dp(c,18),U.dp(c,20),U.dp(c,20));
    LinearLayout head=U.row(c);
    head.addView(new Ornament.Badge(c,th,Icons.DOWNLOAD,32,true),new LinearLayout.LayoutParams(-2,-2));
    LinearLayout tx=U.col(c);tx.setPadding(U.dp(c,10),0,0,0);
    title=U.tv(c,th,Prefs.t(c,"تحديث صَلِّ","SALI update"),15,th.text,true);tx.addView(title);
    sub=U.tv(c,th,version,11,th.sub,false);sub.setPadding(0,U.dp(c,2),0,0);tx.addView(sub);
    head.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
    root.addView(head);
    FrameLayout box=new FrameLayout(c);
    arc=new Arc(c,th);
    box.addView(arc,new FrameLayout.LayoutParams(-1,-1));
    pct=U.tv(c,th,"0%",20,th.text,true);pct.setGravity(Gravity.CENTER);
    box.addView(pct,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
    LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(U.dp(c,120),U.dp(c,120));
    bl.gravity=Gravity.CENTER_HORIZONTAL;bl.topMargin=U.dp(c,14);
    root.addView(box,bl);
    cap=U.tv(c,th,Prefs.t(c,"بيتنزّل التحديث…","Downloading the update…"),12,th.sub,false);
    cap.setGravity(Gravity.CENTER);cap.setPadding(0,U.dp(c,12),0,0);root.addView(cap);
  }
  /** The percentage as the download reports it. */
  void set(int p){
    int v=Math.max(0,Math.min(100,p));
    arc.set(v/100f);pct.setText(v+"%");cap.setText(Prefs.t(c,"بيتنزّل التحديث…","Downloading the update…"));
  }
  /** The file is here: the ring closes, the caption says it is ready. */
  void done(){
    arc.set(1f);pct.setText("100%");pct.setTextColor(th.gold);
    cap.setText(Prefs.t(c,"خلص التحميل، جاهز للتثبيت","Downloaded, ready to install"));cap.setTextColor(th.gold);
  }
  /** Something stopped it; the card says so and stays for the retry message. */
  void failed(){
    pct.setTextColor(th.sub);cap.setText(Prefs.t(c,"التنزيل ما كملش","The download did not finish"));cap.setTextColor(th.sub);
  }
}
