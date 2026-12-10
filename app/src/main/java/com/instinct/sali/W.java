package com.instinct.sali;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
public class W {
  static final Class<?>[] KINDS={WidgetDay.class,WidgetSmall.class,WidgetMedium.class,WidgetLarge.class,WidgetVert.class};
  static void updateAll(Context c){
    try{
      AppWidgetManager m=AppWidgetManager.getInstance(c);boolean any=false;
      for(int k=0;k<5;k++){int[] ids=m.getAppWidgetIds(new ComponentName(c,KINDS[k]));
        for(int id:ids){any=true;update(c,m,id,k);}}
      if(any)WidgetDay.tick(c);
    }catch(Exception e){}
  }
  static void update(Context c,AppWidgetManager m,int id,int k){
    try{
      int[] sz=WidgetArt.size(c,k,id);
      m.updateAppWidget(id,build(c,k,sz[0],sz[1]));
    }catch(Exception e){}
  }
  /** The widget as the launcher gets it: the artwork as a bitmap, and the countdown line as a real
   *  Chronometer so the seconds tick inside the launcher instead of the app waking every second.
   *  WidgetArt.cdMark() filled CD[] with the row's top, text size, colour and max width in view pixels. */
  static RemoteViews build(Context c,int k,int wdp,int hdp){
    Bitmap bm=WidgetArt.render(c,k,wdp,hdp);
    RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_day);
    v.setImageViewBitmap(R.id.img,bm);
    v.setOnClickPendingIntent(R.id.root,PendingIntent.getActivity(c,3,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
    boolean on=WidgetArt.cdShown;
    v.setViewVisibility(R.id.cdrow,on?View.VISIBLE:View.GONE);
    if(on){
      long now=System.currentTimeMillis();long[] t=Engine.day(c,0);int nx=Engine.nextIdx(t,now);
      long target=nx<0?Engine.day(c,1)[0]:t[nx];
      int i=nx<0?0:nx;
      boolean ar=Prefs.ar(c),withLabel=k==0||k==2||k==3; // the small and tall widgets show the timer alone
      v.setViewVisibility(R.id.cdlbl,withLabel?View.VISIBLE:View.GONE);
      if(withLabel)v.setTextViewText(R.id.cdlbl,ar?"باقي لأذان "+Engine.name(c,i):Engine.name(c,i)+" in");
      int size=Math.max(1,Math.round(WidgetArt.CD[1])),col=WidgetArt.cdColor;
      // the platform Chronometer prints MM:SS under an hour and H:MM:SS above it, so the hours are a
      // separate prefix kept in step by this build (the widget is rebuilt every minute).
      long rem=Math.max(0,target-now);
      v.setTextViewText(R.id.cdh,rem>=3600000L?"":"0:");
      v.setTextViewTextSize(R.id.cdlbl,TypedValue.COMPLEX_UNIT_PX,size);
      v.setTextViewTextSize(R.id.cdh,TypedValue.COMPLEX_UNIT_PX,size);
      v.setTextViewTextSize(R.id.cd,TypedValue.COMPLEX_UNIT_PX,size);
      v.setTextColor(R.id.cdlbl,col);v.setTextColor(R.id.cdh,col);v.setTextColor(R.id.cd,col);
      v.setInt(R.id.cdrow,"setLayoutDirection",ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
      v.setViewPadding(R.id.cdrow,0,Math.max(0,Math.round(WidgetArt.CD[0])),0,0);
      v.setChronometer(R.id.cd,android.os.SystemClock.elapsedRealtime()+rem,null,true);
      v.setChronometerCountDown(R.id.cd,true);
    }
    return v;
  }
}
