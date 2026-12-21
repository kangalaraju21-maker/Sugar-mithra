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
import com.example.data.BpLogEntity
import com.example.data.WeightLogEntity
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.VoiceNumberButton
import com.example.ui.components.rememberEmergencySpeaker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.BpBlueTint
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
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.BadgeLevel
import com.example.utils.HealthSafetyUtils
import com.example.utils.bpVoiceAnnouncement

@Composable
fun BpLogScreen(
    recentLogs: List<BpLogEntity>,
    weightLogs: List<WeightLogEntity>,
    heightCm: String,
    userName: String = "",
    onSave: (Int, Int) -> Unit,
    onDelete: (Long) -> Unit,
    onSaveWeight: (Double) -> Unit,
    onDeleteWeight: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showWeightPanel by remember { mutableStateOf(false) }
    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var editingSystolic by remember { mutableStateOf(true) }
    var helperMessage by remember { mutableStateOf<String?>(null) }
    var helperLevel by remember { mutableStateOf<BadgeLevel?>(null) }
    var showMachineDialog by remember { mutableStateOf(false) }
    var pauseVoiceToken by remember { mutableStateOf(0) }
    val speakConfirm = rememberEmergencySpeaker()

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
                titleTe = "బీపీ నమోదు",
                titleEn = "Blood Pressure Log (mmHg)",
                accentColor = BpBlue,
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
                // Toggle Button: BP Log vs Weight Log (no extra screen!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { showWeightPanel = false },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("bp_mode_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (!showWeightPanel) BpBlue else SurfaceWhite,
                        border = BorderStroke(2.dp, BpBlue)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "❤️ బీపీ నమోదు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (!showWeightPanel) Color.White else BpBlueDark
                            )
                            Text(
                                text = "BP Log",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (!showWeightPanel) Color.White.copy(alpha = 0.94f) else InkSecondary
                            )
                        }
                    }
                    Surface(
                        onClick = { showWeightPanel = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("weight_mode_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (showWeightPanel) CardTeal else SurfaceWhite,
                        border = BorderStroke(2.dp, CardTeal)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "⚖️ బరువు నమోదు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (showWeightPanel) Color.White else CardTeal
                            )
                            Text(
                                text = "Weight Log",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (showWeightPanel) Color.White.copy(alpha = 0.94f) else InkSecondary
                            )
                        }
                    }
                }

                if (showWeightPanel) {
                    WeightLogPanel(
                        weightLogs = weightLogs,
                        heightCm = heightCm,
                        onSaveWeight = onSaveWeight,
                        onDeleteWeight = onDeleteWeight
                    )
                } else {
                // Two Big Selectable Inputs: Systolic & Diastolic
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BpInputBox(
                        labelTe = "పై నంబరు",
                        labelEn = "Systolic",
                        value = systolic,
                        selected = editingSystolic,
                        onClick = { editingSystolic = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bp_systolic_input")
                    )
                    BpInputBox(
                        labelTe = "కింది నంబరు",
                        labelEn = "Diastolic",
                        value = diastolic,
                        selected = !editingSystolic,
                        onClick = { editingSystolic = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bp_diastolic_input")
                    )
                }

                // Manual Start / Google Popup Mic (prevents mic lockup on Oppo/Realme/OnePlus/Vivo/Samsung)
                VoiceNumberButton(
                    accentColor = CardTeal,
                    autoStart = false,
                    pauseRestartToken = pauseVoiceToken,
                    exampleHintTe = "ఉదా: \"120 బై 80\" అని చెప్పండి",
                    exampleHintEn = "Tap Speak or Google Mic • Say both numbers",
                    onNumbersRecognized = { nums ->
                        if (nums.size >= 2) {
                            val sys = nums[0].toString().take(3)
                            val dia = nums[1].toString().take(3)
                            systolic = sys
                            diastolic = dia
                            helperMessage = "🎙️ వాయిస్ ద్వారా నమోదైంది: $sys / $dia mmHg. చూసి Save నొక్కండి."
                            speakConfirm(
                                "బీపీ $sys బై $dia నమోదు చేశాము. దయచేసి చూసి సేవ్ నొక్కండి.",
                                "BP $sys over $dia entered. Please check and tap Save."
                            )
                        } else if (editingSystolic) {
                            val sys = nums[0].toString().take(3)
                            systolic = sys
                            editingSystolic = false
                            helperMessage = "పై నంబరు: $sys. ఇప్పుడు కింది నంబరు చెప్పండి."
                            speakConfirm(
                                "పై నంబరు $sys. ఇప్పుడు కింది నంబరు చెప్పండి.",
                                "Top number $sys. Now say the bottom number."
                            )
                        } else {
                            val dia = nums[0].toString().take(3)
                            diastolic = dia
                            helperMessage = "కింది నంబరు: $dia. చూసి Save నొక్కండి."
                            speakConfirm(
                                "కింది నంబరు $dia. దయచేసి చూసి సేవ్ నొక్కండి.",
                                "Bottom number $dia. Please check and tap Save."
                            )
                        }
                    },
                    onError = { msg -> helperMessage = msg }
                )

                // Bluetooth BP Machine / Demo Mode button
                Button(
                    onClick = { showMachineDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("bp_machine_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BpBlue,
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
                    val (bgCol, borderCol, inkCol) = when (helperLevel) {
                        BadgeLevel.DANGER -> Triple(SugarRedTint, EmergencyCrimson, EmergencyCrimson)
                        BadgeLevel.CAUTION -> Triple(CautionAmberTint, CautionAmber, Color(0xFF92400E))
                        BadgeLevel.OK -> Triple(MedGreenTint, MedGreen, Color(0xFF14532D))
                        null -> Triple(SoftCreamSurface, BorderStone, InkPrimary)
                    }
                    Surface(
                        color = bgCol,
                        border = BorderStroke(2.dp, borderCol),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bp_voice_feedback_banner")
                    ) {
                        Text(
                            text = helperMessage.orEmpty(),
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            color = inkCol,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                LargeNumberPad(
                    accentColor = BpBlue,
                    onDigit = { d ->
                        helperMessage = null
                        if (editingSystolic) {
                            if (systolic.length < 3) {
                                systolic += d
                                if (systolic.length == 3 && diastolic.isEmpty()) {
                                    editingSystolic = false
                                }
                            }
                        } else {
                            if (diastolic.length < 3) diastolic += d
                        }
                    },
                    onBackspace = {
                        if (editingSystolic) {
                            if (systolic.isNotEmpty()) systolic = systolic.dropLast(1)
                        } else {
                            if (diastolic.isNotEmpty()) diastolic = diastolic.dropLast(1)
                            else editingSystolic = true
                        }
                    },
                    onClear = {
                        if (editingSystolic) systolic = "" else diastolic = ""
                        helperMessage = null
                    }
                )

                Button(
                    onClick = {
                        val sys = systolic.toIntOrNull()
                        val dia = diastolic.toIntOrNull()
                        if (sys == null || dia == null || sys !in 60..280 || dia !in 30..180) {
                            helperLevel = BadgeLevel.DANGER
                            helperMessage = "రెండు సరైన నంబర్లు నమోదు చేయండి / Enter valid Systolic (60–280) & Diastolic (30–180)"
                        } else {
                            val announcement = HealthSafetyUtils.bpVoiceAnnouncement(userName, sys, dia)
                            onSave(sys, dia)
                            systolic = ""
                            diastolic = ""
                            editingSystolic = true
                            helperLevel = announcement.level
                            helperMessage = announcement.textTe
                            pauseVoiceToken += 1
                            // DangerAlertOverlay already speaks 2x on DANGER; speak immediately for OK / CAUTION
                            if (announcement.level != BadgeLevel.DANGER) {
                                speakConfirm(announcement.textTe, announcement.textEn)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .testTag("bp_save_button"),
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
                                text = "No blood pressure readings saved yet.",
                                fontFamily = JakartaFont,
                                fontSize = 15.sp,
                                color = InkSecondary
                            )
                        }
                    }
                } else {
                    recentLogs.take(7).forEach { entry ->
                        val badge = HealthSafetyUtils.bpBadge(entry.systolic, entry.diastolic)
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
                                        text = "${entry.systolic} / ${entry.diastolic} mmHg",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = badgeInk
                                    )
                                    Text(
                                        text = HealthSafetyUtils.formatDateTime(entry.timestamp),
                                        fontFamily = JakartaFont,
                                        fontSize = 14.sp,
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
                }

                Spacer(modifier = Modifier.height(104.dp))
                DisclaimerFooter()
            }
        }
    }

    if (showMachineDialog) {
        com.example.ui.components.BluetoothMachineDialog(
            isSugarMode = false,
            onDismiss = { showMachineDialog = false },
            onSimulatedBp = { sys, dia ->
                systolic = sys.toString()
                diastolic = dia.toString()
                helperMessage = "Demo Machine Value: $sys/$dia mmHg. Save నొక్కే ముందు నిర్ధారించండి / Confirm before Save."
            }
        )
    }
}

@Composable
private fun BpInputBox(
    labelTe: String,
    labelEn: String,
    value: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 108.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) BpBlueTint else SurfaceWhite,
        border = BorderStroke(if (selected) 3.5.dp else 2.dp, if (selected) BpBlue else BorderStone)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = labelTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = if (selected) BpBlueDark else InkPrimary
            )
            Text(
                text = labelEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (value.isEmpty()) "___" else value,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = if (selected) BpBlueDark else InkPrimary
            )
        }
    }
}
