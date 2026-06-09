# Guide to Generating your APK for Zen Tile

This guide will walk you through the steps to convert your web app into a mobile Android application (APK) using Capacitor.

## 1. Prerequisites
- **Node.js** installed on your computer.
- **Android Studio** installed and configured.
- **Capacitor CLI** (already included in this project's dependencies).

## 2. Setting up the Assets
1. Put your logo image into the `public/` folder and name it `logo.png`.
2. This image will be used for your in-game Splash Screen and can be used for the app icon later in Android Studio.

## 3. Preparing the Project
Run the following commands in your terminal:

```bash
# 1. Build the web app
npm run build

# 2. Initialize Capacitor (only first time)
npx cap init "Zen Tile" "com.samueldev.zentile" --web-dir dist

# 3. Add Android platform
npx cap add android
```

## 4. Configuring AdMob
To use your real AdMob IDs instead of test IDs:
1. Open `src/services/adService.ts`.
2. Replace the `adId` values with your actual Banner, Interstitial, and Rewarded ad unit IDs from the AdMob console.

**Android Manifesto Update:**
Open `android/app/src/main/AndroidManifest.xml` and add your AdMob App ID inside the `<application>` tag:

```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy"/>
```

## 5. Generating the APK
1. Sync your code with the Android project:
   ```bash
   npx cap copy
   npx cap sync
   ```
2. Open the project in Android Studio:
   ```bash
   npx cap open android
   ```
3. In Android Studio:
   - Go to **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.
   - Once finished, a notification will appear with a link to the folder containing your `app-debug.apk`.

## 6. App Icon & Splash Screen (Native)
While the in-game splash is handled in React, you should also set the native icons:
1. In Android Studio, right-click the `app` folder.
2. Select **New** > **Image Asset**.
3. Choose your `logo.png` and adjust for different icon shapes.

Congratulations! Your game is now ready for the Play Store!
