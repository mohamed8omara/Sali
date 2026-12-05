package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class SalawatDefaultTest {
  Context c;
  @Before public void setUp(){c=RuntimeEnvironment.getApplication();c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();}
  long firstSalawat(){long b=Long.MAX_VALUE;for(Scheduler.Ev e:Scheduler.events(c))if(e.type==Salawat.SALAWAT)b=Math.min(b,e.t);return b;}
  @Test public void onByDefaultAndRegistered(){
    assertTrue(Salawat.on(c));
    assertTrue(firstSalawat()!=Long.MAX_VALUE);
  }
  @Test public void firstReminderWaitsTheFullPeriodAfterUpdate(){
    long now=System.currentTimeMillis();long t=firstSalawat();
    assertTrue("first reminder should be about 30 min away, not seconds",t>=now+29*60000L||Salawat.inQuiet(c,now+30*60000L));
  }
  @Test public void turningItOffRemovesTheEvent(){
    Prefs.put(c,"sal_on",false);
    assertEquals(Long.MAX_VALUE,firstSalawat());
  }
  @Test public void someoneWhoTurnedItOffStaysOff(){
    c.getSharedPreferences("sali",0).edit().putBoolean("sal_on",false).commit();
    assertFalse(Salawat.on(c));assertEquals(Long.MAX_VALUE,firstSalawat());
  }
}
