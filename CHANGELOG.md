# Changelog

Notable changes to صَلِّ | SALI. Newest first.

The version scheme: each field counts 0 to 9, then rolls over and adds one to the field before it (1.9.9 → 2.0.0). The `versionCode` goes up by one on every build. Arabic release notes are published with each release on the [releases page](https://github.com/mohamed8omara/Sali/releases).

## 2.3.2 — 2027-01-01

- كارت الطقس بقى يقول المكان: «صافي في طنطا» بدل كلمة «صافي» لوحدها.
- المكان بيتغيّر لوحده مع إعداد المدينة، زي الهيدر بالظبط، ومش نص ثابت.
- في الإنجليزية: «Clear in Tanta».
- اختبارات جديدة: الجملة بتحمل المدينة، وبتتغيّر لما المدينة تتغيّر، ومابتظهرش لو مفيش قراءة طقس.
- اتراجع أسفل الشاشة بصريًا على أطول وأقصر مقاس: الكارت كامل وبعيد عن شريط التنقل.

## 2.3.1 — 2026-12-31

- العدّاد بقى بيتبدّل فورًا من غير أي انزلاق: الرقم الجديد هو اللي على الشاشة من أول لحظة.
- الرقم اللي بيتغيّر بيعمل fade ناعم ٨٥ مللي بس، من غير نطة ولا ارتداد.
- الأرقام في خانات بعرض ثابت، فمفيش أي اهتزاز أفقي لما ٩ يتحول ٠.
- الـroll الطويل (٢٢٠ مللي) بقى متاح للحاجات اللي بتتغيّر نادر بس، زي الأرقام الثابتة، ومش مستخدم في العدّاد.
- اختبار جديد: قيمة العدّاد على الشاشة بتتحدّث فورًا لما الثانية تتغيّر.

## 2.3.0 — 2026-12-31

- العدّاد بقى بيتحسب من إجمالي الثواني مرة واحدة، فلو الثواني وصلت صفر تنقص الدقيقة، ولو الدقايق وصلت صفر تنقص الساعة. قبل كده كان ٧:٠٠:٠٠ بيقلب ٧:٠٠:٥٩.
- كل رقم بقى في خانه بعرض ثابت، فالرقم ما بيزحلقش الشكل لما ٩ يتحول ٠.
- ثانية العدّاد بتتحرك ١١٠ مللي في الهدوء، والدقايق والساعات ٢٢٠ مللي، من غير نطة زيادة.
- الرقم اللي بيتحرك بيتقص جوه خانته، فمش بيطلع فوق الرقم اللي جنبه.
- اختبارات جديدة: الثانية صفر تنقص الدقيقة، والدقيقة صفر تنقص الساعة، وطلوع الأرقام العربية.

## 2.2.9 — 2026-12-31

- The three tiles put the coming prayer in the middle, with the event before it on one side and the one after it on the other: الشروق، الظهر، العصر. The window slides on its own as the day moves.
- The app has its own motion now: two curves, one for something arriving and one with a slight spring for a press. Pages rise into place, the prayer rows follow each other, the tiles arrive in sequence, and the nav buttons give under the finger.
- The countdown rolls: a digit that changes leaves upward while the new one arrives from below, in 220ms, instead of snapping.
- The bottom bar is glass: the card colour, mostly see-through, with the gold hairline kept.
- The coming prayer's tile takes the gold surface, so the eye lands on it first.

## 2.2.8 — 2026-12-26

- The sound and vibration buttons show their state: off draws a bar through the icon and drops the whole button back, on keeps it in the gold.
- The switch has one look on every row, the gold row included. It used to turn dark there and read as off.
- The tick beside a passed prayer's time is gone.
- The sunrise row reads as unavailable rather than incomplete: dimmed, with «مش صلاة — بلا أذان».
- A stored location fix older than ten minutes is no longer trusted, GPS is asked for first, and every allowed provider is asked for a fresh fix. An old network fix is what put the western desert's coordinates on his screen instead of Tanta.

## 2.2.7 — 2026-12-26

- The three tiles under the card are three consecutive events of the day, never a jump over one: at nine in the morning they read fajr, sunrise, dhuhr, with dhuhr the one coming.
- The highlighted row no longer breaks: the name and the time stay on one line, and the extra «القادمة» chip is gone because the gold row already says which prayer is next.
- The alert controls are two symbols instead of words: a speaker and a vibrating phone. Lit when on, dim when off, each one its own switch.
- The sunrise plate under the list is gone; the ayah takes the full width.
- The line «حان وقت الصلاة القادمة» above the list is gone.
- The refresh button in the header is the location button and nothing else: it asks for a fresh fix, and does not force the weather or the Hijri date to reload.
- The card, the tiles, the countdown and the date all read the device clock and the device timezone now. A stored city zone could make the card disagree with the phone by an hour.
- A place with no city nearby says «موقعك الحالي» instead of a raw pair of coordinates.
- Arabic counts drop the numeral on one and two: «باقي ٤ ساعات ودقيقتين».

## 2.2.6 — 2026-12-25

- The home card lost the dial completely: the coming prayer's name sits with its `hh:mm:ss` countdown beside it, and the span is spelled out under it («باقي ٤٠ دقيقة»).
- Three tiles under the card: the prayer that just passed, sunrise, and the prayer after next. Each one is a length of time in words («قبل ٤٤ د», «بعد ١١ س ٣١ د»), never a clock reading, so it cannot be confused with the times in the list.
- The card, the tiles and the prayer rows all read one clock now. They used to take the wall clock directly, which let the card disagree with the rows.
- The countdown line counts in Arabic: دقيقة، دقيقتين، دقائق، ساعة، ساعتين، ساعات.
- Every prayer row carries its own alert: a switch for on and off, and a chip for the kind (sound + vibrate, sound only, vibrate only).
- A refresh button in the header: the clock, the date, the weather and the location in one tap.
- The English subtitles under the prayer names are gone from the home list and from the card layout.
- Sunrise has its own row between fajr and dhuhr, in the order فجر شروق ظهر عصر مغرب عشاء. It is not a prayer, so it carries a «بلا أذان» note instead of the two alert controls.
- The prayer block is shorter: tighter rows, smaller badges and smaller times, still readable.
- One button family across the home screen: the alert chips, the sunrise note, the three tiles, the location chip and the header buttons share one corner radius, one height, one padding, one type size and the same two states (quiet, or gold for on).
- The alert chip carries the state as a symbol: a speaker with two waves for adhan and vibration, a speaker for adhan alone, a phone with vibration marks for vibration alone, and a crossed speaker when it is off. The same symbol appears on the card layout.

## 2.2.5 — 2026-12-24

- The countdown is set in the app's own face again, the one the date above it uses, so the dial and the date read as one family. Its Arabic zero is drawn as a round dot, because that face draws a diamond.
- On a light page the card is lighter and cleaner: lifted most of the way to white, with only a trace of the hour's tone in it instead of the grey-green wash.
- The dial's track is the gold of the theme in both modes, so the ring reads as a ring instead of a grey circle on a light card.
- The «ساعة دقيقة ثانية» caption under the countdown is a size larger and takes the text colour, so it reads in both themes.
- The outlined pill on the card («تنبيهي») takes the deeper gold on a light page, so its label reads.
- 244 tests.

## 2.2.4 — 2026-12-24

- The next-prayer card takes the hour too. Its palette colours are blended with the scene's own tone, so the card itself reads differently at dawn, noon, sunset and night instead of staying the same green all day.
- On a light page the card is lifted toward white first: it is a light surface in its palette's family now, with dark text on it, instead of a dark green card on a cream page. With no tone chosen of its own it follows the theme; a tone he picked is still respected.
- The gold that sits on the page is deeper in the light theme, so «السلام عليكم ورحمة الله» and the tag under the wordmark read clearly on a light background. The cards keep the bright gold on their own surface.
- The countdown is written in the same numerals as the date beside it: Arabic-Indic in Arabic, Western in English, following the numerals setting. The hours lose their leading zero (٩:٢٤:٠٧), and the dial's digits come from the system face because the app font draws Arabic-Indic as display shapes.
- The dial's inner wash is white on a light card, so the digits keep their contrast there.
- 244 tests, including the page gold in the 24-hour contrast walk.

## 2.2.3 — 2026-12-24

- The page follows the hour. The sky's own tone, taken from the mosque scene, is blended into the page, the cards, the hairlines, the dialogs and the gold: dawn leans rose, noon leans cool, sunset leans warm, night settles back to the deep green. The shift is continuous through the day, never a switch at dawn or sunset, and the home screen refreshes it in place a few times an hour without being rebuilt.
- Only the surfaces move. The text, the sub-text and the accent stay where they are, so every screen keeps its contrast at every hour: a test walks all 24 hours in both themes and holds the text above 4.5:1 on the page and on the card.
- The prayer alert shows the time once. The notification carried the prayer time in its title and the system's own posting stamp beside it; the stamp is gone, so the time reads once. The same for the adhan's du'a notification and the receiver's fallback.
- 244 tests.

## 2.2.2 — 2026-12-24

- Text audit corrections. An-Nisa 103 now carries the shadda in «كِتَابًا مَّوْقُوتًا», and Al-Ankabut 45 keeps the dagger alef in «تَنْهَىٰ», both as the mushaf prints them. The other ten verses on the «آية اليوم» card were checked character by character and are unchanged.
- The home card's pill reads «متبقٍّ على الأذان».
- The Fajr alert's hadith line is the wording of Sahih Muslim 657b (the code comment said 657; the text itself already matched 657b and is unchanged).
- The English adhan alert reads «It is time for prayer» instead of repeating the prayer name the title already shows. Arabic keeps its own sentence.
- The widget settings section is «تخصيص الويدجت», without a count the app does not have.
- Nothing else touched: no other verse, no other hadith, no layout, no behaviour.
- 226 tests.

## 2.2.1 — 2026-12-24

- «تطبيق هذه الإعدادات على كل الصلوات» now copies only what is actually set on that prayer. Every key he never touched stays unset on the others, so they keep their own defaults: volume 80, the default adhan, the «جديد» pre-alert sound, no silent mode. Before this, applying from a prayer he had not customised wrote a blank sound, volume 0 and repetition 0 to the rest.
- Update download: a file that fails the check after it lands (truncated, or signed with another key) is deleted and reported as a failed download. It used to be recorded and handed to the installer anyway.
- Backup and restore: the exported file keeps each value's real type, so a stored timestamp no longer breaks the restore. An older backup that saved a number as text still restores instead of failing whole.
- Widget: with sunrise hidden, the live countdown now counts to the next prayer, the same one the artwork shows, instead of counting to sunrise under a label that named the prayer after it.
- The «رملي» theme answers as a light theme when the app asks, so it gets the light drawing decisions it was missing.
- The date line on the home screen takes a normal line height; it was being given a dp value where a multiplier belongs.
- The Hijri date's Maghrib rule reads as off by default everywhere, matching the migration and the switch in Settings; a read before the first refresh used to turn it on by itself.
- Adhan download: a leftover partial file that the server refuses with 416 is discarded and fetched once from the start, instead of failing on every retry.
- The launch window is the app's own dark page colour instead of pure black.
- 222 tests.

## 2.2.0 — 2026-12-21

- New app icon: the crescent, «صَلِّ», SALI and the mosque in the gold arch on the green gradient, in every density from mdpi to xxxhdpi, plus the round icon and both adaptive layers. The README logo uses the same artwork.
- Nothing else changed: the same screens, times, alerts, widgets and settings. The notification small icon and the widget artwork are untouched, because they are separate files drawn for those surfaces.
- The adaptive icon no longer carries a monochrome layer: the layers are the artwork itself now, so a themed monochrome tint would have flattened it.

## 2.1.9 — 2026-12-21

- The version numbering is corrected to the rule it was meant to follow: each field counts 0 to 9, then rolls over and adds one to the field before it. The app had been counting the patch past 9 and sat at 1.12.2. Counting from 1.9.9 with the rule applied, the releases published since then land on 2.1.9, and the rule holds from here.
- Review fix: a prayer index that arrives from a stale alarm, or from a backup written by another build, used to reach an array unchecked and throw inside a broadcast receiver, which is a crash with no message. Every prayer index is clamped now, so an unknown index opens the nearest prayer instead of killing the alert.
- Review fix: a widget preference restored from a backup as something other than a number used to throw while the widget was being drawn. It falls back to the default now.
- Everything else is the 1.12.2 app: the same screens, alerts, widgets and settings.

## 1.12.2 — 2026-12-20

- The update download is a card now. Instead of a wide strip along the bottom of the screen, a rounded card sits in the middle: the download icon, «تحديث صَلِّ» with the new version number, a ring that fills as the file arrives, the percentage written inside it, and a line under the ring that says what is happening. The ring closes and the line turns gold at 100%, then the installer opens as before.
- The behaviour is the same: the card appears when the download starts, the percentage runs to 100, and the APK is verified and installed at the end. A failed download says so and keeps the retry message.
- 211 tests.

## 1.12.1 — 2026-12-20

- The end of the home page now clears the tab bar: the page keeps room under its last card, so with the page scrolled to its end the last prayer (Maghrib in the list, Isha in the cards) sits complete above the bar.
- In the list, the «القادمة» chip no longer crowds the prayer time: the time has its own width and the chip keeps a gap from it.
- The four mosque scenes are visible again. The page colour used to be laid over the scene almost flat, which turned dawn, day, sunset and night into the same dark teal; it now comes down as a gradient, light at the sky and heavier where the text sits, so dawn is purple with a crescent, day is blue with the sun, sunset is orange-red and night is navy with stars, in both themes.
- 210 tests.

## 1.12.0 — 2026-12-20

- The identity from the four screenshots he sent: deep green and gold in the dark theme, a warm cream page with the same green and gold in the light one. Rounded cards with a thin gold edge, a faint Islamic star pattern behind the page, circular icon badges on every row, and the app wordmark at the end of Settings.
- Home is rebuilt around the countdown: the next prayer sits in a gold-edged card with a progress dial that fills clockwise as the interval runs out, a dot riding the arc, and the remaining time inside in fixed-width digit slots so the line never jitters as the seconds change. Under it the five prayers as a list with the English name beneath the Arabic, the next one marked in gold, then sunrise, the ayah of the day and the weather.
- Qibla is a full compass dial: the degree ring with its numbers, the Kaaba at the centre, a gold needle to the qibla, and the distance to Makkah, the angle and the signal accuracy in three cards under it.
- Settings keeps every page and every control it had; the rows now carry circular icon badges and the page closes on the app itself with its version.
- Nothing was removed: the calculation methods, the adhan library, the per-prayer pages, the alerts, the widgets, the ongoing notification, the weather, both languages and the numeral choice all still work.
- «شكل عرض المواقيت» (list / cards) works on the new home again: with «بطاقات» the five prayers become compact tiles, two per row, the next one still in gold, and a tap still opens that prayer's page.
- 210 tests.

## 1.11.3 — 2026-12-19

- The weather is complete. The same Open-Meteo request now brings the current conditions (a WMO weather code), the temperature and today's high and low, and the home screen has a small field under the prayer strip with a glyph for the condition, the condition in words, the temperature and the outlook. It stays hidden when the weather is off or the reading is more than three hours old, and it follows the language, the numerals and the theme like everything else. The temperature in the ongoing notification and in the widgets is unchanged.
- Six calculation methods join the six that were there: Diyanet (Turkey) 18/17, Dubai 18.2/18.2, Qatar 18 with Isha 90 minutes after Maghrib, Singapore (MUIS) 20/18, France (UOIF) 12/12, and Tehran 17.7/14 with Maghrib computed at 4.5 degrees. Each pair is the parameter its authority publishes.
- The English interface is complete: the hadith line under «حان الآن وقت صلاة …» now follows the app language, and the downloadable adhan list shows every muezzin's name and place in English too.
- 204 tests.

## 1.11.2 — 2026-12-18

- A tap on any prayer in the home strip opens that prayer's own page, with its alerts and its sounds. Before this the strip was a readout. Sunrise has no alert page, so its cell stays a readout.
- The surfaces settle into the reference identity: the page sits darker than the cards in the dark and AMOLED themes, cards take a 24 corner, the section headers get more air, and the row chevrons are grey instead of blue so the accent stays for things that act. Nothing about the home scene, the prayer times or the widgets changed.
- 187 tests.

## 1.11.1 — 2026-12-18

- The prayer alert now reads like this: the prayer and its time as the title, then «حان الآن وقت صلاة …», then one short line from a hadith or a verse, visible as the alert appears.
- The line for each prayer, with its reference in the code: Fajr «مَن صلَّى صلاةَ الصُّبحِ فهو في ذِمَّةِ الله» (Muslim 657), Dhuhr «إنَّ الصلاةَ كانت على المؤمنين كتابًا موقوتًا» (An-Nisa 103), Asr «مَن صلَّى البَردَينِ دخلَ الجنَّة» (Bukhari 574, Muslim 635), Maghrib «لا تزالُ أمَّتي بخيرٍ ما لم يؤخِّروا المغربَ إلى أن تَشتبِكَ النجوم» (Abu Dawud 418, hasan per Albani), Isha «مَن صلَّى العِشاءَ في جماعةٍ فكأنَّما قامَ نِصفَ الليل» (Muslim 656). Sunrise has no alert, so no line.
- Every line is the complete published wording, not a cut-down half, and the fallback notification carries the same two lines.
- Nothing else changed: the adhan, the du'a, the per-prayer settings, the ongoing notification and the widgets are untouched.

## 1.11.0 — 2026-12-18

- Settings has a Notifications page that lists every notification channel the app registers: the adhan and prayer alerts, the salawat reminder, the ongoing prayer notification, and the fallback alert. Each row has a switch and one line saying what it does and when it fires.
- The switches write the real Android channels and the page reads their real state, so a channel turned off in the phone's settings shows as off here. Tapping a row opens that channel's own system page for sound, popup and vibration.
- Channels are created in one place now, `Channels`, which honours the stored choice. Before this the alert service re-created its channel at high importance on every adhan, which could undo a channel the user had turned off.
- The version rolls over to 1.11.0.

## 1.10.11 — 2026-12-17

- The package name is now `com.a2.sali` instead of `com.instinct.sali`. Android treats that as a different app: it installs alongside the old one, starts with default settings, and the old app's built-in updater cannot install it, because it refuses an APK whose package name is not its own. Install this build from the release page, set it up, then remove the old app.
- Everything inside the app is unchanged: the same screens, the same widgets, the same settings, and the same signing key.

## 1.10.10 — 2026-12-14

- The "What's new" text now belongs to SALI and to the version you are running. The old text still listed the 1.10.6 changes, including one line about the updater that did not describe this build, and it is gone.
- The version shown in About is read from the app itself instead of being typed by hand, so it can no longer fall behind the build you have installed.
- No changes to prayer times, the interface or the settings.

## 1.10.9 — 2026-12-12

- The salawat reminder now really sounds. Its sound plays on the alarm stream, the same one the adhan uses, so it is heard with the phone on vibrate or in Do Not Disturb. It used to play on the notification stream, which the phone mutes in exactly those states.
- The reminder gets a new notification channel (`sali_salawat_v2`) at high importance, so it shows as a heads-up. The old silent channel is removed.
- Vibration is on by default for the reminder, and the switch in Settings still turns it off.
- The reminder clears its own notification once the sound is over, and «إيقاف» now removes it immediately instead of leaving it in the shade.
- The 1×1 salawat button goes through a receiver first, so a foreground-service start the system refuses ends in a fallback notification instead of a tap that does nothing.
- Removed the unused silent-switch pref (`sal_silent`).

## 1.10.8 — 2026-12-10

- Added Nasser Al-Qatami's adhan to the download library (from Islamweb), and credited it in About in both languages.

## 1.10.7 — 2026-12-10

- Added a sixth widget: a 1×1 salawat button, drawn in code, legible in light and dark. One tap fires the same salawat reminder the app uses, with no counter; if app notifications are blocked, the tap opens the app instead.
- The widget previews in Settings list it as the sixth entry.

## 1.10.6 — 2026-12-10

- The settings root is regrouped into three sections (Settings, Look, The app) with a "What's new" card at the top.
- Two warmer themes: warm light and warm dark.
- Stopping the adhan now cancels that prayer's post-prayer du'a.
- The updater verifies a downloaded APK before offering to install it: package name, version code and signing certificate, and it confirms the copy in Downloads was really written.

## 1.10.5

- Development build, no published notes.

## 1.10.4 — 2026-12-10

- One update download per version, saved where the user can see it.

## 1.10.3 — 2026-12-10

- The post-prayer du'a starts as the adhan ends, and the custom before-prayer minutes live in the same sheet as the preset ones.

## 1.10.2 — 2026-12-10

- One settings page per prayer, and the du'a after the adhan actually plays.

## 1.10.1 — 2026-12-10

- Live widget previews inside Settings, with an "add to home screen" button under each one.
- Updates from GitHub releases: the app reads the latest release, downloads the APK and hands it to the installer.
- Fix: the countdown no longer prints the hour twice.

## 1.10.0 — 2026-12-09

- The Hijri date comes from Egypt's Dar al-Ifta official API, fetched once a day and cached, with the local Umm al-Qura calculation as the offline fallback.
- The date changes at Maghrib only when that switch is turned on (off by default, so the date stays as Dar al-Ifta publishes it).
- Privacy policy updated for the new request.

## 1.9.10 — 2026-12-07

- A live hour:minute:second countdown in the day, small, medium and large widgets.

## 1.9.9 — 2026-12-05

- A two-line ongoing notification: the Hijri date with the temperature, then the next prayer with a live countdown.
- The Hijri date rolls over at Maghrib (switchable).

## 1.9.8 and earlier

- Adhan download library, post-prayer du'a, per-prayer alert settings, salawat reminders, qibla, widgets, themes, backup and restore. The git history has the details.
