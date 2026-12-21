package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import java.util.Calendar;
/** Draws all four widgets as bitmaps. Old: Draws the "Day" home-screen widget as a bitmap so every word (weekday, months, prayers) uses the app font. */
public class WidgetArt {
  
  static final String[] DH_AR={
    "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
    "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
    "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
    "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ",
    "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
    "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
    "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
    "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
    "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
    "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ",
    "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
    "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
    "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
    "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً"};
  static final String[] DH_EN={
    "Glory be to Allah and praise Him; Glory be to Allah the Magnificent",
    "I seek forgiveness from Allah and repent to Him",
    "There is no power and no strength except with Allah",
    "Glory be to Allah, praise be to Allah, there is no god but Allah, Allah is the Greatest",
    "O Allah, send blessings and peace upon our Prophet Muhammad",
    "Allah is enough for me; there is no god but Him; in Him I trust, and He is Lord of the Mighty Throne",
    "Our Lord, give us good in this world and good in the Hereafter, and protect us from the Fire",
    "O Allah, help me remember You, thank You, and worship You well",
    "O Ever-Living, O Sustainer, in Your mercy I seek relief",
    "My Lord, forgive me and accept my repentance; You are the Accepting, the Merciful",
    "There is no god but You, glory be to You; I was among the wrongdoers",
    "O Allah, You are Forgiving and love forgiveness, so forgive me",
    "There is no god but Allah alone, without partner; His is the dominion and the praise, and He has power over all things",
    "Our Lord, do not let our hearts deviate after You have guided us, and grant us mercy from Yourself"};
  static int forceDh=-1;
  /** Where the live countdown row goes, in view pixels, for the widget rendered last:
   *  {top, text size, colour, max width}. Filled by cdMark(); read by W.build(). */
  static final float[] CD=new float[4];
  static int cdColor;
  static boolean cdShown;
  static final String[] K={"day","small","medium","large","vert","sal"};
  static String pk(int kind,String n){return "wg_"+K[kind]+"_"+n;}
  static int gi(Context c,int k,String n,int d){return Prefs.i(c,pk(k,n),d);}
  static boolean gb(Context c,int k,String n,boolean d){return Prefs.b(c,pk(k,n),d);}
  static int hi(Context c){switch(Prefs.s(c,"accent","green")){case "navy":return 0xFF8AB4FF;case "teal":return 0xFF4FD1E6;case "gold":return 0xFFF2C14E;default:return 0xFF3DDC9F;}}
  static Paint p(Context c,float size,int color,boolean bold){Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);q.setTypeface(U.font(c,bold));q.setTextSize(size);q.setColor(color);return q;}
  static void ctext(Canvas cv,String s,Paint q,float cx,float baseY,float maxW){
    float w=q.measureText(s);if(w>maxW)q.setTextSize(q.getTextSize()*maxW/w);q.setTextAlign(Paint.Align.CENTER);cv.drawText(s,cx,baseY,q);
  }
  /** time text for this widget kind: honors its own 12/24h option (auto = app setting) */
  static String tm(Context c,int k,long t,boolean ampm){
    String m=Prefs.s(c,pk(k,"hf"),"auto");
    if(m.equals("auto"))return Engine.fmt(c,t);
    Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(t);int h=cal.get(Calendar.HOUR_OF_DAY),mi=cal.get(Calendar.MINUTE);
    String r;if(m.equals("24"))r=String.format(java.util.Locale.US,"%02d:%02d",h,mi);
    else{int h12=h%12==0?12:h%12;r=h12+":"+String.format(java.util.Locale.US,"%02d",mi)+(ampm?(h<12?(Prefs.ar(c)?" ص":" AM"):(Prefs.ar(c)?" م":" PM")):"");}
    return Engine.digits(c,r);
  }
  static String shortT(Context c,int k,long t){String s=tm(c,k,t,false);int sp=s.indexOf(' ');return sp>0?s.substring(0,sp):s;}
  static int[] size(Context c,int k,int id){
    int wd=0,hd=0;
    try{android.os.Bundle o=android.appwidget.AppWidgetManager.getInstance(c).getAppWidgetOptions(id);
      boolean land=c.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;
      wd=o.getInt(land?android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH:android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0);
      hd=o.getInt(land?android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT:android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,0);}catch(Exception e){}
    int[] dw={250,110,250,250,110,110},dh={330,110,110,250,250,110};
    if(wd<=0)wd=dw[k];if(hd<=0)hd=dh[k];
    return new int[]{wd,hd};
  }
  /** Leaves the countdown line out of the bitmap and records where the RemoteViews Chronometer goes,
   *  so the seconds tick in the launcher. baseY and size are in the drawing's design space. */
  static void cdMark(Context c,float baseY,float size,int color,float maxW,float W,int H,float u,float offX,float offY,int wdp,int hdp){
    float d=c.getResources().getDisplayMetrics().density;
    float f=Math.min(wdp*d/W,hdp*d/H);
    float oy=(hdp*d-H*f)/2f;
    CD[1]=size*u*f;
    CD[0]=oy+(offY+baseY*u)*f-CD[1]*1.05f;
    cdColor=color;CD[3]=maxW*u*f;
    cdShown=true;
  }
  static Bitmap render(Context c){return render(c,0,250,330);}
  static Bitmap render(Context c,int k,int wdp,int hdp){
    boolean ar=Prefs.ar(c);
    int W=k==4?420:720;float asp=Math.max(0.35f,Math.min(4f,wdp/(float)Math.max(1,hdp)));int H=Math.round(W/asp);if(H>1100){H=1100;W=Math.round(H*asp);}if(H<200)H=200;
    Bitmap bm=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(bm);
    // 1.10.7: the salawat button starts in the app's own light or dark look (white tile on a light theme,
    // navy on a dark one) until he picks a colour for it, like every other widget.
    boolean lightApp=Prefs.s(c,"theme","auto").equals("light")||Prefs.s(c,"theme","auto").equals("sand");
    int ci=gi(c,k,"col",k==5&&lightApp?15:7);
    boolean dk=gb(c,k,"dk",true);int[] g=Palette.colors(ci,dk);boolean dt=Palette.darkText(ci,dk);
    int op=Math.max(0,Math.min(100,gi(c,k,"op",88)))*255/100;
    int c1=(op<<24)|(g[0]&0xFFFFFF),c2=(op<<24)|(g[1]&0xFFFFFF);
    float cr=gi(c,k,"cr",28)*W/360f;
    if(k==4&&Prefs.s(c,pk(4,"bgm"),"black").equals("black")){c1=(op<<24);c2=(op<<24);}
    Paint bg=new Paint(Paint.ANTI_ALIAS_FLAG);bg.setShader(new LinearGradient(0,0,W,H,c1,c2,Shader.TileMode.CLAMP));
    cv.drawRoundRect(new RectF(0,0,W,H),cr,cr,bg);
    int white=dt?0xFF10222E:0xFFFFFFFF,sub=dt?0xB010222E:0xB3FFFFFF,hi=dt?0xFF0F5C45:hi(c);
    int lnc=dt?0x3010222E:0x40FFFFFF,fillc=dt?0x0C000000:0x14FFFFFF;
    float fs=Math.max(70,Math.min(140,gi(c,k,"fs",100)))/100f;
    float dw=k==1?400:k==2?800:k==4?300:720,dh=k==0?940:k==1?400:k==2?400:k==4?680:900;
    if(k==5){dw=400;dh=400;}
    float u=Math.min(W/dw,H/dh),offX=(W-dw*u)/2f,offY=(H-dh*u)/2f;cdShown=false;cv.save();cv.translate(offX,offY);cv.scale(u,u);
    long now=System.currentTimeMillis();long[] t=Engine.day(c,0);int nx=Engine.nextIdx(t,now);long target;
    if(nx<0){nx=0;target=Engine.day(c,1)[0];}else target=t[nx];
    boolean sr=gb(c,k,"sr",true),bar=gb(c,k,"bar",true),cdOn=gb(c,k,"cd",true),dhOn=gb(c,k,"dh",true),tpOn=gb(c,k,"temp",true);
    String temp=tpOn?Weather.text(c):null;
    if(nx==1&&!sr){nx=2;target=t[2];}
    long rem=Math.max(0,target-now);long mins=(rem+59999)/60000;
    String hm=Engine.digits(c,(mins/60)+":"+String.format(java.util.Locale.US,"%02d",mins%60));
    String cd=ar?"باقي لأذان "+Engine.name(c,nx)+"  "+hm:Engine.name(c,nx)+" in "+hm;
    String dh_=null;
    if(dhOn){int every=gi(c,k,"dhi",10);int slot=every<=0?0:(int)(now/(every*60000L));String[] d=ar?DH_AR:DH_EN;dh_=d[(forceDh>=0?forceDh:slot)%d.length];}
    int[] order=sr?new int[]{0,1,2,3,4,5}:new int[]{0,2,3,4,5};
    String[] hj=Engine.hijriParts(c),gr=Engine.gregParts(c);
    String cn=Engine.city(c);
    Paint ln=new Paint(Paint.ANTI_ALIAS_FLAG);ln.setStyle(Paint.Style.STROKE);ln.setStrokeWidth(2.5f);ln.setColor(lnc);
    Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);fill.setColor(fillc);
    if(k==0){
      if(bar){
        Paint city=p(c,30*fs,sub,false);city.setTextAlign(ar?Paint.Align.RIGHT:Paint.Align.LEFT);float cw=city.measureText(cn);if(cw>230)city.setTextSize(city.getTextSize()*230/cw);cv.drawText(cn,ar?dw-44:44,70,city);
        Paint tp=p(c,40*fs,white,true);tp.setTextAlign(Paint.Align.CENTER);cv.drawText(tm(c,k,now,true),dw/2f,72,tp);
        if(temp!=null){Paint tq=p(c,34*fs,hi,true);tq.setTextAlign(ar?Paint.Align.LEFT:Paint.Align.RIGHT);cv.drawText(temp,ar?44:dw-44,70,tq);}
      }
      float gx0=30,gx1=dw-30,gy0=100,gy1=800;
      RectF box=new RectF(gx0,gy0,gx1,gy1);cv.drawRoundRect(box,40,40,fill);cv.drawRoundRect(box,40,40,ln);
      float r1=270,r2=450,r3=515,xl=130,xr=dw-130,xm=dw/2f;
      cv.drawLine(gx0,r1,gx1,r1,ln);cv.drawLine(gx0,r2,gx1,r2,ln);cv.drawLine(gx0,r3,gx1,r3,ln);
      cv.drawLine(xl,gy0,xl,r1,ln);cv.drawLine(xr,gy0,xr,r1,ln);cv.drawLine(xm,r1,xm,r2,ln);
      float pcw=(gx1-gx0)/3f,prh=(gy1-r3)/2f;
      cv.drawLine(gx0,r3+prh,gx1,r3+prh,ln);cv.drawLine(gx0+pcw,r3,gx0+pcw,gy1,ln);cv.drawLine(gx0+2*pcw,r3,gx0+2*pcw,gy1,ln);
      // weekday auto-fits its frame (between the two year columns)
      fitCenter(cv,Engine.weekday(c),p(c,150*fs,white,true),xm,(gy0+r1)/2f,xr-xl-60,(r1-gy0)-44);
      Paint yp=p(c,34*fs,sub,true);yp.setTextAlign(Paint.Align.CENTER);
      cv.save();cv.rotate(-90,(gx0+xl)/2f,(gy0+r1)/2f);cv.drawText(gr[2],(gx0+xl)/2f,(gy0+r1)/2f+12,yp);cv.restore();
      cv.save();cv.rotate(90,(xr+gx1)/2f,(gy0+r1)/2f);cv.drawText(hj[2],(xr+gx1)/2f,(gy0+r1)/2f+12,yp);cv.restore();
      float cl=(gx0+xm)/2f,cr2=(xm+gx1)/2f,cw2=xm-gx0-30;
      ctext(cv,gr[1],p(c,40*fs,hi,true),cl,r1+50,cw2);ctext(cv,gr[0],p(c,115*fs,white,true),cl,r2-26,cw2);
      ctext(cv,hj[1],p(c,40*fs,hi,true),cr2,r1+50,cw2);ctext(cv,hj[0],p(c,115*fs,white,true),cr2,r2-26,cw2);
      if(cdOn)cdMark(c,r2+(r3-r2)/2f+13,38*fs,hi,gx1-gx0-40,W,H,u,offX,offY,wdp,hdp);
      for(int q=0;q<6;q++){
        int row=q/3,col=q%3;int vis=ar?2-col:col;float cx=gx0+pcw*vis+pcw/2f,top=r3+row*prh;
        if(q>=order.length){ if(temp!=null&&!bar){ctext(cv,temp,p(c,60*fs,hi,true),cx,top+prh/2f+20,pcw-40);} continue;}
        int i=order[q];
        ctext(cv,Engine.name(c,i),p(c,30*fs,sub,false),cx,top+44,pcw-16);
        Paint tpnt=p(c,42*fs,white,true);
        if(i==nx){RectF pill=new RectF(cx-pcw/2f+22,top+62,cx+pcw/2f-22,top+prh-14);
          Paint pf=new Paint(Paint.ANTI_ALIAS_FLAG);pf.setColor((hi&0x00FFFFFF)|0x40000000);cv.drawRoundRect(pill,34,34,pf);
          Paint ps=new Paint(Paint.ANTI_ALIAS_FLAG);ps.setStyle(Paint.Style.STROKE);ps.setStrokeWidth(3);ps.setColor(hi);cv.drawRoundRect(pill,34,34,ps);}
        ctext(cv,shortT(c,k,t[i]),tpnt,cx,top+prh-34,pcw-60);
      }
      if(dh_!=null)dhikr(c,cv,dh_,dw,940-8,sub,white,fs,false);
    } else if(k==1){
      Paint cp=p(c,30*fs,sub,false);ctext(cv,cn,cp,dw/2f,52,dw-150);
      if(temp!=null){Paint tq=p(c,30*fs,hi,true);tq.setTextAlign(ar?Paint.Align.LEFT:Paint.Align.RIGHT);cv.drawText(temp,ar?26:dw-26,52,tq);}
      ctext(cv,ar?"الصلاة القادمة":"Next prayer",p(c,28*fs,hi,false),dw/2f,100,dw-60);
      ctext(cv,Engine.name(c,nx),p(c,84*fs,white,true),dw/2f,190,dw-50);
      String ts=tm(c,k,target,true);ctext(cv,ts,p(c,70*fs,white,true),dw/2f,275,dw-50);
      if(cdOn)cdMark(c,350,44*fs,hi,dw-50,W,H,u,offX,offY,wdp,hdp);
    } else if(k==2){
      float y0=0;
      if(bar){
        Paint city=p(c,34*fs,sub,false);city.setTextAlign(ar?Paint.Align.RIGHT:Paint.Align.LEFT);cv.drawText(cn,ar?dw-34:34,56,city);
        ctext(cv,Engine.weekday(c)+"  "+gr[0]+" "+gr[1]+"  |  "+hj[0]+" "+hj[1],p(c,34*fs,white,true),dw/2f,56,dw*0.55f);
        if(temp!=null){Paint tq=p(c,36*fs,hi,true);tq.setTextAlign(ar?Paint.Align.LEFT:Paint.Align.RIGHT);cv.drawText(temp,ar?34:dw-34,56,tq);}
        y0=84;
      }
      int n=order.length;float cw=(dw-40)/n,top=y0+(bar?4:20),bot=cdOn?310:370;
      for(int q=0;q<n;q++){int i=order[q];int vis=ar?n-1-q:q;float cx=20+cw*vis+cw/2f;
        if(i==nx){RectF pill=new RectF(cx-cw/2f+6,top,cx+cw/2f-6,bot);Paint pf=new Paint(Paint.ANTI_ALIAS_FLAG);pf.setColor((hi&0x00FFFFFF)|0x40000000);cv.drawRoundRect(pill,30,30,pf);
          Paint ps=new Paint(Paint.ANTI_ALIAS_FLAG);ps.setStyle(Paint.Style.STROKE);ps.setStrokeWidth(3);ps.setColor(hi);cv.drawRoundRect(pill,30,30,ps);}
        float mid=(top+bot)/2f;
        ctext(cv,Engine.name(c,i),p(c,36*fs,sub,false),cx,mid-12,cw-14);
        ctext(cv,shortT(c,k,t[i]),p(c,46*fs,white,true),cx,mid+50,cw-14);}
      if(cdOn)cdMark(c,365,40*fs,hi,dw-60,W,H,u,offX,offY,wdp,hdp);
    } else if(k==4){
      vert(c,cv,t,now,dw,dh,fs,ar,gr,hj); // the tall widget is a clock only: no countdown row
    } else if(k==5){
      // 1.10.7: the 1x1 salawat button. An arch in the accent colour, the mark inside it, the caption under it.
      Paint ring=new Paint(Paint.ANTI_ALIAS_FLAG);ring.setStyle(Paint.Style.STROKE);ring.setStrokeWidth(7);ring.setColor(hi);
      RectF box=new RectF(44,44,dw-44,dh-44);
      cv.drawRoundRect(box,70,70,fill);cv.drawRoundRect(box,70,70,ring);
      Paint arch=new Paint(Paint.ANTI_ALIAS_FLAG);arch.setStyle(Paint.Style.STROKE);arch.setStrokeWidth(5);arch.setColor((hi&0x00FFFFFF)|0x66000000);
      android.graphics.Path pa=new android.graphics.Path();
      pa.moveTo(dw*0.24f,dh*0.66f);pa.lineTo(dw*0.24f,dh*0.40f);pa.quadTo(dw*0.50f,dh*0.13f,dw*0.76f,dh*0.40f);pa.lineTo(dw*0.76f,dh*0.66f);
      cv.drawPath(pa,arch);
      ctext(cv,"\uFDFA",p(c,150*fs,hi,true),dw/2f,dh*0.62f,dw*0.60f);
      // no caption: at 1x1 a caption would be a few dp tall, so the mark itself names it
    } else {
      if(bar){
        Paint city=p(c,32*fs,sub,false);city.setTextAlign(ar?Paint.Align.RIGHT:Paint.Align.LEFT);cv.drawText(cn,ar?dw-40:40,60,city);
        ctext(cv,tm(c,k,now,true),p(c,40*fs,white,true),dw/2f,62,dw*0.4f);
        if(temp!=null){Paint tq=p(c,36*fs,hi,true);tq.setTextAlign(ar?Paint.Align.LEFT:Paint.Align.RIGHT);cv.drawText(temp,ar?40:dw-40,62,tq);}
      }
      ctext(cv,Engine.weekday(c),p(c,100*fs,white,true),dw/2f,190,dw-80);
      ctext(cv,gr[0]+" "+gr[1]+" "+gr[2]+"   |   "+hj[0]+" "+hj[1]+" "+hj[2],p(c,34*fs,hi,true),dw/2f,246,dw-60);
      int n=order.length;float ry=275,rh=(cdOn?(dh_!=null?400:440):(dh_!=null?460:520))/(float)n;
      for(int q=0;q<n;q++){int i=order[q];float top=ry+q*rh;
        if(i==nx){RectF pill=new RectF(40,top+4,dw-40,top+rh-4);Paint pf=new Paint(Paint.ANTI_ALIAS_FLAG);pf.setColor((hi&0x00FFFFFF)|0x38000000);cv.drawRoundRect(pill,28,28,pf);
          Paint ps=new Paint(Paint.ANTI_ALIAS_FLAG);ps.setStyle(Paint.Style.STROKE);ps.setStrokeWidth(3);ps.setColor(hi);cv.drawRoundRect(pill,28,28,ps);}
        Paint a=p(c,44*fs,i==nx?white:sub,i==nx);Paint b=p(c,46*fs,white,true);
        a.setTextAlign(ar?Paint.Align.RIGHT:Paint.Align.LEFT);b.setTextAlign(ar?Paint.Align.LEFT:Paint.Align.RIGHT);
        float by=top+rh/2f+15;cv.drawText(Engine.name(c,i),ar?dw-80:80,by,a);cv.drawText(tm(c,k,t[i],true),ar?80:dw-80,by,b);}
      if(cdOn)cdMark(c,ry+n*rh+(dh_!=null?42:60),40*fs,hi,dw-60,W,H,u,offX,offY,wdp,hdp);
      if(dh_!=null)dhikr(c,cv,dh_,dw,dh-14,sub,white,fs,true);
    }
    cv.restore();
    return bm;
  }
  static void dhikr(Context c,Canvas cv,String dh,float dw,float bottom,int sub,int white,float fs,boolean tight){
    Paint dp=p(c,32*fs,white&0xE6FFFFFF|0xE6000000&white,false);dp.setColor(white);dp.setAlpha(230);dp.setTextAlign(Paint.Align.CENTER);
    if(dp.measureText(dh)<=dw-90){cv.drawText(dh,dw/2f,bottom-34,dp);}
    else{int mid=dh.length()/2,cut=dh.indexOf(' ',mid);if(cut<0)cut=dh.lastIndexOf(' ');
      String l1=dh.substring(0,cut),l2=dh.substring(cut+1);
      Paint a=p(c,30*fs,white,false),b=p(c,30*fs,white,false);a.setAlpha(230);b.setAlpha(230);
      ctext(cv,l1,a,dw/2f,bottom-60,dw-90);ctext(cv,l2,b,dw/2f,bottom-20,dw-90);}
  }

  static final int[][][] TG={
    // 0 = reference image, per element: hour, ampm, minutes, weekday, date (top color, bottom color)
    {{0xFFED18FF,0xFFCD43FB},{0xFF9367FA,0xFF7A7FF5},{0xFF4EACE2,0xFF4AC8D7},{0xFF62A5DC,0xFFCC3FFF},{0xFFA160F0,0xFFC84BF5}},
    {{0xFF3DDC9F,0xFFF2C14E},{0xFF3DDC9F,0xFFF2C14E},{0xFF3DDC9F,0xFFF2C14E},{0xFF3DDC9F,0xFFF2C14E},{0xFF3DDC9F,0xFFF2C14E}},
    {{0xFFFF5E62,0xFFFFC371},{0xFFFF5E62,0xFFFFC371},{0xFFFF5E62,0xFFFFC371},{0xFFFF5E62,0xFFFFC371},{0xFFFF5E62,0xFFFFC371}},
    {{0xFF4FD1E6,0xFF8AB4FF},{0xFF4FD1E6,0xFF8AB4FF},{0xFF4FD1E6,0xFF8AB4FF},{0xFF4FD1E6,0xFF8AB4FF},{0xFF4FD1E6,0xFF8AB4FF}},
    {{0xFFFFFFFF,0xFFDDDDDD},{0xFFFFFFFF,0xFFDDDDDD},{0xFFFFFFFF,0xFFDDDDDD},{0xFFFFFFFF,0xFFDDDDDD},{0xFFFFFFFF,0xFFDDDDDD}}};
  /** fits text inside a box (real glyph bounds, so tall Arabic letters never cross the frame) and centers it vertically on midY */
  static void fitCenter(Canvas cv,String s,Paint q,float cx,float midY,float maxW,float maxH){
    Rect b=new Rect();q.getTextBounds(s,0,s.length(),b);
    float sc=Math.min(1f,Math.min(maxW/Math.max(1,b.width()),maxH/Math.max(1,b.height())));
    if(sc<1f){q.setTextSize(q.getTextSize()*sc);q.getTextBounds(s,0,s.length(),b);}
    q.setTextAlign(Paint.Align.CENTER);cv.drawText(s,cx,midY-(b.top+b.bottom)/2f,q);
  }
  static void gtext(Canvas cv,String s,float size,float cx,float base,float maxW,int c1,int c2,Context c){
    Paint q=p(c,size,c1,true);float w=q.measureText(s);if(w>maxW){size=size*maxW/w;q.setTextSize(size);}
    q.setTextAlign(Paint.Align.CENTER);q.setShader(new LinearGradient(0,base-size*0.85f,0,base,c1,c2,Shader.TileMode.CLAMP));cv.drawText(s,cx,base,q);
  }
  /** 2.0.0: a pref that came back from a restored backup can hold anything; reading it must never throw. */
  static int num(String s,int def){try{return Integer.parseInt(s.trim());}catch(Exception e){return def;}}
  static void vert(Context c,Canvas cv,long[] t,long now,float dw,float dh,float fs,boolean ar,String[] gr,String[] hj){
    int[][] g=TG[Math.max(0,Math.min(4,num(Prefs.s(c,pk(4,"tg"),"0"),0)))];
    String hf=Prefs.s(c,pk(4,"hf"),"auto");
    Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(now);int h=cal.get(Calendar.HOUR_OF_DAY),mi=cal.get(Calendar.MINUTE);
    boolean h24=hf.equals("24")||(hf.equals("auto")&&Prefs.b(c,"h24",false));
    String hs=Engine.digits(c,h24?String.format(java.util.Locale.US,"%02d",h):""+(h%12==0?12:h%12));
    String ms=Engine.digits(c,String.format(java.util.Locale.US,"%02d",mi));
    String ap=h24?null:(h<12?(ar?"ص":"AM"):(ar?"م":"PM"));
    String wd=Engine.weekday(c);String day=Prefs.s(c,pk(4,"dm"),"greg").equals("hijri")?hj[0]:gr[0];
    float cx=dw/2f,mw=dw-30;
    // a plain flip clock: hour, AM/PM, minute, weekday, date. No countdown line here.
    float y=h24?200:180;
    gtext(cv,hs,200*fs,cx,y,mw,g[0][0],g[0][1],c);
    if(ap!=null)gtext(cv,ap,62*fs,cx,y+72*fs,mw,g[1][0],g[1][1],c);
    float ym=h24?415:(ap!=null?452:415);
    gtext(cv,ms,200*fs,cx,ym,mw,g[2][0],g[2][1],c);
    gtext(cv,wd,82*fs,cx,ym+100*fs,mw,g[3][0],g[3][1],c);
    gtext(cv,Engine.digits(c,day),82*fs,cx,ym+195*fs,mw,g[4][0],g[4][1],c);
    return;
  }
}
