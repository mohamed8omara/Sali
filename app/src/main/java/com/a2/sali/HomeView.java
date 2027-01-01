package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

/** The home screen of the 1.12.0 identity: greeting and date over a ghosted mosque, the next prayer in a
 *  gold-edged card with the countdown dial, the five prayers as a list, then sunrise, the ayah of the day
 *  and the weather. Every old control is still here — the theme button, the location chip, the prayer rows
 *  that open each prayer's page, the weather field — only the drawing changed. */
public class HomeView {
  Context c;U.Th th;MainActivity act;ScrollView sv;LinearLayout root;
  TextView tvGreet,tvTitle,tvDate,tvCity,tvName,tvWhen,tvTag;
  TextView tvHijri,tvCityCard;
  Roll tvClock;
  final TextView[] tileLbl=new TextView[3],tileValView=new TextView[3];
  final LinearLayout[] tileBox=new LinearLayout[3];
  LinearLayout rows;LinearLayout wxRow;FrameLayout wxIconBox;TextView wxDesc,wxHL,wxTemp;
  int wxLastType=-99;String wxLastLine="";
  long[] today,tomorrow,yesterday;String dk;int lastNext=-9;int[] pal;boolean cardDarkText;boolean ar;
  int ink,inkSub;
  HomeView(MainActivity a){act=a;c=a;th=U.th(c);}

