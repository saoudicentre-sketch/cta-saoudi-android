<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# C.T.A. SAOUDI Android app

The public APK is published automatically after updates to `main`.

- [Download the latest installable APK](https://github.com/saoudicentre-sketch/cta-saoudi-android/releases/download/apk-latest/app-debug.apk)
- [View all APK releases](https://github.com/saoudicentre-sketch/cta-saoudi-android/releases)

The APK is signed with Gradle's standard debug key for direct installation and sharing. It is not signed for Google Play.

## Run and deploy the app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/8552d63c-d858-48a1-8286-547a8bcbca48

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Run `./gradlew assembleDebug` to build an installable APK at `app/build/outputs/apk/debug/app-debug.apk`.
6. Install the APK on an emulator or physical device. Android may ask you to allow installs from this source.
7. For Google Play distribution, configure the release signing values and keystore before building a release APK. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

The debug APK is signed with Gradle's standard debug key and is suitable for direct testing or sharing, but not for publishing to Google Play.
