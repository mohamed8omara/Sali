package com.a2.sali;
import android.content.Context;
import java.util.*;
/** Prayer time engine: pure calculation (calc) + settings-aware wrapper (day). */
public class Engine {
  static final String[] ID={"fajr","sunrise","dhuhr","asr","maghrib","isha"};
  static final String[] AR={"الفجر","الشروق","الظهر","العصر","المغرب","العشاء"};
  static final String[] EN={"Fajr","Sunrise","Dhuhr","Asr","Maghrib","Isha"};
  // 1.11.3: the six original methods plus the authorities the app was missing. Every angle below is the
  // published parameter of that authority (the same table the Aladhan API serves at /v1/methods):
  // Turkey (Diyanet) 18/17, Dubai 18.2/18.2, Qatar 18 and Isha 90 minutes after Maghrib,
  // Singapore (MUIS) 20/18, France (UOIF) 12/12, Tehran 17.7/14 with Maghrib at 4.5 degrees.
  static final String[] METHODS={"egypt","mwl","ummqura","karachi","isna","kuwait","turkey","dubai","qatar","singapore","france","tehran"};
  static final String[] METHOD_AR={"الهيئة المصرية العامة للمساحة","رابطة العالم الإسلامي","أم القرى (مكة)","جامعة العلوم الإسلامية بكراتشي","أمريكا الشمالية (ISNA)","الكويت","ديانت تركيا","دبي","قطر","سنغافورة (MUIS)","فرنسا (UOIF)","طهران"};
  static final String[] METHOD_EN={"Egyptian General Authority of Survey","Muslim World League","Umm al-Qura (Makkah)","Univ. of Islamic Sciences, Karachi","North America (ISNA)","Kuwait","Diyanet, Turkey","Dubai (UAE)","Qatar","Singapore (MUIS)","France (UOIF)","Tehran (Geophysics)"};
  /** 2.0.0: a prayer index that arrives from an alarm or a restored backup is not trusted. An alarm set by
   *  an older version, or a backup written by a different build, can carry an index outside 0..5, and the
   *  alert used to throw ArrayIndexOutOfBounds in a broadcast receiver, which crashes with no message. */
  static int clamp(int i){return i<0?0:(i>5?5:i);}
  static String name(Context c,int i){return Prefs.ar(c)?AR[clamp(i)]:EN[clamp(i)];}
  static double fajrAngle(String m){switch(m){
    case "mwl":return 18;case "ummqura":return 18.5;case "karachi":return 18;case "isna":return 15;case "kuwait":return 18;
    case "turkey":return 18;case "dubai":return 18.2;case "qatar":return 18;case "singapore":return 20;case "france":return 12;case "tehran":return 17.7;
    default:return 19.5;}}
  static double ishaAngle(String m){switch(m){
    case "mwl":return 17;case "karachi":return 18;case "isna":return 15;case "kuwait":return 17.5;
    case "turkey":return 17;case "dubai":return 18.2;case "singapore":return 18;case "france":return 12;case "tehran":return 14;
    default:return 17.5;}}
  /** Isha as a fixed number of minutes after Maghrib, for the authorities that publish it that way. */
  static int ishaMinutes(String m){return m.equals("ummqura")||m.equals("qatar")?90:0;}
  /** Maghrib depression angle for the authorities that compute it instead of taking sunset; 0 means sunset. */
  static double maghribAngle(String m){return m.equals("tehran")?4.5:0;}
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
    if(Double.isNaN(sr)||Double.isNaN(ss)){sr=noon-6;ss=noon+6;}
    double mg=ss;
    double mag=maghribAngle(method);
    if(mag>0){double v=noon+ha(-mag,lat,dec);if(!Double.isNaN(v))mg=v;}
    int im=ishaMinutes(method);
    double is= im>0? mg+im/60.0 : noon+ha(-ishaAngle(method),lat,dec);
    if(Double.isNaN(asr))asr=noon+3;
    double night=24-(ss-sr);
    if(Double.isNaN(fj))fj=sr-night/7;
    if(Double.isNaN(is))is=ss+night/7;
    long base=utcMidnight(y,m,d);
    double dh=noon+1.0/60; // 1 minute after transit
    double[] h={fj,sr,dh,asr,mg,is};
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

