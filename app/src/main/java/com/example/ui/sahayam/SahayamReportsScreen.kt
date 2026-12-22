package com.example.ui.sahayam

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.data.TestReminderEntity
import com.example.data.WalkLogEntity
import com.example.data.WeightLogEntity
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.PdfReportGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen 5 — Corporate Premium Reports & Graphs.
 * 7/30 day toggle, Avg Sugar/BP/Weight/Walk cards, dual Canvas graphs with legend, recent logs table, PDF & Share.
 */
@Composable
fun SahayamReportsScreen(
    userName: String,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    weightLogs: List<WeightLogEntity>,
    walkLogs: List<WalkLogEntity>,
    medicines: List<MedicineEntity>,
    testReminders: List<TestReminderEntity>,
    emergencyCard: EmergencyCardEntity
) {
    val context = LocalContext.current
    var selectedDays by remember { mutableIntStateOf(7) }

    val cutoffMs = remember(selectedDays) {
        System.currentTimeMillis() - selectedDays * 86_400_000L
    }

    val filteredSugar = remember(sugarLogs, cutoffMs) {
        sugarLogs.filter { it.timestamp >= cutoffMs }.sortedBy { it.timestamp }
    }
    val filteredBp = remember(bpLogs, cutoffMs) {
        bpLogs.filter { it.timestamp >= cutoffMs }.sortedBy { it.timestamp }
    }
    val filteredWalks = remember(walkLogs, cutoffMs) {
        walkLogs.filter { it.timestamp >= cutoffMs }
    }
    val totalWalkMins = filteredWalks.sumOf { it.minutes }
    val totalWalkSteps = filteredWalks.sumOf { it.steps }
    val latestWeightKg = weightLogs.firstOrNull()?.weightKg

    val avgSugar = remember(filteredSugar) {
        if (filteredSugar.isEmpty()) 128 else filteredSugar.map { it.value }.average().toInt()
    }
    val avgSys = remember(filteredBp) {
        if (filteredBp.isEmpty()) 128 else filteredBp.map { it.systolic }.average().toInt()
    }
    val avgDia = remember(filteredBp) {
        if (filteredBp.isEmpty()) 82 else filteredBp.map { it.diastolic }.average().toInt()
    }

    val fmt = remember { SimpleDateFormat("dd/MM", Locale.ENGLISH) }
    val tableFmt = remember { SimpleDateFormat("dd MMM", Locale.ENGLISH) }
    val sugarVals = filteredSugar.map { it.value.toFloat() }
    val sugarLabels = filteredSugar.map { fmt.format(Date(it.timestamp)) }

    val bpSysVals = filteredBp.map { it.systolic.toFloat() }
    val bpDiaVals = filteredBp.map { it.diastolic.toFloat() }
    val bpLabels = filteredBp.map { fmt.format(Date(it.timestamp)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("sahayam_reports_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BilingualLabel(
            te = "ఆరోగ్య రిపోర్ట్స్",
            en = "Sugar, BP, Weight & Walk + Doctor PDF",
            teSize = 25.sp,
            enSize = 13.sp
        )

        // 7 Days / 30 Days Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmPalette.Mint, RoundedCornerShape(16.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(7 to ("7 రోజులు" to "Last 7 Days"), 30 to ("30 రోజులు" to "Last 30 Days")).forEach { (days, labels) ->
                val active = selectedDays == days
                Surface(
                    onClick = { selectedDays = days },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) EmPalette.Primary else EmPalette.Mint,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("reports_days_$days")
                ) {
                    BilingualLabel(
                        te = labels.first,
                        en = labels.second,
                        teSize = 15.sp,
                        enSize = 11.sp,
                        teColor = if (active) EmPalette.White else EmPalette.Deep,
                        enColor = if (active) EmPalette.Mint else EmPalette.Muted,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }

        // Average Sugar & Average BP Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EmeraldCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BilingualLabel(te = "సగటు షుగర్", en = "Avg Sugar", teSize = 14.sp, enSize = 11.5.sp)
                    Text("$avgSugar", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = EmPalette.Deep)
                    EmeraldStatusPill(label = if (avgSugar >= 180) "High" else "Normal", isWarning = avgSugar >= 180)
                }
            }
            EmeraldCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BilingualLabel(te = "సగటు బీపీ", en = "Avg BP", teSize = 14.sp, enSize = 11.5.sp)
                    Text("$avgSys/$avgDia", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = EmPalette.Deep)
                    EmeraldStatusPill(label = if (avgSys >= 145) "Elevated" else "Normal", isWarning = avgSys >= 160)
                }
            }
        }

        // Walking & Weight Summary Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EmeraldCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BilingualLabel(te = "మొత్తం నడక", en = "$selectedDays-Day Walk", teSize = 13.5.sp, enSize = 11.sp)
                    Text("$totalWalkMins min", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = EmPalette.Deep)
                    Text("$totalWalkSteps steps", fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                }
            }
            EmeraldCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BilingualLabel(te = "బరువు", en = "Latest Weight", teSize = 13.5.sp, enSize = 11.sp)
                    Text(if (latestWeightKg != null) "$latestWeightKg kg" else "-- kg", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = EmPalette.Deep)
                    Text("${weightLogs.size} logs saved", fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                }
            }
        }

        // Sugar Graph Card
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BilingualLabel(te = "షుగర్ గ్రాఫ్", en = "Sugar Readings (mg/dL)", teSize = 18.sp, enSize = 12.sp)
                EmeraldTrendChart(primaryValues = sugarVals, labels = sugarLabels, height = 160.dp)
            }
        }

        // BP Graph Card with Legend
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualLabel(te = "బీపీ గ్రాఫ్", en = "Systolic & Diastolic (mmHg)", teSize = 18.sp, enSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(EmPalette.Primary))
                            Text("Sys", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(EmPalette.Deep.copy(alpha = 0.55f)))
                            Text("Dia", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmPalette.Muted)
                        }
                    }
                }
                EmeraldTrendChart(
                    primaryValues = bpSysVals,
                    secondaryValues = bpDiaVals,
                    labels = bpLabels,
                    height = 160.dp
                )
            }
        }

        // Compact Recent Logs Table
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BilingualLabel(te = "రీడింగ్స్ వివరాలు", en = "Recent Sugar & BP Entries", teSize = 17.sp, enSize = 12.sp)
                filteredSugar.reversed().take(5).forEach { s ->
                    val high = s.value >= 200 || s.value <= 70
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Sugar: ${s.value} mg/dL", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                            Text("${tableFmt.format(Date(s.timestamp))} • ${SugarMealType.fromCode(s.mealType).labelEn}", fontSize = 11.5.sp, color = EmPalette.Muted)
                        }
                        EmeraldStatusPill(label = if (high) "High" else "Normal", isWarning = high)
                    }
                }
                filteredBp.reversed().take(3).forEach { b ->
                    val high = b.systolic >= 160 || b.diastolic >= 100
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BP: ${b.systolic}/${b.diastolic} mmHg", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                            Text(tableFmt.format(Date(b.timestamp)), fontSize = 11.5.sp, color = EmPalette.Muted)
                        }
                        EmeraldStatusPill(label = if (high) "High" else "Normal", isWarning = high)
                    }
                }
            }
        }

        // Download PDF Report & Share buttons
        Button(
            onClick = {
                val res = PdfReportGenerator.generateDoctorReportPdf(
                    context = context,
                    sugarLogs30 = sugarLogs,
                    bpLogs30 = bpLogs,
                    weightLogs30 = weightLogs,
                    medicines = medicines,
                    testReminders = testReminders,
                    card = emergencyCard.copy(name = emergencyCard.name.ifBlank { userName })
                )
                res.onSuccess { pdfFile ->
                    Toast.makeText(context, "PDF రిపోర్ట్ తయారైంది! / PDF generated", Toast.LENGTH_SHORT).show()
                    PdfReportGenerator.sharePdfFile(context, pdfFile)
                }.onFailure {
                    Toast.makeText(context, "PDF తయారీలో సమస్య వచ్చింది / Could not create PDF", Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
            modifier = Modifier.fillMaxWidth().height(58.dp).testTag("reports_download_pdf_button")
        ) {
            Icon(Icons.Rounded.PictureAsPdf, null, tint = EmPalette.White, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("PDF రిపోర్ట్ డౌన్‌లోడ్ / Download PDF Report", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = EmPalette.White)
        }

        OutlinedButton(
            onClick = {
                val summary = "Sahayam Health Report ($userName - Last $selectedDays Days)\nAvg Sugar: $avgSugar mg/dL\nAvg BP: $avgSys/$avgDia mmHg\nWalk: $totalWalkMins min ($totalWalkSteps steps)\nActive Medicines: ${medicines.size}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                runCatching { context.startActivity(Intent.createChooser(sendIntent, "Share Health Report")) }
            },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, EmPalette.Primary),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("reports_share_button")
        ) {
            Icon(Icons.Rounded.Share, null, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("షేర్ చేయండి / Share Summary", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmPalette.Primary)
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}
