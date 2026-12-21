package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DangerAlertState
import com.example.ui.theme.BorderStone
import com.example.ui.theme.DisclaimerBg
import com.example.ui.theme.DisclaimerBorder
import com.example.ui.theme.DisclaimerInk
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.EmergencyDarkRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.HealthSafetyUtils

@Composable
fun DisclaimerFooter(
    modifier: Modifier = Modifier,
    language: AppLanguage = AppLanguage.TE
) {
    val strings = AppStrings.of(language)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("disclaimer_footer"),
        color = DisclaimerBg,
        border = BorderStroke(1.5.dp, DisclaimerBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚠️ ${strings.disclaimerPrimary}",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = DisclaimerInk,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.disclaimerSecondary,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = DisclaimerInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FloatingEmergencyButton(
    emergencyNumber: String,
    language: AppLanguage = AppLanguage.TE,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val strings = AppStrings.of(language)
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            HealthSafetyUtils.dialPhone(context, emergencyNumber)
        },
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag("floating_emergency_button"),
        shape = RoundedCornerShape(28.dp),
        color = EmergencyCrimson,
        border = BorderStroke(2.5.dp, Color.White),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "${strings.emergencyPrefix} $emergencyNumber",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "🚨 $emergencyNumber",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun SahayamBrandLogo(
    size: Dp = 84.dp,
    inverted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = if (inverted) Color.White.copy(alpha = 0.18f) else com.example.ui.theme.PrimaryTeal
    val ringColor = if (inverted) Color.White.copy(alpha = 0.45f) else com.example.ui.theme.TealTint
    Surface(
        modifier = modifier.size(size),
        shape = androidx.compose.foundation.shape.CircleShape,
        color = bgColor,
        border = BorderStroke(3.dp, ringColor),
        shadowElevation = if (inverted) 0.dp else 6.dp
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.18f)) {
            val w = this.size.width
            val h = this.size.height
            // Heart in hands emblem
            val heartPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.5f, h * 0.72f)
                cubicTo(w * 0.12f, h * 0.46f, w * 0.14f, h * 0.10f, w * 0.5f, h * 0.28f)
                cubicTo(w * 0.86f, h * 0.10f, w * 0.88f, h * 0.46f, w * 0.5f, h * 0.72f)
                close()
            }
            drawPath(heartPath, color = Color(0xFFEF4444))
            // White medical cross inside heart
            val cx = w * 0.5f
            val cy = h * 0.42f
            val barLen = w * 0.20f
            val barThick = w * 0.068f
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(cx - barThick / 2f, cy - barLen / 2f),
                size = androidx.compose.ui.geometry.Size(barThick, barLen)
            )
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(cx - barLen / 2f, cy - barThick / 2f),
                size = androidx.compose.ui.geometry.Size(barLen, barThick)
            )
            // Supportive caring hands cradle under heart
            val strokeW = w * 0.075f
            drawArc(
                color = Color.White,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.08f, h * 0.34f),
                size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.56f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
    }
}

@Composable
fun SahayamTopBar(
    titleTe: String,
    titleEn: String,
    accentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Locked design system: Teal gradient curved bottom header + white circle back button on every screen
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(com.example.ui.theme.PrimaryTeal, com.example.ui.theme.TealGradientDark)
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = com.example.ui.theme.PrimaryTeal,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTe,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = Color.White
                )
                Text(
                    text = titleEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun SahayamBottomNav(
    currentScreen: com.example.data.AppScreen,
    onNavigate: (com.example.data.AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    data class NavTab(
        val screen: com.example.data.AppScreen,
        val emoji: String,
        val labelTe: String,
        val labelEn: String,
        val testTag: String
    )
    val tabs = listOf(
        NavTab(com.example.data.AppScreen.Home, "🏠", "హోమ్", "Home", "nav_home"),
        NavTab(com.example.data.AppScreen.Graph, "📊", "గ్రాఫ్", "Graph", "nav_graph"),
        NavTab(com.example.data.AppScreen.Medicines, "💊", "మందులు", "Medicines", "nav_medicines"),
        NavTab(com.example.data.AppScreen.Settings, "👤", "ప్రొఫైల్", "Profile", "nav_profile")
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("sahayam_bottom_nav"),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f)),
        shadowElevation = 14.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            com.example.ui.theme.PrimaryTeal,
                            com.example.ui.theme.TealGradientDark
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentScreen == tab.screen ||
                        (tab.screen == com.example.data.AppScreen.Settings && currentScreen == com.example.data.AppScreen.Privacy)
                    Surface(
                        onClick = { onNavigate(tab.screen) },
                        shape = RoundedCornerShape(21.dp),
                        color = if (selected) SurfaceWhite else Color.Transparent,
                        shadowElevation = if (selected) 4.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .testTag(tab.testTag)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp)
                        ) {
                            Text(text = tab.emoji, fontSize = 24.sp)
                            Text(
                                text = tab.labelTe,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                lineHeight = 16.sp,
                                color = if (selected) com.example.ui.theme.TealGradientDark else Color.White
                            )
                            Text(
                                text = tab.labelEn,
                                fontFamily = JakartaFont,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                color = if (selected) com.example.ui.theme.PrimaryTeal else Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BigHomeActionButton(
    titleTe: String,
    titleEn: String,
    icon: ImageVector,
    backgroundColor: Color,
    darkBorderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 92.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor,
        border = BorderStroke(2.5.dp, darkBorderColor),
        shadowElevation = 5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTe,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = Color.White
                )
                Text(
                    text = titleEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
fun EmergencyDialButton(
    emergencyNumber: String = "108",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            HealthSafetyUtils.dialPhone(context, emergencyNumber)
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp)
            .testTag("emergency_call_button"),
        shape = RoundedCornerShape(24.dp),
        color = EmergencyCrimson,
        border = BorderStroke(3.dp, EmergencyDarkRed),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFDC2626), Color(0xFFB91C1C))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "అత్యవసరం $emergencyNumber",
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "🚨 అత్యవసరం $emergencyNumber",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 33.sp,
                    color = Color.White
                )
                Text(
                    text = "Emergency $emergencyNumber — Tap to Call",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.95f)
                )
            }
        }
    }
}

