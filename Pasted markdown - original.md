**You can copy my entire response at once (using the main Copy button at the bottom of this message) without worrying about individual copy boxes—Claude will easily read the whole message.**

The reason the single code box broke open earlier is that Android's browser/UI cuts off any single code block that exceeds \~150 lines. By giving each of the 12 files its own dedicated, short code block—and placing your complete Master Prompt instructions right at the very bottom—nothing gets cut off, and you can simply tap **Copy** on the whole message at the bottom and paste it directly into Claude.

---

**FILE 1: `VRTUAL/settings.gradle.kts`**

**kotlin**

```
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://alphacephei.com") }
    }
}
rootProject.name = "VRTUAL"
include(":app")

```

Use code with caution.

**FILE 2: `VRTUAL/build.gradle.kts`**

**kotlin**

```
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}

```

Use code with caution.

**FILE 3: `VRTUAL/gradle.properties`**

**properties**

```
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official

```

Use code with caution.

**FILE 4: `VRTUAL/app/build.gradle.kts`**

**kotlin**

```
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vrtualmilitia.vrtual"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.vrtualmilitia.vrtual"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.alphacephei:vosk-android:0.3.47")
}

```

Use code with caution.

**FILE 5: `VRTUAL/app/proguard-rules.pro`**

**pro**

```
-keep class org.vosk.** { *; }

```

Use code with caution.

**FILE 6: `VRTUAL/app/src/main/AndroidManifest.xml`**

**xml**

```
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://android.com">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />

    <uses-feature android:name="android.hardware.vr.headtracking" android:required="false" />

    <application
        android:allowBackup="true"
        android:label="V.R.T.U.A.L."
        android:supportsRtl="true"
        android:theme="@style/Theme.Material3.Dark.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="landscape">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".ChatForegroundService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="dataSync|mediaPlayback|microphone" />

    </application>
</manifest>

```

Use code with caution.

**FILE 7: `VRTUAL/app/src/main/res/layout/activity_main.xml`**

**xml**

```
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://android.com"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#0D1117"
    android:padding="20dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="V.R.T.U.A.L."
            android:textColor="#58A6FF"
            android:textSize="32sp"
            android:textStyle="bold" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp"
            android:text="Voice Relay &amp; Text Utility for Active Live-streams — by VRtualMilitia"
            android:textColor="#8B949E"
            android:textSize="14sp" />

        <TextView
            android:id="@+id/tvStatus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp"
            android:background="#161B22"
            android:padding="14dp"
            android:text="Status: Idle (Configure channels below and press Start)"
            android:textColor="#3FB950"
            android:textSize="15sp"
            android:textStyle="bold" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="20dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnToggleService"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:layout_marginEnd="10dp"
                android:layout_weight="1"
                android:backgroundTint="#238636"
                android:text="START CHAT SERVICE"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:textStyle="bold" />

            <Button
                android:id="@+id/btnTestAlert"
                android:layout_width="0dp"
                android:layout_height="60dp"
                android:layout_weight="1"
                android:backgroundTint="#1F6FEB"
                android:text="TEST NOTIFICATION &amp; TTS"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:textStyle="bold" />
        </LinearLayout>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginBottom="8dp"
            android:text="OUTPUT &amp; HANDS-FREE CONTROLS"
            android:textColor="#F0F6FC"
            android:textSize="16sp"
            android:textStyle="bold" />

        <Switch
            android:id="@+id/swNotifications"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="true"
            android:text="Quest 3 Pop-Up Notifications (No cursor steal)"
            android:textColor="#C9D1D9"
            android:textSize="15sp" />

        <Switch
            android:id="@+id/swTts"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="true"
            android:text="Background Text-to-Speech (TTS Voice Reader)"
            android:textColor="#C9D1D9"
            android:textSize="15sp" />

        <Switch
            android:id="@+id/swSpamFilter"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="true"
            android:text="TTS Anti-Spam Filter (Strip URLs, cap queue at 3)"
            android:textColor="#C9D1D9"
            android:textSize="15sp" />

        <Switch
            android:id="@+id/swStreamTimer"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="true"
            android:text="30-Min Stream Timer &amp; Low Battery (20% / 10%) Alerts"
            android:textColor="#C9D1D9"
            android:textSize="15sp" />

        <Switch
            android:id="@+id/swVoiceCommands"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="false"
            android:text="Offline Voice Commands ('Virtual TTS off / on / skip / mute last')"
            android:textColor="#C9D1D9"
            android:textSize="15sp" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp"
            android:text="Note: Enabling Voice Commands holds the Quest mic. Keep OFF if BeamXR or in-game voice chat needs your mic."
            android:textColor="#D29922"
            android:textSize="12sp" />

        <TextView
            android:id="@+id/tvCooldownLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Per-User TTS Cooldown: 5s"
            android:textColor="#C9D1D9" />

        <SeekBar
            android:id="@+id/sbCooldown"
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:max="30"
            android:progress="5" />

        <TextView
            android:id="@+id/tvRateLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="TTS Speed: 1.05x"
            android:textColor="#C9D1D9" />

        <SeekBar
            android:id="@+id/sbRate"
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:max="150"
            android:progress="55" />

        <TextView
            android:id="@+id/tvPitchLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="TTS Pitch: 1.00x"
            android:textColor="#C9D1D9" />

        <SeekBar
            android:id="@+id/sbPitch"
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:layout_marginBottom="16dp"
            android:max="150"
            android:progress="50" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="1. TWITCH LIVE CHAT (Anonymous IRC — No API Key Needed)"
            android:textColor="#A371F7"
            android:textSize="15sp"
            android:textStyle="bold" />

        <Switch
            android:id="@+id/swTwitch"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="true"
            android:text="Enable Twitch Chat"
            android:textColor="#C9D1D9" />

        <EditText
            android:id="@+id/etTwitchChannel"
            android:layout_width="match_parent"
            android:layout_height="50dp"
            android:layout_marginBottom="16dp"
            android:background="#161B22"
            android:hint="Twitch Channel Name (e.g. vrtualmilitia)"
            android:padding="12dp"
            android:text="vrtualmilitia"
            android:textColor="#FFFFFF"
            android:textColorHint="#6E7681" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="2. YOUTUBE LIVE CHAT (Works for RTMP &amp; Vertical Shorts)"
            android:textColor="#F85149"
            android:textSize="15sp"
            android:textStyle="bold" />

        <Switch
            android:id="@+id/swYouTube"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="false"
            android:text="Enable YouTube Live Chat"
            android:textColor="#C9D1D9" />

        <EditText
            android:id="@+id/etYouTubeVideoId"
            android:layout_width="match_parent"
            android:layout_height="50dp"
            android:layout_marginBottom="8dp"
            android:background="#161B22"
            android:hint="YouTube Live Stream URL or 11-Char Video ID"
            android:padding="12dp"
            android:textColor="#FFFFFF"
            android:textColorHint="#6E7681" />

        <EditText
            android:id="@+id/etYouTubeApiKey"
            android:layout_width="match_parent"
            android:layout_height="50dp"
            android:layout_marginBottom="16dp"
            android:background="#161B22"
            android:hint="Free YouTube Data API v3 Key"
            android:inputType="textPassword"
            android:padding="12dp"
            android:textColor="#FFFFFF"
            android:textColorHint="#6E7681" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="3. TIKTOK LIVE CHAT (WebSocket Bridge / EulerStream)"
            android:textColor="#56D4DD"
            android:textSize="15sp"
            android:textStyle="bold" />

        <Switch
            android:id="@+id/swTikTok"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:checked="false"
            android:text="Enable TikTok Live Chat"
            android:textColor="#C9D1D9" />

        <EditText
            android:id="@+id/etTikTokUser"
            android:layout_width="match_parent"
            android:layout_height="50dp"
            android:layout_marginBottom="8dp"
            android:background="#161B22"

```

