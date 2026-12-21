package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlertLevel
import com.example.data.AshaNoteEntity
import com.example.data.DemoAshaPatient
import com.example.data.Phase3DemoData
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.BpBlueTint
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
import com.example.utils.AppLanguage
import com.example.utils.AppStrings

@Composable
fun AshaDashboardScreen(
    notes: List<AshaNoteEntity>,
    language: AppLanguage,
    useWeightLbs: Boolean,
    deviceFamilyCode: String = "",
    deviceSugarLatest: String = "—",
    deviceBpLatest: String = "—",
    deviceWeightLatest: String = "—",
    deviceMedicinesTakenSummary: String = "0/0",
    deviceLastSymptomResult: String = "—",
    onSaveNote: (String, String) -> Unit,
    onSwitchToPatient: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var homeVisitOnly by remember { mutableStateOf(false) }
    var selectedPatient by remember { mutableStateOf<DemoAshaPatient?>(null) }

    BackHandler {
        if (selectedPatient != null) {
            selectedPatient = null
        } else {
            onSwitchToPatient()
        }
    }

    val allPatients = Phase3DemoData.ashaPatients
    val filteredPatients = remember(searchQuery, homeVisitOnly) {
        allPatients.filter { p ->
            val visitMatch = !homeVisitOnly || p.daysSinceLastLog >= 3
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isBlank() ||
                p.familyCode.contains(q) ||
                p.phone.contains(q) ||
                p.nameEn.lowercase().contains(q) ||
                p.nameTe.contains(q) ||
                p.villageEn.lowercase().contains(q)
            visitMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .navigationBarsPadding()
            .testTag("asha_dashboard_screen")
    ) {
        val active = selectedPatient
        SahayamTopBar(
            titleTe = if (active != null) active.nameTe else "ASHA డ్యాష్‌బోర్డ్",
            titleEn = if (active != null) "${active.nameEn} • ${active.villageEn}" else "Clinic Demo (10 Patients)",
            accentColor = BpBlue,
            onBack = {
                if (active != null) selectedPatient = null else onSwitchToPatient()
            }
        )

        if (active == null) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("asha_search_input"),
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = BpBlue)
                        },
                        label = {
                            Text(
                                text = "కుటుంబ కోడ్ / ఫోన్ / పేరు / Search",
                                fontFamily = NotoTeluguFont,
                                fontSize = 15.sp
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { homeVisitOnly = !homeVisitOnly },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("asha_home_visit_filter"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (homeVisitOnly) CautionAmber else CautionAmberTint,
                            border = BorderStroke(2.dp, CautionAmber)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = "Home Visit Due",
                                    tint = if (homeVisitOnly) Color.White else CautionAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "ఇంటికి వెళ్లాలి",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (homeVisitOnly) Color.White else CautionAmber
                                    )
                                    Text(
                                        text = "Home Visit Due (3+ days)",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (homeVisitOnly) Color.White else InkSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onSwitchToPatient,
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("asha_switch_patient_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(2.dp, BorderStone)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwitchAccount,
                                    contentDescription = "Switch to Patient Mode",
                                    tint = BpBlueDark,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "రోగి మోడ్",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = BpBlueDark
                                )
                            }
                        }
                    }
                }

                item {
                    val redCount = allPatients.count { it.alertLevel == AlertLevel.RED }
                    val visitCount = allPatients.count { it.daysSinceLastLog >= 3 }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BpBlueTint,
                        border = BorderStroke(1.5.dp, BpBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "మొత్తం: ${allPatients.size}",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = BpBlueDark
                            )
                            Text(
                                text = "ప్రమాదం: $redCount",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = SugarRed
                            )
                            Text(
                                text = "విజిట్: $visitCount",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CautionAmber
                            )
                        }
                    }
                }

                if (deviceFamilyCode.isNotBlank() &&
                    (searchQuery.isBlank() || deviceFamilyCode.contains(searchQuery.trim()))
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MedGreenTint,
                            border = BorderStroke(2.dp, MedGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("asha_device_family_sync_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🟢 ఈ ఫోన్ Sync రికార్డు / Code: $deviceFamilyCode",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MedGreenDark
                                )
                                Text(
                                    text = "Sugar: $deviceSugarLatest • BP: $deviceBpLatest • Wt: $deviceWeightLatest",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Medicines Today: $deviceMedicinesTakenSummary • Symptom: $deviceLastSymptomResult",
                                    fontFamily = JakartaFont,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                items(filteredPatients, key = { it.id }) { patient ->
                    PatientRowCard(
                        patient = patient,
                        onClick = { selectedPatient = patient }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Demo data only — రోగి మోడ్‌లో ఇతర రోగులు కనిపించరు.",
                        fontFamily = NotoTeluguFont,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        } else {
            val savedNote = notes.firstOrNull { it.patientId == active.id }?.note.orEmpty()
            AshaPatientDetail(
                patient = active,
                existingNote = savedNote,
                useWeightLbs = useWeightLbs,
                onSaveNote = { onSaveNote(active.id, it) },
                modifier = Modifier.weight(1f)
            )
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            DisclaimerFooter(language = language)
        }
    }
}

@Composable
private fun PatientRowCard(
    patient: DemoAshaPatient,
    onClick: () -> Unit
) {
    val (badgeBg, badgeFg) = when (patient.alertLevel) {
        AlertLevel.RED -> SugarRedTint to SugarRed
        AlertLevel.YELLOW -> CautionAmberTint to CautionAmber
        AlertLevel.GREEN -> MedGreenTint to MedGreenDark
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("asha_patient_${patient.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, if (patient.alertLevel == AlertLevel.RED) EmergencyCrimson else BorderStone)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = BpBlueDark,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${patient.nameTe} (${patient.age})",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = "${patient.nameEn} • ${patient.villageTe} / ${patient.villageEn}",
                            fontFamily = JakartaFont,
                            fontSize = 13.sp,
                            color = InkSecondary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    border = BorderStroke(1.5.dp, badgeFg)
                ) {
                    Text(
                        text = "${patient.alertLevel.labelTe} / ${patient.alertLevel.labelEn}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sugar: ${patient.lastSugar}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (patient.lastSugar > 300 || patient.lastSugar < 70) SugarRed else InkPrimary
                )
                Text(
                    text = "BP: ${patient.lastBpSystolic}/${patient.lastBpDiastolic}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (patient.lastBpSystolic > 180 || patient.lastBpDiastolic > 110) SugarRed else InkPrimary
                )
                Text(
                    text = if (patient.medicineTakenToday) "మందు: అవును" else "మందు: లేదు",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (patient.medicineTakenToday) MedGreen else SugarRed
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Code: ${patient.familyCode} • ${patient.phone}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
                if (patient.daysSinceLastLog >= 3) {
                    Text(
                        text = "ఇంటికి వెళ్లాలి (${patient.daysSinceLastLog}d)",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CautionAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun AshaPatientDetail(
    patient: DemoAshaPatient,
    existingNote: String,
    useWeightLbs: Boolean,
    onSaveNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var noteDraft by remember(patient.id, existingNote) { mutableStateOf(existingNote) }

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(2.dp, BorderStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "చివరి 30 రోజుల వివరాలు / Last 30 Days",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = BpBlueDark
                    )
                    Text(
                        text = "Sugar (mg/dL): ${patient.history30DaySugar.joinToString(" → ")}",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "BP (mmHg): ${patient.history30DayBp.joinToString(" → ")}",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "Weight: ${patient.history30DayWeight.joinToString(" → ") { AppStrings.formatWeight(it, useWeightLbs) }}",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = InkPrimary
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MedGreenTint,
                border = BorderStroke(1.5.dp, MedGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "మందులు / Medicines",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MedGreenDark
                    )
                    patient.medicines.forEach { med ->
                        Text(text = "• $med", fontFamily = JakartaFont, fontSize = 15.sp, color = InkPrimary)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CautionAmberTint,
                border = BorderStroke(1.5.dp, CautionAmber),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "టెస్ట్ బాకీ / Tests Due",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CautionAmber
                    )
                    patient.testsDue.forEach { t ->
                        Text(text = "• $t", fontFamily = JakartaFont, fontSize = 15.sp, color = InkPrimary)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftCreamSurface,
                border = BorderStroke(2.dp, BorderStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NoteAdd, contentDescription = null, tint = BpBlue)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ASHA నోట్ / Patient Note",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkPrimary
                        )
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("asha_note_input"),
                        placeholder = {
                            Text("విజిట్ వివరాలు రాయండి / Write visit note...")
                        },
                        minLines = 3
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onSaveNote(noteDraft) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .testTag("asha_save_note_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                        ) {
                            Text(
                                text = "నోట్ భద్రపరచు / Save Note",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                        if (noteDraft.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    noteDraft = ""
                                    onSaveNote("")
                                },
                                modifier = Modifier.heightIn(min = 54.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
    }
}
