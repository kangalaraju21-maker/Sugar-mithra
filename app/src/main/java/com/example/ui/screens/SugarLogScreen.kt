package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.VoiceNumberButton
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.BadgeLevel
import com.example.utils.HealthSafetyUtils

@Composable
fun SugarLogScreen(
    recentLogs: List<SugarLogEntity>,
    onSave: (Int, SugarMealType) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var digits by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf(SugarMealType.FASTING) }
    var helperMessage by remember { mutableStateOf<String?>(null) }
    var showMachineDialog by remember { mutableStateOf(false) }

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
            SahayamTopBar(
                titleTe = "షుగర్ నమోదు",
                titleEn = "Sugar Log (mg/dL)",
                accentColor = SugarRed,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Big Numeric Display
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sugar_value_display"),
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(3.dp, SugarRed)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (digits.isEmpty()) "___" else digits,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 54.sp,
                            lineHeight = 60.sp,
                            color = SugarRedDark
                        )
                        Text(
                            text = "mg/dL • ${mealType.labelTe} / ${mealType.labelEn}",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = InkSecondary
                        )
                    }
                }

                // Fasting / After Food / Night big toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SugarMealType.entries.forEach { option ->
                        val selected = mealType == option
                        Surface(
                            onClick = { mealType = option },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 66.dp)
                                .testTag("sugar_meal_${option.code.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SugarRed else SurfaceWhite,
                            border = BorderStroke(2.dp, if (selected) SugarRedDark else BorderStone)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = option.labelTe,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 18.sp,
                                    color = if (selected) Color.White else InkPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = option.labelEn,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.92f) else InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Voice Input Button (te-IN)
                VoiceNumberButton(
                    accentColor = CardTeal,
                    onNumbersRecognized = { nums ->
                        digits = nums.first().toString().take(3)
                        helperMessage = "వాయిస్ ద్వారా వచ్చింది / Filled by voice: $digits"
                    },
                    onError = { msg -> helperMessage = msg }
                )

                // Bluetooth Glucometer / Demo Mode button
                Button(
                    onClick = { showMachineDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("sugar_machine_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1D4ED8),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "🔵 మెషిన్ నుంచి తీసుకో / Get from Machine",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }

                if (!helperMessage.isNullOrBlank()) {
                    Surface(
                        color = SoftCreamSurface,
                        border = BorderStroke(1.5.dp, BorderStone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = helperMessage.orEmpty(),
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = InkPrimary,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Big Number Pad
                LargeNumberPad(
                    accentColor = SugarRed,
                    onDigit = { d ->
                        if (digits.length < 3) {
                            helperMessage = null
                            digits += d
                        }
                    },
                    onBackspace = { if (digits.isNotEmpty()) digits = digits.dropLast(1) },
                    onClear = {
                        digits = ""
                        helperMessage = null
                    }
                )

                // Big Save Button
                Button(
                    onClick = {
                        val value = digits.toIntOrNull()
                        if (value == null || value !in 20..650) {
                            helperMessage = "దయచేసి సరైన నంబరు నమోదు చేయండి (20 - 650) / Enter a valid reading (20–650)"
                        } else {
                            onSave(value, mealType)
                            digits = ""
                            helperMessage = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .testTag("sugar_save_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = "భద్రపరచు", modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "భద్రపరచు / Save",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Last 7 entries
                Text(
                    text = "చివరి 7 నమోదులు / Last 7 Entries",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = InkPrimary
                )

                if (recentLogs.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, BorderStone)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ఇంకా నమోదులు లేవు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = InkSecondary
                            )
                            Text(
                                text = "No sugar readings saved yet.",
                                fontFamily = JakartaFont,
                                fontSize = 15.sp,
                                color = InkSecondary
                            )
                        }
                    }
                } else {
                    recentLogs.take(7).forEach { entry ->
                        val meal = SugarMealType.fromCode(entry.mealType)
                        val badge = HealthSafetyUtils.sugarBadge(entry.value)
                        val (badgeBg, badgeInk) = when (badge.level) {
                            BadgeLevel.DANGER -> SugarRedTint to EmergencyCrimson
                            BadgeLevel.CAUTION -> CautionAmberTint to CautionAmber
                            BadgeLevel.OK -> MedGreenTint to MedGreen
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.5.dp, BorderStone)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.value} mg/dL",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = badgeInk
                                    )
                                    Text(
                                        text = "${meal.labelTe} / ${meal.labelEn}",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = HealthSafetyUtils.formatDateTime(entry.timestamp),
                                        fontFamily = JakartaFont,
                                        fontSize = 13.sp,
                                        color = InkSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        color = badgeBg,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = badge.text,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = badgeInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        onClick = { onDelete(entry.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = SoftCreamSurface,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Rounded.Delete,
                                                contentDescription = stringResource(R.string.cd_delete),
                                                tint = InkSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "తీసివేయి",
                                                fontFamily = NotoTeluguFont,
                                                fontSize = 13.sp,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(76.dp))
                DisclaimerFooter()
            }
        }
    }

    if (showMachineDialog) {
        com.example.ui.components.BluetoothMachineDialog(
            isSugarMode = true,
            onDismiss = { showMachineDialog = false },
            onSimulatedSugar = { sample ->
                digits = sample.toString()
                helperMessage = "Demo Machine Value: $sample mg/dL. Save నొక్కే ముందు నిర్ధారించండి / Confirm before Save."
            }
        )
    }
}
