package com.a2.sali;
import android.graphics.*;
import java.util.Random;
/** Hand-drawn (code) mosque scene. phase: 0 dawn, 1 day, 2 sunset, 3 night. */
public class Scene {
  static class P{int top,mid,bot,glow,body,shade,dome,domeShade,rim,win,far,far2,tree,tree2,ground;float stars;boolean sun,moon;}
  static P pal(int ph){
    P p=new P();
    switch(ph){
      case 0:p.top=0xFF141F45;p.mid=0xFF5B5391;p.bot=0xFFF3A77C;p.glow=0xFFFFC796;p.body=0xFF8A7A8E;p.shade=0xFF2C2F50;p.dome=0xFF5E6C92;p.domeShade=0xFF272C4D;p.rim=0xFFFFD2A6;p.win=0xFFFFE2A8;p.far=0xFF7F6A8E;p.far2=0xFF9C7F92;p.tree=0xFF1B2A3A;p.tree2=0xFF2B3B4A;p.ground=0xFF1A2236;p.stars=0.45f;p.sun=false;p.moon=true;break;
      case 1:p.top=0xFF2E7FD6;p.mid=0xFF72B6EC;p.bot=0xFFDDF1FF;p.glow=0xFFFFF6D6;p.body=0xFFEFE7D2;p.shade=0xFFB3A98F;p.dome=0xFF4E9C94;p.domeShade=0xFF2D6B69;p.rim=0xFFFFFFFF;p.win=0xFF3D6F8E;p.far=0xFFB6CDE0;p.far2=0xFF9EBBD4;p.tree=0xFF2E6B3B;p.tree2=0xFF3F8449;p.ground=0xFF5C7F4A;p.stars=0;p.sun=true;p.moon=false;break;
      case 2:p.top=0xFF252A66;p.mid=0xFFC4547A;p.bot=0xFFFFAA4D;p.glow=0xFFFFC46B;p.body=0xFFF1BE8C;p.shade=0xFF6F4560;p.dome=0xFFD08B6B;p.domeShade=0xFF5A3558;p.rim=0xFFFFE2A8;p.win=0xFF5A3558;p.far=0xFFB36A83;p.far2=0xFFD28A7E;p.tree=0xFF2A2340;p.tree2=0xFF3C2E4D;p.ground=0xFF3B2B44;p.stars=0.12f;p.sun=true;p.moon=false;break;
      default:p.top=0xFF040918;p.mid=0xFF0B1A3A;p.bot=0xFF1F3C63;p.glow=0xFF5E8FC6;p.body=0xFF3C5478;p.shade=0xFF0D1730;p.dome=0xFF31527E;p.domeShade=0xFF0A1530;p.rim=0xFF8DB7E8;p.win=0xFFFFD27A;p.far=0xFF18294A;p.far2=0xFF223A62;p.tree=0xFF081224;p.tree2=0xFF0E1C34;p.ground=0xFF0A1226;p.stars=1f;p.sun=false;p.moon=true;
    }
    return p;
  }
  static int phaseNow(android.content.Context c){
    String m=Prefs.s(c,"scene","auto");
    switch(m){case "dawn":return 0;case "day":return 1;case "sunset":return 2;case "night":return 3;}
    long now=Engine.nowMs();long[] t=Engine.day(c,0);
    if(now<t[0])return 3;if(now<t[1])return 0;if(now<t[3])return 1;if(now<t[4]+20*60000L)return 2;return 3;
  }
  /** 2.2.3: where the day stands between the four scenes, as a position 0 dawn, 1 day, 2 sunset, 3 night.
   *  The page tint reads this instead of the discrete phase, so its colour drifts with the hour. */
  static float phasePos(android.content.Context c){
    java.util.Calendar cal=java.util.Calendar.getInstance(Engine.tz(c));
    cal.setTimeInMillis(Engine.nowMs());
    int m=cal.get(java.util.Calendar.HOUR_OF_DAY)*60+cal.get(java.util.Calendar.MINUTE);
    if(m<240)return 3f;                        // deep night
    if(m<330)return 3f+(m-240)/90f;            // night melting into dawn
    if(m<480)return (m-330)/150f;              // dawn into day
    if(m<1020)return 1f;                       // day
    if(m<1170)return 1f+(m-1020)/150f;         // day into sunset
    if(m<1200)return 2f+(m-1170)/30f;          // sunset into night
    return 3f;
  }
  /** The sky's tone at this minute: the two neighbouring scenes blended, never a switch. */
  static int[] tintNow(android.content.Context c){
    float p=phasePos(c);int a=(int)Math.floor(p)%4,b=(a+1)%4;float f=p-(float)Math.floor(p);
    P x=pal(a),y=pal(b);
    return new int[]{mix(x.top,y.top,f),mix(x.glow,y.glow,f),mix(x.ground,y.ground,f)};
  }
  static java.util.HashMap<String,Bitmap> cache=new java.util.HashMap<>();
  static Bitmap get(int w,int h,int ph){String k=w+"x"+h+"_"+ph;Bitmap b=cache.get(k);if(b==null){cache.clear();b=render(w,h,ph);cache.put(k,b);}return b;}
  static int mix(int a,int b,float t){int r=(int)(Color.red(a)*(1-t)+Color.red(b)*t),g=(int)(Color.green(a)*(1-t)+Color.green(b)*t),bl=(int)(Color.blue(a)*(1-t)+Color.blue(b)*t);return Color.rgb(r,g,bl);}
  static int alpha(int c,int a){return (c&0x00FFFFFF)|(a<<24);}
  static Paint fill(int c){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(c);return p;}
  /** horizontal gradient lit(left)->shade(right) over [x0,x1] */
  static Paint hg(float x0,float x1,int lit,int shade){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setShader(new LinearGradient(x0,0,x1,0,new int[]{lit,mix(lit,shade,0.55f),shade},new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP));return p;}
  static Bitmap render(int w,int h,int ph){
    P p=pal(ph);Bitmap bm=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bm);float u=w/100f;float by=h*0.86f;float cx=w/2f;
    // sky
    Paint sky=new Paint();sky.setShader(new LinearGradient(0,0,0,by,new int[]{p.top,p.mid,p.bot},new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,sky);
    // stars
    Random r=new Random(7);int ns=(int)(170*p.stars);
    for(int i=0;i<ns;i++){float x=r.nextFloat()*w,y=r.nextFloat()*by*0.7f;float s=(0.25f+r.nextFloat()*0.8f)*u*0.45f;int a=(int)(110+r.nextFloat()*145);
      if(ph==0&&y>by*0.35f)continue;Paint sp=fill(alpha(0xFFFFFFFF,a));c.drawCircle(x,y,s,sp);
      if(r.nextInt(30)==0){Paint gl=fill(alpha(0xFFFFFFFF,16));c.drawCircle(x,y,s*3.2f,gl);}}
    // sun / moon / glow
    float gx=ph==1?w*0.24f:ph==2?w*0.26f:ph==0?w*0.30f:w*0.5f,gy=ph==1?h*0.20f:ph==2?by-16*u:ph==0?by-6*u:by-26*u;
    Paint gp=new Paint(Paint.ANTI_ALIAS_FLAG);gp.setShader(new RadialGradient(gx,gy,w*(ph==3?0.75f:0.8f),new int[]{alpha(p.glow,ph==3?110:ph==1?150:210),alpha(p.glow,60),alpha(p.glow,0)},new float[]{0f,0.35f,1f},Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,gp);
    if(p.sun){float sr=ph==1?5.5f*u:7*u;Paint s1=fill(alpha(0xFFFFF3C4,ph==1?255:235));Paint sg=new Paint(Paint.ANTI_ALIAS_FLAG);sg.setShader(new RadialGradient(gx,gy,sr*4,new int[]{alpha(0xFFFFF3C4,170),alpha(0xFFFFF3C4,0)},null,Shader.TileMode.CLAMP));c.drawCircle(gx,gy,sr*4,sg);c.drawCircle(gx,gy,sr,s1);}
    if(p.moon){float mx=w*0.70f,my=h*0.40f,mr=ph==3?5.2f*u:4*u;
      Paint mg=new Paint(Paint.ANTI_ALIAS_FLAG);mg.setShader(new RadialGradient(mx,my,mr*4.5f,new int[]{alpha(0xFFDDE8FF,ph==3?120:70),alpha(0xFFDDE8FF,0)},null,Shader.TileMode.CLAMP));c.drawCircle(mx,my,mr*4.5f,mg);
      Path m=new Path();m.addCircle(mx,my,mr,Path.Direction.CW);Path cut=new Path();cut.addCircle(mx+mr*0.55f,my-mr*0.25f,mr*0.9f,Path.Direction.CW);m.op(cut,Path.Op.DIFFERENCE);c.drawPath(m,fill(0xFFF6F1DC));}
    // clouds
    if(ph!=3){Random cr=new Random(3);int cc=ph==1?6:4;for(int i=0;i<cc;i++){float x=cr.nextFloat()*w,y=by*(0.18f+cr.nextFloat()*0.4f),s=(10+cr.nextFloat()*14)*u;
        int col=ph==1?0xFFFFFFFF:ph==2?0xFFFFC9A0:0xFFF6C2A6;for(int k=0;k<5;k++){float ox=(k-2)*s*0.3f,oy=(k%2==0?0:-s*0.06f);Paint cp=fill(alpha(col,ph==1?150:85));c.drawOval(new RectF(x+ox-s*0.38f,y+oy-s*0.12f,x+ox+s*0.38f,y+oy+s*0.12f),cp);}}}
    // far skyline layers
    skyline(c,p,w,by,u,p.far2,0.6f,24,5);skyline(c,p,w,by,u,p.far,0.85f,26,9);
    // ground haze behind mosque
    c.save();c.scale(0.97f,0.97f,cx,by);
    // minarets (behind)
    for(int s=-1;s<=1;s+=2){minaret(c,p,cx+s*34*u,by-3*u,u,1f,s,ph);minaret(c,p,cx+s*49*u,by-3*u,u,0.62f,s,ph);}
    // side half buildings
    for(int s=-1;s<=1;s+=2){float bx=cx+s*22*u;block(c,p,bx-8*u,by-12*u,16*u,12*u,s);
      dome(c,p,bx,by-12*u,6.2f*u,8.5f*u,s,ph);}
    // main facade
    block(c,p,cx-21*u,by-16*u,42*u,16*u,0);
    // facade arches
    for(int i=-2;i<=2;i++){float ax=cx+i*7.4f*u;arch(c,p,ax,by-1.2f*u,3f*u,9.5f*u,ph);}
    // drum + main dome
    block(c,p,cx-9.5f*u,by-25*u,19*u,9.5f*u,0);
    for(int i=-1;i<=1;i++)arch(c,p,cx+i*5.2f*u,by-17f*u,1.5f*u,5.5f*u,ph);
    // dome glow
    Paint dg=new Paint(Paint.ANTI_ALIAS_FLAG);dg.setShader(new RadialGradient(cx,by-34*u,22*u,new int[]{alpha(p.glow,ph==3?95:70),alpha(p.glow,0)},null,Shader.TileMode.CLAMP));c.drawCircle(cx,by-34*u,22*u,dg);
    dome(c,p,cx,by-25*u,11.5f*u,18*u,0,ph);
    c.restore();
    // ground and trees
    Paint gr=new Paint();gr.setShader(new LinearGradient(0,by-1*u,0,h,new int[]{mix(p.ground,p.glow,0.12f),p.ground},null,Shader.TileMode.CLAMP));c.drawRect(0,by-1.2f*u,w,h,gr);
    // forecourt reflection strip
    Paint rf=new Paint();rf.setShader(new LinearGradient(0,by,0,by+6*u,new int[]{alpha(p.glow,ph==3?60:90),alpha(p.glow,0)},null,Shader.TileMode.CLAMP));c.drawRect(cx-24*u,by,cx+24*u,by+6*u,rf);
    trees(c,p,w,by,u,ph);
    return bm;
  }
  static void skyline(Canvas c,P p,int w,float by,float u,int col,float depth,float baseH,int n){
    Paint f=fill(alpha(col,230));Random r=new Random((long)(depth*100));float y0=by-0.5f*u;
    Path pa=new Path();pa.moveTo(0,by);float x=0;
    c.save();
    while(x<w){float bw=(5+r.nextFloat()*8)*u*depth,bh=(baseH*0.3f+r.nextFloat()*baseH*0.55f)*u*depth;
      c.drawRect(x,y0-bh,x+bw,y0,f);
      if(r.nextInt(3)==0){float dr=bw*0.42f;Path d=new Path();d.moveTo(x+bw/2-dr,y0-bh);d.cubicTo(x+bw/2-dr,y0-bh-dr*1.5f,x+bw/2+dr,y0-bh-dr*1.5f,x+bw/2+dr,y0-bh);c.drawPath(d,f);}
      if(r.nextInt(4)==0){float mw=u*0.9f*depth,mh=(baseH*1.2f+r.nextFloat()*8)*u*depth;float mx=x+bw*0.5f;c.drawRect(mx-mw,y0-bh-mh,mx+mw,y0-bh,f);Path t=new Path();t.moveTo(mx-mw*1.3f,y0-bh-mh);t.lineTo(mx,y0-bh-mh-mw*4);t.lineTo(mx+mw*1.3f,y0-bh-mh);c.drawPath(t,f);}
      x+=bw+r.nextFloat()*3*u;}
    c.restore();
    Paint haze=new Paint();haze.setShader(new LinearGradient(0,y0-baseH*u*depth,0,y0,new int[]{alpha(p.glow,0),alpha(p.glow,ph(p)==3?30:60)},null,Shader.TileMode.CLAMP));
  }
  static int ph(P p){return 0;}
  static void block(Canvas c,P p,float x,float y,float w,float h,int side){
    c.drawRect(x,y,x+w,y+h,hg(x,x+w,p.body,p.shade));
    // rim light on the lit edge and cornice
    c.drawRect(x,y,x+w,y+h*0.045f,fill(alpha(p.rim,150)));
    c.drawRect(x,y,x+w*0.012f,y+h,fill(alpha(p.rim,110)));
    Paint line=fill(alpha(p.shade,90));c.drawRect(x,y+h*0.1f,x+w,y+h*0.115f,line);
  }
  static void arch(Canvas c,P p,float cx,float baseY,float hw,float h,int ph){
    Path a=new Path();a.moveTo(cx-hw,baseY);a.lineTo(cx-hw,baseY-h*0.62f);a.cubicTo(cx-hw,baseY-h*0.9f,cx-hw*0.3f,baseY-h*0.98f,cx,baseY-h);a.cubicTo(cx+hw*0.3f,baseY-h*0.98f,cx+hw,baseY-h*0.9f,cx+hw,baseY-h*0.62f);a.lineTo(cx+hw,baseY);a.close();
    Paint w=new Paint(Paint.ANTI_ALIAS_FLAG);
    if(ph==3||ph==0){w.setShader(new LinearGradient(0,baseY-h,0,baseY,new int[]{alpha(p.win,255),alpha(mix(p.win,0xFFFF9A3C,0.5f),255)},null,Shader.TileMode.CLAMP));}
    else w.setColor(alpha(p.win,ph==1?210:200));
    if(ph==3||ph==0){Paint g=fill(alpha(p.win,50));c.drawPath(a,g);Path o=new Path();o.addRect(cx-hw*1.9f,baseY-h*1.15f,cx+hw*1.9f,baseY+h*0.02f,Path.Direction.CW);}
    c.drawPath(a,w);
    Paint st=new Paint(Paint.ANTI_ALIAS_FLAG);st.setStyle(Paint.Style.STROKE);st.setStrokeWidth(hw*0.28f);st.setColor(alpha(p.rim,ph==3?120:150));c.drawPath(a,st);
  }
  static void dome(Canvas c,P p,float cx,float baseY,float r,float h,int side,int ph){
    Path d=new Path();d.moveTo(cx-r,baseY);d.cubicTo(cx-r*1.18f,baseY-h*0.42f,cx-r*0.42f,baseY-h*0.78f,cx,baseY-h);d.cubicTo(cx+r*0.42f,baseY-h*0.78f,cx+r*1.18f,baseY-h*0.42f,cx+r,baseY);d.close();
    c.drawPath(d,hg(cx-r,cx+r,p.dome,p.domeShade));
    // highlight crescent along the lit side
    Path hl=new Path();hl.moveTo(cx-r*0.98f,baseY-h*0.05f);hl.cubicTo(cx-r*1.12f,baseY-h*0.42f,cx-r*0.42f,baseY-h*0.76f,cx-r*0.04f,baseY-h*0.98f);
    Paint hp=new Paint(Paint.ANTI_ALIAS_FLAG);hp.setStyle(Paint.Style.STROKE);hp.setStrokeWidth(r*0.07f);hp.setColor(alpha(p.rim,ph==3?170:200));c.drawPath(hl,hp);
    // ribs
    Paint rb=new Paint(Paint.ANTI_ALIAS_FLAG);rb.setStyle(Paint.Style.STROKE);rb.setStrokeWidth(r*0.025f);rb.setColor(alpha(p.domeShade,70));
    for(int i=-2;i<=2;i++){if(i==0)continue;Path q=new Path();q.moveTo(cx+i*r*0.36f,baseY);q.quadTo(cx+i*r*0.34f,baseY-h*0.6f,cx+i*r*0.05f,baseY-h*0.96f);c.drawPath(q,rb);}
    // base ring
    c.drawRect(cx-r*1.04f,baseY-r*0.07f,cx+r*1.04f,baseY+r*0.03f,fill(alpha(p.rim,120)));
    finial(c,p,cx,baseY-h,r*0.28f,ph);
  }
  static void finial(Canvas c,P p,float x,float y,float s,int ph){
    Paint f=fill(0xFFE8C766);if(ph==3)f.setColor(0xFFF2D98A);
    c.drawRect(x-s*0.07f,y-s*1.6f,x+s*0.07f,y+s*0.1f,f);c.drawCircle(x,y-s*0.5f,s*0.2f,f);
    Path m=new Path();m.addCircle(x,y-s*2.0f,s*0.55f,Path.Direction.CW);Path cut=new Path();cut.addCircle(x+s*0.2f,y-s*2.05f,s*0.46f,Path.Direction.CW);m.op(cut,Path.Op.DIFFERENCE);c.drawPath(m,f);
    if(ph==3){Paint g=new Paint(Paint.ANTI_ALIAS_FLAG);g.setShader(new RadialGradient(x,y-s*1.8f,s*3f,new int[]{alpha(0xFFFFE9A8,110),alpha(0xFFFFE9A8,0)},null,Shader.TileMode.CLAMP));c.drawCircle(x,y-s*1.8f,s*3f,g);}
  }
  static void minaret(Canvas c,P p,float x,float baseY,float u,float k,int side,int ph){
    float sw=2.5f*u*k,top=baseY-58*u*k;
    // lower shaft (square-ish tapered)
    Path sh=new Path();sh.moveTo(x-sw*1.15f,baseY);sh.lineTo(x-sw*0.9f,baseY-30*u*k);sh.lineTo(x+sw*0.9f,baseY-30*u*k);sh.lineTo(x+sw*1.15f,baseY);sh.close();
    c.drawPath(sh,hg(x-sw*1.15f,x+sw*1.15f,p.body,p.shade));
    // window slits
    for(int i=0;i<3;i++)arch(c,p,x,baseY-(5+i*8.2f)*u*k,0.55f*u*k,3.6f*u*k,ph);
    // first balcony
    float b1=baseY-30*u*k;balcony(c,p,x,b1,sw*1.9f,u*k);
    // upper shaft
    float sw2=sw*0.74f;c.drawRect(x-sw2,b1-14*u*k,x+sw2,b1,hg(x-sw2,x+sw2,p.body,p.shade));
    arch(c,p,x,b1-3*u*k,0.5f*u*k,3.4f*u*k,ph);
    float b2=b1-14*u*k;balcony(c,p,x,b2,sw2*1.9f,u*k*0.85f);
    // top shaft + cone
    float sw3=sw2*0.7f;c.drawRect(x-sw3,b2-8*u*k,x+sw3,b2,hg(x-sw3,x+sw3,p.body,p.shade));
    Path cone=new Path();float ct=b2-8*u*k;cone.moveTo(x-sw3*1.35f,ct);cone.cubicTo(x-sw3*1.2f,ct-4*u*k,x-sw3*0.3f,ct-7*u*k,x,ct-11*u*k);cone.cubicTo(x+sw3*0.3f,ct-7*u*k,x+sw3*1.2f,ct-4*u*k,x+sw3*1.35f,ct);cone.close();
    c.drawPath(cone,hg(x-sw3*1.35f,x+sw3*1.35f,p.dome,p.domeShade));
    Paint hp=new Paint(Paint.ANTI_ALIAS_FLAG);hp.setStyle(Paint.Style.STROKE);hp.setStrokeWidth(sw3*0.14f);hp.setColor(alpha(p.rim,190));Path hl=new Path();hl.moveTo(x-sw3*1.25f,ct-0.5f*u*k);hl.cubicTo(x-sw3*1.1f,ct-4*u*k,x-sw3*0.3f,ct-7*u*k,x-sw3*0.05f,ct-10.5f*u*k);c.drawPath(hl,hp);
    finial(c,p,x,ct-11*u*k,sw3*1.1f,ph);
    // edge rim
    c.drawRect(x-sw*1.0f,baseY-30*u*k,x-sw*0.9f,baseY,fill(alpha(p.rim,70)));
  }
  static void balcony(Canvas c,P p,float x,float y,float hw,float u){
    c.drawRect(x-hw,y-0.9f*u,x+hw,y+0.5f*u,hg(x-hw,x+hw,p.rim,p.shade));
    Paint rl=fill(alpha(p.shade,200));for(int i=-3;i<=3;i++)c.drawRect(x+i*hw/3.4f-0.16f*u,y-2.3f*u,x+i*hw/3.4f+0.16f*u,y-0.9f*u,rl);
    c.drawRect(x-hw,y-2.5f*u,x+hw,y-2.1f*u,hg(x-hw,x+hw,p.rim,p.shade));
  }
  static void trees(Canvas c,P p,int w,float by,float u,int ph){
    Random r=new Random(11);
    // back bushes line
    for(int i=0;i<26;i++){float x=r.nextFloat()*w,s=(4+r.nextFloat()*5)*u;if(Math.abs(x-w/2f)<14*u)continue;Paint b=fill(p.tree2);c.drawOval(new RectF(x-s,by-s*0.55f,x+s,by+s*0.5f),b);}
    // cypresses at both sides
    float[] xs={0.02f,0.085f,0.98f,0.915f,0.17f,0.83f};float[] hs={26,18,28,19,9,10};
    for(int i=0;i<xs.length;i++){float x=w*xs[i],hh=hs[i]*u,ww=hh*0.17f;Path t=new Path();t.moveTo(x,by-hh);t.cubicTo(x+ww*1.6f,by-hh*0.7f,x+ww*1.3f,by-hh*0.2f,x+ww*0.8f,by+0.5f*u);t.lineTo(x-ww*0.8f,by+0.5f*u);t.cubicTo(x-ww*1.3f,by-hh*0.2f,x-ww*1.6f,by-hh*0.7f,x,by-hh);
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setShader(new LinearGradient(x-ww*1.5f,0,x+ww*1.5f,0,new int[]{mix(p.tree2,p.rim,ph==3?0.12f:0.25f),p.tree},null,Shader.TileMode.CLAMP));c.drawPath(t,tp);}
    // palms
    float[] px={0.25f,0.75f};for(int i=0;i<2;i++){float x=w*px[i],hh=(i==0?15:13)*u;Paint tr=fill(p.tree);Path tk=new Path();tk.moveTo(x-0.5f*u,by);tk.quadTo(x+(i==0?-1:1)*1.5f*u,by-hh*0.5f,x+(i==0?-1:1)*0.6f*u,by-hh);tk.lineTo(x+(i==0?-1:1)*1.4f*u,by-hh);tk.quadTo(x+(i==0?-1:1)*2.3f*u,by-hh*0.5f,x+0.5f*u,by);tk.close();c.drawPath(tk,tr);
      float tx=x+(i==0?-1:1)*1f*u,ty=by-hh;Paint fr=new Paint(Paint.ANTI_ALIAS_FLAG);fr.setStyle(Paint.Style.STROKE);fr.setStrokeCap(Paint.Cap.ROUND);fr.setColor(p.tree);
      for(int k=0;k<7;k++){double an=Math.PI*(1.05+k*0.15);float ex=tx+(float)Math.cos(an)*8*u,ey=ty+(float)Math.sin(an)*6*u+3*u;Path f=new Path();f.moveTo(tx,ty);f.quadTo((tx+ex)/2,ty-4*u,ex,ey);fr.setStrokeWidth(0.9f*u);c.drawPath(f,fr);}}
    // front bushes
    for(int i=0;i<18;i++){float x=r.nextFloat()*w,s=(3+r.nextFloat()*4)*u;if(Math.abs(x-w/2f)<18*u)continue;c.drawOval(new RectF(x-s,by+u-s*0.5f,x+s,by+u+s*0.6f),fill(p.tree));}
  }
}
