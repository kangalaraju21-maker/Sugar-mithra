package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirlineSeatFlat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FirstAidCatalog
import com.example.data.FirstAidGuide
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.locText
import com.example.utils.pickLangPair

private val SoftHeaderWave = EmPalette.Primary
private val TrackMint = EmPalette.PillMint
private val SoftLeafGreen = EmPalette.Border

private fun firstAidDrawableFor(guideId: String): Int? = when (guideId) {
    "snake_bite" -> R.drawable.img_firstaid_snake_bite_1797929926500
    "burns" -> R.drawable.img_firstaid_burns_1797929927871
    "heart_attack" -> R.drawable.img_firstaid_heart_attack_1797929926518
    "delivery" -> R.drawable.img_firstaid_mother_1797913272212
    "bleeding" -> R.drawable.img_firstaid_bleeding_1797929929854
    "fracture" -> R.drawable.img_firstaid_fracture_1797929964681
    "unconscious" -> R.drawable.img_firstaid_unconscious_1797929964223
    "dog_bite" -> R.drawable.img_firstaid_dog_bite_1797929965587
    else -> null
}

private fun firstAidIconFor(guideId: String): ImageVector = when (guideId) {
    "delivery" -> Icons.Rounded.PregnantWoman
    "heart_attack" -> Icons.Rounded.Favorite
    "bleeding" -> Icons.Rounded.WaterDrop
    "burns" -> Icons.Rounded.LocalFireDepartment
    "fracture" -> Icons.Rounded.AccessibilityNew
    "unconscious" -> Icons.Rounded.AirlineSeatFlat
    "dog_bite" -> Icons.Rounded.Pets
    "snake_bite" -> Icons.Rounded.Healing
    else -> Icons.Rounded.MedicalServices
}

