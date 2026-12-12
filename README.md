# hospi-amo Hospital HMIS

A lightweight Android hospital-information-system demo built with native Java views.

## Features

- Hospital dashboard with patient, appointment, bed, investigation, and staffing summaries
- OPD registration and appointment scheduling
- IPD admissions and bed management
- Separate IPD and Emergency bed lists with available/occupied status, patient assignment, and discharge actions
- HR and staff-directory overview
- CT/MRI radiology worklists
- Laboratory investigations and reports
- Pharmacy/medical inventory
- Clinical notes and operation-theatre schedules
- Emergency, billing, and operational overview
- Local patient deposit/refund ledger with per-patient refund limits (no live payment processing)
- Separate cash, insurance, and CGHS government tariff tabs with distinct editable service rates
- Hospital letterhead for composing, saving, and previewing letters
- Responsive mobile layout with bottom navigation
- Navy, hospital-blue, and teal interface theme with pale-blue work cards

Demo patient and appointment data is stored locally on the device using Android
SharedPreferences. This starter is not connected to a hospital backend and should
not be used to store real patient health information.

The local demo sign-in is `admin` / `demo123`. It is only a UI gate, not secure
authentication. Bed and patient data are stored on the device and are not shared
between users or hospital locations.

Tariff lists are local configuration only. Enter rates from the current approved
insurance contracts and CGHS schedule; the app does not supply or verify official
government rates.

## Build

Install JDK 17+, Android SDK Platform 35, and Android Gradle Plugin-compatible
Gradle, then run:

```sh
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

To build without a local Android SDK, run the **Build APK** workflow from the
repository's Actions tab. Download the `hospi-amo-debug-apk` artifact from a
successful run. This debug APK is for testing and is not a Play Store release.