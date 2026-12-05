package com.instinct.sali;
import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.Locale;
/** Current temperature from Open-Meteo (free, no key). Only rounded coordinates are sent. Offline-safe. */
public class Weather {
  static volatile boolean busy=false;
  static boolean on(Context c){return Prefs.b(c,"w_temp_on",true);}
  /** text like 24° (or 75°F) or null when disabled / no fresh value (older than 3 hours) */
  static String text(Context c){
    if(!on(c))return null;
    long t=Prefs.sp(c).getLong("wx_time",0);if(t==0||System.currentTimeMillis()-t>3*3600000L)return null;
    double v=Double.longBitsToDouble(Prefs.sp(c).getLong("wx_c",Double.doubleToLongBits(Double.NaN)));if(Double.isNaN(v))return null;
    boolean f=Prefs.s(c,"w_unit","c").equals("f");double x=f?v*9/5+32:v;
    return Engine.digits(c,Math.round(x)+"\u00B0"+(f?"F":""));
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
        URL u=new URL(String.format(Locale.US,"https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m&timezone=auto",lat,lng));
        h=(HttpURLConnection)u.openConnection();h.setConnectTimeout(8000);h.setReadTimeout(8000);h.setRequestProperty("User-Agent","SALI-prayer-app");
        if(h.getResponseCode()==200){
          BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream(),"UTF-8"));StringBuilder sb=new StringBuilder();String l;while((l=r.readLine())!=null)sb.append(l);r.close();
          double t=parse(sb.toString());
          if(!Double.isNaN(t)){Prefs.sp(c).edit().putLong("wx_c",Double.doubleToLongBits(t)).putLong("wx_time",System.currentTimeMillis()).commit();W.updateAll(c);Ongoing.update(c);}
        }
      }catch(Exception e){}finally{if(h!=null)h.disconnect();busy=false;}
    }).start();
  }
  static double parse(String js){
    try{org.json.JSONObject o=new org.json.JSONObject(js);return o.getJSONObject("current").getDouble("temperature_2m");}catch(Exception e){return Double.NaN;}
  }
}
