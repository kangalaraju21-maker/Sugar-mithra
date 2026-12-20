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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils

@Composable
fun FamilyScreen(
    familyCode: String,
    emergencyCard: EmergencyCardEntity,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    medicines: List<MedicineEntity>,
    onRegenerateCode: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var enteredCode by remember { mutableStateOf("") }
    var viewingReadOnly by remember { mutableStateOf(false) }
    var codeError by remember { mutableStateOf<String?>(null) }

    val todayKey = HealthSafetyUtils.todayDateKey()
    val sugar7Days = remember(sugarLogs) { HealthSafetyUtils.filterSugarByDays(sugarLogs, 7).sortedByDescending { it.timestamp } }
    val bp7Days = remember(bpLogs) { HealthSafetyUtils.filterBpByDays(bpLogs, 7).sortedByDescending { it.timestamp } }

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
                titleTe = "కుటుంబం వ్యూ",
                titleEn = "Family Remote View",
                accentColor = CardTeal,
                onBack = {
                    if (viewingReadOnly) viewingReadOnly = false else onBack()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Offline simulated sync note
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.5.dp, CautionAmber)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "☁️ ఇంటర్నెట్ ఉన్నప్పుడు sync అవుతుంది",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Syncs when internet is available (Local offline preview mode)",
                            fontFamily = JakartaFont,
                            fontSize = 13.sp,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!viewingReadOnly) {
                    // My 6-digit Family Code Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.5.dp, CardTeal)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FamilyRestroom,
                                contentDescription = null,
                                tint = CardTeal,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "నా కోడ్ / My Code",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = InkPrimary
                            )
                            Surface(
                                color = CardTealTint,
                                border = BorderStroke(2.dp, CardTeal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = familyCode.chunked(3).joinToString(" "),
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 42.sp,
                                    letterSpacing = 6.sp,
                                    color = CardTeal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .padding(vertical = 14.dp)
                                        .testTag("family_my_code_text")
                                )
                            }

                            Button(
                                onClick = {
                                    val name = emergencyCard.name.ifBlank { "నా ఆరోగ్యం" }
                                    val msg = "సహాయం / Sahayam కుటుంబ కోడ్ ($name): $familyCode\nఈ కోడ్ ఉపయోగించి నా షుగర్, బీపీ మరియు మందుల వివరాలు చూడవచ్చు.\nUse this code in Sahayam Family View."
                                    DateCalcUtils.shareOnWhatsApp(context, msg)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 68.dp)
                                    .testTag("family_share_code_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "కోడ్ షేర్ చేయండి / Share Code",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }

                            OutlinedButton(
                                onClick = onRegenerateCode,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "కొత్త కోడ్ మార్చండి / New Code",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp
                                )
                            }
                        }
                    }

                    // Enter Code for Read-Only Family View Mode
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.dp, BpBlue)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "కుటుంబ సభ్యుని వ్యూ (Read-Only)",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = BpBlue
                            )
                            Text(
                                text = "6 అంకెల కోడ్ నమోదు చేసి వివరాలు చూడండి / Enter 6-digit code to view summary",
                                fontFamily = NotoTeluguFont,
                                fontSize = 16.sp,
                                color = InkSecondary
                            )
                            OutlinedTextField(
                                value = enteredCode,
                                onValueChange = { raw ->
                                    enteredCode = raw.filter { it.isDigit() }.take(6)
                                    codeError = null
                                },
                                label = {
                                    Text("6 అంకెల కోడ్ / Enter Code", fontFamily = NotoTeluguFont, fontSize = 17.sp)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("family_enter_code_input")
                            )
                            if (!codeError.isNullOrBlank()) {
                                Text(
                                    text = codeError.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = EmergencyCrimson
                                )
                            }
                            Button(
                                onClick = {
                                    if (enteredCode == familyCode) {
                                        viewingReadOnly = true
                                        codeError = null
                                    } else {
                                        codeError = "తప్పు కోడ్. పైనున్న నా కోడ్ నమోదు చేయండి / Code does not match saved code."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 66.dp)
                                    .testTag("family_open_view_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "వివరాలు చూడండి / Open Family View",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                } else {
                    // READ-ONLY FAMILY VIEW MODE
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_readonly_summary"),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(3.dp, CardTeal)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${emergencyCard.name.ifBlank { "కుటుంబ సభ్యుడు" }} — ఆరోగ్య సారాంశం",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                color = CardTeal
                            )
                            Text(
                                text = "Read-Only Family Summary • Code: $familyCode",
                                fontFamily = JakartaFont,
                                fontSize = 14.sp,
                                color = InkSecondary
                            )

                            val lastSugar = sugarLogs.firstOrNull()
                            val lastBp = bpLogs.firstOrNull()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = SugarRedTint,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, SugarRed)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("చివరి షుగర్", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SugarRed)
                                        Text(
                                            text = lastSugar?.let { "${it.value}" } ?: "--",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 30.sp,
                                            color = SugarRed
                                        )
                                        Text(
                                            text = lastSugar?.let { "mg/dL • ${HealthSafetyUtils.formatShortDate(it.timestamp)}" } ?: "No entry",
                                            fontFamily = JakartaFont,
                                            fontSize = 12.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = BpBlueTint,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, BpBlue)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("చివరి బీపీ", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BpBlue)
                                        Text(
                                            text = lastBp?.let { "${it.systolic}/${it.diastolic}" } ?: "--/--",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 26.sp,
                                            color = BpBlue
                                        )
                                        Text(
                                            text = lastBp?.let { "mmHg • ${HealthSafetyUtils.formatShortDate(it.timestamp)}" } ?: "No entry",
                                            fontFamily = JakartaFont,
                                            fontSize = 12.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            Text(
                                text = "ఈరోజు మందులు / Today Medicines",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = InkPrimary
                            )
                            if (medicines.isEmpty()) {
                                Text("మందులు నమోదు కాలేదు / None added", fontFamily = NotoTeluguFont, fontSize = 16.sp, color = InkSecondary)
                            } else {
                                medicines.forEach { med ->
                                    val taken = med.lastTakenDate == todayKey
                                    Surface(
                                        color = if (taken) MedGreenTint else SugarRedTint,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(med.name, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkPrimary)
                                                Text("${med.dose} • ${med.timeLabel}", fontFamily = JakartaFont, fontSize = 13.sp, color = InkSecondary)
                                            }
                                            Text(
                                                text = if (taken) "✓ Taken" else "✕ Missed",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = if (taken) MedGreenDark else SugarRed
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider()

                            Text(
                                text = "చివరి 7 రోజుల నమోదులు / Last 7 Days",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = InkPrimary
                            )
                            if (sugar7Days.isEmpty() && bp7Days.isEmpty()) {
                                Text("గత 7 రోజులలో నమోదులు లేవు / No entries in last 7 days", fontFamily = NotoTeluguFont, fontSize = 16.sp, color = InkSecondary)
                            } else {
                                sugar7Days.take(7).forEach { e ->
                                    val meal = SugarMealType.fromCode(e.mealType).labelTe
                                    Text(
                                        text = "🩸 ${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.value} mg/dL ($meal)",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 16.sp,
                                        color = InkPrimary
                                    )
                                }
                                bp7Days.take(7).forEach { e ->
                                    Text(
                                        text = "❤️ ${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.systolic}/${e.diastolic} mmHg",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 16.sp,
                                        color = InkPrimary
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { viewingReadOnly = false },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("వెనుకకు / Exit Family View", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                DisclaimerFooter()
            }
        }
    }
}
