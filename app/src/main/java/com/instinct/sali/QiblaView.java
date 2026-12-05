package com.instinct.sali;
import android.content.Context;
import android.graphics.*;
import android.hardware.*;
import android.hardware.GeomagneticField;
import android.view.*;
import android.widget.*;
public class QiblaView implements SensorEventListener {
  Context c;U.Th th;MainActivity act;SensorManager sm;Sensor rot;float az=0;boolean has;long lastAcc=-1;int acc=SensorManager.SENSOR_STATUS_UNRELIABLE;
  double qb,decl;Compass cv;TextView tvInfo,tvStatus;
  QiblaView(MainActivity a){act=a;c=a;th=U.th(c);}
  class Compass extends View{
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    Compass(Context x){super(x);p.setTypeface(U.font(x,true));}
    @Override protected void onDraw(Canvas cv){
      float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2,r=Math.min(w,h)/2-U.dp(c,10);
      p.setStyle(Paint.Style.FILL);p.setColor(th.card);cv.drawCircle(cx,cy,r,p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(U.dp(c,3));p.setColor(th.line);cv.drawCircle(cx,cy,r,p);
      cv.save();cv.rotate(-az,cx,cy);
      p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(U.dp(c,18));
      String[] L={"N","E","S","W"};
      for(int i=0;i<4;i++){cv.save();cv.rotate(i*90,cx,cy);p.setColor(i==0?0xFFE5484D:th.sub);cv.drawText(L[i],cx,cy-r+U.dp(c,26),p);cv.restore();}
      p.setStrokeWidth(U.dp(c,1.5f));p.setColor(th.line);
      for(int a=0;a<360;a+=15){cv.save();cv.rotate(a,cx,cy);cv.drawLine(cx,cy-r+U.dp(c,36),cx,cy-r+U.dp(c,44),p);cv.restore();}
      // qibla marker rotates with the dial (fixed to real bearing)
      cv.save();cv.rotate((float)qb,cx,cy);
      p.setStyle(Paint.Style.FILL);p.setColor(th.accent);
      Path ar=new Path();ar.moveTo(cx,cy-r+U.dp(c,50));ar.lineTo(cx-U.dp(c,16),cy-U.dp(c,10));ar.lineTo(cx+U.dp(c,16),cy-U.dp(c,10));ar.close();cv.drawPath(ar,p);
      p.setStrokeWidth(U.dp(c,6));p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);cv.drawLine(cx,cy-U.dp(c,10),cx,cy+r/2.2f,p);
      cv.restore();cv.restore();
      p.setStyle(Paint.Style.FILL);p.setColor(th.text);cv.drawCircle(cx,cy,U.dp(c,6),p);
      // phone-forward indicator
      p.setColor(0xFFE5484D);Path t=new Path();t.moveTo(cx,cy-r-U.dp(c,2));t.lineTo(cx-U.dp(c,8),cy-r+U.dp(c,10));t.lineTo(cx+U.dp(c,8),cy-r+U.dp(c,10));t.close();cv.drawPath(t,p);
    }
  }
  View build(){
    ScrollView sv=new ScrollView(c);LinearLayout root=U.col(c);sv.setFillViewport(true);int p=U.dp(c,16);root.setPadding(p,p+act.inTop,p,p);sv.addView(root);
    root.addView(U.tv(c,th,Prefs.t(c,"اتجاه القبلة","Qibla direction"),22,th.text,true));
    double lat=Engine.lat(c),lng=Engine.lng(c);qb=Engine.qibla(lat,lng);
    try{decl=new GeomagneticField((float)lat,(float)lng,0,System.currentTimeMillis()).getDeclination();}catch(Exception e){decl=0;}
    tvInfo=U.tv(c,th,Prefs.t(c,"زاوية القبلة من الشمال: ","Qibla angle from north: ")+Engine.digits(c,String.format(java.util.Locale.US,"%.1f°",qb)),15,th.accent,true);
    tvInfo.setPadding(0,U.dp(c,6),0,0);root.addView(tvInfo);
    if(Prefs.b(c,"qibla_dist",true)){TextView d=U.tv(c,th,Prefs.t(c,"المسافة إلى الكعبة: ","Distance to the Kaaba: ")+Engine.digits(c,String.format(java.util.Locale.US,"%,.0f",Engine.distKm(lat,lng)))+Prefs.t(c," كم"," km"),14,th.sub,false);root.addView(d);}
    root.addView(new View(c),new LinearLayout.LayoutParams(1,0,1));
    cv=new Compass(c);LinearLayout.LayoutParams lp=U.lp(-1,U.dp(c,340));lp.setMargins(0,U.dp(c,10),0,0);root.addView(cv,lp);
    tvStatus=U.tv(c,th,"",13,th.sub,false);tvStatus.setGravity(Gravity.CENTER);tvStatus.setPadding(0,U.dp(c,8),0,U.dp(c,8));root.addView(tvStatus);root.addView(new View(c),new LinearLayout.LayoutParams(1,0,1));
    LinearLayout card=U.card(c,th);
    card.addView(U.tv(c,th,Prefs.t(c,"كيف تعاير البوصلة؟","How to calibrate"),15,th.text,true));
    TextView how=U.tv(c,th,Prefs.t(c,"حرّك الهاتف في الهواء على شكل رقم 8 عدة مرات، وابتعد عن المعادن والمغناطيس والأجهزة الكهربائية، وأمسك الهاتف أفقيًا. السهم الأحمر الصغير بالأعلى هو اتجاه الهاتف، والسهم الأزرق يشير للقبلة عندما يتطابقان مع الأعلى.","Move your phone in a figure-8 a few times, stay away from metal and magnets, and hold it flat. The small red marker at the top is the phone's heading; turn until the blue arrow points to the top."),13,th.sub,false);
    how.setPadding(0,U.dp(c,6),0,0);card.addView(how);root.addView(card);
    sm=(SensorManager)c.getSystemService(Context.SENSOR_SERVICE);rot=sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
    has=rot!=null;
    tvStatus.setText(has?"":Prefs.t(c,"جهازك لا يحتوي على مستشعر بوصلة، تقدر تستخدم الزاوية المكتوبة بالأعلى مع بوصلة خارجية.","This device has no compass sensor; use the angle above with an external compass."));
    return sv;
  }
  void start(){if(has&&sm!=null)sm.registerListener(this,rot,SensorManager.SENSOR_DELAY_GAME);}
  void stop(){if(sm!=null)sm.unregisterListener(this);}
  float[] R=new float[9],O=new float[3];
  @Override public void onSensorChanged(SensorEvent e){
    SensorManager.getRotationMatrixFromVector(R,e.values);
    float[] R2=new float[9];
    SensorManager.remapCoordinateSystem(R,SensorManager.AXIS_X,SensorManager.AXIS_Y,R2);
    SensorManager.getOrientation(R2,O);
    float a=(float)Math.toDegrees(O[0])+(float)decl;a=(a+360)%360;
    float d=a-az;if(d>180)d-=360;if(d<-180)d+=360;az=(az+d*0.15f+360)%360;
    if(cv!=null)cv.invalidate();
    if(tvStatus!=null&&has){tvStatus.setText(acc<=SensorManager.SENSOR_STATUS_ACCURACY_LOW?Prefs.t(c,"دقة البوصلة منخفضة، عاير الجهاز","Low compass accuracy, please calibrate"):Prefs.t(c,"البوصلة جاهزة","Compass ready"));}
  }
  @Override public void onAccuracyChanged(Sensor s,int a){acc=a;}
}
