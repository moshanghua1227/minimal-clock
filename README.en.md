# Minimal Clock

A monochrome, full-screen desktop clock and focus timer for Android phones and tablets. Offline, ad-free, and account-free.

[中文说明](README.md) · [Release downloads](../../releases)

## Features

- Large static digits, optional date and seconds, and 12/24-hour formats.
- Portrait and landscape layouts, keep-screen-on mode, and distraction-free display.
- Custom focus/break sessions, stopwatch, countdown, and local seven-day focus statistics.
- Background timer notifications with pause, resume, stop, and tap-to-open actions.
- Android 16 Live Updates support for compatible devices, including ColorOS Fluid Cloud where the system allows promotion.

Grant notification permission when starting a timer. Open the app's notification settings if needed. The system controls whether a status-bar capsule appears; standard notifications are the fallback. No root or overlay permission is required. Force-stop, reboot, notification settings, and OEM battery restrictions may affect reminders. Timer data is local. This public build has been signed and tested in a simulated UI and timer-logic harness; physical-device validation remains pending.

## Build

Install JDK 17 or 21, Android SDK Platform 36, and Gradle 8.13 (AGP 8.12.1).

```sh
gradle :app:assembleDebug
```

For a release, use `gradle :app:assembleRelease` and sign with your own keystore, or use `scripts/build-release.sh` with the SDK path and signing environment variables described in the Chinese README. Signing keys and passwords are excluded from the repository.

## Privacy and license

The app requests no Internet permission, collects no telemetry, and keeps settings and focus history on-device. No personal profiles are bundled. Licensed under the [MIT License](LICENSE).