Use code with caution.

android:hint="TikTok Username (without @)"\
android:padding="12dp"\
android:text="vrtualmilitia"\
android:textColor="#FFFFFF"\
android:textColorHint="#6E7681" />

````

### FILE 8: `VRTUAL/app/src/main/java/com/vrtualmilitia/vrtual/ChatParsers.kt`
```kotlin
package com.vrtualmilitia.vrtual

import org.json.JSONObject

data class ChatMessage(
    val platform: String,
    val sender: String,
    val text: String,
    val isPrivileged: Boolean = false
)

object ChatParsers {

    fun extractYouTubeVideoId(input: String): String {
        val trimmed = input.trim()
        if (trimmed.length == 11 && !trimmed.contains("/") && !trimmed.contains("?")) {
            return trimmed
        }
        val pattern = Regex("""(?:v=|/live/|youtu\.be/|/shorts/)([A-Za-z0-9_-]{11})""")
        val match = pattern.find(trimmed)
        if (match != null && match.groupValues.size > 1) {
            return match.groupValues[1]
        }
        return trimmed
    }

    fun parseTwitchIrcLine(rawLine: String, channelOwner: String): ChatMessage? {
        if (!rawLine.contains("PRIVMSG")) return null
        var displayName = ""
        var isModOrBroadcaster = false

        if (rawLine.startsWith("@")) {
            val tagSection = rawLine.substringBefore(" ")
            val tags = tagSection.removePrefix("@").split(";")
            for (tag in tags) {
                val kv = tag.split("=", limit = 2)
                if (kv.size == 2) {
                    when (kv[0]) {
                        "display-name" -> displayName = kv[1]
                        "badges" -> {
                            if (kv[1].contains("broadcaster") || kv[1].contains("moderator")) {
                                isModOrBroadcaster = true
                            }
                        }
                    }
                }
            }
        }

        val afterTags = if (rawLine.startsWith("@")) rawLine.substringAfter(" ") else rawLine
        if (displayName.isBlank()) {
            displayName = afterTags.substringAfter(":").substringBefore("!")
        }
        if (displayName.equals(channelOwner, ignoreCase = true)) {
            isModOrBroadcaster = true
        }

        val messageText = afterTags.substringAfter("PRIVMSG ").substringAfter(" :", "")
        if (messageText.isBlank()) return null

        return ChatMessage(
            platform = "Twitch",
            sender = displayName,
            text = messageText.trim(),
            isPrivileged = isModOrBroadcaster
        )
    }

    fun parseTikTokBridgeJson(jsonText: String, channelOwner: String): ChatMessage? {
        return try {
            val root = JSONObject(jsonText)
            val data = if (root.has("data") && root.optJSONObject("data") != null) {
                root.getJSONObject("data")
            } else {
                root
            }
            val eventType = root.optString("event", root.optString("type", "chat"))
            if (eventType.isNotEmpty() &&
                !eventType.equals("chat", ignoreCase = true) &&
                !eventType.equals("WebcastChatMessage", ignoreCase = true)
            ) {
                return null
            }

            val sender = data.optString("nickname")
                .ifBlank { data.optString("uniqueId") }
                .ifBlank { data.optString("user", "Viewer") }

            val comment = data.optString("comment")
                .ifBlank { data.optString("message") }
                .ifBlank { data.optString("text") }

            if (comment.isBlank()) return null

            ChatMessage(
                platform = "TikTok",
                sender = sender,
                text = comment.trim(),
                isPrivileged = sender.equals(channelOwner, ignoreCase = true)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun sanitizeForTts(rawText: String, enableSpamFilter: Boolean): String {
        var cleaned = rawText
            .replace(Regex("""https?://\S+"""), "link")
            .trim()

        if (enableSpamFilter) {
            cleaned = cleaned.replace(Regex("""(.)\1{4,}"""), "$1$1$1")
            val words = cleaned.split(Regex("""\s+"""))
            val deduped = mutableListOf<String>()
            var lastWord = ""
            var repeatCount = 0
            for (word in words) {
                if (word.equals(lastWord, ignoreCase = true)) {
                    repeatCount++
                    if (repeatCount < 2) deduped.add(word)
                } else {
                    lastWord = word
                    repeatCount = 0
                    deduped.add(word)
                }
            }
            cleaned = deduped.joinToString(" ")
            if (cleaned.length > 140) {
                cleaned = cleaned.take(140) + "..."
            }
        }
        return cleaned
    }
}

````

**FILE 9: `VRTUAL/app/src/main/java/com/vrtualmilitia/vrtual/VoiceCommandManager.kt`**

**kotlin**

```
package com.vrtualmilitia.vrtual

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class VoiceCommandManager(
    private val context: Context,
    private val onStatus: (String) -> Unit,
    private val onCommandDetected: (String) -> Unit
) : RecognitionListener {

    private var speechService: SpeechService? = null
    private var model: Model? = null
    private var setupJob: Job? = null

    private val grammarJson = """["virtual tts on", "virtual tts off", "virtual skip", "virtual mute last", "[unk]"]"""
    private val modelUrl = "https://alphacephei.com"

    fun start(scope: CoroutineScope) {
        setupJob?.cancel()
        setupJob = scope.launch(Dispatchers.IO) {
            try {
                val modelDir = File(context.filesDir, "vosk-model-small-en-us-0.15")
                if (!modelDir.exists() || modelDir.listFiles().isNullOrEmpty()) {
                    onStatus("Downloading offline Vosk voice model (~40MB, one-time)...")
                    downloadAndUnzipModel()
                }
                onStatus("Initializing offline voice commands...")
                val loadedModel = Model(modelDir.absolutePath)
                model = loadedModel
                val recognizer = Recognizer(loadedModel, 16000.0f, grammarJson)
                speechService = SpeechService(recognizer, 16000.0f).apply {
                    startListening(this@VoiceCommandManager)
                }
                onStatus("Voice commands active ('Virtual TTS off/on/skip/mute last')")
            } catch (e: Exception) {
                Log.e("VRTUAL_VOICE", "Voice init failed", e)
                onStatus("Voice commands unavailable: ${e.message}")
            }
        }
    }

    private fun downloadAndUnzipModel() {
        val client = OkHttpClient()
        val request = Request.Builder().url(modelUrl).build()
        val zipFile = File(context.cacheDir, "vosk_model.zip")

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("Model download HTTP ${response.code}")
            response.body?.byteStream()?.use { input ->
                FileOutputStream(zipFile).use { output -> input.copyTo(output) }
            }
        }

        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(context.filesDir, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        zipFile.delete()
    }

    override fun onPartialResult(hypothesis: String?) = handleHypothesis(hypothesis)
    override fun onResult(hypothesis: String?) = handleHypothesis(hypothesis)
    override fun onFinalResult(hypothesis: String?) = handleHypothesis(hypothesis)

    private var lastTriggerMs = 0L

    private fun handleHypothesis(rawJson: String?) {
        if (rawJson.isNullOrBlank()) return
        val text = try {
            val obj = JSONObject(rawJson)
            obj.optString("text").ifBlank { obj.optString("partial") }
        } catch (_: Exception) {
            ""
        }.lowercase().trim()

        if (text.isBlank()) return
        val now = System.currentTimeMillis()
        if (now - lastTriggerMs < 2000L) return

        when {
            text.contains("virtual tts off") -> { lastTriggerMs = now; onCommandDetected("tts_off") }
            text.contains("virtual tts on") -> { lastTriggerMs = now; onCommandDetected("tts_on") }
            text.contains("virtual skip") -> { lastTriggerMs = now; onCommandDetected("skip") }
            text.contains("virtual mute last") -> { lastTriggerMs = now; onCommandDetected("mute_last") }
        }
    }

    override fun onError(exception: Exception?) {
        Log.e("VRTUAL_VOICE", "Vosk error", exception)
    }

    override fun onTimeout() {}

    fun stop() {
        setupJob?.cancel()
        try { speechService?.stop(); speechService?.shutdown() } catch (_: Exception) {}
        speechService = null
        try { model?.close() } catch (_: Exception) {}
        model = null
    }
}

