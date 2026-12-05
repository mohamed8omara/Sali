package com.instinct.sali;
import android.content.*;
import java.util.*;
/** Salawat (blessings on the Prophet) reminders: interval, daily, Friday. Own implementation. */
public class Salawat {
  static final int SALAWAT=6,FRI_AM=7,FRI_PM=8,DAILY=9;
  static int[] INTERVALS={1,5,10,15,30,60,120};
  static boolean on(Context c){return Prefs.b(c,"sal_on",true);}
  static int interval(Context c){return Math.max(1,Math.min(1440,Prefs.i(c,"sal_int",30)));}
  static int qs(Context c){return Prefs.i(c,"sal_qs",22*60);}
  static int qe(Context c){return Prefs.i(c,"sal_qe",6*60);}
  static boolean quietOn(Context c){return Prefs.b(c,"sal_q_on",true);}
  static int minOfDay(Context c,long t){Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(t);return cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE);}
  static boolean inQuiet(Context c,long t){
    if(!quietOn(c))return false;int m=minOfDay(c,t),s=qs(c),e=qe(c);if(s==e)return false;
    return s<e?(m>=s&&m<e):(m>=s||m<e);
  }
  /** first time >= t that is outside quiet hours */
  static long outOfQuiet(Context c,long t){
    int guard=0;while(inQuiet(c,t)&&guard++<2000)t+=60000L;return t;
  }
  static long atTime(Context c,int dayDelta,int minute){
    Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(System.currentTimeMillis());cal.add(Calendar.DAY_OF_YEAR,dayDelta);cal.set(Calendar.HOUR_OF_DAY,minute/60);cal.set(Calendar.MINUTE,minute%60);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);return cal.getTimeInMillis();
  }
  static boolean isFriday(Context c,long t){Calendar cal=Calendar.getInstance(Engine.tz(c));cal.setTimeInMillis(t);return cal.get(Calendar.DAY_OF_WEEK)==Calendar.FRIDAY;}
  static void addEvents(Context c,List<Scheduler.Ev> l){
    long now=System.currentTimeMillis();
    if(on(c)){
      long next=Math.max(now+5000,Prefs.sp(c).getLong("sal_last",0)+interval(c)*60000L);
      next=outOfQuiet(c,next);l.add(new Scheduler.Ev(next,SALAWAT,0));
    }
    for(int d=-1;d<=8;d++){
      long base=atTime(c,d,0);
      if(!isFriday(c,base+3600000L))continue;
      if(Prefs.b(c,"fri_on",true)){
        l.add(new Scheduler.Ev(atTime(c,d,Prefs.i(c,"fri_t1",9*60)),FRI_AM,0));
        if(Prefs.b(c,"fri_pm",true)){long[] t=Engine.day(c,d);l.add(new Scheduler.Ev(t[4]-60*60000L,FRI_PM,0));}
      }
    }
  }
  // ---- sounds: 9 built-in from ShafeeZekr (MIT) + random
  static String pickSound(Context c){
    String s=Prefs.s(c,"sal_snd","random");
    if(s.equals("none"))return null;
    if(s.startsWith("zikr_sound_"))return s;
    int last=Prefs.i(c,"sal_lastsnd",0);Random r=new Random();int n;do{n=1+r.nextInt(9);}while(n==last);Prefs.put(c,"sal_lastsnd",n);return "zikr_sound_"+n;
  }
  // ---- counter
  static String dayKey(Context c,int delta){Calendar cal=Calendar.getInstance(Engine.tz(c));cal.add(Calendar.DAY_OF_YEAR,delta);return "salc_"+cal.get(Calendar.YEAR)+"_"+(cal.get(Calendar.MONTH)+1)+"_"+cal.get(Calendar.DAY_OF_MONTH);}
  static int count(Context c,int delta){return Prefs.i(c,dayKey(c,delta),0);}
  static void add(Context c,int n){Prefs.put(c,dayKey(c,0),count(c,0)+n);}
  static int streak(Context c){int goal=Math.max(1,Prefs.i(c,"sal_goal",100));int s=0;int d=count(c,0)>=goal?0:-1;while(d>-400&&count(c,d)>=goal){s++;d--;}return s;}
}
