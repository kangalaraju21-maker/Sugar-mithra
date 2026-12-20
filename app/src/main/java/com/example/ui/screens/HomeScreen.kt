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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Warning
import com.example.data.AppScreen
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InsulinPurple
import com.example.ui.theme.InsulinPurpleDark
import com.example.ui.components.BigHomeActionButton
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.EmergencyDialButton
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.GraphOrange
import com.example.ui.theme.GraphOrangeDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg

@Composable
fun HomeScreen(
    emergencyNumber: String,
    dueTests: List<TestReminderEntity>,
    onNavigate: (AppScreen) -> Unit,
    onLock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            // Warm High-Contrast Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, BorderStone),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "సహాయం / Sahayam",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 33.sp,
                                color = SugarRed
                            )
                            Text(
                                text = "100% Offline • No Internet Needed",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = InkSecondary
                            )
                        }
                        Surface(
                            onClick = onLock,
                            shape = RoundedCornerShape(14.dp),
                            color = WarmPaperBg,
                            border = BorderStroke(1.5.dp, BorderStone),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("home_lock_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.cd_lock),
                                    tint = InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "లాక్ / Lock",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = InkPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 1-Tap Emergency Medical Card Banner (always reachable in 1 tap from Home)
                    Surface(
                        onClick = { onNavigate(AppScreen.EmergencyCard) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("home_emergency_card_chip"),
                        shape = RoundedCornerShape(16.dp),
                        color = CardTealTint,
                        border = BorderStroke(2.dp, CardTeal)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MedicalInformation,
                                contentDescription = stringResource(R.string.cd_emergency_card),
                                tint = CardTeal,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "అత్యవసర కార్డు",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    lineHeight = 24.sp,
                                    color = Color(0xFF0A4D48)
                                )
                                Text(
                                    text = "Emergency Card • Blood Group & Family",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F766E)
                                )
                            }
                        }
                    }
                }
            }

            // Main scrollable body with greeting and EXACTLY 4 big buttons
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = stringResource(R.string.home_greeting_te),
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 34.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.home_greeting_en),
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = InkSecondary
                    )
                }

                BigHomeActionButton(
                    titleTe = "షుగర్ నమోదు",
                    titleEn = "Sugar Log",
                    icon = Icons.Rounded.Bloodtype,
                    backgroundColor = SugarRed,
                    darkBorderColor = SugarRedDark,
                    testTag = "home_sugar_button",
                    onClick = { onNavigate(AppScreen.SugarLog) }
                )

                BigHomeActionButton(
                    titleTe = "బీపీ నమోదు",
                    titleEn = "BP Log",
                    icon = Icons.Rounded.Favorite,
                    backgroundColor = BpBlue,
                    darkBorderColor = BpBlueDark,
                    testTag = "home_bp_button",
                    onClick = { onNavigate(AppScreen.BpLog) }
                )

                BigHomeActionButton(
                    titleTe = "నా మందులు",
                    titleEn = "My Medicines",
                    icon = Icons.Rounded.Medication,
                    backgroundColor = MedGreen,
                    darkBorderColor = MedGreenDark,
                    testTag = "home_medicines_button",
                    onClick = { onNavigate(AppScreen.Medicines) }
                )

                BigHomeActionButton(
                    titleTe = "నా గ్రాఫ్",
                    titleEn = "My Graph & PDF Report",
                    icon = Icons.Rounded.BarChart,
                    backgroundColor = GraphOrange,
                    darkBorderColor = GraphOrangeDark,
                    testTag = "home_graph_button",
                    onClick = { onNavigate(AppScreen.Graph) }
                )

                // Yellow alert banner if any enabled lab test is due within 7 days
                if (dueTests.isNotEmpty()) {
                    val names = dueTests.joinToString(", ") { TestType.fromCode(it.testType).titleTe }
                    Surface(
                        onClick = { onNavigate(AppScreen.Tests) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("home_due_tests_alert"),
                        shape = RoundedCornerShape(16.dp),
                        color = CautionAmberTint,
                        border = BorderStroke(2.dp, CautionAmber)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = CautionAmber,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "టెస్ట్ గడువు దగ్గరపడింది: $names",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Test due within 7 days • Tap to view Tests",
                                    fontFamily = JakartaFont,
                                    fontSize = 12.5.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                // Phase 2: 3 medium buttons row below the 4 big buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MediumPhase2Tile(
                        emoji = "👨‍👩‍👧",
                        labelTe = "కుటుంబం",
                        labelEn = "Family",
                        bgColor = CardTeal,
                        testTag = "home_family_button",
                        onClick = { onNavigate(AppScreen.Family) },
                        modifier = Modifier.weight(1f)
                    )
                    MediumPhase2Tile(
                        emoji = "🍚",
                        labelTe = "భోజనం",
                        labelEn = "Food",
                        bgColor = Color(0xFFB45309),
                        testTag = "home_food_button",
                        onClick = { onNavigate(AppScreen.Food) },
                        modifier = Modifier.weight(1f)
                    )
                    MediumPhase2Tile(
                        emoji = "🧪",
                        labelTe = "టెస్టులు",
                        labelEn = "Tests",
                        bgColor = InsulinPurple,
                        testTag = "home_tests_button",
                        onClick = { onNavigate(AppScreen.Tests) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Fixed Bottom Emergency 108 Button + Disclaimer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmPaperBg)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmergencyDialButton(emergencyNumber = emergencyNumber)
                DisclaimerFooter()
            }
        }
    }
}

@Composable
private fun MediumPhase2Tile(
    emoji: String,
    labelTe: String,
    labelEn: String,
    bgColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 82.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = labelTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Text(
                text = labelEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}
