package com.instinct.sali;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
/** 1.10.1: the OTA check reads the GitHub release, takes the versionCode from the APK asset name and
 *  only offers what is actually newer than the installed build. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class UpdaterTest {
  static final String REL="{\"tag_name\":\"v1.10.1\",\"name\":\"صَلِّ 1.10.1\",\"body\":\"notes\",\"assets\":["
    +"{\"name\":\"SALI-1.10.1-32.apk\",\"browser_download_url\":\"https://github.com/mohamed8omara/Sali/releases/download/v1.10.1/SALI-1.10.1-32.apk\"},"
    +"{\"name\":\"checksums.txt\",\"browser_download_url\":\"https://example.invalid/c.txt\"}]}";

  @Test public void readsTheApkAssetAndItsVersionCode(){
    Updater.Rel r=Updater.parse(REL);
    assertNotNull(r);
    assertEquals(32,r.code);
    assertEquals("v1.10.1",r.tag);
    assertEquals("https://github.com/mohamed8omara/Sali/releases/download/v1.10.1/SALI-1.10.1-32.apk",r.url);
    assertTrue(r.name.contains("1.10.1"));
  }
  @Test public void takesTheHighestApkWhenSeveralAreAttached(){
    String js=REL.replace("}]}","},{\"name\":\"SALI-1.11.0-33.apk\",\"browser_download_url\":\"https://x/33.apk\"}]}");
    Updater.Rel r=Updater.parse(js);
    assertNotNull(r);
    assertEquals(33,r.code);
    assertEquals("https://x/33.apk",r.url);
  }
  @Test public void ignoresReleasesWithoutAnApk(){
    assertNull(Updater.parse("{\"tag_name\":\"v9\",\"assets\":[{\"name\":\"notes.md\",\"browser_download_url\":\"https://x/n.md\"}]}"));
    assertNull(Updater.parse("{\"tag_name\":\"v9\"}"));
    assertNull(Updater.parse("not json"));
    assertNull(Updater.parse("{}"));
  }
  @Test public void knowsTheInstalledVersion(){
    Context c=RuntimeEnvironment.getApplication();
    assertTrue("versionCode must be readable",Updater.curCode(c)>0);
    assertNotNull(Updater.curName(c));
    assertFalse(Updater.curName(c).isEmpty());
  }
  @Test public void aNewerReleaseIsOnlyOfferedWhenItsCodeIsHigher(){
    int cur=Updater.curCode(RuntimeEnvironment.getApplication());
    String same=REL.replace("-32.apk","-"+cur+".apk");
    assertFalse("the same versionCode is not an update",Updater.parse(same).code>cur);
    String newer=REL.replace("-32.apk","-"+(cur+1)+".apk");
    assertTrue(Updater.parse(newer).code>cur);
  }

  // ---- 1.10.4: one download per version, kept where he can see it, cleared once installed
  java.io.File fake(Context c,int code) throws Exception{
    java.io.File f=new java.io.File(c.getCacheDir(),"update-"+code+".apk");
    java.io.FileOutputStream o=new java.io.FileOutputStream(f);
    o.write(new byte[1200000]);o.close();
    return f;
  }
  @Test public void aDownloadedVersionIsRememberedWhileTheFileIsThere() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    java.io.File f=fake(c,40);
    Updater.remember(c,40,f,"SALI-1.10.9-40.apk",true);
    assertTrue(Updater.recorded(c,40));
    assertEquals("a file that is not a real APK is never ready to install",0,Updater.readyCode(c));
    assertFalse("another version is not this file",Updater.recorded(c,41));
  }
  @Test public void aDeletedOrBrokenFileMeansOneMoreDownload() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    java.io.File f=fake(c,41);
    Updater.remember(c,41,f,"SALI-1.10.9-41.apk",false);
    assertTrue(f.delete());
    assertFalse(Updater.recorded(c,41));
    assertEquals("nothing ready, so the updater downloads once",0,Updater.readyCode(c));
    java.io.File tiny=new java.io.File(c.getCacheDir(),"tiny.apk");
    java.io.FileOutputStream o=new java.io.FileOutputStream(tiny);o.write(new byte[10]);o.close();
    Updater.remember(c,42,tiny,"x.apk",false);
    assertFalse("a truncated file is not an update",Updater.recorded(c,42));
  }
  @Test public void aFinishedInstallClearsTheState() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    java.io.File f=fake(c,43);
    Updater.remember(c,43,f,"SALI-1.10.9-43.apk",true);
    Updater.clearDownload(c);
    assertFalse(f.exists());
    assertEquals(0,Updater.readyCode(c));
  }
  @Test public void theAssetNameIsKeptForTheDownloadsCopy(){
    assertEquals("SALI-1.10.1-32.apk",Updater.parse(REL).asset);
  }

  // ---- a file that is not really this app, this version, signed with this key, is never offered as ready
  @Test public void aFileThatIsNotARealApkIsNeverReady() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    java.io.File f=fake(c,44); // 1.2 MB of zeros: passes the size test, is not an APK
    Updater.remember(c,44,f,"SALI-1.10.9-44.apk",false);
    assertTrue("the size check alone would trust it",Updater.recorded(c,44));
    assertFalse("but it is not a package",Updater.verified(c,f,44));
    assertFalse(Updater.haveFile(c,44));
    assertEquals("so the updater treats it as not downloaded",0,Updater.readyCode(c));
  }
  @Test public void aMissingFileIsNotReady(){
    Context c=RuntimeEnvironment.getApplication();
    java.io.File gone=new java.io.File(c.getCacheDir(),"never-written.apk");
    Updater.remember(c,45,gone,"SALI-1.10.9-45.apk",false);
    assertFalse(Updater.haveFile(c,45));
    assertEquals(0,Updater.readyCode(c));
  }
  @Test public void theDownloadsCopyIsOnlyClaimedWhenConfirmed() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    java.io.File f=fake(c,46);
    Updater.remember(c,46,f,"SALI-1.10.9-46.apk",true);
    assertTrue(Prefs.b(c,"upd_saved",false));
    Updater.remember(c,46,f,"SALI-1.10.9-46.apk",false);
    assertFalse("an unconfirmed copy is not reported as saved",Prefs.b(c,"upd_saved",true));
  }
}
