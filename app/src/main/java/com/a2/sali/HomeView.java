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
  Ring ring;LinearLayout rows;LinearLayout wxRow;FrameLayout wxIconBox;TextView wxDesc,wxHL,wxTemp;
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
    GradientDrawable cg=new GradientDrawable();cg.setCornerRadius(U.dp(c,30));
    cg.setColor(th.dark?0x1FFFFFFF:0x0D000000);cg.setStroke(Math.max(1,U.dp(c,1)),U.alpha(th.gold,th.dark?0x66:0x55));
    chip.setBackground(cg);chip.setPadding(U.dp(c,10),U.dp(c,7),U.dp(c,12),U.dp(c,7));
    chip.addView(new Icons.V(c,Icons.PIN,14,th.gold,th.gold));
    tvCity=U.tv(c,th,"",12,th.text,true);tvCity.setPadding(U.dp(c,5),0,0,0);tvCity.setMaxWidth(U.dp(c,96));tvCity.setSingleLine(true);tvCity.setEllipsize(android.text.TextUtils.TruncateAt.END);
    chip.addView(tvCity);
    chip.setOnClickListener(v->act.openSettings());
    hdr.addView(chip,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER_VERTICAL|Gravity.START));
    hdr.addView(new Logo(c,th),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    LinearLayout btns=U.row(c);
    FrameLayout mode=roundBtn(Icons.THEME);mode.setTag("theme_btn");mode.setContentDescription(Prefs.t(c,"الوضع","Mode"));
    mode.setOnClickListener(v->themeSheet());
    FrameLayout bell=roundBtn(Icons.BELL);
    bell.setOnClickListener(v->{SettingsView.page=7;SettingsView.prayerPage=-1;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);});
    LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-2,-2);blp.setMarginStart(U.dp(c,8));
    btns.addView(mode);btns.addView(bell,blp);
    hdr.addView(btns,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER_VERTICAL|Gravity.END));
    content.addView(hdr,new LinearLayout.LayoutParams(-1,U.dp(c,58)));
    tvTag=U.tv(c,th,Prefs.t(c,"رفيقك لصلاتك في وقتها","Your companion for prayer on time"),10,U.alpha(th.goldText,0xEE),false);
    tvTag.setGravity(Gravity.CENTER);content.addView(tvTag,new LinearLayout.LayoutParams(-1,-2));
    // greeting, the big line and the date
    tvGreet=U.tv(c,th,Prefs.t(c,"السلام عليكم ورحمة الله","Peace and mercy be upon you"),13,th.goldText,false);
    LinearLayout.LayoutParams gl=new LinearLayout.LayoutParams(-1,-2);gl.topMargin=U.dp(c,18);content.addView(tvGreet,gl);
    tvTitle=U.tv(c,th,Prefs.t(c,"حان وقت الصلاة القادمة","It is time for the next prayer"),25,th.text,true);
    tvTitle.setPadding(0,U.dp(c,3),0,0);content.addView(tvTitle);
    // 1.12.0: the date sits on the ghosted band, so it takes a colour that reads there in both themes
    tvDate=U.tv(c,th,"",13,th.dark?0xFFEDE7D4:0xFF3D4E44,false);
    tvDate.setPadding(0,U.dp(c,9),0,U.dp(c,3));tvDate.setLineSpacing(0,1.15f); // 2.2.1: this argument is a line-height multiplier, not dptvDate.setSingleLine(false);
    content.addView(tvDate,new LinearLayout.LayoutParams(-1,-2));
    content.addView(new Ornament.Rule(c,th),new LinearLayout.LayoutParams(-1,-2));
    hero.addView(content,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
    root.addView(hero,new LinearLayout.LayoutParams(-1,-2));

    // ---- the next prayer card
    Ornament.Plate card=new Ornament.Plate(c,th,true);
    card.setColors(pal[0],pal[1]);
    LinearLayout in=U.col(c);in.setGravity(Gravity.CENTER_HORIZONTAL);in.setPadding(U.dp(c,16),U.dp(c,14),U.dp(c,16),U.dp(c,15));
    TextView lbl=U.tv(c,th,Prefs.t(c,"الصلاة القادمة","Next prayer"),12,cardDarkText?0xFF7A5C10:U.alpha(th.gold,0xEE),false);lbl.setGravity(Gravity.CENTER);in.addView(lbl);
    LinearLayout nameRow=U.row(c);nameRow.setGravity(Gravity.CENTER);
    tvName=U.tv(c,th,"",25,ink,true);nameRow.addView(tvName);
    Icons.V mo=new Icons.V(c,Icons.ISHA,17,th.gold,th.gold);LinearLayout.LayoutParams mlp=new LinearLayout.LayoutParams(-2,-2);mlp.setMarginStart(U.dp(c,8));nameRow.addView(mo,mlp);
    LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(-2,-2);nlp.topMargin=U.dp(c,4);in.addView(nameRow,nlp);
    int ringSize=Math.min(sw-2*p-U.dp(c,96),U.dp(c,184));
    ring=new Ring(c,th);ring.setInk(ink,inkSub);ring.setCaption(Prefs.t(c,"ساعة   دقيقة   ثانية","hr   min   sec"));
    LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(ringSize,ringSize);rlp.topMargin=U.dp(c,6);
    in.addView(ring,rlp);
    LinearLayout pills=U.row(c);pills.setGravity(Gravity.CENTER);
    LinearLayout remind=Ornament.pill(c,th,Prefs.t(c,"تنبيهي","Remind me"),false,Icons.BELL);
    remind.setTag("remind_btn");
    remind.setOnClickListener(v->{SettingsView.page=-1;SettingsView.prayerPage=lastNext<0?0:lastNext;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);});
    LinearLayout left=Ornament.pill(c,th,Prefs.t(c,"متبقٍّ على الأذان","until the adhan"),true,-1);
    LinearLayout.LayoutParams plp=new LinearLayout.LayoutParams(-2,-2);plp.setMarginStart(U.dp(c,8));
    pills.addView(remind);pills.addView(left,plp);
    in.addView(pills,new LinearLayout.LayoutParams(-2,-2));
    tvWhen=U.tv(c,th,"",12,inkSub,false);tvWhen.setGravity(Gravity.CENTER);
    LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(-1,-2);wlp.topMargin=U.dp(c,10);in.addView(tvWhen,wlp);
    card.addView(in,new FrameLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);clp.topMargin=U.dp(c,16);root.addView(card,clp);

    // ---- the five prayers
    Ornament.Plate list=new Ornament.Plate(c,th,false);
    rows=U.col(c);rows.setPadding(U.dp(c,7),U.dp(c,7),U.dp(c,7),U.dp(c,7));
    list.addView(rows,new FrameLayout.LayoutParams(-1,-2));
    LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(-1,-2);llp.topMargin=U.dp(c,14);root.addView(list,llp);

    // ---- sunrise and the ayah of the day
    LinearLayout duo=U.row(c);
    Ornament.Plate sun=new Ornament.Plate(c,th,false);
    LinearLayout sunIn=U.col(c);sunIn.setPadding(U.dp(c,13),U.dp(c,12),U.dp(c,13),U.dp(c,13));
    LinearLayout sunTop=U.row(c);
    sunTop.addView(new Ornament.Badge(c,th,Icons.SUNRISE,30,false));
    TextView sl=U.tv(c,th,Prefs.t(c,"موعد الشروق","Sunrise"),11,th.sub,false);
    LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,-2);slp.setMarginStart(U.dp(c,8));sunTop.addView(sl,slp);
    sunIn.addView(sunTop);
    TextView st=U.tv(c,th,"",19,th.text,true);st.setPadding(0,U.dp(c,9),0,0);sunIn.addView(st);tvSun=st;
    sun.addView(sunIn);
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
    LinearLayout.LayoutParams s1=new LinearLayout.LayoutParams(0,-2,1f);LinearLayout.LayoutParams s2=new LinearLayout.LayoutParams(0,-2,1.35f);
    s2.setMarginStart(U.dp(c,12));
    duo.addView(sun,s1);duo.addView(ay,s2);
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

  FrameLayout roundBtn(int icon){
    FrameLayout f=new FrameLayout(c);
    GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);
    g.setColor(th.dark?0x1FFFFFFF:0x0D000000);g.setStroke(Math.max(1,U.dp(c,1)),U.alpha(th.gold,th.dark?0x66:0x55));
    f.setBackground(g);
    f.addView(new Icons.V(c,icon,18,th.gold,th.gold),new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
    f.setLayoutParams(new LinearLayout.LayoutParams(U.dp(c,38),U.dp(c,38)));
    return f;
  }

  void recompute(){
    today=Engine.day(c,0);tomorrow=Engine.day(c,1);yesterday=Engine.day(c,-1);dk=Engine.dayKey(c);lastNext=-9;
    tvDate.setText(Engine.dateLine(c).replace("  •  ","  |  "));
    tvCity.setText(Engine.city(c));
    tvSun.setText(Engine.fmt(c,today[1]));
    paintWeather();
  }
  void paintWeather(){
    if(wxRow==null)return;
    String d=Weather.desc(c);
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
    long wall=System.currentTimeMillis();
    if(wall-lastTint>4*60000L){lastTint=wall;retint();}
    long now=System.currentTimeMillis();int nx=Engine.nextIdx(today,now);long target,prev;
    if(nx<0){nx=0;target=tomorrow[0];prev=today[5];}
    else{target=today[nx];prev=nx==0?(yesterday!=null?yesterday[5]:today[0]-6*3600000L):today[nx-1];}
    long span=Math.max(60000L,target-prev);
    float frac=(float)((now-prev)/(double)span);
    tvName.setText(Prefs.t(c,"صلاة ","The ")+Engine.name(c,nx));
    // 1.12.0: the dial counts in Western digits, as his reference shows. The app font's Arabic-Indic
    // glyphs are display shapes (its ٥ reads as a 0 and its ٠ as a diamond), which is unreadable at this size.
    long rem=Math.max(0,target-now)/1000;
    // 2.2.4: the dial counts in the same numerals as the date beside it. The app font's Arabic-Indic glyphs
    // are display shapes, so the dial switches to the system face for the digits.
    ring.set(Engine.digits(c,String.format(Locale.US,"%d:%02d:%02d",rem/3600,(rem%3600)/60,rem%60)),frac);
    tvWhen.setText(Engine.name(c,nx)+"  ·  "+Engine.fmt(c,target));
    paintWeather();
    if(nx!=lastNext){lastNext=nx;buildRows(nx);}
  }
  void buildRows(int nx){
    rows.removeAllViews();boolean ar=Prefs.ar(c);
    // 1.12.0: the "Prayer list style" setting (list / cards) drives the home list again.
    if("grid".equals(Prefs.s(c,"style","list"))){buildCards(nx);return;}
    int[] ic={Icons.FAJR,Icons.DHUHR,Icons.ASR,Icons.MAGHRIB,Icons.ISHA};
    int[] idxs={0,2,3,4,5};
    for(int k=0;k<idxs.length;k++){
      final int i=idxs[k];boolean nxt=i==nx;boolean past=today[i]<System.currentTimeMillis();
      LinearLayout row=U.row(c);
      row.setPadding(U.dp(c,10),U.dp(c,9),U.dp(c,10),U.dp(c,9));
      int fg=nxt?0xFF0B2A20:th.text,fgSub=nxt?0xBB0B2A20:th.sub;
      if(nxt){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xFFE0BF57,th.gold});
        g.setCornerRadius(U.dp(c,18));row.setBackground(g);
      }
      row.addView(new Ornament.Badge(c,th,ic[k],34,nxt),new LinearLayout.LayoutParams(-2,-2));
      LinearLayout tx=U.col(c);tx.setPadding(U.dp(c,12),0,U.dp(c,8),0);
      TextView nm=U.tv(c,th,Engine.name(c,i),16,fg,true);tx.addView(nm);
      TextView en=U.tv(c,th,Engine.EN[i],11,fgSub,false);
      en.setGravity(ar?Gravity.RIGHT:Gravity.LEFT);tx.addView(en);
      row.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
      TextView tm=U.tv(c,th,Engine.fmt(c,today[i]),14,fg,true);tm.setTextDirection(View.TEXT_DIRECTION_LTR);tm.setMinWidth(U.dp(c,50));tm.setGravity(ar?Gravity.LEFT:Gravity.RIGHT);row.addView(tm);
      if(nxt){
        TextView chip=U.tv(c,th,Prefs.t(c,"القادمة","Next"),10,0xFF0B3D2E,true);
        chip.setBackground(U.round(0xFFFFF8E2,20,c));chip.setPadding(U.dp(c,7),U.dp(c,2),U.dp(c,7),U.dp(c,2));
        LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-2,-2);cl.setMarginStart(U.dp(c,10));cl.setMarginEnd(U.dp(c,2));row.addView(chip,cl);
      }else if(past){
        LinearLayout.LayoutParams ck=new LinearLayout.LayoutParams(-2,-2);ck.setMarginStart(U.dp(c,8));
        row.addView(new Icons.V(c,Icons.CHECK,15,U.alpha(th.gold,0xCC),U.alpha(th.gold,0xCC)),ck);
      }else{
        LinearLayout.LayoutParams ck=new LinearLayout.LayoutParams(U.dp(c,23),-2);ck.setMarginStart(U.dp(c,8));row.addView(new View(c),ck);
      }
      // 1.11.2 kept: a prayer row opens that prayer's own page (its alerts and sounds).
      View.OnClickListener open=v->{SettingsView.page=-1;SettingsView.prayerPage=i;SettingsView.adhanPage=-1;SettingsView.scrollY=0;act.showTab(2);};
      row.setOnClickListener(open);row.setClickable(true);tx.setOnClickListener(open);tx.setClickable(true);
      rows.addView(row,new LinearLayout.LayoutParams(-1,-2));
      if(k<idxs.length-1){
        View ln=new View(c);ln.setBackgroundColor(th.line);
        LinearLayout.LayoutParams ll=new LinearLayout.LayoutParams(-1,1);ll.setMargins(U.dp(c,56),0,U.dp(c,12),0);
        rows.addView(ln,ll);
      }
    }
  }

  /** The "cards" style: the same five prayers as compact tiles, two per row, next one in gold. */
  void buildCards(int nx){
    int[] ic={Icons.FAJR,Icons.DHUHR,Icons.ASR,Icons.MAGHRIB,Icons.ISHA};
    int[] idxs={0,2,3,4,5};
    for(int k=0;k<idxs.length;k+=2){
      LinearLayout row=U.row(c);
      for(int q=0;q<2;q++){
        int kk=k+q;
        LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,-2,1f);
        if(q==1)cell.setMarginStart(U.dp(c,10));
        if(kk>=idxs.length){row.addView(new View(c),cell);continue;}
        final int i=idxs[kk];boolean nxt=i==nx;boolean past=today[i]<System.currentTimeMillis();
        FrameLayout tile=new FrameLayout(c);
        GradientDrawable g=new GradientDrawable();
        if(nxt)g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFFE0BF57,th.gold});
        else{g.setColor(th.card2);}
        g.setCornerRadius(U.dp(c,16));g.setStroke(Math.max(1,U.dp(c,1)),nxt?0x00000000:U.alpha(th.gold,th.dark?0x33:0x2E));
        tile.setBackground(g);
        LinearLayout in=U.col(c);in.setPadding(U.dp(c,11),U.dp(c,10),U.dp(c,11),U.dp(c,10));
        int fg=nxt?0xFF0B2A20:th.text,fgSub=nxt?0xBB0B2A20:th.sub;
        LinearLayout top=U.row(c);
        top.addView(new Ornament.Badge(c,th,ic[kk],26,nxt),new LinearLayout.LayoutParams(-2,-2));
        TextView nm=U.tv(c,th,Engine.name(c,i),13,fg,true);nm.setGravity(ar?Gravity.RIGHT:Gravity.LEFT);
        LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(0,-2,1);nlp.setMarginStart(U.dp(c,7));top.addView(nm,nlp);
        if(past)top.addView(new Icons.V(c,Icons.CHECK,13,U.alpha(nxt?0xFF0B2A20:th.gold,0xCC),U.alpha(nxt?0xFF0B2A20:th.gold,0xCC)),new LinearLayout.LayoutParams(-2,-2));
        in.addView(top);
        TextView en=U.tv(c,th,Engine.EN[i],9,fgSub,false);
        en.setGravity(ar?Gravity.RIGHT:Gravity.LEFT);en.setPadding(0,U.dp(c,1),0,0);in.addView(en);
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
