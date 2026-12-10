package com.instinct.sali;
import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import static org.junit.Assert.*;
/** The downloadable adhan sounds: the catalog, the file lifecycle, and what the app does when a file is missing. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class AdhanDownloadTest {
  Context app(){return RuntimeEnvironment.getApplication();}
  void clean(){AdhanDL.F=AdhanDL::http;for(AdhanDL.Sound s:AdhanDL.ALL)AdhanDL.delete(app(),s.id);Prefs.reset(app());}
  static void fakeFetcher(int bytes){AdhanDL.F=(url,part,p)->{
    try(FileOutputStream o=new FileOutputStream(part)){o.write(new byte[bytes]);}
    if(p!=null)p.onProgress(bytes,bytes);};}
  @Test public void theCatalogIsHttpsAndComplete(){
    assertEquals(23,AdhanDL.ALL.length); // 1.10.8: + Nasser Al-Qatami (islamweb)
    int fajr=0;
    for(AdhanDL.Sound s:AdhanDL.ALL){
      assertTrue("not https: "+s.url(),s.url().startsWith("https://"));
      assertTrue("no id in the url: "+s.url(),s.url().endsWith("/"+s.id));
      assertTrue("no size for "+s.id,s.bytes>0);
      assertTrue("no name for "+s.id,s.name.length()>0);
      if(s.fajr)fajr++;
    }
    assertEquals("four Fajr adhans",4,fajr);
  }
  @Test public void aPartialDownloadIsNeverUsable(){
    clean();
    AdhanDL.F=(url,part,p)->{
      try(FileOutputStream o=new FileOutputStream(part)){o.write(new byte[4096]);}
      throw new IOException("connection lost");
    };
    try{AdhanDL.fetchBlocking(app(),"455084",null);fail("the failure must reach the caller");}catch(Exception expected){}
    assertTrue("a part file is kept for resuming",AdhanDL.part(app(),"455084").length()>0);
    assertFalse("a half file must not count as downloaded",AdhanDL.ready(app(),"455084"));
    for(String id:Snd.idsFor(app(),2))assertNotEquals("dl:455084",id);
    Prefs.put(app(),"snd_2","dl:455084");
    assertEquals("a missing file falls back to the default adhan","azan_ghamdi",Snd.sel(app(),2));
  }
  @Test public void aFinishedDownloadBecomesAvailableAndIsChosen(){
    clean();fakeFetcher(8192);
    try{AdhanDL.fetchBlocking(app(),"455084",null);}catch(Exception e){fail("download failed: "+e);}
    assertTrue(AdhanDL.ready(app(),"455084"));
    assertFalse("the part file is gone after a clean finish",AdhanDL.part(app(),"455084").exists());
    boolean listed=false;for(String id:Snd.idsFor(app(),2))if(id.equals("dl:455084"))listed=true;
    assertTrue("a downloaded sound must appear in the prayer picker",listed);
    AdhanDL.choose(app(),AdhanDL.byId("455084"));
    for(int i:Scheduler.FIVE)if(i!=0)assertEquals("dl:455084",Snd.sel(app(),i));
    assertEquals("a normal adhan must not take over Fajr","azan_harak",Snd.sel(app(),0));
  }
  @Test public void aFajrSoundIsChosenForFajrOnly(){
    clean();fakeFetcher(4096);
    try{AdhanDL.fetchBlocking(app(),"452804",null);}catch(Exception e){fail(e.toString());}
    AdhanDL.choose(app(),AdhanDL.byId("452804"));
    assertEquals("dl:452804",Snd.sel(app(),0));
    for(int i:Scheduler.FIVE)if(i!=0)assertEquals("azan_ghamdi",Snd.sel(app(),i));
  }
  @Test public void deletingPutsThePrayersBackOnTheDefault(){
    clean();fakeFetcher(4096);
    try{AdhanDL.fetchBlocking(app(),"455084",null);}catch(Exception e){fail(e.toString());}
    AdhanDL.choose(app(),AdhanDL.byId("455084"));
    AdhanDL.forget(app(),"455084");
    assertFalse(AdhanDL.ready(app(),"455084"));
    for(int i:Scheduler.FIVE)assertNotEquals("dl:455084",Snd.sel(app(),i));
    assertEquals("azan_ghamdi",Snd.sel(app(),2));
  }
  @Test public void aMissingFileNeverLeavesThePrayerSilent(){
    clean();fakeFetcher(4096);
    try{AdhanDL.fetchBlocking(app(),"88633",null);}catch(Exception e){fail(e.toString());}
    AdhanDL.choose(app(),AdhanDL.byId("88633"));
    assertEquals("dl:88633",Snd.sel(app(),3));
    AdhanDL.file(app(),"88633").delete();
    assertEquals("azan_ghamdi",Snd.sel(app(),3));
  }
}
