package com.example.util

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class SpiritualAudioHelper(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingUtterance: Pair<String, Locale>? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeSpeakingTag = MutableStateFlow<String?>(null)
    val activeSpeakingTag: StateFlow<String?> = _activeSpeakingTag.asStateFlow()

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 45)
    } catch (_: Exception) {
        null
    }

    init {
        tts = TextToSpeech(appContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeSpeakingTag.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeSpeakingTag.value = null
                    }
                })
                pendingUtterance?.let { (text, locale) ->
                    pendingUtterance = null
                    speak(text, locale)
                }
            }
        }
    }

    fun speak(text: String, locale: Locale = Locale("hi", "IN"), tag: String? = null) {
        if (text.isBlank()) return
        if (!ttsReady) {
            pendingUtterance = text to locale
            return
        }
        val engine = tts ?: return
        val availability = engine.isLanguageAvailable(locale)
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = locale
        } else {
            engine.language = Locale.US
        }
        engine.setSpeechRate(0.92f)
        _activeSpeakingTag.value = tag
        _isSpeaking.value = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        _activeSpeakingTag.value = null
    }

    fun playBeadTick(completedMala: Boolean = false) {
        try {
            if (completedMala) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
            } else {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            }
        } catch (_: Exception) {
        }
    }

    fun vibrateBead(completedMala: Boolean = false) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (completedMala) {
                    vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 70, 60, 120), -1))
                } else {
                    vibrator.vibrate(VibrationEffect.createOneShot(24L, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (completedMala) 140L else 24L)
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        }
    }
}

fun shareSpiritualText(context: Context, title: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, title)
    context.startActivity(chooser)
}
