ActivityForceNewTask
====================
Apps can launch other apps' activities inside their task. This makes it
impossible to switch back and forth between the two. This module sets the
FLAG_ACTIVITY_NEW_TASK flag when starting a new activity, which 'fixes' that
(note to devs: only startActivity is hooked for obvious reasons.)
Note that this module may break things. See the XDA thread for more info.

Download Module
===============
http://repo.xposed.info/module/com.germainz.activityforcenewtask

XDA Thread
==========
http://forum.xda-developers.com/showthread.php?t=2646504

Build with Gradle
=================
Requires JDK 17 or newer, Android SDK Platform 36 and Build Tools 36.0.0.
The build uses Android Gradle Plugin 9.3.3 and the Gradle 9.5.0 wrapper.

Set `ANDROID_HOME` to your Android SDK directory, or create an untracked
`local.properties` file containing `sdk.dir=/absolute/path/to/android-sdk`.
Open this directory in Android Studio and sync, or build from a terminal:

```sh
./gradlew assembleDebug
./gradlew assembleRelease
```

On Windows, use `gradlew.bat`. The first build needs internet access to download
Gradle, the Android build plugin and Xposed API 82. Xposed is a compile-only
dependency fetched from https://api.xposed.info/; no local API JARs are needed.

APKs are written to `build/outputs/apk/debug/` and `build/outputs/apk/release/`.
The release APK is unsigned; sign it with your own key before installation.
Run `./gradlew lint` for Android static analysis.

The existing `src/`, `res/`, `assets/` and root manifest layout is configured
in `build.gradle`. The application ID, version, minimum SDK 11 and target SDK 28
are preserved. Building this module does not require Xposed on the build machine;
running it requires a compatible Xposed installation.

Migration compatibility: menu resource IDs use `if` checks for modern generated
R classes. The launcher alias is now `PreferencesAlias` because AAPT2 rejects
the old `Preferences-Alias` name; its visibility toggle uses the new name too.

Existing translation and legacy API lint findings are recorded in
`lint-baseline.xml` so new issues are checked without blocking this migration.
See `build/reports/lint-results-debug.html` after running lint.
