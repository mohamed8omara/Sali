package com.instinct.sali;
import android.content.*;
public class SystemReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent in){
    String a=in.getAction();
    if(Intent.ACTION_TIMEZONE_CHANGED.equals(a)&&Prefs.b(c,"auto_loc",true))Prefs.put(c,"tz",java.util.TimeZone.getDefault().getID());
    Scheduler.refreshAll(c);
  }
}
