package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppScreen
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.EmergencyDialButton
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.GraphPurple
import com.example.ui.theme.GraphPurpleTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    emergencyNumber: String,
    dueTests: List<TestReminderEntity>,
    lowRefillCount: Int = 0,
    userName: String = "",
    language: AppLanguage = AppLanguage.TE,
    isOnline: Boolean = false,
    pendingSyncCount: Int = 0,
    lastSyncMillis: Long = 0L,
    latestSugarText: String = "--",
    latestBpText: String = "--/--",
    medsTakenToday: Int = 0,
    medsTotalCount: Int = 0,
    onSyncNow: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onOpenLanguageSelect: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onLock: () -> Unit
) {
    val strings = AppStrings.of(language)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Curved Teal Gradient Header matching mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(Brush.verticalGradient(listOf(PrimaryTeal, TealGradientDark)))
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 52.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (userName.isNotBlank()) "నమస్కారం, $userName 🙏" else "నమస్కారం 🙏",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            lineHeight = 31.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (userName.isNotBlank()) "Hello $userName • Sahayam" else "Sahayam • 100% Offline",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onOpenLanguageSelect,
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_language_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Language",
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = onLock,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_lock_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Lock App",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Overlapping Today Health White Card (24dp radius, soft shadow)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-34).dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_today_health_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ఈరోజు ఆరోగ్యం",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Today's Health Summary",
                                    fontFamily = JakartaFont,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                            Surface(
                                onClick = { onNavigate(AppScreen.Family) },
                                shape = RoundedCornerShape(14.dp),
                                color = TealTint,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_offline_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "🔒", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Column {
                                        Text(
                                            text = "ఆఫ్‌లైన్ భద్రం",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = TealGradientDark
                                        )
                                        Text(
                                            text = "Saved on Phone",
                                            fontFamily = JakartaFont,
                                            fontSize = 10.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { onNavigate(AppScreen.SugarLog) },
                                shape = RoundedCornerShape(16.dp),
                                color = SugarRedTint,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("షుగర్ / Sugar", fontFamily = NotoTeluguFont, fontSize = 13.sp, color = SugarRed, fontWeight = FontWeight.Bold)
                                    Text(latestSugarText, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkPrimary)
                                    Text("mg/dL", fontFamily = JakartaFont, fontSize = 11.sp, color = InkSecondary)
                                }
                            }
                            Surface(
                                onClick = { onNavigate(AppScreen.BpLog) },
                                shape = RoundedCornerShape(16.dp),
                                color = BpBlueTint,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("బీపీ / BP", fontFamily = NotoTeluguFont, fontSize = 13.sp, color = BpBlue, fontWeight = FontWeight.Bold)
                                    Text(latestBpText, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkPrimary)
                                    Text("mmHg", fontFamily = JakartaFont, fontSize = 11.sp, color = InkSecondary)
                                }
                            }
                        }

                        val medProgress = if (medsTotalCount > 0) medsTakenToday.toFloat() / medsTotalCount.toFloat() else 0f
                        Surface(
                            onClick = { onNavigate(AppScreen.Medicines) },
                            shape = RoundedCornerShape(16.dp),
                            color = MedGreenTint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "💊 మందులు / Medicines",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MedGreenDark
                                    )
                                    Text(
                                        text = "$medsTakenToday/$medsTotalCount taken",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MedGreenDark
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { medProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MedGreen,
                                    trackColor = Color.White
                                )
                            }
                        }
                    }
                }

                // 3. Alerts (low refill & due lab tests)
                if (lowRefillCount > 0) {
                    AlertBannerRow(
                        emoji = "💊",
                        title = "${strings.refillSoonAlert} ($lowRefillCount)",
                        sub = "5 or fewer tablets left • Tap to Refill",
                        testTag = "home_refill_alert",
                        onClick = { onNavigate(AppScreen.Medicines) }
                    )
                }
                if (dueTests.isNotEmpty()) {
                    val names = dueTests.joinToString(", ") { TestType.fromCode(it.testType).titleTe }
                    AlertBannerRow(
                        emoji = "🧪",
                        title = "${strings.testDueAlert}: $names",
                        sub = "Test due within 7 days • Tap to open Tests",
                        testTag = "home_due_tests_alert",
                        onClick = { onNavigate(AppScreen.Tests) }
                    )
                }

                // 4. Primary 2x2 Grid (Sugar #EF4444, BP #2563EB, Medicine #16A34A, Graph #7C3AED)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GridFeatureCard(
                            emoji = "🩸",
                            titleTe = "షుగర్ నమోదు",
                            titleEn = "Sugar Log",
                            accent = SugarRed,
                            tint = SugarRedTint,
                            testTag = "home_sugar_button",
                            onClick = { onNavigate(AppScreen.SugarLog) },
                            modifier = Modifier.weight(1f)
                        )
                        GridFeatureCard(
                            emoji = "❤️",
                            titleTe = "బీపీ నమోదు",
                            titleEn = "BP Log",
                            accent = BpBlue,
                            tint = BpBlueTint,
                            testTag = "home_bp_button",
                            onClick = { onNavigate(AppScreen.BpLog) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GridFeatureCard(
                            emoji = "💊",
                            titleTe = "నా మందులు",
                            titleEn = "Medicines",
                            accent = MedGreen,
                            tint = MedGreenTint,
                            testTag = "home_medicines_button",
                            onClick = { onNavigate(AppScreen.Medicines) },
                            modifier = Modifier.weight(1f)
                        )
                        GridFeatureCard(
                            emoji = "📊",
                            titleTe = "నా గ్రాఫ్",
                            titleEn = "Graph & PDF",
                            accent = GraphPurple,
                            tint = GraphPurpleTint,
                            testTag = "home_graph_button",
                            onClick = { onNavigate(AppScreen.Graph) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. Emergency Services Horizontal Row
                Text(
                    text = "అత్యవసర సేవలు / Emergency Services",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickServiceCard(
                        emoji = "🤒",
                        titleTe = "నాకు బాగోలేదు",
                        titleEn = "Symptoms",
                        bgColor = SugarRedTint,
                        borderColor = SugarRed.copy(alpha = 0.45f),
                        testTag = "home_symptom_checker_button",
                        onClick = { onNavigate(AppScreen.SymptomChecker) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceCard(
                        emoji = "⛑️",
                        titleTe = "ప్రథమ చికిత్స",
                        titleEn = "First Aid",
                        bgColor = CautionAmberTint,
                        borderColor = CautionAmber.copy(alpha = 0.45f),
                        testTag = "home_first_aid_button",
                        onClick = { onNavigate(AppScreen.FirstAid) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceCard(
                        emoji = "🏥",
                        titleTe = "దగ్గరి ఆసుపత్రి",
                        titleEn = "Hospital",
                        bgColor = TealTint,
                        borderColor = PrimaryTeal.copy(alpha = 0.45f),
                        testTag = "home_clinics_button",
                        onClick = { onNavigate(AppScreen.NearestClinics) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 6. Daily Care Clean List
                Text(
                    text = "రోజువారీ సంరక్షణ / Daily Care",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        DailyCareListRow("🆘", "అత్యవసర కార్డు", "Emergency Card", "home_emergency_card_chip") {
                            onNavigate(AppScreen.EmergencyCard)
                        }
                        DailyCareListRow("👨‍👩‍👧", "కుటుంబం", "Family Code & WhatsApp Share", "home_family_button") {
                            onNavigate(AppScreen.Family)
                        }
                        DailyCareListRow("🍚", "ఇది తినొచ్చా", "Food Guide (40+ Foods)", "home_food_button") {
                            onNavigate(AppScreen.Food)
                        }
                        DailyCareListRow("🧪", "టెస్టులు", "HbA1c, Lipid, Kidney Tests", "home_tests_button") {
                            onNavigate(AppScreen.Tests)
                        }
                        DailyCareListRow("🚶", "నడక", "Walking Tracker", "home_walking_button") {
                            onNavigate(AppScreen.Walking)
                        }
                    }
                }

                // 7. Big Red Bottom Emergency Button + Disclaimer
                EmergencyDialButton(emergencyNumber = emergencyNumber)
                DisclaimerFooter(language = language)

                // Breathing room for floating Bottom Nav + floating 108 pill
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
private fun GridFeatureCard(
    emoji: String,
    titleTe: String,
    titleEn: String,
    accent: Color,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 126.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 24.sp)
            }
            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 24.sp,
                color = InkPrimary
            )
            Text(
                text = titleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = accent
            )
        }
    }
}

@Composable
private fun QuickServiceCard(
    emoji: String,
    titleTe: String,
    titleEn: String,
    bgColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 104.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = titleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DailyCareListRow(
    emoji: String,
    titleTe: String,
    titleEn: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(TealTint, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTe,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkPrimary
                )
                Text(
                    text = titleEn,
                    fontFamily = JakartaFont,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = PrimaryTeal
            )
        }
    }
}

@Composable
private fun AlertBannerRow(
    emoji: String,
    title: String,
    sub: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = CautionAmberTint,
        border = BorderStroke(1.5.dp, CautionAmber)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary
                )
                Text(
                    text = sub,
                    fontFamily = JakartaFont,
                    fontSize = 12.sp,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = CautionAmber
            )
        }
    }
}
