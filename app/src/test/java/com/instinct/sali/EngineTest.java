package com.instinct.sali;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
/** Pure-math checks of Engine against an independent NOAA/Spencer implementation. */
public class EngineTest {
  static double[] noaa(int y,int m,int d,double lat,double lng){
    Calendar c=Calendar.getInstance(TimeZone.getTimeZone("UTC"));c.clear();c.set(y,m-1,d);
    int doy=c.get(Calendar.DAY_OF_YEAR);double g=2*Math.PI/365*(doy-1);
    double eq=229.18*(0.000075+0.001868*Math.cos(g)-0.032077*Math.sin(g)-0.014615*Math.cos(2*g)-0.040849*Math.sin(2*g));
    double dec=0.006918-0.399912*Math.cos(g)+0.070257*Math.sin(g)-0.006758*Math.cos(2*g)+0.000907*Math.sin(2*g)-0.002697*Math.cos(3*g)+0.00148*Math.sin(3*g);
    double la=Math.toRadians(lat);
    double ha=Math.toDegrees(Math.acos(Math.cos(Math.toRadians(90.833))/(Math.cos(la)*Math.cos(dec))-Math.tan(la)*Math.tan(dec)));
    return new double[]{720-4*(lng+ha)-eq,720-4*lng-eq,720-4*(lng-ha)-eq}; // sunrise, noon, sunset (UTC minutes)
  }
  static double utcMin(long t,int y,int m,int d){return (t-Engine.utcMidnight(y,m,d))/60000.0;}
  static final Object[][] CASES={
    {"Cairo",30.0444,31.2357},{"Mecca",21.4225,39.8262},{"London",51.5074,-0.1278},
    {"NewYork",40.7128,-74.0060},{"Jakarta",-6.2088,106.8456},{"Sydney",-33.8688,151.2093}};
  static final int[][] DATES={{2026,3,20},{2026,6,21},{2026,9,23},{2026,12,3},{2027,1,15}};
  @Test public void sunriseNoonSunsetMatchIndependentFormula(){
    for(Object[] cs:CASES)for(int[] dt:DATES){
      double lat=(Double)cs[1],lng=(Double)cs[2];
      long[] t=Engine.calc(dt[0],dt[1],dt[2],lat,lng,"mwl",false);
      double[] r=noaa(dt[0],dt[1],dt[2],lat,lng);
      String w=cs[0]+" "+Arrays.toString(dt);
      assertEquals(w+" sunrise",r[0],utcMin(t[1],dt[0],dt[1],dt[2]),3.0);
      assertEquals(w+" dhuhr",r[1]+1,utcMin(t[2],dt[0],dt[1],dt[2]),3.0);
      assertEquals(w+" maghrib",r[2],utcMin(t[4],dt[0],dt[1],dt[2]),3.0);
    }
  }
  @Test public void orderIsMonotonicForNormalLatitudes(){
    for(Object[] cs:CASES)for(int[] dt:DATES){
      long[] t=Engine.calc(dt[0],dt[1],dt[2],(Double)cs[1],(Double)cs[2],"egypt",false);
      for(int i=1;i<6;i++)assertTrue(cs[0]+" "+Arrays.toString(dt)+" idx "+i,t[i]>t[i-1]);
    }
  }
  @Test public void hanafiAsrIsLaterThanShafii(){
    long[] a=Engine.calc(2026,12,3,30.0444,31.2357,"egypt",false),b=Engine.calc(2026,12,3,30.0444,31.2357,"egypt",true);
    assertTrue(b[3]>a[3]);assertEquals(a[2],b[2]);assertEquals(a[4],b[4]);
  }
  @Test public void cairoDecemberRegression(){ // local = UTC+2; values are the app's own output, kept to catch accidental changes
    long[] t=Engine.calc(2026,12,3,30.0444,31.2357,"egypt",false);
    int[] expect={5*60+3,6*60+35,11*60+46,14*60+36,16*60+55,18*60+17};
    for(int i=0;i<6;i++)assertEquals("idx "+i,expect[i],utcMin(t[i],2026,12,3)+120,2.0);
  }
  @Test public void ummAlquraIshaIsNinetyMinutesAfterMaghrib(){
    long[] t=Engine.calc(2026,12,3,21.4225,39.8262,"ummqura",false);
    assertEquals(90*60000L,t[5]-t[4],60000L);
  }
  @Test public void polarSummerFallsBackWithoutNaN(){
    long[] t=Engine.calc(2026,6,21,69.65,18.96,"mwl",false); // Tromso, no real night
    for(long x:t)assertTrue(x>0);
    for(int i=1;i<6;i++)assertTrue("idx "+i,t[i]>=t[i-1]);
  }
  @Test public void nextIdx(){
    long[] t={10,20,30,40,50,60};
    assertEquals(0,Engine.nextIdx(t,5));assertEquals(3,Engine.nextIdx(t,35));assertEquals(-1,Engine.nextIdx(t,60));
  }
  @Test public void qiblaKnownBearings(){
    assertEquals(136.1,Engine.qibla(30.0444,31.2357),0.5);   // Cairo
    assertEquals(118.99,Engine.qibla(51.5074,-0.1278),1.0);  // London
    assertEquals(58.5,Engine.qibla(40.7128,-74.0060),1.0);   // New York
    assertEquals(1287,Engine.distKm(30.0444,31.2357),10);
  }
}
