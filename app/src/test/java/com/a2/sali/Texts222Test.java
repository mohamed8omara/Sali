package com.a2.sali;
import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
/** 2.2.2: the wording corrections from the text audit, pinned so the exact characters stay. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class Texts222Test {
  static Context c(){return org.robolectric.RuntimeEnvironment.getApplication();}
  static void lang(String l){c().getSharedPreferences("sali",0).edit().putString("lang",l).commit();}

  /** An-Nisa 103 carries the shadda on the meem of «مَّوْقُوتًا», as the mushaf prints it. */
  @Test public void nisa103KeepsTheShadda(){
    boolean found=false;
    for(String v:Ayah.AR)if(v.contains("كَانَتْ عَلَى الْمُؤْمِنِينَ")){found=true;
      assertTrue("shadda on the meem: "+v,v.contains("كِتَابًا مَّوْقُوتًا"));}
    assertTrue(found);
  }
  /** Al-Ankabut 45 keeps the dagger alef in «تَنْهَىٰ». */
  @Test public void ankabut45KeepsTheDaggerAlef(){
    boolean found=false;
    for(String v:Ayah.AR)if(v.contains("تَنْهَى")){found=true;assertTrue(v,v.contains("تَنْهَى\u0670"));}
    assertTrue(found);
  }
  /** The English adhan alert no longer repeats the prayer name that the title already carries. */
  @Test public void englishAdhanDoesNotRepeatTheName(){
    lang("en");
    String[] tt=AlertService.content(c(),Scheduler.ADHAN,0);
    assertEquals("It is time for prayer",tt[1]);
    assertFalse("title keeps the prayer: "+tt[0],tt[0].isEmpty());
    lang("ar");
  }
  /** Arabic keeps its own sentence. */
  @Test public void arabicAdhanKeepsItsSentence(){
    lang("ar");
    String[] tt=AlertService.content(c(),Scheduler.ADHAN,0);
    assertEquals("حان الآن وقت صلاة "+Engine.name(c(),0),tt[1]);
  }
}
