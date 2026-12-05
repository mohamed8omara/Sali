package com.instinct.sali;
import android.app.NotificationManager;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowNotificationManager;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class OngoingToggleTest {
  @Test public void switchOffCancelsAndOnPostsAgain(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").commit();
    org.robolectric.Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
    ShadowNotificationManager sn=org.robolectric.Shadows.shadowOf((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE));
    Scheduler.refreshAll(c);
    assertNotNull(sn.getNotification(4300));
    assertTrue(sn.getNotification(4300).flags!=0);
    Prefs.put(c,"ongoing_on",false);Scheduler.refreshAll(c);
    assertNull(sn.getNotification(4300));
    Prefs.put(c,"ongoing_on",true);Scheduler.refreshAll(c);
    assertNotNull(sn.getNotification(4300));
  }
}
