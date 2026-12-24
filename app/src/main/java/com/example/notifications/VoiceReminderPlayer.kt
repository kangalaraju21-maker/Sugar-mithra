package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.PinPreferences
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.CountryMode
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Plays an audible chime + localized TextToSpeech voice reminder reliably
 * from BroadcastReceivers (using a short WakeLock and bounded timeout).
 */
object VoiceReminderPlayer {
    private const val TAG = "VoiceReminderPlayer"

    fun playReminderAlert(
        context: Context,
        primaryText: String,
        fallbackEnText: String,
        language: AppLanguage,
        countryMode: CountryMode = runCatching { PinPreferences(context).getCountryMode() }.getOrDefault(CountryMode.INDIA),
        playChimeFirst: Boolean = true,
        maxDurationMs: Long = 8500L
    ) {
        val appContext = context.applicationContext
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "velacare:voice_reminder")?.apply {
                setReferenceCounted(false)
                acquire(maxDurationMs + 2500L)
            }
        }.getOrNull()

        var tts: TextToSpeech? = null
        try {
            if (playChimeFirst) {
                playShortChime(appContext)
            }

            val initLatch = CountDownLatch(1)
            val initSuccess = AtomicBoolean(false)

            tts = TextToSpeech(appContext) { status ->
                initSuccess.set(status == TextToSpeech.SUCCESS)
                initLatch.countDown()
            }

            val initialized = initLatch.await(3000L, TimeUnit.MILLISECONDS)
            if (!initialized || !initSuccess.get()) {
                Log.w(TAG, "TTS init failed or timed out (initialized=$initialized)")
                return
            }

            val engine = tts
            runCatching {
                val alarmAudio = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                engine.setAudioAttributes(alarmAudio)
                engine.setSpeechRate(0.90f)
            }

            val textToSpeak = selectBestLocaleAndText(engine, language, countryMode, primaryText, fallbackEnText)
            if (textToSpeak.isBlank()) return

            val doneLatch = CountDownLatch(1)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    doneLatch.countDown()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    doneLatch.countDown()
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    doneLatch.countDown()
                }
            })

            val speakStatus = engine.speak(
                textToSpeak,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "velacare_alarm_${System.currentTimeMillis()}"
            )
            if (speakStatus == TextToSpeech.SUCCESS) {
                doneLatch.await(maxDurationMs, TimeUnit.MILLISECONDS)
            } else {
                Log.w(TAG, "TTS speak returned error code: $speakStatus")
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Voice reminder playback error", t)
        } finally {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            runCatching {
                if (wakeLock?.isHeld == true) {
                    wakeLock.release()
                }
            }
        }
    }

    private fun selectBestLocaleAndText(
        engine: TextToSpeech,
        language: AppLanguage,
        countryMode: CountryMode,
        primaryText: String,
        fallbackEnText: String
    ): String {
        val candidates = AppStrings.buildVoiceCandidates(
            language = language,
            countryMode = countryMode,
            primaryText = primaryText,
            fallbackEnText = fallbackEnText
        )

        for ((locale, text) in candidates) {
            val availability = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (res >= TextToSpeech.LANG_AVAILABLE) {
                    return text
                }
            }
        }
        return fallbackEnText.ifBlank { primaryText }
    }

    private fun playShortChime(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: return
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
            Thread.sleep(1100L)
            ringtone.stop()
        }
    }
}
