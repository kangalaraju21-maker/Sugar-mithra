package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BpLogEntity
import com.example.data.SahayamFamilyMember
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.ui.components.VoiceNumberButton
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.locText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen 3 — Corporate Premium Add Reading (Sugar & BP Tabs).
 * Big +/- controls, tap-to-type keyboard input, Telugu voice feedback,
 * Red Warning prompt (Call + WhatsApp family), and Recent Readings history with Delete.
 */
@Composable
fun SahayamAddReadingScreen(
    familyMembers: List<SahayamFamilyMember>,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    onSaveSugar: (value: Int, mealType: SugarMealType) -> Unit,
    onSaveBp: (systolic: Int, diastolic: Int) -> Unit,
    onDeleteSugar: (Long) -> Unit,
    onDeleteBp: (Long) -> Unit,
    onSavedGoHome: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalSahayamStrings.current
    val lang = LocalSahayamLang.current
    val speak = rememberLocalizedSpeaker(lang)

    var isSugarTab by remember { mutableStateOf(true) }
    var sugarValue by remember { mutableIntStateOf(128) }
    var sugarMeal by remember { mutableStateOf(SugarMealType.FASTING) }

    var systolic by remember { mutableIntStateOf(128) }
    var diastolic by remember { mutableIntStateOf(82) }
    var pulse by remember { mutableIntStateOf(72) }

    var showTypeSugarDialog by remember { mutableStateOf(false) }
    var warningPromptText by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pauseVoiceToken by remember { mutableIntStateOf(0) }
    var hasAutoRequestedMicPerm by remember { mutableStateOf(false) }

    val nowLabel = remember {
        SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).format(Date())
    }
    val histFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH) }

    val isSugarHigh = sugarValue >= 200
    val isSugarLow = sugarValue <= 70
    val isBpHigh = systolic >= 160 || diastolic >= 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("sahayam_add_reading_screen"),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmPalette.Deep,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderBannerBackground(
                bannerRes = R.drawable.img_banner_vitals_1798116227530,
                gentleScrim = true,
                cornerShape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PageHeaderIconBadge(
                        iconRes = if (isSugarTab) R.drawable.img_sugar_icon_1797827055743 else R.drawable.img_bp_icon_1797827056471,
                        contentDescription = s.addTitle,
                        size = 44.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.addTitle,
                            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.5.sp,
                            color = EmPalette.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, null, tint = EmPalette.Mint, modifier = Modifier.size(13.dp))
                            Text(
                                text = nowLabel,
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = EmPalette.Mint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 2 Tabs: Sugar | BP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmPalette.Mint, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(true to s.addTabSugar, false to s.addTabBp).forEach { (sugar, label) ->
                val active = isSugarTab == sugar
                Surface(
                    onClick = { isSugarTab = sugar },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) EmPalette.Primary else EmPalette.Mint,
                    shadowElevation = if (active) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(if (sugar) "add_tab_sugar" else "add_tab_bp")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, if (active) EmPalette.White else EmPalette.Border),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (sugar) R.drawable.img_sugar_icon_1797827055743
                                    else R.drawable.img_bp_icon_1797827056471
                                ),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (active) EmPalette.White else EmPalette.Deep
                        )
                    }
                }
            }
        }

        if (isSugarTab) {
            EmeraldCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sugar_icon_1797827055743),
                            contentDescription = s.addTabSugar,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    EmeraldStatusPill(
                        label = when {
                            isSugarHigh -> s.addHighSugarWarn
                            isSugarLow -> s.addLowSugarWarn
                            else -> s.addNormalRange
                        },
                        isWarning = isSugarHigh || isSugarLow
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable {
                                pauseVoiceToken++
                                showTypeSugarDialog = true
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$sugarValue",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            color = if (isSugarHigh || isSugarLow) EmPalette.AlertRed else EmPalette.Ink
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(Icons.Rounded.Edit, "Tap to type", tint = EmPalette.Primary, modifier = Modifier.size(14.dp))
                            Text(
                                text = "mg/dL",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepperPillButton(label = "-5", onClick = { sugarValue = (sugarValue - 5).coerceAtLeast(30) }, modifier = Modifier.weight(1f))
                        StepperIconButton(icon = Icons.Rounded.Remove, cd = "Minus 1", onClick = { sugarValue = (sugarValue - 1).coerceAtLeast(30) })
                        StepperIconButton(icon = Icons.Rounded.Add, cd = "Plus 1", onClick = { sugarValue = (sugarValue + 1).coerceAtMost(600) })
                        StepperPillButton(label = "+5", onClick = { sugarValue = (sugarValue + 5).coerceAtMost(600) }, modifier = Modifier.weight(1f))
                    }

                    key("sugar_voice") {
                        VoiceNumberButton(
                            accentColor = EmPalette.Primary,
                            autoStart = true,
                            requestPermissionOnAutoStart = !hasAutoRequestedMicPerm,
                            onAutoPermissionRequested = { hasAutoRequestedMicPerm = true },
                            pauseRestartToken = pauseVoiceToken,
                            initialUseEnglish = (lang == AppLanguage.EN),
                            exampleHintTe = "ఉదా: \"145\" లేదా \"పరగడుపున 120\"",
                            exampleHintEn = "e.g. \"145\" or \"fasting 120\"",
                            onNumbersRecognized = { numbers ->
                                val parsed = numbers.firstOrNull()?.coerceIn(30, 600)
                                if (parsed != null) {
                                    sugarValue = parsed
                                    speak(
                                        locText(
                                            lang,
                                            "Sugar set to $parsed. Please check and tap Save.",
                                            "షుగర్ $parsed నమోదైంది. చూసి సేవ్ నొక్కండి.",
                                            "शुगर $parsed दर्ज किया गया। जांच कर सेव दबाएं।",
                                            "சர்க்கரை $parsed பதிவு செய்யப்பட்டது. சேமி என்பதை அழுத்தவும்.",
                                            "ಶುಗರ್ $parsed ದಾಖಲಾಗಿದೆ. ಪರಿಶೀಲಿಸಿ ಸೇವ್ ಒತ್ತಿರಿ."
                                        ),
                                        "Sugar set to $parsed.",
                                        1
                                    )
                                }
                            },
                            onMealTypeRecognized = { detectedMeal ->
                                sugarMeal = detectedMeal
                            },
                            onError = { }
                        )
                    }

                    Text(
                        text = s.addWhenTaken,
                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmPalette.Deep,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            SugarMealType.FASTING to s.addFasting,
                            SugarMealType.AFTER_FOOD to s.addPostMeal,
                            SugarMealType.RANDOM to s.addRandom
                        ).forEach { (type, label) ->
                            val active = sugarMeal == type
                            Surface(
                                onClick = { sugarMeal = type },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) EmPalette.Primary else EmPalette.MintBg,
                                border = BorderStroke(1.5.dp, if (active) EmPalette.Primary else EmPalette.Border),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (active) EmPalette.White else EmPalette.Ink,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            EmeraldCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.CardCream,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_bp_icon_1797827056471),
                            contentDescription = s.addTabBp,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    EmeraldStatusPill(
                        label = if (isBpHigh) s.addHighBpWarn else s.addNormalRange,
                        isWarning = isBpHigh
                    )

                    Text(
                        text = "$systolic / $diastolic",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp,
                        color = if (isBpHigh) EmPalette.AlertRed else EmPalette.Ink
                    )
                    Text(
                        text = "mmHg  •  ${s.addPulse}: $pulse",
                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = EmPalette.Muted
                    )

                    BpStepperRow(
                        label = s.addSystolic,
                        value = systolic,
                        onMinus = { systolic = (systolic - 2).coerceAtLeast(70) },
                        onPlus = { systolic = (systolic + 2).coerceAtMost(240) }
                    )
                    BpStepperRow(
                        label = s.addDiastolic,
                        value = diastolic,
                        onMinus = { diastolic = (diastolic - 2).coerceAtLeast(40) },
                        onPlus = { diastolic = (diastolic + 2).coerceAtMost(150) }
                    )
                    BpStepperRow(
                        label = s.addPulse,
                        value = pulse,
                        onMinus = { pulse = (pulse - 1).coerceAtLeast(40) },
                        onPlus = { pulse = (pulse + 1).coerceAtMost(180) }
                    )

                    key("bp_voice") {
                        VoiceNumberButton(
                            accentColor = EmPalette.Primary,
                            autoStart = true,
                            requestPermissionOnAutoStart = !hasAutoRequestedMicPerm,
                            onAutoPermissionRequested = { hasAutoRequestedMicPerm = true },
                            pauseRestartToken = pauseVoiceToken,
                            initialUseEnglish = (lang == AppLanguage.EN),
                            exampleHintTe = "ఉదా: \"120 బై 80\" లేదా \"130 85\"",
                            exampleHintEn = "e.g. \"120 by 80\" or \"130 85\"",
                            onNumbersRecognized = { numbers ->
                                if (numbers.size >= 2) {
                                    val sys = numbers[0].coerceIn(70, 240)
                                    val dia = numbers[1].coerceIn(40, 150)
                                    systolic = sys
                                    diastolic = dia
                                    speak(
                                        locText(
                                            lang,
                                            "BP set to $sys over $dia. Please check and tap Save.",
                                            "బీపీ $sys బై $dia నమోదైంది. చూసి సేవ్ నొక్కండి.",
                                            "बीपी $sys बाय $dia दर्ज किया गया। जांच कर सेव दबाएं।",
                                            "ரத்த அழுத்தம் $sys/$dia பதிவு செய்யப்பட்டது. சேமி என்பதை அழுத்தவும்.",
                                            "ಬಿಪಿ $sys ಬೈ $dia ದಾಖಲಾಗಿದೆ. ಪರಿಶೀಲಿಸಿ ಸೇವ್ ಒತ್ತಿರಿ."
                                        ),
                                        "BP set to $sys over $dia.",
                                        1
                                    )
                                } else if (numbers.size == 1) {
                                    val sys = numbers[0].coerceIn(70, 240)
                                    systolic = sys
                                    speak(
                                        locText(
                                            lang,
                                            "Top BP set to $sys. Adjust lower value if needed.",
                                            "పై బీపీ $sys నమోదైంది. కింది సంఖ్య అవసరమైతే మార్చండి.",
                                            "ऊपरी बीपी $sys दर्ज किया गया।",
                                            "மேல் ரத்த அழுத்தம் $sys பதிவு செய்யப்பட்டது.",
                                            "ಮೇಲಿನ ಬಿಪಿ $sys ದಾಖಲಾಗಿದೆ."
                                        ),
                                        "Top BP set to $sys.",
                                        1
                                    )
                                }
                            },
                            onError = { }
                        )
                    }
                }
            }
        }

        if ((isSugarTab && (isSugarHigh || isSugarLow)) || (!isSugarTab && isBpHigh)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmPalette.AlertTint,
                border = BorderStroke(1.5.dp, EmPalette.AlertRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Warning, null, tint = EmPalette.AlertRed, modifier = Modifier.size(26.dp))
                    Text(
                        text = if (isSugarTab) {
                            if (isSugarHigh) s.addAlertHighSugar else s.addAlertLowSugar
                        } else {
                            s.addAlertHighBp
                        },
                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = EmPalette.AlertRed
                    )
                }
            }
        }

        Button(
            onClick = {
                pauseVoiceToken++
                if (isSugarTab) {
                    onSaveSugar(sugarValue, sugarMeal)
                    val voiceMsg = when {
                        isSugarHigh -> locText(lang, "Warning! Your sugar is high at $sugarValue. Alert family?", "జాగ్రత్త! మీ షుగర్ $sugarValue గా ఎక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?", "सावधान! आपका शुगर $sugarValue अधिक है। परिवार को सूचित करें?", "எச்சரிக்கை! உங்கள் சர்க்கரை $sugarValue அதிகமாக உள்ளது. குடும்பத்திற்கு தெரிவிக்கவா?", "ಎಚ್ಚರಿಕೆ! ನಿಮ್ಮ ಶುಗರ್ $sugarValue ಹೆಚ್ಚಾಗಿದೆ. ಕುಟುಂಬಕ್ಕೆ ತಿಳಿಸಬೇಕೇ?")
                        isSugarLow -> locText(lang, "Warning! Your sugar is low at $sugarValue. Alert family?", "జాగ్రత్త! మీ షుగర్ $sugarValue గా తక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?", "सावधान! आपका शुगर $sugarValue कम है। परिवार को सूचित करें?", "எச்சரிக்கை! உங்கள் சர்க்கரை $sugarValue குறைவாக உள்ளது. குடும்பத்திற்கு தெரிவிக்கவா?", "ಎಚ್ಚರಿಕೆ! ನಿಮ್ಮ ಶುಗರ್ $sugarValue ಕಡಿಮೆಯಾಗಿದೆ. ಕುಟುಂಬಕ್ಕೆ ತಿಳಿಸಬೇಕೇ?")
                        else -> locText(lang, "Your sugar is $sugarValue, normal.", "మీ షుగర్ $sugarValue, నార్మల్‌గా ఉంది.", "आपका शुगर $sugarValue है, सामान्य है।", "உங்கள் சர்க்கரை $sugarValue, சாதாரணமாக உள்ளது.", "ನಿಮ್ಮ ಶುಗರ್ $sugarValue, ಸಾಮಾನ್ಯವಾಗಿದೆ.")
                    }
                    speak(voiceMsg, "Your sugar is $sugarValue.", 1)
                    if (isSugarHigh || isSugarLow) {
                        warningPromptText = "${s.homeSugar}: $sugarValue mg/dL" to s.addAlertFamilyPrompt
                    } else {
                        onSavedGoHome()
                    }
                } else {
                    onSaveBp(systolic, diastolic)
                    val voiceMsg = if (isBpHigh) {
                        locText(lang, "Warning! Your BP is high at $systolic over $diastolic. Alert family?", "జాగ్రత్త! మీ బీపీ $systolic బై $diastolic గా ఎక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?", "सावधान! आपका बीपी $systolic बाय $diastolic अधिक है। परिवार को सूचित करें?", "எச்சரிக்கை! உங்கள் ரத்த அழுத்தம் $systolic/$diastolic அதிகமாக உள்ளது.", "ಎಚ್ಚರಿಕೆ! ನಿಮ್ಮ ಬಿಪಿ $systolic ಬೈ $diastolic ಹೆಚ್ಚಾಗಿದೆ. ಕುಟುಂಬಕ್ಕೆ ತಿಳಿಸಬೇಕೇ?")
                    } else {
                        locText(lang, "Your BP is $systolic over $diastolic, normal.", "మీ బీపీ $systolic బై $diastolic, నార్మల్‌గా ఉంది.", "आपका बीपी $systolic बाय $diastolic सामान्य है।", "உங்கள் ரத்த அழுத்தம் $systolic/$diastolic சாதாரணமாக உள்ளது.", "ನಿಮ್ಮ ಬಿಪಿ $systolic ಬೈ $diastolic ಸಾಮಾನ್ಯವಾಗಿದೆ.")
                    }
                    speak(voiceMsg, "Your BP is $systolic over $diastolic.", 1)
                    if (isBpHigh) {
                        warningPromptText = "${s.homeBp}: $systolic/$diastolic mmHg" to s.addAlertFamilyPrompt
                    } else {
                        onSavedGoHome()
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("add_reading_save_button")
        ) {
            Text(
                text = s.addSaveReading,
                fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = EmPalette.White
            )
        }

        // Recent Readings History List
        Text(
            text = if (isSugarTab) s.addRecentSugar else s.addRecentBp,
            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = EmPalette.Deep
        )
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isSugarTab) {
                    val rec = sugarLogs.take(5)
                    if (rec.isEmpty()) {
                        Text(
                            text = s.addNoReadings,
                            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                            fontSize = 13.sp,
                            color = EmPalette.Muted,
                            modifier = Modifier.padding(6.dp)
                        )
                    } else {
                        rec.forEach { log ->
                            val high = log.value >= 200 || log.value <= 70
                            val mealLbl = when (SugarMealType.fromCode(log.mealType)) {
                                SugarMealType.FASTING -> s.addFasting
                                SugarMealType.AFTER_FOOD -> s.addPostMeal
                                SugarMealType.RANDOM -> s.addRandom
                                SugarMealType.NIGHT -> "🌙 ${s.night}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${log.value} mg/dL • $mealLbl",
                                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (high) EmPalette.AlertRed else EmPalette.Deep
                                    )
                                    Text(histFmt.format(Date(log.timestamp)), fontFamily = JakartaFont, fontSize = 11.sp, color = EmPalette.Muted)
                                }
                                IconButton(onClick = { onDeleteSugar(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, s.delete, tint = EmPalette.Muted, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                } else {
                    val rec = bpLogs.take(5)
                    if (rec.isEmpty()) {
                        Text(
                            text = s.addNoReadings,
                            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                            fontSize = 13.sp,
                            color = EmPalette.Muted,
                            modifier = Modifier.padding(6.dp)
                        )
                    } else {
                        rec.forEach { log ->
                            val high = log.systolic >= 160 || log.diastolic >= 100
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.systolic}/${log.diastolic} mmHg", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                                    Text(histFmt.format(Date(log.timestamp)), fontFamily = JakartaFont, fontSize = 11.sp, color = EmPalette.Muted)
                                }
                                IconButton(onClick = { onDeleteBp(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, s.delete, tint = EmPalette.Muted, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
    }

    if (showTypeSugarDialog) {
        var draft by remember { mutableStateOf(sugarValue.toString()) }
        AlertDialog(
            onDismissRequest = { showTypeSugarDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = s.addTypeSugarTitle,
                    fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    color = EmPalette.Deep
                )
            },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.filter { c -> c.isDigit() }.take(3) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        draft.toIntOrNull()?.let { sugarValue = it.coerceIn(30, 600) }
                        showTypeSugarDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary)
                ) { Text(s.ok) }
            },
            dismissButton = {
                TextButton(onClick = { showTypeSugarDialog = false }) { Text(s.cancel, color = EmPalette.Muted) }
            }
        )
    }

    warningPromptText?.let { (readingTitle, body) ->
        val primaryFamily = familyMembers.firstOrNull()
        val cleanPhone = primaryFamily?.phone.orEmpty().filter { it.isDigit() || it == '+' }
        AlertDialog(
            onDismissRequest = {
                warningPromptText = null
                onSavedGoHome()
            },
            containerColor = EmPalette.White,
            icon = { Icon(Icons.Rounded.Warning, null, tint = EmPalette.AlertRed, modifier = Modifier.size(38.dp)) },
            title = {
                Text(
                    text = readingTitle,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = EmPalette.AlertRed,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = buildString {
                            append(body)
                            if (primaryFamily != null) {
                                append("\n\n${primaryFamily.name} (${primaryFamily.phone})")
                            }
                        },
                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                        fontSize = 15.5.sp,
                        color = EmPalette.Ink,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = {
                            val msg = "${s.appName}: $readingTitle"
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, msg)
                            }
                            runCatching { context.startActivity(Intent.createChooser(shareIntent, s.addSendWhatsApp)) }
                        },
                        border = BorderStroke(1.dp, EmPalette.Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.addSendWhatsApp,
                            color = EmPalette.Primary,
                            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cleanPhone.isNotBlank()) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))) }
                        }
                        warningPromptText = null
                        onSavedGoHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed)
                ) {
                    Text(
                        text = s.addCallFamily,
                        fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        warningPromptText = null
                        onSavedGoHome()
                    }
                ) {
                    Text(s.addLater, color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun StepperIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = EmPalette.Primary,
        shadowElevation = 2.dp,
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = cd, tint = EmPalette.White, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun StepperPillButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = EmPalette.Mint,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = EmPalette.Deep
            )
        }
    }
}

@Composable
private fun BpStepperRow(label: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    val lang = LocalSahayamLang.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EmPalette.MintBg, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = EmPalette.Deep,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(onClick = onMinus, shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Remove, "Minus", tint = EmPalette.Deep, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = "$value",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = EmPalette.Deep
            )
            Surface(onClick = onPlus, shape = CircleShape, color = EmPalette.Primary, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, "Plus", tint = EmPalette.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
