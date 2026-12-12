# CarePoint Hospital

A lightweight Android hospital-management starter app built with native Java views.

## Features

- Hospital dashboard with patient, appointment, bed, and staffing summaries
- Patient directory with locally saved patient entries
- Appointment list with locally saved bookings
- Operational overview of departments and bed capacity
- Responsive mobile layout with bottom navigation

Demo patient and appointment data is stored locally on the device using Android
SharedPreferences. This starter is not connected to a hospital backend and should
not be used to store real patient health information.

## Build

Install JDK 17+, Android SDK Platform 35, and Android Gradle Plugin-compatible
Gradle, then run:

```sh
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

To build without a local Android SDK, run the **Build APK** workflow from the
repository's Actions tab. Download the `CarePoint-debug-apk` artifact from a
successful run. This debug APK is for testing and is not a Play Store release.