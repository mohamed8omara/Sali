package com.instinct.sali;
import java.util.*;
public class Cities {
  // arName|enName|arCountry|enCountry|lat|lng|tz
  static final String[] RAW={
"القاهرة|Cairo|مصر|Egypt|30.0444|31.2357|Africa/Cairo","الإسكندرية|Alexandria|مصر|Egypt|31.2001|29.9187|Africa/Cairo","الجيزة|Giza|مصر|Egypt|30.0131|31.2089|Africa/Cairo",
"شبرا الخيمة|Shubra El Kheima|مصر|Egypt|30.1286|31.2422|Africa/Cairo","بورسعيد|Port Said|مصر|Egypt|31.2653|32.3019|Africa/Cairo","السويس|Suez|مصر|Egypt|29.9668|32.5498|Africa/Cairo",
"المنصورة|Mansoura|مصر|Egypt|31.0364|31.3807|Africa/Cairo","طنطا|Tanta|مصر|Egypt|30.7865|31.0004|Africa/Cairo","الزقازيق|Zagazig|مصر|Egypt|30.5877|31.502|Africa/Cairo",
"دمنهور|Damanhur|مصر|Egypt|31.0341|30.4682|Africa/Cairo","الإسماعيلية|Ismailia|مصر|Egypt|30.5965|32.2715|Africa/Cairo","الفيوم|Fayoum|مصر|Egypt|29.3084|30.8428|Africa/Cairo",
"بني سويف|Beni Suef|مصر|Egypt|29.0661|31.0994|Africa/Cairo","المنيا|Minya|مصر|Egypt|28.1099|30.7503|Africa/Cairo","أسيوط|Asyut|مصر|Egypt|27.1783|31.1859|Africa/Cairo",
"سوهاج|Sohag|مصر|Egypt|26.5591|31.6948|Africa/Cairo","قنا|Qena|مصر|Egypt|26.1551|32.716|Africa/Cairo","الأقصر|Luxor|مصر|Egypt|25.6872|32.6396|Africa/Cairo",
"أسوان|Aswan|مصر|Egypt|24.0889|32.8998|Africa/Cairo","الغردقة|Hurghada|مصر|Egypt|27.2579|33.8116|Africa/Cairo","شرم الشيخ|Sharm El Sheikh|مصر|Egypt|27.9158|34.33|Africa/Cairo",
"العريش|Arish|مصر|Egypt|31.1316|33.7984|Africa/Cairo","مرسى مطروح|Marsa Matruh|مصر|Egypt|31.3543|27.2373|Africa/Cairo","كفر الشيخ|Kafr El Sheikh|مصر|Egypt|31.1107|30.9388|Africa/Cairo",
"دمياط|Damietta|مصر|Egypt|31.4165|31.8133|Africa/Cairo","بنها|Banha|مصر|Egypt|30.4667|31.1833|Africa/Cairo","شبين الكوم|Shebin El Kom|مصر|Egypt|30.5503|31.0123|Africa/Cairo",
"الخارجة|Kharga|مصر|Egypt|25.4514|30.5464|Africa/Cairo","6 أكتوبر|6th of October|مصر|Egypt|29.9285|30.9188|Africa/Cairo","العاشر من رمضان|10th of Ramadan|مصر|Egypt|30.2917|31.7417|Africa/Cairo",
"القاهرة الجديدة|New Cairo|مصر|Egypt|30.0074|31.4913|Africa/Cairo","مكة المكرمة|Makkah|السعودية|Saudi Arabia|21.3891|39.8579|Asia/Riyadh","المدينة المنورة|Madinah|السعودية|Saudi Arabia|24.4686|39.6142|Asia/Riyadh",
"الرياض|Riyadh|السعودية|Saudi Arabia|24.7136|46.6753|Asia/Riyadh","جدة|Jeddah|السعودية|Saudi Arabia|21.5433|39.1728|Asia/Riyadh","الدمام|Dammam|السعودية|Saudi Arabia|26.4207|50.0888|Asia/Riyadh",
"دبي|Dubai|الإمارات|UAE|25.2048|55.2708|Asia/Dubai","أبوظبي|Abu Dhabi|الإمارات|UAE|24.4539|54.3773|Asia/Dubai","الدوحة|Doha|قطر|Qatar|25.2854|51.531|Asia/Qatar",
"الكويت|Kuwait City|الكويت|Kuwait|29.3759|47.9774|Asia/Kuwait","المنامة|Manama|البحرين|Bahrain|26.2285|50.586|Asia/Bahrain","مسقط|Muscat|عمان|Oman|23.588|58.3829|Asia/Muscat",
"عمّان|Amman|الأردن|Jordan|31.9454|35.9284|Asia/Amman","القدس|Jerusalem|فلسطين|Palestine|31.7683|35.2137|Asia/Jerusalem","غزة|Gaza|فلسطين|Palestine|31.5017|34.4668|Asia/Gaza",
"رام الله|Ramallah|فلسطين|Palestine|31.9038|35.2034|Asia/Hebron","بيروت|Beirut|لبنان|Lebanon|33.8938|35.5018|Asia/Beirut","دمشق|Damascus|سوريا|Syria|33.5138|36.2765|Asia/Damascus",
"بغداد|Baghdad|العراق|Iraq|33.3152|44.3661|Asia/Baghdad","صنعاء|Sanaa|اليمن|Yemen|15.3694|44.191|Asia/Aden","الخرطوم|Khartoum|السودان|Sudan|15.5007|32.5599|Africa/Khartoum",
"طرابلس|Tripoli|ليبيا|Libya|32.8872|13.1913|Africa/Tripoli","تونس|Tunis|تونس|Tunisia|36.8065|10.1815|Africa/Tunis","الجزائر|Algiers|الجزائر|Algeria|36.7538|3.0588|Africa/Algiers",
"الرباط|Rabat|المغرب|Morocco|34.0209|-6.8416|Africa/Casablanca","الدار البيضاء|Casablanca|المغرب|Morocco|33.5731|-7.5898|Africa/Casablanca","إسطنبول|Istanbul|تركيا|Turkey|41.0082|28.9784|Europe/Istanbul",
"أنقرة|Ankara|تركيا|Turkey|39.9334|32.8597|Europe/Istanbul","طهران|Tehran|إيران|Iran|35.6892|51.389|Asia/Tehran","كراتشي|Karachi|باكستان|Pakistan|24.8607|67.0011|Asia/Karachi",
"لاهور|Lahore|باكستان|Pakistan|31.5204|74.3587|Asia/Karachi","إسلام آباد|Islamabad|باكستان|Pakistan|33.6844|73.0479|Asia/Karachi","دكا|Dhaka|بنغلاديش|Bangladesh|23.8103|90.4125|Asia/Dhaka",
"جاكرتا|Jakarta|إندونيسيا|Indonesia|-6.2088|106.8456|Asia/Jakarta","كوالالمبور|Kuala Lumpur|ماليزيا|Malaysia|3.139|101.6869|Asia/Kuala_Lumpur","دلهي|Delhi|الهند|India|28.6139|77.209|Asia/Kolkata",
"لندن|London|بريطانيا|United Kingdom|51.5074|-0.1278|Europe/London","باريس|Paris|فرنسا|France|48.8566|2.3522|Europe/Paris","برلين|Berlin|ألمانيا|Germany|52.52|13.405|Europe/Berlin",
"مدريد|Madrid|إسبانيا|Spain|40.4168|-3.7038|Europe/Madrid","روما|Rome|إيطاليا|Italy|41.9028|12.4964|Europe/Rome","أمستردام|Amsterdam|هولندا|Netherlands|52.3676|4.9041|Europe/Amsterdam",
"موسكو|Moscow|روسيا|Russia|55.7558|37.6173|Europe/Moscow","نيويورك|New York|أمريكا|USA|40.7128|-74.006|America/New_York","واشنطن|Washington|أمريكا|USA|38.9072|-77.0369|America/New_York",
"شيكاغو|Chicago|أمريكا|USA|41.8781|-87.6298|America/Chicago","لوس أنجلوس|Los Angeles|أمريكا|USA|34.0522|-118.2437|America/Los_Angeles","تورنتو|Toronto|كندا|Canada|43.6532|-79.3832|America/Toronto",
"سيدني|Sydney|أستراليا|Australia|-33.8688|151.2093|Australia/Sydney","جوهانسبرج|Johannesburg|جنوب أفريقيا|South Africa|-26.2041|28.0473|Africa/Johannesburg","نيروبي|Nairobi|كينيا|Kenya|-1.2921|36.8219|Africa/Nairobi"};
  static class City{String ar,en,car,cen,tz;double lat,lng;}
  static List<City> all(){
    List<City> l=new ArrayList<>();
    for(String r:RAW){String[] p=r.split("\\|");City c=new City();c.ar=p[0];c.en=p[1];c.car=p[2];c.cen=p[3];c.lat=Double.parseDouble(p[4]);c.lng=Double.parseDouble(p[5]);c.tz=p[6];l.add(c);}
    return l;
  }
  static List<City> search(String q){
    q=q.trim().toLowerCase();List<City> out=new ArrayList<>();
    for(City c:all())if(q.isEmpty()||c.ar.contains(q)||c.en.toLowerCase().contains(q)||c.car.contains(q)||c.cen.toLowerCase().contains(q))out.add(c);
    return out;
  }
  static City nearest(double lat,double lng){
    City best=null;double bd=1e9;
    for(City c:all()){double d=Math.hypot(c.lat-lat,(c.lng-lng)*Math.cos(lat*Math.PI/180));if(d<bd){bd=d;best=c;}}
    return bd<0.8?best:null; // ~90 km
  }
}
