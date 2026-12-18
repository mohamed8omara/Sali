package com.a2.sali;
import android.app.*;
import android.content.*;
import android.os.Build;
import android.provider.Settings;
/** Every notification channel the app uses, in one place.
 *
 *  Settings shows this list and reads the real state from Android each time it opens, so a channel the
 *  user turned off (here or in the system's own notification settings) shows as off. Every place that
 *  posts a notification creates its channel through create(), which uses the importance stored in prefs
 *  instead of forcing one, so a channel that was turned off is never quietly turned back on by the next
 *  adhan. */
public class Channels{
  static final String ALERT="sali_alert_v1",SALAWAT="sali_salawat_v2",ONGOING="sali_ongoing_v1",FALLBACK="sali_fallback_v1";
  static String[] ids(){return new String[]{ALERT,SALAWAT,ONGOING,FALLBACK};}
  static boolean known(String id){for(String x:ids())if(x.equals(id))return true;return false;}
  static String name(Context c,String id){
    switch(id){
      case SALAWAT:return Prefs.t(c,"الصلاة على النبي ﷺ","Salawat reminders");
      case ONGOING:return Prefs.t(c,"إشعار المواقيت الدائم","Ongoing prayer notification");
      case FALLBACK:return Prefs.t(c,"تنبيهات الصلاة (احتياطي)","Prayer alerts (fallback)");
      default:return Prefs.t(c,"تنبيهات الصلاة","Prayer alerts");
    }
  }
  static String note(Context c,String id){
    switch(id){
      case SALAWAT:return Prefs.t(c,
        "تذكير الصلاة على النبي ﷺ اللي بتظبطه في صفحة «الصلاة على النبي ﷺ»، وزرار الويدجت ١×١ بيستخدم نفس القناة.",
        "The salawat reminder you set on the Salawat page; the 1x1 widget button uses the same channel.");
      case ONGOING:return Prefs.t(c,
        "الإشعار الدائم اللي بيعرض الصلاة القادمة والعدّاد. فيه مفتاح ليه كمان في صفحة «الطقس والإشعار».",
        "The ongoing notification with the next prayer and the countdown. It also has a switch on the Weather & notification page.");
      case FALLBACK:return Prefs.t(c,
        "إشعار بديل بيتنشر لو النظام منع تشغيل صوت الأذان (مثلاً صلاحية المنبهات الدقيقة مسحوبة). من غيره الصلاة تفوت في صمت.",
        "A fallback notification posted when the system blocks the adhan from starting, for example when exact-alarm access is revoked. Without it the prayer passes in silence.");
      default:return Prefs.t(c,
        "الأذان والتنبيهات وقت الصلاة. لو قفلتها مفيش صوت أذان ولا تنبيه من التطبيق. كل صلاة ليها تحكم لوحدها في صفحة «التنبيهات والأذان».",
        "The adhan and the prayer alerts. Off means no adhan sound and no alert at all. Each prayer has its own switches on the Alerts & adhan page.");
    }
  }
  static int defImportance(String id){return ONGOING.equals(id)?NotificationManager.IMPORTANCE_LOW:NotificationManager.IMPORTANCE_HIGH;}
  static int wanted(Context c,String id){return Prefs.i(c,"chimp_"+id,defImportance(id));}
  static NotificationManager nm(Context c){return (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);}

  static NotificationChannel build(Context c,String id,int importance){
    NotificationChannel ch=new NotificationChannel(id,name(c,id),importance);
    // the app plays its own audio on the alarm stream and vibrates itself, so the channel stays silent
    if(ALERT.equals(id)||SALAWAT.equals(id)){ch.setSound(null,null);ch.enableVibration(false);}
    ch.setShowBadge(false);
    return ch;
  }
  /** Make sure the channel exists. An existing channel is left exactly as it is: this is called before
   *  every notification, and re-creating it with an importance could undo the switch the user set. */
  static void create(Context c,String id){
    if(Build.VERSION.SDK_INT<26)return;
    NotificationManager n=nm(c);
    if(n==null)return;
    if(n.getNotificationChannel(id)!=null)return;
    n.createNotificationChannel(build(c,id,wanted(c,id)));
  }
  /** Create every channel once at startup, so all of them exist in the system settings from the first run. */
  static void ensure(Context c){
    if(Build.VERSION.SDK_INT<26)return;
    for(String id:ids())create(c,id);
    try{nm(c).deleteNotificationChannel("sali_salawat_v1");}catch(Exception e){}
  }
  /** The real state, as Android holds it right now. */
  static boolean on(Context c,String id){
    if(Build.VERSION.SDK_INT<26)return true;
    NotificationManager n=nm(c);
    NotificationChannel ch=n==null?null:n.getNotificationChannel(id);
    return ch!=null&&ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;
  }
  /** Write the real channel. Android only lets an app lower a channel's importance: once it is NONE the app
   *  cannot raise it again, that is the user's call in the system settings. So this returns true when the
   *  change took and false when Android refused, and the caller sends him to the system page instead of
   *  pretending the switch worked. */
  static boolean set(Context c,String id,boolean on){
    if(Build.VERSION.SDK_INT<26)return false;
    NotificationManager n=nm(c);
    if(n==null)return false;
    n.createNotificationChannel(build(c,id,on?wanted(c,id):NotificationManager.IMPORTANCE_NONE));
    return on(c,id)==on;   // the real state decides, never the request
  }
  /** Android's own page for this channel: sound, vibration, popup and the block switch. */
  static void openSystem(Context c,String id){
    Intent i;
    if(Build.VERSION.SDK_INT>=26){
      i=new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE,c.getPackageName())
        .putExtra(Settings.EXTRA_CHANNEL_ID,id);
    }else{
      i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,c.getPackageName());
    }
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    try{c.startActivity(i);}catch(Exception e){
      try{c.startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,c.getPackageName()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception e2){}
    }
  }
}
