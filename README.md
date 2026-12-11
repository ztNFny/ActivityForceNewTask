# ActivityForceNewTask

Keep apps in separate tasks when opening content from another app, making it easier to switch between them in Recents.

Android apps can launch another app’s activity inside their own task. ActivityForceNewTask adds `FLAG_ACTIVITY_NEW_TASK` to eligible launches so the destination can open in its own task. Launches expecting a result and launches within the same app are left unchanged.

Version 3.0.0 is a major modernization of the legacy ActivityForceNewTask module for modern Xposed frameworks using libxposed API 102.

## Features

- Force eligible activities opened by another app into a separate task.
- Choose whitelist or blacklist mode to control which activities are affected.
- Use optional activity logging to identify components for your filters.
- Disable the module’s behavior from its settings.

## Requirements

- Android 8.0 or newer (the module’s minimum SDK; actual support also depends on your framework and ROM).
- A modern Xposed framework, such as Vector, implementing libxposed API 102 with system-server hooks and remote preferences.
- Legacy Xposed API 82 is no longer supported.

The module hooks internal Android framework classes. Compatibility depends on your Android version and ROM; the minimum SDK does not guarantee compatibility with every device.

## Installation

1. Download and install the APK from [Releases](https://github.com/ztNFny/ActivityForceNewTask/releases).
2. Enable the module in your Xposed manager and select **System Framework** as its scope.
3. Open the module’s settings to configure filters and publish settings to the framework.
4. Reboot your device to load the system-server hook.

Forcing a new task can change app navigation or break some workflows. Use the activity filters to exclude affected components.

## Upgrading from the legacy module

The package name is now `io.github.ztnfny.activityforcenewtask`. This version installs as a separate app from the original module; settings are not automatically migrated. Disable the legacy module before enabling this version, then configure your filters again.

## Changelog

### 3.0.0

Major modernization of the legacy module for modern Xposed frameworks.

- Migrated to libxposed API 102 for use with Vector.
- Reworked settings synchronization using framework-managed remote preferences.
- Updated Android build tooling and SDK targets.
- Improved activity logging and component filter handling.
- Changed the package name to `io.github.ztnfny.activityforcenewtask`.
- Dropped support for legacy Xposed API 82.

## Source and support

- [Source code](https://github.com/ztNFny/ActivityForceNewTask)
- [Report an issue](https://github.com/ztNFny/ActivityForceNewTask/issues) — include your Android version, ROM, framework version, steps to reproduce, and relevant framework logs.
- [Original XDA discussion](https://forum.xda-developers.com/showthread.php?t=2646504)

## Building from source

Use JDK 17 or newer and Android SDK Platform 37. The project includes a Gradle wrapper; plugin and dependency versions are defined in `build.gradle`.

Set `ANDROID_HOME` to your Android SDK directory, or create an untracked `local.properties` containing `sdk.dir=/absolute/path/to/android-sdk`.

```sh
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew testDebugUnitTest lint
```

On Windows, use `gradlew.bat`. The first build requires internet access to download build tools and dependencies.

APKs are written to `build/outputs/apk/debug/` and `build/outputs/apk/release/`. The release APK is unsigned; sign it with your own key before distributing it.

Successful assembly and unit tests do not verify system-server hook behavior or settings synchronization on a device.
