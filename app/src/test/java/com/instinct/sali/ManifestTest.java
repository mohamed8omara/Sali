package com.instinct.sali;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import java.util.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class ManifestTest {
  Context c;
  @Before public void setUp(){c=RuntimeEnvironment.getApplication();}
  @Test public void usesScheduleExactAlarmNotRestrictedUseExactAlarm() throws Exception{
    String[] perms=c.getPackageManager().getPackageInfo(c.getPackageName(),PackageManager.GET_PERMISSIONS).requestedPermissions;
    List<String> l=Arrays.asList(perms);
    assertTrue(l.contains("android.permission.SCHEDULE_EXACT_ALARM"));
    assertFalse(l.contains("android.permission.USE_EXACT_ALARM"));
  }
  @Test public void declaresNotificationPolicyAccessSoSaliAppearsInDndList() throws Exception{
    String[] perms=c.getPackageManager().getPackageInfo(c.getPackageName(),PackageManager.GET_PERMISSIONS).requestedPermissions;
    assertTrue(Arrays.asList(perms).contains("android.permission.ACCESS_NOTIFICATION_POLICY"));
  }
  @Test public void systemReceiverIsNotExported() throws Exception{
    assertFalse(c.getPackageManager().getReceiverInfo(new ComponentName(c,SystemReceiver.class),0).exported);
  }
}