```

Use code with caution.

**FILE 10: `VRTUAL/app/src/main/java/com/vrtualmilitia/vrtual/ChatForegroundService.kt`**

**kotlin**

```
package com.vrtualmilitia.vrtual

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.BatteryManager
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ChatForegroundService : Service(), TextToSpeech.OnInitListener {

    companion object {
        const val ACTION_START = "com.vrtualmilitia.vrtual.START"
        const val ACTION_STOP = "com.vrtualmilitia.vrtual.STOP"
        const val ACTION_TEST = "com.vrtualmilitia.vrtual.TEST"
        const val ACTION_STATUS_UPDATE = "com.vrtualmilitia.vrtual.STATUS"
        const val EXTRA_STATUS_TEXT = "status_text"
        const val EXTRA_IS_RUNNING = "is_running"

        private const val SERVICE_CHANNEL_ID = "vrtual_service_channel"
        private const val CHAT_CHANNEL_ID = "vrtual_chat_heads_up"
        private const val SERVICE_NOTIF_ID = 1001
        var isServiceRunning = false
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsEnabled = true

    private var twitchSocket: WebSocket? = null
    private var tiktokSocket: WebSocket? = null
    private var youtubeJob: Job? = null
    private var timerJob: Job? = null
    private var voiceManager: VoiceCommandManager? = null

    private val notifCounter = AtomicInteger(2000)
    private val ttsQueue = ConcurrentLinkedQueue<String>()
    private var isSpeaking = false

    private val userLastSpokeMs = ConcurrentHashMap<String, Long>()
    private val mutedUsers = ConcurrentHashMap.newKeySet<String>()
    private var lastSenderName: String = ""

    private var warnedBattery20 = false
    private var warnedBattery10 = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return
            val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("stream_timer", true)) return

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level < 0 || scale <= 0) return
            val pct = (level * 100) / scale

            if (pct <= 10 && !warnedBattery10) {
                warnedBattery10 = true
                postHeadsUpNotification("Quest Battery Critical", "Headset battery is at $pct%!")
                enqueueTts("Warning: Quest battery is at $pct percent.", bypassCooldown = true)
            } else if (pct <= 20 && !warnedBattery20) {
                warnedBattery20 = true
                postHeadsUpNotification("Quest Battery Low", "Headset battery is at $pct%.")
                enqueueTts("Heads up: Quest battery is at $pct percent.", bypassCooldown = true)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        tts = TextToSpeech(this, this)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
            tts?.setSpeechRate(prefs.getFloat("tts_rate", 1.05f))
            tts?.setPitch(prefs.getFloat("tts_pitch", 1.0f))
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) { isSpeaking = true }
                override fun onDone(utteranceId: String?) { isSpeaking = false; pumpNextTts() }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { isSpeaking = false; pumpNextTts() }
            })
            ttsReady = true
            pumpNextTts()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopAllConnections()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TEST -> {
                val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
                tts?.setSpeechRate(prefs.getFloat("tts_rate", 1.05f))
                tts?.setPitch(prefs.getFloat("tts_pitch", 1.0f))
                postHeadsUpNotification("[Twitch] VRtualMilitia", "Test pop-up! Chat relay & TTS are working.")
                enqueueTts("VRtualMilitia on Twitch says: Test pop-up! Chat relay and voice reader are working.", bypassCooldown = true)
                return START_NOT_STICKY
            }
            else -> {
                startForeground(SERVICE_NOTIF_ID, buildPersistentNotification("V.R.T.U.A.L. Active — Listening for chat"))
                isServiceRunning = true
                startConfiguredStreams()
            }
        }
        return START_STICKY
    }

    private fun startConfiguredStreams() {
        stopAllConnections()
        val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
        ttsEnabled = prefs.getBoolean("tts_enabled", true)
        tts?.setSpeechRate(prefs.getFloat("tts_rate", 1.05f))
        tts?.setPitch(prefs.getFloat("tts_pitch", 1.0f))

        val activeLabels = mutableListOf<String>()

        if (prefs.getBoolean("twitch_enabled", true)) {
            val channel = prefs.getString("twitch_channel", "vrtualmilitia")
                ?.trim()?.lowercase()?.removePrefix("#").orEmpty()
            if (channel.isNotEmpty()) {
                connectTwitch(channel)
                activeLabels.add("Twitch (#$channel)")
            }
        }

        if (prefs.getBoolean("youtube_enabled", false)) {
            val rawVideo = prefs.getString("youtube_video_id", "").orEmpty()
            val apiKey = prefs.getString("youtube_api_key", "").orEmpty().trim()
            val videoId = ChatParsers.extractYouTubeVideoId(rawVideo)
            if (videoId.isNotEmpty() && apiKey.isNotEmpty()) {
                startYouTubePolling(videoId, apiKey)
                activeLabels.add("YouTube ($videoId)")
            }
        }

        if (prefs.getBoolean("tiktok_enabled", false)) {
            val wsUrl = prefs.getString("tiktok_ws_url", "").orEmpty().trim()
            val user = prefs.getString("tiktok_user", "vrtualmilitia").orEmpty().trim()
            if (wsUrl.isNotEmpty()) {
                connectTikTokBridge(wsUrl, user)
                activeLabels.add("TikTok (@$user)")
            }
        }

        if (prefs.getBoolean("stream_timer", true)) startStreamTimer()

        if (prefs.getBoolean("voice_commands", false)) {
            voiceManager = VoiceCommandManager(
                context = this,
                onStatus = { msg -> broadcastStatus(msg, true) },
                onCommandDetected = { cmd -> handleControlCommand(cmd, "") }
            ).also { it.start(serviceScope) }
            activeLabels.add("Voice Mic")
        }

        val summary = if (activeLabels.isEmpty()) "Running (No platforms enabled)" else "Connected: ${activeLabels.joinToString(" | ")}"
        broadcastStatus(summary, true)
    }

    private fun connectTwitch(channel: String, attempt: Int = 0) {
        val request = Request.Builder().url("wss://irc-ws.chat.twitch.tv:443").build()
        twitchSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send("PASS SCHMOOPIIE")
                webSocket.send("NICK justinfan${(10000..99999).random()}")
                webSocket.send("CAP REQ :twitch.tv/tags")
                webSocket.send("JOIN #$channel")
                broadcastStatus("Twitch connected (#$channel)", true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                for (line in text.split("\r\n")) {
                    if (line.startsWith("PING")) {
                        webSocket.send(line.replace("PING", "PONG"))
                        continue
                    }
                    ChatParsers.parseTwitchIrcLine(line, channel)?.let { handleIncomingChat(it) }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = scheduleTwitchReconnect(channel, attempt)
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = scheduleTwitchReconnect(channel, attempt)
        })
    }


