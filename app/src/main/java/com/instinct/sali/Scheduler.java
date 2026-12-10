package com.instinct.sali;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.*;
/** Schedules the single next event (alert, adhan, DND end, widget refresh). Re-run after every event/settings/time change. */
public class Scheduler {
  static final int PRE=0,ADHAN=1,POST_ADHAN=2,AFTER=3,DND_END=4,REFRESH=5;
  public static class Ev{long t;int type,idx;Ev(long t,int type,int idx){this.t=t;this.type=type;this.idx=idx;}}
  static final int[] FIVE={0,2,3,4,5};
  /** 1.10.2: the du'a is chosen per prayer; a prayer nobody touched keeps the value the app had globally. */
  static String duaSel(Context c,int idx){return Prefs.s(c,"dua_after_"+idx,Prefs.s(c,"dua_after","off"));}
  static boolean duaOn(Context c,int idx){return !duaSel(c,idx).equals("off");}
  /** Minutes after the adhan when the chosen du'a plays. 0 means the moment the adhan sound ends. */
  static int duaDelay(Context c,int idx){int d=Prefs.i(c,"dua_delay_"+idx,Prefs.i(c,"dua_delay",0));return d<0?0:(d>60?60:d);}
  /** True when the du'a follows the adhan sound itself: no gap asked for, and an adhan sound really plays here. */
  static boolean duaFollowsAdhan(Context c,int idx){
    if(!duaOn(c,idx)||duaDelay(c,idx)!=0)return false;
    return Prefs.b(c,"en_"+idx,true)&&Prefs.b(c,"at_"+idx,true)&&!Prefs.b(c,"silent_"+idx,false);
  }
  /** 1.10.6: stopping the adhan cancels that prayer's du'a, including one queued at a gap.
   *  The cancelled instant is remembered per prayer, so the du'a alarm is dropped on the next schedule
   *  and a fresh adhan (a different instant) is unaffected. */
  static String skipKey(int idx){return "dua_skip_"+idx;}
  static void skipDua(Context c,int idx,long at){if(at>0)Prefs.sp(c).edit().putString(skipKey(idx),""+at).commit();}
  static boolean duaSkipped(Context c,int idx,long at){return Prefs.s(c,skipKey(idx),"").equals(""+at);}
  /** 1.8.4: the single before-prayer alert is 15 minutes. One-time: a stored 10 (the old default) becomes 15. */
  static void migrate(Context c){
    if(!Prefs.b(c,"mig_sal_on",false)){ // 1.8.6: salawat reminder is on by default; whoever never touched it waits one full period for the first one
      if(!Prefs.sp(c).contains("sal_on"))Prefs.sp(c).edit().putLong("sal_last",System.currentTimeMillis()).commit();
      Prefs.put(c,"mig_sal_on",true);
    }
    if(!Prefs.b(c,"mig_dua0",false)){ // 1.10.3: the du'a now starts as the adhan ends; the old five-minute default becomes zero
      for(int i:FIVE)if(Prefs.sp(c).contains("dua_delay_"+i)&&Prefs.i(c,"dua_delay_"+i,0)==5)Prefs.put(c,"dua_delay_"+i,0);
      Prefs.put(c,"mig_dua0",true);
    }
    if(Prefs.b(c,"mig_pre15",false))return;
    for(int i:FIVE)if(Prefs.sp(c).contains("pre_"+i)&&Prefs.i(c,"pre_"+i,15)==10)Prefs.put(c,"pre_"+i,15);
    Prefs.put(c,"mig_pre15",true);
  }
  static List<Ev> events(Context c){
    migrate(c);
    List<Ev> l=new ArrayList<>();
    for(int d=-1;d<=2;d++){
      long[] t=Engine.day(c,d);
      for(int i=0;i<6;i++)l.add(new Ev(t[i],REFRESH,i));
      for(int i:FIVE){
        if(Prefs.b(c,"en_"+i,true)){
          int pre=Prefs.i(c,"pre_"+i,15);if(pre>0)l.add(new Ev(t[i]-pre*60000L,PRE,i));
          if(Prefs.b(c,"at_"+i,true))l.add(new Ev(t[i],ADHAN,i));
          int pa=Prefs.i(c,"pa_"+i,0);if(pa>0)l.add(new Ev(t[i]+pa*60000L,POST_ADHAN,i));
          // 1.10.2: the du'a used to play only when the per-prayer dhikr minutes were above 0, and those
          // default to 0, so choosing a du'a played nothing at all. A chosen du'a now brings its own time.
          // 1.10.3: with no gap asked for, the du'a follows the adhan sound and needs no event of its own;
          // when no adhan sound plays at this prayer, it starts at the prayer time instead.
          if(duaOn(c,i)){
            int dd=duaDelay(c,i);
            if(dd>0){long at=t[i]+dd*60000L;if(!duaSkipped(c,i,at))l.add(new Ev(at,AFTER,i));}
            else if(!duaFollowsAdhan(c,i))l.add(new Ev(t[i],AFTER,i));
          } else {int af=Prefs.i(c,"af_"+i,0);if(af>0)l.add(new Ev(t[i]+af*60000L,AFTER,i));}
        }
        if(Prefs.b(c,"dnd_on_"+i,false)){
          if(!(Prefs.b(c,"en_"+i,true)&&Prefs.b(c,"at_"+i,true)))l.add(new Ev(t[i],ADHAN,i)); // DND start without alert (handled as silent)
          l.add(new Ev(t[i]+Dnd.mins(c,i)*60000L,DND_END,i));
        }
      }
    }
    Salawat.addEvents(c,l);
    // Same instant: real alerts first, REFRESH last. A REFRESH delivered at time t re-runs scheduleNext after t, which would otherwise skip an ADHAN sharing that timestamp.
    Collections.sort(l,(a,b)->a.t!=b.t?Long.compare(a.t,b.t):Integer.compare(a.type==REFRESH?1:0,b.type==REFRESH?1:0));
    return l;
  }
  /** Every event sharing the fired timestamp; one alarm dispatches the whole batch (from the maintenance patch review). */
  static List<Ev> eventsAt(Context c,long timestamp){List<Ev> out=new ArrayList<>();for(Ev e:events(c))if(e.t==timestamp)out.add(e);return out;}
  static void scheduleNext(Context c){
    c=c.getApplicationContext();
    long now=System.currentTimeMillis();Ev best=null;
    for(Ev e:events(c))if(e.t>now+500){best=e;break;}
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    Intent in=new Intent(c,AlarmReceiver.class);
    PendingIntent pi=PendingIntent.getBroadcast(c,7,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    if(best==null){am.cancel(pi);return;}
    in.putExtra("type",best.type).putExtra("idx",best.idx).putExtra("t",best.t);
    pi=PendingIntent.getBroadcast(c,7,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    boolean exact=Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms();
    if(exact)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,best.t,pi);
    else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,best.t,pi);
  }
  static boolean exactOk(Context c){AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);return Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms();}
  static void refreshAll(Context c){Prefs.migrate(c);scheduleNext(c);W.updateAll(c);Ongoing.update(c);Weather.refreshIfNeeded(c,false);HijriApi.refreshIfNeeded(c,false);}
}
