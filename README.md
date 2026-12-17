# BizTogether

BizTogether is an Android app for small teams to manage shared business workspaces, finances, and day-to-day tasks.

## Features

- Create an account, sign in, and create or join business workspaces.
- Invite partners and view partner roles.
- Record income and expenses, with approval workflows for expenses.
- Capture and archive receipt photos (Pro).
- Send partner alerts through local notifications and SMS.
- Track partner capital contributions and basic profit allocations.
- Create and assign team tasks, including attaching and previewing a delivery location.
- Review financial summaries and transaction history. Full financial analytics are available with Pro.
- Export a workspace transaction summary as CSV and share it with another app (Pro).

## Requirements

- Android Studio with Android SDK Platform 37 installed.
- JDK 25 for the Gradle daemon (configured in `gradle/gradle-daemon-jvm.properties`).
- Android device or emulator running Android 7.0 (API 24) or newer.

Android Studio includes a compatible JDK. If Gradle cannot find it, set **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** to JDK 25.

## Setup

1. Open the project root in Android Studio.
2. Allow Gradle to sync and download the required Gradle and Android Gradle Plugin versions.
3. In **Tools > SDK Manager**, install **Android SDK Platform 37** and the Android SDK Build-Tools version requested by Gradle.
4. Confirm the Gradle JDK is set to version 25 as described above.

Android Studio creates `local.properties` for the local Android SDK path. This file is machine-specific and should not be committed. No API keys, backend services, or additional configuration files are required to run the current app.

To review or change project configuration:

- `app/build.gradle.kts` sets the application ID, SDK levels, Java compatibility, and dependencies.
- `gradle/libs.versions.toml` defines Android plugin and library versions.
- `gradle/wrapper/gradle-wrapper.properties` selects the Gradle version.
- `gradle/gradle-daemon-jvm.properties` configures the Gradle daemon's Java toolchain.

The app's minimum supported Android version is API 24; it compiles against API 37 and targets API 34.

## Run on an emulator

1. In Android Studio, open **Tools > Device Manager**.
2. Create a virtual device and download a system image for Android API 24 or newer (an API 34 image is a good match for the app's target SDK).
3. Start the virtual device.
4. Select the `app` run configuration and the started device, then click **Run**.

## Run on a physical Android device

1. Enable **Developer options** and **USB debugging** on the device.
2. Connect it to the computer with USB and accept the debugging authorization prompt on the device.
3. Select the device in Android Studio's device selector and click **Run**.

## Build and install

Build a debug APK from PowerShell on Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

On macOS or Linux:

```sh
./gradlew :app:assembleDebug
```

The submitted APK is named **`BiztogetherV1.0.apk`** and is in `app/build/outputs/apk/debug/BiztogetherV`.

### Install the APK directly

- **Emulator:** Start the emulator, then drag `BiztogetherV1.0.apk` from your file manager onto its window. Follow the install prompt.
- **Android phone:** Copy or download `BiztogetherV1.0.apk` to the phone and open it. If prompted, allow the app used to open the file (such as Files or your browser) to **Install unknown apps**, then confirm installation.

Uninstall any older BizTogether build before installing this APK. The app's SQLite `onUpgrade` migration is currently empty, so an older installation's database may not be compatible.

You can also install a newly built debug APK on a connected device with Android Debug Bridge:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Data, demo account, and permissions

The app stores data in a local SQLite database on the device; it does not currently use a server for account authentication or cloud synchronization. A fresh install seeds sample business data.

- Demo sign-in: **`weiji@biz.com`**
- Password: **`Pass1234`**
- Demo invite code: **`BIZ-TEE-4021`**

Location permission is needed when fetching a delivery location. The app can use GPS or network location and can open a saved location in an installed maps app. Camera and notification permissions are used by their corresponding features.

## Try Pro

Open **Upgrade to Pro** in the app, then select **Activate Pro demo**. This enables Pro features locally for testing; it does not start a subscription or process a payment. Pro features include receipt photo capture and archiving, CSV export, and full financial analytics.

## Tests

The current test files are Android Studio's default example/template tests (`ExampleUnitTest` and `ExampleInstrumentedTest`); they do not test BizTogether features.

Run the template local unit test on Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

On macOS or Linux:

```sh
./gradlew :app:testDebugUnitTest
```

Run the template instrumented test on a connected device or emulator, on Windows:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

On macOS or Linux:

```sh
./gradlew :app:connectedDebugAndroidTest
```

## Project structure

- `app/src/main/java/com/example/biztogether/` — Java activities, database access, models, and UI helpers.
- `app/src/main/res/layout/` — Android screen layouts.
- `app/src/main/res/drawable/` and `app/src/main/res/values/` — icons, shapes, colors, and themes.
- `app/src/main/AndroidManifest.xml` — app components and Android permissions.
