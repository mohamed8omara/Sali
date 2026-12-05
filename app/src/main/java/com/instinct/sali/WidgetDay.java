package com.instinct.sali;
import android.app.*;
import android.appwidget.*;
import android.content.*;
public class WidgetDay extends WidgetBase {
  static final String TICK="com.instinct.sali.TICK";


  @Override public void onDisabled(Context c){((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(pi(c));}
  @Override public void onReceive(Context c,Intent i){
    if(TICK.equals(i.getAction())){W.updateAll(c);return;}
    super.onReceive(c,i);
  }
  static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,11,new Intent(c,WidgetDay.class).setAction(TICK),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
  /** refresh once a minute while this widget is on the home screen (inexact, allowed in Doze) */
  static void tick(Context c){
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    long n=System.currentTimeMillis();am.setAndAllowWhileIdle(AlarmManager.RTC,(n/60000+1)*60000+500,pi(c));
  }
}
