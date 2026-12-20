package com.a2.sali;
import android.app.Activity;
import android.graphics.*;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
/** Renders the update card: while downloading (40%) and when the file is ready. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=34,qualifiers="w411dp-h891dp-xxhdpi")
public class UpdateCardTest {
  void save(Bitmap b,String name) throws Exception{
    new File("/tmp/shots").mkdirs();
    try(FileOutputStream o=new FileOutputStream("/tmp/shots/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
  void shot(String theme,int pct,boolean done,String name) throws Exception{
    Activity a=Robolectric.buildActivity(MainActivity.class).create().start().resume().visible().get();
    android.content.Context c=a;
    c.getSharedPreferences("sali",0).edit().clear().putString("lang","ar").putString("theme",theme).commit();
    U.Th th=U.th(c);
    UpdateCard card=new UpdateCard(c,th,"1.12.2");
    if(done)card.done();else card.set(pct);
    View v=card.root;
    int w=Math.round(340*c.getResources().getDisplayMetrics().density);
    v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
    v.layout(0,0,w,v.getMeasuredHeight());
    Bitmap b=Bitmap.createBitmap(w+80,v.getMeasuredHeight()+80,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);cv.drawColor(th.dark?0xFF07211A:0xFFF6F1E3);
    cv.translate(40,40);v.draw(cv);
    save(b,name);
  }
  @Test public void card(){
    try{
      shot("dark",40,false,"update_card_40_dark");
      shot("dark",100,true,"update_card_done_dark");
      shot("light",40,false,"update_card_40_light");
      shot("light",100,true,"update_card_done_light");
    }catch(Exception e){throw new RuntimeException(e);}
  }
}
