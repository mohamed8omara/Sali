# Changelog

Notable changes to صَلِّ | SALI. Newest first.

The version scheme: the patch number runs from 0 to 10, then the minor goes up (1.9.10 → 1.10.0, 1.10.10 → 1.11.0). The `versionCode` goes up by one on every build. Arabic release notes are published with each release on the [releases page](https://github.com/mohamed8omara/Sali/releases).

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
