ActivityForceNewTask
====================
Apps can launch other apps' activities inside their task. This makes it
impossible to switch back and forth between the two. This module sets the
FLAG_ACTIVITY_NEW_TASK flag when starting a new activity, which 'fixes' that
(note to devs: only startActivity is hooked for obvious reasons.)
Note that this module may break things. See the XDA thread for more info.

Download Module
===============
https://github.com/ztNFny/ActivityForceNewTask/releases

XDA Thread
==========
http://forum.xda-developers.com/showthread.php?t=2646504

Build with Gradle
=================
Requires JDK 17 or newer, Android SDK Platform 37 and Build Tools 36.0.0.
The build uses Android Gradle Plugin 9.3.3 and the Gradle 9.5.0 wrapper.

Set `ANDROID_HOME` to your Android SDK directory, or create an untracked
`local.properties` file containing `sdk.dir=/absolute/path/to/android-sdk`.
Open this directory in Android Studio and sync, or build from a terminal:

```sh
./gradlew assembleDebug
./gradlew assembleRelease
```

On Windows, use `gradlew.bat`. The first build needs internet access to download
Gradle, the Android build plugin, libxposed API 102.0.0 and service 102.0.0.
Both libraries come from Maven Central. The API is compile-only and supplied
by the framework at runtime; the service library is packaged in the app.

APKs are written to `build/outputs/apk/debug/` and `build/outputs/apk/release/`.
The release APK is unsigned; sign it with your own key before installation.
Run `./gradlew lint` for Android static analysis.

The existing `src/`, `res/` and root manifest layout is configured in
`build.gradle`; Java resources live in `resources/`. The application ID is `io.github.ztnfny.activityforcenewtask`. This installs as a separate app from the original module; settings are not automatically migrated. Version 3.0.0 (version code 26) targets
Android 17 (API 37). Minimum SDK is 26 (Android 8.0), as required
by libxposed. Building does not require Xposed on the build machine.

Migration compatibility: menu resource IDs use `if` checks for modern generated
R classes. The launcher alias is now `PreferencesAlias` because AAPT2 rejects
the old `Preferences-Alias` name; its visibility toggle uses the new name too.

Existing translation and legacy API lint findings are recorded in
`lint-baseline.xml` so new issues are checked without blocking this migration.
See `build/reports/lint-results-debug.html` after running lint.

Xposed compatibility
====================
The module requires a framework implementing modern libxposed API 102 with
system-server hooks and remote preferences. Legacy Xposed API 82 is no longer
supported. Enable the module for System Framework in your manager and restart
the device to load the system-server hook.

Modern module declarations live in `resources/META-INF/xposed/`: `java_init.list`,
`module.prop`, and `scope.list`. The modern scope token `system` selects the
Android framework (the legacy metadata called this `android`).

Settings remain in the app's existing private preferences file. On service
connection and each settings change, the app copies them to framework-managed
remote preferences, which the system-server hook reads. Open the settings app
once after upgrading and enabling the module to publish existing settings.
The module no longer uses world-readable preferences or XSharedPreferences.

The hook uses private ActivityRecord fields and must be tested on the intended
Android/framework version. Successful APK assembly does not verify system-server
hook behavior or cross-process settings on a device.

Activity logs use a serialized background worker. The file rotates at 256 KiB,
retaining its newest tail; the viewer loads at most 1,000 entries. Removing a
component uses the current stored log rather than the displayed snapshot.
Manual filter entries accept full or abbreviated component names and are stored
in full form (for example, `com.example/.MainActivity` becomes
`com.example/com.example.MainActivity`).
