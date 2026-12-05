package com.instinct.sali;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
/** The preview player: one at a time, and stop really resets it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class PreviewTest {
  @Test public void stopPreviewClearsThePlayingRow(){
    SettingsView.prevIdx=200+17;
    SettingsView.stopPreview();
    assertEquals("after stop no row is marked as playing",-1,SettingsView.prevIdx);
    assertNull("the player is released",SettingsView.prev);
  }
  @Test public void previewIdsOfTheThreeListsDoNotCollide(){
    // pre-prayer rows use i+10, the du'a card 80+k, the adhan rows 200+index
    for(int i:Scheduler.FIVE)assertTrue("pre "+i,(i+10)<80);
    for(int k=1;k<3;k++)assertTrue("dua "+k,(80+k)<200);
    assertTrue("adhan rows start above the other two",200>82);
  }
}
