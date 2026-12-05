package com.instinct.sali;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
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
      int[] sz=WidgetArt.size(c,k,id);Bitmap bm=WidgetArt.render(c,k,sz[0],sz[1]);
      RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_day);v.setImageViewBitmap(R.id.img,bm);
      v.setOnClickPendingIntent(R.id.root,PendingIntent.getActivity(c,3,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
      m.updateAppWidget(id,v);
    }catch(Exception e){}
  }
}
