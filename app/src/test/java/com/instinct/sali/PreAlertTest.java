package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class PreAlertTest {
  Context c;
  @Before public void setUp(){c=RuntimeEnvironment.getApplication();c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();}
  boolean has(long t,int type,int idx){for(Scheduler.Ev e:Scheduler.events(c))if(e.type==type&&e.idx==idx&&e.t==t)return true;return false;}
  @Test public void defaultIs15(){assertTrue(has(Engine.day(c,0)[2]-15*60000L,Scheduler.PRE,2));assertFalse(has(Engine.day(c,0)[2]-10*60000L,Scheduler.PRE,2));}
  @Test public void storedTenMigratesOnceToFifteen(){
    c.getSharedPreferences("sali",0).edit().putInt("pre_2",10).putInt("pre_3",30).commit();
    Scheduler.events(c);
    assertEquals(15,Prefs.i(c,"pre_2",0));assertEquals(30,Prefs.i(c,"pre_3",0));
    Prefs.put(c,"pre_2",10);Scheduler.events(c);
    assertEquals(10,Prefs.i(c,"pre_2",0)); // user picks 10 again after the migration: kept
  }
  @Test public void zeroStillTurnsItOff(){c.getSharedPreferences("sali",0).edit().putInt("pre_2",0).commit();Scheduler.events(c);
    for(Scheduler.Ev e:Scheduler.events(c))assertFalse(e.type==Scheduler.PRE&&e.idx==2);}
  @Test public void textShowsFifteen(){String[] a=AlertService.content(c,Scheduler.PRE,2);assertTrue(a[1].contains("15")||a[1].contains("١٥"));}
}
