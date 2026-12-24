package com.a2.sali;
import android.content.Context;
import java.util.Calendar;

/** The «آية اليوم» card: a short Qur'anic verse about prayer, one for each day of the year. */
public class Ayah {
  static final String[] AR={
    "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
    "وَأَقِمِ الصَّلَاةَ لِذِكْرِي",
    "حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَى",
    "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
    "قَدْ أَفْلَحَ الْمُؤْمِنُونَ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ",
    "وَأَقِمِ الصَّلَاةَ إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ",
    "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي",
    "وَأْمُرْ أَهْلَكَ بِالصَّلَاةِ وَاصْطَبِرْ عَلَيْهَا",
    "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
    "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
    "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا",
    "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ"};
  static final String[] EN={
    "Prayer is a duty on the believers at appointed times",
    "And establish prayer for My remembrance",
    "Guard the prayers, and the middle prayer",
    "And seek help through patience and prayer",
    "Successful are the believers, who are humble in their prayers",
    "And establish prayer; prayer restrains from shameful and wrong deeds",
    "My Lord, make me an establisher of prayer, and from my descendants",
    "And enjoin prayer on your family, and be constant in it",
    "So remember Me, and I will remember you; and be thankful to Me",
    "Indeed, Allah is with the patient",
    "And whoever is mindful of Allah, He will make a way out for him",
    "Surely in the remembrance of Allah hearts find rest"};
  static final String[] AR_REF={"النساء ١٠٣","طه ١٤","البقرة ٢٣٨","البقرة ٤٥","المؤمنون ١-٢","العنكبوت ٤٥","إبراهيم ٤٠","طه ١٣٢","البقرة ١٥٢","البقرة ١٥٣","الطلاق ٢","الرعد ٢٨"};
  static final String[] EN_REF={"An-Nisa 103","Ta-Ha 14","Al-Baqarah 238","Al-Baqarah 45","Al-Mu'minun 1-2","Al-Ankabut 45","Ibrahim 40","Ta-Ha 132","Al-Baqarah 152","Al-Baqarah 153","At-Talaq 2","Ar-Ra'd 28"};
  static int today(){
    Calendar cal=Calendar.getInstance();
    return cal.get(Calendar.DAY_OF_YEAR)%AR.length;
  }
  static String text(Context c){
    int i=today();
    return Prefs.ar(c)?"«"+AR[i]+"»":EN[i];
  }
  static String ref(Context c){
    int i=today();
    return Prefs.ar(c)?"سورة "+AR_REF[i]:"Surah "+EN_REF[i];
  }
}
