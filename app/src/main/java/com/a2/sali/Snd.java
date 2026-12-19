package com.a2.sali;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.net.Uri;
public class Snd {
  static final String[] IDS={"azan_ghamdi","azan_harak","chime_1","chime_2","chime_3","default","custom"};
  /** Downloaded sounds are ids of the form dl:<sound id>, and only appear once the file is complete. */
  static final String DL="dl:";
  static String[] idsFor(Context c,int idx){
    java.util.List<String> l=new java.util.ArrayList<>();
    for(String s:IDS){if(s.equals("azan_harak")&&idx!=0)continue;l.add(s);}
    // A Fajr adhan is offered for Fajr alone, the others for the five prayers; this is what the
    // «للفجر» marker on the download page promises.
    for(AdhanDL.Sound s:AdhanDL.ordered())if(AdhanDL.ready(c,s.id)&&(s.fajr==(idx==0)))l.add(DL+s.id);
    return l.toArray(new String[0]);
  }
  static String def(int idx){return idx==0?"azan_harak":"azan_ghamdi";}
  static String sel(Context c,int idx){
    String v=Prefs.s(c,"snd_"+idx,def(idx));
    if(v.startsWith(DL)&&!AdhanDL.ready(c,v.substring(DL.length())))v=def(idx); // the file went away: never play silence
    if(v.equals("azan"))v=def(idx);
    if(v.equals("azan_harak")&&idx!=0)v="azan_ghamdi";
    return v;
  }
  static String label(Context c,String id){
    if(id.startsWith(DL)){AdhanDL.Sound s=AdhanDL.byId(id.substring(DL.length()));
      return s==null?Prefs.t(c,"صوت محمّل","Downloaded sound"):AdhanDL.name(c,s)+" · "+AdhanDL.place(c,s);}
    switch(id){case "azan_ghamdi":return Prefs.t(c,"أذان سعد الغامدي","Adhan - Saad Al-Ghamdi");case "azan_harak":return Prefs.t(c,"أذان الفجر - عبد الناصر حرك","Fajr adhan - Abdelnaser Harak");case "chime_1":return Prefs.t(c,"نغمة جرس","Bell chime");
      case "chime_2":return Prefs.t(c,"نغمة هادئة","Soft melody");case "chime_3":return Prefs.t(c,"نغمة قصيرة","Short beeps");
      case "soon_new":return Prefs.t(c,"الجديد","New");case "soon_old":return Prefs.t(c,"القديم","Old");
      case "default":return Prefs.t(c,"نغمة إشعار الهاتف","Phone notification tone");default:return Prefs.t(c,"ملف من الهاتف","File from phone");}
  }
  static void source(Context c,MediaPlayer mp,String id,int idx) throws Exception{
    if(id.startsWith(DL)){
      java.io.File f=AdhanDL.file(c,id.substring(DL.length()));
      if(f.isFile()&&f.length()>0){mp.setDataSource(f.getAbsolutePath());return;}
      id=def(idx); // deleted or half written: fall back to the default adhan rather than silence
    }
    if(id.equals("custom")){
      String u=Prefs.s(c,"cust_"+idx,"");
      if(!u.isEmpty()){try{mp.setDataSource(c,Uri.parse(u));return;}catch(Exception e){}}
      id=def(idx);
    }
    if(id.startsWith("soon_")){id="soon_"+idx+"_"+id.substring(5);}
    if(id.equals("default")){mp.setDataSource(c,RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));return;}
    String name=id.equals("azan")?def(idx):id;
    int rid=c.getResources().getIdentifier(name,"raw",c.getPackageName());
    if(rid==0&&name.startsWith("soon_"))rid=c.getResources().getIdentifier(name.replace("_new","_old"),"raw",c.getPackageName());
    if(rid==0)rid=c.getResources().getIdentifier("chime_1","raw",c.getPackageName());
    AssetFileDescriptor afd=c.getResources().openRawResourceFd(rid);
    mp.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());afd.close();
  }
}