```

Use code with caution.

private fun scheduleTwitchReconnect(channel: String, attempt: Int) {\
if (!isServiceRunning) return\
serviceScope.launch {\
delay(minOf(30_000L, 2_000L \* (1 shl minOf(attempt, 4))))\
if (isServiceRunning) connectTwitch(channel, attempt + 1)\
}\
}

private fun startYouTubePolling(videoId: String, apiKey: String) {\
val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)\
val ownerName = prefs.getString("twitch_channel", "vrtualmilitia").orEmpty()

youtubeJob = serviceScope.launch {\
var liveChatId: String? = null\
var pageToken: String? = null

while (isActive && liveChatId == null) {\
try {\
val url = "googleapis.com"\
httpClient.newCall(Request.Builder().url(url).build()).execute().use { resp ->\
val items = JSONObject(resp.body?.string().orEmpty()).optJSONArray("items")\
if (items != null && items.length() > 0) {\
liveChatId = items.getJSONObject(0)\
.optJSONObject("liveStreamingDetails")\
?.optString("activeLiveChatId")\
?.takeIf { it.isNotBlank() }\
}\
}\
} catch (\_: Exception) {}\
if (liveChatId == null) {\
broadcastStatus("YouTube: Waiting for active live chat on $videoId...", true)\
delay(8000L)\
}\
}

broadcastStatus("YouTube Live Chat connected ($videoId)", true)\
var isFirstPoll = true

while (isActive && liveChatId != null) {\
var waitMs = 4000L\
try {\
val tokenParam = if (!pageToken.isNullOrBlank()) "&pageToken=$pageToken" else ""\
val url = "googleapis.com∂=snippet,authorDetails$tokenParam&key=$apiKey"\
httpClient.newCall(Request.Builder().url(url).build()).execute().use { resp ->\
val json = JSONObject(resp.body?.string().orEmpty())\
waitMs = maxOf(2500L, json.optLong("pollingIntervalMillis", 4000L))\
pageToken = json.optString("nextPageToken", pageToken ?: "")

val items = json.optJSONArray("items")\
if (!isFirstPoll && items != null) {\
for (i in 0 until items.length()) {\
val item = items.getJSONObject(i)\
val snippet = item.optJSONObject("snippet") ?: continue\
val author = item.optJSONObject("authorDetails") ?: continue\
val display = author.optString("displayName", "YouTube Viewer")\
val msg = snippet.optString("displayMessage", "")\
val isPrivileged = author.optBoolean("isChatOwner", false) ||\
author.optBoolean("isChatModerator", false) ||\
display.equals(ownerName, ignoreCase = true)

if (msg.isNotBlank()) handleIncomingChat(ChatMessage("YouTube", display, msg, isPrivileged))\
}\
}\
isFirstPoll = false\
}\
} catch (\_: Exception) {\
waitMs = 6000L\
}\
delay(waitMs)\
}\
}\
}

private fun connectTikTokBridge(wsUrl: String, ownerName: String, attempt: Int = 0) {\
val request = Request.Builder().url(wsUrl).build()\
tiktokSocket = httpClient.newWebSocket(request, object : WebSocketListener() {\
override fun onOpen(webSocket: WebSocket, response: Response) = broadcastStatus("TikTok Live bridge connected", true)\
override fun onMessage(webSocket: WebSocket, text: String) {\
ChatParsers.parseTikTokBridgeJson(text, ownerName)?.let { handleIncomingChat(it) }\
}\
override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = scheduleTikTokReconnect(wsUrl, ownerName, attempt)\
override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = scheduleTikTokReconnect(wsUrl, ownerName, attempt)\
})\
}

private fun scheduleTikTokReconnect(wsUrl: String, ownerName: String, attempt: Int) {\
if (!isServiceRunning) return\
serviceScope.launch {\
delay(minOf(30_000L, 3_000L \* (1 shl minOf(attempt, 4))))\
if (isServiceRunning) connectTikTokBridge(wsUrl, ownerName, attempt + 1)\
}\
}

private fun startStreamTimer() {\
timerJob = serviceScope.launch {\
var elapsedMinutes = 0\
while (isActive) {\
delay(30 \* 60 \* 1000L)\
elapsedMinutes += 30\
val hours = elapsedMinutes / 60\
val mins = elapsedMinutes % 60\
val label = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"\
postHeadsUpNotification("Stream Timer: $label Live", "Reminder: Check hydration & remind chat to follow!")\
}\
}\
}

private fun handleIncomingChat(msg: ChatMessage) {\
val lower = msg.text.lowercase().trim()\
if (msg.isPrivileged && lower.startsWith("!")) {\
when {\
lower == "!tts off" -> { handleControlCommand("tts_off", ""); return }\
lower == "!tts on" -> { handleControlCommand("tts_on", ""); return }\
lower == "!skip" -> { handleControlCommand("skip", ""); return }\
lower.startsWith("!mute ") -> { handleControlCommand("mute_user", lower.removePrefix("!mute ").trim().removePrefix("@")); return }\
}\
}

if (mutedUsers.contains(msg.sender.lowercase())) return\
lastSenderName = msg.sender

val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)\
if (prefs.getBoolean("notifs_enabled", true)) {\
postHeadsUpNotification("[${msg.platform}] ${msg.sender}", msg.text)\
}

if (ttsEnabled && prefs.getBoolean("tts_enabled", true)) {\
val cooldownSec = prefs.getInt("user_cooldown", 5)\
val now = System.currentTimeMillis()\
val lastTime = userLastSpokeMs[msg.sender.lowercase()] ?: 0L\
if (now - lastTime >= cooldownSec \* 1000L) {\
userLastSpokeMs[msg.sender.lowercase()] = now\
val cleanBody = ChatParsers.sanitizeForTts(msg.text, prefs.getBoolean("spam_filter", true))\
if (cleanBody.isNotBlank()) enqueueTts("${msg.sender} on ${msg.platform}: $cleanBody", bypassCooldown = false)\
}\
}\
}

private fun handleControlCommand(command: String, argument: String) {\
when (command) {\
"tts_off" -> {\
ttsEnabled = false; ttsQueue.clear(); tts?.stop(); isSpeaking = false\
playConfirmTone(); postHeadsUpNotification("V.R.T.U.A.L. Control", "Voice reader muted.")\
}\
"tts_on" -> {\
ttsEnabled = true; postHeadsUpNotification("V.R.T.U.A.L. Control", "Voice reader enabled.")\
enqueueTts("Voice reader enabled.", bypassCooldown = true)\
}\
"skip" -> { tts?.stop(); isSpeaking = false; pumpNextTts() }\
"mute_last" -> if (lastSenderName.isNotBlank()) {\
mutedUsers.add(lastSenderName.lowercase()); tts?.stop(); isSpeaking = false\
postHeadsUpNotification("V.R.T.U.A.L. Control", "Muted $lastSenderName for this session.")\
pumpNextTts()\
}\
"mute_user" -> if (argument.isNotBlank()) {\
mutedUsers.add(argument.lowercase())\
postHeadsUpNotification("V.R.T.U.A.L. Control", "Muted $argument for this session.")\
}\
}\
}

private fun enqueueTts(spokenText: String, bypassCooldown: Boolean) {\
if (!bypassCooldown) while (ttsQueue.size >= 3) ttsQueue.poll()\
ttsQueue.offer(spokenText)\
if (!isSpeaking) pumpNextTts()\
}

private fun pumpNextTts() {\
if (!ttsReady || isSpeaking) return\
val next = ttsQueue.poll() ?: return\
isSpeaking = true\
tts?.speak(next, TextToSpeech.QUEUE_ADD, null, "utt\_${System.nanoTime()}")\
}

private fun playConfirmTone() {\
try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60).startTone(ToneGenerator.TONE_PROP_ACK, 150) } catch (\_: Exception) {}\
}

private fun postHeadsUpNotification(title: String, body: String) {\
val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager\
val openIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)\
val notification = NotificationCompat.Builder(this, CHAT_CHANNEL_ID)\
.setSmallIcon(android.R.drawable.stat_notify_chat)\
.setContentTitle(title)\
.setContentText(body)\
.setStyle(NotificationCompat.BigTextStyle().bigText(body))\
.setPriority(NotificationCompat.PRIORITY_HIGH)\
.setCategory(NotificationCompat.CATEGORY_MESSAGE)\
.setDefaults(0)\
.setOnlyAlertOnce(false)\
.setAutoCancel(true)\
.setTimeoutAfter(4500L)\
.setContentIntent(openIntent)\
.build()\
manager.notify(notifCounter.incrementAndGet(), notification)\
}

private fun buildPersistentNotification(contentText: String): Notification {\
val openIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)\
return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)\
.setSmallIcon(android.R.drawable.ic_btn_speak_now)\
.setContentTitle("V.R.T.U.A.L. Chat Relay")\
.setContentText(contentText)\
.setOngoing(true)\
.setContentIntent(openIntent)\
.build()\
}

private fun createNotificationChannels() {\
val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager\
val serviceChannel = NotificationChannel(SERVICE_CHANNEL_ID, "V.R.T.U.A.L. Background Service", NotificationManager.IMPORTANCE_LOW)\
val chatChannel = NotificationChannel(CHAT_CHANNEL_ID, "Live Stream Chat Pop-Ups", NotificationManager.IMPORTANCE_HIGH).apply {\
description = "Silent heads-up chat alerts inside Quest 3"\
setSound(null, null)\
enableVibration(false)\
enableLights(false)\
}\
manager.createNotificationChannel(serviceChannel)\
manager.createNotificationChannel(chatChannel)\
}

private fun broadcastStatus(message: String, running: Boolean) {\
sendBroadcast(Intent(ACTION_STATUS_UPDATE).apply {\
setPackage(packageName)\
putExtra(EXTRA_STATUS_TEXT, message)\
putExtra(EXTRA_IS_RUNNING, running)\
})\
}

private fun stopAllConnections() {\
twitchSocket?.close(1000, "Stopped"); twitchSocket = null\
tiktokSocket?.close(1000, "Stopped"); tiktokSocket = null\
youtubeJob?.cancel(); youtubeJob = null\
timerJob?.cancel(); timerJob = null\
voiceManager?.stop(); voiceManager = null\
ttsQueue.clear(); tts?.stop(); isSpeaking = false\
}

override fun onDestroy() {\
isServiceRunning = false\
stopAllConnections()\
try { unregisterReceiver(batteryReceiver) } catch (\_: Exception) {}\
tts?.shutdown()\
serviceScope.cancel()\
broadcastStatus("Status: Stopped", false)\
super.onDestroy()\
}

override fun onBind(intent: Intent?): IBinder? = null\
}

````

### FILE 11: `VRTUAL/app/src/main/java/com/vrtualmilitia/vrtual/MainActivity.kt`
```kotlin
package com.vrtualmilitia.vrtual

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnToggleService: Button
    private lateinit var btnTestAlert: Button
    private lateinit var swNotifications: Switch
    private lateinit var swTts: Switch
    private lateinit var swSpamFilter: Switch
    private lateinit var swStreamTimer: Switch
    private lateinit var swVoiceCommands: Switch
    private lateinit var tvCooldownLabel: TextView
    private lateinit var sbCooldown: SeekBar
    private lateinit var tvRateLabel: TextView
    private lateinit var sbRate: SeekBar
    private lateinit var tvPitchLabel: TextView
    private lateinit var sbPitch: SeekBar
    private lateinit var swTwitch: Switch
    private lateinit var etTwitchChannel: EditText
    private lateinit var swYouTube: Switch
    private lateinit var etYouTubeVideoId: EditText
    private lateinit var etYouTubeApiKey: EditText
    private lateinit var swTikTok: Switch
    private lateinit var etTikTokUser: EditText
    private lateinit var etTikTokWsUrl: EditText

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        startChatService()
    }

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ChatForegroundService.ACTION_STATUS_UPDATE) return
            val text = intent.getStringExtra(ChatForegroundService.EXTRA_STATUS_TEXT) ?: return
            val running = intent.getBooleanExtra(ChatForegroundService.EXTRA_IS_RUNNING, false)
            tvStatus.text = text
            updateStartButtonState(running)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        loadSavedSettings()
        setupListeners()
        updateStartButtonState(ChatForegroundService.isServiceRunning)
    }

    private fun bindViews() {
        tvStatus = findViewById(R.id.tvStatus)
        btnToggleService = findViewById(R.id.btnToggleService)
        btnTestAlert = findViewById(R.id.btnTestAlert)
        swNotifications = findViewById(R.id.swNotifications)
        swTts = findViewById(R.id.swTts)
        swSpamFilter = findViewById(R.id.swSpamFilter)
        swStreamTimer = findViewById(R.id.swStreamTimer)
        swVoiceCommands = findViewById(R.id.swVoiceCommands)
        tvCooldownLabel = findViewById(R.id.tvCooldownLabel)
        sbCooldown = findViewById(R.id.sbCooldown)
        tvRateLabel = findViewById(R.id.tvRateLabel)
        sbRate = findViewById(R.id.sbRate)
        tvPitchLabel = findViewById(R.id.tvPitchLabel)
        sbPitch = findViewById(R.id.sbPitch)
        swTwitch = findViewById(R.id.swTwitch)
        etTwitchChannel = findViewById(R.id.etTwitchChannel)
        swYouTube = findViewById(R.id.swYouTube)
        etYouTubeVideoId = findViewById(R.id.etYouTubeVideoId)
        etYouTubeApiKey = findViewById(R.id.etYouTubeApiKey)
        swTikTok = findViewById(R.id.swTikTok)
        etTikTokUser = findViewById(R.id.etTikTokUser)
        etTikTokWsUrl = findViewById(R.id.etTikTokWsUrl)
    }

    private fun loadSavedSettings() {
        val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
        swNotifications.isChecked = prefs.getBoolean("notifs_enabled", true)
        swTts.isChecked = prefs.getBoolean("tts_enabled", true)
        swSpamFilter.isChecked = prefs.getBoolean("spam_filter", true)
        swStreamTimer.isChecked = prefs.getBoolean("stream_timer", true)
        swVoiceCommands.isChecked = prefs.getBoolean("voice_commands", false)

        val cooldown = prefs.getInt("user_cooldown", 5)
        sbCooldown.progress = cooldown
        tvCooldownLabel.text = "Per-User TTS Cooldown: ${cooldown}s"

        val rate = prefs.getFloat("tts_rate", 1.05f)
        sbRate.progress = ((rate - 0.5f) * 100).toInt().coerceIn(0, 150)
        tvRateLabel.text = String.format("TTS Speed: %.2fx", rate)

        val pitch = prefs.getFloat("tts_pitch", 1.0f)
        sbPitch.progress = ((pitch - 0.5f) * 100).toInt().coerceIn(0, 150)
        tvPitchLabel.text = String.format("TTS Pitch: %.2fx", pitch)

        swTwitch.isChecked = prefs.getBoolean("twitch_enabled", true)
        etTwitchChannel.setText(prefs.getString("twitch_channel", "vrtualmilitia"))
        swYouTube.isChecked = prefs.getBoolean("youtube_enabled", false)
        etYouTubeVideoId.setText(prefs.getString("youtube_video_id", ""))
        etYouTubeApiKey.setText(prefs.getString("youtube_api_key", ""))
        swTikTok.isChecked = prefs.getBoolean("tiktok_enabled", false)
        etTikTokUser.setText(prefs.getString("tiktok_user", "vrtualmilitia"))
        etTikTokWsUrl.setText(prefs.getString("tiktok_ws_url", ""))
    }

    private fun saveSettings() {
        val rate = 0.5f + (sbRate.progress / 100f)
        val pitch = 0.5f + (sbPitch.progress / 100f)
        getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE).edit()
            .putBoolean("notifs_enabled", swNotifications.isChecked)
            .putBoolean("tts_enabled", swTts.isChecked)
            .putBoolean("spam_filter", swSpamFilter.isChecked)
            .putBoolean("stream_timer", swStreamTimer.isChecked)
            .putBoolean("voice_commands", swVoiceCommands.isChecked)
            .putInt("user_cooldown", sbCooldown.progress)
            .putFloat("tts_rate", rate)
            .putFloat("tts_pitch", pitch)
            .putBoolean("twitch_enabled", swTwitch.isChecked)
            .putString("twitch_channel", etTwitchChannel.text.toString())
            .putBoolean("youtube_enabled", swYouTube.isChecked)
            .putString("youtube_video_id", etYouTubeVideoId.text.toString())
            .putString("youtube_api_key", etYouTubeApiKey.text.toString())
            .putBoolean("tiktok_enabled", swTikTok.isChecked)
            .putString("tiktok_user", etTikTokUser.text.toString())
            .putString("tiktok_ws_url", etTikTokWsUrl.text.toString())
            .apply()
    }

    private fun setupListeners() {
        sbCooldown.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { tvCooldownLabel.text = "Per-User TTS Cooldown: ${progress}s" }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        sbRate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { tvRateLabel.text = String.format("TTS Speed: %.2fx", 0.5f + (progress / 100f)) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        sbPitch.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { tvPitchLabel.text = String.format("TTS Pitch: %.2fx", 0.5f + (progress / 100f)) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        btnTestAlert.setOnClickListener { saveSettings(); requestPermissionsIfNeeded(runTestOnly = true) }
        btnToggleService.setOnClickListener {
            saveSettings()
            if (ChatForegroundService.isServiceRunning) {
                startService(Intent(this, ChatForegroundService::class.java).apply { action = ChatForegroundService.ACTION_STOP })
                updateStartButtonState(false)
            } else {
                requestPermissionsIfNeeded(runTestOnly = false)
            }
        }
    }

    private fun requestPermissionsIfNeeded(runTestOnly: Boolean) {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) needed.add(Manifest.permission.POST_NOTIFICATIONS)

        if (swVoiceCommands.isChecked &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) needed.add(Manifest.permission.RECORD_AUDIO)

        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
        else if (runTestOnly) startService(Intent(this, ChatForegroundService::class.java).apply { action = ChatForegroundService.ACTION_TEST })
        else startChatService()
    }

    private fun startChatService() {
        ContextCompat.startForegroundService(this, Intent(this, ChatForegroundService::class.java).apply { action = ChatForegroundService.ACTION_START })
        updateStartButtonState(true)
    }

    private fun updateStartButtonState(running: Boolean) {
        if (running) {
            btnToggleService.text = "STOP CHAT SERVICE"
            btnToggleService.setBackgroundColor(0xFFDA3633.toInt())
        } else {
            btnToggleService.text = "START CHAT SERVICE"

````

btnToggleService.setBackgroundColor(0xFF238636.toInt())\
}\
}

override fun onStart() {\
super.onStart()\
val filter = IntentFilter(ChatForegroundService.ACTION_STATUS_UPDATE)\
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED)\
else registerReceiver(statusReceiver, filter)\
}

