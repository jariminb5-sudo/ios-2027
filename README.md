# IOS 2027 — Android Launcher

An iOS 26-inspired Android home-screen launcher starter project. It is an Android app, not Apple's iOS.

## Included in this first build
- Android HOME launcher activity
- iOS-inspired dark blue home screen
- Clock and date
- Installed app grid with real app icons
- Tap an icon to open its Android app
- Four-icon translucent dock
- Horizontal swipe between app pages

## Build the APK using GitHub Actions (phone-friendly)
1. Create a new **public or private** GitHub repository named `IOS-2027`.
2. Extract this ZIP on your phone.
3. Upload the **contents** of the `IOS_2027` folder to the repository root. Do not upload the ZIP itself.
4. Add the workflow file below at `.github/workflows/android.yml`.
5. Open the repository's **Actions** tab, select **Build IOS 2027 APK**, and run the workflow.
6. When it finishes, open the run and download the `IOS-2027-debug-apk` artifact.
7. Extract the downloaded artifact ZIP and install `app-debug.apk`.

## GitHub Actions workflow
Create `.github/workflows/android.yml` with:

```yaml
name: Build IOS 2027 APK
on:
  workflow_dispatch:
  push:
    branches: [ main, master ]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'
      - name: Build debug APK
        run: gradle assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: IOS-2027-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk
```

## Set as the default launcher
After installing, press the Android Home button and select **IOS 2027**, then choose **Always**. You can also change the default Home app in Android Settings.

## Notes
- Android vendors may restrict or customize launcher behavior.
- This starter does not replace the system lock screen, notification shade, or Control Center.
- Real iOS system UI, Apple services, and iOS-only features cannot be copied into an Android launcher.