  /** 2.2.3: the clock the drawing reads. Zero means the real one; a test sets it to hold a time of day. */
  public static long testNow=0;
  static long nowMs(){return testNow>0?testNow:System.currentTimeMillis();}
  /** 2.2.7: the device's own zone, always. A stored city zone used to make the card disagree with the
   *  phone by an hour; the times, the countdown and the date now all read one clock and one zone. */
  static TimeZone tz(Context c){return TimeZone.getDefault();}
  static double lat(Context c){return Prefs.dbl(c,"lat",30.0444);}
  static double lng(Context c){return Prefs.dbl(c,"lng",31.2357);}
  static String city(Context c){
    String v=Prefs.s(c,"city",Prefs.ar(c)?"القاهرة":"Cairo");
    // 2.3.2: an older install may have stored a typed coordinate pair as the city («30.79, 31.00»).
    // It is turned into a name once, here, so every screen and the widget get the name from then on.
    if(numbered(v)){String n=placeName(c,lat(c),lng(c));Prefs.put(c,"city",n);return n;}
    return v;
  }
  /** True when a string carries no letter at all — a coordinate pair, not a place. */
  static boolean numbered(String s){
    if(s==null||s.trim().isEmpty())return false;
    for(int i=0;i<s.length();i++){char ch=s.charAt(i);
      if(Character.isLetter(ch))return false;}
    return true;
  }
  /** 2.3.2: a place is named, never numbered. The nearest known city within reach of the point, and when
   *  the point is far from every city in the table, «موقعك الحالي» — never a pair of coordinates. */
  static String placeName(Context c,double lat,double lng){
    Cities.City k=Cities.nearest(lat,lng);
    return k!=null?(Prefs.ar(c)?k.ar:k.en):Prefs.t(c,"موقعك الحالي","Current location");
  }
  /** Times for the civil day (today+delta) in the user's timezone, including manual offsets. */
  public static long[] day(Context c,int delta){
    Calendar cal=Calendar.getInstance(tz(c));cal.setTimeInMillis(nowMs());cal.add(Calendar.DAY_OF_YEAR,delta);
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
  /** 2.3.0: the countdown as one number. Everything is divided out of the same total of seconds, so a
   *  second leaving zero borrows from the minute and a minute leaving zero borrows from the hour. */
  static String countdown(Context c,long ms){
    long total=Math.max(0,ms)/1000L;
    long h=total/3600L,m=(total%3600L)/60L,s=total%60L;
    return digits(c,String.format(Locale.US,"%02d:%02d:%02d",h,m,s));
  }
  static final String[] HM_AR={"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة","رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
  static final String[] HM_EN={"Muharram","Safar","Rabi I","Rabi II","Jumada I","Jumada II","Rajab","Shaaban","Ramadan","Shawwal","Dhul-Qadah","Dhul-Hijjah"};
  static final String[] DOW_AR={"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس","الجمعة","السبت"};
  static final String[] DOW_EN={"Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};
  static final String[] GM_AR={"يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
  static final String[] GM_EN={"January","February","March","April","May","June","July","August","September","October","November","December"};
  /** Millis used for the Hijri date: the Hijri day starts at Maghrib, so after today's Maghrib it is already tomorrow's date (switch "hijri_maghrib", default on). */
  static long hijriMillis(Context c){
    long now=nowMs();long ms=now+Prefs.i(c,"hijri_off",0)*86400000L;
    try{if(Prefs.b(c,"hijri_maghrib",false)){long[] t=day(c,0);if(t!=null&&t.length>4&&now>=t[4])ms+=86400000L;}}catch(Exception e){}
    return ms;
  }
  /** {day, month(1-12), year}: the official Dar al-Ifta date when we have it, else the local Umm al-Qura calculation. */
  static int[] hjYMD(Context c){
    int[] o=HijriApi.effective(c);
    if(o!=null)return o;
    android.icu.util.IslamicCalendar h=new android.icu.util.IslamicCalendar();
    h.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
    h.setTimeInMillis(hijriMillis(c));
    return new int[]{h.get(android.icu.util.Calendar.DAY_OF_MONTH),h.get(android.icu.util.Calendar.MONTH)+1,h.get(android.icu.util.Calendar.YEAR)};
  }
  static String hijri(Context c){
    int[] d=hjYMD(c);boolean ar=Prefs.ar(c);
    return digits(c,d[0]+" ")+(ar?HM_AR:HM_EN)[d[1]-1]+digits(c," "+d[2])+(ar?" هـ":" AH");
  }
  static String greg(Context c){
    Calendar cal=Calendar.getInstance(tz(c));boolean ar=Prefs.ar(c);
    return (ar?DOW_AR:DOW_EN)[cal.get(Calendar.DAY_OF_WEEK)-1]+digits(c,"، "+cal.get(Calendar.DAY_OF_MONTH)+" ")+(ar?GM_AR:GM_EN)[cal.get(Calendar.MONTH)]+digits(c," "+cal.get(Calendar.YEAR));
  }
  /** {day, month name, year} Hijri */
  static String[] hijriParts(Context c){
    int[] d=hjYMD(c);boolean ar=Prefs.ar(c);
    return new String[]{digits(c,""+d[0]),(ar?HM_AR:HM_EN)[d[1]-1],digits(c,""+d[2])+(ar?" هـ":" AH")};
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
