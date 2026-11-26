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
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.HttpUrl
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

        @Volatile
        var isServiceRunning = false
            private set
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private var tts: TextToSpeech? = null
    @Volatile private var ttsReady = false
    @Volatile private var ttsEnabled = true

    private var twitchSocket: WebSocket? = null
    private var tiktokSocket: WebSocket? = null
    private var youtubeJob: Job? = null
    private var timerJob: Job? = null
    private var voiceManager: VoiceCommandManager? = null

    private val notificationCounter = AtomicInteger(2000)
    private val ttsQueue = ConcurrentLinkedQueue<String>()
    @Volatile private var isSpeaking = false

    private val userLastSpokeMs = ConcurrentHashMap<String, Long>()
    private val mutedUsers = ConcurrentHashMap.newKeySet<String>()
    @Volatile private var lastSenderName = ""

    private var warnedBattery20 = false
    private var warnedBattery10 = false
    private var testStopJob: Job? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return
            val prefs = getSharedPreferences("vrtual_prefs", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("stream_timer", true)) return

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level < 0 || scale <= 0) return
            val percent = (level * 100) / scale

            if (percent <= 10 && !warnedBattery10) {
                warnedBattery10 = true
                postHeadsUpNotification("Quest Battery Critical", "Headset battery is at $percent%!")
                enqueueTts("Warning: Quest battery is at $percent percent.", bypassCooldown = true)
            } else if (percent <= 20 && !warnedBattery20) {
                warnedBattery20 = true
                postHeadsUpNotification("Quest Battery Low", "Headset battery is at $percent%.")
                enqueueTts("Heads up: Quest battery is at $percent percent.", bypassCooldown = true)
            } else if (percent > 20) {
                warnedBattery20 = false
                warnedBattery10 = false
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        tts = TextToSpeech(this, this)
        ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            broadcastStatus("TTS initialization failed. Check that Android has a speech engine installed.", isServiceRunning)
            return
        }

        tts?.language = Locale.US
        applyTtsSettings()
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }

            override fun onDone(utteranceId: String?) {
                isSpeaking = false
                pumpNextTts()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
                pumpNextTts()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                isSpeaking = false
                pumpNextTts()
            }
        })
        ttsReady = true
        pumpNextTts()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                isServiceRunning = false
                stopAllConnections()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf(startId)
                broadcastStatus("Status: Stopped", false)
                return START_NOT_STICKY
            }

            ACTION_TEST -> {
                startAsForeground(includeMicrophone = false, text = "V.R.T.U.A.L. test alert")
                applyTtsSettings()
                postHeadsUpNotification("[Twitch] VRtualMilitia", "Test pop-up! Chat relay and TTS are working.")
                enqueueTts(
                    "VRtualMilitia on Twitch says: Test pop-up! Chat relay and voice reader are working.",
                    bypassCooldown = true
                )
                testStopJob?.cancel()
                testStopJob = serviceScope.launch {
                    delay(7000L)
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf(startId)
                }
                return START_NOT_STICKY
            }

            else -> {
                isServiceRunning = true
                startAsForeground(
                    includeMicrophone = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
                        .getBoolean("voice_commands", false) &&
                        checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED,
                    text = "V.R.T.U.A.L. Active — Listening for chat"
                )
                startConfiguredStreams()
                return START_STICKY
            }
        }
    }

    private fun startAsForeground(includeMicrophone: Boolean, text: String) {
        var types = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC or
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        if (includeMicrophone) {
            types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        }
        ServiceCompat.startForeground(
            this,
            SERVICE_NOTIF_ID,
            buildPersistentNotification(text),
            types
        )
    }

    private fun applyTtsSettings() {
        val prefs = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
        tts?.setSpeechRate(prefs.getFloat("tts_rate", 1.05f))
        tts?.setPitch(prefs.getFloat("tts_pitch", 1.0f))
    }

    private fun startConfiguredStreams() {
        stopAllConnections()
        val prefs = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
        ttsEnabled = prefs.getBoolean("tts_enabled", true)
        applyTtsSettings()

        val activeLabels = mutableListOf<String>()

        if (prefs.getBoolean("twitch_enabled", true)) {
            val channel = prefs.getString("twitch_channel", "vrtualmilitia")
                .orEmpty().trim().lowercase().removePrefix("#")
            if (channel.isNotBlank()) {
                connectTwitch(channel)
                activeLabels.add("Twitch #$channel")
            }
        }

        if (prefs.getBoolean("youtube_enabled", false)) {
            val rawVideo = prefs.getString("youtube_video_id", "").orEmpty()
            val apiKey = prefs.getString("youtube_api_key", "").orEmpty().trim()
            val videoId = ChatParsers.extractYouTubeVideoId(rawVideo)
            if (videoId.isNotBlank() && apiKey.isNotBlank()) {
                startYouTubePolling(videoId, apiKey)
                activeLabels.add("YouTube")
            } else {
                broadcastStatus("YouTube enabled, but the video ID or API key is missing.", true)
            }
        }

        if (prefs.getBoolean("tiktok_enabled", false)) {
            val socketUrl = prefs.getString("tiktok_ws_url", "").orEmpty().trim()
            val user = prefs.getString("tiktok_user", "vrtualmilitia").orEmpty().trim().removePrefix("@")
            if (socketUrl.startsWith("wss://") || socketUrl.startsWith("ws://")) {
                connectTikTokBridge(socketUrl, user)
                activeLabels.add("TikTok bridge")
            } else {
                broadcastStatus("TikTok enabled, but a valid ws:// or wss:// bridge URL is required.", true)
            }
        }

        if (prefs.getBoolean("stream_timer", true)) {
            startStreamTimer()
        }

        if (prefs.getBoolean("voice_commands", false)) {
            voiceManager = VoiceCommandManager(
                context = this,
                onStatus = { message -> broadcastStatus(message, true) },
                onCommandDetected = { command -> handleControlCommand(command, "") }
            ).also { it.start(serviceScope) }
            activeLabels.add("Voice commands")
        }

        val summary = if (activeLabels.isEmpty()) {
            "Running — no chat platforms enabled"
        } else {
            "Running — starting ${activeLabels.joinToString()}"
        }
        broadcastStatus(summary, true)
    }

    private fun connectTwitch(channel: String, attempt: Int = 0) {
        val request = Request.Builder()
            .url("wss://irc-ws.chat.twitch.tv:443")
            .build()

        twitchSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send("PASS SCHMOOPIIE")
                webSocket.send("NICK justinfan${(10000..99999).random()}")
                webSocket.send("CAP REQ :twitch.tv/tags")
                webSocket.send("JOIN #$channel")
                broadcastStatus("Twitch connected (#$channel)", true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                text.lineSequence().filter { it.isNotBlank() }.forEach { line ->
                    if (line.startsWith("PING")) {
                        webSocket.send(line.replaceFirst("PING", "PONG"))
                    } else {
                        ChatParsers.parseTwitchIrcLine(line, channel)?.let(::handleIncomingChat)
                    }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                scheduleTwitchReconnect(channel, attempt)
            }

            override fun onFailure(webSocket: WebSocket, error: Throwable, response: Response?) {
                Log.w("VRTUAL", "Twitch websocket failed", error)
                scheduleTwitchReconnect(channel, attempt)
            }
        })
    }

    private fun scheduleTwitchReconnect(channel: String, attempt: Int) {
        if (!isServiceRunning) return
        serviceScope.launch {
            delay(minOf(30_000L, 2_000L * (1 shl attempt.coerceAtMost(4))))
            if (isServiceRunning) connectTwitch(channel, attempt + 1)
        }
    }

    private fun startYouTubePolling(videoId: String, apiKey: String) {
        val ownerName = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
            .getString("twitch_channel", "vrtualmilitia").orEmpty()

        youtubeJob = serviceScope.launch {
            var liveChatId: String? = null
            var pageToken: String? = null

            while (isActive && liveChatId == null) {
                try {
                    val detailsUrl = HttpUrl.Builder()
                        .scheme("https")
                        .host("www.googleapis.com")
                        .addPathSegments("youtube/v3/videos")
                        .addQueryParameter("part", "liveStreamingDetails")
                        .addQueryParameter("id", videoId)
                        .addQueryParameter("key", apiKey)
                        .build()

                    val details = executeJson(detailsUrl.toString())
                    val items = details.optJSONArray("items")
                    if (items != null && items.length() > 0) {
                        liveChatId = items.getJSONObject(0)
                            .optJSONObject("liveStreamingDetails")
                            ?.optString("activeLiveChatId")
                            ?.takeIf { it.isNotBlank() }
                    }
                } catch (error: Exception) {
                    Log.w("VRTUAL", "YouTube live-chat discovery failed", error)
                }

                if (liveChatId == null) {
                    broadcastStatus("YouTube: waiting for an active live chat on $videoId", true)
                    delay(10_000L)
                }
            }

            val chatId = liveChatId ?: return@launch
            broadcastStatus("YouTube Live Chat connected", true)

            while (isActive) {
                var waitMs = 5_000L
                try {
                    val builder = HttpUrl.Builder()
                        .scheme("https")
                        .host("www.googleapis.com")
                        .addPathSegments("youtube/v3/liveChat/messages")
                        .addQueryParameter("part", "snippet,authorDetails")
                        .addQueryParameter("liveChatId", chatId)
                        .addQueryParameter("key", apiKey)
                    if (!pageToken.isNullOrBlank()) {
                        builder.addQueryParameter("pageToken", pageToken)
                    }

                    val response = executeJson(builder.build().toString())
                    waitMs = response.optLong("pollingIntervalMillis", 5000L).coerceIn(2500L, 60_000L)
                    val nextToken = response.optString("nextPageToken").takeIf { it.isNotBlank() }
                    if (nextToken != null) pageToken = nextToken

                    val items = response.optJSONArray("items")
                    if (items != null) {
                        for (index in 0 until items.length()) {
                            val item = items.optJSONObject(index) ?: continue
                            val snippet = item.optJSONObject("snippet") ?: continue
                            val author = item.optJSONObject("authorDetails") ?: continue
                            val sender = author.optString("displayName", "YouTube Viewer")
                            val message = snippet.optString("displayMessage")
                            val privileged = author.optBoolean("isChatOwner") ||
                                author.optBoolean("isChatModerator") ||
                                author.optBoolean("isChatSponsor") ||
                                sender.equals(ownerName, ignoreCase = true)
                            if (message.isNotBlank()) {
                                handleIncomingChat(ChatMessage("YouTube", sender, message, privileged))
                            }
                        }
                    }
                } catch (error: Exception) {
                    Log.w("VRTUAL", "YouTube chat poll failed", error)
                    waitMs = 8_000L
                }
                delay(waitMs)
            }
        }
    }

    private fun executeJson(url: String): JSONObject {
        val request = Request.Builder().url(url).get().build()
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = try {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                } catch (_: Exception) {
                    null
                }
                throw IllegalStateException("YouTube API HTTP ${response.code}: ${detail ?: body.take(160)}")
            }
            return JSONObject(body)
        }
    }

    private fun connectTikTokBridge(socketUrl: String, ownerName: String, attempt: Int = 0) {
        val request = try {
            Request.Builder().url(socketUrl).build()
        } catch (error: Exception) {
            broadcastStatus("TikTok bridge URL is invalid: ${error.message}", true)
            return
        }

        tiktokSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                broadcastStatus("TikTok Live bridge connected", true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                ChatParsers.parseTikTokBridgeJson(text, ownerName)?.let(::handleIncomingChat)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                scheduleTikTokReconnect(socketUrl, ownerName, attempt)
            }

            override fun onFailure(webSocket: WebSocket, error: Throwable, response: Response?) {
                Log.w("VRTUAL", "TikTok websocket failed", error)
                scheduleTikTokReconnect(socketUrl, ownerName, attempt)
            }
        })
    }

    private fun scheduleTikTokReconnect(socketUrl: String, ownerName: String, attempt: Int) {
        if (!isServiceRunning) return
        serviceScope.launch {
            delay(minOf(30_000L, 3_000L * (1 shl attempt.coerceAtMost(4))))
            if (isServiceRunning) connectTikTokBridge(socketUrl, ownerName, attempt + 1)
        }
    }

    private fun startStreamTimer() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            var elapsedMinutes = 0
            while (isActive) {
                delay(30 * 60 * 1000L)
                elapsedMinutes += 30
                val elapsed = if (elapsedMinutes >= 60) {
                    "${elapsedMinutes / 60}h ${elapsedMinutes % 60}m"
                } else {
                    "${elapsedMinutes}m"
                }
                postHeadsUpNotification("Stream Timer: $elapsed live", "Reminder: hydrate and check in with chat.")
            }
        }
    }

    private fun handleIncomingChat(message: ChatMessage) {
        val normalized = message.text.lowercase().trim()
        if (message.isPrivileged && normalized.startsWith("!")) {
            when {
                normalized == "!tts off" -> {
                    handleControlCommand("tts_off", "")
                    return
                }
                normalized == "!tts on" -> {
                    handleControlCommand("tts_on", "")
                    return
                }
                normalized == "!skip" -> {
                    handleControlCommand("skip", "")
                    return
                }
                normalized == "!mute last" -> {
                    handleControlCommand("mute_last", "")
                    return
                }
                normalized.startsWith("!mute ") -> {
                    handleControlCommand("mute_user", normalized.removePrefix("!mute ").trim().removePrefix("@"))
                    return
                }
            }
        }

        if (mutedUsers.contains(message.sender.lowercase())) return
        lastSenderName = message.sender

        val prefs = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("notifs_enabled", true)) {
            postHeadsUpNotification("[${message.platform}] ${message.sender}", message.text)
        }

        if (ttsEnabled) {
            val cooldownSeconds = prefs.getInt("user_cooldown", 5).coerceIn(0, 30)
            val now = System.currentTimeMillis()
            val key = message.sender.lowercase()
            val previous = userLastSpokeMs[key] ?: 0L
            if (now - previous >= cooldownSeconds * 1000L) {
                userLastSpokeMs[key] = now
                val cleanText = ChatParsers.sanitizeForTts(
                    message.text,
                    prefs.getBoolean("spam_filter", true)
                )
                if (cleanText.isNotBlank()) {
                    enqueueTts("${message.sender} on ${message.platform}: $cleanText", bypassCooldown = false)
                }
            }
        }
    }

    private fun handleControlCommand(command: String, argument: String) {
        when (command) {
            "tts_off" -> {
                ttsEnabled = false
                ttsQueue.clear()
                tts?.stop()
                isSpeaking = false
                playConfirmTone()
                postHeadsUpNotification("V.R.T.U.A.L. Control", "Voice reader muted.")
            }

            "tts_on" -> {
                ttsEnabled = true
                postHeadsUpNotification("V.R.T.U.A.L. Control", "Voice reader enabled.")
                enqueueTts("Voice reader enabled.", bypassCooldown = true)
            }

            "skip" -> {
                tts?.stop()
                isSpeaking = false
                pumpNextTts()
            }

            "mute_last" -> {
                val sender = lastSenderName
                if (sender.isNotBlank()) {
                    mutedUsers.add(sender.lowercase())
                    tts?.stop()
                    isSpeaking = false
                    postHeadsUpNotification("V.R.T.U.A.L. Control", "Muted $sender for this session.")
                    pumpNextTts()
                }
            }

            "mute_user" -> {
                if (argument.isNotBlank()) {
                    mutedUsers.add(argument.lowercase())
                    postHeadsUpNotification("V.R.T.U.A.L. Control", "Muted $argument for this session.")
                }
            }
        }
    }

    private fun enqueueTts(text: String, bypassCooldown: Boolean) {
        if (!bypassCooldown) {
            while (ttsQueue.size >= 3) ttsQueue.poll()
        }
        ttsQueue.offer(text)
        pumpNextTts()
    }

    private fun pumpNextTts() {
        if (!ttsReady || isSpeaking || !ttsEnabled && ttsQueue.isEmpty()) return
        val next = ttsQueue.poll() ?: return
        isSpeaking = true
        val result = tts?.speak(next, TextToSpeech.QUEUE_FLUSH, null, "vrtual-${System.nanoTime()}")
        if (result == TextToSpeech.ERROR) {
            isSpeaking = false
        }
    }

    private fun playConfirmTone() {
        try {
            ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60)
                .startTone(ToneGenerator.TONE_PROP_ACK, 150)
        } catch (_: Exception) {
        }
    }

    private fun postHeadsUpNotification(title: String, body: String) {
        val prefs = getSharedPreferences("vrtual_prefs", MODE_PRIVATE)
        if (!prefs.getBoolean("notifs_enabled", true) && title.startsWith("[")) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(this, CHAT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(0)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setTimeoutAfter(6000L)
            .setContentIntent(openIntent)
            .build()

        try {
            manager.notify(notificationCounter.incrementAndGet(), notification)
        } catch (error: SecurityException) {
            Log.w("VRTUAL", "Notification permission not granted", error)
        }
    }

    private fun buildPersistentNotification(contentText: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("V.R.T.U.A.L. Chat Relay")
            .setContentText(contentText)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val serviceChannel = NotificationChannel(
            SERVICE_CHANNEL_ID,
            "V.R.T.U.A.L. Background Service",
            NotificationManager.IMPORTANCE_LOW
        )
        val chatChannel = NotificationChannel(
            CHAT_CHANNEL_ID,
            "Live Stream Chat Pop-Ups",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Silent heads-up chat alerts"
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
        }
        manager.createNotificationChannel(serviceChannel)
        manager.createNotificationChannel(chatChannel)
    }

    private fun broadcastStatus(message: String, running: Boolean) {
        sendBroadcast(Intent(ACTION_STATUS_UPDATE).apply {
            setPackage(packageName)
            putExtra(EXTRA_STATUS_TEXT, message)
            putExtra(EXTRA_IS_RUNNING, running)
        })
    }

    private fun stopAllConnections() {
        twitchSocket?.close(1000, "Stopped")
        twitchSocket = null
        tiktokSocket?.close(1000, "Stopped")
        tiktokSocket = null
        youtubeJob?.cancel()
        youtubeJob = null
        timerJob?.cancel()
        timerJob = null
        voiceManager?.stop()
        voiceManager = null
        ttsQueue.clear()
        tts?.stop()
        isSpeaking = false
    }

    override fun onDestroy() {
        isServiceRunning = false
        testStopJob?.cancel()
        stopAllConnections()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {
        }
        tts?.shutdown()
        tts = null
        httpClient.dispatcher.executorService.shutdown()
        httpClient.connectionPool.evictAll()
        serviceScope.cancel()
        broadcastStatus("Status: Stopped", false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
