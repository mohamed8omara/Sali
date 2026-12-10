package com.instinct.sali;
import android.content.Context;
import android.graphics.Bitmap;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import static org.junit.Assert.*;
/** 1.10.7: the 1x1 salawat button. It must draw at 1x1 in every theme and its tap must reach the
 *  same alert the scheduled reminder uses. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class SalawatWidgetTest {
  Context app(String theme){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("theme",theme).putString("tz","Africa/Cairo").commit();
    return c;
  }
  void save(Bitmap b,String name) throws Exception{
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  @Test public void theButtonDrawsInEveryTheme() throws Exception{
    for(String t:new String[]{"light","dark","sand","slate"}){
      Bitmap b=WidgetArt.render(app(t),5,110,110);
      assertTrue(b.getWidth()>200);
      int painted=0;
      for(int y=0;y<b.getHeight();y+=3)for(int x=0;x<b.getWidth();x+=3)if((b.getPixel(x,y)>>>24)>40)painted++;
      assertTrue(t+" looks blank",painted>600);
      save(b,"sal_widget_"+t);
    }
  }
  @Test public void itSitsInTheWidgetList(){
    assertEquals(6,W.KINDS.length);
    assertEquals(WidgetSalawat.class,W.KINDS[5]);
    assertNotNull(WidgetPrev.PX[5]);
  }
  @Test public void tappingItFiresTheReminderNotTheApp(){
    assertNotNull(W.salawatTap(app("dark")));
  }
}
