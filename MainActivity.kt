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

    private var receiverRegistered = false
    private var pendingActionIsTest = false

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            val micGranted = results[Manifest.permission.RECORD_AUDIO] ?: hasPermission(Manifest.permission.RECORD_AUDIO)
            if (!pendingActionIsTest && swVoiceCommands.isChecked && !micGranted) {
                swVoiceCommands.isChecked = false
                saveSettings()
                tvStatus.text = "Microphone permission denied. Voice commands were turned off."
            }
            continuePendingAction()
        }

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ChatForegroundService.ACTION_STATUS_UPDATE) return
            tvStatus.text = intent.getStringExtra(ChatForegroundService.EXTRA_STATUS_TEXT) ?: "Status unavailable"
            val running = intent.getBooleanExtra(ChatForegroundService.EXTRA_IS_RUNNING, false)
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

        val cooldown = prefs.getInt("user_cooldown", 5).coerceIn(0, 30)
        sbCooldown.progress = cooldown
        tvCooldownLabel.text = "Per-User TTS Cooldown: ${cooldown}s"

        val rate = prefs.getFloat("tts_rate", 1.05f).coerceIn(0.5f, 2.0f)
        sbRate.progress = ((rate - 0.5f) * 100).toInt().coerceIn(0, 150)
        tvRateLabel.text = String.format("TTS Speed: %.2fx", rate)

        val pitch = prefs.getFloat("tts_pitch", 1.0f).coerceIn(0.5f, 2.0f)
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
            .putString("twitch_channel", etTwitchChannel.text.toString().trim())
            .putBoolean("youtube_enabled", swYouTube.isChecked)
            .putString("youtube_video_id", etYouTubeVideoId.text.toString().trim())
            .putString("youtube_api_key", etYouTubeApiKey.text.toString().trim())
            .putBoolean("tiktok_enabled", swTikTok.isChecked)
            .putString("tiktok_user", etTikTokUser.text.toString().trim())
            .putString("tiktok_ws_url", etTikTokWsUrl.text.toString().trim())
            .apply()
    }

    private fun setupListeners() {
        sbCooldown.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvCooldownLabel.text = "Per-User TTS Cooldown: ${progress}s"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        sbRate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvRateLabel.text = String.format("TTS Speed: %.2fx", 0.5f + progress / 100f)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        sbPitch.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvPitchLabel.text = String.format("TTS Pitch: %.2fx", 0.5f + progress / 100f)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        btnTestAlert.setOnClickListener {
            saveSettings()
            requestPermissionsAndRun(testOnly = true)
        }

        btnToggleService.setOnClickListener {
            if (ChatForegroundService.isServiceRunning) {
                startService(Intent(this, ChatForegroundService::class.java).apply {
                    action = ChatForegroundService.ACTION_STOP
                })
                updateStartButtonState(false)
                tvStatus.text = "Status: Stopping..."
            } else {
                saveSettings()
                requestPermissionsAndRun(testOnly = false)
            }
        }
    }

    private fun requestPermissionsAndRun(testOnly: Boolean) {
        pendingActionIsTest = testOnly
        val needed = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (!testOnly && swVoiceCommands.isChecked &&
            !hasPermission(Manifest.permission.RECORD_AUDIO)
        ) {
            needed.add(Manifest.permission.RECORD_AUDIO)
        }

        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            continuePendingAction()
        }
    }

    private fun continuePendingAction() {
        if (pendingActionIsTest) {
            ContextCompat.startForegroundService(
                this,
                Intent(this, ChatForegroundService::class.java).apply {
                    action = ChatForegroundService.ACTION_TEST
                }
            )
            tvStatus.text = "Status: Sending test alert..."
        } else {
            ContextCompat.startForegroundService(
                this,
                Intent(this, ChatForegroundService::class.java).apply {
                    action = ChatForegroundService.ACTION_START
                }
            )
            tvStatus.text = "Status: Starting chat service..."
            updateStartButtonState(true)
        }
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun updateStartButtonState(running: Boolean) {
        if (running) {
            btnToggleService.text = "STOP CHAT SERVICE"
            btnToggleService.setBackgroundColor(0xFFDA3633.toInt())
        } else {
            btnToggleService.text = "START CHAT SERVICE"
            btnToggleService.setBackgroundColor(0xFF238636.toInt())
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(ChatForegroundService.ACTION_STATUS_UPDATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(statusReceiver, filter)
        }
        receiverRegistered = true
    }

    override fun onStop() {
        if (receiverRegistered) {
            try {
                unregisterReceiver(statusReceiver)
            } catch (_: Exception) {
            }
            receiverRegistered = false
        }
        super.onStop()
    }
}
