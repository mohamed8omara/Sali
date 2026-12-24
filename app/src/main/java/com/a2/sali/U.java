package com.a2.sali;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public class U {
  static class Th{int bg,card,text,sub,accent,accentHome,onAccent,line,h1,h2;boolean dark;float fs;int dlg;boolean flat;int gold,card2,edge,goldText;int[] base;}
  // ---- themes. To add one: an id in THEMES, a label in themeLabels(), a token array, and a line in tokens().
  static final String[] THEMES={"auto","light","dark","amoled","sand","slate"};
  static String[] themeLabels(Context c){
    return new String[]{Prefs.t(c,"تلقائي (حسب الهاتف)","Automatic (phone)"),Prefs.t(c,"فاتح","Light"),Prefs.t(c,"داكن","Dark"),Prefs.t(c,"أسود عميق","Deep black"),
      Prefs.t(c,"فاتح دافئ","Warm light"),Prefs.t(c,"داكن دافئ","Warm dark")};
  }
  static boolean systemDark(Context c){return (c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
  /** Resolved theme id; "auto" becomes light or dark. */
  static String theme(Context c){
    String m=Prefs.s(c,"theme","auto");
    for(String id:THEMES)if(id.equals(m))return id.equals("auto")?(systemDark(c)?"dark":"light"):id;
    return systemDark(c)?"dark":"light";
  }
  /** {bg, card, text, sub, accent, onAccent, line, dialog} */
  // 1.12.0: the identity he sent in the four screenshots. Deep green and gold in the dark theme, a warm
  // cream page with the same green and gold in the light one. Every other theme keeps its own colours.
  static final int[] T_LIGHT ={0xFFF6F1E3,0xFFFFFDF6,0xFF11241C,0xFF5F7268,0xFF0B3D2E,0xFFFFFDF6,0xFFE7DCC2,0xFFFFFDF6};
  static final int[] T_DARK  ={0xFF07211A,0xFF0B3D2E,0xFFF6F1E3,0xFFA0B6A8,0xFFD4AF37,0xFF07211A,0xFF1B5240,0xFF0E3527};
  static final int[] T_AMOLED={0xFF000000,0xFF071F18,0xFFF6F1E3,0xFF9FB4A6,0xFFD4AF37,0xFF071F18,0xFF123528,0xFF071F18};
  // 1.10.5: two warmer themes. Sand is a light page with white cards and a deep amber accent; slate is a
  // dark page with lifted slate cards and the same amber, so a toggle reads the same in both.
  static final int[] T_SAND ={0xFFF7F3EA,0xFFFFFFFF,0xFF1C2126,0xFF6E767E,0xFF9A6A12,0xFFFFFFFF,0xFFE8E1D2,0xFFFFFFFF};
  static final int[] T_SLATE={0xFF171B20,0xFF232A32,0xFFF3EFE6,0xFF9AA3AD,0xFFD9A441,0xFF241B08,0xFF313A44,0xFF232A32};
  static int[] tokens(String id){return id.equals("light")?T_LIGHT:id.equals("amoled")?T_AMOLED:id.equals("sand")?T_SAND:id.equals("slate")?T_SLATE:T_DARK;}
  /** 2.2.1: "sand" is a light theme too; it used to answer dark and got dark-only drawing decisions. */
  static boolean isDark(Context c){String t=theme(c);return !(t.equals("light")||t.equals("sand"));}
  /** The accent the user picked, for the home screen and the widgets, which keep his own colours. */
  static int accentPick(Context c,boolean dark){
    switch(Prefs.s(c,"accent","green")){
      case "navy":return dark?0xFF8AB4FF:0xFF1E3A8A;
      case "teal":return dark?0xFF4FD1E6:0xFF0E7490;
      case "gold":return dark?0xFFF2C14E:0xFF9A6A12;
      case "blue":return dark?0xFF2F8CFF:0xFF1565C0;
      default:return dark?0xFFD4AF37:0xFF0B3D2E;
    }
  }
  /** Channel mix, used for the lifted card tone and the hairlines. */
  static int mixc(int a,int b,float t){
    return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),(int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));
  }
  static int alpha(int col,int a){return (col&0x00FFFFFF)|(a<<24);}
  /** 2.2.4: the next-prayer card takes the hour too. Its palette colours are blended toward the scene's
   *  sky (deepened on a dark page, softened on a light one) so dawn, noon, sunset and night read differently
   *  on the card itself, not only in the picture above it. */
  static int[] cardTint(Context c,int[] pal){
    int[] sky=Scene.tintNow(c);
    boolean dk=isDark(c);
    if(dk){
      int src=mixc(sky[0],0xFF000000,0.30f);
      return new int[]{mixc(pal[0],src,0.60f),mixc(pal[1],src,0.60f)};
    }
    // on a light page the card is lifted toward white first, so it reads as a light surface in the same
    // family as its palette, and then takes the hour. It follows the ground rather than the sky there,
    // which keeps it green through the day instead of turning the noon blue.
    int src=mixc(sky[2],0xFFFFFFFF,0.90f);
    int b0=mixc(pal[0],0xFFFFFFFF,0.86f),b1=mixc(pal[1],0xFFFFFFFF,0.86f);
    return new int[]{mixc(b0,src,0.34f),mixc(b1,src,0.34f)};
  }
  /** True when a surface is light enough that its text has to be dark. */
  static boolean inkIsDark(int col){
    double r=Color.red(col)/255.0,g=Color.green(col)/255.0,b=Color.blue(col)/255.0;
    double l=0.2126*(r<=0.03928?r/12.92:Math.pow((r+0.055)/1.055,2.4))
            +0.7152*(g<=0.03928?g/12.92:Math.pow((g+0.055)/1.055,2.4))
            +0.0722*(b<=0.03928?b/12.92:Math.pow((b+0.055)/1.055,2.4));
    return l>0.30;
  }
  /** 2.2.3: recomputes the page colours for the hour into an existing token set, so a screen that is
   *  already built can follow the clock without being rebuilt. */
  static void retint(Context c,Th t){
    if(t==null||t.base==null)return;
    int[] k=t.base;int gold0=t.dark?0xFFD4AF37:0xFFA9821F;
    int[] sky=Scene.tintNow(c);
    if(t.dark){
      int deep=mixc(sky[0],0xFF000000,0.62f);
      t.bg=mixc(k[0],deep,0.42f);t.card=mixc(k[1],deep,0.30f);
      t.line=mixc(k[6],deep,0.20f);t.dlg=mixc(k[7],deep,0.26f);
      t.gold=mixc(gold0,sky[1],0.16f);
    }else{
      int pastel=mixc(sky[0],0xFFFFFFFF,0.86f);
      t.bg=mixc(k[0],pastel,0.60f);t.card=mixc(k[1],pastel,0.45f);
      t.line=mixc(k[6],pastel,0.40f);t.dlg=mixc(k[7],pastel,0.45f);
      t.gold=mixc(gold0,sky[1],0.12f);
    }
    t.goldText=t.dark?t.gold:0xFF7A5C10;
    t.card2=t.dark?mixc(t.card,0xFFFFFFFF,0.055f):t.card;
    t.edge=t.dark?alpha(t.gold,0x66):alpha(t.gold,0x59);
  }
  static Th th(Context c){
    String id=theme(c);int[] k=tokens(id);Th t=new Th();
    t.dark=!(id.equals("light")||id.equals("sand"));t.flat=true;
    t.bg=k[0];t.card=k[1];t.text=k[2];t.sub=k[3];t.accent=k[4];t.onAccent=k[5];t.line=k[6];t.dlg=k[7];t.base=k;
    t.accentHome=accentPick(c,t.dark);t.h1=t.accentHome;t.h2=k[4];
    t.gold=t.dark?0xFFD4AF37:0xFFA9821F;
    // 2.2.3: the page follows the hour the way the mosque scene does. The sky's own tone is blended in
    // softly and continuously, so the surface drifts through the day instead of jumping at dawn and sunset,
    // and only the surfaces move: the text and the sub-text keep their contrast.
    int[] sky=Scene.tintNow(c);
    if(t.dark){
      // the sky's hue, not its brightness: a bright noon sky would lift the page and take the header's
      // contrast with it, so the tone is deepened first and only then blended in
      int deep=mixc(sky[0],0xFF000000,0.62f);
      t.bg=mixc(k[0],deep,0.42f);
      t.card=mixc(k[1],deep,0.30f);
      t.line=mixc(k[6],deep,0.20f);
      t.dlg=mixc(k[7],deep,0.26f);
      t.gold=mixc(t.gold,sky[1],0.16f);
    }else{
      int pastel=mixc(sky[0],0xFFFFFFFF,0.86f);
      t.bg=mixc(k[0],pastel,0.60f);
      t.card=mixc(k[1],pastel,0.45f);
      t.line=mixc(k[6],pastel,0.40f);
      t.dlg=mixc(k[7],pastel,0.45f);
      t.gold=mixc(t.gold,sky[1],0.12f);
    }
    // 2.2.4: gold that reads on the page itself. On the light page the accent gold is too pale for a line
    // of text, so the page keeps a deeper gold; the cards keep the bright one on their own surface.
    t.goldText=t.dark?t.gold:0xFF7A5C10;
    t.card2=t.dark?mixc(t.card,0xFFFFFFFF,0.055f):mixc(t.card,0xFFFFFFFF,0f);
    t.edge=t.dark?alpha(t.gold,0x66):alpha(t.gold,0x59);
    String f=Prefs.s(c,"font","1");t.fs=f.equals("0.9")?0.9f:f.equals("1.15")?1.15f:f.equals("1.3")?1.3f:1f;
    return t;
  }
  static Typeface fReg,fBold;
  static Typeface font(Context c,boolean bold){
    try{ if(fReg==null){fReg=Typeface.createFromAsset(c.getApplicationContext().getAssets(),"fonts/musamim_regular.ttf");fBold=Typeface.createFromAsset(c.getApplicationContext().getAssets(),"fonts/musamim_bold.ttf");} return bold?fBold:fReg;}
    catch(Exception e){return bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT;}
  }
  static void applyFont(Context c,View v){
    if(v instanceof TextView){TextView t=(TextView)v;Typeface o=t.getTypeface();boolean b=o!=null&&o.isBold();t.setTypeface(font(c,b));}
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)applyFont(c,g.getChildAt(i));}
  }
  /** font + readable colours inside dialogs (lighter panel, so sub-menus stand out from the page) */
  static void styleDlg(Context c,View v,Th t){
    if(v instanceof TextView){TextView x=(TextView)v;boolean b=x.getTypeface()!=null&&x.getTypeface().isBold();x.setTypeface(font(c,b));
      if(v instanceof Button)x.setTextColor(t.dark?t.accent:t.accent);
      else if(v instanceof EditText){x.setTextColor(t.text);x.setHintTextColor(t.sub);}
      else x.setTextColor(v.getId()==android.R.id.message||v.getId()==android.R.id.title?t.text:t.text);}
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)styleDlg(c,g.getChildAt(i),t);}
  }
  static class B extends android.app.AlertDialog.Builder{
    Context cx;Th ovr;B(Context c){super(c);cx=c;}
    /** Uses the given theme instead of the app theme, for pages that carry their own look. */
    B(Context c,Th t){super(c);cx=c;ovr=t;}
    @Override public android.app.AlertDialog show(){android.app.AlertDialog d=super.show();final Th t=ovr!=null?ovr:th(cx);
      GradientDrawable g=round(t.dlg,22,cx);if(!t.flat)g.setStroke(dp(cx,t.dark?1:2),t.dark?0x55FFFFFF:t.accent);
      d.getWindow().setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(g,dp(cx,6)));
      styleDlg(cx,d.getWindow().getDecorView(),t);
      try{android.widget.ListView lv=d.getListView();if(lv!=null)lv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener(){public void onChildViewAdded(View p,View ch){styleDlg(cx,ch,t);}public void onChildViewRemoved(View p,View ch){}});}catch(Exception e){}
      return d;}
  }
  static int dp(Context c,float v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
  static GradientDrawable round(int color,float r,Context c){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(c,r));return g;}
  static TextView tv(Context c,Th t,String s,float sp,int color,boolean bold){
    TextView v=new TextView(c);v.setText(s);v.setTextSize(sp*t.fs);v.setTextColor(color);v.setTypeface(font(c,bold));return v;
  }
  static LinearLayout col(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
  static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  static LinearLayout card(Context c,Th t){LinearLayout l=col(c);l.setBackground(round(t.card,20,c));int p=dp(c,14);l.setPadding(p,p,p,p);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(c,6),0,dp(c,6));l.setLayoutParams(lp);return l;}
  static LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
  static LinearLayout.LayoutParams weight(Context c,float w){return new LinearLayout.LayoutParams(0,-2,w);}
  /** Bottom-sheet frame shared by every sheet: rounded top, grab handle, title row. `trailing` may be null. */
  static LinearLayout sheetBox(Context c,Th t,String title,View trailing){
    LinearLayout box=col(c);box.setLayoutDirection(Prefs.ar(c)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
    GradientDrawable bg=new GradientDrawable();bg.setColor(t.dlg);float rr=dp(c,24);bg.setCornerRadii(new float[]{rr,rr,rr,rr,0,0,0,0});box.setBackground(bg);
    int pd=dp(c,20);box.setPadding(pd,dp(c,10),pd,dp(c,16));
    View hnd=new View(c);hnd.setBackground(round(t.sub,3,c));LinearLayout.LayoutParams hl=new LinearLayout.LayoutParams(dp(c,44),dp(c,5));hl.gravity=Gravity.CENTER_HORIZONTAL;hl.bottomMargin=dp(c,12);box.addView(hnd,hl);
    LinearLayout hd=row(c);hd.addView(tv(c,t,title,20,t.text,true),new LinearLayout.LayoutParams(0,-2,1));
    if(trailing!=null)hd.addView(trailing);
    box.addView(hd);
    return box;
  }
  /** Shows a sheet built by sheetBox at the bottom of the screen. */
  static void sheetShow(android.app.Dialog d,LinearLayout box){
    d.setContentView(box);Window w=d.getWindow();
    w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));w.setLayout(-1,-2);w.setGravity(Gravity.BOTTOM);
    w.setDimAmount(0.55f);d.setCanceledOnTouchOutside(true);d.show();
  }
  /** Colour preview of one theme: page, card and accent as three wedges. "auto" is shown as half light, half dark. */
  static class Swatch extends View{
    int bg,card,acc,ring;boolean auto;
    Swatch(Context c,String themeId){
      super(c);auto=themeId.equals("auto");
      if(auto){int[] l=tokens("light"),d=tokens("dark");bg=l[0];card=d[0];acc=d[4];ring=0x55000000;}
      else{int[] k=tokens(themeId);bg=k[0];card=k[1];acc=k[4];
        boolean light=((bg>>16&0xFF)+(bg>>8&0xFF)+(bg&0xFF))>384;ring=light?0x33000000:0x55FFFFFF;}
    }
    @Override protected void onMeasure(int w,int h){int s=dp(getContext(),24);setMeasuredDimension(s,s);}
    @Override protected void onDraw(Canvas cv){
      float s=getWidth(),pad=dp(getContext(),1);RectF r=new RectF(pad,pad,s-pad,s-pad);
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      if(auto){p.setColor(bg);cv.drawArc(r,90,180,true,p);p.setColor(card);cv.drawArc(r,-90,180,true,p);}
      else{p.setColor(card);cv.drawArc(r,-90,120,true,p);p.setColor(bg);cv.drawArc(r,30,120,true,p);p.setColor(acc);cv.drawArc(r,150,120,true,p);}
      Paint st=new Paint(Paint.ANTI_ALIAS_FLAG);st.setStyle(Paint.Style.STROKE);st.setStrokeWidth(dp(getContext(),1));
      st.setColor(ring);cv.drawCircle(s/2f,s/2f,s/2f-pad,st);
    }
  }
}
