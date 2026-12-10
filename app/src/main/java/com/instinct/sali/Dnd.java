package com.instinct.sali;
import android.app.NotificationManager;
import android.content.Context;
public class Dnd {
  static boolean granted(Context c){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);return nm.isNotificationPolicyAccessGranted();}
  /** silent minutes for one prayer; a prayer that was never touched follows the old global value */
  static int mins(Context c,int i){return Prefs.i(c,"dnd_min_"+i,Prefs.i(c,"dnd_min",20));}
  /** whether calls get through during that prayer's silent window */
  static boolean calls(Context c,int i){return Prefs.b(c,"dnd_calls_"+i,Prefs.b(c,"dnd_calls",true));}
  /** the interruption filter used while that prayer is silent */
  static int filter(Context c,int i){return calls(c,i)?NotificationManager.INTERRUPTION_FILTER_PRIORITY:NotificationManager.INTERRUPTION_FILTER_ALARMS;}
  static void start(Context c,int i){
    try{
      NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
      if(!nm.isNotificationPolicyAccessGranted())return;
      if(Prefs.i(c,"dnd_prev",-1)==-1)Prefs.sp(c).edit().putInt("dnd_prev",nm.getCurrentInterruptionFilter()).commit();
      nm.setInterruptionFilter(filter(c,i));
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
