# V.R.T.U.A.L. — Build and install guide

This project contains Android source code. The debug APK is created by the Android build system; it is not included in this ZIP.

## Option A — Build on a Windows PC (recommended)

1. Install **Android Studio** from https://developer.android.com/studio.
2. During setup, allow Android Studio to install the Android SDK and platform tools.
3. Install **JDK 17** if Android Studio does not already provide it. In Android Studio, use the bundled JBR when possible.
4. Extract this ZIP. Open the `VRTUAL` folder in Android Studio using **File → Open**.
5. Let Gradle sync. If prompted to install Android SDK Platform 34 or Build Tools 34.0.0, accept.
6. Choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
7. When the build completes, click **locate** in the notification. The APK should be at:

   `app/build/outputs/apk/debug/app-debug.apk`

8. Copy that APK to your Android device and install it. You may need to allow “Install unknown apps” for the file manager/browser used to open it.

### Build from a Windows terminal (optional)

After installing the Android SDK and configuring `ANDROID_HOME`, open PowerShell in the extracted `VRTUAL` folder and run the included Gradle bootstrap launcher:

```powershell
.\\gradlew.bat assembleDebug
```

The first run downloads Gradle 8.7 automatically. You still need JDK 17 and Android SDK Platform 34 / Build Tools 34.0.0.

The APK output path is the same as above.

## Option B — Build from an Android tablet using GitHub Actions

This option uses GitHub's cloud computer; you do not need Android Studio or a local compiler on the tablet.

1. Sign in to https://github.com and create a **new empty repository** named `VRTUAL` (do not initialize it with a README).
2. Extract this ZIP on your tablet.
3. Open the extracted `VRTUAL` folder. Upload the **contents of that folder** to the repository, preserving the folder structure. The `.github/workflows/build.yml` file must be included at the repository root under `.github/workflows/`.
   - If your tablet's browser cannot upload a folder tree, use a Git client app that can push a local folder, or GitHub's web editor to create the directories and add the files while preserving their paths. The workflow file must end up at `.github/workflows/build.yml` in the repository root.
4. Commit the files to the `main` branch.
5. In the repository, open **Actions**. Select **Build V.R.T.U.A.L. Android APK** and press **Run workflow** if it has not already started automatically.
6. Wait for the workflow to finish. Open the successful run and find **Artifacts** near the bottom.
7. Download `VRTUAL-debug-apk`. It contains `app-debug.apk`.
8. Open the APK on your tablet and install it. If Android blocks the installation, enable **Install unknown apps** for the app you used to download/open the APK.

GitHub Actions may require you to enable Actions for the repository. GitHub account usage limits and availability can change.

## First launch / setup

1. Open V.R.T.U.A.L.
2. Allow notification permission so chat pop-ups can appear.
3. Leave **Voice commands** off initially. If enabled, Android will request microphone permission and Vosk downloads its speech model on first start.
4. Configure one platform first:
   - **Twitch:** enable Twitch and enter the channel name without `#`.
   - **YouTube:** enable YouTube, enter the live video URL or 11-character video ID, and enter a YouTube Data API v3 key.
   - **TikTok:** enable the bridge, enter your username, and enter a compatible `ws://` or `wss://` WebSocket URL.
5. Press **Start Chat Service**. Use **Test Alert & TTS** first to confirm Android notifications and speech output.
6. Test the app while it is visible before relying on it during a stream. Disable battery optimization for the app if Android aggressively stops background work.

## YouTube API key

1. Open https://console.cloud.google.com/.
2. Create or select a Google Cloud project.
3. Enable **YouTube Data API v3**.
4. Create an API key under **APIs & Services → Credentials**.
5. Restrict the key to the YouTube Data API where practical.
6. Paste the key into the app's YouTube API key field.

Do not publish your API key in a public repository. This starter app stores it in local app preferences on the device; it is not encrypted.

## Troubleshooting

- **Gradle sync fails:** check internet access, JDK 17, Android SDK Platform 34, and Build Tools 34.0.0.
- **No APK artifact:** open the Actions run and inspect the first failing build step.
- **Twitch connects but no messages appear:** check that the channel is live and that anonymous IRC can read its chat.
- **YouTube does not connect:** confirm the stream is live, live chat is enabled, the video ID is correct, the API key is valid, and YouTube Data API v3 is enabled.
- **TikTok does not connect:** verify the bridge URL and JSON format. A TikTok username alone is not enough; a separate bridge service is required.
- **No notifications:** grant notification permission and check Android notification-channel settings for V.R.T.U.A.L.
- **No speech:** check Android Text-to-Speech engine/language settings and media volume.
- **Voice commands do not initialize:** grant microphone permission, ensure enough free storage for the model download, and check the app status message.

## Scope / testing note

The project files have been reconstructed and statically checked for expected file paths, XML well-formedness, and layout/view-ID consistency. This environment does not have the Android SDK/Gradle build environment, so an APK build and real-device behavior have **not** been verified here. The first Android Studio or GitHub Actions build is the definitive compile test.
