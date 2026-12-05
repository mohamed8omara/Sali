package com.instinct.sali;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
/** Persistent (ongoing) notification. No foreground service: the user can swipe it away on Android 14+. */
public class Ongoing {
  static final String CH="sali_ongoing_v1";static final int ID=4300;
  static void update(Context c){
    c=c.getApplicationContext();
    NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    if(!Prefs.b(c,"ongoing_on",true)){nm.cancel(ID);return;}
    if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
    try{
      long now=System.currentTimeMillis();long[] t=Engine.day(c,0);int nx=Engine.nextIdx(t,now);long target;
      if(nx<0){nx=0;target=Engine.day(c,1)[0];}else target=t[nx];
      if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CH,Prefs.t(c,"إشعار المواقيت الدائم","Ongoing prayer notification"),NotificationManager.IMPORTANCE_LOW);ch.setShowBadge(false);nm.createNotificationChannel(ch);}
      PendingIntent open=PendingIntent.getActivity(c,21,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
      PendingIntent loc=PendingIntent.getActivity(c,22,new Intent(c,MainActivity.class).putExtra("refresh_loc",true).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
      String[] hj=Engine.hijriParts(c);
      // top line: Hijri date and temperature together; second line: prayer, time and live countdown
      String top=hj[0]+" "+hj[1]+" "+hj[2];
      String tmp=Weather.text(c);if(tmp!=null)top+="  |  "+tmp;
      String title=top;
      String line=Engine.name(c,nx)+"  "+Engine.fmt(c,target);
      android.widget.RemoteViews rv=new android.widget.RemoteViews(c.getPackageName(),R.layout.notif_ongoing);
      rv.setTextViewText(R.id.n_top,top);rv.setTextViewText(R.id.n_line,line);
      rv.setChronometer(R.id.n_cd,android.os.SystemClock.elapsedRealtime()+Math.max(0,target-now),null,true);
      rv.setChronometerCountDown(R.id.n_cd,true);
      Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CH):new Notification.Builder(c);
      nb.setSmallIcon(R.drawable.ic_notif).setContentTitle(title).setContentText(line).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false).setSubText(Engine.city(c));
      nb.setStyle(new Notification.DecoratedCustomViewStyle()).setCustomContentView(rv).setCustomBigContentView(rv);
      nb.addAction(new Notification.Action.Builder(null,Prefs.t(c,"افتح صلّي","Open SALI"),open).build());
      nb.addAction(new Notification.Action.Builder(null,Prefs.t(c,"تحديث الموقع","Refresh location"),loc).build());
      nm.notify(ID,nb.build());
    }catch(Exception e){}
  }
}