@Composable
fun LargeNumberPad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    accentColor: Color,
    keyHeight: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { digit ->
                    KeypadButton(
                        label = digit,
                        height = keyHeight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("keypad_$digit"),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigit(digit)
                        }
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClear()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = keyHeight)
                    .testTag("keypad_clear"),
                shape = RoundedCornerShape(16.dp),
                color = SoftCreamSurface,
                border = BorderStroke(2.dp, BorderStone)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        text = "తుడువు",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = accentColor
                    )
                    Text(
                        text = "Clear",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = InkSecondary
                    )
                }
            }
            KeypadButton(
                label = "0",
                height = keyHeight,
                modifier = Modifier
                    .weight(1f)
                    .testTag("keypad_0"),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDigit("0")
                }
            )
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBackspace()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = keyHeight)
                    .testTag("keypad_backspace"),
                shape = RoundedCornerShape(16.dp),
                color = SoftCreamSurface,
                border = BorderStroke(2.dp, BorderStone)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "వెనుక / Backspace",
                        tint = InkPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "Delete",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = height),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, BorderStone),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = InkPrimary
            )
        }
    }
}

@Composable
fun DangerAlertOverlay(
    alert: DangerAlertState,
    familyPhone: String,
    emergencyNumber: String,
    language: AppLanguage = AppLanguage.TE,
    onFindHospital: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val speakLocalized = rememberLocalizedSpeaker(language)
    val strings = AppStrings.of(language)

    val headingPrimary = if (alert.isSymptomEmergency) {
        when (language) {
            AppLanguage.HI -> "🚨 यह तुरंत अस्पताल जाने वाला मामला है"
            AppLanguage.ES -> "🚨 Esta es una emergencia. Vaya al hospital ahora."
            else -> "🚨 ఇది వెంటనే ఆసుపత్రికి వెళ్లాల్సిన కేసు"
        }
    } else {
        strings.dangerTitle
    }
    val headingSecondary = if (alert.isSymptomEmergency) {
        "This is an emergency. Go to hospital immediately."
    } else {
        strings.dangerSub
    }
    val repeatSpeechPrimary = if (alert.isSymptomEmergency) alert.voiceTextTe else alert.voiceTextTe
    val repeatSpeechFallback = if (alert.isSymptomEmergency) alert.voiceTextEn else alert.voiceTextEn

    LaunchedEffect(alert, language) {
        speakLocalized(repeatSpeechPrimary, repeatSpeechFallback, 2)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFF7F1D1D))
                )
            )
            .clickable(enabled = true, onClick = {}) // Trap touches
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("danger_alert_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(3.dp, Color.White, RoundedCornerShape(46.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "ప్రమాద హెచ్చరిక / Danger Alert",
                    tint = Color.Yellow,
                    modifier = Modifier.size(58.dp)
                )
            }

            Text(
                text = headingPrimary,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = headingSecondary,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = Color(0xFFFFF2B2),
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = alert.readingTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 30.sp,
                        color = EmergencyDarkRed,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = alert.readingEn,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { speakLocalized(repeatSpeechPrimary, repeatSpeechFallback, 2) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
                    .testTag("danger_speak_again_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.22f),
                    contentColor = Color.White
                ),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = "మళ్లీ వినండి", modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "మళ్లీ వినండి / Speak Again (2x)",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            Button(
                onClick = { HealthSafetyUtils.dialPhone(context, emergencyNumber) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 82.dp)
                    .testTag("danger_call_108_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = EmergencyDarkRed
                )
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "కాల్ $emergencyNumber", modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "📞 $emergencyNumber కి కాల్ చేయండి",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = "Call $emergencyNumber Emergency",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Button(
                onClick = {
                    HealthSafetyUtils.sendSms(context, familyPhone, alert.smsBody)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 82.dp)
                    .testTag("danger_send_sms_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD600),
                    contentColor = InkPrimary
                )
            ) {
                Icon(Icons.Rounded.Sms, contentDescription = "SMS పంపు", modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "👨‍👩‍👧 కుటుంబానికి SMS",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = "Send SMS to Family" + if (familyPhone.isNotBlank()) " ($familyPhone)" else "",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Button(
                onClick = {
                    HealthSafetyUtils.sendWhatsAppAlert(context, familyPhone, alert.smsBody)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 74.dp)
                    .testTag("danger_send_whatsapp_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF15803D),
                    contentColor = Color.White
                ),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "📲 కుటుంబానికి WhatsApp అలర్ట్",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Send WhatsApp Alert to Family",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
            }

            if (onFindHospital != null) {
                Button(
                    onClick = {
                        onDismiss()
                        onFindHospital()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 74.dp)
                        .testTag("danger_find_hospital_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F766E),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(2.dp, Color.White)
                ) {
                    Text(
                        text = "🏥 దగ్గరి ఆసుపత్రి చూపించు",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("danger_close_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black.copy(alpha = 0.35f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "మూసివేయి", modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "మూసివేయి / Close",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            DisclaimerFooter(language = language)
        }
    }
}
