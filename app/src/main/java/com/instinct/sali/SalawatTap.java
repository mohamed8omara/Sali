package com.instinct.sali;
import android.content.*;
import android.os.Build;
/** 1.10.9: the tap of the 1x1 salawat button. It goes through a broadcast instead of straight to the service,
 *  so a foreground-service start the system refuses (Android 12+ background rules) still ends in a
 *  notification instead of a tap that does nothing. */
public class SalawatTap extends BroadcastReceiver {
  static final String ACT="com.instinct.sali.SALAWAT_TAP";
  @Override public void onReceive(Context c,Intent in){
    try{
      Intent s=new Intent(c,AlertService.class).putExtra("type",Salawat.SALAWAT).putExtra("idx",0).putExtra("manual",true);
      if(Build.VERSION.SDK_INT>=26)c.startForegroundService(s);else c.startService(s);
    }catch(Exception e){
      android.util.Log.e("SALI","salawat tap: foreground service refused",e);
      try{Prefs.sp(c).edit().putString("last_err",System.currentTimeMillis()+" "+e).commit();}catch(Exception ignore){}
      AlarmReceiver.fallbackNotify(c,Salawat.SALAWAT,0);
    }
  }
}
