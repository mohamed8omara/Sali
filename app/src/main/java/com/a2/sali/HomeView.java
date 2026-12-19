package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
public class HomeView {
  Context c;U.Th th;MainActivity act;ScrollView sv;LinearLayout root;TextView tvNext,tvCd,tvRem,tvDate,tvHijri,tvCity;
  LinearLayout strip;long[] today,tomorrow;String dk;int lastNext=-9;int[] pal;boolean cardDarkText;
  // 1.11.3: the small weather field under the prayer strip.
  LinearLayout wxRow;FrameLayout wxIconBox;TextView wxDesc,wxHL,wxTemp;int wxLastType=-99;String wxLastLine="";
  HomeView(MainActivity a){act=a;c=a;th=U.th(c);}
  static class Arch extends FrameLayout{
    int[] col;float crown,rr;int stroke;
    Arch(Context c,int[] col,int stroke){super(c);this.col=col;this.stroke=stroke;setWillNotDraw(false);crown=U.dp(c,30);rr=U.dp(c,26);setPadding(U.dp(c,14),(int)crown+U.dp(c,10),U.dp(c,14),U.dp(c,14));setElevation(U.dp(c,10));}
    Path path(int W,int H){Path p=new Path();float cw=crown;
      p.moveTo(rr,cw);p.lineTo(W*0.30f,cw);p.cubicTo(W*0.38f,cw,W*0.43f,cw*0.35f,W*0.5f,0);p.cubicTo(W*0.57f,cw*0.35f,W*0.62f,cw,W*0.70f,cw);p.lineTo(W-rr,cw);p.quadTo(W,cw,W,cw+rr);p.lineTo(W,H-rr);p.quadTo(W,H,W-rr,H);p.lineTo(rr,H);p.quadTo(0,H,0,H-rr);p.lineTo(0,cw+rr);p.quadTo(0,cw,rr,cw);p.close();return p;}
    @Override protected void onDraw(Canvas cv){int W=getWidth(),H=getHeight();Path p=path(W,H);
      Paint f=new Paint(Paint.ANTI_ALIAS_FLAG);f.setShader(new LinearGradient(0,0,0,H,col[0],col[1],Shader.TileMode.CLAMP));cv.drawPath(p,f);
      Paint hl=new Paint(Paint.ANTI_ALIAS_FLAG);hl.setShader(new RadialGradient(W/2f,crown,W*0.6f,0x22FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));cv.drawPath(p,hl);
      Paint s=new Paint(Paint.ANTI_ALIAS_FLAG);s.setStyle(Paint.Style.STROKE);s.setStrokeWidth(U.dp(getContext(),1.4f));s.setColor(stroke);cv.drawPath(p,s);
      Paint g=new Paint(Paint.ANTI_ALIAS_FLAG);g.setColor(stroke);float cy=crown*0.62f;Path d=new Path();float r=U.dp(getContext(),5);d.moveTo(W/2f,cy-r);d.lineTo(W/2f+r,cy);d.lineTo(W/2f,cy+r);d.lineTo(W/2f-r,cy);d.close();cv.drawPath(d,g);
      cv.drawLine(W/2f-U.dp(getContext(),46),cy,W/2f-r*2,cy,s);cv.drawLine(W/2f+r*2,cy,W/2f+U.dp(getContext(),46),cy,s);}
  }
  static class Logo extends View{Logo(Context c){super(c);}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension(U.dp(getContext(),118),U.dp(getContext(),64));}
    @Override protected void onDraw(Canvas cv){Context c=getContext();float W=getWidth(),H=getHeight();
      Paint s=new Paint(Paint.ANTI_ALIAS_FLAG);s.setStyle(Paint.Style.STROKE);s.setStrokeWidth(U.dp(c,1.4f));s.setColor(0xFFE8D39A);
      Path a=new Path();a.moveTo(W*0.12f,H);a.lineTo(W*0.12f,H*0.45f);a.cubicTo(W*0.12f,H*0.2f,W*0.4f,H*0.16f,W*0.5f,0);a.cubicTo(W*0.6f,H*0.16f,W*0.88f,H*0.2f,W*0.88f,H*0.45f);a.lineTo(W*0.88f,H);cv.drawPath(a,s);
      Paint t=new Paint(Paint.ANTI_ALIAS_FLAG);t.setTypeface(U.font(c,true));t.setColor(0xFFFFFFFF);t.setTextAlign(Paint.Align.CENTER);t.setTextSize(U.dp(c,30));cv.drawText("صَلِّ",W/2f,H*0.64f,t);
      t.setTypeface(U.font(c,false));t.setTextSize(U.dp(c,10));t.setColor(0xFFE8D39A);t.setLetterSpacing(0.35f);cv.drawText("SALI",W/2f,H*0.93f,t);}
  }
  View build(){
    sv=new ScrollView(c);sv.setFillViewport(false);sv.setVerticalScrollBarEnabled(false);root=U.col(c);sv.addView(root);
    int sw=c.getResources().getDisplayMetrics().widthPixels;boolean ar=Prefs.ar(c);
    int idx=Prefs.i(c,"h_pal",6);boolean hd=Prefs.b(c,"h_dark",true);
    pal=Palette.colors(idx,hd);cardDarkText=Palette.darkText(idx,hd);
    int txt=cardDarkText?0xFF10202B:0xFFFFFFFF,sub=cardDarkText?0xFF3A4852:0xCCFFFFFF;
    // ---- top (scene)
    int sceneH=(int)(sw*0.92f)+act.inTop;
    FrameLayout top=new FrameLayout(c);top.setClipChildren(false);
    ImageView scene=new ImageView(c);scene.setScaleType(ImageView.ScaleType.FIT_XY);
    String sm=Prefs.s(c,"scene","auto");
    if(sm.equals("off")){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{pal[0],pal[1]});scene.setImageDrawable(g);}
    else scene.setImageBitmap(Scene.get(sw,sceneH,Scene.phaseNow(c)));
    top.addView(scene,new FrameLayout.LayoutParams(-1,sceneH));
    View fade=new View(c);fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{th.bg&0x00FFFFFF,th.bg}));
    top.addView(fade,new FrameLayout.LayoutParams(-1,U.dp(c,70),Gravity.BOTTOM));
    // header row
    FrameLayout hdr=new FrameLayout(c);
    int gp=U.dp(c,40);
    FrameLayout gb=new FrameLayout(c);gb.setBackground(U.round(0x66000000,20,c));gb.addView(new Icons.V(c,Icons.THEME,22,0xFFFFFFFF,0xFFFFFFFF),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    gb.setTag("theme_btn");gb.setContentDescription(Prefs.t(c,"الوضع","Mode"));
    gb.setOnClickListener(v->themeSheet());
    FrameLayout.LayoutParams gl=new FrameLayout.LayoutParams(gp,gp,Gravity.CENTER_VERTICAL|Gravity.START);hdr.addView(gb,gl);
    hdr.addView(new Logo(c),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    LinearLayout chip=U.row(c);chip.setBackground(U.round(0x66000000,20,c));chip.setPadding(U.dp(c,10),U.dp(c,8),U.dp(c,12),U.dp(c,8));
    chip.addView(new Icons.V(c,Icons.PIN,16,0xFFFFFFFF,0xFF000000));tvCity=U.tv(c,th,"",13,0xFFFFFFFF,true);tvCity.setPadding(U.dp(c,5),0,0,0);tvCity.setMaxWidth(U.dp(c,110));tvCity.setSingleLine(true);chip.addView(tvCity);
    chip.setOnClickListener(v->act.openSettings());
    hdr.addView(chip,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER_VERTICAL|Gravity.END));
    FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,U.dp(c,66),Gravity.TOP);hp.setMargins(U.dp(c,14),U.dp(c,10)+act.inTop,U.dp(c,14),0);top.addView(hdr,hp);
    LinearLayout dt=U.col(c);dt.setGravity(Gravity.CENTER_HORIZONTAL);
    tvDate=U.tv(c,th,"",17,0xFFFFFFFF,true);tvDate.setGravity(Gravity.CENTER);tvDate.setShadowLayer(8,0,2,0xAA000000);tvHijri=U.tv(c,th,"",13,0xEEFFFFFF,false);tvHijri.setGravity(Gravity.CENTER);tvHijri.setShadowLayer(8,0,2,0xAA000000);
    dt.addView(tvDate);dt.addView(tvHijri);
    FrameLayout.LayoutParams dp2=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP);dp2.topMargin=U.dp(c,80)+act.inTop;top.addView(dt,dp2);
    root.addView(top,new LinearLayout.LayoutParams(-1,sceneH));
    // ---- arched card (overlaps scene bottom)
    Arch card=new Arch(c,pal,0xFFE8D39A);
    LinearLayout in=U.col(c);in.setGravity(Gravity.CENTER_HORIZONTAL);
    TextView l1=U.tv(c,th,Prefs.t(c,"الصلاة القادمة","Next prayer"),14,sub,false);l1.setGravity(Gravity.CENTER);in.addView(l1);
    tvNext=U.tv(c,th,"",32,txt,true);tvNext.setGravity(Gravity.CENTER);in.addView(tvNext);
    tvCd=U.tv(c,th,"",44,txt,true);tvCd.setTextDirection(View.TEXT_DIRECTION_LTR);tvCd.setGravity(Gravity.CENTER);in.addView(tvCd);
    LinearLayout rr=U.row(c);rr.setGravity(Gravity.CENTER);rr.addView(new Icons.V(c,Icons.CLOCK,16,sub,sub));tvRem=U.tv(c,th,Prefs.t(c,"متبقي على الأذان","until adhan"),14,sub,false);tvRem.setPadding(U.dp(c,6),0,0,0);rr.addView(tvRem);in.addView(rr);
    card.addView(in,new FrameLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.setMargins(U.dp(c,42),-U.dp(c,92),U.dp(c,42),0);root.addView(card,cl);
    // ---- sheet
    LinearLayout sheet=U.col(c);int sp=U.dp(c,14);sheet.setPadding(sp,U.dp(c,16),sp,U.dp(c,20));
    TextView ti=U.tv(c,th,Prefs.t(c,"مواقيت الصلاة اليوم","Today's prayer times"),15,th.text,true);
    LinearLayout trow=U.row(c);trow.addView(ti,new LinearLayout.LayoutParams(0,-2,1));trow.addView(new Icons.V(c,Icons.CAL,22,th.text,th.accentHome));sheet.addView(trow);
    strip=U.row(c);strip.setPadding(0,U.dp(c,8),0,0);sheet.addView(strip);
    // weather field: glyph, condition, temperature and today's high/low; hidden until there is a reading
    wxRow=U.row(c);wxRow.setBackground(U.round(th.card,18,c));wxRow.setElevation(U.dp(c,2));
    int wp=U.dp(c,14);wxRow.setPadding(wp,U.dp(c,12),wp,U.dp(c,12));
    wxIconBox=new FrameLayout(c);LinearLayout.LayoutParams wil=new LinearLayout.LayoutParams(-2,-2);wil.setMarginEnd(U.dp(c,12));wxRow.addView(wxIconBox,wil);
    LinearLayout wxTxt=U.col(c);
    wxDesc=U.tv(c,th,"",15,th.text,true);wxTxt.addView(wxDesc);
    wxHL=U.tv(c,th,"",12,th.sub,false);wxHL.setPadding(0,U.dp(c,3),0,0);wxTxt.addView(wxHL);
    wxRow.addView(wxTxt,new LinearLayout.LayoutParams(0,-2,1));
    wxTemp=U.tv(c,th,"",22,th.text,true);wxTemp.setPadding(U.dp(c,8),0,0,0);wxRow.addView(wxTemp);
    wxRow.setVisibility(View.GONE);
    LinearLayout.LayoutParams wxl=new LinearLayout.LayoutParams(-1,-2);wxl.topMargin=U.dp(c,10);sheet.addView(wxRow,wxl);
    // qibla button
    LinearLayout qb=U.row(c);qb.setBackground(U.round(th.card,18,c));qb.setPadding(U.dp(c,16),U.dp(c,16),U.dp(c,16),U.dp(c,16));qb.setElevation(U.dp(c,2));
    qb.addView(new Icons.V(c,Icons.COMPASS,30,th.accentHome,th.accentHome));
    TextView qt=U.tv(c,th,"",16,th.text,true);qt.setPadding(U.dp(c,12),0,0,0);qb.addView(qt,new LinearLayout.LayoutParams(0,-2,1));
    Icons.V ch=new Icons.V(c,Icons.CHEV,20,th.sub,th.sub);if(!ar)ch.setRotation(180);qb.addView(ch);
    double q=Engine.qibla(Engine.lat(c),Engine.lng(c));qt.setText(Prefs.t(c,"اتجاه القبلة ","Qibla direction ")+Engine.digits(c,Math.round(q)+"°"));
    qb.setOnClickListener(v->act.showTab(1));
    LinearLayout.LayoutParams ql=new LinearLayout.LayoutParams(-1,-2);ql.topMargin=U.dp(c,16);sheet.addView(qb,ql);
    GradientDrawable sbg=new GradientDrawable();sbg.setColor(th.bg);float r=U.dp(c,26);sbg.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});
    LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,-2);sl.topMargin=U.dp(c,6);
    // sheet sits behind the card (card has elevation), starts under card top half
    root.addView(sheet,sl);
    recompute();tick();
    return sv;
  }
  void recompute(){
    today=Engine.day(c,0);tomorrow=Engine.day(c,1);dk=Engine.dayKey(c);lastNext=-9;
    tvDate.setText(Engine.greg(c));tvHijri.setText(Engine.hijri(c));tvCity.setText(Engine.city(c));
    paintWeather();
  }
  /** Fills the weather field from the last reading; stays hidden when the weather is off or the reading is old. */
  void paintWeather(){
    if(wxRow==null)return;
    String d=Weather.desc(c);
    if(d==null){if(wxRow.getVisibility()!=View.GONE)wxRow.setVisibility(View.GONE);return;}
    String temp=Weather.text(c),hl=Weather.highLow(c);
    String line=d+"|"+temp+"|"+hl;
    if(line.equals(wxLastLine)&&wxRow.getVisibility()==View.VISIBLE)return;
    wxLastLine=line;
    int type=Weather.icon(Weather.code(c));
    if(type!=wxLastType){
      wxLastType=type;wxIconBox.removeAllViews();
      wxIconBox.addView(new Icons.V(c,type,28,th.accentHome,0xFFE0A93B),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    }
    wxDesc.setText(d);
    wxTemp.setText(temp==null?"":temp);
    wxHL.setText(hl==null?"":hl);wxHL.setVisibility(hl==null?View.GONE:View.VISIBLE);
    wxRow.setVisibility(View.VISIBLE);
  }
  void tick(){
    if(!Engine.dayKey(c).equals(dk))recompute();
    long now=System.currentTimeMillis();int nx=Engine.nextIdx(today,now);long target;
    if(nx<0){nx=0;target=tomorrow[0];}else target=today[nx];
    tvNext.setText(Engine.name(c,nx));tvCd.setText(Engine.fmtCountdown(c,target-now));
    paintWeather();
    if(nx!=lastNext){lastNext=nx;buildStrip(nx);}
  }
  void buildStrip(int nx){
    strip.removeAllViews();boolean ar=Prefs.ar(c);
    int[] ic={Icons.FAJR,Icons.SUNRISE,Icons.DHUHR,Icons.ASR,Icons.MAGHRIB,Icons.ISHA};
    for(int i=0;i<6;i++){
      boolean nxt=i==nx;LinearLayout col=U.col(c);col.setGravity(Gravity.CENTER_HORIZONTAL);
      TextView badge=U.tv(c,th,nxt?Prefs.t(c,"التالية","Next"):" ",10,0xFF0E3B2C,true);badge.setGravity(Gravity.CENTER);
      if(nxt){badge.setBackground(U.round(0xFF8EE0B0,9,c));badge.setPadding(U.dp(c,7),U.dp(c,1),U.dp(c,7),U.dp(c,1));}
      LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,U.dp(c,18));bl.bottomMargin=U.dp(c,3);col.addView(badge,bl);
      LinearLayout cell=U.col(c);cell.setGravity(Gravity.CENTER_HORIZONTAL);cell.setPadding(U.dp(c,2),U.dp(c,10),U.dp(c,2),U.dp(c,10));
      cell.setBackground(U.round(nxt?pal[0]:th.card,16,c));cell.setElevation(U.dp(c,nxt?4:1));
      int fg=nxt?(cardDarkText?0xFF10202B:0xFFFFFFFF):th.text;
      // 1.11.2: tapping a prayer opens that prayer's own page (its alerts and sounds), not always the next one.
      // Sunrise has no alert page, so its cell stays a plain readout.
      if(i!=1){final int pi=i;cell.setClickable(true);cell.setFocusable(true);
        cell.setOnClickListener(v->{SettingsView.page=-1;SettingsView.prayerPage=pi;SettingsView.scrollY=0;act.showTab(2);});}
      cell.addView(new Icons.V(c,ic[i],26,nxt?fg:th.accentHome,nxt?0xFFFFC857:0xFFE0A93B));
      TextView nm=U.tv(c,th,Engine.name(c,i),11,nxt?fg:th.sub,true);nm.setGravity(Gravity.CENTER);nm.setPadding(0,U.dp(c,6),0,U.dp(c,2));nm.setSingleLine(true);cell.addView(nm);
      String ft=Engine.fmt(c,today[i]);TextView tt=U.tv(c,th,ft,12,fg,true);tt.setGravity(Gravity.CENTER);tt.setSingleLine(true);cell.addView(tt);
      col.addView(cell,new LinearLayout.LayoutParams(-1,-2));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(U.dp(c,2),0,U.dp(c,2),0);strip.addView(col,lp);
    }
  }
  /** Theme picker opened from the button at the top of the home screen. Picking rebuilds the app on the same path the Settings row uses. */
  void themeSheet(){
    final android.app.Dialog d=new android.app.Dialog(act);d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
    String cur=U.theme(c);
    LinearLayout box=U.sheetBox(c,th,Prefs.t(c,"الوضع","Mode"),null);
    LinearLayout list=U.col(c);list.setPadding(0,U.dp(c,6),0,0);
    for(int i=0;i<U.THEMES.length;i++){
      final String id=U.THEMES[i];boolean on=id.equals(cur);
      LinearLayout r=U.row(c);r.setPadding(0,U.dp(c,14),0,U.dp(c,14));r.setTag("theme_row_"+id);
      r.addView(U.tv(c,th,Engine.digits(c,U.themeLabels(c)[i]),16,on?th.accent:th.text,on),new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(U.dp(c,22),U.dp(c,22));sl.setMargins(U.dp(c,10),0,U.dp(c,2),0);
      r.addView(new U.Swatch(c,id),sl);
      TextView ck=U.tv(c,th,on?"\u2713":"",17,th.accent,true);ck.setGravity(Gravity.CENTER);
      r.addView(ck,new LinearLayout.LayoutParams(U.dp(c,26),-2));
      r.setOnClickListener(v->{Prefs.put(c,"theme",id);d.dismiss();W.updateAll(c);act.recreate();});
      list.addView(r);
      View ln=new View(c);ln.setBackgroundColor(th.line);list.addView(ln,new LinearLayout.LayoutParams(-1,1));
    }
    box.addView(list);
    U.sheetShow(d,box);
  }
}
