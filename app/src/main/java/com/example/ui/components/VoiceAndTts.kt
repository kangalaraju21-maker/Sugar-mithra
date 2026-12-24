package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.CountryMode
import com.example.utils.LocalCountryMode
import com.example.utils.LocalSahayamLang
import com.example.utils.TeluguSpeechParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun VoiceNumberButton(
    modifier: Modifier = Modifier,
    accentColor: Color = CardTeal,
    autoStart: Boolean = false,
    requestPermissionOnAutoStart: Boolean = false,
    onAutoPermissionRequested: (() -> Unit)? = null,
    pauseRestartToken: Int = 0,
    initialUseEnglish: Boolean = false,
    exampleHintTe: String = "ఉదా: \"145\" అని చెప్పండి",
    exampleHintEn: String = "Tap Speak or Google Mic to enter by voice",
    onNumbersRecognized: (List<Int>) -> Unit,
    onMealTypeRecognized: ((SugarMealType) -> Unit)? = null,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLang = LocalSahayamLang.current
    val countryMode = LocalCountryMode.current

    val currentOnNumbers by rememberUpdatedState(onNumbersRecognized)
    val currentOnMeal by rememberUpdatedState(onMealTypeRecognized)
    val currentOnError by rememberUpdatedState(onError)

    val hasRegionalAlt = (appLang != AppLanguage.EN) || (countryMode.altVoiceLocaleTag != null)
    val regionalLocaleTag = if (appLang != AppLanguage.EN) {
        appLang.localeTagFor(countryMode)
    } else {
        countryMode.altVoiceLocaleTag ?: countryMode.voiceLocaleTag
    }
    val regionalChipLabel = if (appLang != AppLanguage.EN) {
        appLang.chipLabel
    } else {
        countryMode.altVoiceLabel ?: "EN • ${countryMode.voiceRegionTag}"
    }
    val englishLocaleTag = countryMode.voiceLocaleTag
    val englishChipLabel = "EN • ${countryMode.voiceRegionTag}"

    var isListening by remember { mutableStateOf(false) }
    var useEnglish by remember(initialUseEnglish, appLang, countryMode) {
        mutableStateOf(initialUseEnglish || !hasRegionalAlt)
    }
    var fallbackLocaleOverride by remember(appLang, countryMode) { mutableStateOf<String?>(null) }
    var lastHeardText by remember { mutableStateOf<String?>(null) }
    var inlineStatus by remember { mutableStateOf<String?>(null) }
    var showPermissionSettings by remember { mutableStateOf(false) }
    var isDisposed by remember { mutableStateOf(false) }

    val useEnglishCopy = useEnglish || !hasRegionalAlt
    val activeLocaleTag = fallbackLocaleOverride
        ?: if (useEnglishCopy) englishLocaleTag else regionalLocaleTag

    // Create inline SpeechRecognizer lazily when speaking starts (auto or manual tap)
    var inlineRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun releaseInlineRecognizer() {
        val current = inlineRecognizer
        inlineRecognizer = null
        isListening = false
        if (current != null) {
            runCatching { current.stopListening() }
            runCatching { current.cancel() }
            runCatching { current.destroy() }
        }
    }

    fun reportVoiceError(msg: String, needsSettings: Boolean = false) {
        inlineStatus = msg
        showPermissionSettings = needsSettings
        currentOnError(msg)
    }

    fun buildSpeechIntent(localeTag: String?): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            if (!localeTag.isNullOrBlank()) {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            }
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 6)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (localeTag?.startsWith("en", ignoreCase = true) == true) exampleHintEn else exampleHintTe
            )
        }

    fun handleMatches(matches: List<String>) {
        if (matches.isNotEmpty()) {
            lastHeardText = matches.first()
        }
        val detectedMeal = TeluguSpeechParser.detectMealType(matches)
        if (detectedMeal != null) {
            currentOnMeal?.invoke(detectedMeal)
        }
        val numbers = TeluguSpeechParser.extractNumbers(matches)
        if (numbers.isNotEmpty()) {
            showPermissionSettings = false
            inlineStatus = if (useEnglish) {
                "Entered: ${numbers.joinToString(" / ")} (Check & tap Save)"
            } else {
                "నమోదైంది: ${numbers.joinToString(" / ")} (చూసి Save నొక్కండి)"
            }
            currentOnNumbers(numbers)
        } else if (detectedMeal != null) {
            reportVoiceError(
                if (useEnglish) "Meal time set. Now say the number."
                else "సమయం ఎంచుకున్నాము. ఇప్పుడు నంబరు చెప్పండి."
            )
        } else {
            val heard = matches.firstOrNull()?.takeIf { it.isNotBlank() }
            if (heard != null) {
                reportVoiceError(
                    if (useEnglish) "Heard \"$heard\", but no number found. Please speak clearly."
                    else "\"$heard\" వినిపించింది, కానీ నంబరు అర్థం కాలేదు. మళ్లీ స్పష్టంగా చెప్పండి."
                )
            } else {
                reportVoiceError(
                    if (useEnglish) "No number heard. Try again ($exampleHintEn)"
                    else "నంబరు వినిపించలేదు. మళ్లీ చెప్పండి ($exampleHintTe)"
                )
            }
        }
    }

    val voicePopupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                .orEmpty()
            handleMatches(matches)
        } else if (result.resultCode != Activity.RESULT_CANCELED) {
            reportVoiceError("వాయిస్ రీడింగ్ అందలేదు. మళ్లీ 'Google మైక్' నొక్కండి లేదా కీప్యాడ్ వాడండి.")
        }
    }

    fun launchVoicePopupNow() {
        val hadInline = inlineRecognizer != null
        releaseInlineRecognizer()
        scope.launch {
            // Let OEM audio hardware finish releasing inline mic before opening Google Voice popup
            if (hadInline) delay(280L)
            if (isDisposed) return@launch
            val localeTag = activeLocaleTag
            val launchedPrimary = runCatching {
                voicePopupLauncher.launch(buildSpeechIntent(localeTag))
            }.isSuccess
            if (!launchedPrimary) {
                val launchedGeneric = runCatching {
                    voicePopupLauncher.launch(buildSpeechIntent(localeTag = null))
                }.isSuccess
                if (!launchedGeneric) {
                    reportVoiceError("ఈ ఫోన్/డివైజ్‌లో Google Voice యాప్ లేదు. దయచేసి కీప్యాడ్ వాడండి.")
                }
            }
        }
    }

    fun startInlineListening() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            reportVoiceError("మైక్రోఫోన్ అనుమతి అవసరం / Allow Microphone permission.", needsSettings = true)
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            launchVoicePopupNow()
            return
        }

        releaseInlineRecognizer()
        inlineStatus = if (useEnglish) {
            "Listening... Speak clearly now!"
        } else {
            "వింటున్నాను... ఇప్పుడు స్పష్టంగా చెప్పండి!"
        }
        showPermissionSettings = false

        val sr = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        if (sr == null) {
            launchVoicePopupNow()
            return
        }
        inlineRecognizer = sr

        sr.setRecognitionListener(object : RecognitionListener {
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
                releaseInlineRecognizer()
                when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        reportVoiceError("మైక్రోఫోన్ అనుమతి లేదు. సెట్టింగ్స్‌లో ఆన్ చేయండి.", needsSettings = true)

                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        reportVoiceError("మాట వినిపించలేదు. 'Google మైక్' నొక్కి స్పష్టంగా చెప్పండి.")

                    SpeechRecognizer.ERROR_AUDIO ->
                        reportVoiceError("మైక్ ఆడియో అందలేదు (Error 3). 'Google మైక్' లేదా కీప్యాడ్ వాడండి.")

                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        reportVoiceError("ఇంటర్నెట్ లేదు లేదా స్లోగా ఉంది (Error $error). కీప్యాడ్ వాడండి.")

                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                        val nextFallback = countryMode.voiceFallbackLocaleTags
                            .firstOrNull { !it.equals(activeLocaleTag, ignoreCase = true) }
                        if (fallbackLocaleOverride == null && nextFallback != null) {
                            fallbackLocaleOverride = nextFallback
                            useEnglish = true
                            scope.launch {
                                delay(220L)
                                if (!isDisposed) startInlineListening()
                            }
                        } else {
                            reportVoiceError(
                                if (useEnglishCopy) "Regional voice pack unavailable (Error $error). Try Google Mic."
                                else "ఈ భాష వాయిస్ ప్యాక్ లేదు (Error $error). 'Google మైక్' ప్రయత్నించండి."
                            )
                        }
                    }

                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                        reportVoiceError("మైక్ బిజీగా ఉంది. ఒక్క సెకను ఆగి 'Google మైక్' నొక్కండి.")

                    else ->
                        reportVoiceError("ఈ ఫోన్‌లో ఆటో-మైక్ పనిచేయడం లేదు (Error $error). కింది 'Google మైక్' నొక్కండి.")
                }
            }

            override fun onResults(results: Bundle?) {
                if (isDisposed) return
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                releaseInlineRecognizer()
                handleMatches(matches)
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

        val localeTag = activeLocaleTag
        runCatching {
            isListening = true
            sr.startListening(buildSpeechIntent(localeTag))
        }.onFailure {
            releaseInlineRecognizer()
            launchVoicePopupNow()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (isDisposed) return@rememberLauncherForActivityResult
        if (granted) {
            showPermissionSettings = false
            startInlineListening()
        } else {
            reportVoiceError("మైక్రోఫోన్ అనుమతి ఇవ్వలేదు. App Settingsలో ఆన్ చేయండి.", needsSettings = true)
        }
    }

    LaunchedEffect(pauseRestartToken) {
        if (pauseRestartToken > 0) {
            releaseInlineRecognizer()
        }
    }

    LaunchedEffect(autoStart) {
        if (autoStart) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            delay(350L)
            if (isDisposed) return@LaunchedEffect
            if (hasPerm) {
                startInlineListening()
            } else if (requestPermissionOnAutoStart) {
                onAutoPermissionRequested?.invoke()
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed = true
            releaseInlineRecognizer()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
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
        // Primary Reliable Google Voice Popup Button (TOP so elders hit the most reliable option first!)
        Button(
            onClick = { launchVoicePopupNow() },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryTeal,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .testTag("voice_popup_mic_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = "Google Voice Mic",
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (useEnglish) {
                    "Speak Reading (Google Mic)"
                } else {
                    "మాట్లాడి నమోదు చేయండి (Google మైక్)"
                },
                fontFamily = if (useEnglish) JakartaFont else NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
            )
        }

        // Secondary row: Language toggle (తెలుగు / English) + Inline quick mic
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    if (hasRegionalAlt) {
                        fallbackLocaleOverride = null
                        useEnglish = !useEnglish
                        val selectedLabel = if (useEnglish) englishChipLabel else regionalChipLabel
                        val selectedLocale = if (useEnglish) englishLocaleTag else regionalLocaleTag
                        inlineStatus = if (useEnglish) {
                            "Voice: $selectedLabel ($selectedLocale) — $exampleHintEn"
                        } else {
                            "భాష: $selectedLabel ($selectedLocale) — $exampleHintTe"
                        }
                    } else {
                        inlineStatus = "Voice: $englishChipLabel ($englishLocaleTag) — $exampleHintEn"
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, BorderStone),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("voice_language_toggle")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (useEnglishCopy) englishChipLabel else regionalChipLabel,
                        fontFamily = if (useEnglishCopy) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TealGradientDark
                    )
                }
            }

            Surface(
                onClick = {
                    if (isListening) {
                        releaseInlineRecognizer()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            startInlineListening()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = if (isListening) TealTint else SurfaceWhite,
                border = BorderStroke(
                    width = if (isListening) 2.dp else 1.5.dp,
                    color = if (isListening) PrimaryTeal else activeColor.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("voice_input_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .scale(if (isListening) pulseScale else 1f)
                            .background(
                                color = if (isListening) EmergencyCrimson else PrimaryTeal,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                            contentDescription = if (isListening) "Listening" else "Quick Mic",
                            tint = SurfaceWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) {
                            if (useEnglish) "Listening... Stop" else "వింటున్నాను... ఆపండి"
                        } else {
                            if (useEnglish) "Quick Inline Mic" else "డైరెక్ట్ మైక్"
                        },
                        fontFamily = if (useEnglish) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = if (isListening) TealGradientDark else InkPrimary
                    )
                }
            }
        }

        // Inline Diagnostic / Heard Text Status (always visible right under the mic buttons!)
        if (!inlineStatus.isNullOrBlank() || !lastHeardText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (showPermissionSettings) CautionAmberTint else TealTint,
                border = BorderStroke(
                    1.2.dp,
                    if (showPermissionSettings) CautionAmber else PrimaryTeal.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_inline_status")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!inlineStatus.isNullOrBlank()) {
                        Text(
                            text = inlineStatus.orEmpty(),
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (showPermissionSettings) CautionAmber else TealGradientDark
                        )
                    }
                    if (!lastHeardText.isNullOrBlank()) {
                        Text(
                            text = if (useEnglish) "Heard: \"$lastHeardText\"" else "వినిపించింది: \"$lastHeardText\"",
                            fontFamily = if (useEnglish) JakartaFont else NotoTeluguFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = InkSecondary
                        )
                    }
                    if (showPermissionSettings) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val i = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    )
                                    context.startActivity(i)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "మైక్ అనుమతి ఆన్ చేయండి / Open App Settings",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun rememberEmergencySpeaker(
    language: AppLanguage = LocalSahayamLang.current,
    countryMode: CountryMode = LocalCountryMode.current
): (teText: String, enText: String) -> Unit {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val preferred = Locale.forLanguageTag(language.localeTagFor(countryMode))
                val result = engine?.setLanguage(preferred)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.forLanguageTag(countryMode.voiceLocaleTag)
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

    return remember(tts, language, countryMode) {
        { teText, enText ->
            val engine = tts
            if (engine != null) {
                val candidates = AppStrings.buildVoiceCandidates(
                    language = language,
                    countryMode = countryMode,
                    primaryText = teText,
                    fallbackEnText = enText
                )
                var chosenText = enText.ifBlank { teText }
                for ((locale, text) in candidates) {
                    val avail = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                    if (avail >= TextToSpeech.LANG_AVAILABLE) {
                        val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                        if (res >= TextToSpeech.LANG_AVAILABLE) {
                            chosenText = text
                            break
                        }
                    }
                }
                engine.speak(chosenText, TextToSpeech.QUEUE_FLUSH, null, "sahayam_alert")
            }
        }
    }
}

@Composable
fun rememberLocalizedSpeaker(
    language: AppLanguage,
    countryMode: CountryMode = LocalCountryMode.current
): (primaryText: String, fallbackEnText: String, repeatCount: Int) -> Unit {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isReady by remember { mutableStateOf(false) }
    var initFailed by remember { mutableStateOf(false) }
    var pendingSpeech by remember { mutableStateOf<Triple<String, String, Int>?>(null) }

    fun playFallbackChime() {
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
        }
    }

    fun speakNow(engine: TextToSpeech, primaryText: String, fallbackEnText: String, repeatCount: Int) {
        val candidates = AppStrings.buildVoiceCandidates(
            language = language,
            countryMode = countryMode,
            primaryText = primaryText,
            fallbackEnText = fallbackEnText
        )

        var chosenText = fallbackEnText.ifBlank { primaryText }
        var languageSet = false
        for ((locale, text) in candidates) {
            val avail = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (avail >= TextToSpeech.LANG_AVAILABLE) {
                val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (res >= TextToSpeech.LANG_AVAILABLE) {
                    chosenText = text
                    languageSet = true
                    break
                }
            }
        }
        if (!languageSet) {
            Log.w(
                "VoiceAndTts",
                "No preferred TTS voice pack found for ${language.localeTagFor(countryMode)} (${countryMode.code}), using default engine voice"
            )
        }

        val safeRepeats = repeatCount.coerceIn(1, 3)
        var anySuccess = false
        for (i in 0 until safeRepeats) {
            val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val result = runCatching {
                engine.speak(chosenText, mode, null, "velacare_loc_${i}_${System.currentTimeMillis()}")
            }.getOrDefault(TextToSpeech.ERROR)
            if (result == TextToSpeech.SUCCESS) {
                anySuccess = true
            }
        }
        if (!anySuccess) {
            playFallbackChime()
            Toast.makeText(
                context,
                "వాయిస్ ఇంజిన్ అందుబాటులో లేదు / Voice TTS unavailable — check Google Speech Services",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        runCatching {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    runCatching {
                        val audioAttrs = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                        engine?.setAudioAttributes(audioAttrs)
                        engine?.setSpeechRate(0.88f)
                    }
                    isReady = true
                    initFailed = false
                } else {
                    initFailed = true
                    Log.w("VoiceAndTts", "TextToSpeech init failed with status=$status")
                }
            }
        }.onFailure {
            initFailed = true
            Log.e("VoiceAndTts", "TextToSpeech constructor failed", it)
        }
        tts = engine
        onDispose {
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
        }
    }

    LaunchedEffect(isReady, initFailed, tts, pendingSpeech) {
        val engine = tts
        val queued = pendingSpeech
        if (queued != null) {
            if (isReady && engine != null) {
                speakNow(engine, queued.first, queued.second, queued.third)
                pendingSpeech = null
            } else if (initFailed) {
                playFallbackChime()
                Toast.makeText(
                    context,
                    "వాయిస్ ఇంజిన్ ప్రారంభం కాలేదు / Enable Google Speech Services in phone settings",
                    Toast.LENGTH_SHORT
                ).show()
                pendingSpeech = null
            }
        }
    }

    return remember(tts, isReady, initFailed, language, countryMode) {
        { primaryText, fallbackEnText, repeatCount ->
            val engine = tts
            when {
                engine != null && isReady -> speakNow(engine, primaryText, fallbackEnText, repeatCount)
                initFailed -> {
                    playFallbackChime()
                    Toast.makeText(
                        context,
                        "వాయిస్ ఇంజిన్ అందుబాటులో లేదు / Voice TTS unavailable",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> pendingSpeech = Triple(primaryText, fallbackEnText, repeatCount)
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