  /** The wordmark: an arch outline, صَلِّ and the Latin name under it. */
  static class Logo extends View{
    U.Th th;Logo(Context c,U.Th t){super(c);th=t;}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension(U.dp(getContext(),104),U.dp(getContext(),54));}
    @Override protected void onDraw(Canvas cv){
      Context c=getContext();float W=getWidth(),H=getHeight();
      Paint s=new Paint(Paint.ANTI_ALIAS_FLAG);s.setStyle(Paint.Style.STROKE);
      s.setStrokeWidth(U.dp(c,1.2f));s.setColor(U.alpha(th.gold,0xAA));
      Path a=new Path();
      a.moveTo(W*0.14f,H*0.92f);a.lineTo(W*0.14f,H*0.44f);
      a.cubicTo(W*0.14f,H*0.20f,W*0.40f,H*0.16f,W*0.5f,H*0.02f);
      a.cubicTo(W*0.60f,H*0.16f,W*0.86f,H*0.20f,W*0.86f,H*0.44f);
      a.lineTo(W*0.86f,H*0.92f);
      cv.drawPath(a,s);
      Paint t=new Paint(Paint.ANTI_ALIAS_FLAG);t.setTypeface(U.font(c,true));
      t.setColor(th.text);t.setTextAlign(Paint.Align.CENTER);t.setTextSize(U.dp(c,24));
      cv.drawText("صَلِّ",W/2f,H*0.60f,t);
      t.setTypeface(U.font(c,false));t.setTextSize(U.dp(c,8));t.setColor(U.alpha(th.gold,0xEE));
      t.setLetterSpacing(0.38f);cv.drawText("SALI",W/2f,H*0.84f,t);
    }
  }

  View build(){
    ar=Prefs.ar(c);
    int sw=c.getResources().getDisplayMetrics().widthPixels;
    int idx=Prefs.i(c,"h_pal",6);
    // 2.2.4: with no tone of its own chosen, the card follows the theme (a dark card on a light page was
    // the one surface that never matched), and on top of that it takes the hour like the page does.
    boolean hd=Prefs.sp(c).contains("h_dark")?Prefs.b(c,"h_dark",true):!U.isDark(c);
    pal=U.cardTint(c,Palette.colors(idx,hd));
    cardDarkText=U.inkIsDark(pal[0])||U.inkIsDark(pal[1]);
    ink=cardDarkText?0xFF0B2A20:0xFFFBF7EA;
    inkSub=cardDarkText?0xCC0B2A20:0xB3FBF7EA;

    sv=new ScrollView(c);sv.setFillViewport(true);sv.setVerticalScrollBarEnabled(false);
    sv.setBackground(Ornament.page(c,th));
    root=U.col(c);int p=U.dp(c,18);root.setPadding(p,0,p,U.dp(c,26));
    sv.addView(root);

    // ---- the top band: the mosque scene ghosted into the page, with the header over it
    String sm=Prefs.s(c,"scene","auto");
    int bandH=(int)(sw*0.46f)+act.inTop;
    FrameLayout hero=new FrameLayout(c);
    if(!sm.equals("off")){
      ImageView scene=new ImageView(c);scene.setScaleType(ImageView.ScaleType.FIT_XY);
      scene.setImageBitmap(Scene.get(sw,bandH,Scene.phaseNow(c)));
      hero.addView(scene,new FrameLayout.LayoutParams(-1,bandH));
      // the scene keeps its own colours in the sky and only melts into the page where the text sits
      View wash=new View(c);wash.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        new int[]{U.alpha(th.bg,th.dark?0x3C:0x3A),U.alpha(th.bg,th.dark?0x74:0x86),U.alpha(th.bg,th.dark?0xCC:0xDE)}));
      hero.addView(wash,new FrameLayout.LayoutParams(-1,bandH));
      View fade=new View(c);
      fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{U.alpha(th.bg,0),th.bg}));
      hero.addView(fade,new FrameLayout.LayoutParams(-1,U.dp(c,140),Gravity.BOTTOM));
    }
    LinearLayout content=U.col(c);content.setPadding(U.dp(c,18),act.inTop+U.dp(c,10),U.dp(c,18),U.dp(c,4));
    // header: location chip, wordmark, mode and alerts
    FrameLayout hdr=new FrameLayout(c);
    LinearLayout chip=U.row(c);
    chip.setBackground(pillBg(false));chip.setPadding(U.dp(c,10),U.dp(c,5),U.dp(c,12),U.dp(c,5));
    chip.setMinimumHeight(btnH());
    chip.addView(new Icons.V(c,Icons.PIN,14,th.gold,th.gold));
    tvCity=U.tv(c,th,"",12,th.text,true);tvCity.setPadding(U.dp(c,5),0,0,0);tvCity.setMaxWidth(U.dp(c,96));tvCity.setSingleLine(true);tvCity.setEllipsize(android.text.TextUtils.TruncateAt.END);
    chip.addView(tvCity);
    chip.setOnClickListener(v->act.openSettings());
    hdr.addView(chip,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER_VERTICAL|Gravity.START));
    hdr.addView(new Logo(c,th),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    LinearLayout btns=U.row(c);
    FrameLayout mode=roundBtn(Icons.THEME);mode.setTag("theme_btn");mode.setContentDescription(Prefs.t(c,"الوضع","Mode"));
    mode.setOnClickListener(v->themeSheet());
    FrameLayout refreshBtn=roundBtn(Icons.REFRESH);refreshBtn.setContentDescription(Prefs.t(c,"تحديث","Refresh"));
    refreshBtn.setTag("refresh_btn");
    refreshBtn.setOnClickListener(v->refreshNow());
    FrameLayout bell=roundBtn(Icons.BELL);
    bell.setOnClickListener(v->{SettingsView.page=7;SettingsView.prayerPage=-1;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);});
    LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-2,-2);blp.setMarginStart(U.dp(c,8));
    btns.addView(refreshBtn);btns.addView(mode,blp);btns.addView(bell,blp);
    hdr.addView(btns,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER_VERTICAL|Gravity.END));
    content.addView(hdr,new LinearLayout.LayoutParams(-1,U.dp(c,58)));
    tvTag=U.tv(c,th,Prefs.t(c,"رفيقك لصلاتك في وقتها","Your companion for prayer on time"),10,U.alpha(th.goldText,0xEE),false);
    tvTag.setGravity(Gravity.CENTER);content.addView(tvTag,new LinearLayout.LayoutParams(-1,-2));
    // greeting, the big line and the date
    tvGreet=U.tv(c,th,Prefs.t(c,"السلام عليكم ورحمة الله","Peace and mercy be upon you"),13,th.goldText,false);
    LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-1,-2);gl.topMargin=U.dp(c,14);gl.bottomMargin=U.dp(c,2);content.addView(tvGreet,gl);
    // 2.2.7: the line above the prayer list is gone. The card already says what is next, in bigger type.
    tvTitle=U.tv(c,th,"",25,th.text,true);
    // 1.12.0: the date sits on the ghosted band, so it takes a colour that reads there in both themes
    tvDate=U.tv(c,th,"",13,th.dark?0xFFEDE7D4:0xFF3D4E44,false);
    tvDate.setPadding(0,U.dp(c,9),0,U.dp(c,3));tvDate.setLineSpacing(0,1.15f);
    content.addView(tvDate,new LinearLayout.LayoutParams(-1,-2));
    content.addView(new Ornament.Rule(c,th),new LinearLayout.LayoutParams(-1,-2));
    hero.addView(content,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
    root.addView(hero,new LinearLayout.LayoutParams(-1,-2));

    // ---- the next prayer card
    Ornament.Plate card=new Ornament.Plate(c,th,true);
    card.setColors(pal[0],pal[1]);
    LinearLayout in=U.col(c);in.setGravity(Gravity.CENTER_HORIZONTAL);in.setPadding(U.dp(c,16),U.dp(c,14),U.dp(c,16),U.dp(c,15));
    // ---- 2.2.6: the card rebuilt on the reference he sent. The date sits on one side and the city on the
    // other, the next prayer's name is the largest thing on the card, the countdown lives in a small dial
    // with «الأذان بعد …» and a sound button beside it, and three tiles carry the prayer that just passed,
    // sunrise, and the one after next. Our own time-of-day surface stays underneath all of it.
    // ---- 2.2.6: the card on the reference's idea, not its mistakes. No dial at all: the date on one side
    // and the city on the other, the next prayer's name large with the hh:mm:ss countdown beside it, the
    // remaining time in words under the name, and three tiles for the prayer that passed, sunrise and the
    // one after next. Our own time-of-day surface stays underneath.
    int cGold=cardDarkText?0xFF7A5C10:U.alpha(th.gold,0xEE);
    // in a right-to-left row the first child sits on the right: the city there, the date on the left
    LinearLayout topRow=U.row(c);topRow.setGravity(Gravity.CENTER_VERTICAL);
    LinearLayout cityBox=U.row(c);cityBox.setGravity(Gravity.CENTER_VERTICAL);
    cityBox.addView(new Icons.V(c,Icons.PIN,13,cGold,cGold));
    tvCityCard=U.tv(c,th,Engine.city(c),11,cGold,false);
    tvCityCard.setPadding(U.dp(c,5),0,0,0);cityBox.addView(tvCityCard);
    topRow.addView(cityBox);
    topRow.addView(new View(c),new LinearLayout.LayoutParams(0,1,1f));
    tvHijri=U.tv(c,th,"",11,cGold,false);topRow.addView(tvHijri);
    in.addView(topRow,new LinearLayout.LayoutParams(-1,-2));

    LinearLayout nameRow=U.row(c);nameRow.setGravity(Gravity.CENTER_VERTICAL);
    tvName=U.tv(c,th,"",23,ink,true);nameRow.addView(tvName);
    Icons.V mo=new Icons.V(c,Icons.ISHA,16,th.gold,th.gold);
    LinearLayout.LayoutParams mlp=new LinearLayout.LayoutParams(-2,-2);mlp.setMarginStart(U.dp(c,7));nameRow.addView(mo,mlp);
    nameRow.addView(new View(c),new LinearLayout.LayoutParams(0,1,1f));
    // 2.2.9: the countdown is drawn by Roll, so a digit that changes rolls instead of snapping
    tvClock=new Roll(c);tvClock.style(21,ink,true);
    tvClock.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    nameRow.addView(tvClock);
    LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(-1,-2);nlp.topMargin=U.dp(c,8);in.addView(nameRow,nlp);

    tvWhen=U.tv(c,th,"",12,inkSub,false);
    LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(-1,-2);wlp.topMargin=U.dp(c,4);in.addView(tvWhen,wlp);

    // 2.2.7: three consecutive events of the day, never a jump over one. The next prayer sits inside the
    // window (he saw fajr, sunrise, asr while dhuhr was next), so the window is the three ending at it,
    // slid back inside the day when it would run past either end.
    LinearLayout tiles=U.row(c);
    for(int k=0;k<3;k++){
      tileValView[k]=tileVal();
      LinearLayout t=tile("",tileValView[k]);tileBox[k]=t;
      tileLbl[k]=(TextView)tileValView[k].getTag();
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);
      if(k>0)lp.setMarginStart(U.dp(c,8));
      tiles.addView(t,lp);
      Anim.press(t);
    }
    LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(-1,-2);tlp.topMargin=U.dp(c,12);in.addView(tiles,tlp);
    card.addView(in,new FrameLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);clp.topMargin=U.dp(c,16);root.addView(card,clp);
    // 2.2.9: the page assembles itself instead of appearing all at once
    Anim.rise(card,0,12);
    Anim.riseEach(tiles,45,140);

    // ---- the five prayers
    Ornament.Plate list=new Ornament.Plate(c,th,false);
    rows=U.col(c);rows.setPadding(U.dp(c,7),U.dp(c,7),U.dp(c,7),U.dp(c,7));
    list.addView(rows,new FrameLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(-1,-2);llp.topMargin=U.dp(c,14);root.addView(list,llp);

    // ---- sunrise and the ayah of the day
    LinearLayout duo=U.row(c);
    // 2.2.7: the sunrise plate is gone (sunrise has its own row now); the ayah takes the full width
    Ornament.Plate ay=new Ornament.Plate(c,th,false);
    LinearLayout ayIn=U.col(c);ayIn.setPadding(U.dp(c,13),U.dp(c,12),U.dp(c,13),U.dp(c,13));
    LinearLayout ayTop=U.row(c);
    ayTop.addView(new Ornament.Badge(c,th,Icons.BOOK,30,false));
    TextView al=U.tv(c,th,Prefs.t(c,"آية اليوم","Ayah of the day"),11,th.sub,false);
    LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(-1,-2);alp.setMarginStart(U.dp(c,8));ayTop.addView(al,alp);
    ayIn.addView(ayTop);
    TextView at=U.tv(c,th,Ayah.text(c),12,th.text,false);at.setPadding(0,U.dp(c,9),0,0);at.setMaxLines(3);ayIn.addView(at);
    TextView ar2=U.tv(c,th,Ayah.ref(c),10,U.alpha(th.gold,0xDD),false);ar2.setPadding(0,U.dp(c,6),0,0);ayIn.addView(ar2);
    ay.addView(ayIn);
    duo.addView(ay,new LinearLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams dup=new LinearLayout.LayoutParams(-1,-2);dup.topMargin=U.dp(c,14);root.addView(duo,dup);

    // ---- the weather reading (unchanged behaviour, new surface)
    Ornament.Plate wxPlate=new Ornament.Plate(c,th,false);
    wxRow=U.row(c);int wp=U.dp(c,13);wxRow.setPadding(wp,U.dp(c,12),wp,U.dp(c,12));
    wxIconBox=new FrameLayout(c);LinearLayout.LayoutParams wil=new LinearLayout.LayoutParams(-2,-2);wil.setMarginEnd(U.dp(c,12));wxRow.addView(wxIconBox,wil);
    LinearLayout wxTxt=U.col(c);
    wxDesc=U.tv(c,th,"",14,th.text,true);wxTxt.addView(wxDesc);
    wxHL=U.tv(c,th,"",11,th.sub,false);wxHL.setPadding(0,U.dp(c,3),0,0);wxTxt.addView(wxHL);
    wxRow.addView(wxTxt,new LinearLayout.LayoutParams(0,-2,1));
    wxTemp=U.tv(c,th,"",20,th.gold,true);wxTemp.setPadding(U.dp(c,8),0,0,0);wxRow.addView(wxTemp);
    wxPlate.addView(wxRow,new FrameLayout.LayoutParams(-1,-2));
    wxPlate.setVisibility(View.GONE);tvWxPlate=wxPlate;
    LinearLayout.LayoutParams wxp=new LinearLayout.LayoutParams(-1,-2);wxp.topMargin=U.dp(c,14);root.addView(wxPlate,wxp);

    recompute();tick();
    return sv;
  }
  TextView tvSun;View tvWxPlate;
  /** 2.2.6: one of the three small tiles under the dial. The value view keeps its label as a tag so the
   *  tick can rename it when the prayer it names changes. */
  TextView tileVal(){TextView v=U.tv(c,th,"",13,ink,true);v.setGravity(Gravity.CENTER);
    v.setIncludeFontPadding(false);v.setSingleLine(true);return v;}
  LinearLayout tile(String label,TextView val){
    LinearLayout t=U.col(c);t.setGravity(Gravity.CENTER);
    t.setBackground(pillBg(false));t.setPadding(U.dp(c,8),U.dp(c,6),U.dp(c,8),U.dp(c,6));
    TextView l=U.tv(c,th,label,10,inkSub,false);l.setGravity(Gravity.CENTER);l.setIncludeFontPadding(false);
    l.setSingleLine(true);t.addView(l);
    val.setPadding(0,U.dp(c,3),0,0);t.addView(val);val.setTag(l);
    return t;
  }
  void openPrayer(int i){SettingsView.page=-1;SettingsView.prayerPage=i;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);}
  /** 2.2.6: the same four states as a symbol, so the chip reads at a glance. */
  int alertIcon(int i){
    if(!Prefs.b(c,"en_"+i,true))return Icons.MUTE;
    if(Prefs.b(c,"silent_"+i,false))return Icons.VIB;
    return Prefs.b(c,"vib_"+i,true)?Icons.SOUND_VIB:Icons.SOUND;
  }
  /** 2.2.6: the kind of alert a prayer is set to, in his four states. */
  String alertKind(android.content.Context cc,int i){
    boolean sil=Prefs.b(cc,"silent_"+i,false),vib=Prefs.b(cc,"vib_"+i,true);
    if(sil)return Prefs.t(cc,"اهتزاز","Vibrate");
    return vib?Prefs.t(cc,"صوت + اهتزاز","Sound + vibrate"):Prefs.t(cc,"صوت","Sound");
  }
  /** A span in words, for the line under the name: «٢ ساعة و١٤ دقيقة». */
  String words(long ms){
    long m=Math.max(0,ms)/60000L;long h=m/60,mm=m%60;
    if(h<=0)return numUnit(mm,"دقيقة","دقيقتين","دقائق","min");
    String hs=numUnit(h,"ساعة","ساعتين","ساعات","hr");
    if(mm==0)return hs;
    return hs+Prefs.t(c," و"," ")+numUnit(mm,"دقيقة","دقيقتين","دقائق","min");
  }
  /** 2.2.7: Arabic drops the numeral on one and two — «ساعتين ودقيقتين», not «٢ ساعتين و٢ دقيقتين» —
   *  and takes the plural for three to ten, the singular again above that. */
  String numUnit(long n,String one,String two,String many,String en){
    if(n==1)return Prefs.t(c,one,en);
    if(n==2)return Prefs.t(c,two,"2 "+en);
    String w=n>=3&&n<=10?many:one;
    return Engine.digits(c,""+n)+" "+Prefs.t(c,w,en);
  }
  /** A span short enough for a tile: «٦ س ٢٥ د», so it cannot be read as a clock time. */
  String dur(long ms){
    long m=Math.max(0,ms)/60000L;long h=m/60,mm=m%60;
    if(h<=0)return Engine.digits(c,""+mm)+Prefs.t(c," د"," min");
    if(mm==0)return Engine.digits(c,""+h)+Prefs.t(c," س"," hr");
    return Engine.digits(c,""+h)+Prefs.t(c," س "," hr ")+Engine.digits(c,""+mm)+Prefs.t(c," د"," min");
  }
  /** Hours and minutes of a span, in the app's numerals. */
  String hms(long ms){
    long m=Math.max(0,ms)/60000L;
    return Engine.digits(c,String.format(Locale.US,"%d:%02d",m/60,m%60));
  }
  /** The prayer after the one that is next, skipping sunrise (which has no adhan). */
  int afterNext(int nx){
    for(int k=1;k<=6;k++){int j=(nx+k)%6;if(j==1)continue;if(j!=nx)return j;}
    return 0;
  }
  /** 2.2.7: this button is the location button and nothing else. It asks for a fresh fix; the times, the
   *  date and the weather follow from the new place on their own, and are not force-refreshed here. */
  void refreshNow(){
    try{act.fetchLocation();}catch(Exception e){}
    Toast.makeText(c,Prefs.t(c,"جارٍ تحديث الموقع","Updating location"),Toast.LENGTH_SHORT).show();
  }
  long lastTint=0;
  /** 2.2.3: repaints the page for the hour without rebuilding it: the surfaces move, the text does not. */
  void retint(){
    try{
      U.retint(c,th);
      sv.setBackground(Ornament.page(c,th));
      repaint(sv);
    }catch(Exception e){}
  }
  static void repaint(View v){
    v.invalidate();
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)repaint(g.getChildAt(i));}
  }

  // ---- 2.2.6: one family for every control on this screen. Chips, the sunrise note, the tiles and the
  // header buttons share one corner radius, one height, one padding, one type size and one pair of
  // states, so nothing looks like it came from another app.
  static final int CR=14;            // corner radius, dp
  int pillH(){return U.dp(c,28);}    // small controls
  int btnH(){return U.dp(c,34);}     // header buttons and the location chip
  /** The two states of the family: a quiet surface, or the gold one for something that is on. */
  GradientDrawable pillBg(boolean on){
    GradientDrawable g=new GradientDrawable();g.setCornerRadius(U.dp(c,CR));
    g.setColor(on?U.alpha(th.gold,0x2E):(th.dark?0x1FFFFFFF:0x0D000000));
    g.setStroke(Math.max(1,U.dp(c,1)),U.alpha(th.gold,on?0x77:(th.dark?0x66:0x55)));
    return g;
  }
  /** Same family, sitting on the gold row: the surface is the card's own ink instead of the theme gold. */
  GradientDrawable pillBgOnGold(boolean on){
    GradientDrawable g=new GradientDrawable();g.setCornerRadius(U.dp(c,CR));
    g.setColor(U.alpha(0xFF0B2A20,on?0x22:0x14));
    g.setStroke(Math.max(1,U.dp(c,1)),U.alpha(0xFF0B2A20,on?0x55:0x33));
    return g;
  }
  TextView pill(String text,boolean on,boolean onGold){
    TextView v=U.tv(c,th,text,10,onGold?0xFF0B2A20:(on?th.gold:th.sub),true);
    v.setGravity(Gravity.CENTER);v.setIncludeFontPadding(false);v.setSingleLine(true);
    v.setMinHeight(pillH());v.setPadding(U.dp(c,10),U.dp(c,3),U.dp(c,10),U.dp(c,3));
    v.setBackground(onGold?pillBgOnGold(on):pillBg(on));
    if(!on&&!onGold)v.setAlpha(0.6f);
    return v;
  }
  /** 2.2.7: one icon, one switch. Coloured when on, dim when off, with a wide enough target to hit. */
  View iconToggle(int icon,boolean on,boolean onGold,String cd,String tag,Runnable act){
    FrameLayout f=new FrameLayout(c);
    f.setBackground(onGold?pillBgOnGold(false):pillBg(false));
    int col=onGold?0xFF0B2A20:(on?th.gold:th.sub);
    f.addView(new Icons.V(c,icon,17,col,col),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    if(!on){
      // 2.2.8: a state you can see. Off draws a bar through the icon and drops the whole button back.
      View bar=new View(c);bar.setBackgroundColor(U.alpha(onGold?0xFF0B2A20:th.sub,0xCC));
      FrameLayout.LayoutParams bl=new FrameLayout.LayoutParams(U.dp(c,19),Math.max(2,U.dp(c,1.6f)),Gravity.CENTER);
      f.addView(bar,bl);
      f.setAlpha(0.55f);
    }
    f.setLayoutParams(new LinearLayout.LayoutParams(U.dp(c,38),pillH()));
    f.setContentDescription(cd);f.setTag(tag);
    f.setOnClickListener(v->act.run());
    return f;
  }
  FrameLayout roundBtn(int icon){
    FrameLayout f=new FrameLayout(c);
    f.setBackground(pillBg(false));
    f.addView(new Icons.V(c,icon,18,th.gold,th.gold),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    f.setLayoutParams(new LinearLayout.LayoutParams(btnH(),btnH()));
    return f;
  }

  void recompute(){
    today=Engine.day(c,0);tomorrow=Engine.day(c,1);yesterday=Engine.day(c,-1);dk=Engine.dayKey(c);lastNext=-9;
    if(tvDate!=null)tvDate.setText(Engine.dateLine(c).replace("  •  ","  |  "));
    tvCity.setText(Engine.city(c));
    paintWeather();
  }
  void paintWeather(){
    if(wxRow==null)return;
    // 2.3.2: the reading names its place — «صافي في طنطا» — and follows the city setting like the header
    String d=Weather.sentence(c);
    if(d==null){if(tvWxPlate!=null&&tvWxPlate.getVisibility()!=View.GONE)tvWxPlate.setVisibility(View.GONE);return;}
    String temp=Weather.text(c),hl=Weather.highLow(c);
    String line=d+"|"+temp+"|"+hl;
    if(line.equals(wxLastLine)&&tvWxPlate.getVisibility()==View.VISIBLE)return;
    wxLastLine=line;
    int type=Weather.icon(Weather.code(c));
    if(type!=wxLastType){wxLastType=type;wxIconBox.removeAllViews();
      wxIconBox.addView(new Icons.V(c,type,26,th.gold,th.gold),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));}
    wxDesc.setText(d);wxTemp.setText(temp==null?"":temp);
    wxHL.setText(hl==null?"":hl);wxHL.setVisibility(hl==null?View.GONE:View.VISIBLE);
    tvWxPlate.setVisibility(View.VISIBLE);
  }
  void tick(){
    if(!Engine.dayKey(c).equals(dk))recompute();
    // 2.2.3: the page colour drifts with the hour. Re-checked a few times an hour, in place, so the screen
    // follows the clock without being rebuilt; the shift between two checks is far too small to see.
    long wall=Engine.nowMs();
    if(wall-lastTint>4*60000L){lastTint=wall;retint();}
    long now=Engine.nowMs();int nx=Engine.nextIdx(today,now);long target,prev;
    if(nx<0){nx=0;target=tomorrow[0];prev=today[5];}
    else{target=today[nx];prev=nx==0?(yesterday!=null?yesterday[5]:today[0]-6*3600000L):today[nx-1];}
    long span=Math.max(60000L,target-prev);
    float frac=(float)((now-prev)/(double)span);
    tvName.setText(Engine.name(c,nx));
    long rem=Math.max(0,target-now)/1000;
    // 2.2.6: the countdown sits beside the name in hh:mm:ss, and the same span is spelled out under it
    tvClock.set(Engine.countdown(c,rem*1000));
    tvWhen.setText(Prefs.t(c,"باقي ","")+words(rem*1000));
    if(tileValView[0]!=null){
      // 2.2.9: the coming prayer sits in the middle, with the event before it on one side and the one after
      // it on the other — «الشروق، الظهر، العصر». The window slides on its own when the next prayer changes.
      int st=Math.max(0,Math.min(nx-1,3));
      for(int k=0;k<3;k++){
        int idx=st+k;
        tileLbl[k].setText(Engine.name(c,idx));
        long when=today[idx];
        String pre=idx<nx?Prefs.t(c,"قبل ",""):idx==nx?Prefs.t(c,"باقي ",""):Prefs.t(c,"بعد ","");
        tileValView[k].setText(pre+dur(Math.abs(when-now)));
        boolean here=idx==nx;
        tileValView[k].setAlpha(here?1f:0.85f);
        tileValView[k].setTextColor(here?0xFFFFFFFF:ink);
        if(tileLbl[k]!=null)tileLbl[k].setTextColor(here?0xFFF0D98A:inkSub);
        // 2.2.9: the coming prayer's tile takes the gold surface, so the eye lands on it first
        if(tileBox[k]!=null)tileBox[k].setBackground(pillBg(here));
      }
      String[] hj=Engine.hijriParts(c);
      tvHijri.setText(Engine.digits(c,hj[0]+" "+hj[1]+" "+hj[2])+" \u0647\u0640");
      tvCityCard.setText(Engine.city(c));
    }
    paintWeather();
    if(nx!=lastNext){lastNext=nx;buildRows(nx);}
  }
  void buildRows(int nx){
    rows.removeAllViews();boolean ar=Prefs.ar(c);
    // 1.12.0: the "Prayer list style" setting (list / cards) drives the home list again.
    if("grid".equals(Prefs.s(c,"style","list"))){buildCards(nx);return;}
    // 2.2.6: sunrise sits between fajr and dhuhr, in his order: فجر شروق ظهر عصر مغرب عشاء
    int[] ic={Icons.FAJR,Icons.SUNRISE,Icons.DHUHR,Icons.ASR,Icons.MAGHRIB,Icons.ISHA};
    int[] idxs={0,1,2,3,4,5};
    for(int k=0;k<idxs.length;k++){
      final int i=idxs[k];boolean nxt=i==nx;boolean past=today[i]<Engine.nowMs();boolean sun=i==1;
      LinearLayout row=U.row(c);
      // 2.2.6: the block is shorter now; the numbers still read at arm's length
      row.setPadding(U.dp(c,10),U.dp(c,5),U.dp(c,10),U.dp(c,5));
      int fg=nxt?0xFF0B2A20:th.text,fgSub=nxt?0xBB0B2A20:th.sub;
      if(nxt){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xFFE0BF57,th.gold});
        g.setCornerRadius(U.dp(c,18));row.setBackground(g);
      }
      row.addView(new Ornament.Badge(c,th,ic[i],28,nxt),new LinearLayout.LayoutParams(-2,-2));
      LinearLayout tx=U.col(c);tx.setPadding(U.dp(c,12),0,U.dp(c,8),0);
      TextView nm=U.tv(c,th,Engine.name(c,i),15,fg,true);nm.setSingleLine(true);
      nm.setEllipsize(android.text.TextUtils.TruncateAt.END);tx.addView(nm);
      row.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
      TextView tm=U.tv(c,th,Engine.fmt(c,today[i]),13,fg,true);tm.setTextDirection(View.TEXT_DIRECTION_LTR);
      tm.setSingleLine(true);tm.setMinWidth(U.dp(c,46));tm.setGravity(ar?Gravity.LEFT:Gravity.RIGHT);row.addView(tm);
      if(nxt){
        // 2.2.7: the gold row already says which prayer is next; the extra chip squeezed the name and the
        // time into two lines, so the row keeps the space instead
        LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(U.dp(c,10),-2);row.addView(new View(c),cl);
      }else{
        // 2.2.8: the tick beside a passed prayer's time is gone. It read as a mystery mark, and the row
        // already shows what is past by the way it is drawn.
        LinearLayout.LayoutParams ck=new LinearLayout.LayoutParams(U.dp(c,23),-2);ck.setMarginStart(U.dp(c,8));row.addView(new View(c),ck);
      }
      // 1.11.2 kept: a prayer row opens that prayer's own page (its alerts and sounds).
      // 2.2.6: two controls on the row, as he described. One turns this prayer's alert on and off, the other
      // picks the kind: adhan with vibration, adhan alone, or vibration alone. The rest of the row still
      // opens that prayer's own page.
      if(sun){
        // 2.2.8: sunrise is not a prayer, so the row is drawn as unavailable rather than as one that is
        // missing its controls: dimmed name and time, and a note that says why.
        row.setAlpha(0.72f);
        TextView no=pill(Prefs.t(c,"مش صلاة — بلا أذان","Not a prayer"),false,false);
        LinearLayout.LayoutParams nlp2=new LinearLayout.LayoutParams(-2,-2);nlp2.setMarginStart(U.dp(c,6));
        row.addView(no,nlp2);
        rows.addView(row,new LinearLayout.LayoutParams(-1,-2));
        if(k<idxs.length-1){
          View ln2=new View(c);ln2.setBackgroundColor(th.line);
          LinearLayout.LayoutParams ll2=new LinearLayout.LayoutParams(-1,1);ll2.setMargins(U.dp(c,48),0,U.dp(c,12),0);
          rows.addView(ln2,ll2);
        }
        continue;
      }
      final boolean alEn=Prefs.b(c,"en_"+i,true);
      // 2.2.8: one switch look on every row — the theme gold track and a white knob — so the gold row's
      // switch reads as on like the rest instead of as a dark, apparently-off control
      SettingsView.Sw alSw=new SettingsView.Sw(c,alEn,th.gold,U.alpha(0xFFFFFF,0x33),0xFFFFFFFF,ar);
      alSw.setTag("alert_"+i);
      alSw.act=()->{Prefs.put(c,"en_"+i,alSw.on);Scheduler.refreshAll(c);buildRows(lastNext<0?0:lastNext);};
      LinearLayout.LayoutParams swl=new LinearLayout.LayoutParams(-2,-2);swl.setMarginStart(U.dp(c,8));
      row.addView(alSw,swl);
      // 2.2.7: two symbols instead of the words. Sound and vibration are each their own switch, so the
      // row shows four states without a single label: lit when on, dim when off.
      final boolean sndOn=!Prefs.b(c,"silent_"+i,false),vibOn=Prefs.b(c,"vib_"+i,true);
      View snd=iconToggle(Icons.SOUND,sndOn&&alEn,nxt,Prefs.t(c,"الصوت","Sound"),"snd_"+i,()->{
        Prefs.put(c,"silent_"+i,sndOn);Prefs.put(c,"en_"+i,true);Scheduler.refreshAll(c);
        buildRows(lastNext<0?0:lastNext);
      });
      LinearLayout.LayoutParams sl1=new LinearLayout.LayoutParams(-2,-2);sl1.setMarginStart(U.dp(c,6));row.addView(snd,sl1);
      View vib=iconToggle(Icons.VIB,vibOn&&alEn,nxt,Prefs.t(c,"الاهتزاز","Vibration"),"vib_"+i,()->{
        Prefs.put(c,"vib_"+i,!vibOn);Prefs.put(c,"en_"+i,true);Scheduler.refreshAll(c);
        buildRows(lastNext<0?0:lastNext);
      });
      LinearLayout.LayoutParams sl2=new LinearLayout.LayoutParams(-2,-2);sl2.setMarginStart(U.dp(c,4));row.addView(vib,sl2);
      View.OnClickListener open=v->{SettingsView.page=-1;SettingsView.prayerPage=i;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);};
      row.setOnClickListener(open);row.setClickable(true);tx.setOnClickListener(open);tx.setClickable(true);
      rows.addView(row,new LinearLayout.LayoutParams(-1,-2));
      Anim.rise(row,k*35,8);
      Anim.press(row);
      if(k<idxs.length-1){
        View ln=new View(c);ln.setBackgroundColor(th.line);
        LinearLayout.LayoutParams ll=new LinearLayout.LayoutParams(-1,1);ll.setMargins(U.dp(c,48),0,U.dp(c,12),0);
        rows.addView(ln,ll);
      }
    }
  }

  /** The "cards" style: the same five prayers as compact tiles, two per row, next one in gold. */
  void buildCards(int nx){
    int[] ic={Icons.FAJR,Icons.SUNRISE,Icons.DHUHR,Icons.ASR,Icons.MAGHRIB,Icons.ISHA};
    int[] idxs={0,1,2,3,4,5};
    for(int k=0;k<idxs.length;k+=2){
      LinearLayout row=U.row(c);
      for(int q=0;q<2;q++){
        int kk=k+q;
        LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,-2,1f);
        if(q==1)cell.setMarginStart(U.dp(c,10));
        if(kk>=idxs.length){row.addView(new View(c),cell);continue;}
        final int i=idxs[kk];boolean nxt=i==nx;boolean past=today[i]<Engine.nowMs();
        FrameLayout tile=new FrameLayout(c);
        GradientDrawable g=new GradientDrawable();
        if(nxt)g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFFE0BF57,th.gold});
        else{g.setColor(th.card2);}
        g.setCornerRadius(U.dp(c,16));g.setStroke(Math.max(1,U.dp(c,1)),nxt?0x00000000:U.alpha(th.gold,th.dark?0x33:0x2E));
        tile.setBackground(g);
        LinearLayout in=U.col(c);in.setPadding(U.dp(c,11),U.dp(c,10),U.dp(c,11),U.dp(c,10));
        int fg=nxt?0xFF0B2A20:th.text,fgSub=nxt?0xBB0B2A20:th.sub;
        LinearLayout top=U.row(c);
        top.addView(new Ornament.Badge(c,th,ic[i],26,nxt),new LinearLayout.LayoutParams(-2,-2));
        TextView nm=U.tv(c,th,Engine.name(c,i),13,fg,true);nm.setGravity(ar?Gravity.RIGHT:Gravity.LEFT);
        LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(0,-2,1);nlp.setMarginStart(U.dp(c,7));top.addView(nm,nlp);
        if(past&&i!=1)top.addView(new Icons.V(c,Icons.CHECK,13,U.alpha(nxt?0xFF0B2A20:th.gold,0xCC),U.alpha(nxt?0xFF0B2A20:th.gold,0xCC)),new LinearLayout.LayoutParams(-2,-2));
        if(i!=1){
          int kc=nxt?0xCC0B2A20:th.gold;
          LinearLayout.LayoutParams kl=new LinearLayout.LayoutParams(-2,-2);kl.setMarginStart(U.dp(c,6));
          top.addView(new Icons.V(c,alertIcon(i),14,kc,kc),kl);
        }
        in.addView(top);
        TextView tm=U.tv(c,th,Engine.fmt(c,today[i]),15,fg,true);tm.setTextDirection(View.TEXT_DIRECTION_LTR);
        tm.setGravity(ar?Gravity.RIGHT:Gravity.LEFT);tm.setPadding(0,U.dp(c,4),0,0);in.addView(tm);
        tile.addView(in,new FrameLayout.LayoutParams(-1,-2));
        View.OnClickListener open=v->{SettingsView.page=-1;SettingsView.prayerPage=i;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);};
        tile.setOnClickListener(open);tile.setClickable(true);
        row.addView(tile,cell);
      }
      LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,-2);
      if(k>0)rlp.topMargin=U.dp(c,10);
      rows.addView(row,rlp);
    }
  }

  /** Theme picker opened from the button at the top of the home screen. */
  void themeSheet(){
    final android.app.Dialog d=new android.app.Dialog(act);d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
    String cur=U.theme(c);
    LinearLayout box=U.sheetBox(c,th,Prefs.t(c,"الوضع","Mode"),null);
    LinearLayout list=U.col(c);list.setPadding(0,U.dp(c,6),0,0);
    for(int i=0;i<U.THEMES.length;i++){
      final String id=U.THEMES[i];boolean on=id.equals(cur);
      LinearLayout r=U.row(c);r.setPadding(0,U.dp(c,14),0,U.dp(c,14));r.setTag("theme_row_"+id);
      r.addView(U.tv(c,th,Engine.digits(c,U.themeLabels(c)[i]),16,on?th.gold:th.text,on),new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(U.dp(c,22),U.dp(c,22));sl.setMargins(U.dp(c,10),0,U.dp(c,2),0);
      r.addView(new U.Swatch(c,id),sl);
      TextView ck=U.tv(c,th,on?"\u2713":"",17,th.gold,true);ck.setGravity(Gravity.CENTER);
      r.addView(ck,new LinearLayout.LayoutParams(U.dp(c,26),-2));
      r.setOnClickListener(v->{Prefs.put(c,"theme",id);d.dismiss();W.updateAll(c);act.recreate();});
      list.addView(r);
      View ln=new View(c);ln.setBackgroundColor(th.line);list.addView(ln,new LinearLayout.LayoutParams(-1,1));
    }
    box.addView(list);
    U.sheetShow(d,box);
  }
}
