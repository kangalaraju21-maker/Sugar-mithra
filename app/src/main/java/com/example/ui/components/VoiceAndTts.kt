package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.SugarMealType
import com.example.ui.theme.CardTeal
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.utils.TeluguSpeechParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun VoiceNumberButton(
    modifier: Modifier = Modifier,
    accentColor: Color = CardTeal,
    autoStart: Boolean = false,
    pauseRestartToken: Int = 0,
    exampleHintTe: String = "ఉదా: \"145\" అని చెప్పండి",
    exampleHintEn: String = "Say the reading • Online & offline supported",
    onNumbersRecognized: (List<Int>) -> Unit,
    onMealTypeRecognized: ((SugarMealType) -> Unit)? = null,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentOnNumbers by rememberUpdatedState(onNumbersRecognized)
    val currentOnMeal by rememberUpdatedState(onMealTypeRecognized)
    val currentOnError by rememberUpdatedState(onError)

    var isListening by remember { mutableStateOf(false) }
    var autoModeEnabled by remember { mutableStateOf(autoStart) }
    var useEnglishFallback by remember { mutableStateOf(false) }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var restartJob by remember { mutableStateOf<Job?>(null) }
    var lastHeardText by remember { mutableStateOf<String?>(null) }
    var consecutiveRestarts by remember { mutableIntStateOf(0) }
    var isDisposed by remember { mutableStateOf(false) }

    val recognizer = remember {
        runCatching {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else {
                null
            }
        }.getOrNull()
    }

    fun buildSpeechIntent(localeTag: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            // Do NOT force EXTRA_PREFER_OFFLINE = true; most Indian devices don't have offline Telugu pack downloaded
            // so forcing offline blocks normal Google Voice recognition even when internet is on!
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 6)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, exampleHintTe)
        }

    fun handleMatches(matches: List<String>, fromPopup: Boolean) {
        if (matches.isNotEmpty()) {
            lastHeardText = matches.first()
        }
        val detectedMeal = TeluguSpeechParser.detectMealType(matches)
        if (detectedMeal != null) {
            currentOnMeal?.invoke(detectedMeal)
        }
        val numbers = TeluguSpeechParser.extractNumbers(matches)
        if (numbers.isNotEmpty()) {
            consecutiveRestarts = 0
            currentOnNumbers(numbers)
            if (!fromPopup && autoModeEnabled) {
                // Give TTS confirmation enough time to finish so the mic doesn't hear itself
                restartJob?.cancel()
                restartJob = scope.launch {
                    delay(4200L)
                    if (!isDisposed && autoModeEnabled && !isListening && recognizer != null) {
                        val localeTag = if (useEnglishFallback) "en-IN" else "te-IN"
                        runCatching {
                            isListening = true
                            recognizer.startListening(buildSpeechIntent(localeTag))
                        }.onFailure {
                            isListening = false
                            autoModeEnabled = false
                        }
                    }
                }
            }
        } else if (detectedMeal != null) {
            currentOnError("సమయం గుర్తించాము. ఇప్పుడు నంబరు చెప్పండి / Meal selected. Now say the number.")
            if (!fromPopup && autoModeEnabled) {
                restartJob?.cancel()
                restartJob = scope.launch {
                    delay(1800L)
                    if (!isDisposed && autoModeEnabled && !isListening && recognizer != null) {
                        val localeTag = if (useEnglishFallback) "en-IN" else "te-IN"
                        runCatching {
                            isListening = true
                            recognizer.startListening(buildSpeechIntent(localeTag))
                        }.onFailure {
                            isListening = false
                        }
                    }
                }
            }
        } else {
            val heardPreview = matches.firstOrNull()?.takeIf { it.isNotBlank() }
            if (fromPopup || !autoModeEnabled) {
                if (heardPreview != null) {
                    currentOnError("\"$heardPreview\" వినిపించింది, కానీ నంబరు అర్థం కాలేదు. మళ్లీ చెప్పండి ($exampleHintTe)")
                } else {
                    currentOnError("నంబరు వినిపించలేదు. $exampleHintTe / No number heard.")
                }
            }
        }
    }

    fun cancelScheduledRestart() {
        restartJob?.cancel()
        restartJob = null
    }

    fun stopListeningNow(disableAuto: Boolean) {
        if (disableAuto) autoModeEnabled = false
        cancelScheduledRestart()
        isListening = false
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.cancel() }
    }

    // Reliable Android System Voice Popup launcher (works on Oppo/Realme/OnePlus/Vivo/Xiaomi/Samsung even if inline recognizer fails!)
    val voicePopupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                .orEmpty()
            handleMatches(matches, fromPopup = true)
        } else if (result.resultCode != Activity.RESULT_CANCELED) {
            currentOnError("వాయిస్ రీడింగ్ అందలేదు. మళ్లీ మాట్లాడండి లేదా కీప్యాడ్ వాడండి.")
        }
    }

    fun launchVoicePopup() {
        stopListeningNow(disableAuto = true)
        val localeTag = if (useEnglishFallback) "en-IN" else "te-IN"
        val primaryIntent = buildSpeechIntent(localeTag)
        val launched = runCatching {
            voicePopupLauncher.launch(primaryIntent)
        }.isSuccess
        if (!launched) {
            val fallbackIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, exampleHintTe)
            }
            val fallbackOk = runCatching {
                voicePopupLauncher.launch(fallbackIntent)
            }.isSuccess
            if (!fallbackOk) {
                currentOnError("ఈ ఫోన్‌లో Google Voice అందుబాటులో లేదు. కీప్యాడ్ వాడండి / Voice app unavailable.")
            }
        }
    }

    fun scheduleRestart(delayMs: Long) {
        if (!autoModeEnabled || isDisposed || recognizer == null) return
        if (consecutiveRestarts >= 8) {
            autoModeEnabled = false
            return
        }
        cancelScheduledRestart()
        restartJob = scope.launch {
            delay(delayMs)
            if (!isDisposed && autoModeEnabled && !isListening) {
                consecutiveRestarts += 1
                val localeTag = if (useEnglishFallback) "en-IN" else "te-IN"
                runCatching {
                    isListening = true
                    recognizer.startListening(buildSpeechIntent(localeTag))
                }.onFailure {
                    isListening = false
                    autoModeEnabled = false
                    currentOnError("ఆటో-మైక్ ఆగింది. 'మాట్లాడండి / Popup Mic' నొక్కండి.")
                }
            }
        }
    }

    fun startListeningNow(forceManual: Boolean = false) {
        if (recognizer == null) {
            launchVoicePopup()
            return
        }
        if (forceManual) {
            consecutiveRestarts = 0
            autoModeEnabled = true
        }
        cancelScheduledRestart()

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                if (!isDisposed) isListening = true
            }

            override fun onBeginningOfSpeech() {
                if (!isDisposed) isListening = true
            }

            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                if (!isDisposed) isListening = false
            }

            override fun onError(error: Int) {
                if (isDisposed) return
                isListening = false
                when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        if (autoModeEnabled) {
                            scheduleRestart(1100L)
                        } else {
                            currentOnError("మళ్లీ మాట్లాడండి / Could not hear a number. Try Popup Mic or keypad.")
                        }
                    }

                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                        runCatching { recognizer.cancel() }
                        if (autoModeEnabled) {
                            scheduleRestart(1400L)
                        } else {
                            currentOnError("మైక్ బిజీగా ఉంది. 'Popup Mic' నొక్కండి / Mic busy, try Popup Mic.")
                        }
                    }

                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                        if (!useEnglishFallback) {
                            useEnglishFallback = true
                            scheduleRestart(500L)
                        } else {
                            autoModeEnabled = false
                            currentOnError("తెలుగు వాయిస్ పనిచేయడం లేదు — కింద ఉన్న 'Google మైక్' నొక్కండి / Tap Google Mic.")
                        }
                    }

                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                        autoModeEnabled = false
                        currentOnError("ఇంటర్నెట్ లేదు లేదా స్లోగా ఉంది. 'Google మైక్' లేదా కీప్యాడ్ వాడండి.")
                    }

                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        autoModeEnabled = false
                        currentOnError("మైక్రోఫోన్ అనుమతి అవసరం / Microphone permission is needed.")
                    }

                    else -> {
                        autoModeEnabled = false
                        currentOnError("ఆటో-వాయిస్ ఆగింది. కింద ఉన్న 'Google మైక్' నొక్కి చెప్పండి / Tap Google Mic.")
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                if (isDisposed) return
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                handleMatches(matches, fromPopup = false)
                if (matches.isEmpty() && autoModeEnabled) {
                    scheduleRestart(1100L)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (isDisposed) return
                val partials = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                if (partials.isNotEmpty()) {
                    lastHeardText = partials.first()
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val localeTag = if (useEnglishFallback) "en-IN" else "te-IN"
        runCatching {
            isListening = true
            recognizer.startListening(buildSpeechIntent(localeTag))
        }.onFailure {
            isListening = false
            autoModeEnabled = false
            launchVoicePopup()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListeningNow(forceManual = true)
        } else {
            autoModeEnabled = false
            currentOnError("మైక్రోఫోన్ అనుమతి అవసరం / Microphone permission is needed for voice input.")
        }
    }

    // Automatically start hands-free listening when the screen opens
    LaunchedEffect(autoStart) {
        if (autoStart && recognizer != null) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                delay(350L)
                if (!isDisposed) startListeningNow(forceManual = true)
            } else if (!permissionRequestedOnce) {
                permissionRequestedOnce = true
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Pause briefly if parent signals reading was saved or cleared externally
    LaunchedEffect(pauseRestartToken) {
        if (pauseRestartToken > 0) {
            stopListeningNow(disableAuto = true)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed = true
            cancelScheduledRestart()
            runCatching { recognizer?.cancel() }
            runCatching { recognizer?.destroy() }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val activeColor = if (isListening) PrimaryTeal else accentColor

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = {
                if (isListening || autoModeEnabled) {
                    stopListeningNow(disableAuto = true)
                } else {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        startListeningNow(forceManual = true)
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .testTag("voice_input_button"),
            shape = RoundedCornerShape(22.dp),
            color = if (isListening) TealTint else SurfaceWhite,
            border = BorderStroke(
                width = if (isListening) 2.5.dp else 1.5.dp,
                color = if (isListening) PrimaryTeal else activeColor.copy(alpha = 0.45f)
            ),
            shadowElevation = if (isListening) 6.dp else 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .scale(if (isListening) pulseScale else 1f)
                        .background(
                            color = if (isListening) EmergencyCrimson else activeColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = if (isListening) "వింటున్నాను / Listening" else "మాట్లాడండి / Speak",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isListening) {
                            "🎙️ వింటున్నాను... మాట్లాడండి!"
                        } else if (autoModeEnabled) {
                            "మళ్లీ వినేందుకు సిద్ధం..."
                        } else {
                            "మాట్లాడి నమోదు చేయండి"
                        },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.5.sp,
                        color = if (isListening) TealGradientDark else InkPrimary
                    )
                    Text(
                        text = if (isListening) {
                            if (useEnglishFallback) "$exampleHintTe • EN mode" else exampleHintTe
                        } else {
                            exampleHintEn
                        },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                    if (!lastHeardText.isNullOrBlank()) {
                        Text(
                            text = "వినిపించింది: \"${lastHeardText}\"",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = PrimaryTeal
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isListening || autoModeEnabled) EmergencyCrimson.copy(alpha = 0.12f) else TealTint,
                    border = BorderStroke(
                        1.dp,
                        if (isListening || autoModeEnabled) EmergencyCrimson.copy(alpha = 0.4f) else PrimaryTeal.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isListening || autoModeEnabled) "ఆపండి\nPause" else "మొదలు\nStart",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            color = if (isListening || autoModeEnabled) EmergencyCrimson else PrimaryTeal
                        )
                    }
                }
            }
        }

        // Reliable Google Voice Popup Button (works on Oppo/Realme/OnePlus/Vivo/Xiaomi/Samsung even when inline auto-listen is blocked)
        OutlinedButton(
            onClick = { launchVoicePopup() },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, PrimaryTeal),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("voice_popup_mic_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = "Google Voice Mic",
                tint = PrimaryTeal,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "🗣️ Google మైక్ (Popup Mic) — సులభంగా మాట్లాడండి",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TealGradientDark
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
    var isReady by remember { mutableStateOf(false) }
    var pendingSpeech by remember { mutableStateOf<Triple<String, String, Int>?>(null) }

    fun speakNow(engine: TextToSpeech, primaryText: String, fallbackEnText: String, repeatCount: Int) {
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

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.setSpeechRate(0.88f)
                isReady = true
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

    LaunchedEffect(isReady, tts, pendingSpeech) {
        val engine = tts
        val queued = pendingSpeech
        if (isReady && engine != null && queued != null) {
            speakNow(engine, queued.first, queued.second, queued.third)
            pendingSpeech = null
        }
    }

    return remember(tts, isReady, language) {
        { primaryText, fallbackEnText, repeatCount ->
            val engine = tts
            if (engine != null && isReady) {
                speakNow(engine, primaryText, fallbackEnText, repeatCount)
            } else {
                pendingSpeech = Triple(primaryText, fallbackEnText, repeatCount)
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
