package com.example.ui.sahayam

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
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
    val s = LocalSahayamStrings.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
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
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("sahayam_reports_screen"),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmPalette.Deep,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderBannerBackground(
                bannerRes = R.drawable.img_banner_reports_1797987377462,
                cornerShape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PageHeaderIconBadge(
                        iconRes = R.drawable.img_graph_icon_1797827056585,
                        contentDescription = s.reportsTitle,
                        size = 44.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.reportsTitle,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.5.sp,
                            color = EmPalette.White,
                            maxLines = 1
                        )
                        Text(
                            text = if (selectedDays == 7) s.reports7Days else s.reports30Days,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = EmPalette.Mint,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 7 Days / 30 Days Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmPalette.Mint, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(7 to s.reports7Days, 30 to s.reports30Days).forEach { (days, label) ->
                val active = selectedDays == days
                Surface(
                    onClick = { selectedDays = days },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) EmPalette.Primary else EmPalette.Mint,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reports_days_$days")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            text = label,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (active) EmPalette.White else EmPalette.Deep
                        )
                    }
                }
            }
        }

        // Average Sugar & Average BP Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EmeraldMintInfoCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(28.dp)) {
                            Image(painterResource(R.drawable.img_sugar_icon_1797827055743), s.reportsAvgSugar, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        }
                        Text(s.reportsAvgSugar, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = EmPalette.Deep)
                    }
                    Text("$avgSugar", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = EmPalette.Ink)
                    EmeraldStatusPill(label = if (avgSugar >= 180) s.high else s.normal, isWarning = avgSugar >= 180)
                }
            }
            EmeraldPeachInfoCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(28.dp)) {
                            Image(painterResource(R.drawable.img_bp_icon_1797827056471), s.reportsAvgBp, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        }
                        Text(s.reportsAvgBp, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = EmPalette.Deep)
                    }
                    Text("$avgSys/$avgDia", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = EmPalette.Ink)
                    EmeraldStatusPill(label = if (avgSys >= 145) s.elevated else s.normal, isWarning = avgSys >= 160)
                }
            }
        }

        // Walking & Weight Summary Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EmeraldCreamInfoCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(26.dp)) {
                            Image(painterResource(R.drawable.img_walking_shoes_icon_1797933515972), s.reportsWalkTotal, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        }
                        Text(s.reportsWalkTotal, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = EmPalette.Deep)
                    }
                    Text("$totalWalkMins min", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = EmPalette.Ink)
                    Text("$totalWalkSteps steps", fontFamily = JakartaFont, fontSize = 11.sp, color = EmPalette.Muted)
                }
            }
            EmeraldMintInfoCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(26.dp)) {
                            Image(painterResource(R.drawable.img_weight_scale_icon_1797933539572), s.reportsLatestWeight, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        }
                        Text(s.reportsLatestWeight, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = EmPalette.Deep)
                    }
                    Text(if (latestWeightKg != null) "$latestWeightKg kg" else "-- kg", fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = EmPalette.Ink)
                    Text("${weightLogs.size} ${s.reportsLogsSaved}", fontFamily = fontFamily, fontSize = 11.sp, color = EmPalette.Muted)
                }
            }
        }

        // Sugar Graph Card
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.reportsSugarGraph, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                EmeraldTrendChart(primaryValues = sugarVals, labels = sugarLabels, height = 130.dp)
            }
        }

        // BP Graph Card with Legend
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.reportsBpGraph, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmPalette.Primary))
                            Text("Sys", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmPalette.Deep.copy(alpha = 0.55f)))
                            Text("Dia", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Muted)
                        }
                    }
                }
                EmeraldTrendChart(
                    primaryValues = bpSysVals,
                    secondaryValues = bpDiaVals,
                    labels = bpLabels,
                    height = 130.dp
                )
            }
        }

        // Compact Recent Logs Table
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.reportsRecentEntries, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                filteredSugar.reversed().take(5).forEach { entry ->
                    val high = entry.value >= 200 || entry.value <= 70
                    val mealLbl = when (SugarMealType.fromCode(entry.mealType)) {
                        SugarMealType.FASTING -> s.addFasting
                        SugarMealType.AFTER_FOOD -> s.addPostMeal
                        SugarMealType.RANDOM -> s.addRandom
                        SugarMealType.NIGHT -> "🌙 ${s.night}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${s.homeSugar}: ${entry.value} mg/dL", fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                            Text("${tableFmt.format(Date(entry.timestamp))} • $mealLbl", fontFamily = fontFamily, fontSize = 10.5.sp, color = EmPalette.Muted)
                        }
                        EmeraldStatusPill(label = if (high) s.high else s.normal, isWarning = high)
                    }
                }
                filteredBp.reversed().take(3).forEach { b ->
                    val high = b.systolic >= 160 || b.diastolic >= 100
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmPalette.MintBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${s.homeBp}: ${b.systolic}/${b.diastolic} mmHg", fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                            Text(tableFmt.format(Date(b.timestamp)), fontSize = 10.5.sp, color = EmPalette.Muted)
                        }
                        EmeraldStatusPill(label = if (high) s.high else s.normal, isWarning = high)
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
                    Toast.makeText(context, s.reportsPdfReady, Toast.LENGTH_SHORT).show()
                    PdfReportGenerator.sharePdfFile(context, pdfFile)
                }.onFailure {
                    Toast.makeText(context, s.reportsPdfFailed, Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reports_download_pdf_button")
        ) {
            Text(s.reportsDownloadPdf, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmPalette.White)
        }

        OutlinedButton(
            onClick = {
                val summary = "${s.reportsTitle} ($userName - ${if (selectedDays == 7) s.reports7Days else s.reports30Days})\n${s.reportsAvgSugar}: $avgSugar mg/dL\n${s.reportsAvgBp}: $avgSys/$avgDia mmHg\n${s.reportsWalkTotal}: $totalWalkMins min ($totalWalkSteps steps)\n${s.homeMedsLabel}: ${medicines.size}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                runCatching { context.startActivity(Intent.createChooser(sendIntent, s.reportsShareSummary)) }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
            border = BorderStroke(1.5.dp, EmPalette.Deep),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reports_share_button")
        ) {
            Text(s.reportsShareSummary, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = EmPalette.Deep)
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
    }
}
