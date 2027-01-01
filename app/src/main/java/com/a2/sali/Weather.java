package com.a2.sali;
import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.Calendar;
import java.util.Locale;
/** Weather from Open-Meteo (free, no key): the current conditions and today's outlook.
 *  1.11.3: the reading carries the WMO weather code and today's high and low as well as the temperature,
 *  so the home screen can show the condition and its glyph. Only the location rounded to two decimals is
 *  sent. Everything is cached on the device: with no internet the last reading is shown until it is three
 *  hours old, and nothing here ever blocks the screen. */
public class Weather {
  static volatile boolean busy=false;
  static boolean on(Context c){return Prefs.b(c,"w_temp_on",true);}
  /** How long a reading stays usable. */
  static final long FRESH=3*3600000L;
  static boolean fresh(Context c){
    if(!on(c))return false;
    long t=Prefs.sp(c).getLong("wx_time",0);
    return t!=0&&System.currentTimeMillis()-t<=FRESH;
  }
  static double num(Context c,String k){return Double.longBitsToDouble(Prefs.sp(c).getLong(k,Double.doubleToLongBits(Double.NaN)));}
  static void put(Context c,String k,double v){Prefs.sp(c).edit().putLong(k,Double.doubleToLongBits(v)).commit();}
  /** text like 24° (or 75°F) or null when disabled / no fresh value (older than 3 hours) */
  static String text(Context c){
    if(!fresh(c))return null;
    double v=num(c,"wx_c");if(Double.isNaN(v))return null;
    return temp(c,v);
  }
  static String temp(Context c,double v){
    boolean f=Prefs.s(c,"w_unit","c").equals("f");double x=f?v*9/5+32:v;
    return Engine.digits(c,Math.round(x)+"\u00B0"+(f?"F":""));
  }
  /** WMO code of the current conditions, or -1 when there is no fresh reading. */
  static int code(Context c){return fresh(c)?Prefs.i(c,"wx_code",-1):-1;}
  /** «العظمى 22° · الصغرى 14°» for today, or null when the reading has no outlook. */
  static String highLow(Context c){
    if(!fresh(c))return null;
    double hi=num(c,"wx_max"),lo=num(c,"wx_min");
    if(Double.isNaN(hi)||Double.isNaN(lo))return null;
    return Prefs.t(c,"العظمى ","High ")+temp(c,hi)+Prefs.t(c," · الصغرى "," · Low ")+temp(c,lo);
  }
  /** The condition in words, or null when there is no fresh reading. */
  static String desc(Context c){int k=code(c);return k<0?null:label(c,k);}
  /** 2.3.2: «صافي في طنطا» — the condition with the city the app is set to, so the line names the place
   *  instead of leaving the reader to guess it. The city is the same one the header and the card show. */
  static String sentence(Context c){
    String d=desc(c);if(d==null)return null;
    return d+Prefs.t(c," في "," in ")+Engine.city(c);
  }
  /** A WMO weather code as a short phrase in the app's language. */
  static String label(Context c,int k){
    String ar,en;
    if(k==0){ar="صافي";en="Clear";}
    else if(k==1){ar="صافي غالبًا";en="Mostly clear";}
    else if(k==2){ar="غائم جزئيًا";en="Partly cloudy";}
    else if(k==3){ar="غائم";en="Overcast";}
    else if(k==45||k==48){ar="شبورة";en="Fog";}
    else if(k==51||k==53||k==55){ar="رذاذ";en="Drizzle";}
    else if(k==56||k==57){ar="رذاذ متجمد";en="Freezing drizzle";}
    else if(k==61||k==63||k==65){ar="مطر";en="Rain";}
    else if(k==66||k==67){ar="مطر متجمد";en="Freezing rain";}
    else if(k==71||k==73||k==75||k==77){ar="ثلج";en="Snow";}
    else if(k==80||k==81||k==82){ar="زخات مطر";en="Rain showers";}
    else if(k==85||k==86){ar="زخات ثلج";en="Snow showers";}
    else if(k==95){ar="عاصفة رعدية";en="Thunderstorm";}
    else if(k==96||k==99){ar="عاصفة رعدية ببرد";en="Thunderstorm with hail";}
    else {ar="طقس";en="Weather";}
    return Prefs.t(c,ar,en);
  }
  /** The glyph that matches a code; drawn by Icons so it follows the theme colours. */
  static int icon(int k){
    if(k==0||k==1)return Icons.WX_SUN;
    if(k==2)return Icons.WX_PARTLY;
    if(k==3)return Icons.WX_CLOUD;
    if(k==45||k==48)return Icons.WX_FOG;
    if((k>=51&&k<=67)||(k>=80&&k<=82))return Icons.WX_RAIN;
    if((k>=71&&k<=77)||k==85||k==86)return Icons.WX_SNOW;
    if(k>=95)return Icons.WX_STORM;
    return Icons.WX_PARTLY;
  }
  /** When the reading was taken, as a short line for Settings. */
  static String updated(Context c){
    long t=Prefs.sp(c).getLong("wx_time",0);
    if(t==0)return Prefs.t(c,"لسه ما اتجابش","Not fetched yet");
    Calendar k=Calendar.getInstance(Engine.tz(c));k.setTimeInMillis(t);
    boolean h24=Prefs.b(c,"h24",false);int h=k.get(Calendar.HOUR_OF_DAY),mi=k.get(Calendar.MINUTE);
    String hm=h24?String.format(Locale.US,"%02d:%02d",h,mi):String.format(Locale.US,"%d:%02d",(h%12==0?12:h%12),mi)+(h>=12?" PM":" AM");
    return Prefs.t(c,"آخر تحديث ","Updated ")+Engine.digits(c,hm);
  }
  static void refreshIfNeeded(final Context ctx,final boolean force){
    final Context c=ctx.getApplicationContext();
    if(!on(c)||busy)return;
    long last=Prefs.sp(c).getLong("wx_try",0);long now=System.currentTimeMillis();
    if(!force&&now-last<30*60000L)return;
    busy=true;Prefs.sp(c).edit().putLong("wx_try",now).commit();
    new Thread(()->{
      HttpURLConnection h=null;
      try{
        double lat=Math.round(Engine.lat(c)*100)/100.0,lng=Math.round(Engine.lng(c)*100)/100.0;
        URL u=new URL(String.format(Locale.US,"https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
          +"&current=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min"
          +"&timezone=auto&forecast_days=1",lat,lng));
        h=(HttpURLConnection)u.openConnection();h.setConnectTimeout(8000);h.setReadTimeout(8000);h.setRequestProperty("User-Agent","SALI-prayer-app");
        if(h.getResponseCode()==200){
          BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream(),"UTF-8"));StringBuilder sb=new StringBuilder();String l;while((l=r.readLine())!=null)sb.append(l);r.close();
          Reading rd=read(sb.toString());
          if(rd!=null&&!Double.isNaN(rd.now)){
            android.content.SharedPreferences.Editor e=Prefs.sp(c).edit();
            e.putLong("wx_c",Double.doubleToLongBits(rd.now));
            e.putInt("wx_code",rd.code);
            if(!Double.isNaN(rd.hi))e.putLong("wx_max",Double.doubleToLongBits(rd.hi));
            if(!Double.isNaN(rd.lo))e.putLong("wx_min",Double.doubleToLongBits(rd.lo));
            e.putLong("wx_time",System.currentTimeMillis());e.commit();
            W.updateAll(c);Ongoing.update(c);
          }
        }
      }catch(Exception e){}finally{if(h!=null)h.disconnect();busy=false;}
    }).start();
  }
  /** One reading of the Open-Meteo answer: current temperature and code, today's high and low. */
  static final class Reading{double now=Double.NaN,hi=Double.NaN,lo=Double.NaN;int code=-1;}
  /** The current temperature alone, kept for the callers and tests that only want the number. */
  static double parse(String js){Reading r=read(js);return r==null?Double.NaN:r.now;}
  static Reading read(String js){
    try{
      org.json.JSONObject o=new org.json.JSONObject(js);
      Reading r=new Reading();
      org.json.JSONObject cur=o.optJSONObject("current");
      if(cur!=null){r.now=cur.optDouble("temperature_2m",Double.NaN);r.code=cur.optInt("weather_code",-1);}
      org.json.JSONObject d=o.optJSONObject("daily");
      if(d!=null){
        org.json.JSONArray mx=d.optJSONArray("temperature_2m_max"),mn=d.optJSONArray("temperature_2m_min");
        if(mx!=null&&mx.length()>0)r.hi=mx.optDouble(0,Double.NaN);
        if(mn!=null&&mn.length()>0)r.lo=mn.optDouble(0,Double.NaN);
        org.json.JSONArray dc=d.optJSONArray("weather_code");
        if(r.code<0&&dc!=null&&dc.length()>0)r.code=dc.optInt(0,-1);
      }
      if(Double.isNaN(r.now))return null;
      return r;
    }catch(Exception e){return null;}
  }
}
