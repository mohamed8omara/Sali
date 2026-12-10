package com.instinct.sali;
import android.content.*;
import android.os.Build;
import java.util.*;

public class AlarmReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent in){
    int type=in==null?-1:in.getIntExtra("type",-1);
    int idx=in==null?0:in.getIntExtra("idx",0);
    long t=in==null?0:in.getLongExtra("t",0);
    try{
      if(type>=0&&t>0){
        String batchKey="batch_"+t;
        if(!batchKey.equals(Prefs.s(c,"last_key",""))){
          List<Scheduler.Ev> batch=Scheduler.eventsAt(c,t);
          // Settings may have changed after the alarm was created; preserve the
          // originally scheduled event as a safe fallback.
          boolean originalFound=false;
          for(Scheduler.Ev e:batch)if(e.type==type&&e.idx==idx)originalFound=true;
          if(!originalFound)batch.add(new Scheduler.Ev(t,type,idx));
          Prefs.sp(c).edit().putString("last_key",batchKey).commit();
          long now=System.currentTimeMillis();
          for(Scheduler.Ev e:batch)dispatch(c,e,now);
        }
      }
    }catch(Exception e){
      // Keep the scheduler alive even if one notification or DND operation fails.
      android.util.Log.e("SALI", "Alarm dispatch failed: type="+type+" idx="+idx, e);
      try{Prefs.sp(c).edit().putString("last_err",System.currentTimeMillis()+" "+e).commit();}catch(Exception ignore){}
    }finally{
      try{Scheduler.refreshAll(c);}catch(Exception e){
        android.util.Log.e("SALI","refreshAll failed",e);
        try{Scheduler.scheduleNext(c);}catch(Exception e2){android.util.Log.e("SALI","scheduleNext failed",e2);}
      }
    }
  }

  private void dispatch(Context c,Scheduler.Ev e,long now){
    if(e.type<0)return;
    boolean stale=now-e.t>10*60000L;
    if(e.type==Scheduler.DND_END){Dnd.end(c);return;}
    if(e.type>=Salawat.SALAWAT&&e.type<=Salawat.DAILY){
      if(!stale){
        if(e.type==Salawat.SALAWAT)Prefs.sp(c).edit().putLong("sal_last",now).commit();
        if(!(e.type==Salawat.SALAWAT&&Salawat.inQuiet(c,now)))startAlert(c,e.type,0);
      }else if(e.type==Salawat.SALAWAT){
        Prefs.sp(c).edit().putLong("sal_last",now).commit();
      }
      return;
    }
    if(e.type==Scheduler.REFRESH||stale)return;
    if(e.type==Scheduler.ADHAN&&Prefs.b(c,"dnd_on_"+e.idx,false))Dnd.start(c,e.idx);
    boolean alert=Prefs.b(c,"en_"+e.idx,true)&&(e.type!=Scheduler.ADHAN||Prefs.b(c,"at_"+e.idx,true));
    if(alert)startAlert(c,e.type,e.idx,e.t);
  }

  private void startAlert(Context c,int type,int idx){startAlert(c,type,idx,0);}
  private void startAlert(Context c,int type,int idx,long at){
    try{
      Intent s=new Intent(c,AlertService.class).putExtra("type",type).putExtra("idx",idx).putExtra("t",at);
      if(Build.VERSION.SDK_INT>=26)c.startForegroundService(s);else c.startService(s);
    }catch(Exception e){
      // e.g. ForegroundServiceStartNotAllowedException when the alarm was inexact (exact-alarm access revoked).
      // Never drop the alert silently: post a plain high-priority notification instead.
      android.util.Log.e("SALI","startForegroundService failed: type="+type+" idx="+idx,e);
      try{Prefs.sp(c).edit().putString("last_err",System.currentTimeMillis()+" "+e).commit();}catch(Exception ignore){}
      fallbackNotify(c,type,idx);
    }
  }

  static final String FALLBACK_CH="sali_fallback_v1";
  static void fallbackNotify(Context c,int type,int idx){
    try{
      if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
      android.app.NotificationManager nm=(android.app.NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new android.app.NotificationChannel(FALLBACK_CH,Prefs.t(c,"تنبيهات الصلاة (احتياطي)","Prayer alerts (fallback)"),android.app.NotificationManager.IMPORTANCE_HIGH));
      String[] tt=AlertService.content(c,type,idx);
      android.app.PendingIntent open=android.app.PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),android.app.PendingIntent.FLAG_IMMUTABLE|android.app.PendingIntent.FLAG_UPDATE_CURRENT);
      android.app.Notification.Builder nb=Build.VERSION.SDK_INT>=26?new android.app.Notification.Builder(c,FALLBACK_CH):new android.app.Notification.Builder(c);
      nb.setSmallIcon(R.drawable.ic_notif).setContentTitle(tt[0]).setContentText(tt[1]).setContentIntent(open).setCategory(android.app.Notification.CATEGORY_ALARM).setAutoCancel(true);
      if(Build.VERSION.SDK_INT<26)nb.setDefaults(android.app.Notification.DEFAULT_ALL);
      nm.notify(4250+type*10+idx,nb.build());
    }catch(Exception e){android.util.Log.e("SALI","fallback notify failed",e);}
  }
}
