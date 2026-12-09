package com.instinct.sali;
import android.content.*;
import org.json.*;
import java.util.*;
public class Prefs {
  static SharedPreferences sp(Context c){return c.getApplicationContext().getSharedPreferences("sali",0);}
  static String s(Context c,String k,String d){return sp(c).getString(k,d);}
  static int i(Context c,String k,int d){return sp(c).getInt(k,d);}
  static boolean b(Context c,String k,boolean d){return sp(c).getBoolean(k,d);}
  static double dbl(Context c,String k,double d){try{return Double.parseDouble(sp(c).getString(k,""+d));}catch(Exception e){return d;}}
  static void put(Context c,String k,Object v){
    SharedPreferences.Editor e=sp(c).edit();
    if(v instanceof Boolean)e.putBoolean(k,(Boolean)v);else if(v instanceof Integer)e.putInt(k,(Integer)v);else e.putString(k,String.valueOf(v));
    e.apply();
  }
  /** 1.10.0: the Hijri date now follows Dar al-Ifta exactly, so the after-Maghrib switch starts off for
   *  existing installs as well. The setting stays in Settings and he can turn it back on. */
  static void migrate(Context c){
    if(!b(c,"mig_110",false))sp(c).edit().putBoolean("hijri_maghrib",false).putBoolean("mig_110",true).apply();
  }
  static boolean ar(Context c){return !"en".equals(s(c,"lang","ar"));}
  static String t(Context c,String ar,String en){return ar(c)?ar:en;}
  static String export(Context c){
    try{JSONObject o=new JSONObject();
      for(Map.Entry<String,?> e:sp(c).getAll().entrySet()){
        String k=e.getKey();if(k.startsWith("done_")||k.startsWith("salc_")||k.startsWith("wx_")||k.equals("last_key")||k.startsWith("dnd_prev"))continue;
        Object v=e.getValue();JSONObject x=new JSONObject();
        x.put("t",v instanceof Boolean?"b":v instanceof Integer?"i":"s");x.put("v",v);o.put(k,x);}
      return o.toString(2);}catch(Exception ex){return "{}";}
  }
  static boolean importJson(Context c,String js){
    try{JSONObject o=new JSONObject(js);SharedPreferences.Editor e=sp(c).edit();
      Iterator<String> it=o.keys();
      while(it.hasNext()){String k=it.next();JSONObject x=o.getJSONObject(k);String t=x.getString("t");
        if(t.equals("b"))e.putBoolean(k,x.getBoolean("v"));else if(t.equals("i"))e.putInt(k,x.getInt("v"));else e.putString(k,x.getString("v"));}
      e.apply();return true;}catch(Exception ex){return false;}
  }
  static void reset(Context c){
    Map<String,?> all=sp(c).getAll();SharedPreferences.Editor e=sp(c).edit();
    for(String k:all.keySet()){e.remove(k);}
    e.apply();
  }
}
