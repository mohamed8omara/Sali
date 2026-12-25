package com.a2.sali;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.*;
public class SettingsView {
  MainActivity act;Context c;U.Th th;ScrollView sv;LinearLayout root;static Set<String> open=new HashSet<>();static int scrollY=0;
  List<View> secs=new ArrayList<>();List<String> secNames=new ArrayList<>();static MediaPlayer prev;static int prevIdx=-1;
  SettingsView(MainActivity a){act=a;c=a;th=U.th(c);}
  String T(String ar,String en){return Prefs.t(c,ar,en);}
  static int page=-1;static int prayerPage=-1;static int adhanPage=-1;boolean hideHdr=false;
  static final int[] PIC={Icons.PIN,Icons.BELL,Icons.ISHA,Icons.MAGHRIB,Icons.CLOCK,Icons.DHUHR,Icons.GEAR,Icons.BELL};
  /** Shown behind «ما الجديد». Keep it to the current version's lines, updated with each release. */
  static String WHATS_NEW(){
    return "• أيقونة جديدة للتطبيق بالشكل اللي بعته: الهلال و«صَلِّ» وSALI والمسجد، بإطار ذهبي وتدرّج أخضر.\n"
      +"• نفس الرسم في الأيقونة الدائرية وفي أيقونة أندرويد الحديثة (adaptive)، وفي شعار المستودع كمان.\n"
      +"• مفيش أي تغيير تاني في التطبيق: نفس الشاشات والمواقيت والتنبيهات.\n"
      +"• صف «ما الجديد» ده نفسه.";
  }
  String[] pageTitles(){return new String[]{T("المواقيت","Prayer times"),T("التنبيهات والأذان","Alerts & adhan"),T("الصلاة على النبي ﷺ","Salawat on the Prophet \uFDFA"),T("المظهر والأرقام","Appearance & numerals"),T("الويدجت","Widgets"),T("الطقس والإشعار","Weather & notification"),T("الهاتف والنسخ الاحتياطي والمزيد","Phone, backup & about"),T("الإشعارات","Notifications")};}
  String[] pageSubs(){return new String[]{T("الموقع وطريقة الحساب والتعديلات","Location, calculation and adjustments"),T("تنبيه كل صلاة وأصوات الأذان والصامت","Per-prayer alerts, adhan sounds, silent mode"),T("تذكيرات وأصوات وساعات هدوء","Reminders, sounds and quiet hours"),T("الوضع والألوان واللغة والأرقام ومشهد المسجد","Theme, colors, language, numerals, mosque scene"),T("تخصيص الويدجت","Customize your widgets"),T("درجة الحرارة والإشعار الدائم","Temperature and ongoing notification"),T("الصلاحيات والنسخ الاحتياطي وحول التطبيق","Permissions, backup and about"),T("قنوات الإشعارات وتفعيل كل واحدة","Notification channels and their switches")};}
  View build(){
    sv=new ScrollView(c);sv.setBackgroundColor(th.bg);root=U.col(c);int p=U.dp(c,16);root.setPadding(p,p+act.inTop,p,p);sv.addView(root);
    if(prayerPage>=0){
      LinearLayout hr=U.row(c);Icons.V bk=new Icons.V(c,Icons.CHEV,28,th.text,th.text);if(Prefs.ar(c))bk.setRotation(180);
      hr.addView(bk);TextView ht=U.tv(c,th,Engine.name(c,prayerPage),22,th.text,true);ht.setPadding(U.dp(c,10),0,0,0);hr.addView(ht);
      hr.setPadding(0,0,0,U.dp(c,4));hr.setOnClickListener(v->{prayerPage=-1;scrollY=0;act.showTab(2);});root.addView(hr);
      hideHdr=true;secPrayer(prayerPage);
      sv.post(()->sv.scrollTo(0,scrollY));
      sv.getViewTreeObserver().addOnScrollChangedListener(()->scrollY=sv.getScrollY());
      return sv;
    }
    if(adhanPage>=0){
      LinearLayout hr=U.row(c);Icons.V bk=new Icons.V(c,Icons.CHEV,28,th.text,th.text);if(Prefs.ar(c))bk.setRotation(180);
      hr.addView(bk);TextView ht=U.tv(c,th,T("أصوات الأذان","Adhan sounds"),22,th.text,true);ht.setPadding(U.dp(c,10),0,0,0);hr.addView(ht);
      hr.setPadding(0,0,0,U.dp(c,4));hr.setOnClickListener(v->{stopPreview();adhanPage=-1;scrollY=0;act.showTab(2);});root.addView(hr);
      hideHdr=true;secAdhanDL();
      sv.post(()->sv.scrollTo(0,scrollY));
      sv.getViewTreeObserver().addOnScrollChangedListener(()->scrollY=sv.getScrollY());
      return sv;
    }
    if(page<0){
      TextView rt=U.tv(c,th,T("الإعدادات","Settings"),24,th.text,true);rt.setPadding(0,0,0,U.dp(c,2));root.addView(rt);
      // 1.10.5: what is new sits on its own above the groups, then the groups follow the same shape as the
      // reference app he pointed at: settings first, then look, then the app itself.
      LinearLayout nw=U.col(c);nw.setBackground(U.round(th.card,24,c));root.addView(nw,new LinearLayout.LayoutParams(-1,-2));
      LinearLayout nwr=U.row(c);int np=U.dp(c,16);nwr.setPadding(np,np,np,np);
      nwr.addView(U.tv(c,th,"\u2605",20,th.h2,false));
      LinearLayout ntx=U.col(c);ntx.setPadding(np,0,np,0);
      ntx.addView(U.tv(c,th,T("ما الجديد","What's new"),16,th.text,false));
      ntx.addView(U.tv(c,th,T("آخر تحديث ","Latest: ")+Updater.curName(c),12,th.sub,false));
      nwr.addView(ntx,new LinearLayout.LayoutParams(0,-2,1));
      Icons.V nch=new Icons.V(c,Icons.CHEV,20,th.sub,th.sub);if(!Prefs.ar(c))nch.setRotation(180);nwr.addView(nch);
      nwr.setOnClickListener(v->new U.B(act,th).setTitle(T("ما الجديد","What's new")+" · "+Updater.curName(c)).setMessage(WHATS_NEW()).setPositiveButton(T("تمام","OK"),null).show());
      nw.addView(nwr);
      String[] tt=pageTitles(),ss=pageSubs();
      int[][] grp={{0,1,2,5,7},{3,4},{6}};String[] gh={T("إعدادات","Settings"),T("الشكل","Look"),T("التطبيق","The app")};
      for(int gi=0;gi<grp.length;gi++){
        TextView hh=U.tv(c,th,gh[gi],12,th.sub,false);hh.setPadding(U.dp(c,6),U.dp(c,22),0,U.dp(c,7));root.addView(hh);
        LinearLayout gc=U.col(c);gc.setBackground(U.round(th.card,24,c));root.addView(gc,new LinearLayout.LayoutParams(-1,-2));
        for(int j=0;j<grp[gi].length;j++){final int k=grp[gi][j];
          LinearLayout r=U.row(c);int pd=U.dp(c,16);r.setPadding(pd,U.dp(c,15),pd,U.dp(c,15));
          r.addView(new Ornament.Badge(c,th,PIC[k],36,false));
          LinearLayout tx=U.col(c);tx.setPadding(pd,0,pd,0);tx.addView(U.tv(c,th,tt[k],16,th.text,false));tx.addView(U.tv(c,th,ss[k],12,th.sub,false));
          r.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
          Icons.V ch=new Icons.V(c,Icons.CHEV,20,th.sub,th.sub);if(!Prefs.ar(c))ch.setRotation(180);r.addView(ch);
          r.setOnClickListener(v->{stopPreview();page=k;prayerPage=-1;scrollY=0;act.showTab(2);});gc.addView(r);
          if(j<grp[gi].length-1){View ln=new View(c);ln.setBackgroundColor(th.line);LinearLayout.LayoutParams ll=new LinearLayout.LayoutParams(-1,1);ll.setMarginStart(U.dp(c,58));gc.addView(ln,ll);}
        }
      }
      // 1.12.0: the settings page closes on the app itself, the way his screenshot ends
      LinearLayout foot=U.col(c);foot.setGravity(android.view.Gravity.CENTER);
      foot.setPadding(0,U.dp(c,26),0,U.dp(c,6));
      foot.addView(new HomeView.Logo(c,th));
      TextView ver=U.tv(c,th,T("الإصدار ","Version ")+Engine.digits(c,Updater.curName(c)),11,th.sub,false);
      ver.setGravity(android.view.Gravity.CENTER);ver.setPadding(0,U.dp(c,4),0,0);foot.addView(ver);
      root.addView(foot,new LinearLayout.LayoutParams(-1,-2));
      sv.post(()->sv.scrollTo(0,0));
      return sv;
    }
    LinearLayout hr=U.row(c);Icons.V bk=new Icons.V(c,Icons.CHEV,28,th.text,th.text);if(Prefs.ar(c))bk.setRotation(180);
    hr.addView(bk);TextView ht=U.tv(c,th,pageTitles()[page],22,th.text,true);ht.setPadding(U.dp(c,10),0,0,0);hr.addView(ht);
    hr.setPadding(0,0,0,U.dp(c,4));hr.setOnClickListener(v->{page=-1;prayerPage=-1;scrollY=0;act.showTab(2);});root.addView(hr);
    hideHdr=(page==0||page==2||page==4||page==5);
    switch(page){
      case 0:sec1();break;
      case 1:sec2b();sec2();sec3();break;
      case 2:secSalawat();break;
      case 3:sec5();secGeneral();break;
      case 4:secPreviews();secWidgets();break;
      case 5:secWeather();break;
      case 7:secChannels();break;
      default:sec4();sec6();secUpdates();
    }
    sv.post(()->sv.scrollTo(0,scrollY));
    sv.getViewTreeObserver().addOnScrollChangedListener(()->scrollY=sv.getScrollY());
    return sv;
  }
  void refresh(){scrollY=sv.getScrollY();act.showTab(2);}
  void changed(){Scheduler.refreshAll(c);refresh();}
  // ---------- helpers
  LinearLayout sec(String title,String emoji){
    if(!hideHdr){TextView h=U.tv(c,th,title,12,th.sub,false);h.setPadding(U.dp(c,6),U.dp(c,22),0,U.dp(c,7));root.addView(h);}else{View sp=new View(c);root.addView(sp,new LinearLayout.LayoutParams(1,U.dp(c,10)));}
    LinearLayout card=U.card(c,th);card.setBackground(U.round(th.card,24,c));card.setPadding(U.dp(c,16),U.dp(c,2),U.dp(c,16),U.dp(c,2));root.addView(card);return card;
  }
  LinearLayout baseRow(LinearLayout parent,String title,String sub){
    LinearLayout r=U.row(c);r.setPadding(0,U.dp(c,15),0,U.dp(c,15));
    LinearLayout tx=U.col(c);tx.addView(U.tv(c,th,title,15,th.text,false));
    if(sub!=null&&!sub.isEmpty()){TextView s=U.tv(c,th,sub,12,th.sub,false);tx.addView(s);}
    r.addView(tx,new LinearLayout.LayoutParams(0,-2,1));parent.addView(r);
    View line=new View(c);line.setBackgroundColor(th.line);parent.addView(line,new LinearLayout.LayoutParams(-1,1));
    return r;
  }
  /** Flat switch drawn by the app: the platform Switch paints its track from a translucent 9-patch, so a tinted track only ever reaches about 30% of the accent color. */
  static class Sw extends View{
    boolean on;int onCol,offCol,knob;boolean rtl;Runnable act;
    Sw(Context c,boolean on,int onCol,int offCol,int knob,boolean rtl){super(c);this.on=on;this.onCol=onCol;this.offCol=offCol;this.knob=knob;this.rtl=rtl;setClickable(true);setFocusable(true);}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension(U.dp(getContext(),52),U.dp(getContext(),32));}
    @Override protected void onDraw(android.graphics.Canvas cv){
      float w=getWidth(),h=getHeight(),r=h/2f,pad=U.dp(getContext(),2);
      android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
      p.setColor(on?onCol:offCol);cv.drawRoundRect(0,0,w,h,r,r,p);
      float d=h-2*pad;float x=on?(rtl?pad:w-d-pad):(rtl?w-d-pad:pad);
      p.setColor(knob);cv.drawCircle(x+d/2,h/2f,d/2f,p);
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
      if(e.getAction()==android.view.MotionEvent.ACTION_DOWN)return true;
      if(e.getAction()==android.view.MotionEvent.ACTION_UP){performClick();return true;}
      return super.onTouchEvent(e);}
    @Override public boolean performClick(){on=!on;invalidate();if(act!=null)act.run();return true;}
  }
  void toggle(LinearLayout p,String title,String sub,String key,boolean def,boolean rebuild){
    LinearLayout r=baseRow(p,title,sub);
    Sw sw=new Sw(c,Prefs.b(c,key,def),th.accent,th.dark?0xFF39393D:0xFFD9D9DE,0xFFFFFFFF,Prefs.ar(c));
    sw.act=()->{boolean v=sw.on;Prefs.put(c,key,v);if(key.equals("auto_loc")&&v){act.requestLocationNow();}if(rebuild)act.recreate();else changed();};r.addView(sw);
  }
  void choice(LinearLayout p,String title,String key,String def,String[] vals,String[] labels,boolean asInt,boolean rebuild){
    String cur=asInt?""+Prefs.i(c,key,Integer.parseInt(def)):Prefs.s(c,key,def);int sel=0;for(int i=0;i<vals.length;i++)if(vals[i].equals(cur))sel=i;
    LinearLayout r=baseRow(p,title,null);final int s0=sel;
    final String[] dl=new String[labels.length];for(int q=0;q<labels.length;q++)dl[q]=Engine.digits(c,labels[q]);
    r.setOnClickListener(v->new U.B(act,th).setTitle(title).setSingleChoiceItems(dl,s0,(d,w)->{
      if(asInt){int vv=Integer.parseInt(vals[w]);Prefs.put(c,key,vv);}else Prefs.put(c,key,vals[w]);d.dismiss();if(rebuild){W.updateAll(c);act.recreate();}else changed();}).show());
    TextView cv=U.tv(c,th,dl[s0],13,th.accent,true);cv.setGravity(Gravity.END);cv.setMaxWidth(U.dp(c,170));cv.setPadding(U.dp(c,8),0,U.dp(c,6),0);r.addView(cv);
    r.addView(U.tv(c,th,"▾",14,th.accent,false));
  }
  void num(LinearLayout p,String title,String key,int def,int min,int max,String unit){
    int v0=Prefs.i(c,key,def);
    LinearLayout r=baseRow(p,title,Engine.digits(c,v0+" "+unit));
    r.setOnClickListener(v->{
      EditText e=new EditText(c);e.setInputType(InputType.TYPE_CLASS_NUMBER|(min<0?InputType.TYPE_NUMBER_FLAG_SIGNED:0));e.setText(""+v0);
      e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);e.setGravity(Gravity.CENTER);
      new U.B(act,th).setTitle(title+" ("+min+" … "+max+")").setView(e).setPositiveButton(T("حفظ","Save"),(d,w)->{
        try{int x=Integer.parseInt(e.getText().toString().trim());x=Math.max(min,Math.min(max,x));Prefs.put(c,key,x);changed();}catch(Exception ex){}})
        .setNegativeButton(T("إلغاء","Cancel"),null).show();});
    r.addView(U.tv(c,th,"›",20,th.sub,false));
  }
  /** Child rows of a toggle: indented, tied to the parent by an accent line on the start edge. Only built while the parent is on. */
  LinearLayout kids(LinearLayout p){
    LinearLayout w=U.row(c);View bar=new View(c);bar.setBackground(U.round(th.line,2,c));
    LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(U.dp(c,3),-1);bl.setMargins(0,U.dp(c,6),0,U.dp(c,6));w.addView(bar,bl);
    LinearLayout in=U.col(c);in.setPadding(U.dp(c,14),0,0,0);w.addView(in,new LinearLayout.LayoutParams(0,-2,1));p.addView(w,new LinearLayout.LayoutParams(-1,-2));return in;
  }
  /** Bottom sheet: per-prayer minute offsets with -/+ buttons. Nothing is saved until Apply. */
  void offsetSheet(){
    final int[] tmp=new int[6];final long[] base=new long[6];long[] t=Engine.day(c,0);
    for(int i=0;i<6;i++){tmp[i]=Prefs.i(c,"off_"+i,0);base[i]=t[i]-tmp[i]*60000L;}
    final android.app.Dialog d=new android.app.Dialog(act);d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
    TextView reset=U.tv(c,th,T("إعادة تعيين","Reset"),14,th.accent,true);
    LinearLayout box=U.sheetBox(c,th,T("أوقات الصلاة","Prayer times"),reset);
    final TextView[] val=new TextView[6],tm=new TextView[6];
    LinearLayout list=U.col(c);
    for(int i=0;i<6;i++){final int k=i;
      LinearLayout r=U.row(c);r.setPadding(0,U.dp(c,10),0,U.dp(c,10));
      LinearLayout nm=U.col(c);nm.addView(U.tv(c,th,Engine.name(c,i),16,th.text,true));tm[i]=U.tv(c,th,"",15,th.sub,false);nm.addView(tm[i]);r.addView(nm,new LinearLayout.LayoutParams(0,-2,1));
      TextView mi=sheetBtn("\u2212");val[i]=U.tv(c,th,"",14,th.text,true);val[i].setGravity(Gravity.CENTER);val[i].setTextDirection(View.TEXT_DIRECTION_LTR);TextView pl=sheetBtn("+");
      r.addView(mi);r.addView(val[i],new LinearLayout.LayoutParams(U.dp(c,56),-2));r.addView(pl);
      Runnable upd=()->{val[k].setText(Engine.digits(c,(tmp[k]>0?"+":"")+tmp[k]));tm[k].setText(Engine.fmt(c,base[k]+tmp[k]*60000L));tm[k].setTextColor(tmp[k]!=0?th.accent:th.sub);};
      upd.run();
      mi.setOnClickListener(x->{tmp[k]=Math.max(-60,tmp[k]-1);upd.run();});
      pl.setOnClickListener(x->{tmp[k]=Math.min(60,tmp[k]+1);upd.run();});
      reset.setTag(null);
      final Runnable u2=upd;val[i].setTag(u2);
      list.addView(r);
      View ln=new View(c);ln.setBackgroundColor(th.line);list.addView(ln,new LinearLayout.LayoutParams(-1,1));}
    reset.setOnClickListener(x->{for(int k=0;k<6;k++){tmp[k]=0;((Runnable)val[k].getTag()).run();}});
    ScrollView sc=new ScrollView(c);sc.addView(list);box.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout br=U.row(c);br.setPadding(0,U.dp(c,14),0,0);
    TextView ap=U.tv(c,th,T("تطبيق","Apply"),16,th.onAccent,true);ap.setGravity(Gravity.CENTER);ap.setBackground(U.round(th.accent,16,c));ap.setPadding(0,U.dp(c,14),0,U.dp(c,14));
    TextView cn=U.tv(c,th,T("إلغاء","Cancel"),16,th.text,true);cn.setGravity(Gravity.CENTER);cn.setBackground(U.round(th.dark?0x22FFFFFF:0x14000000,16,c));cn.setPadding(0,U.dp(c,14),0,U.dp(c,14));
    LinearLayout.LayoutParams a1=new LinearLayout.LayoutParams(0,-2,1);a1.setMargins(0,0,U.dp(c,6),0);LinearLayout.LayoutParams a2=new LinearLayout.LayoutParams(0,-2,1);a2.setMargins(U.dp(c,6),0,0,0);
    br.addView(ap,a1);br.addView(cn,a2);box.addView(br);
    ap.setOnClickListener(x->{for(int k=0;k<6;k++)Prefs.put(c,"off_"+k,tmp[k]);d.dismiss();changed();});
    cn.setOnClickListener(x->d.dismiss());
    U.sheetShow(d,box);
  }
  TextView sheetBtn(String s){
    TextView b=U.tv(c,th,s,20,th.text,true);b.setGravity(Gravity.CENTER);
    android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setShape(android.graphics.drawable.GradientDrawable.OVAL);g.setStroke(U.dp(c,1),th.sub);g.setColor(0);b.setBackground(g);
    b.setLayoutParams(new LinearLayout.LayoutParams(U.dp(c,42),U.dp(c,42)));return b;
  }
  void slider(LinearLayout p,String title,String key,int def){
    LinearLayout r=U.col(c);r.setPadding(0,U.dp(c,10),0,U.dp(c,6));
    int v0=Prefs.i(c,key,def);TextView t=U.tv(c,th,title+": "+Engine.digits(c,v0+"%"),15,th.text,false);r.addView(t);
    SeekBar sb=new SeekBar(c);sb.setMax(100);sb.setProgress(v0);sb.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar s,int v,boolean u){t.setText(title+": "+Engine.digits(c,v+"%"));}
      public void onStartTrackingTouch(SeekBar s){}
      public void onStopTrackingTouch(SeekBar s){Prefs.put(c,key,s.getProgress());W.updateAll(c);}});
    r.addView(sb);p.addView(r);View line=new View(c);line.setBackgroundColor(th.line);p.addView(line,new LinearLayout.LayoutParams(-1,1));
  }
  static boolean batteryOk(Context c){try{return Build.VERSION.SDK_INT<23||((android.os.PowerManager)c.getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(c.getPackageName());}catch(Exception e){return false;}}
  static void batteryGuide(Activity act){batteryGuide(act,null);}
  static void batteryGuide(Activity act,Runnable after){
    String msg=Prefs.t(act,"عشان الأذان يوصل في ميعاده على سامسونج (One UI):\n\n1) إعدادات الهاتف > البطارية > حدود استخدام الخلفية > التطبيقات التي لا تنام أبدًا > أضف صَلِّ.\n2) معلومات التطبيق > البطارية > اختر \"غير مقيّد\".\n3) اسمح بالمنبهات الدقيقة والإشعارات.\n\nالحالة الحالية: ","To get adhan on time on Samsung (One UI):\n\n1) Settings > Battery > Background usage limits > Never sleeping apps > add SALI.\n2) App info > Battery > choose Unrestricted.\n3) Allow exact alarms and notifications.\n\nCurrent status: ")+(batteryOk(act)?Prefs.t(act,"مستثنى ✓","exempt ✓"):Prefs.t(act,"غير مستثنى","not exempt"));
    new android.app.AlertDialog.Builder(act).setMessage(msg)
      .setPositiveButton(Prefs.t(act,"فتح إعدادات البطارية","Open battery settings"),(d,w)->{try{act.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));}catch(Exception e){try{act.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+act.getPackageName())));}catch(Exception e2){}}})
      .setNegativeButton(Prefs.t(act,"لاحقًا","Later"),null).setOnDismissListener(d->{if(after!=null)after.run();}).show();
  }
  void action(LinearLayout p,String title,String sub,Runnable run){
    LinearLayout r=baseRow(p,title,sub);r.setOnClickListener(v->run.run());r.addView(U.tv(c,th,"›",20,th.sub,false));
  }
  /** expandable group */
  LinearLayout group(LinearLayout p,String id,String title,String sub){
    boolean o=open.contains(id);
    // Opaque and flat: the card behind is already the surface, so an open group adds no tinted layer of its own (the old translucent panels stacked on the card and looked like a floating overlay).
    LinearLayout r=baseRow(p,title,sub);r.addView(U.tv(c,th,o?"▾":"▸",18,th.accent,false));
    LinearLayout inner=U.col(c);inner.setPadding(U.dp(c,6),0,0,U.dp(c,6));inner.setVisibility(o?View.VISIBLE:View.GONE);p.addView(inner,new LinearLayout.LayoutParams(-1,-2));
    r.setOnClickListener(v->{if(open.contains(id))open.remove(id);else open.add(id);refresh();});
    return inner;
  }
  String[] names(){String[] n=new String[6];for(int i=0;i<6;i++)n[i]=Engine.name(c,i);return n;}
  // ---------- 1 location & times
  void sec1(){
    LinearLayout s=sec(T("الموقع والمواقيت","Location & times"),"📍");
    refreshRow(s);
    toggle(s,T("تحديد الموقع تلقائيًا (GPS)","Detect location automatically (GPS)"),T("يُحدّث المواقيت عند تغيّر موقعك","Updates times when you move"),"auto_loc",true,false);
    action(s,T("الموقع الحالي","Current location"),Engine.city(c)+Engine.digits(c,String.format(Locale.US,"  (%.3f, %.3f)",Engine.lat(c),Engine.lng(c))),()->cityDialog());
    action(s,T("إدخال إحداثيات يدويًا","Enter coordinates manually"),null,()->coordDialog());
    String[] mv=Engine.METHODS;String[] ml=new String[mv.length];for(int i=0;i<mv.length;i++)ml[i]=Prefs.ar(c)?Engine.METHOD_AR[i]:Engine.METHOD_EN[i];
    choice(s,T("طريقة الحساب","Calculation method"),"method","egypt",mv,ml,false,false);
    toggle(s,T("المذهب الحنفي في حساب العصر","Hanafi Asr calculation"),T("الافتراضي: شافعي (ظل المثل)","Default: Shafi (shadow = 1x)"),"hanafi",false,false);
    choice(s,T("التوقيت الصيفي","Daylight saving"),"dst","0",new String[]{"0","1","-1"},new String[]{T("تلقائي (حسب نظام الهاتف)","Automatic (phone timezone)"),T("إضافة ساعة (+1)","Add 1 hour (+1)"),T("خصم ساعة (-1)","Subtract 1 hour (-1)")},true,false);
    {LinearLayout orow=baseRow(s,T("ضبط أوقات الصلاة","Adjust prayer times"),T("زرّا − و+ لكل وقت، ثم تطبيق","Use − and + for each time, then Apply"));orow.setOnClickListener(v->offsetSheet());orow.addView(U.tv(c,th,"›",20,th.sub,false));}
    toggle(s,T("تغيير التاريخ الهجري عند المغرب","Change Hijri date at Maghrib"),T("افتراضيًا التاريخ زي ما دار الإفتاء بتنشره","By default the date is exactly as Dar al-Ifta publishes it"),"hijri_maghrib",false,false);
    toggle(s,T("التاريخ الهجري من دار الإفتاء","Hijri date from Dar al-Ifta"),T("طلب واحد في اليوم؛ بدون إنترنت يُحسب على الجهاز","One request a day; without internet it is calculated on-device"),"hj_api",true,false);
    choice(s,T("إزاحة التاريخ الهجري","Hijri date adjustment"),"hijri_off","0",new String[]{"-2","-1","0","1","2"},new String[]{T("-2 يوم","-2 days"),T("-1 يوم","-1 day"),T("بدون","None"),T("+1 يوم","+1 day"),T("+2 يوم","+2 days")},true,false);
  }
  void cityDialog(){
    LinearLayout l=U.col(c);l.setPadding(U.dp(c,16),U.dp(c,8),U.dp(c,16),0);
    EditText q=new EditText(c);q.setHint(T("ابحث عن مدينة أو دولة","Search city or country"));l.addView(q);
    ListView lv=new ListView(c);l.addView(lv,new LinearLayout.LayoutParams(-1,U.dp(c,320)));
    final List<Cities.City>[] cur=new List[]{Cities.search("")};
    final AlertDialog[] dlg=new AlertDialog[1];
    Runnable load=()->{List<String> n=new ArrayList<>();for(Cities.City x:cur[0])n.add((Prefs.ar(c)?x.ar+" - "+x.car:x.en+" - "+x.cen));lv.setAdapter(new ArrayAdapter<String>(c,android.R.layout.simple_list_item_1,n){public View getView(int p,View cv,ViewGroup pr){View r=super.getView(p,cv,pr);U.applyFont(c,r);return r;}});};
    load.run();
    q.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int d,int e){}public void onTextChanged(CharSequence a,int b,int d,int e){cur[0]=Cities.search(a.toString());load.run();}public void afterTextChanged(android.text.Editable e){}});
    lv.setOnItemClickListener((a,v,pos,id)->{Cities.City x=cur[0].get(pos);
      Prefs.put(c,"auto_loc",false);Prefs.put(c,"lat",x.lat);Prefs.put(c,"lng",x.lng);Prefs.put(c,"tz",x.tz);Prefs.put(c,"city",Prefs.ar(c)?x.ar:x.en);dlg[0].dismiss();changed();});
    dlg[0]=new U.B(act,th).setTitle(T("اختيار المدينة","Choose city")).setView(l).setNegativeButton(T("إغلاق","Close"),null).show();
  }
  void coordDialog(){
    LinearLayout l=U.col(c);l.setPadding(U.dp(c,16),U.dp(c,8),U.dp(c,16),0);l.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    EditText la=new EditText(c),lo=new EditText(c);la.setHint(T("خط العرض (مثال 30.0444)","Latitude e.g. 30.0444"));lo.setHint(T("خط الطول (مثال 31.2357)","Longitude e.g. 31.2357"));
    la.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);lo.setInputType(la.getInputType());l.addView(la);l.addView(lo);
    new U.B(act,th).setTitle(T("إحداثيات يدوية","Manual coordinates")).setView(l).setPositiveButton(T("حفظ","Save"),(d,w)->{
      try{double a=Double.parseDouble(la.getText().toString()),b=Double.parseDouble(lo.getText().toString());
        if(Math.abs(a)>90||Math.abs(b)>180)return;
        Prefs.put(c,"auto_loc",false);Prefs.put(c,"lat",a);Prefs.put(c,"lng",b);Prefs.put(c,"tz",TimeZone.getDefault().getID());Prefs.put(c,"city",String.format(Locale.US,"%.2f, %.2f",a,b));changed();}catch(Exception e){}})
      .setNegativeButton(T("إلغاء","Cancel"),null).show();
  }
  // ---------- 2 app-wide alert settings
  void sec2(){
    LinearLayout s=sec(T("إعدادات عامة","General"),"\u2699\uFE0F");
    TextView note=U.tv(c,th,T("دي إعدادات التنبيه العامة. كل صلاة ليها صفحتها من فوق: أصواتها وصامتها ودعاؤها.","These are the general alert settings. Each prayer has its own page above: its sounds, its silent mode and its du'a."),12,th.sub,false);
    note.setPadding(0,0,0,U.dp(c,6));s.addView(note);
    action(s,T("تجربة تنبيه الآن","Test an alert now"),T("يشغّل الفجر بإعداداته الحالية","Plays Fajr alert with its current settings"),()->{
      Intent i=new Intent(c,AlertService.class).putExtra("type",-99).putExtra("idx",0);if(Build.VERSION.SDK_INT>=26)c.startForegroundService(i);else c.startService(i);});
    String[] av={"chime_1","chime_2","chime_3","default"};String[] al=new String[4];for(int i=0;i<4;i++)al[i]=Snd.label(c,av[i]);
    choice(s,T("نغمة التنبيه القصيرة","Short alert tone"),"alert_snd","chime_1",av,al,false,false);
    slider(s,T("مستوى صوت التنبيه","Alert volume"),"alert_vol",70);
  }
  /** The five prayers, each opening its own page. This is the whole of the alerts tab apart from the general card. */
  void sec2b(){
    LinearLayout s=sec(T("تخصيص التنبيهات","Customize alerts"),"\uD83D\uDD14");
    TextView hint=U.tv(c,th,T("اضغط على أي صلاة لتعديل تنبيهاتها وأصواتها وصامتها ودعائها.","Tap a prayer to change its alerts, sounds, silent mode and du'a."),12,th.sub,false);
    hint.setPadding(0,0,0,U.dp(c,8));s.addView(hint);
    for(int k=0;k<5;k++){final int i=Scheduler.FIVE[k];
      boolean en=Prefs.b(c,"en_"+i,true);
      StringBuilder st=new StringBuilder(en?T("مفعّل","On"):T("متوقف","Off"));
      if(en){
        if(Prefs.b(c,"dnd_on_"+i,false))st.append(" · ").append(T("صامت ","silent ")).append(Engine.digits(c,""+Dnd.mins(c,i))).append(T(" دقيقة"," min"));
        if(Scheduler.duaOn(c,i))st.append(" · ").append(Scheduler.duaSel(c,i).equals("short")?T("دعاء قصير","Short du'a"):T("دعاء طويل","Long du'a"));
      }
      LinearLayout r=baseRow(s,Engine.name(c,i),st.toString());
      r.setOnClickListener(v->{prayerPage=i;scrollY=0;act.showTab(2);});
      r.addView(U.tv(c,th,"\u203A",20,th.sub,false));
    }
  }
  /** One prayer's own page: its alerts, its sounds, its silent mode and its du'a. */
  /** 2.2.6: the one tap he asked for — the clock, the date, the weather and the location, refreshed and
   *  reported. It sits at the top of the prayer-times page and in the home header. */
  void refreshRow(LinearLayout s){
    action(s,T("تحديث الوقت والتاريخ والموقع الآن","Refresh time, date and location now"),
      T("يفتح تحديث الموقع والطقس والتاريخ الهجري فورًا بدل ما يستنى","Refreshes the location, the weather and the Hijri date right away"),()->{
        try{act.fetchLocation();}catch(Exception e){}
        try{Weather.refreshIfNeeded(c,true);}catch(Exception e){}
        try{HijriApi.refreshIfNeeded(c,true);}catch(Exception e){}
        Toast.makeText(c,T("تم التحديث","Refreshed"),Toast.LENGTH_SHORT).show();refresh();});
  }
  void secPrayer(int i){
    LinearLayout s=sec(Engine.name(c,i),"\uD83D\uDD14");
    toggle(s,T("تفعيل تنبيهات هذه الصلاة","Enable alerts for this prayer"),null,"en_"+i,true,false);
    if(!Prefs.b(c,"en_"+i,true))return;
    s.addView(cap(T("التنبيهات","Alerts")));
    toggle(s,T("تنبيه وقت الأذان","Alert at adhan time"),null,"at_"+i,true,false);
    preChoice(s,i);
    num(s,T("تنبيه بعد الأذان (0 = بدون)","Alert after adhan (0 = off)"),"pa_"+i,0,0,120,T("دقيقة","min"));
    toggle(s,T("الاهتزاز","Vibration"),null,"vib_"+i,true,false);
    toggle(s,T("وضع التنبيه الصامت (إشعار فقط)","Silent mode (notification only)"),null,"silent_"+i,false,false);
    choice(s,T("تكرار الأذان","Repeat adhan"),"rep_"+i,"1",new String[]{"1","2","3"},new String[]{T("مرة واحدة","Once"),T("مرتان","Twice"),T("3 مرات","3 times")},true,false);
    s.addView(cap(T("الأصوات","Sounds")));
    soundGroup(s,i);
    preSoundRow(s,i);
    s.addView(cap(T("الصامت وقت الصلاة","Silent at prayer time")));
    toggle(s,T("تفعيل الصامت وقت هذه الصلاة","Silence during this prayer"),null,"dnd_on_"+i,false,false);
    if(Prefs.b(c,"dnd_on_"+i,false)){
      num(s,T("مدة الصامت","Silent duration"),"dnd_min_"+i,Dnd.mins(c,i),1,120,T("دقيقة","min"));
      toggle(s,T("السماح بالمكالمات أثناء الصامت","Allow calls during silent"),T("حسب إعدادات الأولوية في الهاتف. عند الإيقاف يسمح بالمنبهات فقط","Follows phone priority settings. Off = alarms only"),"dnd_calls_"+i,true,false);
      if(!Dnd.granted(c))action(s,T("صلاحية وضع عدم الإزعاج","Do Not Disturb access"),T("مطلوبة للصامت، اضغط للمنح","Needed for silent mode, tap to grant"),()->{
        try{act.startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));}catch(Exception e){}});
    }
    s.addView(cap(T("بعد الصلاة","After the prayer")));
    duaBlock(s,i);
    if(!Scheduler.duaOn(c,i))
      num(s,T("تنبيه أذكار بعد الصلاة (0 = بدون)","Post-prayer dhikr alert (0 = off)"),"af_"+i,0,0,180,T("دقيقة","min"));
    action(s,T("تطبيق هذه الإعدادات على كل الصلوات","Apply these settings to all prayers"),null,()->{
      // 2.2.1: every key moves with the value it really has, and a key he never set stays unset on the
      // others too, so their own defaults (volume 80, the default adhan, the "new" pre-alert sound) hold.
      for(int j:Scheduler.FIVE){if(j==i)continue;
        for(String kx:new String[]{"en_","at_","vib_","silent_","dnd_on_","pa_","af_","rep_","dnd_min_",
            "dua_delay_","vol_","presnd_","dua_after_","snd_","cust_","pre_","dnd_calls_","dur_"})
          Prefs.copy(c,kx+i,kx+j);}
      Toast.makeText(c,T("تم التطبيق","Applied"),Toast.LENGTH_SHORT).show();changed();});
  }
  /** Before-prayer alert: the presets plus one «مخصصة» entry that asks for the minutes in the same sheet. */
  void preChoice(LinearLayout p,int i){
    final int cur=Prefs.i(c,"pre_"+i,15);
    final int[] vals={0,5,10,15,30,60};
    final String[] labels={T("بدون","Off"),T("5 دقائق","5 min"),T("10 دقائق","10 min"),T("15 دقيقة","15 min"),T("30 دقيقة","30 min"),T("60 دقيقة","60 min")};
    boolean preset=false;for(int v:vals)if(v==cur)preset=true;
    final String[] all=new String[labels.length+1];
    System.arraycopy(labels,0,all,0,labels.length);
    all[labels.length]=(!preset&&cur>0)?T("مخصصة","Custom")+" · "+Engine.digits(c,""+cur)+T(" دقيقة"," min"):T("مخصصة…","Custom…");
    int sel=labels.length;if(preset)for(int k=0;k<vals.length;k++)if(vals[k]==cur)sel=k;
    final int s0=sel;
    final String[] dl=new String[all.length];for(int q=0;q<all.length;q++)dl[q]=Engine.digits(c,all[q]);
    LinearLayout r=baseRow(p,T("تنبيه قبل الصلاة","Alert before prayer"),null);
    r.setOnClickListener(v->new U.B(act,th).setTitle(T("تنبيه قبل الصلاة","Alert before prayer")).setSingleChoiceItems(dl,s0,(d,w)->{
      d.dismiss();
      if(w<vals.length){Prefs.put(c,"pre_"+i,vals[w]);changed();}
      else askMinutes(T("تنبيه قبل الصلاة","Alert before prayer"),"pre_"+i,(cur<1||cur>180)?15:cur,1,180,T("دقيقة","min"));
    }).show());
    String shown=cur==0?T("بدون","Off"):Engine.digits(c,""+cur)+T(" دقيقة"," min");
    TextView cv=U.tv(c,th,shown,13,th.accent,true);cv.setGravity(Gravity.END);cv.setMaxWidth(U.dp(c,170));cv.setPadding(U.dp(c,8),0,U.dp(c,6),0);r.addView(cv);
    r.addView(U.tv(c,th,"\u25BE",14,th.accent,false));
  }
  /** Number entry used by the «مخصصة» entries. */
  void askMinutes(String title,String key,int def,int min,int max,String unit){
    EditText e=new EditText(c);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setText(""+def);
    e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);e.setGravity(Gravity.CENTER);
    new U.B(act,th).setTitle(title+" ("+min+" … "+max+")").setView(e).setPositiveButton(T("حفظ","Save"),(d,w)->{
      try{int x=Integer.parseInt(e.getText().toString().trim());x=Math.max(min,Math.min(max,x));Prefs.put(c,key,x);changed();}catch(Exception ex){}
    }).setNegativeButton(T("إلغاء","Cancel"),null).show();
  }
  TextView seg(String label,boolean on,Runnable r){
    TextView t=U.tv(c,th,label,13,on?th.onAccent:th.text,on);t.setGravity(Gravity.CENTER);int p=U.dp(c,10);t.setPadding(p,p,p,p);
    t.setBackground(U.round(on?th.accent:th.line,10,c));t.setOnClickListener(v->r.run());return t;
  }
  /** Sheikh Al-Sha'rawi's post-prayer du'a for one prayer: off, short or long, and when it plays. */
  void duaBlock(LinearLayout s,int i){
    LinearLayout box=U.col(c);box.setPadding(0,U.dp(c,12),0,U.dp(c,8));
    box.addView(U.tv(c,th,T("الدعاء بعد الأذان","Du'a after the adhan"),15,th.accent,true));
    TextView hint=U.tv(c,th,T("دعاء الشيخ الشعراوي. اختَر دعاءً فيشتغل بمجرد انتهاء الأذان بدل نغمة التنبيه، أو حدّد دقايق لو عايز فاصل بينهم. اضغط ▶ للاستماع.","Sheikh Al-Sha'rawi's du'a. Pick one and it plays the moment the adhan ends, instead of the alert tone; set minutes if you want a gap. Tap ▶ to listen."),12,th.sub,false);
    hint.setPadding(0,U.dp(c,4),0,U.dp(c,8));box.addView(hint);
    String[] vals={"off","short","long"};
    String[] names={T("بدون","Off"),
      T("دعاء قصير","Short du'a")+" · "+(Prefs.ar(c)?Engine.digits(c,"19")+" ثانية":"0:19"),
      T("دعاء طويل","Long du'a")+" · "+(Prefs.ar(c)?"دقيقة و"+Engine.digits(c,"10")+" ثوانٍ":"1:10")};
    String cur=Scheduler.duaSel(c,i);
    for(int k=0;k<3;k++){
      final String v=vals[k];boolean on=v.equals(cur);
      LinearLayout r=U.row(c);int pd=U.dp(c,6);r.setPadding(pd,U.dp(c,10),pd,U.dp(c,10));
      TextView dot=U.tv(c,th,on?"\u25CF":"\u25CB",13,on?th.accent:th.sub,false);
      dot.setGravity(Gravity.CENTER);dot.setPadding(0,0,U.dp(c,10),0);
      r.addView(dot,new LinearLayout.LayoutParams(U.dp(c,22),-2));
      TextView nm=U.tv(c,th,names[k],14,on?th.accent:th.text,on);
      r.addView(nm,new LinearLayout.LayoutParams(0,-2,1));
      if(k>0){
        final int pi=80+k;
        TextView pl=U.tv(c,th,prevIdx==pi?"\u25A0":"\u25B6",14,th.sub,false);
        int pp=U.dp(c,10);pl.setPadding(pp,U.dp(c,2),pp,U.dp(c,2));
        pl.setOnClickListener(x->{
          if(prevIdx==pi){stopPreview();refresh();return;}
          stopPreview();
          try{
            prev=new MediaPlayer();
            prev.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            Snd.source(c,prev,v.equals("short")?"dua_short":"dua_long",0);
            prev.setVolume(.9f,.9f);prevIdx=pi;
            prev.setOnPreparedListener(MediaPlayer::start);
            prev.setOnCompletionListener(m->stopPreview());
            prev.prepareAsync();refresh();
          }catch(Exception e){stopPreview();refresh();}
        });
        r.addView(pl);
      }
      r.setOnClickListener(x->{Prefs.put(c,"dua_after_"+i,v);stopPreview();refresh();});
      box.addView(r);
    }
    if(!cur.equals("off")){
      int dd=Scheduler.duaDelay(c,i);
      TextView w=U.tv(c,th,dd==0?T("يبدأ أول ما يخلص الأذان","Starts the moment the adhan ends"):T("يبدأ بعد الأذان بـ","Starts ")+Engine.digits(c,""+dd)+T(" دقيقة"," min after the adhan"),12,th.sub,false);
      w.setPadding(0,U.dp(c,6),0,U.dp(c,2));box.addView(w);
      num(box,T("وقت الدعاء بعد الأذان (0 = مع انتهاء الأذان)","Du'a time after the adhan (0 = as the adhan ends)"),"dua_delay_"+i,dd,0,60,T("دقيقة","min"));
      LinearLayout tr=U.row(c);int tp=U.dp(c,6);tr.setPadding(tp,U.dp(c,10),tp,U.dp(c,10));
      tr.addView(U.tv(c,th,T("تجربة الدعاء الآن","Test the du'a now"),14,th.accent,true),new LinearLayout.LayoutParams(0,-2,1));
      tr.addView(U.tv(c,th,"\u25B6",14,th.accent,false));
      tr.setOnClickListener(x->{
        stopPreview();
        try{
          Intent svc=new Intent(c,AlertService.class).putExtra("type",Scheduler.AFTER).putExtra("idx",i);
          if(Build.VERSION.SDK_INT>=26)c.startForegroundService(svc);else c.startService(svc);
        }catch(Exception e){Toast.makeText(c,T("مش قادر أشغّل الصوت","Couldn't start the sound"),Toast.LENGTH_SHORT).show();}
      });
      box.addView(tr);
    }
    s.addView(box);
  }
  /** One prayer's adhan sound: the picker, its volume, a preview and the download library. */
  void soundGroup(LinearLayout s,int i){
    final String[] ids=Snd.idsFor(c,i);final String[] sl=new String[ids.length];for(int q=0;q<ids.length;q++)sl[q]=Snd.label(c,ids[q]);
    String cur=Snd.sel(c,i);
    LinearLayout g=group(s,"ad"+i,T("صوت الأذان","Adhan sound"),Snd.label(c,cur));
    int sel=0;for(int j=0;j<ids.length;j++)if(ids[j].equals(cur))sel=j;final int sel0=sel;
    LinearLayout r=baseRow(g,T("الصوت","Sound"),sl[sel]);r.addView(U.tv(c,th,"\u203A",20,th.sub,false));
    r.setOnClickListener(v->new U.B(act,th).setTitle(Engine.name(c,i)).setSingleChoiceItems(sl,sel0,(d,w)->{
      d.dismiss();stopPreview();
      if(ids[w].equals("custom")){Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*");act.startActivityForResult(in,100+i);}
      else{Prefs.put(c,"snd_"+i,ids[w]);changed();}}).show());
    slider(g,T("مستوى صوت الأذان","Adhan volume"),"vol_"+i,80);
    action(g,prevIdx==i?T("إيقاف المعاينة","Stop preview"):T("معاينة الصوت","Preview sound"),null,()->{
      if(prevIdx==i){stopPreview();refresh();return;}
      stopPreview();
      try{prev=new MediaPlayer();prev.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        Snd.source(c,prev,Snd.sel(c,i),i);float vv=Prefs.i(c,"vol_"+i,80)/100f;prev.setVolume(vv,vv);prevIdx=i;
        prev.setOnPreparedListener(MediaPlayer::start);prev.setOnCompletionListener(m->{stopPreview();});prev.prepareAsync();refresh();}catch(Exception e){stopPreview();}});
    action(g,T("أصوات أذان للتحميل","Adhan sounds to download"),T("مؤذنون مصريون، تنزيل مرة واحدة ثم تعمل بدون إنترنت","Egyptian muezzins, download once then works offline"),()->{adhanPage=0;refresh();});
    action(g,T("استخدام هذا الصوت لكل الصلوات","Use this sound for all prayers"),null,()->{
      for(int j:Scheduler.FIVE){if(!(j!=0&&Snd.sel(c,i).equals("azan_harak")))Prefs.put(c,"snd_"+j,Snd.sel(c,i));if(j!=i&&Prefs.s(c,"cust_"+i,"").length()>0)Prefs.put(c,"cust_"+j,Prefs.s(c,"cust_"+i,""));Prefs.put(c,"vol_"+j,Prefs.i(c,"vol_"+i,80));}
      Toast.makeText(c,T("تم التطبيق","Applied"),Toast.LENGTH_SHORT).show();changed();});
  }
  /** One prayer's before-prayer alert sound: new or old, with a preview. */
  void preSoundRow(LinearLayout s,int i){
    s.addView(U.tv(c,th,T("صوت التنبيه قبل الصلاة","Before-prayer alert sound"),15,th.text,false));
    LinearLayout r=U.row(c);r.setPadding(0,U.dp(c,6),0,U.dp(c,10));
    String cur=Prefs.s(c,"presnd_"+i,"new");
    r.addView(seg(T("الجديد","New"),cur.equals("new"),()->{Prefs.put(c,"presnd_"+i,"new");stopPreview();refresh();}),new LinearLayout.LayoutParams(U.dp(c,74),-2));
    View g1=new View(c);r.addView(g1,new LinearLayout.LayoutParams(U.dp(c,6),1));
    r.addView(seg(T("القديم","Old"),cur.equals("old"),()->{Prefs.put(c,"presnd_"+i,"old");stopPreview();refresh();}),new LinearLayout.LayoutParams(U.dp(c,74),-2));
    View g2=new View(c);r.addView(g2,new LinearLayout.LayoutParams(U.dp(c,6),1));
    boolean playing=prevIdx==i+10;
    r.addView(seg(playing?"\u25A0":"\u25B6",playing,()->{
      if(prevIdx==i+10){stopPreview();refresh();return;}
      stopPreview();
      try{prev=new MediaPlayer();prev.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        Snd.source(c,prev,"soon_"+Prefs.s(c,"presnd_"+i,"new"),i);float vv=Prefs.i(c,"alert_vol",70)/100f;prev.setVolume(vv,vv);prevIdx=i+10;
        prev.setOnPreparedListener(MediaPlayer::start);prev.setOnCompletionListener(m->{stopPreview();});prev.prepareAsync();refresh();}catch(Exception e){stopPreview();}}),new LinearLayout.LayoutParams(U.dp(c,40),-2));
    s.addView(r);
  }
  // ---------- 3 adhan library
  void sec3(){
    LinearLayout s=sec(T("مكتبة الأصوات","Sound library"),"\uD83D\uDD0A");
    TextView note=U.tv(c,th,T("نزّل صوت مرة واحدة ويشتغل بعدها من غير إنترنت، واختَر لكل صلاة صوتها من صفحتها.","Download a sound once and it works offline; pick each prayer's sound from its own page."),12,th.sub,false);note.setPadding(0,0,0,U.dp(c,6));s.addView(note);
    action(s,T("أصوات أذان للتحميل","Adhan sounds to download"),T("مؤذنون مصريون، تنزيل مرة واحدة ثم تعمل بدون إنترنت","Egyptian muezzins, download once then works offline"),()->{adhanPage=0;refresh();});
  }
  static void stopPreview(){if(prev!=null){try{prev.stop();}catch(Exception e){}try{prev.release();}catch(Exception e){}prev=null;}prevIdx=-1;}
  // ---------- downloaded adhan sounds: one page where a sound is heard, chosen, downloaded and deleted
  java.util.Map<String,TextView> dlCtl=new java.util.HashMap<>();static java.util.Set<String> dlBusy=new java.util.HashSet<>();
  /** Small helpers for the adhan-sound rows: tinted backgrounds, an outlined chip and 44dp icon buttons. */
  int tint(int col,float a){return android.graphics.Color.argb((int)(255*a),android.graphics.Color.red(col),android.graphics.Color.green(col),android.graphics.Color.blue(col));}
  int dangerCol(){return android.graphics.Color.luminance(th.bg)>0.5f?0xFFC0392B:0xFFFF8A80;}
  android.graphics.drawable.GradientDrawable chipBg(int col,boolean filled){
    android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
    g.setCornerRadius(U.dp(c,20));
    if(filled)g.setColor(tint(col,0.16f));
    else{g.setColor(android.graphics.Color.TRANSPARENT);g.setStroke(U.dp(c,1.4f),col);}
    return g;
  }
  /** A small group caption inside the sounds card. */
  TextView cap(String label){
    TextView t=U.tv(c,th,label,12,th.sub,true);
    t.setPadding(U.dp(c,4),U.dp(c,14),U.dp(c,4),U.dp(c,2));
    return t;
  }
  TextView chip(String label,int col,int minW){
    TextView x=U.tv(c,th,label,13,col,true);x.setGravity(Gravity.CENTER);
    int px=U.dp(c,14),py=U.dp(c,8);x.setPadding(px,py,px,py);
    if(minW>0)x.setMinWidth(U.dp(c,minW));
    x.setBackground(chipBg(col,false));
    return x;
  }
  FrameLayout iconBtn(int icon,int col,int bg,int size,int gapDp){
    FrameLayout f=new FrameLayout(c);
    if(bg!=0){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setShape(android.graphics.drawable.GradientDrawable.OVAL);g.setColor(bg);f.setBackground(g);}
    f.addView(new Icons.V(c,icon,size,col,col),new FrameLayout.LayoutParams(U.dp(c,size),U.dp(c,size),Gravity.CENTER));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(U.dp(c,44),U.dp(c,44));lp.setMarginStart(U.dp(c,gapDp));
    f.setLayoutParams(lp);
    return f;
  }
  boolean isSel(String sid,AdhanDL.Sound s){
    if(s.fajr)return Snd.sel(c,0).equals(sid);
    for(int i:Scheduler.FIVE)if(i!=0&&!Snd.sel(c,i).equals(sid))return false;
    return true;
  }
  void pickSound(String sid,AdhanDL.Sound s){AdhanDL.choose(c,s);Scheduler.refreshAll(c);refresh();}
  void dropSound(String sid){AdhanDL.forget(c,sid.substring(Snd.DL.length()));Scheduler.refreshAll(c);refresh();}
  void startDownload(final AdhanDL.Sound s){
    TextView c0=dlCtl.get(s.id);
    if(c0!=null){c0.setText(T("جارٍ التحميل…","Downloading…"));c0.setBackground(chipBg(th.accent,true));}
    AdhanDL.fetch(c,s.id,(got,total)->{TextView v=dlCtl.get(s.id);if(v!=null)v.setText(total>0?Engine.digits(c,(got*100/total)+"٪"):T("جارٍ…","…"));},
      (ok,err)->{dlBusy.remove(s.id);if(ok){refresh();}else{TextView v=dlCtl.get(s.id);
        if(v!=null){v.setTextColor(dangerCol());v.setBackground(chipBg(dangerCol(),false));v.setText(T("إعادة التحميل","Retry"));}}});
  }
  void secAdhanDL(){
    int n=AdhanDL.count(c);long used=AdhanDL.used(c);
    TextView note=U.tv(c,th,T("نزّل الصوت مرة واحدة ويشتغل بعدها من غير إنترنت. اضغط على الصوت ليصبح أذان الصلوات، والأصوات المعلّمة «للفجر» للفجر وحده.","Download a sound once, then it works offline. Tap a sound to use it for the prayers; the ones marked Fajr apply to Fajr alone."),12,th.sub,false);
    note.setPadding(U.dp(c,4),0,U.dp(c,4),U.dp(c,8));root.addView(note);
    if(n>0){TextView st=U.tv(c,th,T("محمّل: ","Downloaded: ")+Engine.digits(c,""+n)+" "+T("من ","of ")+Engine.digits(c,""+AdhanDL.ALL.length)+" · "+AdhanDL.size(c,used),12,th.sub,false);
      st.setPadding(U.dp(c,4),0,U.dp(c,4),U.dp(c,6));root.addView(st);}
    LinearLayout card=U.card(c,th);card.setBackground(U.round(th.card,24,c));card.setPadding(U.dp(c,16),U.dp(c,2),U.dp(c,16),U.dp(c,2));root.addView(card);
    dlCtl.clear();
    boolean capFajr=false,capOther=false;
    final AdhanDL.Sound[] list=AdhanDL.ordered();
    for(int si=0;si<list.length;si++){
      final AdhanDL.Sound s=list[si];
      final int pidx=200+si; // preview id of this row, so its button can show stop while it plays
      if(s.fajr&&!capFajr){card.addView(cap(T("أذان الفجر","Fajr adhans")));capFajr=true;}
      if(!s.fajr&&!capOther){card.addView(cap(T("بقية الأصوات","Other sounds")));capOther=true;}
      final String sid=Snd.DL+s.id;
      final boolean ready=AdhanDL.ready(c,s.id),sel=ready&&isSel(sid,s);
      LinearLayout r=U.row(c);r.setGravity(Gravity.CENTER_VERTICAL);
      int rp=U.dp(c,10);r.setPadding(rp,U.dp(c,9),rp,U.dp(c,9));
      if(sel)r.setBackground(U.round(tint(th.accent,0.10f),14,c));
      LinearLayout tx=U.col(c);
      tx.addView(U.tv(c,th,AdhanDL.name(c,s),15,sel?th.accent:th.text,sel));
      String sub=AdhanDL.place(c,s)+" · "+AdhanDL.size(c,s.bytes)+(s.fajr?" · "+T("للفجر","Fajr"):"");
      tx.addView(U.tv(c,th,sub,12,s.fajr?th.accent:th.sub,false));
      r.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout strip=U.row(c);strip.setGravity(Gravity.CENTER_VERTICAL);
      if(ready){
        if(sel){
          Icons.V ck=new Icons.V(c,Icons.CHECK,18,th.accent,th.accent);
          LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(U.dp(c,18),U.dp(c,18));clp.setMarginEnd(U.dp(c,6));
          strip.addView(ck,clp);
        }
        final boolean playing=prevIdx==pidx;
        FrameLayout play=iconBtn(playing?Icons.STOP:Icons.PLAY,th.accent,tint(th.accent,playing?0.45f:(sel?0.30f:0.15f)),18,0);
        play.setContentDescription(playing?T("إيقاف المعاينة","Stop the preview"):T("معاينة الصوت","Preview sound"));
        play.setOnClickListener(v->{
          if(prevIdx==pidx){stopPreview();refresh();return;} // same button again = stop
          stopPreview();
          try{prev=new MediaPlayer();prev.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            Snd.source(c,prev,sid,0);float vv=Prefs.i(c,"vol_2",80)/100f;prev.setVolume(vv,vv);
            prevIdx=pidx;
            prev.setOnPreparedListener(MediaPlayer::start);
            prev.setOnCompletionListener(m->{stopPreview();refresh();}); // ends by itself: back to the play icon
            prev.prepareAsync();refresh();}catch(Exception e){stopPreview();refresh();}});
        strip.addView(play);
        FrameLayout del=iconBtn(Icons.TRASH,dangerCol(),0,17,10);
        del.setContentDescription(T("حذف الصوت","Delete sound"));
        del.setOnClickListener(v->new U.B(act,th).setTitle(T("حذف الصوت؟","Delete this sound?"))
          .setMessage(AdhanDL.name(c,s)+" · "+AdhanDL.size(c,s.bytes)).setPositiveButton(T("حذف","Delete"),(d,w)->dropSound(sid)).setNegativeButton(T("إلغاء","Cancel"),null).show());
        strip.addView(del);
      } else {
        boolean busy=dlBusy.contains(s.id);
        final TextView ctl=busy?chip(T("جارٍ التحميل…","Downloading…"),th.accent,0):chip(T("تحميل","Download"),th.accent,86);
        if(busy)ctl.setBackground(chipBg(th.accent,true));
        dlCtl.put(s.id,ctl);strip.addView(ctl);
      }
      r.addView(strip);
      final boolean fready=ready;
      Runnable tap=()->{
        if(fready){stopPreview();pickSound(sid,s);}
        else if(!dlBusy.contains(s.id)){dlBusy.add(s.id);startDownload(s);}
      };
      r.setOnClickListener(v->tap.run());
      card.addView(r);
      if(si<list.length-1){View ln=new View(c);ln.setBackgroundColor(th.line);LinearLayout.LayoutParams ll=new LinearLayout.LayoutParams(-1,1);ll.setMarginStart(U.dp(c,0));card.addView(ln,ll);}
    }
    TextView credit=U.tv(c,th,T("الأصوات من موقع إسلام ويب","Sounds from Islamweb.net"),11,th.sub,false);
    credit.setPadding(U.dp(c,4),U.dp(c,10),U.dp(c,4),U.dp(c,4));root.addView(credit);
  }
  // ---------- 4 phone
  void sec4(){
    LinearLayout s=sec(T("إعدادات الهاتف","Phone"),"📱");
    boolean g=Dnd.granted(c);
    action(s,T("صلاحية وضع عدم الإزعاج","Do Not Disturb access"),g?T("ممنوحة ✓","Granted ✓"):T("غير ممنوحة، اضغط للمنح (مطلوبة لتفعيل الصامت وقت الصلاة)","Not granted, tap to grant (needed for silent during prayer)"),()->{
      try{act.startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));}catch(Exception e){}});
    // The per-prayer silent switches and their duration live on each prayer's own page now.
    action(s,T("إعدادات الإشعارات","Notification settings"),null,()->{
      try{act.startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,c.getPackageName()));}catch(Exception e){}});
    action(s,T("العمل في الخلفية (البطارية)","Background work (battery)"),batteryOk(c)?T("مستثنى من توفير البطارية ✓ (على سامسونج راجع الخطوات أيضًا)","Exempt from battery optimization ✓ (on Samsung also check the steps)"):T("غير مستثنى، اضغط للخطوات","Not exempt, tap for steps"),()->batteryGuide(act));
    if(Build.VERSION.SDK_INT>=31)action(s,T("صلاحية المنبهات الدقيقة","Exact alarms permission"),Scheduler.exactOk(c)?T("ممنوحة ✓","Granted ✓"):T("غير ممنوحة، اضغط للمنح","Not granted, tap to grant"),()->{
      try{act.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+c.getPackageName())));}catch(Exception e){}});
    action(s,T("أذونات التطبيق","App permissions"),null,()->{
      try{act.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+c.getPackageName())));}catch(Exception e){}});
  }
  // ---------- 5 appearance
  void sec5(){
    LinearLayout s=sec(T("المظهر","Appearance"),"🎨");
    choice(s,T("الوضع","Mode"),"theme","auto",U.THEMES,U.themeLabels(c),false,true);
    choice(s,T("لون الشاشة الرئيسية والويدجت","Home & widget accent"),"accent","green",new String[]{"green","navy","teal","gold","blue"},new String[]{T("أخضر","Green"),T("كحلي","Navy"),T("تركواز","Teal"),T("ذهبي","Gold"),T("أزرق","Blue")},false,true);
    choice(s,T("حجم الخط","Font size"),"font","1",new String[]{"0.9","1","1.15","1.3"},new String[]{T("صغير","Small"),T("عادي","Normal"),T("كبير","Large"),T("كبير جدًا","Extra large")},false,true);
    choice(s,T("شكل عرض المواقيت","Prayer list style"),"style","list",new String[]{"list","grid"},new String[]{T("قائمة","List"),T("بطاقات","Cards")},false,false);
    choice(s,T("شكل الأرقام (التطبيق والويدجت)","Numerals (app and widget)"),"num","auto",new String[]{"auto","ar","en"},new String[]{T("تلقائي (حسب اللغة)","Automatic (follows language)"),"العربية ٠١٢٣٤٥٦٧٨٩","English 0123456789"},false,true);
    toggle(s,T("نظام 24 ساعة","24-hour clock"),null,"h24",false,false);
    LinearLayout hg=group(s,"homeapp",T("مظهر الشاشة الرئيسية","Home screen look"),T("المشهد وألوان البطاقة","Scene and card colors"));
    choice(hg,T("مشهد المسجد","Mosque scene"),"scene","auto",new String[]{"auto","dawn","day","sunset","night","off"},new String[]{T("تلقائي حسب الوقت","Automatic by time of day"),T("فجر","Dawn"),T("نهار","Day"),T("غروب","Sunset"),T("ليل","Night"),T("إيقاف (خلفية سادة)","Off (plain background)")},false,false);
    palettePicker(hg,T("لون بطاقة الصلاة القادمة","Next-prayer card color"),"h_pal","h_dark",6,true);
  }
  // 18-color picker with a dark/light switch (used by home card and all widgets)
  void palettePicker(LinearLayout p,String title,String colKey,String dkKey,int defCol,boolean defDk){
    LinearLayout box=U.col(c);box.setPadding(0,U.dp(c,10),0,U.dp(c,10));
    int cur=Prefs.i(c,colKey,defCol);boolean dk=Prefs.b(c,dkKey,defDk);
    LinearLayout top=U.row(c);top.addView(U.tv(c,th,title+": "+Palette.name(c,cur),15,th.text,false),new LinearLayout.LayoutParams(0,-2,1));
    top.addView(seg(T("داكن","Dark"),dk,()->{Prefs.put(c,dkKey,true);changed();}),new LinearLayout.LayoutParams(U.dp(c,64),-2));
    View sp=new View(c);top.addView(sp,new LinearLayout.LayoutParams(U.dp(c,6),1));
    top.addView(seg(T("فاتح","Light"),!dk,()->{Prefs.put(c,dkKey,false);changed();}),new LinearLayout.LayoutParams(U.dp(c,64),-2));
    box.addView(top);
    for(int r=0;r<3;r++){LinearLayout row=U.row(c);row.setPadding(0,U.dp(c,8),0,0);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
      for(int q=0;q<6;q++){final int i=r*6+q;int[] g=Palette.colors(i,dk);
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,g);d.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d.setStroke(U.dp(c,i==cur?3:1),i==cur?th.accent:th.line);
        View v=new View(c);v.setBackground(d);v.setOnClickListener(x->{Prefs.put(c,colKey,i);changed();});
        LinearLayout.LayoutParams lq=new LinearLayout.LayoutParams(0,U.dp(c,40),1);lq.setMargins(U.dp(c,3),0,U.dp(c,3),0);row.addView(v,lq);}
      box.addView(row);}
    p.addView(box);View line=new View(c);line.setBackgroundColor(th.line);p.addView(line,new LinearLayout.LayoutParams(-1,1));
  }
  // ---------- salawat on the Prophet
  String hm(int m){return Engine.digits(c,String.format(Locale.US,"%02d:%02d",m/60,m%60));}
  void timeRow(LinearLayout p,String title,String key,int def){
    LinearLayout r=baseRow(p,title,null);TextView v=U.tv(c,th,hm(Prefs.i(c,key,def)),15,th.accent,true);r.addView(v);
    r.setOnClickListener(x->{int m=Prefs.i(c,key,def);new TimePickerDialog(act,(tp,h,mi)->{Prefs.put(c,key,h*60+mi);changed();},m/60,m%60,false).show();});
  }
  void secSalawat(){
    LinearLayout s=sec(T("الصلاة على النبي ﷺ","Salawat on the Prophet \uFDFA"),"\uFDFA");
    LinearLayout hd=U.col(c);hd.setPadding(0,U.dp(c,4),0,U.dp(c,8));
    toggle(hd,T("تذكير بالصلاة على النبي ﷺ","Salawat reminder"),T("تذكير صوتي بصوت هادئ على فترات تختارها، مع إشعار يمكن إيقافه","A gentle sound reminder at the interval you choose, with a notification you can turn off"),"sal_on",true,false);
    s.addView(hd);
    if(Prefs.b(c,"sal_on",true)){
      int cur=Salawat.interval(c);boolean isStd=false;for(int m:Salawat.INTERVALS)if(m==cur)isStd=true;
      int nI=Salawat.INTERVALS.length+(isStd?0:1);String[] iv=new String[nI],il=new String[nI];
      for(int q=0;q<nI;q++){int m=q<Salawat.INTERVALS.length?Salawat.INTERVALS[q]:cur;iv[q]=""+m;
        il[q]=m<60?Engine.digits(c,m+" ")+(m==1?T("دقيقة","minute"):T("دقائق","minutes")):m==60?T("ساعة","1 hour"):m==120?T("ساعتين","2 hours"):Engine.digits(c,m+" ")+T("دقيقة","min");}
      choice(s,T("التذكير كل","Remind me every"),"sal_int","30",iv,il,true,false);
      num(s,T("مدة مخصصة","Custom interval"),"sal_int",30,1,1440,T("دقيقة","min"));
      if(cur<5){TextView warn=U.tv(c,th,T("⚠ الفترات القصيرة (أقل من 5 دقائق) تستهلك البطارية أكثر. وللتأكد من وصول التذكيرات اختر \"بدون قيود\" للتطبيق في إعدادات البطارية.","\u26A0 Short intervals (under 5 minutes) use more battery. To make sure reminders arrive, set the app to \"Unrestricted\" in battery settings."),12,th.sub,false);warn.setPadding(0,U.dp(c,8),0,U.dp(c,6));s.addView(warn);}
      View l0=new View(c);l0.setBackgroundColor(th.line);s.addView(l0,new LinearLayout.LayoutParams(-1,1));
      toggle(s,T("ساعات الهدوء","Quiet hours"),T("لا تذكيرات في هذه الفترة","No reminders during this period"),"sal_q_on",true,false);
      if(Salawat.quietOn(c)){LinearLayout qk=kids(s);timeRow(qk,T("من","From"),"sal_qs",22*60);timeRow(qk,T("إلى","To"),"sal_qe",6*60);}
      // sound
      String[] sv_={"random","zikr_sound_1","zikr_sound_2","zikr_sound_3","zikr_sound_4","zikr_sound_5","zikr_sound_6","zikr_sound_7","zikr_sound_8","zikr_sound_9","none"};
      String[] sl=new String[sv_.length];sl[0]=T("عشوائي لكل تذكير","Random for each reminder");for(int i=1;i<10;i++)sl[i]=T("الصوت ","Sound ")+Engine.digits(c,""+i);sl[10]=T("بدون صوت (إشعار فقط)","No sound (notification only)");
      choice(s,T("صوت التذكير","Reminder sound"),"sal_snd","random",sv_,sl,false,false);
      boolean pl=prevIdx==77;
      action(s,pl?T("إيقاف المعاينة","Stop preview"):T("معاينة الصوت المختار","Preview selected sound"),null,()->{
        if(prevIdx==77){stopPreview();refresh();return;}stopPreview();String id=Salawat.pickSound(c);if(id==null)return;
        try{prev=new MediaPlayer();prev.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
          Snd.source(c,prev,id,0);float vv=Prefs.i(c,"sal_vol",70)/100f;prev.setVolume(vv,vv);prevIdx=77;prev.setOnPreparedListener(MediaPlayer::start);prev.setOnCompletionListener(m->{stopPreview();});prev.prepareAsync();refresh();}catch(Exception ex){stopPreview();}});
      slider(s,T("مستوى صوت التذكير","Reminder volume"),"sal_vol",70);
      toggle(s,T("اهتزاز مع التذكير","Vibrate with reminder"),null,"sal_vib",true,false);
      action(s,T("جرّب تذكيرًا الآن","Try a reminder now"),T("يعرض إشعارًا ويشغّل الصوت","Shows a notification and plays the sound"),()->{
        Intent i=new Intent(c,AlertService.class).putExtra("type",-98).putExtra("idx",0);if(Build.VERSION.SDK_INT>=26)c.startForegroundService(i);else c.startService(i);});
    }
    toggle(s,T("تذكير يوم الجمعة","Friday reminder"),T("سورة الكهف والصلاة على النبي ﷺ","Surah Al-Kahf and salawat"),"fri_on",true,false);
    if(Prefs.b(c,"fri_on",true)){LinearLayout fk=kids(s);timeRow(fk,T("وقت تذكير الجمعة","Friday reminder time"),"fri_t1",9*60);
      toggle(fk,T("تذكير ثانٍ قبل المغرب بساعة (ساعة الإجابة)","Second reminder 1 hour before Maghrib"),null,"fri_pm",true,false);}
  }
  void secWeather(){
    LinearLayout s=sec(T("الطقس والإشعار","Weather & notification"),"🌡");
    toggle(s,T("إشعار دائم بالمواقيت","Ongoing prayer notification"),T("يعرض التاريخ والصلاة القادمة والعدّاد. الأذان والتنبيهات تعمل كالمعتاد حتى لو أوقفته","Shows the date, next prayer and countdown. Adhan and alerts still work when it is off"),"ongoing_on",true,false);
    toggle(s,T("عرض الطقس","Show weather"),T("الحالة ودرجة الحرارة والعظمى والصغرى من Open-Meteo، في الرئيسية والإشعار الدائم والويدجت. يُرسل الموقع مقرّبًا لخانتين عشريتين فقط، دون أي بيانات أخرى","Conditions, temperature and today's high and low from Open-Meteo, on the home screen, the ongoing notification and the widgets. Only your location rounded to 2 decimals is sent, nothing else"),"w_temp_on",true,false);
    if(Prefs.b(c,"w_temp_on",true)){LinearLayout tk=kids(s);
    choice(tk,T("وحدة الحرارة","Temperature unit"),"w_unit","c",new String[]{"c","f"},new String[]{T("مئوية °C","Celsius \u00B0C"),T("فهرنهايت °F","Fahrenheit \u00B0F")},false,false);
    action(tk,T("تحديث الطقس الآن","Refresh the weather now"),Weather.updated(c),()->{Toast.makeText(c,T("جارٍ التحديث…","Refreshing…"),Toast.LENGTH_SHORT).show();Weather.refreshIfNeeded(c,true);refresh();});
    }
  }
  /** 1.10.1: a live preview of every widget size, drawn with the same artwork and timer the launcher gets. */
  /** 1.11.0: every notification channel the app registers, each with the real state read from Android and a
   *  switch that writes that same channel. A row opens the channel's own system page for sound and popups. */
  void secChannels(){
    if(Build.VERSION.SDK_INT<26){
      LinearLayout card0=sec(T("الإشعارات","Notifications"),"");
      LinearLayout r0=baseRow(card0,T("إعدادات إشعارات النظام","System notification settings"),
        T("النسخة دي من أندرويد ملهاش قنوات إشعارات، فالتحكم كله من إعدادات النظام.","This Android version has no notification channels, so the control lives in the system settings."));
      r0.setOnClickListener(v->Channels.openSystem(c,Channels.ALERT));
      return;
    }
    Channels.ensure(c);
    TextView info=U.tv(c,th,T("دي القنوات اللي التطبيق بيستخدمها، وحالتها هنا هي حالتها الحقيقية في أندرويد. المفتاح بيغيّر القناة نفسها. ولو أندرويد رفض التغيير (بيحصل لو انت قفلتها من إعدادات الموبايل قبل كده)، هيقولك وهيفتحلك إعدادات النظام بتاعة القناة دي على طول.","These are the channels the app uses, and the state shown here is the real one in Android. You can turn any of them off from here, but Android does not let the app turn one back on by itself: a channel you switched off shows a link to the system settings, and tapping its row opens that channel's system page."),12,th.sub,false);
    info.setPadding(U.dp(c,4),0,0,U.dp(c,8));root.addView(info);
    LinearLayout card=sec(T("قنوات الإشعارات","Notification channels"),"");
    String[] ids=Channels.ids();
    for(int k=0;k<ids.length;k++){
      final String id=ids[k];
      boolean on=Channels.on(c,id);
      String sub=Channels.note(c,id)+(on?"":"\n"+T("مقفولة دلوقتي. تفتحها من إعدادات النظام.","Off right now. Turn it back on in the system settings."));
      LinearLayout r=baseRow(card,Channels.name(c,id),sub);
      final Sw sw=new Sw(c,on,th.accent,th.dark?0xFF39393D:0xFFD9D9DE,0xFFFFFFFF,Prefs.ar(c));
      sw.act=()->{
        boolean wantOn=sw.on;               // the value the tap asked for
        boolean ok=Channels.set(c,id,wantOn);
        if(ok){changed();return;}
        sw.on=!wantOn;sw.invalidate();      // Android refused, so show what is really there
        new U.B(act,th).setTitle(Channels.name(c,id))
          .setMessage(T("أندرويد مش بيسمح للتطبيق يفتح قناة قفلها. دي حاجة بيدك انت في إعدادات النظام، وهنوديك عليها دلوقتي.","Android does not let an app turn a channel back on after it was switched off. That is yours to set in the system settings, and the next screen is that channel's page."))
          .setPositiveButton(T("إعدادات النظام","System settings"),(d,w)->Channels.openSystem(c,id))
          .setNegativeButton(T("تمام","OK"),null).show();
      };
      r.addView(sw);
      r.setOnClickListener(v->Channels.openSystem(c,id));
    }
  }
  void secPreviews(){
    LinearLayout s=sec(T("معاينة الويدجت","Widget preview"),"👀");
    String[] wl={T("ويدجت اليوم (4×5)","Day widget (4x5)"),T("الويدجت الصغيرة (2×2)","Small widget (2x2)"),T("الويدجت المتوسطة (4×2)","Medium widget (4x2)"),T("الويدجت الكبيرة (4×4)","Large widget (4x4)"),T("الساعة الرأسية (2×5)","Vertical clock (2x5)"),T("زر الصلاة على النبي (1×1)","Salawat button (1x1)")};
    for(int k=0;k<wl.length;k++){final int kk=k;
      LinearLayout r=U.col(c);r.setGravity(Gravity.CENTER_HORIZONTAL);int pd=U.dp(c,12);r.setPadding(0,pd,0,pd);
      r.addView(WidgetPrev.make(c,k));
      TextView cap=U.tv(c,th,wl[k],13,th.text,false);cap.setGravity(Gravity.CENTER);cap.setPadding(0,U.dp(c,10),0,0);r.addView(cap);
      TextView add=U.tv(c,th,T("أضف إلى الشاشة الرئيسية","Add to home screen"),13,th.accent,true);add.setGravity(Gravity.CENTER);add.setPadding(0,U.dp(c,8),0,U.dp(c,4));
      add.setOnClickListener(v->pin(kk));r.addView(add);
      s.addView(r);
      if(k<wl.length-1){View ln=new View(c);ln.setBackgroundColor(th.line);s.addView(ln,new LinearLayout.LayoutParams(-1,1));}
    }
  }
  void pin(int k){
    if(Build.VERSION.SDK_INT>=26){
      try{
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        if(m.isRequestPinAppWidgetSupported()){m.requestPinAppWidget(new ComponentName(c,W.KINDS[k]),null,null);return;}
      }catch(Exception e){}
    }
    Toast.makeText(c,T("اضغط مطوّل على الشاشة الرئيسية ثم «ويدجت» وأضف من هناك.","Long-press the home screen, then Widgets, and add it from there."),Toast.LENGTH_LONG).show();
  }
  /** 1.10.1: updates straight from the GitHub releases. */
  void secUpdates(){
    LinearLayout s=sec(T("التحديثات","Updates"),"\u2B06");
    int rdy=Updater.readyCode(c);
    action(s,T("تحقق من التحديثات","Check for updates"),
      T("الإصدار الحالي ","Current version ")+Updater.curName(c)+(rdy>0?" · "+T("التحديث نزّل وجاهز للتثبيت","update downloaded, ready to install"):" · GitHub"),
      ()->Updater.check(act,true));
    toggle(s,T("تحقق تلقائي كل يوم","Check automatically every day"),T("مرة واحدة عند فتح التطبيق، من إصدارات جيتهوب","Once a day when the app opens, from GitHub releases"),"upd_auto",true,false);
  }
  void secWidgets(){
    LinearLayout s=sec(T("تخصيص الويدجت","Widget customization"),"🧩");
    String[] wl={T("ويدجت اليوم","Day widget"),T("الويدجت الصغيرة","Small widget"),T("الويدجت المتوسطة","Medium widget"),T("الويدجت الكبيرة","Large widget"),T("ساعة رأسية (ملوّنة)","Vertical clock")};
    for(int k=0;k<5;k++){final int kk=k;
      LinearLayout g=group(s,"wgc"+k,wl[k],T("الألوان والخط والعناصر والشفافية","Colors, font, elements and opacity"));
      if(k==4){
        choice(g,T("الخلفية","Background"),WidgetArt.pk(k,"bgm"),"black",new String[]{"black","palette"},new String[]{T("أسود","Black"),T("لون من اللوحة","Palette color")},false,false);
        choice(g,T("تدرّج ألوان النص","Text gradient"),WidgetArt.pk(k,"tg"),"0",new String[]{"0","1","2","3","4"},new String[]{T("ماجنتا ← بنفسجي ← سماوي (الافتراضي)","Magenta - purple - cyan (default)"),T("زمردي ← ذهبي","Emerald - gold"),T("غروب","Sunset"),T("محيط","Ocean"),T("أبيض","White")},false,false);
        choice(g,T("رقم اليوم","Day number"),WidgetArt.pk(k,"dm"),"greg",new String[]{"greg","hijri"},new String[]{T("ميلادي","Gregorian"),T("هجري","Hijri")},false,false);
      }
      palettePicker(g,k==4?T("لون الخلفية (عند اختيار لون من اللوحة)","Background color (if Palette)"):T("لون الخلفية","Background color"),WidgetArt.pk(k,"col"),WidgetArt.pk(k,"dk"),7,true);
      slider(g,T("شفافية الخلفية (100% = معتم)","Background opacity"),WidgetArt.pk(k,"op"),88);
      choice(g,T("حجم الخط","Font size"),WidgetArt.pk(k,"fs"),"100",new String[]{"80","90","100","115","130"},new String[]{"80%","90%","100%","115%","130%"},true,false);
      choice(g,T("استدارة الزوايا","Corner shape"),WidgetArt.pk(k,"cr"),"28",new String[]{"0","14","28","44"},new String[]{T("حادة","Square"),T("خفيفة","Slight"),T("متوسطة","Rounded"),T("دائرية","Very round")},true,false);
      choice(g,T("نظام الساعة","Clock format"),WidgetArt.pk(k,"hf"),"auto",new String[]{"auto","12","24"},new String[]{T("حسب التطبيق","Follow app"),T("12 ساعة","12-hour"),T("24 ساعة","24-hour")},false,false);
      if(k<4){toggle(g,T("إظهار درجة الحرارة","Show temperature"),null,WidgetArt.pk(k,"temp"),true,false);
      toggle(g,T("إظهار الذكر","Show dhikr"),null,WidgetArt.pk(k,"dh"),k!=1&&k!=2,false);
      choice(g,T("تغيير الذكر كل","Change dhikr every"),WidgetArt.pk(k,"dhi"),"10",new String[]{"10","30","60","0"},new String[]{T("10 دقائق","10 min"),T("30 دقيقة","30 min"),T("ساعة","1 hour"),T("ثابت (لا يتغير)","Fixed")},true,false);
      toggle(g,T("إظهار سطر العدّاد","Show countdown line"),null,WidgetArt.pk(k,"cd"),true,false);
      toggle(g,T("إظهار الشروق","Show sunrise"),null,WidgetArt.pk(k,"sr"),true,false);
      toggle(g,T("إظهار الشريط العلوي (المدينة والساعة)","Show top bar (city and clock)"),null,WidgetArt.pk(k,"bar"),true,false);}
      action(g,T("إضافة هذه الويدجت للشاشة","Add this widget to the home screen"),null,()->{
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        if(Build.VERSION.SDK_INT>=26&&m.isRequestPinAppWidgetSupported())m.requestPinAppWidget(new ComponentName(c,W.KINDS[kk]),null,null);
        else Toast.makeText(c,T("اضغط مطولًا على الشاشة الرئيسية ثم اختر الويدجت","Long-press the home screen and pick the widget"),Toast.LENGTH_LONG).show();});
    }
  }
  // ---------- 6 general
  void secGeneral(){
    LinearLayout s=sec(T("اللغة والتاريخ","Language & date"),"🌐");
    choice(s,T("اللغة","Language"),"lang","ar",new String[]{"ar","en"},new String[]{"العربية","English"},false,true);
    choice(s,T("نظام التاريخ","Date system"),"datemode","both",new String[]{"both","greg","hijri"},new String[]{T("هجري وميلادي","Hijri & Gregorian"),T("ميلادي فقط","Gregorian only"),T("هجري فقط","Hijri only")},false,false);
    toggle(s,T("عرض المسافة إلى الكعبة في صفحة القبلة","Show distance to the Kaaba"),null,"qibla_dist",true,false);
  }
  void sec6(){
    LinearLayout s=sec(T("النسخ الاحتياطي والمزيد","Backup & more"),"⚙");
    action(s,T("نسخة احتياطية للإعدادات","Back up settings"),T("حفظ ملف JSON","Save a JSON file"),()->{
      Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"sali-backup.json");act.startActivityForResult(i,200);});
    action(s,T("استعادة الإعدادات من نسخة","Restore settings from backup"),null,()->{
      Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");act.startActivityForResult(i,201);});
    action(s,T("استعادة الإعدادات الافتراضية","Reset to defaults"),null,()->new U.B(act,th).setMessage(T("سيتم إرجاع كل الإعدادات للوضع الافتراضي. متأكد؟","All settings will be reset. Continue?"))
      .setPositiveButton(T("نعم","Yes"),(d,w)->{Dnd.end(c);Prefs.reset(c);Scheduler.refreshAll(c);act.recreate();}).setNegativeButton(T("لا","No"),null).show());
    action(s,T("حول التطبيق","About"),null,()->new U.B(act,th).setTitle("صَلِّ | SALI").setMessage(T(
      "الإصدار "+Updater.curName(c)+"\n\nتطبيق مواقيت صلاة عربي بسيط وسريع.\n\nهذا التطبيق مبني بالكامل بواسطة Instinct (مساعد ذكاء اصطناعي)، من التصميم إلى الكود.\n\nالأذان بصوت: سعد الغامدي، وأذان الفجر بصوت عبد الناصر حرك. ويمكن تنزيل أصوات أذان أخرى من موقع إسلام ويب، ومنها أذان ناصر القطامي.\n\nدعاء ما بعد الصلاة بصوت: الشيخ محمد متولي الشعراوي.\n\nالخط: 18 Khebrat Musamim.\n\nفكرة وتصميم: محمد عماره.\n\nأصوات الصلاة على النبي ﷺ وأيقونتها من مشروع ShafeeZekr للمطوّر Islam AlorabI (رخصة MIT):\nhttps://github.com/islamalorabi/ShafeeZekr\n\nMIT License\nCopyright (c) 2026 Islam AlorabI\n\nPermission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:\n\nThe above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.\n\nTHE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.\n\nالمواقيت محسوبة محليًا وهي تقريبية، راجع الجهة الرسمية في بلدك عند الحاجة.",
      "Version "+Updater.curName(c)+"\n\nA simple, fast Arabic prayer times app.\n\nThis app was built entirely by Instinct (an AI assistant), from design to code.\n\nAdhan recitations: Saad Al-Ghamdi, and the Fajr adhan by Abdelnaser Harak. More adhan sounds can be downloaded from islamweb, including Nasser Al-Qatami.\n\nPost-prayer du'a recitation: Sheikh Muhammad Metwalli Al-Sha'rawi.\n\nFont: 18 Khebrat Musamim.\n\nIdea and design: Mohamed Emara.\n\nSalawat sounds and icon are from the ShafeeZekr project by Islam AlorabI (MIT License):\nhttps://github.com/islamalorabi/ShafeeZekr\n\nMIT License\nCopyright (c) 2026 Islam AlorabI\n\nPermission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:\n\nThe above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.\n\nTHE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.\n\nTimes are calculated on-device and are approximate; check your local authority when needed."))
      .setPositiveButton(T("حسنًا","OK"),null).show());
    action(s,T("سياسة الخصوصية","Privacy policy"),null,()->new U.B(act,th).setTitle(T("سياسة الخصوصية","Privacy policy")).setMessage(T(
      "• التطبيق لا يجمع أي بيانات شخصية ولا يحتوي على أي إعلانات أو تتبع.\n• الاتصال بالإنترنت مستخدم لثلاثة أشياء فقط: جلب درجة الحرارة من خدمة Open-Meteo (يمكن إيقافه من الإعدادات)، ويُرسل لها خط العرض وخط الطول مقرّبين لخانتين عشريتين (حوالي كيلومتر)؛ وجلب التاريخ الهجري الرسمي من دار الإفتاء المصرية مرة واحدة في اليوم، ولا يُرسل لها أي بيانات عنك ولا موقعك. والتحقق من تحديثات التطبيق على جيتهوب مرة واحدة في اليوم، من غير أي بيانات عنك. بدون إنترنت يُحسب التاريخ على الجهاز.\n• الموقع يُستخدم داخل الهاتف لحساب المواقيت والقبلة.\n• كل الإعدادات محفوظة على هاتفك فقط وتُحذف عند إزالة التطبيق.\n• الأذونات: الموقع (اختياري)، الإشعارات، المنبهات الدقيقة، الإنترنت (للطقس والتاريخ الهجري والتحديثات).",
      "• The app collects no personal data and has no ads or tracking.\n• The Internet is used for three things only: fetching the temperature from Open-Meteo (can be turned off in Settings), which receives your latitude and longitude rounded to 2 decimals (about 1 km); and fetching the official Hijri date from Egypt's Dar al-Ifta once a day, which receives no location and no data about you. It is also used once a day to check GitHub for app updates, sending no data about you. Without internet the date is calculated on-device.\n• Location is used on-device to compute times and Qibla.\n• All settings are stored on your phone only and removed when you uninstall.\n• Permissions: location (optional), notifications, exact alarms, Internet (weather, Hijri date and updates)."))
      .setPositiveButton(T("حسنًا","OK"),null).show());
  }
}
