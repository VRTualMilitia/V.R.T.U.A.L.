# Reconstruction notes

This is a full source reconstruction of the V.R.T.U.A.L. app based on the uploaded Markdown source.

Repairs and implementation work:
- Rebuilt the truncated `MainActivity.kt` lifecycle and settings logic.
- Rebuilt the missing tail of `activity_main.xml`, including the missing TikTok WebSocket URL input referenced by the activity.
- Rebuilt the damaged `ChatForegroundService.kt` sections, including Twitch reconnect handling, YouTube live-chat discovery and polling, TikTok bridge reconnects, command handling, notifications, TTS queueing, and cleanup.
- Corrected the YouTube API endpoint construction and URL query encoding.
- Corrected the Vosk model download URL and added ZIP path traversal protection.
- Fixed the Android manifest namespace and foreground-service declarations.
- Moved Vosk dependency resolution to Maven Central.
- Added build workflow, ignore rules, and PC/tablet build instructions.

Behavioral caveats:
- This is a reconstruction, not a recovery of missing original source bytes.
- TikTok requires a third-party bridge that emits compatible JSON. The app does not authenticate to TikTok directly.
- The TTS queue and notifications are best-effort Android background behavior; test on the target hardware.
- The app has not been compiled or run on an Android device in this environment.
