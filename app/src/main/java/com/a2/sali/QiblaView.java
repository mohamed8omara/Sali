package com.a2.sali;
import android.content.Context;
import android.graphics.*;
import android.hardware.*;
import android.hardware.GeomagneticField;
import android.view.*;
import android.widget.*;

/** The qibla page of the 1.12.0 identity: a compass dial with the degree ring, the Kaaba at its centre and
 *  a gold needle to the qibla, then distance, angle and signal accuracy, then the calibration note. */
public class QiblaView implements SensorEventListener {
  Context c;U.Th th;MainActivity act;SensorManager sm;Sensor rot;float az=0;boolean has;int acc=SensorManager.SENSOR_STATUS_UNRELIABLE;
  double qb,decl;Compass cv;TextView tvStatus;

  QiblaView(MainActivity a){act=a;c=a;th=U.th(c);}

  static String dirName(Context c,double deg){
    String[] ar={"شمال","شمال شرق","شرق","جنوب شرق","جنوب","جنوب غرب","غرب","شمال غرب"};
    String[] en={"north","north-east","east","south-east","south","south-west","west","north-west"};
    int i=(int)Math.round(((deg%360)+360)%360/45.0)%8;
    return Prefs.ar(c)?ar[i]:en[i];
  }

  class Compass extends View{
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    Compass(Context x){super(x);}
    @Override protected void onMeasure(int w,int h){
      int s=Math.min(MeasureSpec.getSize(w),MeasureSpec.getSize(h));
      if(MeasureSpec.getMode(w)==MeasureSpec.UNSPECIFIED)s=U.dp(c,330);
      setMeasuredDimension(s,s);
    }
    @Override protected void onDraw(Canvas cv2){
      float size=Math.min(getWidth(),getHeight()),cx=getWidth()/2f,cy=getHeight()/2f;
      float R=size/2f-U.dp(c,6);
      int discA=th.dark?0xFF0C3B2C:0xFF11402F,discB=th.dark?0xFF05190F:0xFF08281C;
      // the face
      p.setStyle(Paint.Style.FILL);
      p.setShader(new RadialGradient(cx,cy*0.9f,R*1.05f,discA,discB,Shader.TileMode.CLAMP));
      cv2.drawCircle(cx,cy,R-U.dp(c,18),p);
      p.setShader(null);
      // the pattern inside the face
      cv2.save();
      Path face=new Path();face.addCircle(cx,cy,R-U.dp(c,18),Path.Direction.CW);cv2.clipPath(face);
      Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);pt.setStyle(Paint.Style.STROKE);pt.setStrokeWidth(Math.max(1f,U.dp(c,0.7f)));
      pt.setColor(U.alpha(th.gold,0x18));
      for(int i=0;i<8;i++){double a=Math.PI*2*i/8;Ornament.star(cv2,cx+(float)Math.cos(a)*R*0.62f,cy+(float)Math.sin(a)*R*0.62f,R*0.16f,pt);}
      Ornament.star(cv2,cx,cy,R*0.42f,pt);
      cv2.restore();
      // the dial turns with the phone
      cv2.save();cv2.rotate(-az,cx,cy);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(U.dp(c,1.2f));p.setColor(U.alpha(th.gold,0x88));
      cv2.drawCircle(cx,cy,R-U.dp(c,4),p);
      cv2.drawCircle(cx,cy,R-U.dp(c,18),p);
      for(int a=0;a<360;a+=5){
        boolean big=a%15==0;
        p.setStrokeWidth(big?U.dp(c,1.6f):U.dp(c,1f));
        p.setColor(U.alpha(th.gold,big?0xCC:0x55));
        double ra=Math.toRadians(a-90);
        float r1=R-U.dp(c,4),r2=R-(big?U.dp(c,12):U.dp(c,8));
        cv2.drawLine(cx+(float)Math.cos(ra)*r1,cy+(float)Math.sin(ra)*r1,cx+(float)Math.cos(ra)*r2,cy+(float)Math.sin(ra)*r2,p);
      }
      Paint tx=new Paint(Paint.ANTI_ALIAS_FLAG);tx.setTypeface(U.font(c,false));tx.setTextAlign(Paint.Align.CENTER);
      tx.setTextSize(U.dp(c,8.5f));tx.setColor(U.alpha(th.gold,0xAA));
      for(int a=0;a<360;a+=30){
        cv2.save();cv2.rotate(a,cx,cy);
        cv2.drawText(Engine.digits(c,""+a),cx,cy-R+U.dp(c,24),tx);
        cv2.restore();
      }
      String[] L={"N","E","S","W"};
      tx.setTextSize(U.dp(c,13));tx.setTypeface(U.font(c,true));
      for(int i=0;i<4;i++){
        double ra=Math.toRadians(i*90-90);float rr=R-U.dp(c,40);
        tx.setColor(i==0?0xFFE8C766:U.alpha(th.gold,0xCC));
        cv2.drawText(L[i],cx+(float)Math.cos(ra)*rr,cy+(float)Math.sin(ra)*rr+U.dp(c,4),tx);
      }
      // the needle, drawn on the dial so it points at the real bearing
      cv2.save();cv2.rotate((float)qb,cx,cy);
      float tipY=cy-R+U.dp(c,58);
      Paint glow=new Paint(Paint.ANTI_ALIAS_FLAG);
      glow.setShader(new RadialGradient(cx,tipY,U.dp(c,40),U.alpha(th.gold,0x55),U.alpha(th.gold,0),Shader.TileMode.CLAMP));
      cv2.drawCircle(cx,tipY,U.dp(c,40),glow);
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(U.dp(c,5));
      p.setShader(new LinearGradient(cx,cy,cx,tipY,U.alpha(th.gold,0xAA),0xFFF6E1A0,Shader.TileMode.CLAMP));
      cv2.drawLine(cx,cy-U.dp(c,26),cx,tipY+U.dp(c,6),p);
      p.setShader(null);
      Paint f=new Paint(Paint.ANTI_ALIAS_FLAG);f.setColor(0xFFF6E1A0);
      Path ar=new Path();ar.moveTo(cx,tipY-U.dp(c,12));ar.lineTo(cx-U.dp(c,8),tipY+U.dp(c,6));ar.lineTo(cx+U.dp(c,8),tipY+U.dp(c,6));ar.close();
      cv2.drawPath(ar,f);
      Ornament.star(cv2,cx,tipY-U.dp(c,16),U.dp(c,6),f);
      cv2.restore();
      cv2.restore();
      // the Kaaba sits on top, at the centre
      kaaba(cv2,cx,cy-U.dp(c,6),U.dp(c,54));
      // the angle, fixed under the centre
      Paint big=new Paint(Paint.ANTI_ALIAS_FLAG);big.setTypeface(U.font(c,true));big.setTextAlign(Paint.Align.CENTER);
      big.setTextSize(U.dp(c,20));big.setColor(0xFFF6E1A0);
      cv2.drawText(Engine.digits(c,String.format(java.util.Locale.US,"%.0f°",qb)),cx,cy+U.dp(c,58),big);
      big.setTextSize(U.dp(c,10));big.setTypeface(U.font(c,false));big.setColor(U.alpha(0xFFF6E1A0,0xBB));
      cv2.drawText(dirName(c,qb),cx,cy+U.dp(c,74),big);
      // which way the phone is facing
      Paint hd=new Paint(Paint.ANTI_ALIAS_FLAG);hd.setColor(0xFFF6E1A0);
      Path tri=new Path();tri.moveTo(cx,cy-R+U.dp(c,1));tri.lineTo(cx-U.dp(c,7),cy-R-U.dp(c,9));tri.lineTo(cx+U.dp(c,7),cy-R-U.dp(c,9));tri.close();
      cv2.drawPath(tri,hd);
    }
    void kaaba(Canvas cv2,float cx,float cy,float s){
      Paint sh=new Paint(Paint.ANTI_ALIAS_FLAG);sh.setColor(0x66000000);
      cv2.drawOval(new RectF(cx-s*0.55f,cy+s*0.42f,cx+s*0.55f,cy+s*0.62f),sh);
      RectF body=new RectF(cx-s*0.42f,cy-s*0.40f,cx+s*0.42f,cy+s*0.46f);
      Paint g=new Paint(Paint.ANTI_ALIAS_FLAG);
      g.setShader(new LinearGradient(body.left,body.top,body.right,body.bottom,0xFF2A2A2C,0xFF050506,Shader.TileMode.CLAMP));
      cv2.drawRoundRect(body,s*0.05f,s*0.05f,g);
      Paint gold=new Paint(Paint.ANTI_ALIAS_FLAG);gold.setColor(0xFFD9B65A);
      cv2.drawRect(body.left,body.top+s*0.30f,body.right,body.top+s*0.41f,gold);
      gold.setColor(0xFFB08A2E);
      cv2.drawRect(cx+s*0.12f,body.top+s*0.50f,cx+s*0.30f,body.bottom-s*0.02f,gold);
      Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(U.dp(c,0.8f));
      edge.setColor(U.alpha(0xFFD9B65A,0x88));cv2.drawRoundRect(body,s*0.05f,s*0.05f,edge);
    }
  }

  View build(){
    ScrollView sv=new ScrollView(c);sv.setBackground(Ornament.page(c,th));sv.setFillViewport(true);
    LinearLayout root=U.col(c);int p=U.dp(c,16);root.setPadding(p,act.inTop+U.dp(c,12),p,U.dp(c,18));sv.addView(root);
    LinearLayout hd=U.row(c);hd.setGravity(Gravity.CENTER);
    LinearLayout hcol=U.col(c);hcol.setGravity(Gravity.CENTER);
    TextView t=U.tv(c,th,Prefs.t(c,"اتجاه القبلة","Qibla direction"),23,th.text,true);t.setGravity(Gravity.CENTER);hcol.addView(t);
    TextView sub=U.tv(c,th,Prefs.t(c,"حدد اتجاه الكعبة المشرفة بدقة","Find the direction of the Kaaba"),12,th.sub,false);
    sub.setGravity(Gravity.CENTER);sub.setPadding(0,U.dp(c,4),0,0);hcol.addView(sub);
    hd.addView(hcol,new LinearLayout.LayoutParams(0,-2,1));
    root.addView(hd);
    root.addView(new Ornament.Rule(c,th),new LinearLayout.LayoutParams(-1,-2));

    double lat=Engine.lat(c),lng=Engine.lng(c);qb=Engine.qibla(lat,lng);
    try{decl=new GeomagneticField((float)lat,(float)lng,0,System.currentTimeMillis()).getDeclination();}catch(Exception e){decl=0;}
    int cw=Math.min(c.getResources().getDisplayMetrics().widthPixels-2*p,U.dp(c,330));
    cv=new Compass(c);
    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(cw,cw);clp.gravity=Gravity.CENTER_HORIZONTAL;clp.topMargin=U.dp(c,8);
    root.addView(cv,clp);

    // the three readings
    LinearLayout stats=U.row(c);
    stats.addView(stat(Icons.PIN,Engine.digits(c,String.format(java.util.Locale.US,"%,.0f",Engine.distKm(lat,lng)))+Prefs.t(c," كم"," km"),Prefs.t(c,"إلى مكة","to Makkah")),new LinearLayout.LayoutParams(0,-1,1));
    LinearLayout.LayoutParams s2=new LinearLayout.LayoutParams(0,-1,1);s2.setMarginStart(U.dp(c,9));
    stats.addView(stat(Icons.COMPASS,Engine.digits(c,String.format(java.util.Locale.US,"%.0f°",qb)),Prefs.t(c,"الزاوية","the angle")),s2);
    LinearLayout.LayoutParams s3=new LinearLayout.LayoutParams(0,-1,1);s3.setMarginStart(U.dp(c,9));
    stats.addView(stat(Icons.SIGNAL,accuracy(),Prefs.t(c,"دقة الإشارة","signal accuracy")),s3);
    LinearLayout.LayoutParams stp=new LinearLayout.LayoutParams(-1,-2);stp.topMargin=U.dp(c,14);root.addView(stats,stp);

    tvStatus=U.tv(c,th,"",12,th.sub,false);tvStatus.setGravity(Gravity.CENTER);
    LinearLayout.LayoutParams stt=new LinearLayout.LayoutParams(-1,-2);stt.topMargin=U.dp(c,12);root.addView(tvStatus,stt);

    // calibration, as before
    Ornament.Plate card=new Ornament.Plate(c,th,false);
    LinearLayout in=U.col(c);in.setPadding(U.dp(c,14),U.dp(c,13),U.dp(c,14),U.dp(c,14));
    LinearLayout ch=U.row(c);
    ch.addView(new Ornament.Badge(c,th,Icons.COMPASS,30,false));
    TextView ct=U.tv(c,th,Prefs.t(c,"كيف تعاير البوصلة؟","How to calibrate"),14,th.text,true);
    LinearLayout.LayoutParams ctp=new LinearLayout.LayoutParams(-1,-2);ctp.setMarginStart(U.dp(c,10));ch.addView(ct,ctp);
    in.addView(ch);
    TextView how=U.tv(c,th,Prefs.t(c,"حرّك الهاتف في الهواء على شكل رقم 8 عدة مرات، وابتعد عن المعادن والمغناطيس والأجهزة الكهربائية، وأمسك الهاتف أفقيًا. المؤشر الذهبي بالأعلى هو اتجاه الهاتف، والسهم الذهبي يشير للقبلة.","Move your phone in a figure-8 a few times, stay away from metal and magnets, and hold it flat. The gold marker at the top is the phone's heading; the gold arrow points to the qibla."),12,th.sub,false);
    how.setPadding(0,U.dp(c,8),0,0);in.addView(how);
    card.addView(in);
    LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.topMargin=U.dp(c,14);root.addView(card,cl);

    sm=(SensorManager)c.getSystemService(Context.SENSOR_SERVICE);rot=sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
    has=rot!=null;
    tvStatus.setText(has?"":Prefs.t(c,"جهازك لا يحتوي على مستشعر بوصلة، تقدر تستخدم الزاوية المكتوبة بالأعلى مع بوصلة خارجية.","This device has no compass sensor; use the angle above with an external compass."));
    return sv;
  }
  LinearLayout stat(int icon,String valueText,String label){
    Ornament.Plate pl=new Ornament.Plate(c,th,false);
    LinearLayout in=U.col(c);in.setGravity(Gravity.CENTER_HORIZONTAL);in.setPadding(U.dp(c,6),U.dp(c,12),U.dp(c,6),U.dp(c,12));
    in.addView(new Ornament.Badge(c,th,icon,28,false));
    TextView value=U.tv(c,th,valueText,13,th.gold,true);
    value.setGravity(Gravity.CENTER);value.setSingleLine(true);
    LinearLayout.LayoutParams vl=new LinearLayout.LayoutParams(-1,-2);vl.topMargin=U.dp(c,7);in.addView(value,vl);
    TextView l=U.tv(c,th,label,10,th.sub,false);l.setGravity(Gravity.CENTER);l.setMaxLines(1);
    in.addView(l,new LinearLayout.LayoutParams(-1,-2));
    pl.addView(in,new LinearLayout.LayoutParams(-1,-2));
    LinearLayout wrap=new LinearLayout(c);wrap.setOrientation(LinearLayout.VERTICAL);wrap.addView(pl,new LinearLayout.LayoutParams(-1,-2));
    return wrap;
  }
  String accuracy(){
    if(!has)return Prefs.t(c,"غير متاح","n/a");
    if(acc>=SensorManager.SENSOR_STATUS_ACCURACY_HIGH)return Prefs.t(c,"ممتاز","high");
    if(acc>=SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)return Prefs.t(c,"جيد","fair");
    return Prefs.t(c,"ضعيف","low");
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
    if(tvStatus!=null&&has)tvStatus.setText(acc<=SensorManager.SENSOR_STATUS_ACCURACY_LOW
      ?Prefs.t(c,"دقة البوصلة منخفضة، عاير الجهاز","Low compass accuracy, please calibrate")
      :Prefs.t(c,"البوصلة جاهزة","Compass ready"));
  }
  @Override public void onAccuracyChanged(Sensor s,int a){acc=a;}
}
