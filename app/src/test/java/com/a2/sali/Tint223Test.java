package com.a2.sali;
import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.util.Calendar;
import static org.junit.Assert.*;
/** 2.2.3: the page colour follows the hour, stays readable, and moves without a jump. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34)
public class Tint223Test {
  static Context c(){return org.robolectric.RuntimeEnvironment.getApplication();}
  static long at(int h,int m){
    Calendar cal=Calendar.getInstance(java.util.TimeZone.getTimeZone("Africa/Cairo"));
    cal.set(Calendar.HOUR_OF_DAY,h);cal.set(Calendar.MINUTE,m);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
    return cal.getTimeInMillis();
  }
  static double lum(int col){
    double[] v=new double[3];int[] ch={android.graphics.Color.red(col),android.graphics.Color.green(col),android.graphics.Color.blue(col)};
    for(int i=0;i<3;i++){double s=ch[i]/255.0;v[i]=s<=0.03928?s/12.92:Math.pow((s+0.055)/1.055,2.4);}
    return 0.2126*v[0]+0.7152*v[1]+0.0722*v[2];
  }
  static double contrast(int a,int b){double x=lum(a),y=lum(b);return (Math.max(x,y)+0.05)/(Math.min(x,y)+0.05);}
  /** Every hour of the day, in both themes: the text and the sub-text stay readable on the page. */
  @Test public void textStaysReadableAtEveryHour(){
    Context c=c();
    for(String theme:new String[]{"dark","light"}){
      c.getSharedPreferences("sali",0).edit().putString("theme",theme).commit();
      for(int h=0;h<24;h++){
        Engine.testNow=at(h,30);
        U.Th t=U.th(c);
        assertTrue(theme+" "+h+": text on page "+contrast(t.text,t.bg),contrast(t.text,t.bg)>=4.5);
        assertTrue(theme+" "+h+": sub-text on page "+contrast(t.sub,t.bg),contrast(t.sub,t.bg)>=3.0);
        assertTrue(theme+" "+h+": text on card "+contrast(t.text,t.card),contrast(t.text,t.card)>=4.5);
        assertTrue(theme+" "+h+": page gold "+contrast(t.goldText,t.bg),contrast(t.goldText,t.bg)>=4.5);
      }
    }
    Engine.testNow=0;
  }
  /** No jump: five minutes apart the page barely moves, while noon and night are clearly different. */
  @Test public void thePageDriftsInsteadOfJumping(){
    Context c=c();
    c.getSharedPreferences("sali",0).edit().putString("theme","dark").commit();
    Engine.testNow=at(5,20);int a=U.th(c).bg;
    Engine.testNow=at(5,25);int b=U.th(c).bg;
    int step=Math.max(Math.abs(android.graphics.Color.red(a)-android.graphics.Color.red(b)),
      Math.max(Math.abs(android.graphics.Color.green(a)-android.graphics.Color.green(b)),
               Math.abs(android.graphics.Color.blue(a)-android.graphics.Color.blue(b))));
    assertTrue("five minutes must not repaint the page: step "+step,step<=6);
    Engine.testNow=at(12,0);int noon=U.th(c).bg;
    Engine.testNow=at(23,0);int night=U.th(c).bg;
    int spread=Math.abs(android.graphics.Color.red(noon)-android.graphics.Color.red(night))
      +Math.abs(android.graphics.Color.green(noon)-android.graphics.Color.green(night))
      +Math.abs(android.graphics.Color.blue(noon)-android.graphics.Color.blue(night));
    assertTrue("noon and night must differ: spread "+spread,spread>=30);
    Engine.testNow=0;
  }
  /** The colour never steps: sampled every ten minutes the page moves by a few units at most, and the
   *  wrap at dawn (the position goes from just under 4 back to 0) is the same tone on both sides. */
  @Test public void theColourIsContinuousAllDay(){
    Context c=c();
    c.getSharedPreferences("sali",0).edit().putString("theme","dark").commit();
    int prev=-1;
    for(int m=0;m<=24*60;m+=10){
      Engine.testNow=at((m/60)%24,m%60);
      int bg=U.th(c).bg;
      if(prev>=0){
        int step=Math.max(Math.abs(android.graphics.Color.red(prev)-android.graphics.Color.red(bg)),
          Math.max(Math.abs(android.graphics.Color.green(prev)-android.graphics.Color.green(bg)),
                   Math.abs(android.graphics.Color.blue(prev)-android.graphics.Color.blue(bg))));
        assertTrue("step of "+step+" at minute "+m,step<=8);
      }
      prev=bg;
    }
    Engine.testNow=0;
  }
  /** The adhan alert carries the time once: the title has it, the body names the prayer only. */
  @Test public void theAlertShowsTheTimeOnce(){
    Context c=c();
    c.getSharedPreferences("sali",0).edit().putString("lang","ar").commit();
    Engine.testNow=at(12,5);
    String[] tt=AlertService.content(c,Scheduler.ADHAN,2);
    String time=Engine.fmt(c,Engine.day(c,0)[2]);
    int n=0,i=0;
    while((i=(tt[0]+" | "+tt[1]).indexOf(time,i))>=0){n++;i+=time.length();}
    assertEquals("time must appear once, title only: "+tt[0]+" / "+tt[1],1,n);
    Engine.testNow=0;
  }
}
