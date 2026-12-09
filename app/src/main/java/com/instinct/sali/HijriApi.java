package com.instinct.sali;
import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.*;
/** Official Hijri date from Egypt's Dar al-Ifta, the authority that announces the lunar months.
 *  Free JSON API, no key: GET api/GetDate?LangID=1 returns days/months/years/MonthNo/CurrentDate.
 *  One request per day at most, and every screen reads the cached value, so nothing waits on the network.
 *  Without a connection (or an unusable answer) Engine falls back to the local Umm al-Qura calculation. */
public class HijriApi {
  static final String URL="https://mobileapinlineservices.dar-alifta.org/api/GetDate?LangID=1";
  static volatile boolean busy=false;
  static boolean on(Context c){return Prefs.b(c,"hj_api",true);}
  /** cached {day,month,year,monthLength(0=unknown)} for the Gregorian day it was fetched for, else null */
  static int[] cachedFor(Context c,String gregDay){
    if(!on(c)||gregDay==null)return null;
    if(!gregDay.equals(Prefs.s(c,"hj_g","")))return null;
    int d=Prefs.i(c,"hj_d",0),m=Prefs.i(c,"hj_m",0),y=Prefs.i(c,"hj_y",0);
    if(d<1||d>30||m<1||m>12||y<1300||y>1600)return null;
    return new int[]{d,m,y,Prefs.i(c,"hj_len",0)};
  }
  static String dayKey(Context c,long ms){
    Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(ms);
    return String.format(Locale.US,"%04d-%02d-%02d",cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)+1,cal.get(Calendar.DAY_OF_MONTH));
  }
  /** Hijri {day,month,year} for the day the app is showing, from the official answer when we have it. */
  static int[] effective(Context c){
    if(!on(c))return null;
    long now=System.currentTimeMillis();
    String eff=dayKey(c,Engine.hijriMillis(c));
    int[] v=cachedFor(c,eff);
    if(v!=null)return new int[]{v[0],v[1],v[2]};
    // Hijri day rolled over at Maghrib, or the adjustment is +1: step one day past the official date
    Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(now);cal.add(Calendar.DAY_OF_MONTH,1);
    if(!dayKey(c,cal.getTimeInMillis()).equals(eff))return null;
    int[] b=cachedFor(c,dayKey(c,now));
    if(b==null)return null;
    return next(b,c);
  }
  static int[] next(int[] b,Context c){
    int d=b[0],m=b[1],y=b[2];
    int len=b.length>3&&b[3]>0?b[3]:monthLen(c,m,y);
    if(d<len)return new int[]{d+1,m,y};
    return new int[]{1,m==12?1:m+1,m==12?y+1:y};
  }
  /** days in a Hijri month by the local Umm al-Qura calendar, used only when the API does not say */
  static int monthLen(Context c,int m,int y){
    try{
      android.icu.util.IslamicCalendar h=new android.icu.util.IslamicCalendar();
      h.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
      h.clear();h.set(y,m-1,1);
      return h.getActualMaximum(android.icu.util.Calendar.DAY_OF_MONTH);
    }catch(Exception e){return 29;}
  }
  static void refreshIfNeeded(final Context ctx,final boolean force){
    final Context c=ctx.getApplicationContext();
    if(!on(c)||busy)return;
    String today=dayKey(c,System.currentTimeMillis());
    boolean haveToday=today.equals(Prefs.s(c,"hj_g",""))&&Prefs.i(c,"hj_ok",0)==1;
    long last=Prefs.sp(c).getLong("hj_try",0),now=System.currentTimeMillis();
    if(!force&&(haveToday||now-last<30*60000L))return;
    busy=true;Prefs.sp(c).edit().putLong("hj_try",now).commit();
    new Thread(()->{
      HttpURLConnection h=null;
      try{
        h=(HttpURLConnection)new URL(URL).openConnection();
        h.setConnectTimeout(8000);h.setReadTimeout(8000);h.setRequestProperty("User-Agent","SALI-prayer-app");
        if(h.getResponseCode()==200){
          BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream(),"UTF-8"));
          StringBuilder sb=new StringBuilder();String l;while((l=r.readLine())!=null)sb.append(l);r.close();
          String js=sb.toString();
          int[] v=parse(js);
          if(v!=null){
            String key=gregKey(js);
            if(key==null)key=today;
            Prefs.sp(c).edit().putString("hj_g",key).putInt("hj_d",v[0]).putInt("hj_m",v[1])
              .putInt("hj_y",v[2]).putInt("hj_len",v[3]).putInt("hj_ok",1)
              .putLong("hj_time",System.currentTimeMillis()).commit();
            W.updateAll(c);Ongoing.update(c);
          }
        }
      }catch(Exception e){}finally{if(h!=null)h.disconnect();busy=false;}
    }).start();
  }
  /** {day,month,year,monthLength} or null. day30 tells whether the month runs 30 days; otherwise it is 29. */
  static int[] parse(String js){
    try{
      org.json.JSONObject o=new org.json.JSONObject(js);
      org.json.JSONObject meta=o.optJSONObject("metas");
      if(meta!=null&&!"success".equalsIgnoreCase(meta.optString("result","success")))return null;
      org.json.JSONObject m=o.getJSONObject("model");
      int d=m.getInt("days"),mo=m.getInt("MonthNo"),y=m.getInt("years"),d30=m.optInt("day30",0);
      if(d<1||d>30||mo<1||mo>12||y<1300||y>1600)return null;
      return new int[]{d,mo,y,d30==1?30:29};
    }catch(Exception e){return null;}
  }
  /** the Gregorian day the answer belongs to, as yyyy-MM-dd, or null */
  static String gregKey(String js){
    try{
      String s=new org.json.JSONObject(js).getJSONObject("model").optString("CurrentDate","");
      if(s.length()<10)return null;
      String d=s.substring(0,10);
      return d.matches("\\d{4}-\\d{2}-\\d{2}")?d:null;
    }catch(Exception e){return null;}
  }
}
