package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class RingProbeTest {
  @Test public void probe() throws Exception{
    Context c=RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("theme","dark").commit();
    U.Th th=U.th(c);
    Bitmap b=Bitmap.createBitmap(1100,760,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);cv.drawColor(th.card);
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setTypeface(U.font(c,false));p.setTextSize(110);p.setColor(0xFFF6F1E3);
    cv.drawText("٠١٢٣٤٥٦٧٨٩",40,140,p);
    Ring r=new Ring(c,th);r.setInk(0xFFF6F1E3,0xB3FBF7EA);r.setCaption("ساعة دقيقة ثانية");
    r.set("01:06:36",0.68f);
    r.measure(android.view.View.MeasureSpec.makeMeasureSpec(560,android.view.View.MeasureSpec.EXACTLY),
              android.view.View.MeasureSpec.makeMeasureSpec(560,android.view.View.MeasureSpec.EXACTLY));
    r.layout(0,0,560,560);
    cv.save();cv.translate(20,180);r.draw(cv);cv.restore();
    new File("/tmp/shots").mkdirs();
    FileOutputStream o=new FileOutputStream("/tmp/shots/ring_probe.png");b.compress(Bitmap.CompressFormat.PNG,100,o);o.close();
  }
}
