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

private val SoftHeaderWave = EmPalette.Primary
private val TrackMint = EmPalette.PillMint
private val SoftLeafGreen = EmPalette.Border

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
                                    text = active?.titleTe ?: "ప్రథమ చికిత్స",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = active?.titleEn ?: "First Aid Guides (Offline)",
                                    fontFamily = JakartaFont,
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
                                    text = "ముందు $emergencyNumber కి కాల్ చేయండి. / Call $emergencyNumber first",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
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
                                            MintIllustrationMedallion(
                                                icon = firstAidIconFor(guide.id),
                                                outerSize = 64.dp,
                                                iconSize = 32.dp
                                            )
                                            Text(
                                                text = guide.titleTe,
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.5.sp,
                                                lineHeight = 20.sp,
                                                color = EmPalette.Deep,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = guide.titleEn,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.5.sp,
                                                color = EmPalette.Muted,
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
                                Icon(
                                    imageVector = firstAidIconFor(active.id),
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "స్టెప్ ${stepIndex + 1} / $totalSteps",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = EmPalette.Deep
                                )
                            }
                            Text(
                                text = "Step ${stepIndex + 1} of $totalSteps",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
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
                            // Large crisp illustration medallion (real PNG/JPG artwork!)
                            if (active.id == "delivery") {
                                Surface(
                                    shape = CircleShape,
                                    color = EmPalette.Mint,
                                    border = BorderStroke(2.dp, EmPalette.Border),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier.size(144.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_firstaid_mother_1797913272212),
                                        contentDescription = active.titleEn,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                }
                            } else {
                                MintIllustrationMedallion(
                                    icon = firstAidIconFor(active.id),
                                    outerSize = 126.dp,
                                    iconSize = 62.dp
                                )
                            }

                            // Telugu step BIG on top
                            Text(
                                text = step.stepTe,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 35.sp,
                                color = EmPalette.Ink,
                                textAlign = TextAlign.Center
                            )

                            // Tiny emerald divider line
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.Mint)
                            )

                            // English step smaller underneath
                            Text(
                                text = step.stepEn,
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.5.sp,
                                lineHeight = 23.sp,
                                color = EmPalette.Muted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Warm Cream Voice Button (NO blue!)
                            Surface(
                                onClick = { speak(step.stepTe, step.stepEn, 1) },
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
                                            text = "వినండి / Voice",
                                            fontFamily = NotoTeluguFont,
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
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "వెనుకకు",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = if (canGoPrev) EmPalette.Deep else EmPalette.Muted.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = "Prev",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = if (canGoPrev) EmPalette.Muted else EmPalette.Muted.copy(alpha = 0.45f)
                                        )
                                    }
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
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (isLast) "పూర్తయింది" else "తర్వాత",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = EmPalette.White
                                        )
                                        Text(
                                            text = if (isLast) "Done" else "Next",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = EmPalette.White.copy(alpha = 0.9f)
                                        )
                                    }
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
                            Column {
                                Text(
                                    text = "అత్యవసర చిట్కాలు",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = "Emergency Tips",
                                    fontFamily = JakartaFont,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Primary
                                )
                            }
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
                                Column {
                                    Text(
                                        text = "మీ లొకేషన్ స్పష్టంగా చెప్పండి.",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = "Share your location clearly.",
                                        fontFamily = JakartaFont,
                                        fontSize = 11.sp,
                                        color = EmPalette.Muted
                                    )
                                }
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
                                Column {
                                    Text(
                                        text = "ఆందోళన పడకుండా, ప్రశాంతంగా ఉండండి.",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = "Stay calm, do not panic.",
                                        fontFamily = JakartaFont,
                                        fontSize = 11.sp,
                                        color = EmPalette.Muted
                                    )
                                }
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
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Not a substitute for doctor advice",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = EmPalette.Muted
                            )
                            Text(
                                text = "ఇది డాక్టర్ సలహాకు ప్రత్యామ్నాయం కాదు",
                                fontFamily = NotoTeluguFont,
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

/** Layered soft-mint botanical illustration medallion keeping strict Emerald + White palette. */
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
