package com.instinct.sali;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowNotificationManager;
import org.robolectric.shadows.ShadowPendingIntent;
import static org.junit.Assert.*;
/** 1.10.9: the salawat reminder used to arrive silent. Its channel was created silent and the sound was
 *  played on the notification stream, which the phone mutes in vibrate mode and in Do Not Disturb. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class SalawatReminderTest {
  Context c;
  @Before public void setUp(){
    c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").putString("lang","ar").commit();
    org.robolectric.Shadows.shadowOf((android.app.Application)c).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
  }
  NotificationManager nm(){return (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);}
  ShadowNotificationManager snm(){return org.robolectric.Shadows.shadowOf(nm());}
  void start(int type){
    Intent i=new Intent(c,AlertService.class).putExtra("type",type).putExtra("idx",0);
    AlertService s=Robolectric.buildService(AlertService.class,i).create().get();
    s.onStartCommand(i,0,1);
  }
  /** A new channel id, because importance and sound are frozen once a channel exists: v1 was created silent. */
  @Test public void theReminderUsesAFreshHeadsUpChannel(){
    assertEquals("sali_salawat_v2",AlertService.SAL_CH);
    start(Salawat.SALAWAT);
    NotificationChannel ch=nm().getNotificationChannel(AlertService.SAL_CH);
    assertNotNull("the salawat channel must exist after a reminder",ch);
    assertEquals(NotificationManager.IMPORTANCE_HIGH,ch.getImportance());
    assertNull("the app plays the chosen zikr sound itself",ch.getSound());
    assertNull("the silent v1 channel is removed",nm().getNotificationChannel("sali_salawat_v1"));
  }
  @Test public void prayerAlertsKeepTheirOwnChannel(){
    start(Scheduler.ADHAN);
    assertNotNull(nm().getNotificationChannel("sali_alert_v1"));
    assertNull(nm().getNotificationChannel(AlertService.SAL_CH));
  }
  /** The tap reaches the receiver even when the system would refuse a foreground service, so it can fall back. */
  @Test public void theTapIsABroadcastToTheFallbackReceiver(){
    ShadowPendingIntent sp=org.robolectric.Shadows.shadowOf(W.salawatTap(c));
    assertTrue("a widget tap must not go straight to the foreground service",sp.isBroadcastIntent());
    assertEquals(SalawatTap.class.getName(),sp.getSavedIntent().getComponent().getClassName());
  }
  @Test public void withNotificationsBlockedTheTapOpensTheApp(){
    org.robolectric.Shadows.shadowOf((android.app.Application)c).denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
    ShadowPendingIntent sp=org.robolectric.Shadows.shadowOf(W.salawatTap(c));
    assertTrue(sp.isActivityIntent());
    assertEquals(MainActivity.class.getName(),sp.getSavedIntent().getComponent().getClassName());
  }
  @Test public void theReceiverStartsTheReminder(){
    new SalawatTap().onReceive(c,new Intent(SalawatTap.ACT));
    Intent started=org.robolectric.Shadows.shadowOf((android.app.Application)c).getNextStartedService();
    assertNotNull("the tap must start the alert service",started);
    assertEquals(AlertService.class.getName(),started.getComponent().getClassName());
    assertEquals(Salawat.SALAWAT,started.getIntExtra("type",-1));
  }
  /** "No sound" is a real choice: the notification still shows, and the run must not crash without a sound. */
  @Test public void noSoundStillPostsTheNotification(){
    Prefs.put(c,"sal_snd","none");
    assertNull(Salawat.pickSound(c));
    start(Salawat.SALAWAT);
    assertNotNull(snm().getNotification(AlertService.NID));
  }
  @Test public void vibrationIsOnUnlessHeTurnsItOff(){
    assertTrue(Prefs.b(c,"sal_vib",true));
    assertNotNull(Salawat.pickSound(c));
  }
}
