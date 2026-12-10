package com.instinct.sali;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
/** A live preview of one widget inside Settings: the same artwork the launcher gets, plus the real
 *  Chronometer ticking, so what he sees here is what lands on the home screen. */
public class WidgetPrev {
  /** preview size in dp for each kind: day, small, medium, large, vert (same aspect as the widget) */
  static final int[][] PX={{168,222},{104,104},{300,132},{212,212},{92,209},{104,104}};
  static View make(Context c,int k){
    int w=PX[k][0],h=PX[k][1];
    FrameLayout f=(FrameLayout)LayoutInflater.from(c).inflate(R.layout.widget_day,null);
    f.setLayoutParams(new LinearLayout.LayoutParams(U.dp(c,w),U.dp(c,h)));
    ImageView img=(ImageView)f.findViewById(R.id.img);
    Bitmap bm=WidgetArt.render(c,k,w,h);
    img.setImageBitmap(bm);
    View row=f.findViewById(R.id.cdrow);
    if(!WidgetArt.cdShown||row==null){if(row!=null)row.setVisibility(View.GONE);return f;}
    row.setVisibility(View.VISIBLE);
    TextView lbl=(TextView)f.findViewById(R.id.cdlbl),hrs=(TextView)f.findViewById(R.id.cdh);
    Chronometer cd=(Chronometer)f.findViewById(R.id.cd);
    long now=System.currentTimeMillis();long[] t=Engine.day(c,0);int nx=Engine.nextIdx(t,now);
    long target=nx<0?Engine.day(c,1)[0]:t[nx];int i=nx<0?0:nx;
    boolean ar=Prefs.ar(c);
    boolean withLabel=k==0||k==2||k==3;
    lbl.setVisibility(withLabel?View.VISIBLE:View.GONE);
    if(withLabel)lbl.setText(ar?"باقي لأذان "+Engine.name(c,i):Engine.name(c,i)+" in");
    int size=Math.max(1,Math.round(WidgetArt.CD[1])),col=WidgetArt.cdColor;
    lbl.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
    hrs.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
    cd.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
    lbl.setTextColor(col);hrs.setTextColor(col);cd.setTextColor(col);
    long rem=Math.max(0,target-now);
    hrs.setText(rem>=3600000L?"":"0:");
    row.setLayoutDirection(ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
    row.setPadding(0,Math.max(0,Math.round(WidgetArt.CD[0])),0,0);
    cd.setBase(SystemClock.elapsedRealtime()+rem);
    cd.setCountDown(true);
    cd.start();
    return f;
  }
}
