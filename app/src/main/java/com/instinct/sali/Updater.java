package com.instinct.sali;
import android.app.AlertDialog;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.util.regex.*;
/** OTA from GitHub: reads the newest release of the repo, compares the versionCode carried in the APK
 *  asset name, downloads it and hands it to the system installer. Nothing is installed silently: the
 *  phone always shows its own install prompt. */
public class Updater {
  static final String API="https://api.github.com/repos/mohamed8omara/Sali/releases/latest";
  static class Rel{int code;String tag="",name="",notes="",url="";}
  static int curCode(Context c){
    try{return c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionCode;}catch(Exception e){return 0;}
  }
  static String curName(Context c){
    try{return c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;}catch(Exception e){return "";}
  }
  /** {versionCode, tag, name, notes, downloadUrl} from the GitHub release JSON, or null */
  static Rel parse(String js){
    try{
      org.json.JSONObject o=new org.json.JSONObject(js);
      Rel r=new Rel();
      r.tag=o.optString("tag_name","");
      r.name=o.optString("name",r.tag);
      r.notes=o.optString("body","");
      org.json.JSONArray a=o.optJSONArray("assets");
      if(a!=null)for(int i=0;i<a.length();i++){
        org.json.JSONObject x=a.getJSONObject(i);String n=x.optString("name","");
        Matcher m=Pattern.compile("-([0-9]+)\\.apk$").matcher(n);
        if(m.find()){
          int code=Integer.parseInt(m.group(1));
          if(code>r.code){r.code=code;r.url=x.optString("browser_download_url","");}
        }
      }
      if(r.code<=0||r.url.isEmpty())return null;
      return r;
    }catch(Exception e){return null;}
  }
  static void autoCheck(final MainActivity act){
    if(!Prefs.b(act,"upd_auto",true))return;
    long last=Prefs.sp(act).getLong("upd_try",0);
    if(System.currentTimeMillis()-last<24*3600000L)return;
    check(act,false);
  }
  static void check(final MainActivity act,final boolean manual){
    final Context c=act.getApplicationContext();
    Prefs.sp(c).edit().putLong("upd_try",System.currentTimeMillis()).apply();
    final AlertDialog wait=manual?new U.B(act,act.th).setMessage(Prefs.t(c,"بتحقق من التحديثات…","Checking for updates…")).setCancelable(true).show():null;
    new Thread(()->{
      Rel r=null;String err=null;HttpURLConnection h=null;
      try{
        h=(HttpURLConnection)new URL(API).openConnection();
        h.setConnectTimeout(8000);h.setReadTimeout(8000);
        h.setRequestProperty("User-Agent","SALI-prayer-app");
        h.setRequestProperty("Accept","application/vnd.github+json");
        if(h.getResponseCode()==200){
          BufferedReader br=new BufferedReader(new InputStreamReader(h.getInputStream(),"UTF-8"));
          StringBuilder sb=new StringBuilder();String l;while((l=br.readLine())!=null)sb.append(l);br.close();
          r=parse(sb.toString());
          if(r==null)err="unreadable";
        }else err="http "+h.getResponseCode();
      }catch(Exception e){err="network";}finally{if(h!=null)h.disconnect();}
      final Rel fr=r;final String fe=err;
      act.runOnUiThread(()->{
        if(wait!=null)try{wait.dismiss();}catch(Exception e){}
        if(fr==null){
          if(manual)msg(act,Prefs.t(c,"تعذّر الوصول لجيتهوب. جرّب تاني بعد شوية.","Could not reach GitHub. Try again later."));
          return;
        }
        if(fr.code<=curCode(c)){
          if(manual)msg(act,Prefs.t(c,"أنت على أحدث إصدار.","You are on the latest version."));
          return;
        }
        offer(act,fr);
      });
    }).start();
  }
  static void offer(final MainActivity act,final Rel r){
    final Context c=act.getApplicationContext();
    String title=Prefs.t(c,"تحديث متوفر: ","Update available: ")+r.name;
    String body=Prefs.t(c,"عندك الإصدار "+curName(c)+" ومتاح "+r.tag+".\n\nالتنزيل من جيتهوب ثم التثبيت، وممكن يأخذ دقيقة على النت.",
      "You have "+curName(c)+" and "+r.tag+" is available.\n\nIt downloads from GitHub and then installs; this can take a minute.");
    new U.B(act,act.th).setTitle(title).setMessage(body)
      .setPositiveButton(Prefs.t(c,"تنزيل وتثبيت","Download and install"),(d,w)->download(act,r))
      .setNegativeButton(Prefs.t(c,"لاحقًا","Later"),null).show();
  }
  static void download(final MainActivity act,final Rel r){
    final Context c=act.getApplicationContext();
    final AlertDialog[] box=new AlertDialog[1];
    box[0]=new U.B(act,act.th).setMessage(Prefs.t(c,"بينزّل… 0%","Downloading… 0%")).setCancelable(false).show();
    new Thread(()->{
      HttpURLConnection h=null;boolean ok=false;
      try{
        h=(HttpURLConnection)new URL(r.url).openConnection();
        h.setConnectTimeout(10000);h.setReadTimeout(20000);
        h.setRequestProperty("User-Agent","SALI-prayer-app");
        h.setInstanceFollowRedirects(true);
        int total=h.getContentLength();
        if(h.getResponseCode()==200){
          File out=ApkProvider.file(c);File tmp=new File(out.getPath()+".part");
          InputStream in=h.getInputStream();FileOutputStream fo=new FileOutputStream(tmp);
          byte[] buf=new byte[16384];long got=0;int n,lastPct=-1;
          while((n=in.read(buf))>0){
            fo.write(buf,0,n);got+=n;
            if(total>0){
              int pct=(int)(got*100/total);
              if(pct>=lastPct+5){lastPct=pct;final int fp=pct;
                act.runOnUiThread(()->{try{box[0].setMessage(Prefs.t(c,"بينزّل… "+fp+"%","Downloading… "+fp+"%"));}catch(Exception e){}});}
            }
          }
          fo.close();in.close();
          if(tmp.length()>1000000&&tmp.renameTo(out))ok=true;else tmp.delete();
        }
      }catch(Exception e){}finally{if(h!=null)h.disconnect();}
      final boolean fok=ok;
      act.runOnUiThread(()->{
        try{box[0].dismiss();}catch(Exception e){}
        if(!fok){msg(act,Prefs.t(c,"التنزيل ما كملش. جرّب تاني.","The download did not finish. Try again."));return;}
        install(act);
      });
    }).start();
  }
  static void install(final MainActivity act){
    final Context c=act.getApplicationContext();
    if(Build.VERSION.SDK_INT>=26&&!c.getPackageManager().canRequestPackageInstalls()){
      msg(act,Prefs.t(c,"محتاج تسمح لصَلِّ إنه يثبّت التحديثات: فعّل «السماح من هذا المصدر» في الإعدادات اللي هتفتح، وبعدها اضغط «تحقق من التحديثات» تاني.",
        "Allow SALI to install updates: turn on \"Allow from this source\" in the settings that open, then check for updates again."));
      try{act.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+c.getPackageName())));}catch(Exception e){}
      return;
    }
    Intent i=new Intent(Intent.ACTION_VIEW)
      .setDataAndType(ApkProvider.uri(),"application/vnd.android.package-archive")
      .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
    try{act.startActivity(i);}
    catch(Exception e){msg(act,Prefs.t(c,"مش لاقي مثبّت التطبيقات على الجهاز.","No installer app found on this phone."));}
  }
  static void msg(MainActivity act,String s){
    try{new U.B(act,act.th).setMessage(s).setPositiveButton(Prefs.t(act,"حسنًا","OK"),null).show();}catch(Exception e){}
  }
}
