package com.instinct.sali;
import android.content.Context;
import java.util.*;
/** Prayer time engine: pure calculation (calc) + settings-aware wrapper (day). */
public class Engine {
  static final String[] ID={"fajr","sunrise","dhuhr","asr","maghrib","isha"};
  static final String[] AR={"الفجر","الشروق","الظهر","العصر","المغرب","العشاء"};
  static final String[] EN={"Fajr","Sunrise","Dhuhr","Asr","Maghrib","Isha"};
  static final String[] METHODS={"egypt","mwl","ummqura","karachi","isna","kuwait"};
  static final String[] METHOD_AR={"الهيئة المصرية العامة للمساحة","رابطة العالم الإسلامي","أم القرى (مكة)","جامعة العلوم الإسلامية بكراتشي","أمريكا الشمالية (ISNA)","الكويت"};
  static final String[] METHOD_EN={"Egyptian General Authority of Survey","Muslim World League","Umm al-Qura (Makkah)","Univ. of Islamic Sciences, Karachi","North America (ISNA)","Kuwait"};
  static String name(Context c,int i){return Prefs.ar(c)?AR[i]:EN[i];}
  static double fajrAngle(String m){switch(m){case "mwl":return 18;case "ummqura":return 18.5;case "karachi":return 18;case "isna":return 15;case "kuwait":return 18;default:return 19.5;}}
  static double ishaAngle(String m){switch(m){case "mwl":return 17;case "karachi":return 18;case "isna":return 15;case "kuwait":return 17.5;default:return 17.5;}}
  static final double R=Math.PI/180;
  /** returns UTC millis for fajr,sunrise,dhuhr,asr,maghrib,isha for civil date y-m-d at the location. */
  public static long[] calc(int y,int m,int d,double lat,double lng,String method,boolean hanafi){
    double jd=Date2jd(y,m,d)+0.0, n=jd-2451545.0;
    double L=((280.46+0.9856474*n)%360+360)%360, g=((357.528+0.9856003*n)%360)*R;
    double lam=(L+1.915*Math.sin(g)+0.02*Math.sin(2*g))*R, eps=(23.439-0.0000004*n)*R;
    double dec=Math.asin(Math.sin(eps)*Math.sin(lam));
    double ra=Math.atan2(Math.cos(eps)*Math.sin(lam),Math.cos(lam))/R/15;
    double eqt=L/15-ra; eqt=((eqt+12)%24+24)%24-12;
    double noon=12-lng/15-eqt;
    double fa=fajrAngle(method);
    double sr=noon-ha(-0.833,lat,dec), ss=noon+ha(-0.833,lat,dec);
    double asrAlt=Math.atan(1.0/((hanafi?2:1)+Math.tan(Math.abs(lat*R-dec))))/R;
    double asr=noon+ha(asrAlt,lat,dec);
    double fj=noon-ha(-fa,lat,dec);
    double is= method.equals("ummqura")? ss+1.5 : noon+ha(-ishaAngle(method),lat,dec);
    if(Double.isNaN(sr)||Double.isNaN(ss)){sr=noon-6;ss=noon+6;}
    if(Double.isNaN(asr))asr=noon+3;
    double night=24-(ss-sr);
    if(Double.isNaN(fj))fj=sr-night/7;
    if(Double.isNaN(is))is=ss+night/7;
    long base=utcMidnight(y,m,d);
    double dh=noon+1.0/60; // 1 minute after transit
    double[] h={fj,sr,dh,asr,ss,is};
    long[] out=new long[6];
    for(int i=0;i<6;i++)out[i]=base+Math.round(h[i]*3600000.0/60000.0)*60000L; // round to whole minutes
    return out;
  }
  static double ha(double altDeg,double lat,double dec){
    double v=(Math.sin(altDeg*R)-Math.sin(lat*R)*Math.sin(dec))/(Math.cos(lat*R)*Math.cos(dec));
    if(v<-1||v>1)return Double.NaN;return Math.acos(v)/R/15;
  }
  static long utcMidnight(int y,int m,int d){Calendar c=Calendar.getInstance(TimeZone.getTimeZone("UTC"));c.clear();c.set(y,m-1,d,0,0,0);return c.getTimeInMillis();}
  static double Date2jd(int y,int m,int d){return utcMidnight(y,m,d)/86400000.0+2440587.5+0.5;}

