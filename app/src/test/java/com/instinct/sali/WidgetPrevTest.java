package com.instinct.sali;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import static org.junit.Assert.*;
/** 1.10.1: Settings carries a live preview of all five widgets. Each preview must draw the artwork and,
 *  except for the tall clock, the countdown row. The renders are written to /tmp/shots for inspection. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class WidgetPrevTest {
  static final String[] NM={"day","small","medium","large","vert"};
  Context app(){
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("tz","Africa/Cairo").putString("lang","ar").commit();
    return c;
  }
  @Test public void everyWidgetGetsAPreview(){
    Context c=app();
    new File("/tmp/shots").mkdirs();
    for(int k=0;k<5;k++){
      View v=WidgetPrev.make(c,k);
      assertNotNull("preview "+NM[k],v);
      int w=U.dp(c,WidgetPrev.PX[k][0]),h=U.dp(c,WidgetPrev.PX[k][1]);
      v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
      v.layout(0,0,w,h);
      assertEquals(w,v.getMeasuredWidth());
      assertEquals(h,v.getMeasuredHeight());
      View row=v.findViewById(R.id.cdrow);
      assertNotNull(row);
      if(k==4)assertEquals("the tall clock has no countdown",View.GONE,row.getVisibility());
      else assertEquals("countdown row on "+NM[k],View.VISIBLE,row.getVisibility());
      android.widget.ImageView img=v.findViewById(R.id.img);
      assertNotNull("artwork on "+NM[k],img.getDrawable());
      Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
      v.draw(new Canvas(b));
      try{FileOutputStream fo=new FileOutputStream("/tmp/shots/prev_"+NM[k]+".png");b.compress(Bitmap.CompressFormat.PNG,100,fo);fo.close();}catch(Exception e){fail("render "+NM[k]+": "+e);}
      assertTrue("preview "+NM[k]+" is not blank",notBlank(b));
    }
  }
  static boolean notBlank(Bitmap b){
    for(int y=0;y<b.getHeight();y+=7)for(int x=0;x<b.getWidth();x+=7)if((b.getPixel(x,y)>>>24)>0)return true;
    return false;
  }
}
