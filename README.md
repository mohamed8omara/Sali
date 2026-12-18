<div align="center">

<img src="docs/img/logo.png" width="128" alt="SALI logo">

# صَلِّ | SALI

**مواقيت الصلاة والأذان والقبلة على أندرويد: بلا إعلانات، بلا حساب، والحساب كله على جهازك**

*An Arabic-first Android prayer times, adhan and qibla app. No ads, no account, everything runs on the device.*

[![الإصدار](https://img.shields.io/github/v/release/mohamed8omara/Sali?label=%D8%A7%D9%84%D8%A5%D8%B5%D8%AF%D8%A7%D8%B1&color=1a6b4a)](https://github.com/mohamed8omara/Sali/releases/latest)
[![التنزيلات](https://img.shields.io/github/downloads/mohamed8omara/Sali/total?label=%D8%A7%D9%84%D8%AA%D9%86%D8%B2%D9%8A%D9%84%D8%A7%D8%AA&color=1a6b4a)](https://github.com/mohamed8omara/Sali/releases)
[![النجوم](https://img.shields.io/github/stars/mohamed8omara/Sali?style=flat&label=%D8%A7%D9%84%D9%86%D8%AC%D9%88%D9%85&color=e0b341)](https://github.com/mohamed8omara/Sali/stargazers)
[![الرخصة](https://img.shields.io/badge/%D8%A7%D9%84%D8%B1%D8%AE%D8%B5%D8%A9-MIT-blue)](LICENSE)
![Android](https://img.shields.io/badge/Android-7.0%2B-3ddc84)
[![الاختبارات](https://github.com/mohamed8omara/Sali/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/mohamed8omara/Sali/actions/workflows/tests.yml)

### [⬇️ تنزيل أحدث نسخة (APK) | Download the latest APK](https://github.com/mohamed8omara/Sali/releases/latest)

<sub>نزّل ملف <code>SALI-*.apk</code> من قسم Assets، ثم فعّل «التثبيت من مصادر غير معروفة» وثبّته. Download the <code>SALI-*.apk</code> file under Assets, allow installs from unknown sources, and open it.</sub>

<br>

<img src="docs/img/home-dark.jpg" width="19%" alt="الرئيسية (ليلي)"> <img src="docs/img/home-light.jpg" width="19%" alt="الرئيسية (فاتح)"> <img src="docs/img/qibla.jpg" width="19%" alt="القبلة"> <img src="docs/img/adhan-sounds.jpg" width="19%" alt="أصوات الأذان"> <img src="docs/img/settings.jpg" width="19%" alt="الإعدادات">

[English below](#english) | [صفحة التطبيق](https://mohamed8omara.github.io/Sali/)

</div>

---

## المحتويات | Contents

- [نبذة](#نبذة)
- [الميزات](#الميزات)
- [بنية المشروع](#بنية-المشروع)
- [البناء](#البناء)
- [ما ليس في هذا المستودع](#ما-ليس-في-هذا-المستودع)
- [الحقوق والشكر](#الحقوق-والشكر)
- [الخصوصية](#الخصوصية)
- [سجل التغييرات](CHANGELOG.md) · [الإصدارات](https://github.com/mohamed8omara/Sali/releases)
- [English](#english)

---

## نبذة

- اسم الحزمة: `com.a2.sali`
- أندرويد 7.0 وأحدث (minSdk 24)، مُختبَر على targetSdk 34
- الواجهة عربية أو إنجليزية، والأرقام عربية أو غربية
- لا تسجيل دخول ولا تتبّع. التفاصيل في قسم «الخصوصية»
- مفتوح المصدر برخصة MIT

هذا المستودع هو المصدر الكامل للتطبيق: الكود والتصميم والنصوص والأصوات. المستثنى فقط ما لا يجوز نشره، موضّح في «ما ليس في هذا المستودع».

---

## الميزات

### ١. الشاشة الرئيسية
- مشهد مسجد مرسوم بالكود (لا صورة)، ويتغيّر مع وقت اليوم: فجر، نهار، غروب، ليل. ويمكن تثبيته على مشهد واحد أو إيقافه لخلفية سادة.
- بطاقة ذهبية للصلاة القادمة: اسمها، والعدّاد التنازلي بالثانية حتى الأذان.
- شريط مواقيت اليوم كاملًا، والصلاة القادمة معلّمة بشارة «التالية».
- التاريخ الميلادي والهجري، واسم المدينة الحالية.
- زر للوضع (فاتح/غامق/أسود عميق) من الشاشة نفسها، وصفّ للقبلة يعرض الزاوية بالدرجات.
- درجة الحرارة إن فُعّلت من الإعدادات.

### ٢. تبويب القبلة
- بوصلة حيّة تدور مع اتجاه الهاتف، وزاوية القبلة من الشمال بالدرجات.
- المسافة إلى الكعبة (يمكن إخفاؤها من الإعدادات).

### ٣. المواقيت (صفحة الإعدادات الأولى)
- تحديد الموقع تلقائيًا بالـGPS، أو اختيار مدينة من قائمة مدمجة (بحث بالعربية أو الإنجليزية)، أو إدخال خط العرض والطول يدويًا.
- طرق حساب متعددة (منها الهيئة المصرية العامة للمساحة، وأم القرى، ورابطة العالم الإسلامي، وغيرها) تُختار من قائمة.
- مذهب حنفي في حساب العصر (الافتراضي شافعي).
- التوقيت الصيفي: تلقائي حسب الهاتف، أو ±ساعة يدويًا.
- «ضبط أوقات الصلاة»: نافذة فيها زرّا − و+ لكل وقت من الأوقات الخمسة والشروق، لإزاحة دقائق ثم تطبيق. مفيدة لو المسجد المجاور يؤذّن بفارق دقائق.
- إزاحة التاريخ الهجري ±يومين لضبط فرق الرؤية.

### ٤. التنبيهات والأذان
- لكل صلاة على حدة: تشغيل/إيقاف تنبيهاتها، تنبيه وقت الأذان، تنبيه قبل الصلاة (٥/١٠/١٥/٣٠/٦٠ دقيقة أو مدة مخصصة)، تنبيه بعد الأذان بعدد دقائق، تنبيه أذكار بعد الصلاة بعدد دقائق، الاهتزاز، وضع صامت (إشعار فقط)، تكرار الأذان (مرة/مرتين/ثلاثًا)، وزر «تطبيق على كل الصلوات».
- نغمة التنبيه: ثلاث نغمات مدمجة أو نغمة إشعار الهاتف، ومستوى صوت مستقل.
- صوت التنبيه قبل الصلاة: نسخة «جديدة» أو «قديمة» لكل صلاة، مع معاينة ▶.
- الدعاء بعد الصلاة: بدون، أو دعاء قصير (١٩ ثانية)، أو طويل (دقيقة و١٠ ثوانٍ) بصوت الشيخ الشعراوي. يشتغل بدل نغمة التنبيه وقت تنبيه الأذكار، ومعاينة ▶ لكل اختيار.
- إيقاف الأذان بيلغي الدعاء: لو أوقفت الأذان من الإشعار أو من داخل التطبيق، دعاء ما بعد الصلاة لنفس الصلاة بيتلغي معاه، فمفيش دعاء بيكمل بعد ما توقف الأذان.
- صوت الأذان لكل صلاة: المؤذن الافتراضي (سعد الغامدي، وللفجر عبد الناصر حرك)، أو أي ملف صوتي من هاتفك، أو أحد الأصوات المنزَّلة. مع مستوى صوت ومعاينة وزر تطبيق على كل الصلوات.
- «أصوات أذان للتحميل»: صفحة داخل الإعدادات فيها ٢٣ صوتًا من موقع إسلام ويب (مؤذنون مصريون)، مقسومة إلى «أذان الفجر» (٤ أصوات) و«بقية الأصوات». كل صف فيه الاسم والمكان والحجم، وزر تحميل يصبح نسبة تقدّم ثم زر تشغيل بعد اكتمال التنزيل، وزر حذف. التنزيل يبدأ بضغطتك فقط، ويكمل من حيث توقّف، ولا يحتاج صلاحية تخزين، ويعمل بعدها بلا إنترنت. والصوت المختار يُعلَّم بعلامة ✓ على الصف.
- «تجربة تنبيه الآن» لتسمع الفجر بإعداداته الحالية فورًا.

### ٥. الصلاة على النبي ﷺ
- تذكير صوتي على فترات تختارها (٥/١٠/١٥/٣٠ دقيقة، أو ساعة، أو ساعتين، أو مدة مخصصة).
- ساعات هدوء: من وقت إلى وقت بلا تذكيرات.
- «عشوائي لكل تذكير» لتنويع الصوت.
- الصوت: تسعة أصوات، أو بدون صوت (إشعار فقط)، مع مستوى صوت واهتزاز ومعاينة وتجربة فورية.
- تذكير يوم الجمعة: صباحًا (سورة الكهف والصلاة على النبي ﷺ) وتذكير ثانٍ قبل المغرب بساعة، بوقت تختاره.

### ٦. المظهر والأرقام
- الوضع: تلقائي حسب النظام، فاتح، غامق، أسود عميق، فاتح دافئ، داكن دافئ.
- لون التمييز: أخضر، كحلي، تركواز، ذهبي، أزرق.
- حجم الخط: صغير، عادي، كبير، كبير جدًا.
- شكل عرض المواقيت: قائمة أو بطاقات.
- شكل الأرقام: تلقائي حسب اللغة، أو نظام ٢٤ ساعة.
- مظهر الشاشة الرئيسية: مشهد المسجد (تلقائي حسب الوقت أو مشهد ثابت أو إيقاف)، ولون بطاقة الصلاة القادمة من لوحة فيها ١٨ لونًا (بنسختين غامقة وفاتحة).

### ٧. الويدجت (ستة)
- ويدجت اليوم، والصغيرة، والمتوسطة، والكبيرة، وساعة رأسية ملوّنة.
- ويدجت زر الصلاة على النبي ﷺ بمقاس ١×١: زر مرسوم بالكود (قوس، وﷺ، ولون التمييز)، مقروء في الوضع الفاتح والداكن، وبضغطة واحدة يطلق نفس تذكير الصلاة على النبي ﷺ اللي في التطبيق، بلا عدّاد. ولو إشعارات التطبيق مقفولة، الضغط بيفتح التطبيق.
- لكل واحد: الخلفية (سوداء أو لون من اللوحة)، تدرّج ألوان النص، رقم اليوم (ميلادي أو هجري)، لون الخلفية، شفافية الخلفية، حجم الخط، استدارة الزوايا، نظام الساعة (حسب التطبيق/١٢/٢٤)، إظهار درجة الحرارة، إظهار ذكر يتغيّر كل ١٠/٣٠ دقيقة أو ساعة أو ثابت، إظهار سطر العدّاد، إظهار الشروق، وإظهار الشريط العلوي (المدينة والساعة).
- زر «إضافة هذه الويدجت للشاشة» يشرح الخطوات.

### ٨. الطقس والإشعار الدائم
- إشعار دائم من سطرين: التاريخ الهجري مع درجة الحرارة، ثم الصلاة القادمة ووقتها والعدّاد التنازلي بالثواني على نفس السطر (يمكن إيقافه، والأذان يعمل كالمعتاد).
- التاريخ الهجري من دار الإفتاء المصرية عبر واجهتها الرسمية (طلب واحد في اليوم)، ويُعرض كما تنشره تمامًا. بدون إنترنت يُحسب محليًا على الجهاز.
- تغيير التاريخ الهجري عند المغرب مفتاح في إعدادات المواقيت (مقفول افتراضيًا حتى يبقى التاريخ زي ما دار الإفتاء بتنشره).
- معاينة لكل ويدجت من الستة جوه الإعدادات، والعدّاد فيها شغال زي الشاشة الرئيسية، ومع كل معاينة زر «أضف إلى الشاشة الرئيسية».
- تحديثات من جيتهوب: التطبيق بيتحقق من آخر إصدار مرة في اليوم، ينزّل ملف الـAPK ويطلب منك التثبيت (بنفس مفتاح التوقيع، فبيركب فوق القديم).
- قبل ما يعرض «تثبيت» لملف نزّله، التطبيق بيتأكد إن الملف سليم: اسم الحزمة، ورقم الإصدار، ومفتاح التوقيع نفسه، وإنه اتحفظ فعلًا في مجلد التنزيلات. ولو أي حاجة منهم غلط، بيمسح الحالة وينزّل الملف تاني.
- عرض درجة الحرارة (من Open-Meteo) بوحدة مئوية أو فهرنهايت. يُرسل الموقع مقرّبًا لخانتين عشريتين فقط، دون أي بيانات أخرى.

### ٩. الهاتف والنسخ الاحتياطي والمزيد
- إعدادات الهاتف: صلاحية وضع عدم الإزعاج، ومدة الصامت وقت الصلاة، والسماح بالمكالمات أثناءه، وإعدادات الإشعارات، واستثناء التطبيق من توفير البطارية، وصلاحية المنبهات الدقيقة، وقائمة أذونات التطبيق.
- نسخة احتياطية للإعدادات إلى ملف JSON، واستعادتها، وإرجاع كل شيء للافتراضي.
- «حول التطبيق» (الإصدار والحقوق) و«سياسة الخصوصية».
- صفحة «الإشعارات»: كل قنوات الإشعارات اللي التطبيق بيستخدمها، لكل واحدة مفتاح وسطر بيشرح وظيفتها. المفتاح بيغيّر القناة نفسها في أندرويد، فلو قفلتها من إعدادات الموبايل هتلاقيها مقفولة هنا، والضغط على السطر بيفتح إعدادات النظام بتاعة القناة.

### ١٠. كيف يشتغل الصوت والإشعارات
- المواقيت تُحسب محليًا، والتنبيهات تُجدول بمنبهات دقيقة (`AlarmManager`)، وتُعاد جدولتها بعد إعادة تشغيل الهاتف.
- عند موعد التنبيه يبدأ `AlertService` كخدمة أمامية من نوع `mediaPlayback`، فيعمل الأذان والشاشة مقفولة، مع قفل استيقاظ وتركيز صوتي على مسار المنبه.
- الإشعار فيه زر «إيقاف»، وأذان يعمل لا يقطعه تنبيه آخر.
- لو مُنع تشغيل الخدمة (مثلًا سُحبت صلاحية المنبهات الدقيقة)، يُنشر إشعار احتياطي بدل الصمت التام.
- وضع الصامت وقت الصلاة يستخدم صلاحية عدم الإزعاج.

### ١١. تنظيم الإعدادات
- صفحة الإعدادات الرئيسية مقسومة إلى ثلاث مجموعات واضحة: «إعدادات» (المواقيت، التنبيهات والأذان، الصلاة على النبي ﷺ، الطقس والإشعار)، و«الشكل» (المظهر والأرقام، الويدجت)، و«التطبيق» (الهاتف والنسخ الاحتياطي والمزيد).
- كارت «ما الجديد» في أول الصفحة بيعرض تغييرات الإصدار الحالي، وبيفتح رسالة فيها نفس السطور.

---

## بنية المشروع

كل الكود في `app/src/main/java/com/a2/sali/`:

| الملف | وظيفته |
| --- | --- |
| `MainActivity` | الشاشة الواحدة والتبويبات الثلاثة، وطلب الأذونات أول تشغيل |
| `HomeView` | الشاشة الرئيسية: المشهد، البطاقة، شريط المواقيت، القبلة |
| `QiblaView` | البوصلة وزاوية القبلة والمسافة |
| `SettingsView` | كل صفحات الإعدادات (٧ صفحات + صفحتا الأذان والصلاة الفرعيتان) |
| `Engine` | حساب المواقيت (خوارزمية فلكية) والتاريخ الهجري والتنسيق |
| `Scheduler` | جدولة التنبيهات وإعادة بنائها |
| `AlarmReceiver` | استقبال المنبه وتوزيع التنبيهات |
| `AlertService` | تشغيل الصوت والإشعار (خدمة أمامية) |
| `SystemReceiver` | إعادة الجدولة بعد الإقلاع وتغيّر الوقت/المنطقة |
| `Snd` | اختيار مصدر الصوت وتشغيله |
| `AdhanDL` | كتالوج أصوات إسلام ويب وتنزيلها والتحقق منها |
| `Salawat` | تذكيرات الصلاة على النبي ﷺ وساعات الهدوء |
| `Dnd` | وضع عدم الإزعاج وقت الصلاة |
| `Ongoing` | الإشعار الدائم |
| `Weather` | جلب الحرارة من Open-Meteo |
| `HijriApi` | التاريخ الهجري الرسمي من دار الإفتاء وتخزينه |
| `WidgetPrev` | معاينة الويدجت الستة داخل الإعدادات |
| `Updater` / `ApkProvider` | تحديث التطبيق من إصدارات جيتهوب وتسليم الملف للمثبّت |
| `Widget*` / `WidgetArt` / `W` | الويدجت الستة ورسمها |
| `U` | الثيمات والألوان والخطوط ومساعدات الواجهة |
| `Icons` | كل الأيقونات مرسومة بالكود (بلا ملفات صور) |
| `Palette` | لوحة الـ١٨ لونًا بنسختيها |
| `Scene` | مشهد المسجد بأطواره الأربعة |
| `Cities` | قائمة المدن المدمجة |
| `Prefs` | تخزين الإعدادات والنسخ الاحتياطي |

الاختبارات في `app/src/test/java/com/a2/sali/` (١٨٢ اختبارًا: حساب المواقيت، الجدولة، التنزيل، الأذونات، واختبارات رسم للشاشات بـRobolectric).

---

## البناء

المتطلبات: JDK 17، Gradle 8.7، Android SDK platform 34 و build-tools 34.0.0.

```bash
# ١. أخبر Gradle مكان الـSDK
echo "sdk.dir=/path/to/Android/sdk" > local.properties

# ٢. نسخة تجريبية
gradle assembleDebug

# ٣. نسخة الإصدار (بدون مفتاح توقيع تكون غير موقّعة)
gradle assembleRelease

# ٤. الاختبارات
gradle testReleaseUnitTest
```

النسخة الموقّعة تحتاج مفتاحك الخاص: ضع `sali.jks` في جذر المشروع، وأنشئ `keystore.properties` فيه:
```
storePassword=...
keyAlias=...
keyPassword=...
```
وإذا غاب الملفان يبقى البناء ممكنًا، وتخرج نسخة الإصدار غير موقّعة.

---

## ما ليس في هذا المستودع

المستثنى الوحيد هو ما لا يجوز نشره:

1. **مفتاح التوقيع** (`sali.jks`) و`keystore.properties`: لا يُنشر أي مفتاح توقيع ولا كلمات مروره. بدونهما يبقى البناء ممكنًا لكن نسخة الإصدار تكون غير موقّعة.
2. **`local.properties`**: مسار Android SDK على جهاز المطوّر، ينشئه Android Studio تلقائيًا.
3. **ملاحظات التطوير المحلية**: ملفات عمل داخلية ليست جزءًا من التطبيق.

كل الملفات الصوتية التي يشحنها التطبيق موجودة في المستودع: تسجيلا الأذان، دعاء ما بعد الصلاة، أصوات التنبيه قبل الصلاة، وأصوات الصلاة على النبي ﷺ. حقوق التسجيلات لأصحابها كما هو مذكور في «الحقوق والشكر».

---

## الحقوق والشكر

- **أصوات الأذان القابلة للتنزيل**: من موقع [إسلام ويب](https://audio.islamweb.net/)، وتُنزَّل من خوادمهم وقت طلب المستخدم، والذكر داخل التطبيق: «الأصوات من موقع إسلام ويب». حقوق التسجيلات لأصحابها.
- **أصوات الصلاة على النبي ﷺ وأيقونتها**: من مشروع [ShafeeZekr](https://github.com/islamalorabi/ShafeeZekr) للمطوّر Islam AlorabI، برخصة MIT.
- **الخط**: 18 Khebrat Musamim، مضمّن في `app/src/main/assets/fonts/`.
- **الفكرة والتصميم**: محمد عماره.
- **الرخصة**: MIT، انظر ملف `LICENSE`.
- **التطبيق**: بُني بالكامل بواسطة Instinct (مساعد ذكاء اصطناعي)، من التصميم إلى الكود.

---

## الخصوصية

- لا حساب ولا تسجيل ولا إعلانات ولا أدوات تحليل.
- الموقع يُستخدم على الجهاز لحساب المواقيت والقبلة فقط، ولا يُخزَّن خارجه.
- عند تفعيل درجة الحرارة تُرسل إحداثيات مقرّبة لخانتين عشريتين إلى Open-Meteo فقط.
- لجلب التاريخ الهجري الرسمي يُطلب من `mobileapinlineservices.dar-alifta.org` مرة واحدة في اليوم، دون إرسال أي بيانات عنك ولا موقعك.
- للتحقق من التحديثات يُقرأ ملف آخر إصدار من `api.github.com` مرة واحدة في اليوم، دون أي بيانات عنك.
- عند تنزيل صوت أذان يُطلب الملف من `audio.islamweb.net` فقط.
- لا يجمع المطوّر أي بيانات ولا يستقبلها.

---

<a id="english"></a>

# SALI | صَلِّ (English)

An Arabic-first Android prayer-times and qibla app: no ads, no account, and every calculation runs on the device.

- Package: `com.a2.sali`
- Android 7.0+ (minSdk 24), built against targetSdk 34
- Arabic or English UI, Arabic-Indic or Western numerals
- No sign-in and no tracking. See Privacy below.

This repository is the complete source of the app: code, design and copy. A few files are deliberately left out and listed under "What is not in this repository", with where to put them.

## Features

### 1. Home screen
- A mosque scene drawn in code (not an image) that follows the time of day: dawn, day, sunset, night. It can be pinned to one scene or turned off for a plain background.
- A gold card for the next prayer: its name and a live countdown to the adhan.
- The full day's times in a strip, with the next prayer marked "Next".
- Gregorian and Hijri dates, and the current city.
- A theme button on the home screen itself, and a qibla row showing the bearing in degrees.
- Temperature when enabled in settings.

### 2. Qibla tab
- A live compass that turns with the phone, and the qibla bearing from north in degrees.
- Distance to the Kaaba (can be hidden).

### 3. Prayer times page
- Automatic location by GPS, a built-in searchable city list (Arabic or English), or manual latitude/longitude.
- Several calculation methods (Egyptian General Authority of Survey, Umm al-Qura, Muslim World League and others) from a list.
- Hanafi Asr option (Shafi is the default).
- Daylight saving: automatic from the phone, or a manual ±1 hour.
- "Adjust prayer times": a sheet with − and + for each of the five prayers and sunrise, applied together. Useful when the local mosque adds a few minutes.
- Hijri date offset of ±2 days.

### 4. Alerts and adhan
- Per prayer: enable its alerts, alert at adhan time, alert before prayer (5/10/15/30/60 minutes or a custom number), alert after the adhan by N minutes, post-prayer dhikr alert by N minutes, vibration, silent mode (notification only), repeat the adhan (once, twice, three times), and apply-to-all-prayers.
- Alert tone: three built-in tones or the phone's notification tone, with its own volume.
- Before-prayer sound: a "new" or "old" version per prayer, with a preview button.
- Post-prayer du'a: off, short (19 seconds) or long (1:10) recited by Sheikh Al-Sha'rawi. It plays instead of the alert tone when the post-prayer dhikr alert fires, with a preview for each choice.
- Stopping the adhan cancels the du'a: if you stop the adhan from the notification or inside the app, that prayer's post-prayer du'a is cancelled with it, so no du'a starts after you stopped the adhan.
- Adhan sound per prayer: the default reciters (Saad Al-Ghamdi, and Abdelnaser Harak for Fajr), any audio file from the phone, or a downloaded sound, each with volume, preview and apply-to-all.
- "Adhan sounds to download": a page inside Settings with 23 recordings from Islamweb (Egyptian muezzins), split into "Fajr adhans" (4) and "Other sounds". Each row shows name, place and size, a download button that becomes a progress figure and then a play button, and a delete button. Downloads start only on a tap, resume where they stopped, need no storage permission, and work offline afterwards. The chosen sound is marked with a check.
- "Test an alert now" plays Fajr with its current settings.

### 5. Salawat on the Prophet ﷺ
- A gentle audio reminder at an interval you choose (5/10/15/30 minutes, an hour, two hours, or a custom interval).
- Quiet hours: a from–to window with no reminders.
- "Random for each reminder" to vary the sound.
- Sound: nine recordings, or silent (notification only), with volume, vibration, preview and a test button.
- Friday reminders: morning (Surah Al-Kahf and salawat) and a second one an hour before Maghrib, at a time you pick.

### 6. Appearance and numerals
- Theme: automatic from the system, light, dark, deep black (AMOLED), warm light, or warm dark.
- Accent colour: green, navy, turquoise, gold, blue.
- Font size: small, normal, large, extra large.
- Times layout: list or cards.
- Numerals: automatic by language, or a 24-hour clock.
- Home appearance: the mosque scene (automatic by time, a fixed scene, or off) and the next-prayer card colour from an 18-colour palette with dark and light variants.

### 7. Widgets (six)
- Day, small, medium, large, and a coloured vertical clock.
- A 1×1 salawat button widget: drawn in code (an arch, ﷺ and the accent colour), legible in light and dark, and one tap fires the same salawat reminder the app uses, with no counter. If app notifications are blocked, a tap opens the app instead.
- For each: background (black or a palette colour), text gradient, day number (Gregorian or Hijri), background colour and opacity, font size, corner radius, clock system, show temperature, show a dhikr that rotates every 10/30 minutes, an hour, or stays fixed, show the countdown line, show sunrise, and show the top bar (city and clock).
- An "add this widget to the screen" button explains the steps.

### 8. Weather and the ongoing notification
- A two-line persistent notification: the Hijri date with the temperature, then the next prayer, its time and a live countdown on the same line (it can be turned off; the adhan still works).
- The Hijri date comes from Egypt's Dar al-Ifta official API (one request a day) and is shown exactly as they publish it. Without internet it is calculated on the device.
- Changing the Hijri date at Maghrib is a switch in the times settings (off by default, so the date stays exactly as Dar al-Ifta publishes it).
- A preview of all six widgets inside Settings, with the countdown running just like on the home screen, and an "Add to home screen" button under each one.
- Updates from GitHub: the app checks the latest release once a day, downloads the APK and asks you to install it (same signing key, so it installs over the old one).
- Before offering "Install" for a downloaded file, the app checks it: the package name, the version code, the same signing certificate, and that the copy in Downloads was really written. If any check fails it clears the state and downloads once more.
- Temperature from Open-Meteo in Celsius or Fahrenheit. Only the location rounded to two decimals is sent, with nothing else.

### 9. Phone, backup and more
- Phone settings: do-not-disturb access, how long silent mode lasts during prayer, whether calls are allowed during it, notification settings, battery-optimisation exemption, exact-alarm access, and the app's permission list.
- Back the settings up to a JSON file, restore them, or reset everything to defaults.
- About (version and credits) and the privacy policy.
- A Notifications page listing every notification channel the app uses, each with a switch and one line saying what it does. The switch changes the real Android channel, so a channel turned off in the phone's settings shows as off here, and tapping a row opens that channel's system page.

### 10. How audio and notifications work
- Times are calculated on the device and alerts are scheduled with exact alarms, and rescheduled after a reboot.
- At alert time `AlertService` starts as a foreground service of type `mediaPlayback`, so the adhan plays with the screen off, holding a wake lock and audio focus on the alarm stream.
- The notification has a Stop button, and an adhan that is playing is never cut by another alert.
- If the service cannot start (for example exact-alarm access was revoked), a fallback notification is posted instead of silence.
- Silent mode during prayer uses do-not-disturb access.

### 11. Settings layout
- The settings root is split into three clear groups: Settings (times, alerts and adhan, salawat, weather and notification), Look (appearance and numerals, widgets) and The app (phone, backup and about).
- A "What's new" card at the top of the page lists the current version's changes and opens them as a dialog.

## Project layout

All code is in `app/src/main/java/com/a2/sali/`; the table in the Arabic section above lists what each class does. Tests are in `app/src/test/java/com/a2/sali/` (182 tests: prayer-time maths, scheduling, downloads, permissions, and Robolectric screen renders).

## Building

Needs JDK 17, Gradle 8.7, Android SDK platform 34 and build-tools 34.0.0.

```bash
echo "sdk.dir=/path/to/Android/sdk" > local.properties
gradle assembleDebug        # debug build
gradle assembleRelease      # release build (unsigned without your key)
gradle testReleaseUnitTest  # the test suite
```

A signed release needs your own key: put `sali.jks` in the project root and a `keystore.properties` with `storePassword`, `keyAlias` and `keyPassword`. Without both files the build still works and the release comes out unsigned.

## What is not in this repository

The only things left out are the ones that must not be published:

1. **The signing key** (`sali.jks`) and `keystore.properties`: signing keys and their passwords are never published. The build works without them; the release is unsigned.
2. **`local.properties`**: the Android SDK path on the developer's machine, created by Android Studio.
3. **Local development notes**: internal working files, not part of the app.

Every sound the app ships is in the repository: the two adhan recordings, the post-prayer du'a, the pre-prayer alert sounds and the salawat sounds. The recordings belong to their owners, as listed under Credits.

## Credits

- **Downloadable adhan sounds**: from [Islamweb](https://audio.islamweb.net/), fetched from their servers when the user asks, credited in the app as "الأصوات من موقع إسلام ويب". The recordings belong to their owners.
- **Salawat sounds and icon**: from the [ShafeeZekr](https://github.com/islamalorabi/ShafeeZekr) project by Islam AlorabI, MIT licence.
- **Font**: 18 Khebrat Musamim, included in `app/src/main/assets/fonts/`.
- **Idea and design**: Mohamed Omara.
- **Licence**: MIT, see the `LICENSE` file.
- **App**: built entirely by Instinct (an AI assistant), from design to code.

## Privacy

- No account, no sign-up, no ads, no analytics.
- Location is used on the device to compute times and the qibla, and is not stored elsewhere.
- With temperature enabled, coordinates rounded to two decimals are sent to Open-Meteo only.
- The official Hijri date is fetched from `mobileapinlineservices.dar-alifta.org` once a day, sending no location and no data about you.
- To check for updates the latest release is read from `api.github.com` once a day, sending no data about you.
- Downloading an adhan sound requests the file from `audio.islamweb.net` only.
- The developer collects no data.
