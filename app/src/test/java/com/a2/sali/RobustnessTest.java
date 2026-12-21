package com.a2.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** 2.0.0 review: values that arrive from an alarm, a widget host or a restored backup are not trusted. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class RobustnessTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").putString("lang","ar").commit();
  }
  @Test public void aStalePrayerIndexNeverThrows(){
    int[] bad={-5,-1,6,99};
    int[] types={Scheduler.PRE,Scheduler.ADHAN,Scheduler.POST_ADHAN,Scheduler.AFTER};
    for(int idx:bad)for(int type:types){
      String[] tt=AlertService.content(c,type,idx);
      assertNotNull("title for idx "+idx+" type "+type,tt[0]);
      assertNotNull("text for idx "+idx+" type "+type,tt[1]);
      assertFalse("title is never empty for idx "+idx,tt[0].isEmpty());
      assertFalse("text is never empty for idx "+idx,tt[1].isEmpty());
    }
  }
  @Test public void theClampKeepsRealPrayersAlone(){
    for(int i=0;i<6;i++)assertEquals(i,Engine.clamp(i));
    assertEquals(0,Engine.clamp(-3));
    assertEquals(5,Engine.clamp(42));
  }
  @Test public void aCorruptedWidgetPrefFallsBackToTheDefault(){
    assertEquals(0,WidgetArt.num("abc",0));
    assertEquals(0,WidgetArt.num("",0));
    assertEquals(0,WidgetArt.num(null,0));
    assertEquals(3,WidgetArt.num(" 3 ",0));
    assertEquals("a real number is kept",7,WidgetArt.num("7",2));
  }
}
