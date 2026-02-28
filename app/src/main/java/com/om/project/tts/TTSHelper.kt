package com.om.project.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper class that wraps the Android [TextToSpeech] engine.
 *
 * Handles initialization lifecycle and exposes a simple [speak] method.
 * Language is set to a generic locale that supports Hindi-style Hinglish text
 * (device default or English since TTS reads Latin script).
 */
@Singleton
class TTSHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var tts: TextToSpeech? = null
    private var isReady = false

    // Queue of messages waiting for the engine to initialize
    private val pendingMessages = mutableListOf<String>()

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Use HINDI locale if available, otherwise fallback to device default
                val result = tts?.setLanguage(Locale("hi", "IN"))
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Fallback to English
                    tts?.language = Locale.ENGLISH
                }

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {}
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        Log.e("TTSHelper", "TTS error for utterance: $utteranceId")
                    }
                })

                isReady = true

                // Flush pending messages
                pendingMessages.forEach { speakNow(it) }
                pendingMessages.clear()
            } else {
                Log.e("TTSHelper", "TTS initialization failed with status: $status")
            }
        }
    }

    /**
     * Speak the given [text] aloud.
     * If the TTS engine is not yet ready, the message is queued.
     */
    fun speak(text: String) {
        if (isReady) {
            speakNow(text)
        } else {
            pendingMessages.add(text)
        }
    }

    private fun speakNow(text: String) {
        tts?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "alarm_utterance_${System.currentTimeMillis()}"
        )
    }

    /** Stop any ongoing speech. */
    fun stop() {
        tts?.stop()
    }

    /** Release TTS resources. Call this when the hosting Service is destroyed. */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