override fun onStop() {\
super.onStop()\
try { unregisterReceiver(statusReceiver) } catch (\_: Exception) {}\
}\
}

````

### FILE 12: `VRTUAL/.github/workflows/build.yml`
```yaml
name: Build VRTUAL APK

on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.7'

      - name: Build Debug APK
        run: gradle assembleDebug

      - name: Upload V.R.T.U.A.L. APK
        uses: actions/upload-artifact@v4
        with:
          name: VRTUAL-debug-apk
          path: app/build/outputs/apk/debug/app-debug.apk

````

---

**INSTRUCTIONS FOR CLAUDE (COPY ENTIRE MESSAGE INCLUDING THIS SECTION)**

Use your Code Execution / bash environment to write all 12 files listed above verbatim to their exact paths inside a `VRTUAL/` directory (make sure `VRTUAL/.github/workflows/build.yml` is included), verify that all 12 files exist and are non-empty, and package the entire `VRTUAL/` folder into a single downloadable `VRTUAL.zip` file. Provide the direct download link for `VRTUAL.zip`.

Simply tap the main **Copy** icon at the bottom of this response to copy the entire message (all 12 clean code blocks + the Claude instructions at the bottom) and paste it directly into Claude. Once you download **`VRTUAL.zip`**, let me know if you want the quick walkthrough to **build the `.apk` on GitHub from your tablet**!