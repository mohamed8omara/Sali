package com.a2.sali;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
public class AlertService extends Service {
  MediaPlayer mp;Handler h=new Handler(Looper.getMainLooper());Runnable stopper;int repeats;String sid;int sidx;float vol;boolean vibrate;
  boolean adhanActive,testAlert,chainDua;Notification curNotif;AudioManager am;Object focusReq;final AudioManager.OnAudioFocusChangeListener fl=x->{};
  static final String CH=Channels.ALERT;static final int NID=4242;
  /** 1.10.9: a new channel id. A channel's importance and sound are frozen once it exists, and v1 was
   *  created silent, so the reminder could never sound there again without him changing it by hand. */
  static final String SAL_CH=Channels.SALAWAT;
  /** This run is a salawat reminder: its notification goes away when the reminder is over. */
  boolean salNotif;
  /** Title and text for an alert type. Shared with AlarmReceiver's fallback notification. */
  static String[] content(Context c,int type,int idx){
    idx=Engine.clamp(idx);
    String pn=Engine.name(c,idx);
    String title,text;
    if(type==Scheduler.PRE){title=Prefs.t(c,"اقترب موعد صلاة ","Upcoming prayer: ")+pn;text=Engine.digits(c,Prefs.t(c,"باقي "+Prefs.i(c,"pre_"+idx,15)+" دقيقة","In "+Prefs.i(c,"pre_"+idx,15)+" minutes"));}
    // 1.11.1: the alert reads like the reference app he sent: the prayer and its time on top, then
    // «حان الآن وقت صلاة …», then one short hadith line (Hadith.java, with its reference).
    else if(type==Scheduler.ADHAN){title=pn+" "+Engine.fmt(c,Engine.day(c,0)[idx]);text=Prefs.t(c,"حان الآن وقت صلاة "+pn,"It is time for prayer");}
    else if(type==Scheduler.POST_ADHAN){title=Prefs.t(c,"تذكير: صلاة ","Reminder: ")+pn;text=Engine.digits(c,Prefs.t(c,"مرّ "+Prefs.i(c,"pa_"+idx,0)+" دقيقة على الأذان","Adhan was "+Prefs.i(c,"pa_"+idx,0)+" minutes ago"));}
    else if(type>=Salawat.SALAWAT&&type<=Salawat.DAILY){
      title=Prefs.t(c,"اللهم صلِّ وسلِّم على نبينا محمد ﷺ","O Allah, send blessings and peace upon our Prophet Muhammad \uFDFA");
      text=type==Salawat.FRI_AM?Prefs.t(c,"يوم الجمعة: اقرأ سورة الكهف وأكثر من الصلاة على النبي ﷺ","It is Friday: read Surah Al-Kahf and send many blessings on the Prophet \uFDFA"):
        type==Salawat.FRI_PM?Prefs.t(c,"اقترب المغرب: ساعة الإجابة، أكثر من الدعاء والصلاة على النبي ﷺ","Maghrib is near on Friday: make dua and send blessings on the Prophet \uFDFA"):
        type==Salawat.DAILY?Prefs.t(c,"تذكير يومي بالصلاة على النبي ﷺ","Your daily reminder to send blessings on the Prophet \uFDFA"):
        Prefs.t(c,"من صلى عليَّ صلاة صلى الله عليه بها عشرًا","Whoever sends one blessing on me, Allah sends ten upon him");
      if(type==Salawat.FRI_AM)title=Prefs.t(c,"جمعة مباركة","Blessed Friday");
      if(type==Salawat.FRI_PM)title=Prefs.t(c,"ساعة الإجابة","The hour of response");
    }
    else if(type==Scheduler.AFTER&&Scheduler.duaOn(c,idx)){
      title=Prefs.t(c,"دعاء بعد صلاة ","Du'a after ")+pn;text=Prefs.t(c,"دعاء الشيخ الشعراوي","Sheikh Al-Sha'rawi's du'a");}
    else {title=Prefs.t(c,"أذكار بعد صلاة ","Dhikr after ")+pn;text=Prefs.t(c,"لا تنس أذكار بعد الصلاة","Don't forget your post-prayer dhikr");}
    if(type==-99){title=Prefs.t(c,"تجربة التنبيه","Test alert");text=Prefs.t(c,"التنبيهات تعمل بشكل سليم","Alerts are working");}
    return new String[]{title,text};
  }
  @Override public IBinder onBind(Intent i){return null;}
  @Override public int onStartCommand(Intent in,int flags,int startId){
    if(in!=null&&"stop".equals(in.getAction())){onStop(in);return START_NOT_STICKY;}
    int type=in==null?1:in.getIntExtra("type",1),idx=Engine.clamp(in==null?0:in.getIntExtra("idx",0));
    long adhanAt=in==null?0:in.getLongExtra("t",0);
    // 1.10.6: the stop button and a swipe both carry the instant this prayer's du'a is due.
    long duaAt=(type==Scheduler.ADHAN||type==-99)?duaAtFor(this,idx,adhanAt):-1;
    // An adhan that is playing is never cut by another alert: re-attach the foreground notification and skip the newcomer.
    if(adhanActive&&curNotif!=null){try{if(Build.VERSION.SDK_INT>=29)startForeground(NID,curNotif,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);else startForeground(NID,curNotif);}catch(Exception e){}return START_NOT_STICKY;}
    cleanup();
    Context c=this;
    String[] tt=content(c,type,idx);String title=tt[0],text=tt[1];
    NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    boolean sal=(type>=Salawat.SALAWAT&&type<=Salawat.DAILY)||type==-98;
    if(type==-98){title=Prefs.t(c,"اللهم صلِّ وسلِّم على نبينا محمد ﷺ","O Allah, send blessings and peace upon our Prophet Muhammad \uFDFA");text=Prefs.t(c,"هذه تجربة تذكير","This is a test reminder");}
    // 1.10.9: the reminder is a heads-up notification on its own channel. The channel itself stays silent
    // because the chosen zikr sound is played below on the alarm stream, and the app vibrates itself so the
    // switch in Settings still decides. The old silent channel is removed so it stops showing up in Settings.
    salNotif=sal;
    // 1.11.0: the channel is created through Channels, which honours the switch the user set in Settings.
    // Creating it here with a fixed importance would turn a channel he turned off back on at the next adhan.
    if(Build.VERSION.SDK_INT>=26){Channels.create(c,sal?SAL_CH:CH);if(sal){try{nm.deleteNotificationChannel("sali_salawat_v1");}catch(Exception e){}}}
    PendingIntent open=PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    PendingIntent stop=stopPI(idx,duaAt);
    Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,sal?SAL_CH:CH):new Notification.Builder(c);
    nb.setSmallIcon(sal?R.drawable.ic_stat_pbuh:R.drawable.ic_notif).setContentTitle(title).setContentText(text).setContentIntent(open).setCategory(Notification.CATEGORY_ALARM).setAutoCancel(true).setDeleteIntent(stop)
      // 2.2.3: the title already carries the prayer time, so the system stamp beside it made the time read
      // twice. The alert belongs to the prayer time, not to the moment it was posted.
      .setShowWhen(false)
      .addAction(new Notification.Action.Builder(null,Prefs.t(c,"إيقاف","Stop"),stop).build());
    // the hadith sits on the second body line and shows with the alert, not only after expanding it
    if(type==Scheduler.ADHAN){String hl=Hadith.line(c,idx);if(!hl.isEmpty())nb.setStyle(new Notification.BigTextStyle().bigText(text+"\n"+hl));}
    if(sal){try{nb.setLargeIcon(android.graphics.BitmapFactory.decodeResource(getResources(),R.drawable.ic_pbuh));}catch(Exception e){}}
    Notification n=nb.build();curNotif=n;
    if(Build.VERSION.SDK_INT>=29)startForeground(NID,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);else startForeground(NID,n);
    if(sal){
      // 1.10.9: the reminder sounds on the alarm stream (play(true) below), which is not muted by the
      // phone being on vibrate or by Do Not Disturb, so it behaves like the adhan instead of like a
      // notification. Vibration is on unless he turned it off.
      vibrate=Prefs.b(c,"sal_vib",true);if(vibrate)vibrate();
      sid=Salawat.pickSound(c);sidx=0;vol=Prefs.i(c,"sal_vol",70)/100f;repeats=1;stopper=this::finish;
      if(sid==null){h.postDelayed(stopper,20000);return START_NOT_STICKY;} // "no sound": the notification still shows, then clears
      h.postDelayed(stopper,25000);play(true);return START_NOT_STICKY;
    }
    boolean isAdhan=type==Scheduler.ADHAN||type==-99;
    // 1.10.3: with no gap set, the du'a follows the adhan sound instead of starting on top of it.
    chainDua=type==Scheduler.ADHAN&&Scheduler.duaFollowsAdhan(c,idx);
    String dua=type==Scheduler.AFTER?Scheduler.duaSel(c,idx):"off";
    boolean isDua=!dua.equals("off");
    boolean longAudio=isAdhan||isDua; // wake lock, alarm usage, duration-based stop
    boolean silent=Prefs.b(c,"silent_"+idx,false);
    vibrate=Prefs.b(c,"vib_"+idx,true);
    if(vibrate)vibrate();
    if(silent){stopper=this::finish;h.postDelayed(stopper,4000);return START_NOT_STICKY;}
    sid=isAdhan?Snd.sel(c,idx):isDua?("dua_"+dua):(type==Scheduler.PRE?"soon_"+Prefs.s(c,"presnd_"+idx,"new"):Prefs.s(c,"alert_snd","chime_1"));sidx=idx;
    vol=(isAdhan?Prefs.i(c,"vol_"+idx,80):Prefs.i(c,"alert_vol",70))/100f;
    repeats=Math.max(1,isAdhan?Prefs.i(c,"rep_"+idx,1):1);
    stopper=this::finish;
    if(longAudio){adhanActive=true;testAlert=type==-99;h.postDelayed(stopper,60000L);} // provisional ceiling until the file length is known
    else h.postDelayed(stopper,15000L);
    play(longAudio);
    return START_NOT_STICKY;
  }
  void vibrate(){try{Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);long[] p={0,500,300,500,300,800};
    if(Build.VERSION.SDK_INT>=26)v.vibrate(VibrationEffect.createWaveform(p,-1));else v.vibrate(p,-1);}catch(Exception e){}}
  /** Plays sid. asAlarm puts it on the alarm stream with audio focus: that is what the adhan uses, and what
   *  the salawat reminder uses since 1.10.9, because the notification stream is silent in vibrate mode and
   *  in Do Not Disturb. */
  void play(boolean asAlarm){
    try{
      mp=new MediaPlayer();
      if(asAlarm){try{mp.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);}catch(Exception e){}focus();}
      mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(asAlarm?AudioAttributes.USAGE_ALARM:AudioAttributes.USAGE_NOTIFICATION_EVENT).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
      Snd.source(this,mp,sid,sidx);
      mp.setVolume(vol,vol);
      mp.setOnCompletionListener(m->{ if(--repeats>0){h.postDelayed(()->{try{if(mp!=null){mp.seekTo(0);mp.start();}}catch(Exception e){}},3000);}
        else if(chainDua){chainDua=false;startDua();}
        else if(salNotif){h.removeCallbacks(stopper);h.postDelayed(stopper,20000);} // 1.10.9: read it, then it clears itself
        else finish(); });
      mp.setOnErrorListener((m,w,e)->{ if(chainDua){chainDua=false;startDua();return true;} finish();return true;});
      mp.setOnPreparedListener(m->{
        if(asAlarm){try{int d=m.getDuration();long cap=d>0?(long)d*repeats+3000L*(repeats-1)+20000L:900000L;if(testAlert)cap=Math.min(cap,30000L);
          h.removeCallbacks(stopper);h.postDelayed(stopper,cap);}catch(Exception e){}}
        m.start();});
      mp.prepareAsync();
    }catch(Exception e){finish();}
  }
  /** The adhan sound has finished: play the chosen du'a straight away, same route, same volume. */
  void startDua(){
    String d=Scheduler.duaSel(this,sidx);
    if(d.equals("off")){finish();return;}
    if(mp!=null){try{mp.stop();}catch(Exception e){}try{mp.release();}catch(Exception e){}mp=null;}
    sid="dua_"+d;repeats=1;vol=Prefs.i(this,"alert_vol",70)/100f;
    try{
      String[] tt=content(this,Scheduler.AFTER,sidx);
      PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
      PendingIntent stop=stopPI(sidx,-1);
      Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CH):new Notification.Builder(this);
      nb.setSmallIcon(R.drawable.ic_notif).setContentTitle(tt[0]).setContentText(tt[1]).setContentIntent(open).setCategory(Notification.CATEGORY_ALARM).setAutoCancel(true).setDeleteIntent(stop).setShowWhen(false)
        .addAction(new Notification.Action.Builder(null,Prefs.t(this,"إيقاف","Stop"),stop).build());
      curNotif=nb.build();
      if(Build.VERSION.SDK_INT>=29)startForeground(NID,curNotif,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);else startForeground(NID,curNotif);
    }catch(Exception e){}
    h.removeCallbacks(stopper);h.postDelayed(stopper,180000L);
    play(true);
  }
  /** 1.10.6: the instant this prayer's du'a is due, or -1 when stopping the adhan must not touch it. */
  static long duaAtFor(Context c,int idx,long adhanAt){
    try{
      if(!Scheduler.duaOn(c,idx))return -1;
      long base=adhanAt>0?adhanAt:(Engine.day(c,0).length>idx?Engine.day(c,0)[idx]:0);
      if(base<=0)return -1;
      return base+Scheduler.duaDelay(c,idx)*60000L;
    }catch(Exception e){return -1;}
  }
  PendingIntent stopPI(int idx,long duaAt){
    Intent s=new Intent(this,AlertService.class).setAction("stop").putExtra("idx",idx).putExtra("dua_at",duaAt);
    return PendingIntent.getService(this,2,s,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  }
  /** 1.10.6: stopping the adhan stops that prayer's du'a with it, so nothing starts playing after he silenced it.
   *  Covers the «إيقاف» action, a swipe that dismisses the notification, and the in-app stop, which all land here. */
  void onStop(Intent in){
    try{
      int i=in.getIntExtra("idx",-1);long at=in.getLongExtra("dua_at",-1);
      if(i>=0&&at>System.currentTimeMillis()&&Scheduler.duaOn(this,i)){
        Scheduler.skipDua(this,i,at);
        Scheduler.scheduleNext(this); // drop the queued du'a alarm now instead of letting it fire a minute later
      }
    }catch(Exception e){}
    finish();
  }
  void focus(){try{am=(AudioManager)getSystemService(AUDIO_SERVICE);
    if(Build.VERSION.SDK_INT>=26){AudioFocusRequest r=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setOnAudioFocusChangeListener(fl).build();focusReq=r;am.requestAudioFocus(r);}
    else am.requestAudioFocus(fl,AudioManager.STREAM_ALARM,AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);}catch(Exception e){}}
  void abandonFocus(){try{if(am!=null){if(Build.VERSION.SDK_INT>=26&&focusReq!=null)am.abandonAudioFocusRequest((AudioFocusRequest)focusReq);else am.abandonAudioFocus(fl);}}catch(Exception e){}focusReq=null;}
  void cleanup(){adhanActive=false;testAlert=false;abandonFocus();h.removeCallbacksAndMessages(null);if(mp!=null){try{mp.stop();}catch(Exception e){}try{mp.release();}catch(Exception e){}mp=null;}}
  /** 1.10.9: a salawat reminder takes its notification with it, so nothing is left in the shade and the
   *  «إيقاف» action never outlives the sound. Prayer alerts keep their notification as before. */
  void finish(){
    cleanup();
    if(Build.VERSION.SDK_INT>=24)stopForeground(salNotif?STOP_FOREGROUND_REMOVE:STOP_FOREGROUND_DETACH);
    else if(salNotif)stopForeground(true);
    stopSelf();
  }
  @Override public void onDestroy(){cleanup();super.onDestroy();}
}
