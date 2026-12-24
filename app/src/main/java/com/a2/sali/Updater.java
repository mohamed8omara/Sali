package com.a2.sali;
import android.app.AlertDialog;
import android.content.*;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;
import android.app.Dialog;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.util.regex.*;
/** OTA from GitHub: reads the newest release of the repo, compares the versionCode carried in the APK
 *  asset name, downloads it and hands it to the system installer. Nothing is installed silently: the
 *  phone always shows its own install prompt. */
public class Updater {
  static final String API="https://api.github.com/repos/mohamed8omara/Sali/releases/latest";
  static class Rel{int code;String tag="",name="",notes="",url="",asset="";}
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
          if(code>r.code){r.code=code;r.url=x.optString("browser_download_url","");r.asset=n;}
        }
      }
      if(r.code<=0||r.url.isEmpty())return null;
      return r;
    }catch(Exception e){return null;}
  }
  // ---- 1.10.4: one download per version. The file is remembered by versionCode, checked on disk before
  // it is trusted, and cleared once that version is actually the one installed.
  /** Cheap check: a file of this version was downloaded and is still on disk. */
  static boolean recorded(Context c,int code){
    if(code<=0||Prefs.i(c,"upd_code",0)!=code)return false;
    try{
      File f=new File(Prefs.s(c,"upd_path",""));
      return f.isFile()&&f.length()>1000000;
    }catch(Exception e){return false;}
  }
  /** A cached APK is only trusted when it is really this app, the version being offered, and signed like
   *  the copy already installed. Anything else is treated as not downloaded. */
  static boolean haveFile(Context c,int code){
    if(!recorded(c,code))return false;
    return verified(c,new File(Prefs.s(c,"upd_path","")),code);
  }
  static boolean verified(Context c,File f,int code){
    try{
      if(f==null||!f.isFile()||f.length()<1000000)return false;
      android.content.pm.PackageManager pm=c.getPackageManager();
      int flags=Build.VERSION.SDK_INT>=28?android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES:android.content.pm.PackageManager.GET_SIGNATURES;
      android.content.pm.PackageInfo pi=pm.getPackageArchiveInfo(f.getPath(),flags);
      if(pi==null||pi.packageName==null)return false;
      if(!pi.packageName.equals(c.getPackageName()))return false;
      int vc=Build.VERSION.SDK_INT>=28?(int)pi.getLongVersionCode():pi.versionCode;
      if(code>0&&vc!=code)return false;
      byte[] mine=signerOf(pm.getPackageInfo(c.getPackageName(),flags));
      byte[] theirs=signerOf(pi);
      return mine!=null&&theirs!=null&&java.util.Arrays.equals(mine,theirs);
    }catch(Exception e){return false;}
  }
  static byte[] signerOf(android.content.pm.PackageInfo pi){
    try{
      android.content.pm.Signature[] ss;
      if(Build.VERSION.SDK_INT>=28){
        android.content.pm.SigningInfo si=pi.signingInfo;
        if(si==null)return null;
        ss=si.hasMultipleSigners()?si.getApkContentsSigners():si.getSigningCertificateHistory();
      }else ss=pi.signatures;
      if(ss==null||ss.length==0)return null;
      return java.security.MessageDigest.getInstance("SHA-256").digest(ss[0].toByteArray());
    }catch(Exception e){return null;}
  }
  static void clearDownload(Context c){
    try{File f=new File(Prefs.s(c,"upd_path",""));if(f.isFile())f.delete();}catch(Exception e){}
    Prefs.sp(c).edit().remove("upd_code").remove("upd_path").remove("upd_asset").remove("upd_saved").apply();
  }
  static void remember(Context c,int code,File f,String asset,boolean inDownloads){
    Prefs.sp(c).edit().putInt("upd_code",code).putString("upd_path",f.getPath()).putString("upd_asset",asset)
      .putBoolean("upd_saved",inDownloads).apply();
  }
  /** The versionCode of a file already downloaded and still on the phone, or 0. */
  static int readyCode(Context c){
    int code=Prefs.i(c,"upd_code",0);
    return haveFile(c,code)?code:0;
  }
  /** A copy of the APK in the phone's Downloads folder, where he can see it and install it later. */
  static boolean publishToDownloads(Context c,File apk,String name){
    if(name==null||name.isEmpty())name="SALI-update.apk";
    try{
      if(Build.VERSION.SDK_INT>=29){
        try{c.getContentResolver().delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
          MediaStore.MediaColumns.DISPLAY_NAME+"=?",new String[]{name});}catch(Exception e){}
        ContentValues v=new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME,name);
        v.put(MediaStore.MediaColumns.MIME_TYPE,"application/vnd.android.package-archive");
        v.put(MediaStore.MediaColumns.RELATIVE_PATH,android.os.Environment.DIRECTORY_DOWNLOADS);
        v.put(MediaStore.MediaColumns.IS_PENDING,1);
        Uri u=c.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
        if(u==null)return false;
        InputStream in=new FileInputStream(apk);OutputStream o=c.getContentResolver().openOutputStream(u);
        byte[] b=new byte[16384];int n;while((n=in.read(b))>0)o.write(b,0,n);
        o.close();in.close();
        ContentValues done=new ContentValues();done.put(MediaStore.MediaColumns.IS_PENDING,0);
        c.getContentResolver().update(u,done,null,null);
        return savedSize(c,u)==apk.length();
      }
      File d=android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
      if(d==null)return false;
      if(!d.isDirectory()&&!d.mkdirs())return false;
      File out=new File(d,name);
      InputStream in=new FileInputStream(apk);OutputStream o=new FileOutputStream(out);
      byte[] b=new byte[16384];int n;while((n=in.read(b))>0)o.write(b,0,n);
      o.close();in.close();
      return out.isFile()&&out.length()==apk.length();
    }catch(Exception e){return false;}
  }
  /** Reads the written Downloads row back and returns the size the system reports, or -1. */
  static long savedSize(Context c,Uri u){
    try(android.database.Cursor q=c.getContentResolver().query(u,new String[]{MediaStore.MediaColumns.SIZE},null,null,null)){
      if(q!=null&&q.moveToFirst())return q.getLong(0);
    }catch(Exception e){}
    return -1;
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
          clearDownload(c); // the install took: the copy is no longer needed
          if(manual)msg(act,Prefs.t(c,"أنت على أحدث إصدار.","You are on the latest version."));
          return;
        }
        offer(act,fr);
      });
    }).start();
  }
  static void offer(final MainActivity act,final Rel r){
    final Context c=act.getApplicationContext();
    boolean have=haveFile(c,r.code);
    String title=Prefs.t(c,"تحديث متوفر: ","Update available: ")+r.name;
    boolean saved=Prefs.b(c,"upd_saved",false);
    String body=have
      ?(saved?Prefs.t(c,"عندك الإصدار "+curName(c)+" والملف "+r.asset+" نزّل خلاص وهو في مجلد التنزيلات. اضغط تثبيت.",
        "You have "+curName(c)+" and "+r.asset+" is already downloaded, in your Downloads folder. Tap install.")
        :Prefs.t(c,"عندك الإصدار "+curName(c)+" والملف نزّل خلاص على التليفون. اضغط تثبيت.",
        "You have "+curName(c)+" and the file is already downloaded on your phone. Tap install."))
      :Prefs.t(c,"عندك الإصدار "+curName(c)+" ومتاح "+r.tag+".\n\nينزل من جيتهوب مرة واحدة، وتلاقي الملف في مجلد التنزيلات، وبعدها يطلب منك تثبيته.",
        "You have "+curName(c)+" and "+r.tag+" is available.\n\nIt downloads once from GitHub into your Downloads folder, then asks you to install it.");
    new U.B(act,act.th).setTitle(title).setMessage(body)
      .setPositiveButton(have?Prefs.t(c,"تثبيت","Install"):Prefs.t(c,"تنزيل وتثبيت","Download and install"),(d,w)->{
        if(have)install(act);else download(act,r);
      })
      .setNegativeButton(Prefs.t(c,"لاحقًا","Later"),null).show();
  }
  static void download(final MainActivity act,final Rel r){
    final Context c=act.getApplicationContext();
    if(haveFile(c,r.code)){install(act);return;} // already on the phone: never fetch it a second time
    // 1.12.2: the download is a rounded card in the middle of the screen with a ring and the percentage inside it.
    final Dialog dlg=new Dialog(act);
    dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
    final UpdateCard card=new UpdateCard(act,act.th,r.name);
    dlg.setContentView(card.root);
    dlg.setCancelable(false);
    Window w=dlg.getWindow();
    if(w!=null){
      w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
      w.setDimAmount(0.45f);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
      int width=Math.min(act.getResources().getDisplayMetrics().widthPixels-U.dp(act,64),U.dp(act,340));
      w.setLayout(width,WindowManager.LayoutParams.WRAP_CONTENT);
    }
    card.set(0);
    dlg.show();
    new Thread(()->{
      HttpURLConnection h=null;boolean ok=false;final boolean[] bad=new boolean[1];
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
              if(pct>=lastPct+2){lastPct=pct;final int fp=pct;
                act.runOnUiThread(()->{try{card.set(fp);}catch(Exception e){}});}
            }
          }
          fo.close();in.close();
          if(tmp.length()>1000000&&tmp.renameTo(out)){
            // 2.2.1: a truncated file or one signed with another key is deleted and the download is reported
            // as failed. Before this, the file was recorded and handed to the installer regardless.
            if(!verified(c,out,r.code)){bad[0]=true;out.delete();}
            else{ok=true;
              boolean saved=publishToDownloads(c,out,r.asset); // only a real, signed APK is copied out
              remember(c,r.code,out,r.asset,saved);}
          }else tmp.delete();
        }
      }catch(Exception e){}finally{if(h!=null)h.disconnect();}
      final boolean fok=ok;
      act.runOnUiThread(()->{
        try{
          if(!fok){card.failed();
            msg(act,bad[0]?Prefs.t(c,"الملف نزل بس مش سليم (تالف أو توقيعه مختلف)، واتمسح. جرّب تاني.","The file downloaded but is not valid (corrupt or signed differently), so it was deleted. Try again.")
              :Prefs.t(c,"التنزيل ما كملش. جرّب تاني.","The download did not finish. Try again."));dlg.dismiss();return;}
          card.done(); // the card says 100% and that the file is ready, then the installer opens
          new Handler(Looper.getMainLooper()).postDelayed(()->{try{dlg.dismiss();}catch(Exception e){}install(act);},650);
        }catch(Exception e){try{dlg.dismiss();}catch(Exception e2){}}
      });
    }).start();
  }
  static void install(final MainActivity act){
    final Context c=act.getApplicationContext();
    if(Build.VERSION.SDK_INT>=26&&!c.getPackageManager().canRequestPackageInstalls()){
      msg(act,Prefs.t(c,"محتاج تسمح لصَلِّ إنه يثبّت التحديثات: فعّل «السماح من هذا المصدر» في الإعدادات اللي هتفتح، وبعدها اضغط «تحقق من التحديثات» تاني. الملف نزّل خلاص ومش هينزل تاني.",
        "Allow SALI to install updates: turn on \"Allow from this source\" in the settings that open, then check for updates again. The file is already downloaded and will not be fetched again."));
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
