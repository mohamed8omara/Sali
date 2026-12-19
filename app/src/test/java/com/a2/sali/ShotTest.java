package com.a2.sali;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class ShotTest {
  static int H=2340;
  void shot(Activity a,String name) throws Exception{
    View v=a.getWindow().getDecorView();int w=a.getResources().getDisplayMetrics().widthPixels,h=H;
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
    v.layout(0,0,w,h);
    Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  static void putv(Context c,String k,String v){android.content.SharedPreferences.Editor e=c.getSharedPreferences("sali",0).edit();
    if(v.equals("true")||v.equals("false"))e.putBoolean(k,v.equals("true"));else if(v.matches("-?\\d+")&&!k.equals("tz"))e.putInt(k,Integer.parseInt(v));else e.putString(k,v);e.commit();}
  void run(String name,String prefs,int tab) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    for(String kv:prefs.split(";")){if(kv.isEmpty())continue;String[] p=kv.split("=");putv(c,p[0],p[1]);}
    c.getSharedPreferences("sali",0).edit().putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(tab);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(a,name);
  }
  @Test public void home() throws Exception{run("home_dark","theme=dark;scene=night",0);}
  @Test public void homeDawn() throws Exception{run("home_dawn","theme=light;scene=dawn",0);}
  @Test public void homeDay() throws Exception{run("home_day","theme=light;scene=day",0);}
  @Test public void homeSunset() throws Exception{run("home_sunset","theme=dark;scene=sunset",0);}
  @Test public void homeLight() throws Exception{run("home_light","theme=light",0);}
  /** 1.11.3: the home screen with a real weather reading, in both themes and in English. */
  static void putWeather(Context c){
    android.content.SharedPreferences.Editor e=c.getSharedPreferences("sali",0).edit();
    e.putLong("wx_c",Double.doubleToLongBits(24.4));e.putInt("wx_code",2);
    e.putLong("wx_max",Double.doubleToLongBits(27.1));e.putLong("wx_min",Double.doubleToLongBits(15.2));
    e.putLong("wx_time",System.currentTimeMillis());e.commit();
  }
  void weatherRun(String name,String prefs) throws Exception{
    new File("/tmp/shots").mkdirs();H=2700;
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    for(String kv:prefs.split(";")){if(kv.isEmpty())continue;String[] p=kv.split("=");putv(c,p[0],p[1]);}
    c.getSharedPreferences("sali",0).edit().putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    putWeather(c);
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(a,name);
  }
  @Test public void homeWeather() throws Exception{weatherRun("home_weather","theme=light;scene=day;lang=ar;num=ar");}
  @Test public void homeWeatherDark() throws Exception{weatherRun("home_weather_dark","theme=dark;scene=night;lang=ar;num=ar");}
  @Test public void homeWeatherEnglish() throws Exception{weatherRun("home_weather_en","theme=light;scene=day;lang=en;num=en");}
  @Test public void qibla() throws Exception{run("qibla_dark","theme=dark",1);}
  @Test public void settings() throws Exception{run("settings_dark","theme=dark",2);}
  @Test public void settingsAlertsBottom() throws Exception{H=2700;SettingsView.page=1;SettingsView.prayerPage=-1;SettingsView.scrollY=2400;
    try{run("settings_alerts_bottom","theme=dark;accent=blue",2);}finally{SettingsView.page=-1;SettingsView.scrollY=0;H=2340;}}
  @Test public void settingsTimesPage() throws Exception{H=2700;SettingsView.page=0;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    try{run("settings_times","theme=dark;accent=green",2);}finally{SettingsView.page=-1;H=2340;}}
  @Test public void settingsRootLight() throws Exception{H=2340;SettingsView.page=-1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    try{run("settings_root_light","theme=light",2);}finally{SettingsView.page=-1;H=2340;}}
  @Test public void settingsAlertsCard() throws Exception{H=2700;SettingsView.page=1;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    try{run("settings_alerts","theme=dark;accent=blue",2);}finally{SettingsView.page=-1;H=2340;}}
  @Test public void settingsPrayerPage() throws Exception{H=2700;SettingsView.page=1;SettingsView.prayerPage=0;SettingsView.scrollY=0;
    try{run("settings_prayer","theme=dark;accent=blue",2);}finally{SettingsView.prayerPage=-1;SettingsView.page=-1;H=2340;}}
  @Test public void settingsPrayerPageLight() throws Exception{H=2700;SettingsView.page=1;SettingsView.prayerPage=2;SettingsView.scrollY=0;
    try{run("settings_prayer_light","theme=light",2);}finally{SettingsView.prayerPage=-1;SettingsView.page=-1;H=2340;}}
  @Test public void settingsOpen() throws Exception{H=3300;SettingsView.open.add("ad0");SettingsView.scrollY=1000;run("settings_open","theme=light;presnd_3=old",2);}
  void wshot(String name,String prefs) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    for(String kv:prefs.split(";")){if(kv.isEmpty())continue;String[] p=kv.split("=");putv(c,p[0],p[1]);}
    Bitmap b=WidgetArt.render(c);
    Bitmap o=Bitmap.createBitmap(b.getWidth()+80,b.getHeight()+80,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(o);
    Paint pt=new Paint();pt.setShader(new LinearGradient(0,0,o.getWidth(),o.getHeight(),0xFF7FB2E5,0xFF2A5E9E,Shader.TileMode.CLAMP));cv.drawRect(0,0,o.getWidth(),o.getHeight(),pt);
    cv.drawBitmap(b,40,40,null);
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/"+name+".png")){o.compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void widgetDhikrLong() throws Exception{
    WidgetArt.forceDh=5;wshot("widget_dhikr_ar_long","theme=dark");
    WidgetArt.forceDh=12;wshot("widget_dhikr_en_long","lang=en");
    WidgetArt.forceDh=-1;
  }
  @Test public void widgetAr() throws Exception{wshot("widget_ar","theme=dark");}
  @Test public void widgetWk() throws Exception{wshot("widget_wk_wed","theme=dark");}
  @Test public void widgetEn() throws Exception{wshot("widget_en","lang=en;theme=dark");}
  @Test public void widgetArEnDigits() throws Exception{wshot("widget_ar_latin","num=en");}
  @Test public void widgetEnArDigits() throws Exception{wshot("widget_en_arabicdigits","lang=en;num=ar;accent=gold");}
  @Test public void dialog() throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("theme","dark").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(2);
    new U.B(a).setTitle("الفجر").setSingleChoiceItems(new String[]{"أذان الغامدي","أذان حرك","نغمة 1","ملف من الهاتف"},1,null).setNegativeButton("إغلاق",null).show();
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    View v=a.getWindow().getDecorView();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,H);
    Bitmap b=Bitmap.createBitmap(1080,H,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);v.draw(cv);
    android.app.AlertDialog dd=(android.app.AlertDialog)org.robolectric.shadows.ShadowDialog.getLatestDialog();
    View dv=dd.getWindow().getDecorView();dv.measure(View.MeasureSpec.makeMeasureSpec(900,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.AT_MOST));dv.layout(0,0,dv.getMeasuredWidth(),dv.getMeasuredHeight());
    android.widget.TextView tt=dv.findViewById(android.R.id.title);if(tt==null)tt=dv.findViewById(a.getResources().getIdentifier("alertTitle","id","android"));
    System.out.println("TITLE view="+(tt!=null?tt.getText()+" color="+Integer.toHexString(tt.getCurrentTextColor())+" vis="+tt.getVisibility()+" w="+tt.getMeasuredWidth()+" h="+tt.getMeasuredHeight():"null"));
    cv.save();cv.translate(90,700);dv.draw(cv);cv.restore();
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/dialog_dark.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void scenes() throws Exception{
    new File("/tmp/shots").mkdirs();
    Bitmap all=Bitmap.createBitmap(1080*2+20,1210*2+20,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(all);cv.drawColor(0xFF222222);
    for(int ph=0;ph<4;ph++){Bitmap b=Scene.render(1080,1210,ph);cv.drawBitmap(b,(ph%2)*1100,(ph/2)*1230,null);
      try(FileOutputStream f=new FileOutputStream("/tmp/shots/scene"+ph+".png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}}
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/scenes.png")){Bitmap.createScaledBitmap(all,1100,1230,true).compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void schedule() throws Exception{
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putInt("pre_0",15).putInt("pa_0",10).putInt("af_0",20).putBoolean("dnd_on_0",true).commit();
    java.util.List<Scheduler.Ev> l=Scheduler.events(c);
    int pre=0,ad=0,pa=0,af=0,de=0;for(Scheduler.Ev e:l){if(e.type==0)pre++;if(e.type==1)ad++;if(e.type==2)pa++;if(e.type==3)af++;if(e.type==4)de++;}
    System.out.println("EVENTS total="+l.size()+" pre="+pre+" adhan="+ad+" postAdhan="+pa+" after="+af+" dndEnd="+de);
    for(int i=1;i<l.size();i++)org.junit.Assert.assertTrue(l.get(i).t>=l.get(i-1).t);
    Scheduler.scheduleNext(c);
    android.app.AlarmManager am=(android.app.AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    org.robolectric.shadows.ShadowAlarmManager.ScheduledAlarm a=org.robolectric.Shadows.shadowOf(am).getNextScheduledAlarm();
    org.junit.Assert.assertNotNull(a);
    System.out.println("NEXT ALARM in min: "+(a.triggerAtTime-System.currentTimeMillis())/60000);
    // simulate firing of the alarm: receiver must not crash and must schedule the next one
    android.content.Intent in=new android.content.Intent(c,AlarmReceiver.class).putExtra("type",1).putExtra("idx",0).putExtra("t",System.currentTimeMillis());
    new AlarmReceiver().onReceive(c,in);
    android.content.Intent started=org.robolectric.Shadows.shadowOf((android.app.Application)c).getNextStartedService();
    System.out.println("SERVICE STARTED: "+(started!=null?started.getComponent().getShortClassName()+" type="+started.getIntExtra("type",-1):"none"));
    org.junit.Assert.assertNotNull(started);
    // run the alert service itself
    org.robolectric.android.controller.ServiceController<AlertService> sc=Robolectric.buildService(AlertService.class,started).create().startCommand(0,1);
    System.out.println("ALERT SERVICE RAN OK");
  }
  @Test public void english() throws Exception{run("home_en","theme=light;lang=en;style=grid",0);}

  @Test public void settingsSalawat() throws Exception{H=4200;SettingsView.open.clear();SettingsView.scrollY=0;run("settings_salawat","theme=dark;sal_on=true;sal_int=15;sal_q_on=true",2);}
  @Test public void settingsWidgets() throws Exception{H=4600;SettingsView.open.clear();SettingsView.open.add("wgc0");SettingsView.open.add("homeapp");SettingsView.scrollY=0;run("settings_widgets","theme=light",2);}
  @Test public void widgets4() throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    putv(c,"wx_c","0");c.getSharedPreferences("sali",0).edit().putLong("wx_c",Double.doubleToLongBits(24.4)).putLong("wx_time",System.currentTimeMillis()).commit();
    putv(c,"wg_small_col","3");putv(c,"wg_medium_col","12");putv(c,"wg_medium_dk","false");putv(c,"wg_large_col","15");putv(c,"wg_large_dk","false");putv(c,"wg_day_col","6");
    putv(c,"wg_large_dh","true");putv(c,"wg_medium_dh","true");
    int[][] sz={{250,330},{110,110},{250,110},{250,250},{180,110},{320,420}};int[] kk={0,1,2,3,1,0};
    Bitmap o=Bitmap.createBitmap(2400,1600,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(o);Paint pt=new Paint();pt.setShader(new LinearGradient(0,0,2400,1600,0xFF7FB2E5,0xFF2A5E9E,Shader.TileMode.CLAMP));cv.drawRect(0,0,2400,1600,pt);
    int x=20,y=20,rowH=0;
    for(int i=0;i<sz.length;i++){Bitmap b=WidgetArt.render(c,kk[i],sz[i][0],sz[i][1]);float sc=0.8f;int w=(int)(b.getWidth()*sc),h=(int)(b.getHeight()*sc);
      if(x+w>2400){x=20;y+=rowH+20;rowH=0;}cv.drawBitmap(Bitmap.createScaledBitmap(b,w,h,true),x,y,null);x+=w+20;rowH=Math.max(rowH,h);
      try(FileOutputStream f=new FileOutputStream("/tmp/shots/w4_"+i+".png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}}
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/widgets4.png")){Bitmap.createScaledBitmap(o,1600,1067,true).compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void salawatLogic() throws Exception{
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("sal_on",true).putInt("sal_int",5).putInt("sal_qs",0).putInt("sal_qe",1439).commit();
    long now=System.currentTimeMillis();long n=Salawat.outOfQuiet(c,now);
    org.junit.Assert.assertTrue(Salawat.minOfDay(c,n)>=1439||Salawat.minOfDay(c,n)==0&&false||!Salawat.inQuiet(c,n));
    org.junit.Assert.assertEquals(24.4,Weather.parse("{\"current\":{\"temperature_2m\":24.4}}"),0.001);
    c.getSharedPreferences("sali",0).edit().clear().putBoolean("sal_on",true).putInt("sal_int",5).putBoolean("sal_q_on",false).commit();
    int cnt=0;for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Salawat.SALAWAT)cnt++;org.junit.Assert.assertEquals(1,cnt);
    int fr=0;for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Salawat.FRI_AM)fr++;org.junit.Assert.assertTrue(fr>=1);
    Ongoing.update(c);
  }

  void full(String name,String prefs,String... open) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    for(String kv:prefs.split(";")){if(kv.isEmpty())continue;String[] p=kv.split("=");putv(c,p[0],p[1]);}
    putv(c,"loc_asked","true");putv(c,"auto_loc","false");
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    SettingsView.open.clear();for(String o:open)SettingsView.open.add(o);
    SettingsView sv=new SettingsView((MainActivity)a);View v=sv.build();
    android.widget.ScrollView scr=(android.widget.ScrollView)v;View ch=scr.getChildAt(0);
    ch.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
    int h=ch.getMeasuredHeight();ch.layout(0,0,1080,h);
    Bitmap b=Bitmap.createBitmap(1080,h,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);cv.drawColor(U.th(a).bg);ch.draw(cv);
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void fullSalawat() throws Exception{full("full_salawat","theme=dark;sal_on=true;sal_int=7;h_dark=true");}
  @Test public void fullWidgets() throws Exception{full("full_widgets","theme=light","wgc1","homeapp");}

  @Test public void vertical() throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    Bitmap o=Bitmap.createBitmap(1700,820,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(o);cv.drawColor(0xFF555555);
    int x=20;
    for(int i=0;i<4;i++){
      c.getSharedPreferences("sali",0).edit().clear().commit();
      if(i==1)putv(c,"wg_vert_dm","hijri");if(i==2){c.getSharedPreferences("sali",0).edit().putString("wg_vert_tg","1").commit();c.getSharedPreferences("sali",0).edit().putString("wg_vert_hf","24").commit();}if(i==3){putv(c,"wg_vert_bgm","palette");c.getSharedPreferences("sali",0).edit().putString("wg_vert_tg","3").commit();putv(c,"lang","en");}
      Bitmap b=WidgetArt.render(c,4,i==3?160:110,i==3?200:250);Bitmap sb=Bitmap.createScaledBitmap(b,(int)(b.getWidth()*0.9),(int)(b.getHeight()*0.9),true);cv.drawBitmap(sb,x,20,null);x+=sb.getWidth()+30;
      try(FileOutputStream f=new FileOutputStream("/tmp/shots/vert"+i+".png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
    }
    try(FileOutputStream f=new FileOutputStream("/tmp/shots/vert_all.png")){o.compress(Bitmap.CompressFormat.PNG,100,f);}
  }
  @Test public void pages() throws Exception{
    SettingsView.page=-1;H=2340;run("set_main","theme=dark",2);
    SettingsView.page=2;run("set_salawat_page","theme=dark;sal_on=true;sal_int=15",2);
    SettingsView.page=4;run("set_widgets_page","theme=dark",2);
    SettingsView.page=-1;
  }

  void insetShot(String name,String prefs,int tab,int page) throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().commit();
    for(String kv:prefs.split(";")){if(kv.isEmpty())continue;String[] p=kv.split("=");putv(c,p[0],p[1]);}
    putv(c,"loc_asked","true");putv(c,"auto_loc","false");
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    MainActivity m=(MainActivity)a;m.inTop=100;m.inBot=63;SettingsView.page=page;
    m.nav.setPadding(0,U.dp(a,6),0,U.dp(a,6)+63);m.showTab(tab);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(a,name);SettingsView.page=-1;
  }
  @Test public void insetsHome() throws Exception{H=2340;insetShot("in_home","theme=dark;scene=night",0,-1);}
  @Test public void insetsQibla() throws Exception{H=2340;insetShot("in_qibla","theme=dark",1,-1);}
  @Test public void insetsSettings() throws Exception{H=2340;insetShot("in_settings","theme=dark",2,-1);}
  @Test public void insetsSalawat() throws Exception{H=2340;insetShot("in_salawat","theme=dark;sal_on=true",2,2);}
  @Test @Config(sdk=34,qualifiers="w800dp-h1280dp-xhdpi") public void tabletQibla() throws Exception{H=2560;insetShot("in_tablet_qibla","theme=dark",1,-1);}
  @Test @Config(sdk=34,qualifiers="w360dp-h640dp-xhdpi") public void smallHome() throws Exception{H=1280;insetShot("in_small_home","theme=light;scene=day",0,-1);}
  @Test public void iconShot() throws Exception{
    new File("/tmp/shots").mkdirs();
    Context c=org.robolectric.RuntimeEnvironment.getApplication();
    android.graphics.drawable.Drawable d=c.getResources().getDrawable(R.mipmap.ic_launcher,null);
    Bitmap b=Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);cv.drawColor(Color.GRAY);
    d.setBounds(0,0,432,432);d.draw(cv);
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/in_icon.png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
}