@Composable
fun FirstAidScreen(
    emergencyNumber: String,
    language: AppLanguage,
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    val guides = remember(emergencyNumber) { FirstAidCatalog.guidesForEmergencyNumber(emergencyNumber) }
    var selectedGuide by remember { mutableStateOf<FirstAidGuide?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val speak = rememberLocalizedSpeaker(language)
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont

    val handleBack: () -> Unit = {
        if (selectedGuide != null) {
            selectedGuide = null
            stepIndex = 0
        } else {
            onBack()
        }
    }
    BackHandler(onBack = handleBack)

    val active = selectedGuide

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("first_aid_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Emerald Curved Header (#0B4F4A) + Overlapping Light Red Call 108 Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(EmPalette.Deep)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = SoftHeaderWave.copy(alpha = 0.55f),
                                radius = h * 0.9f,
                                center = Offset(w * 0.92f, h * 0.1f)
                            )
                            val wavePath = Path().apply {
                                moveTo(0f, h * 0.72f)
                                quadraticTo(w * 0.4f, h * 0.5f, w * 0.78f, h * 0.78f)
                                quadraticTo(w * 0.92f, h * 0.88f, w, h * 0.68f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wavePath, color = EmPalette.Primary.copy(alpha = 0.32f))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = handleBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("first_aid_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (active != null) {
                                        pickLangPair(language, active.titleEn, active.titleTe)
                                    } else {
                                        locText(language, "First Aid", "ప్రథమ చికిత్స", "प्राथमिक उपचार", "முதலுதவி", "ಪ್ರಥಮ ಚಿಕಿತ್ಸೆ")
                                    },
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = locText(language, "Offline Guides", "ఆఫ్‌లైన్ గైడ్‌లు", "ऑफ़लाइन गाइड", "ஆஃப்லைன் வழிகாட்டி", "ಆಫ್‌ಲೈನ್ ಮಾರ್ಗದರ್ಶಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.Mint,
                                    maxLines = 1
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = EmPalette.Primary.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, EmPalette.Mint.copy(alpha = 0.3f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MedicalServices,
                                        contentDescription = null,
                                        tint = EmPalette.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Light Red Call 108 Card with Red Circle Phone Icon
                    Surface(
                        onClick = { HealthSafetyUtils.dialPhone(context, emergencyNumber) },
                        shape = RoundedCornerShape(18.dp),
                        color = EmPalette.AlertTint,
                        border = BorderStroke(1.2.dp, EmPalette.AlertRed.copy(alpha = 0.45f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 112.dp)
                            .heightIn(min = 58.dp)
                            .testTag("first_aid_call_emergency_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(EmPalette.AlertRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Call,
                                        contentDescription = "Call $emergencyNumber",
                                        tint = EmPalette.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = locText(
                                        language,
                                        en = "Call $emergencyNumber first",
                                        te = "ముందు $emergencyNumber కి కాల్ చేయండి.",
                                        hi = "पहले $emergencyNumber पर कॉल करें",
                                        ta = "முதலில் $emergencyNumber அழைக்கவும்",
                                        kn = "ಮೊದಲು $emergencyNumber ಗೆ ಕರೆ ಮಾಡಿ"
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.AlertRed
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Dial",
                                tint = EmPalette.AlertRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (active == null) {
                // 2-Column Clean White Rounded Emergency Cards (matching Emerald design)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        guides.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { guide ->
                                    Surface(
                                        onClick = {
                                            selectedGuide = guide
                                            stepIndex = 0
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = EmPalette.White,
                                        border = BorderStroke(1.dp, EmPalette.Border),
                                        shadowElevation = 3.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 142.dp)
                                            .testTag("first_aid_card_${guide.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FirstAidImageMedallion(
                                                guideId = guide.id,
                                                contentDescription = guide.titleEn,
                                                size = 82.dp
                                            )
                                            Text(
                                                text = pickLangPair(language, guide.titleEn, guide.titleTe),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.5.sp,
                                                lineHeight = 20.sp,
                                                color = EmPalette.Deep,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            } else {
                val step = active.steps[stepIndex]
                val totalSteps = active.steps.size
                val progress = (stepIndex + 1).toFloat() / totalSteps.toFloat()

                // 2. Green Progress Bar ("స్టెప్ 1 / 5")
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FirstAidImageMedallion(
                                    guideId = active.id,
                                    contentDescription = active.titleEn,
                                    size = 30.dp,
                                    borderWidth = 1.dp,
                                    elevation = 1.dp
                                )
                                Text(
                                    text = locText(
                                        language,
                                        en = "Step ${stepIndex + 1} / $totalSteps",
                                        te = "స్టెప్ ${stepIndex + 1} / $totalSteps",
                                        hi = "चरण ${stepIndex + 1} / $totalSteps",
                                        ta = "படி ${stepIndex + 1} / $totalSteps",
                                        kn = "ಹಂತ ${stepIndex + 1} / $totalSteps"
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = EmPalette.Deep
                                )
                            }
                            Text(
                                text = "${((stepIndex + 1) * 100) / totalSteps}%",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = EmPalette.Muted
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = EmPalette.Primary,
                            trackColor = TrackMint
                        )
                    }
                }

                // 3. White Rounded Step Card (Soft shadow, NO red border, Big Mint Illustration + Telugu BIG + English small + Mint Voice button)
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("first_aid_step_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Large crisp real image medallion for all First Aid guides
                            FirstAidImageMedallion(
                                guideId = active.id,
                                contentDescription = active.titleEn,
                                size = 148.dp,
                                borderWidth = 2.5.dp,
                                elevation = 4.dp
                            )

                            Text(
                                text = pickLangPair(language, step.stepEn, step.stepTe),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                lineHeight = 33.sp,
                                color = EmPalette.Ink,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Warm Cream Voice Button (NO blue!)
                            Surface(
                                onClick = { speak(pickLangPair(language, step.stepEn, step.stepTe), step.stepEn, 1) },
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.CardCream,
                                border = BorderStroke(1.2.dp, EmPalette.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .testTag("first_aid_voice_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(modifier = Modifier.size(28.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(EmPalette.Deep),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Voice",
                                                tint = EmPalette.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = locText(language, "Listen", "వినండి", "सुनें", "கேளுங்கள்", "ಕೇಳಿ"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.5.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Prev (White button) & Next (Deep Green #0B4F4A button) — both big
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val canGoPrev = stepIndex > 0
                            Surface(
                                onClick = { if (canGoPrev) stepIndex -= 1 },
                                enabled = canGoPrev,
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, if (canGoPrev) EmPalette.Deep else EmPalette.Border),
                                shadowElevation = if (canGoPrev) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .testTag("first_aid_prev_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Prev",
                                        tint = if (canGoPrev) EmPalette.Deep else EmPalette.Muted.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = locText(language, "Prev", "వెనుకకు", "पिछला", "முந்தைய", "ಹಿಂದೆ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (canGoPrev) EmPalette.Deep else EmPalette.Muted.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            val isLast = stepIndex + 1 >= totalSteps
                            Surface(
                                onClick = {
                                    if (!isLast) {
                                        stepIndex += 1
                                    } else {
                                        selectedGuide = null
                                        stepIndex = 0
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.Orange,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .testTag("first_aid_next_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (isLast) {
                                            locText(language, "Done", "పూర్తయింది", "पूर्ण", "முடிந்தது", "ಮುಗಿಯಿತು")
                                        } else {
                                            locText(language, "Next", "తర్వాత", "अगला", "அடுத்து", "ಮುಂದೆ")
                                        },
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = EmPalette.White
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(EmPalette.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isLast) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = if (isLast) "Done" else "Next",
                                            tint = EmPalette.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Step indicator dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until totalSteps) {
                                val current = i == stepIndex
                                Box(
                                    modifier = Modifier
                                        .width(if (current) 22.dp else 8.dp)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(if (current) EmPalette.Deep else SoftLeafGreen)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Emergency Tips Mint Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmPalette.CardPeach,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = locText(language, "Emergency Tips", "అత్యవసర చిట్కాలు", "आपातकालीन सुझाव", "அவசர குறிப்புகள்", "ತುರ್ತು ಸಲಹೆಗಳು"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = EmPalette.Deep
                            )
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Text(
                                    text = locText(
                                        language,
                                        en = "Share your location clearly.",
                                        te = "మీ లొకేషన్ స్పష్టంగా చెప్పండి.",
                                        hi = "अपनी लोकेशन साफ बताएं।",
                                        ta = "உங்கள் இடத்தைத் தெளிவாகக் கூறுங்கள்.",
                                        kn = "ನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಸ್ಪಷ್ಟವಾಗಿ ತಿಳಿಸಿ."
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = EmPalette.Deep
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Text(
                                    text = locText(
                                        language,
                                        en = "Stay calm, do not panic.",
                                        te = "ఆందోళన పడకుండా, ప్రశాంతంగా ఉండండి.",
                                        hi = "घबराएं नहीं, शांत रहें।",
                                        ta = "பதறாமல் அமைதியாக இருங்கள்.",
                                        kn = "ಗಾಬರಿಯಾಗಬೇಡಿ, ಶಾಂತವಾಗಿರಿ."
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                }
            }

            // Small neutral disclaimer chip
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = locText(
                                    language,
                                    en = "Not a substitute for doctor advice",
                                    te = "ఇది డాక్టర్ సలహాకు ప్రత్యామ్నాయం కాదు",
                                    hi = "यह डॉक्टर की सलाह का विकल्प नहीं है",
                                    ta = "இது மருத்துவர் ஆலோசனைக்கு மாற்று அல்ல",
                                    kn = "ಇದು ವೈದ್ಯರ ಸಲಹೆಗೆ ಪರ್ಯಾಯವಲ್ಲ"
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }
            }
        }

        // Persistent Emerald Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.HOME,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/** Crisp circular real-image medallion for every First Aid guide with graceful vector fallback. */
@Composable
private fun FirstAidImageMedallion(
    guideId: String,
    contentDescription: String,
    size: Dp,
    borderWidth: Dp = 1.5.dp,
    elevation: Dp = 2.dp
) {
    val resId = firstAidDrawableFor(guideId)
    if (resId != null) {
        Surface(
            shape = CircleShape,
            color = EmPalette.Mint,
            border = BorderStroke(borderWidth, EmPalette.Border),
            shadowElevation = elevation,
            modifier = Modifier.size(size)
        ) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    } else {
        MintIllustrationMedallion(
            icon = firstAidIconFor(guideId),
            outerSize = size,
            iconSize = size * 0.5f
        )
    }
}

/** Layered soft-mint botanical illustration medallion fallback keeping strict Emerald + White palette. */
@Composable
private fun MintIllustrationMedallion(
    icon: ImageVector,
    outerSize: Dp,
    iconSize: Dp
) {
    Box(
        modifier = Modifier.size(outerSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            // Outer soft halo
            drawCircle(color = EmPalette.Mint, radius = r, center = Offset(cx, cy))
            // Inner crisp mint ring
            drawCircle(color = SoftLeafGreen.copy(alpha = 0.4f), radius = r * 0.78f, center = Offset(cx, cy))
            // Delicate decorative floating dots
            drawCircle(color = EmPalette.Primary.copy(alpha = 0.35f), radius = r * 0.05f, center = Offset(cx - r * 0.85f, cy - r * 0.15f))
            drawCircle(color = EmPalette.Primary.copy(alpha = 0.28f), radius = r * 0.04f, center = Offset(cx + r * 0.82f, cy - r * 0.30f))
            drawCircle(color = SoftLeafGreen, radius = r * 0.06f, center = Offset(cx + r * 0.75f, cy + r * 0.48f))
            drawCircle(color = SoftLeafGreen, radius = r * 0.045f, center = Offset(cx - r * 0.72f, cy + r * 0.42f))
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmPalette.Deep,
            modifier = Modifier.size(iconSize)
        )
    }
}
