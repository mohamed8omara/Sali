package com.a2.sali;
/** The short line shown under «حان الآن وقت صلاة …» in the prayer alert notification.
 *
 *  Every line is the published wording, checked against the source before it shipped. The reference is on
 *  the same line as the text. Index follows Engine's prayer order: 0 Fajr, 1 Sunrise, 2 Dhuhr, 3 Asr,
 *  4 Maghrib, 5 Isha. Sunrise has no alert, so its slot stays empty.
 *
 *  Two rules for anything added here: it is a complete sentence from the source, never a cut-down half of
 *  one, and it has to fit a notification line without pushing the prayer line off the screen.
 *
 *  1.11.3: the line follows the app language. The English column carries the published translation of the
 *  same wording, so an English interface never shows an Arabic sentence in the alert. */
public class Hadith{
  static final String[] AR={
    // صحيح مسلم 657ب (رواية «من صلى صلاة الصبح فهو في ذمة الله»)، بلا لفظ «في جماعة»؛ 657أ بدون «صلاة»
    "مَن صلَّى صلاةَ الصُّبحِ فهو في ذِمَّةِ الله",
    "",
    // سورة النساء 103
    "إنَّ الصلاةَ كانت على المؤمنين كتابًا موقوتًا",
    // صحيح البخاري 574، وصحيح مسلم 635
    "مَن صلَّى البَردَينِ دخلَ الجنَّة",
    // سنن أبي داود 418، حسَّنه الألباني. النص كامل إلى «تشتبك النجوم»، وبلا لفظ الشك «أو قال على الفطرة»
    "لا تزالُ أمَّتي بخيرٍ ما لم يؤخِّروا المغربَ إلى أن تَشتبِكَ النجوم",
    // صحيح مسلم 656. نصف الليل جملة تامة، ولا تُلحق بها جملة الفجر
    "مَن صلَّى العِشاءَ في جماعةٍ فكأنَّما قامَ نِصفَ الليل"
  };
  static final String[] EN={
    // Sahih Muslim 657b
    "Whoever prays the dawn prayer is under Allah's protection.",
    "",
    // An-Nisa 103
    "Indeed, prayer has been decreed upon the believers at specified times.",
    // Bukhari 574, Muslim 635
    "Whoever prays the two cool prayers will enter Paradise.",
    // Abu Dawud 418, hasan per Albani
    "My nation will remain in good as long as they do not delay Maghrib until the stars appear.",
    // Muslim 656
    "Whoever prays Isha in congregation is as if he stood half the night in prayer."
  };
  /** The line for a prayer in the app language, or "" when that prayer has none. */
  static String line(android.content.Context c,int idx){
    String[] a=Prefs.ar(c)?AR:EN;
    return idx>=0&&idx<a.length?a[idx]:"";
  }
}
