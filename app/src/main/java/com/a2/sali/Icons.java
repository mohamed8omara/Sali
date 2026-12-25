package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Small vector icons drawn with Canvas (the app font has no icons). */
public class Icons {
  static final int FAJR=0,SUNRISE=1,DHUHR=2,ASR=3,MAGHRIB=4,ISHA=5,GEAR=6,COMPASS=7,CAL=8,PIN=9,CLOCK=10,CHEV=11,HOME=12,BELL=13,THEME=14,PLAY=15,TRASH=16,CHECK=17,DOWNLOAD=18,STOP=19,
    WX_SUN=20,WX_PARTLY=21,WX_CLOUD=22,WX_RAIN=23,WX_SNOW=24,WX_STORM=25,WX_FOG=26,BOOK=27,SIGNAL=28,REFRESH=29,
    SOUND=30,SOUND_VIB=31,VIB=32,MUTE=33;
  static Paint st(int col,float w){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(col);return p;}
  static Paint fl(int col){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(col);return p;}
  static void rays(Canvas c,float x,float y,float r1,float r2,int n,double a0,double a1,Paint p){for(int i=0;i<n;i++){double a=a0+(a1-a0)*i/(n-1.0);c.drawLine(x+(float)Math.cos(a)*r1,y+(float)Math.sin(a)*r1,x+(float)Math.cos(a)*r2,y+(float)Math.sin(a)*r2,p);}}
  /** draws icon type centred at (x,y) in a box of size s */
  static void draw(Canvas c,int t,float x,float y,float s,int col,int acc){
    float k=s/24f;c.save();c.translate(x-12*k,y-12*k);c.scale(k,k);Paint l=st(col,1.8f),f=fl(col),a=fl(acc),as=st(acc,1.8f);
    switch(t){
      case FAJR:{c.drawLine(2,17,22,17,l);Path h=new Path();h.addArc(new RectF(7,10,17,24),180,180);c.save();c.clipRect(0,0,24,17);c.drawArc(new RectF(7,9,17,19),180,180,true,a);c.restore();rays(c,12,17,7,10,5,Math.PI*1.1,Math.PI*1.9,as);c.drawLine(7,20.5f,17,20.5f,st(col,1.4f));break;}
      case SUNRISE:{c.drawLine(2,17,22,17,l);c.save();c.clipRect(0,0,24,17);c.drawArc(new RectF(6.5f,10.5f,17.5f,21.5f),180,180,true,a);c.restore();rays(c,12,17,7.5f,10.5f,5,Math.PI*1.1,Math.PI*1.9,as);Path ar=new Path();ar.moveTo(12,6.5f);ar.lineTo(12,2.5f);ar.moveTo(10,4.4f);ar.lineTo(12,2.4f);ar.lineTo(14,4.4f);c.drawPath(ar,l);break;}
      case DHUHR:{c.drawCircle(12,12,4.3f,a);rays(c,12,12,6.8f,9.6f,8,0,Math.PI*2*7/8,as);break;}
      case ASR:{c.drawCircle(9,9,3.6f,a);rays(c,9,9,5.6f,8f,8,0,Math.PI*2*7/8,as);Path cl=new Path();cl.moveTo(7,20);cl.cubicTo(3,20,3,14.5f,7.5f,14.5f);cl.cubicTo(8.5f,11,14.5f,11,15.5f,14.8f);cl.cubicTo(20.5f,14.6f,21,20,17,20);cl.close();c.drawPath(cl,fl(Color.argb(235,Color.red(col),Color.green(col),Color.blue(col))));break;}
      case MAGHRIB:{Path m=new Path();m.moveTo(5,21);m.lineTo(5,15);m.cubicTo(5,9,10,8,12,3.5f);m.cubicTo(14,8,19,9,19,15);m.lineTo(19,21);m.close();c.drawPath(m,f);c.drawRect(2,20,22,21.8f,f);c.drawRect(1.3f,10,3.3f,21,f);c.drawRect(20.7f,10,22.7f,21,f);Path t1=new Path();t1.moveTo(1.3f,10);t1.lineTo(2.3f,6.5f);t1.lineTo(3.3f,10);c.drawPath(t1,f);Path t2=new Path();t2.moveTo(20.7f,10);t2.lineTo(21.7f,6.5f);t2.lineTo(22.7f,10);c.drawPath(t2,f);break;}
      case ISHA:{Path m=new Path();m.addCircle(11,12,8,Path.Direction.CW);Path cut=new Path();cut.addCircle(15,9.5f,7,Path.Direction.CW);m.op(cut,Path.Op.DIFFERENCE);c.drawPath(m,f);c.drawCircle(19,16,1.3f,a);c.drawCircle(16,4.5f,1f,a);break;}
      case GEAR:{Paint g=st(col,1.9f);c.drawCircle(12,12,3.3f,g);for(int i=0;i<8;i++){double an=Math.PI/4*i;c.drawLine(12+(float)Math.cos(an)*6.3f,12+(float)Math.sin(an)*6.3f,12+(float)Math.cos(an)*9f,12+(float)Math.sin(an)*9f,st(col,3.4f));}c.drawCircle(12,12,6.4f,g);break;}
      case COMPASS:{c.drawCircle(12,12,9.5f,l);Path n=new Path();n.moveTo(15.8f,8.2f);n.lineTo(13.6f,13.6f);n.lineTo(8.2f,15.8f);n.lineTo(10.4f,10.4f);n.close();c.drawPath(n,a);c.drawCircle(12,12,1.1f,fl(col));for(int i=0;i<4;i++){double an=Math.PI/2*i;c.drawLine(12+(float)Math.cos(an)*8.2f,12+(float)Math.sin(an)*8.2f,12+(float)Math.cos(an)*9.4f,12+(float)Math.sin(an)*9.4f,l);}break;}
      case CAL:{c.drawRoundRect(new RectF(3,5,21,21),3,3,l);c.drawLine(3,10,21,10,l);c.drawLine(8,3,8,7,l);c.drawLine(16,3,16,7,l);for(int i=0;i<3;i++)for(int j=0;j<2;j++)c.drawCircle(8+i*4,13.5f+j*3.4f,0.9f,f);break;}
      case PIN:{Path p=new Path();p.moveTo(12,21);p.cubicTo(6,14,5,12,5,9.5f);p.cubicTo(5,5.5f,8,3,12,3);p.cubicTo(16,3,19,5.5f,19,9.5f);p.cubicTo(19,12,18,14,12,21);p.close();c.drawPath(p,f);c.drawCircle(12,9.5f,2.6f,fl(acc));break;}
      case CLOCK:{c.drawCircle(12,12,9,l);c.drawLine(12,7,12,12.4f,l);c.drawLine(12,12.4f,15.4f,14.4f,l);break;}
      case CHEV:{Path p=new Path();p.moveTo(15,5);p.lineTo(8,12);p.lineTo(15,19);c.drawPath(p,st(col,2.2f));break;}
      case HOME:{Path m=new Path();m.moveTo(5,21);m.lineTo(5,14);m.cubicTo(5,9,10,8,12,3);m.cubicTo(14,8,19,9,19,14);m.lineTo(19,21);m.close();c.drawPath(m,f);break;}
      case THEME:{c.drawCircle(12,12,9,l);c.drawArc(new RectF(3,3,21,21),-90,180,true,f);break;}
      case PLAY:{Path p=new Path();p.moveTo(8.5f,5.5f);p.lineTo(19,12);p.lineTo(8.5f,18.5f);p.close();c.drawPath(p,f);break;}
      case TRASH:{c.drawLine(4,6.5f,20,6.5f,l);c.drawLine(9.5f,3.5f,14.5f,3.5f,l);Path bd=new Path();bd.moveTo(6.5f,6.5f);bd.lineTo(7.6f,20);bd.lineTo(16.4f,20);bd.lineTo(17.5f,6.5f);c.drawPath(bd,l);c.drawLine(10.4f,10,10.8f,16.6f,l);c.drawLine(13.6f,10,13.2f,16.6f,l);break;}
      case STOP:{c.drawRoundRect(new android.graphics.RectF(6.5f,6.5f,17.5f,17.5f),2f,2f,f);break;}
      case CHECK:{Path ck=new Path();ck.moveTo(4.5f,12.5f);ck.lineTo(9.5f,17.5f);ck.lineTo(19.5f,6.5f);c.drawPath(ck,st(col,2.4f));break;}
      case DOWNLOAD:{c.drawLine(12,3.5f,12,14.5f,l);Path aw=new Path();aw.moveTo(7.5f,10.5f);aw.lineTo(12,15);aw.lineTo(16.5f,10.5f);c.drawPath(aw,l);c.drawLine(5,19.5f,19,19.5f,l);break;}
      case BELL:{Path b=new Path();b.moveTo(5,17);b.cubicTo(7,15,7,13,7,10);b.cubicTo(7,6.5f,9.5f,5,12,5);b.cubicTo(14.5f,5,17,6.5f,17,10);b.cubicTo(17,13,17,15,19,17);b.close();c.drawPath(b,f);c.drawCircle(12,19.5f,1.8f,f);break;}
      // 1.11.3: the weather glyphs. The sun is the accent, the cloud is the text colour, and rain, snow and
      // the bolt take the accent so they read on any theme.
      case WX_SUN:{c.drawCircle(12,12,4.6f,a);rays(c,12,12,7.2f,9.8f,8,0,Math.PI*2*7/8,as);break;}
      case WX_PARTLY:{c.drawCircle(9,8.5f,3.4f,a);rays(c,9,8.5f,5.2f,7.4f,8,0,Math.PI*2*7/8,as);
        Path cl=new Path();cl.moveTo(6,20);cl.cubicTo(2,20,2,14.5f,6.5f,14.5f);cl.cubicTo(7.5f,11,13.5f,11,14.5f,14.8f);cl.cubicTo(19.5f,14.6f,20,20,16,20);cl.close();c.drawPath(cl,f);break;}
      case WX_CLOUD:{Path cl=new Path();cl.moveTo(5,19);cl.cubicTo(1.5f,19,1.5f,13.5f,6,13.5f);cl.cubicTo(7,9.5f,13.5f,9.5f,14.5f,13.6f);cl.cubicTo(19.5f,13.4f,20.5f,19,16,19);cl.close();c.drawPath(cl,f);break;}
      case WX_RAIN:{Path cl=new Path();cl.moveTo(5,15);cl.cubicTo(1.5f,15,1.5f,9.5f,6,9.5f);cl.cubicTo(7,5.5f,13.5f,5.5f,14.5f,9.6f);cl.cubicTo(19.5f,9.4f,20.5f,15,16,15);cl.close();c.drawPath(cl,f);
        Paint rp=st(acc,1.8f);c.drawLine(8,17.2f,7,21,rp);c.drawLine(12,17.2f,11,21,rp);c.drawLine(16,17.2f,15,21,rp);break;}
      case WX_SNOW:{Path cl=new Path();cl.moveTo(5,15);cl.cubicTo(1.5f,15,1.5f,9.5f,6,9.5f);cl.cubicTo(7,5.5f,13.5f,5.5f,14.5f,9.6f);cl.cubicTo(19.5f,9.4f,20.5f,15,16,15);cl.close();c.drawPath(cl,f);
        Paint sp=fl(acc);c.drawCircle(8,18.4f,1.3f,sp);c.drawCircle(12,20.4f,1.3f,sp);c.drawCircle(16,18.4f,1.3f,sp);break;}
      case WX_STORM:{Path cl=new Path();cl.moveTo(5,14);cl.cubicTo(1.5f,14,1.5f,8.5f,6,8.5f);cl.cubicTo(7,4.5f,13.5f,4.5f,14.5f,8.6f);cl.cubicTo(19.5f,8.4f,20.5f,14,16,14);cl.close();c.drawPath(cl,f);
        Path b=new Path();b.moveTo(12.8f,15);b.lineTo(9.4f,20.4f);b.lineTo(11.7f,20.4f);b.lineTo(10.6f,23.4f);b.lineTo(14.6f,18.6f);b.lineTo(12.2f,18.6f);b.close();c.drawPath(b,a);break;}
      case SIGNAL:{Paint b=st(col,2.2f);
        c.drawLine(6,19.5f,6,15,b);c.drawLine(12,19.5f,12,11,b);c.drawLine(18,19.5f,18,6.5f,b);break;}
      case REFRESH:{Paint rp=st(col,2.1f);
        c.drawArc(new RectF(4.5f,4.5f,19.5f,19.5f),-55,285,false,rp);
        Path rh=new Path();rh.moveTo(15.6f,3.4f);rh.lineTo(19.9f,5.1f);rh.lineTo(17.2f,8.8f);c.drawPath(rh,rp);break;}
      // 2.2.6: the four states of a prayer's alert, so the row's chip shows its state as a symbol
      case SOUND:{Path sp=new Path();sp.moveTo(3.6f,9.4f);sp.lineTo(7.2f,9.4f);sp.lineTo(11.6f,5.4f);
        sp.lineTo(11.6f,18.6f);sp.lineTo(7.2f,14.6f);sp.lineTo(3.6f,14.6f);sp.close();c.drawPath(sp,f);
        Paint w1=st(col,1.8f);c.drawArc(new RectF(11.6f,7.8f,17.4f,16.2f),-58,116,false,w1);break;}
      case SOUND_VIB:{Path sp=new Path();sp.moveTo(3.4f,9.4f);sp.lineTo(7,9.4f);sp.lineTo(11.2f,5.4f);
        sp.lineTo(11.2f,18.6f);sp.lineTo(7,14.6f);sp.lineTo(3.4f,14.6f);sp.close();c.drawPath(sp,f);
        Paint w2=st(col,1.7f);c.drawArc(new RectF(11.2f,8.2f,16.4f,15.8f),-58,116,false,w2);
        c.drawArc(new RectF(13.6f,6.6f,20.2f,17.4f),-52,104,false,w2);break;}
      case VIB:{c.drawRoundRect(new RectF(8.8f,3.6f,15.2f,20.4f),2.2f,2.2f,l);
        Paint v=st(acc,1.7f);
        c.drawLine(5.4f,8,3.6f,8,v);c.drawLine(5.4f,12,3.6f,12,v);c.drawLine(5.4f,16,3.6f,16,v);
        c.drawLine(18.6f,8,20.4f,8,v);c.drawLine(18.6f,12,20.4f,12,v);c.drawLine(18.6f,16,20.4f,16,v);
        c.drawLine(12,17.4f,12,17.6f,st(col,1.6f));break;}
      case MUTE:{Path sp=new Path();sp.moveTo(3.6f,9.4f);sp.lineTo(7.2f,9.4f);sp.lineTo(11.6f,5.4f);
        sp.lineTo(11.6f,18.6f);sp.lineTo(7.2f,14.6f);sp.lineTo(3.6f,14.6f);sp.close();c.drawPath(sp,f);
        Paint sl=st(acc,2f);c.drawLine(13.2f,8.4f,19.4f,16.4f,sl);break;}
      case BOOK:{Path bk=new Path();
        bk.moveTo(12,6.6f);bk.cubicTo(9.2f,4.6f,5.4f,4.6f,3.6f,6.1f);bk.lineTo(3.6f,18.6f);
        bk.cubicTo(5.4f,17.1f,9.2f,17.1f,12,19.1f);bk.cubicTo(14.8f,17.1f,18.6f,17.1f,20.4f,18.6f);
        bk.lineTo(20.4f,6.1f);bk.cubicTo(18.6f,4.6f,14.8f,4.6f,12,6.6f);bk.close();
        c.drawPath(bk,st(col,1.6f));c.drawLine(12,6.6f,12,19.1f,st(col,1.4f));break;}
      case WX_FOG:{Paint fp=st(col,2f);c.drawLine(4,8.5f,20,8.5f,fp);c.drawLine(6,13f,18,13f,fp);c.drawLine(4,17.5f,16,17.5f,fp);break;}
    }
    c.restore();
  }
  static class V extends View{int type,col,acc;float sz;
    V(Context c,int t,float dp,int col,int acc){super(c);type=t;this.col=col;this.acc=acc;sz=U.dp(c,dp);}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension((int)sz,(int)sz);}
    @Override protected void onDraw(Canvas c){Icons.draw(c,type,sz/2,sz/2,sz,col,acc);}
  }
}
