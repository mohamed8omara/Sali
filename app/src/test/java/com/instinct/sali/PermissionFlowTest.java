package com.instinct.sali;
import android.Manifest;
import android.content.pm.PackageManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowLooper;
import static org.junit.Assert.*;
/** First-run permissions: one request at a time, location first, and no ask lost to a dropped request. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class PermissionFlowTest {
  static final String[] LOC={Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION};
  static final String[] NOTIF={Manifest.permission.POST_NOTIFICATIONS};
  android.app.Application app(){return RuntimeEnvironment.getApplication();}
  void fresh(){app().getSharedPreferences("sali",0).edit().clear().putString("lang","ar").commit();}
  ActivityController<MainActivity> controller(){return Robolectric.buildActivity(MainActivity.class).create();}
  MainActivity launch(){
    ActivityController<MainActivity> ctl=controller().start().resume().visible();
    ShadowLooper.idleMainLooper();
    return ctl.get();
  }
  static ShadowActivity.PermissionsRequest last(MainActivity a){return org.robolectric.Shadows.shadowOf(a).getLastRequestedPermission();}
  @Test public void nothingIsRequestedInsideOnCreate(){
    fresh();
    ActivityController<MainActivity> ctl=controller();
    assertNull("onCreate itself must not request permissions",last(ctl.get()));
    ctl.start().resume().visible();
    ShadowLooper.idleMainLooper();
    assertNotNull("the flow never ran once the window was up",last(ctl.get()));
  }
  @Test public void locationIsAskedFirstThenNotifications(){
    fresh();
    MainActivity a=launch();
    ShadowActivity.PermissionsRequest r=last(a);
    assertNotNull(r);
    assertEquals("location must be the first question",300,r.requestCode);
    assertArrayEquals(LOC,r.requestedPermissions);
    a.onRequestPermissionsResult(300,LOC,new int[]{PackageManager.PERMISSION_GRANTED,PackageManager.PERMISSION_GRANTED});
    ShadowLooper.idleMainLooper();
    r=last(a);
    assertEquals("notifications come next, after the location answer",301,r.requestCode);
    assertArrayEquals(NOTIF,r.requestedPermissions);
    a.onRequestPermissionsResult(301,NOTIF,new int[]{PackageManager.PERMISSION_GRANTED});
    ShadowLooper.idleMainLooper();
    r=last(a);
    assertEquals("no further runtime request after both answers",301,r.requestCode);
  }
  @Test public void refusingLocationIsNotRepeatedOnTheNextLaunch(){
    org.robolectric.Shadows.shadowOf(app()).grantPermissions(NOTIF); // nothing else left to ask
    fresh();
    MainActivity a=launch();
    a.onRequestPermissionsResult(300,LOC,new int[]{PackageManager.PERMISSION_DENIED,PackageManager.PERMISSION_DENIED});
    ShadowLooper.idleMainLooper();
    assertTrue("the answer must be recorded",Prefs.b(app(),"loc_asked2",false));
    MainActivity b=launch();
    assertNull("a refusal must not be asked again on its own",last(b));
  }
  @Test public void anInstallCarryingOnlyTheOldFlagStillGetsOneAsk(){
    fresh();
    app().getSharedPreferences("sali",0).edit().putBoolean("loc_asked",true).commit();
    MainActivity a=launch();
    ShadowActivity.PermissionsRequest r=last(a);
    assertNotNull(r);
    assertEquals("the broken flag must not silence the fixed flow",300,r.requestCode);
    assertArrayEquals(LOC,r.requestedPermissions);
  }
  @Test public void locationAlreadyGrantedGoesStraightToNotifications(){
    fresh();
    org.robolectric.Shadows.shadowOf(app()).grantPermissions(LOC);
    MainActivity a=launch();
    ShadowActivity.PermissionsRequest r=last(a);
    assertNotNull(r);
    assertEquals(301,r.requestCode);
    assertTrue("a granted permission counts as answered",Prefs.b(app(),"loc_asked2",false));
  }
  @Test public void aManualCityInstallIsNotAskedForLocation(){
    fresh();
    app().getSharedPreferences("sali",0).edit().putBoolean("auto_loc",false).commit();
    MainActivity a=launch();
    ShadowActivity.PermissionsRequest r=last(a);
    assertNotNull(r);
    assertEquals("no location question when the city is set by hand",301,r.requestCode);
    assertTrue(Prefs.b(app(),"loc_asked2",false));
  }
}
