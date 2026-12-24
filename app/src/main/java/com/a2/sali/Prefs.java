package com.a2.sali;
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
  /** 2.2.1: copies one key as it stands, and copies "never set" as "never set" so the target keeps its own
   *  default. «تطبيق على كل الصلوات» used to write the reader's fallback (0 for volume, "" for the sound),
   *  which muted the other prayers and moved them off their default adhan. */
  static void copy(Context c,String from,String to){
    SharedPreferences p=sp(c);
    if(!p.contains(from)){p.edit().remove(to).apply();return;}
    Object v=p.getAll().get(from);
    SharedPreferences.Editor e=p.edit();
    if(v instanceof Boolean)e.putBoolean(to,(Boolean)v);
    else if(v instanceof Integer)e.putInt(to,(Integer)v);
    else if(v instanceof Long)e.putLong(to,(Long)v);
    else e.putString(to,String.valueOf(v));
    e.apply();
  }
  static boolean ar(Context c){return !"en".equals(s(c,"lang","ar"));}
  static String t(Context c,String ar,String en){return ar(c)?ar:en;}
  static String export(Context c){
    try{JSONObject o=new JSONObject();
      for(Map.Entry<String,?> e:sp(c).getAll().entrySet()){
        String k=e.getKey();if(k.startsWith("done_")||k.startsWith("salc_")||k.startsWith("wx_")||k.startsWith("upd_")||k.equals("last_key")||k.startsWith("dnd_prev"))continue;
        Object v=e.getValue();JSONObject x=new JSONObject();
        // 2.2.1: a Long used to be written as a string and broke the restore; it now keeps its own type.
        x.put("t",v instanceof Boolean?"b":v instanceof Integer?"i":v instanceof Long?"l":v instanceof Float?"f":"s");x.put("v",v);o.put(k,x);}
      return o.toString(2);}catch(Exception ex){return "{}";}
  }
  static boolean importJson(Context c,String js){
    try{JSONObject o=new JSONObject(js);SharedPreferences.Editor e=sp(c).edit();
      Iterator<String> it=o.keys();
      while(it.hasNext()){String k=it.next();JSONObject x=o.getJSONObject(k);String t=x.getString("t");
        Object v=x.opt("v");
        // 2.2.1: reads the type it was written with, and still restores an older backup that stored a number
        // as a string, instead of throwing and losing the whole restore.
        if(t.equals("b"))e.putBoolean(k,v instanceof Boolean?(Boolean)v:Boolean.parseBoolean(String.valueOf(v)));
        else if(t.equals("i"))e.putInt(k,v instanceof Number?((Number)v).intValue():Integer.parseInt(String.valueOf(v)));
        else if(t.equals("l")||t.equals("f"))e.putLong(k,v instanceof Number?((Number)v).longValue():Long.parseLong(String.valueOf(v)));
        else e.putString(k,v==null?"":String.valueOf(v));}
      e.apply();return true;}catch(Exception ex){return false;}
  }
  static void reset(Context c){
    Map<String,?> all=sp(c).getAll();SharedPreferences.Editor e=sp(c).edit();
    for(String k:all.keySet()){e.remove(k);}
    e.apply();
  }
}
