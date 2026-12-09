package com.instinct.sali;
import android.appwidget.*;
import android.content.Context;
import android.os.Bundle;
public class WidgetBase extends AppWidgetProvider {
  @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){W.updateAll(c);Scheduler.scheduleNext(c);Weather.refreshIfNeeded(c,false);}
  @Override public void onEnabled(Context c){Scheduler.scheduleNext(c);WidgetDay.tick(c);Weather.refreshIfNeeded(c,true);HijriApi.refreshIfNeeded(c,true);}
  @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle o){W.updateAll(c);}
}
