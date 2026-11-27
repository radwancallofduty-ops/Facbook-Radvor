# RADVOR GLASS 2.0.0

**Programmed by Radwan Khedim**

RADVOR GLASS is an Android Jetpack Compose application shell for Facebook mobile web, with a Liquid Glass-inspired native interface and a local theme customization studio.

## GitHub / Cloud APK build

This repository includes a GitHub Actions workflow at `.github/workflows/android.yml`.

1. Create a GitHub repository and upload the contents of this project folder to its root.
2. Open the repository's **Actions** tab.
3. Select **Android APK** and wait for **Build debug APK** to finish.
4. Download the `RADVOR-GLASS-debug-apk` artifact from the completed workflow run.

The workflow installs JDK 17, Gradle 8.7, and Android SDK 35, runs `gradle assembleDebug`, and uploads the generated debug APK. It runs on pushes to `main`/`master`, pull requests, and manual dispatch. See [GITHUB_UPLOAD_GUIDE_AR.md](GITHUB_UPLOAD_GUIDE_AR.md) for Arabic step-by-step instructions.

## What's included in 2.0

- A single persistent browser instance, preserving the current Facebook page while the theme studio is open.
- Native glass surfaces with translucent tint, gradients, specular highlights, diagonal reflections, luminous borders, shadows, and a decorative blurred backdrop on Android 12+.
- Customization studio for glass, colors, navigation, feed previews, typography, themes, motion, privacy, backup, and app information.
- 10 built-in presets, including Radvor Red, Midnight, Crystal, Ocean, Purple, Aurora, and Sunset.
- RGB sliders, HEX color entry, tab visibility and ordering, icon families, floating/top navigation, compact mode, typography scale, and animation speed.
- Undo/redo, local theme persistence, saved themes, duplicate/delete, and JSON import/export.
- DataStore-based local theme storage and Android 10+ support.

## Facebook / Liquid Glass limitation

This project does **not** modify Facebook's internal website markup or inject scripts into Facebook. The native RADVOR interface (navigation dock, settings, previews, dialogs, and theme surfaces) is themeable. Facebook's own posts, stories, reels, and page controls continue to use the layout and styles delivered by Facebook. True backdrop sampling behind a live WebView is not exposed as a simple native blur surface; the app uses a decorative blurred light field behind its native glass components instead.

Facebook login and session handling are performed by Facebook inside Android WebView. Facebook may redirect some functions to its own apps or change mobile-web routes. This app is not affiliated with or endorsed by Meta.

## Local build requirements

- Android Studio Koala Feature Drop or newer
- JDK 17
- Android SDK Platform 35
- Gradle 8.7
- Internet access for the first dependency sync

Open the `RadvorGlass` folder in Android Studio, sync Gradle, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on Android

Copy the generated debug APK to the phone and open it. Allow installation from that file manager when Android asks. No Root is required.

## Privacy

- The app requests Internet access.
- Theme settings are stored locally with Android DataStore.
- No analytics or advertising SDK is included.
- The app does not ask for or store a Facebook password.
- Clearing the Facebook session removes WebView cookies for this app.
