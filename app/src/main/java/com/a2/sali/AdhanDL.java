package com.a2.sali;
import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.*;
/** Adhan recordings the user downloads on demand; nothing is bundled in the APK.
 *  The catalog is one line per sound: id, name, place, size in bytes, and whether it is a Fajr adhan.
 *  Adding a sound later is one line here and nothing else: the page, the per-prayer picker and the
 *  credit line all read from this list.
 *  1.11.3: every sound carries its English name and place too, so the download page reads in the language
 *  the app is set to instead of showing Arabic names inside an English interface. */
public class AdhanDL {
  static final class Sound{
    final String id,name,nameEn,place,placeEn;final long bytes;final boolean fajr;
    Sound(String id,String name,String nameEn,String place,String placeEn,long bytes,boolean fajr){
      this.id=id;this.name=name;this.nameEn=nameEn;this.place=place;this.placeEn=placeEn;this.bytes=bytes;this.fajr=fajr;}
    String url(){return "https://audio.islamweb.net/audio/download/"+id;}
  }
  static final Sound[] ALL={
    new Sound("455084","عمران منصور","Omran Mansour","مصر","Egypt",719216,false),
    new Sound("452695","عبد الله الذهبي","Abdullah Al-Dhahabi","مصر","Egypt",4416814,false),
    new Sound("452804","أذان الفجر — إبراهيم جبر أبو رحيق","Fajr adhan — Ibrahim Gabr Abu Ruhaik","مصر","Egypt",4773652,true),
    new Sound("285050","محمود الطوخي","Mahmoud Al-Toukhy","مسجد الرفاعي، القاهرة","Al-Rifai Mosque, Cairo",3239171,false),
    new Sound("405192","أحمد علي","Ahmed Ali","مصر","Egypt",3435405,false),
    new Sound("88633","عبد الباسط عبد الصمد ١","Abdul Basit Abdus Samad 1","مصر","Egypt",489872,false),
    new Sound("88634","عبد الباسط عبد الصمد ٢","Abdul Basit Abdus Samad 2","مصر","Egypt",494336,false),
    new Sound("197595","عبد الباسط عبد الصمد ٣","Abdul Basit Abdus Samad 3","مصر","Egypt",4536824,false),
    new Sound("197594","عبد الباسط عبد الصمد ٤","Abdul Basit Abdus Samad 4","مصر","Egypt",4492938,false),
    new Sound("122664","عبد الباسط عبد الصمد","Abdul Basit Abdus Samad","القاهرة","Cairo",403584,false),
    new Sound("404627","أذان الفجر ١ — عبد الباسط عبد الصمد","Fajr adhan 1 — Abdul Basit Abdus Samad","مصر","Egypt",11809225,true),
    new Sound("404628","أذان الفجر ٢ — عبد الباسط عبد الصمد","Fajr adhan 2 — Abdul Basit Abdus Samad","مصر","Egypt",3160432,true),
    new Sound("176760","مصطفى إسماعيل","Mustafa Ismail","مصر","Egypt",737408,false),
    new Sound("122667","محمود خليل الحصري","Mahmoud Khalil Al-Husary","القاهرة","Cairo",256128,false),
    new Sound("88639","محمد صديق المنشاوي","Mohamed Siddiq El-Minshawi","مصر","Egypt",503264,false),
    new Sound("450508","محمد صديق المنشاوي — أذان رمضان","Mohamed Siddiq El-Minshawi — Ramadan adhan","مصر","Egypt",4019726,false),
    new Sound("122662","أبو العينين شعيشع","Abu Al-Ainin Shuaisha","القاهرة","Cairo",473216,false),
    new Sound("88640","أحمد نعينع","Ahmed Nainaa","مصر","Egypt",409592,false),
    new Sound("122663","أحمد نعينع","Ahmed Nainaa","القاهرة","Cairo",422016,false),
    new Sound("122666","محمود علي البنا","Mahmoud Ali Al-Banna","القاهرة","Cairo",332888,false),
    new Sound("122665","محمد رفعت","Mohamed Rifaat","القاهرة","Cairo",407680,false),
    new Sound("122661","أذان الفجر — القاهرة","Fajr adhan — Cairo","القاهرة","Cairo",491648,true),
    new Sound("400861","ناصر القطامي","Nasser Al-Qatami","السعودية","Saudi Arabia",2181966,false)
  };
  static Sound byId(String id){for(Sound s:ALL)if(s.id.equals(id))return s;return null;}
  /** The name in the app language. */
  static String name(Context c,Sound s){return s==null?"":(Prefs.ar(c)?s.name:s.nameEn);}
  /** The place in the app language. */
  static String place(Context c,Sound s){return s==null?"":(Prefs.ar(c)?s.place:s.placeEn);}
  /** The catalog in the order the page shows it: every Fajr adhan first, then the rest, each group in catalog order. */
  static Sound[] ordered(){
    java.util.List<Sound> l=new java.util.ArrayList<>();
    for(Sound s:ALL)if(s.fajr)l.add(s);
    for(Sound s:ALL)if(!s.fajr)l.add(s);
    return l.toArray(new Sound[0]);
  }
  static File dir(Context c){File d=new File(c.getFilesDir(),"adhan");if(!d.isDirectory())d.mkdirs();return d;}
  static File file(Context c,String id){return new File(dir(c),id+".mp3");}
  static File part(Context c,String id){return new File(dir(c),id+".part");}
  static boolean ready(Context c,String id){File f=file(c,id);return f.isFile()&&f.length()>0;}
  static int count(Context c){int n=0;for(Sound s:ALL)if(ready(c,s.id))n++;return n;}
  static long used(Context c){long n=0;for(Sound s:ALL)if(ready(c,s.id))n+=file(c,s.id).length();return n;}
  static String size(Context c,long b){
    String n=String.format(Locale.US,"%.1f",b/1048576f);
    if(Prefs.ar(c))n=n.replace('.','\u066B'); // Arabic decimal separator, so the number stays right-to-left
    return Engine.digits(c,n)+" "+Prefs.t(c,"ميجا","MB");
  }
  public interface Progress{void onProgress(long got,long total);}
  public interface Done{void onDone(boolean ok,String error);}
  /** What actually moves the bytes. Replaced in tests, so the tests need no network. */
  public interface Fetcher{void fetch(String url,File part,Progress p)throws Exception;}
  static Fetcher F=AdhanDL::http;
  /** Downloads to <id>.part, resuming what is already there, and only renames it when it is complete,
   *  so a half-downloaded file can never be picked as an adhan. */
  static void http(String url,File part,Progress p) throws Exception{
    if(!url.startsWith("https://"))throw new IOException("only https is allowed");
    long have=part.isFile()?part.length():0;
    HttpURLConnection cn=(HttpURLConnection)new URL(url).openConnection();
    cn.setConnectTimeout(20000);cn.setReadTimeout(30000);cn.setInstanceFollowRedirects(true);
    cn.setRequestProperty("User-Agent","SALI (Android)");
    if(have>0)cn.setRequestProperty("Range","bytes="+have+"-");
    int code=cn.getResponseCode();
    // 2.2.1: a leftover .part that is not a prefix of the remote file (the file changed, or it is already
    // complete) answers 416 forever. Throw the partial away and fetch once from the beginning.
    if(code==416&&have>0){cn.disconnect();part.delete();http(url,part,p);return;}
    if(code!=200&&code!=206){cn.disconnect();throw new IOException("HTTP "+code);}
    if(code==200)have=0; // the server ignored the range: start from the beginning
    long total=cn.getContentLengthLong()+(code==206?have:0);
    try(InputStream in=cn.getInputStream();FileOutputStream out=new FileOutputStream(part,have>0)){
      byte[] b=new byte[16384];long got=have,last=have;int n;
      while((n=in.read(b))>0){out.write(b,0,n);got+=n;if(p!=null&&got-last>=131072){last=got;p.onProgress(got,total);}}
      out.flush();if(p!=null)p.onProgress(got,total>0?total:got);
    }finally{cn.disconnect();}
  }
  static boolean fetchBlocking(Context c,String id,Progress p) throws Exception{
    File f=file(c,id),pt=part(c,id);
    if(f.isFile()&&f.length()>0)return true;
    Sound s=byId(id);if(s==null)throw new IOException("unknown sound");
    F.fetch(s.url(),pt,p);
    if(f.exists())f.delete();
    if(!pt.renameTo(f))throw new IOException("could not finish the file");
    return true;
  }
  /** Downloads off the main thread and reports back on it. */
  static void fetch(final Context c,final String id,final Progress p,final Done d){
    final android.os.Handler h=new android.os.Handler(android.os.Looper.getMainLooper());
    final Progress pp=p==null?null:(got,total)->h.post(()->p.onProgress(got,total));
    new Thread(()->{
      boolean ok=false;String err=null;
      try{ok=fetchBlocking(c,id,pp);}catch(Exception e){err=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}
      final boolean fok=ok;final String ferr=err;
      h.post(()->d.onDone(fok,ferr));
    },"adhan-dl").start();
  }
  /** Uses this sound for the prayers it belongs to: the four daytime prayers, or Fajr alone for a Fajr adhan. */
  static void choose(Context c,Sound s){
    if(s.fajr){Prefs.put(c,"snd_0",Snd.DL+s.id);return;}
    for(int i:Scheduler.FIVE)if(i!=0)Prefs.put(c,"snd_"+i,Snd.DL+s.id);
  }
  /** Deletes the file and puts every prayer that was using it back on its default adhan. */
  static void forget(Context c,String id){
    delete(c,id);
    String sid=Snd.DL+id;
    for(int i:Scheduler.FIVE)if(Snd.sel(c,i).equals(sid))Prefs.put(c,"snd_"+i,Snd.def(i));
  }
  static void delete(Context c,String id){
    File f=file(c,id);if(f.exists())f.delete();
    File p=part(c,id);if(p.exists())p.delete();
  }
}
