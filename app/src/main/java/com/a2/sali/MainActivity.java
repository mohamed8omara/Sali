package com.a2.sali;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.location.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
  FrameLayout content;LinearLayout nav;int tab=0;Handler h=new Handler(Looper.getMainLooper());
  HomeView home;QiblaView qibla;SettingsView settings;U.Th th;
  Runnable ticker=new Runnable(){public void run(){if(tab==0&&home!=null){try{home.tick();}catch(Exception e){}}h.postDelayed(this,1000);}};
  @Override protected void attachBaseContext(Context b){
    String l=b.getSharedPreferences("sali",0).getString("lang","ar");Locale loc=new Locale(l);
    Configuration cfg=new Configuration(b.getResources().getConfiguration());cfg.setLocale(loc);cfg.setLayoutDirection(loc);
    super.attachBaseContext(b.createConfigurationContext(cfg));
  }
  @Override protected void onCreate(Bundle s){
    Channels.ensure(this);
    super.onCreate(s);
    if(Prefs.s(this,"tz","").isEmpty()&&Prefs.b(this,"auto_loc",true)){} // default Cairo until GPS fix
    buildUi();
    startPermFlow();
    Scheduler.refreshAll(this);
  }
  // ---- permissions: one request at a time, in order, each answer recorded before the next step.
  // Asking twice in a row (or from onCreate) is why the first-run dialogs never appeared: Android keeps one
  // request in flight and silently drops the second, and a dropped request used to leave the asked flag set.
  static final int RC_LOC=300,RC_NOTIF=301;
  boolean asking=false;
  /** Starts the flow after onCreate returns, so the request lands while the window is up. */
  void startPermFlow(){h.post(this::askNext);}
  /** Explicit ask from Settings, when the user turns automatic location on. */
  void requestLocationNow(){
    if(asking)return;
    if(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){Prefs.put(this,"loc_asked2",false);h.post(this::askNext);return;}
    fetchLocation();
  }
  void askNext(){
    if(isFinishing()||isDestroyed())return;
    boolean locGranted=checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;
    if(locGranted&&!Prefs.b(this,"loc_asked2",false))Prefs.put(this,"loc_asked2",true); // granted outside the app
    if(!locGranted&&!Prefs.b(this,"loc_asked2",false)){
      if(!Prefs.b(this,"auto_loc",true)){Prefs.put(this,"loc_asked2",true);} // manual city: nothing to ask for
      else{ask(RC_LOC,new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION});return;}
    }
    if(Build.VERSION.SDK_INT>=33&&!Prefs.b(this,"notif_asked",false)&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
      ask(RC_NOTIF,new String[]{Manifest.permission.POST_NOTIFICATIONS});return;
    }
    afterPerms();
  }
  void ask(int code,String[] perms){asking=true;requestPermissions(perms,code);}
  /** A request the system dropped never calls back. One retry after the next resume keeps the flow alive. */
  void checkAskStuck(){if(asking){asking=false;h.post(this::askNext);}}
  /** Battery guide and exact alarms come after the runtime dialogs, never stacked on top of one. */
  void afterPerms(){
    boolean locOk=Prefs.b(this,"loc_asked2",false);
    boolean batDone=Prefs.b(this,"bat_asked",false)||SettingsView.batteryOk(this);
    if(locOk&&!batDone){Prefs.put(this,"bat_asked",true);
      h.postDelayed(()->{if(!isFinishing()&&!isDestroyed())SettingsView.batteryGuide(this,this::askExactAlarm);},1200);
    }else if(locOk&&batDone)askExactAlarm();
    if(Prefs.b(this,"auto_loc",true)&&locOk)fetchLocation();
  }
  /** One-time explanation, shown after the location and battery prompts so dialogs never stack. Also reachable from Settings. */
  void askExactAlarm(){
    if(Build.VERSION.SDK_INT<31||Scheduler.exactOk(this)||Prefs.b(this,"exact_asked",false))return;
    Prefs.put(this,"exact_asked",true);
    h.postDelayed(()->{
      if(isFinishing()||isDestroyed())return;
      new AlertDialog.Builder(this)
        .setTitle(Prefs.t(this,"دقة موعد الأذان","Adhan timing accuracy"))
        .setMessage(Prefs.t(this,"عشان يأتي الأذان في لحظته بالضبط، يحتاج صلّي إلى صلاحية \"المنبهات والتذكيرات\". بدونها قد يتأخر التنبيه عدة دقائق.","For the adhan to sound at the exact minute, SALI needs the \"Alarms & reminders\" permission. Without it alerts may be late by several minutes."))
        .setPositiveButton(Prefs.t(this,"السماح","Allow"),(d,w)->{try{startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception e){}})
        .setNegativeButton(Prefs.t(this,"لاحقًا","Later"),null).show();
    },2500);
  }
  void buildUi(){
    th=U.th(this);boolean ar=Prefs.ar(this);
    Window w=getWindow();w.setStatusBarColor(0);w.setNavigationBarColor(0);
    if(Build.VERSION.SDK_INT>=29){w.setNavigationBarContrastEnforced(false);w.setStatusBarContrastEnforced(false);}
    if(Build.VERSION.SDK_INT>=28)w.getAttributes().layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
    w.getDecorView().setSystemUiVisibility(barFlags());
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(th.bg);
    root.setLayoutDirection(ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
    root.setPadding(inL,0,inR,0);
    content=new FrameLayout(this);root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
    nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);nav.setPadding(0,U.dp(this,6),0,U.dp(this,6));
    nav.setBackground(navBg());
    int[] ic={Icons.HOME,Icons.COMPASS,Icons.GEAR};String[] lb={Prefs.t(this,"الرئيسية","Home"),Prefs.t(this,"القبلة","Qibla"),Prefs.t(this,"الإعدادات","Settings")};
    for(int i=0;i<3;i++){final int k=i;LinearLayout b=U.col(this);b.setGravity(Gravity.CENTER);b.setPadding(0,U.dp(this,4),0,U.dp(this,4));
      View a=new Icons.V(this,ic[i],26,i==tab?th.accent:th.sub,i==tab?th.accent:th.sub);TextView t=U.tv(this,th,lb[i],12,tab==i?th.accent:th.sub,tab==i);t.setGravity(Gravity.CENTER);
      b.addView(a);b.addView(t);b.setOnClickListener(v->showTab(k));Anim.press(b);nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
    root.addView(nav,new LinearLayout.LayoutParams(-1,-2));nav.setPadding(0,U.dp(this,6),0,U.dp(this,6)+inBot);
    root.setOnApplyWindowInsetsListener((v,in)->{int[] q=insetsOf(in);int ime=Math.max(0,in.getSystemWindowInsetBottom()-q[1]);
      if(q[0]!=inTop||q[1]!=inBot||q[2]!=inL||q[3]!=inR){inTop=q[0];inBot=q[1];inL=q[2];inR=q[3];nav.setPadding(0,U.dp(this,6),0,U.dp(this,6)+inBot);h.post(()->showTab(tab));}
      root.setPadding(inL,0,inR,ime);return in;});
    setContentView(root);showTab(tab);root.requestApplyInsets();
  }
  @Override public void onBackPressed(){if(tab==2&&SettingsView.adhanPage>=0){SettingsView.adhanPage=-1;SettingsView.scrollY=0;showTab(2);}else if(tab==2&&SettingsView.prayerPage>=0){SettingsView.prayerPage=-1;SettingsView.scrollY=0;showTab(2);}else if(tab==2&&SettingsView.page>=0){SettingsView.page=-1;SettingsView.scrollY=0;showTab(2);}else super.onBackPressed();}
  int inTop,inBot,inL,inR;
  int[] insetsOf(WindowInsets in){
    int t,b,l,r;
    if(Build.VERSION.SDK_INT>=30){android.graphics.Insets i=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());t=i.top;b=i.bottom;l=i.left;r=i.right;}
    else{t=in.getStableInsetTop();b=in.getStableInsetBottom();l=in.getStableInsetLeft();r=in.getStableInsetRight();
      if(Build.VERSION.SDK_INT>=28&&in.getDisplayCutout()!=null){android.view.DisplayCutout dc=in.getDisplayCutout();t=Math.max(t,dc.getSafeInsetTop());l=Math.max(l,dc.getSafeInsetLeft());r=Math.max(r,dc.getSafeInsetRight());}}
    return new int[]{t,b,l,r};
  }
  int barFlags(){
    int fl=View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
    boolean lightStatus=!th.dark; // 1.12.0: the page colour decides the bar icons, not the scene phase
    if(lightStatus)fl|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
    if(!th.dark&&Build.VERSION.SDK_INT>=26)fl|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
    return fl;
  }
  void showTab(int t){
    if(tab!=t)SettingsView.stopPreview(); // a preview belongs to the page it was started on
    if(qibla!=null)qibla.stop();tab=t;content.removeAllViews();
    int acc=t==0?th.accentHome:th.accent,dim=th.sub;
    nav.setBackground(navBg());
    for(int i=0;i<nav.getChildCount();i++){LinearLayout b=(LinearLayout)nav.getChildAt(i);TextView l=(TextView)b.getChildAt(1);l.setTextColor(i==t?acc:dim);((Icons.V)b.getChildAt(0)).col=i==t?acc:dim;((Icons.V)b.getChildAt(0)).acc=i==t?acc:dim;b.getChildAt(0).invalidate();l.setTypeface(i==t?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);}
    getWindow().getDecorView().setSystemUiVisibility(barFlags());
    int cw=Math.min(getResources().getDisplayMetrics().widthPixels,U.dp(this,640));FrameLayout.LayoutParams wide=new FrameLayout.LayoutParams(cw,-1,Gravity.CENTER_HORIZONTAL);
    // 2.2.9: a page arrives with a short fade and rise instead of appearing
    if(t==0){home=new HomeView(this);View v=home.build();content.addView(v);Anim.page(v);}
    else if(t==1){qibla=new QiblaView(this);View v=qibla.build();content.addView(v,wide);Anim.page(v);qibla.start();}
    else{settings=new SettingsView(this);View v=settings.build();content.addView(v,wide);Anim.page(v);}
  }
  /** The bar's surface: the card colour with a hairline of gold along the top edge. */
  GradientDrawable navBg(){
    // 2.2.9: the bar is glass now — the card colour, mostly see-through, so the page shows a little through it
    GradientDrawable g=new GradientDrawable();g.setColor(U.alpha(th.card,th.dark?0xE6:0xEE));
    g.setStroke(Math.max(1,U.dp(this,1)),U.alpha(th.gold,th.dark?0x3D:0x30));
    return g;
  }
  void openSettings(){showTab(2);}
  void rebuildAll(){recreate();}
  @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);}
  @Override protected void onResume(){super.onResume();if(getIntent()!=null&&getIntent().getBooleanExtra("refresh_loc",false)){getIntent().removeExtra("refresh_loc");fetchLocation();Weather.refreshIfNeeded(this,true);}h.post(ticker);if(tab==1&&qibla!=null)qibla.start();if(tab==0&&home!=null)home.recompute();if(tab==2&&settings!=null)settings.refresh();Scheduler.refreshAll(this);Updater.autoCheck(this);if(asking)h.postDelayed(this::checkAskStuck,1500);}
  @Override protected void onPause(){super.onPause();h.removeCallbacks(ticker);if(qibla!=null)qibla.stop();SettingsView.stopPreview();}
  // ---- location
  void fetchLocation(){
    boolean coarse=checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;
    boolean fine=checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;
    if(!coarse)return; // no permission: the queue asks, or Settings offers the toggle
    try{
      LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);Location best=null;
      // 2.2.8: a stored fix is only a hint. A reading older than ten minutes is not this place any more —
      // he saw 28.70/22.46 (the western desert) instead of Tanta, which is what an old network fix does.
      long oldest=System.currentTimeMillis()-10*60000L;
      for(String p:lm.getProviders(true)){
        if(LocationManager.GPS_PROVIDER.equals(p)&&!fine)continue;
        try{Location l=lm.getLastKnownLocation(p);
          if(l==null||l.getTime()<oldest)continue;                       // too old to trust
          if(best==null||l.getTime()>best.getTime())best=l;}
        catch(SecurityException ignored){} // Approximate-location users may not access GPS.
      }
      if(best!=null)applyLocation(best);
      LocationListener ll=new LocationListener(){public void onLocationChanged(Location l){applyLocation(l);}
        public void onStatusChanged(String p,int s,Bundle b){}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){}};
      // 2.2.8: ask GPS first when we are allowed to, the network provider second
      String[] order=fine?new String[]{LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER}:new String[]{LocationManager.NETWORK_PROVIDER};
      // 2.2.8: ask every provider we may use, so the freshest fix wins instead of whichever answered first
      for(String p:order){
        try{if(lm.isProviderEnabled(p))lm.requestSingleUpdate(p,ll,Looper.getMainLooper());}
        catch(SecurityException ignored){}
      }
      if(best==null&&lm.getProviders(true).isEmpty())Toast.makeText(this,Prefs.t(this,"فعّل خدمة الموقع في الهاتف أو اختر مدينتك يدويًا","Turn on location or choose a city manually"),Toast.LENGTH_LONG).show();
    }catch(Exception e){android.util.Log.w("SALI","Location lookup failed",e);}
  }
  void applyLocation(Location l){
    if(!Prefs.b(this,"auto_loc",true))return;
    Prefs.put(this,"lat",l.getLatitude());Prefs.put(this,"lng",l.getLongitude());Prefs.put(this,"tz",TimeZone.getDefault().getID());
    Cities.City c=Cities.nearest(l.getLatitude(),l.getLongitude());
    // 2.2.7: a raw pair of coordinates is not a place name. When the fix is far from every city in the
    // table the header says «موقعك الحالي» and he picks his city in Settings.
    String name=c!=null?(Prefs.ar(this)?c.ar:c.en):Prefs.t(this,"موقعك الحالي","Current location");
    Prefs.put(this,"city",name);Prefs.put(this,"city_auto",true);
    Scheduler.refreshAll(this);
    if(tab==0&&home!=null)home.recompute();if(tab==2&&settings!=null)settings.refresh();
  }
  @Override public void onRequestPermissionsResult(int rc,String[] p,int[] g){
    asking=false;
    if(rc==RC_LOC){
      Prefs.put(this,"loc_asked2",true); // answered, granted or refused: never ask again on its own
      if(g.length==0||g[0]!=PackageManager.PERMISSION_GRANTED)Toast.makeText(this,Prefs.t(this,"تم رفض إذن الموقع. اختر مدينتك يدويًا من الإعدادات.","Location denied. Choose a city in Settings."),Toast.LENGTH_LONG).show();
      h.post(this::askNext);
    }else if(rc==RC_NOTIF){Prefs.put(this,"notif_asked",true);h.post(this::askNext);}
  }
  // ---- file results
  @Override protected void onActivityResult(int rc,int res,Intent d){
    super.onActivityResult(rc,res,d);if(res!=RESULT_OK||d==null||d.getData()==null)return;Uri u=d.getData();
    try{
      if(rc>=100&&rc<106){
        try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception e){}
        int i=rc-100;Prefs.put(this,"cust_"+i,u.toString());Prefs.put(this,"snd_"+i,"custom");
        Toast.makeText(this,Prefs.t(this,"تم اختيار الملف","File selected"),Toast.LENGTH_SHORT).show();if(settings!=null)settings.refresh();
      }else if(rc==200){OutputStream o=getContentResolver().openOutputStream(u);o.write(Prefs.export(this).getBytes("UTF-8"));o.close();
        Toast.makeText(this,Prefs.t(this,"تم حفظ النسخة الاحتياطية","Backup saved"),Toast.LENGTH_SHORT).show();}
      else if(rc==201){InputStream in=getContentResolver().openInputStream(u);ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)b.write(buf,0,n);in.close();
        boolean ok=Prefs.importJson(this,b.toString("UTF-8"));Toast.makeText(this,ok?Prefs.t(this,"تمت استعادة الإعدادات","Settings restored"):Prefs.t(this,"الملف غير صالح","Invalid file"),Toast.LENGTH_SHORT).show();
        if(ok){Scheduler.refreshAll(this);recreate();}}
    }catch(Exception e){Toast.makeText(this,Prefs.t(this,"حدث خطأ","Error"),Toast.LENGTH_SHORT).show();}
  }
}