  static TimeZone tz(Context c){String id=Prefs.s(c,"tz","");return id.isEmpty()?TimeZone.getDefault():TimeZone.getTimeZone(id);}
  static double lat(Context c){return Prefs.dbl(c,"lat",30.0444);}
  static double lng(Context c){return Prefs.dbl(c,"lng",31.2357);}
  static String city(Context c){return Prefs.s(c,"city",Prefs.ar(c)?"القاهرة":"Cairo");}
  /** Times for the civil day (today+delta) in the user's timezone, including manual offsets. */
  public static long[] day(Context c,int delta){
    Calendar cal=Calendar.getInstance(tz(c));cal.setTimeInMillis(System.currentTimeMillis());cal.add(Calendar.DAY_OF_YEAR,delta);
    return dayFor(c,cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)+1,cal.get(Calendar.DAY_OF_MONTH));
  }
  public static long[] dayFor(Context c,int y,int m,int d){
    long[] t=calc(y,m,d,lat(c),lng(c),Prefs.s(c,"method","egypt"),Prefs.b(c,"hanafi",false));
    long dst=Prefs.i(c,"dst",0)*3600000L;
    for(int i=0;i<6;i++)t[i]+=Prefs.i(c,"off_"+i,0)*60000L+dst;
    return t;
  }
  static String dayKey(Context c){Calendar cal=Calendar.getInstance(tz(c));return cal.get(Calendar.YEAR)+""+(cal.get(Calendar.MONTH)+1)+"_"+cal.get(Calendar.DAY_OF_MONTH);}
  static int nextIdx(long[] t,long now){for(int i=0;i<6;i++)if(t[i]>now)return i;return -1;}
  static boolean arDigits(Context c){String m=Prefs.s(c,"num","auto");return m.equals("ar")||(m.equals("auto")&&Prefs.ar(c));}
  static String digits(Context c,String s){
    if(!arDigits(c))return s;StringBuilder b=new StringBuilder();
    for(char ch:s.toCharArray())b.append(ch>='0'&&ch<='9'?(char)('\u0660'+(ch-'0')):ch);return b.toString();}
  static String fmt(Context c,long t){
    Calendar cal=Calendar.getInstance(tz(c));cal.setTimeInMillis(t);
    int h=cal.get(Calendar.HOUR_OF_DAY),mi=cal.get(Calendar.MINUTE);
    if(Prefs.b(c,"h24",false))return digits(c,String.format(Locale.US,"%02d:%02d",h,mi));
    int h12=h%12==0?12:h%12;boolean pm=h>=12;
    return digits(c,String.format(Locale.US,"%d:%02d",h12,mi))+" "+(Prefs.ar(c)?(pm?"م":"ص"):(pm?"PM":"AM"));
  }
  static String fmtCountdown(Context c,long ms){
    long s=Math.max(0,ms/1000);return digits(c,String.format(Locale.US,"%02d:%02d:%02d",s/3600,(s%3600)/60,s%60));
  }
  static final String[] HM_AR={"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة","رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
  static final String[] HM_EN={"Muharram","Safar","Rabi I","Rabi II","Jumada I","Jumada II","Rajab","Shaaban","Ramadan","Shawwal","Dhul-Qadah","Dhul-Hijjah"};
  static final String[] DOW_AR={"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس","الجمعة","السبت"};
  static final String[] DOW_EN={"Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};
  static final String[] GM_AR={"يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
  static final String[] GM_EN={"January","February","March","April","May","June","July","August","September","October","November","December"};
  /** Millis used for the Hijri date: the Hijri day starts at Maghrib, so after today's Maghrib it is already tomorrow's date (switch "hijri_maghrib", default on). */
  static long hijriMillis(Context c){
    long now=System.currentTimeMillis();long ms=now+Prefs.i(c,"hijri_off",0)*86400000L;
    try{if(Prefs.b(c,"hijri_maghrib",true)){long[] t=day(c,0);if(t!=null&&t.length>4&&now>=t[4])ms+=86400000L;}}catch(Exception e){}
    return ms;
  }
  static String hijri(Context c){
    android.icu.util.IslamicCalendar h=new android.icu.util.IslamicCalendar();
    h.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
    h.setTimeInMillis(hijriMillis(c));
    boolean ar=Prefs.ar(c);
    return digits(c,h.get(android.icu.util.Calendar.DAY_OF_MONTH)+" ")+(ar?HM_AR:HM_EN)[h.get(android.icu.util.Calendar.MONTH)]+digits(c," "+h.get(android.icu.util.Calendar.YEAR))+(ar?" هـ":" AH");
  }
  static String greg(Context c){
    Calendar cal=Calendar.getInstance(tz(c));boolean ar=Prefs.ar(c);
    return (ar?DOW_AR:DOW_EN)[cal.get(Calendar.DAY_OF_WEEK)-1]+digits(c,"، "+cal.get(Calendar.DAY_OF_MONTH)+" ")+(ar?GM_AR:GM_EN)[cal.get(Calendar.MONTH)]+digits(c," "+cal.get(Calendar.YEAR));
  }
  /** {day, month name, year} Hijri */
  static String[] hijriParts(Context c){
    android.icu.util.IslamicCalendar h=new android.icu.util.IslamicCalendar();
    h.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
    h.setTimeInMillis(hijriMillis(c));
    boolean ar=Prefs.ar(c);
    return new String[]{digits(c,""+h.get(android.icu.util.Calendar.DAY_OF_MONTH)),(ar?HM_AR:HM_EN)[h.get(android.icu.util.Calendar.MONTH)],digits(c,""+h.get(android.icu.util.Calendar.YEAR))+(ar?" هـ":" AH")};
  }
  static String[] gregParts(Context c){
    Calendar cal=Calendar.getInstance(tz(c));boolean ar=Prefs.ar(c);
    return new String[]{digits(c,""+cal.get(Calendar.DAY_OF_MONTH)),(ar?GM_AR:GM_EN)[cal.get(Calendar.MONTH)],digits(c,""+cal.get(Calendar.YEAR))};
  }
  static String weekday(Context c){Calendar cal=Calendar.getInstance(tz(c));return (Prefs.ar(c)?DOW_AR:DOW_EN)[cal.get(Calendar.DAY_OF_WEEK)-1];}
  static String dateLine(Context c){
    String m=Prefs.s(c,"datemode","both");
    if(m.equals("greg"))return greg(c);if(m.equals("hijri"))return hijri(c);return greg(c)+"  •  "+hijri(c);
  }
  // Qibla
  static final double KLAT=21.4225,KLNG=39.8262;
  static double qibla(double lat,double lng){
    double p1=lat*R,p2=KLAT*R,dl=(KLNG-lng)*R;
    double th=Math.atan2(Math.sin(dl),Math.cos(p1)*Math.tan(p2)-Math.sin(p1)*Math.cos(dl))/R;
    return (th+360)%360;
  }
  static double distKm(double lat,double lng){
    double p1=lat*R,p2=KLAT*R,dp=p2-p1,dl=(KLNG-lng)*R;
    double a=Math.sin(dp/2)*Math.sin(dp/2)+Math.cos(p1)*Math.cos(p2)*Math.sin(dl/2)*Math.sin(dl/2);
    return 6371*2*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));
  }
}
