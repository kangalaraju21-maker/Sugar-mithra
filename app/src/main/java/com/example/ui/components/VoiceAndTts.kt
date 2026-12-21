package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.CardTeal
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SurfaceWhite
import com.example.utils.TeluguSpeechParser
import java.util.Locale

@Composable
fun VoiceNumberButton(
    modifier: Modifier = Modifier,
    accentColor: Color = CardTeal,
    onNumbersRecognized: (List<Int>) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    fun startListeningNow() {
        if (recognizer == null) {
            onError("వాయిస్ ఫీచర్ ఈ ఫోన్‌లో అందుబాటులో లేదు / Voice input is unavailable on this device")
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() { isListening = true }
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                onError("మళ్లీ మాట్లాడండి / Could not hear a number. Try again or use keypad.")
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                val numbers = TeluguSpeechParser.extractNumbers(matches)
                if (numbers.isNotEmpty()) {
                    onNumbersRecognized(numbers)
                } else {
                    onError("నంబరు వినిపించలేదు. ఉదా: \"180\" / No number heard. Try saying \"180\".")
                }
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        runCatching {
            isListening = true
            recognizer.startListening(intent)
        }.onFailure {
            isListening = false
            onError("వాయిస్ ప్రారంభం కాలేదు / Could not start voice input.")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListeningNow()
        } else {
            onError("మైక్రోఫోన్ అనుమతి అవసరం / Microphone permission is needed for voice input.")
        }
    }

    Button(
        onClick = {
            if (isListening) {
                runCatching { recognizer?.stopListening() }
                isListening = false
            } else {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) {
                    startListeningNow()
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .testTag("voice_input_button"),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isListening) EmergencyCrimson else accentColor,
            contentColor = SurfaceWhite
        ),
        border = BorderStroke(2.dp, if (isListening) Color.Yellow else Color.Transparent)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = if (isListening) "ఆపండి / Stop" else "మాట్లాడండి / Speak",
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isListening) "వింటున్నాను... / Listening..." else "మాట్లాడండి / Speak (te-IN)",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun rememberEmergencySpeaker(): (teText: String, enText: String) -> Unit {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val teLocale = Locale("te", "IN")
                val result = engine?.setLanguage(teLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.US
                }
                engine?.setSpeechRate(0.9f)
            }
        }
        tts = engine
        onDispose {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
        }
    }

    return remember(tts) {
        { teText, enText ->
            val engine = tts
            if (engine != null) {
                val teAvailable = engine.isLanguageAvailable(Locale("te", "IN")) >= TextToSpeech.LANG_AVAILABLE
                if (teAvailable) {
                    engine.language = Locale("te", "IN")
                    engine.speak(teText, TextToSpeech.QUEUE_FLUSH, null, "sahayam_alert")
                } else {
                    engine.language = Locale.US
                    engine.speak(enText, TextToSpeech.QUEUE_FLUSH, null, "sahayam_alert")
                }
            }
        }
    }
}

@Composable
fun rememberLocalizedSpeaker(
    language: com.example.utils.AppLanguage
): (primaryText: String, fallbackEnText: String, repeatCount: Int) -> Unit {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.setSpeechRate(0.88f)
            }
        }
        tts = engine
        onDispose {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
        }
    }

    return remember(tts, language) {
        { primaryText, fallbackEnText, repeatCount ->
            val engine = tts
            if (engine != null) {
                val targetLocale = Locale.forLanguageTag(language.localeTag)
                val targetAvailable = engine.isLanguageAvailable(targetLocale) >= TextToSpeech.LANG_AVAILABLE
                val textToSpeak: String
                if (targetAvailable) {
                    engine.language = targetLocale
                    textToSpeak = primaryText
                } else {
                    engine.language = Locale.US
                    textToSpeak = fallbackEnText
                }
                val safeRepeats = repeatCount.coerceIn(1, 3)
                for (i in 0 until safeRepeats) {
                    val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    engine.speak(textToSpeak, mode, null, "sahayam_loc_${i}_${System.currentTimeMillis()}")
                }
            }
        }
    }
}

@Composable
fun BilingualTinyNote(textTe: String, textEn: String, color: Color) {
    Text(
        text = textTe,
        fontFamily = NotoTeluguFont,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = color
    )
    Text(
        text = textEn,
        fontFamily = JakartaFont,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = color.copy(alpha = 0.85f)
    )
}
