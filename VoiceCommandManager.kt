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
    private var recognizer: Recognizer? = null
    private var setupJob: Job? = null
    @Volatile private var lastTriggerMs = 0L

    private val grammarJson =
        """["virtual tts on", "virtual tts off", "virtual skip", "virtual mute last", "[unk]"]"""

    private val modelUrl =
        "https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip"

    fun start(scope: CoroutineScope) {
        setupJob?.cancel()
        setupJob = scope.launch(Dispatchers.IO) {
            try {
                val modelDir = File(context.filesDir, "vosk-model-small-en-us-0.15")
                if (!File(modelDir, "am").exists()) {
                    onStatus("Downloading offline voice model (one-time download)...")
                    downloadAndUnzipModel(modelDir)
                }

                onStatus("Loading offline voice recognition...")
                val loadedModel = Model(modelDir.absolutePath)
                model = loadedModel
                val loadedRecognizer = Recognizer(loadedModel, 16000.0f, grammarJson)
                recognizer = loadedRecognizer
                speechService = SpeechService(loadedRecognizer, 16000.0f).also {
                    it.startListening(this@VoiceCommandManager)
                }
                onStatus("Voice commands active: say “Virtual TTS off/on”, “Virtual skip”, or “Virtual mute last”.")
            } catch (error: Exception) {
                Log.e("VRTUAL_VOICE", "Voice initialization failed", error)
                onStatus("Voice commands unavailable: ${error.message ?: "unknown error"}")
            }
        }
    }

    private fun downloadAndUnzipModel(modelDir: File) {
        val zipFile = File(context.cacheDir, "vosk-model-small-en-us-0.15.zip")
        val request = Request.Builder().url(modelUrl).build()
        OkHttpClient().newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Vosk model download failed (HTTP ${response.code})")
            }
            val body = response.body ?: throw IllegalStateException("Vosk model download was empty")
            body.byteStream().use { input ->
                FileOutputStream(zipFile).use { output -> input.copyTo(output) }
            }
        }

        val root = context.filesDir.canonicalFile
        ZipInputStream(zipFile.inputStream().buffered()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val output = File(context.filesDir, entry.name).canonicalFile
                require(output.path.startsWith(root.path + File.separator)) {
                    "Unsafe path in Vosk model archive"
                }
                if (entry.isDirectory) {
                    output.mkdirs()
                } else {
                    output.parentFile?.mkdirs()
                    FileOutputStream(output).use { zip.copyTo(it) }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        zipFile.delete()
        if (!File(modelDir, "am").exists()) {
            throw IllegalStateException("Downloaded Vosk archive did not contain the expected model folder")
        }
    }

    override fun onPartialResult(hypothesis: String?) = handleHypothesis(hypothesis)
    override fun onResult(hypothesis: String?) = handleHypothesis(hypothesis)
    override fun onFinalResult(hypothesis: String?) = handleHypothesis(hypothesis)

    private fun handleHypothesis(rawJson: String?) {
        if (rawJson.isNullOrBlank()) return
        val recognized = try {
            val json = JSONObject(rawJson)
            json.optString("text").ifBlank { json.optString("partial") }
        } catch (_: Exception) {
            ""
        }.lowercase().trim()

        if (recognized.isBlank()) return
        val now = System.currentTimeMillis()
        if (now - lastTriggerMs < 2200L) return

        val command = when {
            recognized.contains("virtual tts off") -> "tts_off"
            recognized.contains("virtual tts on") -> "tts_on"
            recognized.contains("virtual skip") -> "skip"
            recognized.contains("virtual mute last") -> "mute_last"
            else -> null
        }

        if (command != null) {
            lastTriggerMs = now
            onCommandDetected(command)
        }
    }

    override fun onError(exception: Exception?) {
        Log.e("VRTUAL_VOICE", "Vosk recognition error", exception)
        onStatus("Voice recognition error: ${exception?.message ?: "unknown"}")
    }

    override fun onTimeout() {
        // SpeechService can time out during silence; it remains available for the next utterance.
    }

    fun stop() {
        setupJob?.cancel()
        try {
            speechService?.stop()
            speechService?.shutdown()
        } catch (_: Exception) {
        }
        speechService = null
        try {
            recognizer?.close()
        } catch (_: Exception) {
        }
        recognizer = null
        try {
            model?.close()
        } catch (_: Exception) {
        }
        model = null
    }
}
