package com.instinct.sali;
import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class AdhanGuardTest {
  @Test public void secondAlertDoesNotCutPlayingAdhan(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
    AlertService s=Robolectric.buildService(AlertService.class).create().get();
    MediaPlayer first=new MediaPlayer();
    s.mp=first;s.adhanActive=true;s.curNotif=new Notification.Builder(c,"x").setSmallIcon(R.drawable.ic_notif).build();
    for(int t:new int[]{Scheduler.POST_ADHAN,Scheduler.PRE,Scheduler.ADHAN,-99}){
      s.onStartCommand(new Intent(c,AlertService.class).putExtra("type",t).putExtra("idx",2),0,2);
      assertTrue(s.adhanActive);
      assertSame(first,s.mp);
    }
    s.onStartCommand(new Intent(c,AlertService.class).setAction("stop"),0,3);
    assertFalse(s.adhanActive);
    assertNull(s.mp);
  }
}
