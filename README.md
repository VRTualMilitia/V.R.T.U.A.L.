# V.R.T.U.A.L.

**Voice Relay & Text Utility for Active Live-streams**  
Android app project for forwarding Twitch, YouTube Live, and compatible TikTok bridge chat into Android notifications and text-to-speech.

## Current features

- Twitch chat through anonymous Twitch IRC (no Twitch API key or OAuth token).
- YouTube Live chat through YouTube Data API v3.
- TikTok chat through a user-supplied compatible WebSocket bridge.
- Android heads-up chat notifications.
- Android Text-to-Speech with adjustable speed and pitch.
- Per-user TTS cooldown and basic anti-spam cleanup.
- 30-minute stream reminders and low-battery alerts.
- Optional offline voice commands using Vosk.

## Important service limitations

- Twitch anonymous IRC is read-only and may be subject to Twitch's anonymous-chat restrictions.
- YouTube requires a Google Cloud API key with YouTube Data API v3 enabled. Only streams with an active live chat can be read.
- TikTok does not provide a universal public chat WebSocket for this app. You must supply a compatible bridge URL and the bridge must emit JSON that the parser understands.
- Android notifications and TTS behavior vary by device and Android version. Test on the actual phone/tablet/Quest device.
- Offline voice commands download a Vosk English model the first time and use the microphone continuously while enabled. This can conflict with other microphone apps.

## Build configuration

- Android Gradle Plugin: 8.5.2
- Gradle: 8.7
- Kotlin: 1.9.24
- JDK: 17
- compileSdk / targetSdk: 34
- minSdk: 29 (Android 10)

See `BUILD_GUIDE.md` for PC and tablet build instructions.


## Project layout

```text
VRTUAL/
├── .github/
│   └── workflows/
│       └── build.yml
├── app/
│   ├── proguard-rules.pro
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/vrtualmilitia/vrtual/
│       │   ├── MainActivity.kt
│       │   ├── ChatForegroundService.kt
│       │   ├── ChatParsers.kt
│       │   └── VoiceCommandManager.kt
│       └── res/layout/activity_main.xml
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── gradlew.bat
```
