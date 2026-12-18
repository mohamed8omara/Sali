package com.a2.sali;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;

/** 1.11.2: a tap on a prayer in the home strip opens that prayer's page, not the next one's. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class HomeStripTapTest {
  static View findCell(View v,String name){
    // the clickable cell whose subtree carries the prayer name
    if(v instanceof ViewGroup){
      ViewGroup g=(ViewGroup)v;
      boolean hasName=false;
      for(int i=0;i<g.getChildCount();i++){
        View ch=g.getChildAt(i);
        if(ch instanceof TextView&&name.contentEquals(((TextView)ch).getText()))hasName=true;
      }
      if(hasName&&v.isClickable())return v;
      for(int i=0;i<g.getChildCount();i++){
        View r=findCell(g.getChildAt(i),name);
        if(r!=null)return r;
      }
    }
    return null;
  }
  Activity open(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("theme","dark")
      .putString("tz","Africa/Cairo").putBoolean("loc_asked",true).putBoolean("auto_loc",false).commit();
    SettingsView.page=-1;SettingsView.prayerPage=-1;
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    return a;
  }
  @Test public void everyPrayerOpensItsOwnPage(){
    for(int idx:Scheduler.FIVE){
      Activity a=open();
      Context c=RuntimeEnvironment.getApplication();
      View cell=findCell(a.getWindow().getDecorView(),Engine.name(c,idx));
      assertNotNull("the strip has a clickable cell for "+Engine.name(c,idx),cell);
      cell.performClick();
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      assertEquals("tapping "+Engine.name(c,idx)+" opens its page",idx,SettingsView.prayerPage);
    }
    SettingsView.prayerPage=-1;
  }
  @Test public void sunriseIsNotTappable(){
    Activity a=open();
    Context c=RuntimeEnvironment.getApplication();
    View cell=findCell(a.getWindow().getDecorView(),Engine.name(c,1));
    assertNull("sunrise has no alert page, so its cell does not open one",cell);
    SettingsView.prayerPage=-1;
  }
}
