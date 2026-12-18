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

/** 1.11.0: the notification channels page. The switch writes the real channel, the page reads the real
 *  state, and posting a notification never turns a channel the user switched off back on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class ChannelsTest {
  static void texts(View v,java.util.List<String> out){
    if(v instanceof TextView)out.add(((TextView)v).getText().toString());
    if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)texts(g.getChildAt(i),out);}
  }

  @Test public void everyChannelIsListedOnce(){
    assertEquals(4,Channels.ids().length);
    java.util.Set<String> seen=new java.util.HashSet<>();
    for(String id:Channels.ids()){assertTrue("unknown id "+id,Channels.known(id));assertTrue(seen.add(id));}
  }

  @Test public void theSwitchTurnsTheRealChannelOff(){
    Context c=RuntimeEnvironment.getApplication();
    Channels.ensure(c);
    assertTrue("the alert channel starts on",Channels.on(c,Channels.ALERT));
    assertTrue(Channels.set(c,Channels.ALERT,false));
    assertFalse("off means the channel itself is off",Channels.on(c,Channels.ALERT));
  }

  @Test public void startingTheAppNeverTurnsAChannelBackOn(){
    Context c=RuntimeEnvironment.getApplication();
    Channels.ensure(c);
    Channels.set(c,Channels.ALERT,false);
    Channels.ensure(c);            // what MainActivity does on every start
    Channels.create(c,Channels.ALERT); // and what the service does before every adhan
    assertFalse("a channel he switched off stays off",Channels.on(c,Channels.ALERT));
  }

  @Test public void postingNeverTurnsAChannelBackOn(){
    Context c=RuntimeEnvironment.getApplication();
    Channels.ensure(c);
    Channels.set(c,Channels.ALERT,false);
    // what AlertService does right before it posts an adhan
    Channels.create(c,Channels.ALERT);
    assertFalse("an adhan must not re-enable a channel the user turned off",Channels.on(c,Channels.ALERT));
  }

  @Test public void theSettingsPageShowsEveryChannel(){
    SettingsView.page=7;SettingsView.prayerPage=-1;SettingsView.scrollY=0;
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("theme","dark").putBoolean("loc_asked",true).commit();
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    ((MainActivity)a).showTab(2);
    java.util.List<String> all=new java.util.ArrayList<>();texts(a.getWindow().getDecorView(),all);
    for(String id:Channels.ids())assertTrue("page is missing "+id,all.contains(Channels.name(c,id)));
    assertTrue("page explains the system relationship",all.toString().contains("إعدادات النظام"));
    SettingsView.page=-1;
  }
}
