package com.instinct.sali;
import android.app.NotificationManager;
import android.content.Context;
public class Dnd {
  static boolean granted(Context c){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);return nm.isNotificationPolicyAccessGranted();}
  static void start(Context c){
    try{
      NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      if(!nm.isNotificationPolicyAccessGranted())return;
      if(Prefs.i(c,"dnd_prev",-1)==-1)Prefs.sp(c).edit().putInt("dnd_prev",nm.getCurrentInterruptionFilter()).commit();
      nm.setInterruptionFilter(Prefs.b(c,"dnd_calls",true)?NotificationManager.INTERRUPTION_FILTER_PRIORITY:NotificationManager.INTERRUPTION_FILTER_ALARMS);
    }catch(Exception e){}
  }
  static void end(Context c){
    try{
      int prev=Prefs.i(c,"dnd_prev",-1);if(prev==-1)return;
      NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      if(nm.isNotificationPolicyAccessGranted())nm.setInterruptionFilter(prev==NotificationManager.INTERRUPTION_FILTER_UNKNOWN?NotificationManager.INTERRUPTION_FILTER_ALL:prev);
      Prefs.sp(c).edit().remove("dnd_prev").commit();
    }catch(Exception e){}
  }
}
