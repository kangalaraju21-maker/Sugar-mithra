package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.GraphMetricTab
import com.example.data.GraphPeriod
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.data.WeightLogEntity
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CardTeal
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.GraphOrange
import com.example.ui.theme.GraphOrangeDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
import com.example.utils.PdfReportGenerator
import java.util.Locale

@Composable
fun GraphScreen(
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    weightLogs: List<WeightLogEntity>,
    walkLogs: List<com.example.data.WalkLogEntity> = emptyList(),
    medicines: List<MedicineEntity>,
    testReminders: List<TestReminderEntity>,
    emergencyCard: EmergencyCardEntity,
    useWeightLbs: Boolean = false,
    countryMode: com.example.utils.CountryMode = com.example.utils.CountryMode.INDIA,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var period by remember { mutableStateOf(GraphPeriod.WEEK) }
    var metricTab by remember { mutableStateOf(GraphMetricTab.SUGAR) }
    var showDoctorReport by remember { mutableStateOf(false) }

    val filteredSugar = remember(sugarLogs, period) {
        HealthSafetyUtils.filterSugarByDays(sugarLogs, period.days)
    }
    val filteredBp = remember(bpLogs, period) {
        HealthSafetyUtils.filterBpByDays(bpLogs, period.days)
    }
    val filteredWeight = remember(weightLogs, period) {
        val cutoff = System.currentTimeMillis() - period.days.toLong() * 24L * 60L * 60L * 1000L
        weightLogs.filter { it.timestamp >= cutoff }.sortedBy { it.timestamp }
    }
    val filteredWalks = remember(walkLogs, period) {
        val cutoff = System.currentTimeMillis() - period.days.toLong() * 24L * 60L * 60L * 1000L
        walkLogs.filter { it.timestamp >= cutoff }.sortedBy { it.timestamp }
    }

    val sugar30 = remember(sugarLogs) { HealthSafetyUtils.filterSugarByDays(sugarLogs, 30) }
    val bp30 = remember(bpLogs) { HealthSafetyUtils.filterBpByDays(bpLogs, 30) }
    val weight30 = remember(weightLogs) {
        val cutoff = System.currentTimeMillis() - 30L * 24L * 60L * 60L * 1000L
        weightLogs.filter { it.timestamp >= cutoff }.sortedBy { it.timestamp }
    }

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
                titleTe = if (showDoctorReport) "డాక్టర్ రిపోర్ట్" else "నా గ్రాఫ్",
                titleEn = if (showDoctorReport) "Doctor Report (30 Days)" else "My Graph & Doctor Report",
                accentColor = if (showDoctorReport) MedGreen else GraphOrange,
                onBack = {
                    if (showDoctorReport) showDoctorReport = false else onBack()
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
                if (showDoctorReport) {
                    DoctorReportPreviewCard(
                        sugarLogs30 = sugar30,
                        bpLogs30 = bp30,
                        weightLogs30 = weight30,
                        medicines = medicines,
                        testReminders = testReminders,
                        card = emergencyCard,
                        onPrintPdf = {
                            PdfReportGenerator.generateDoctorReportPdf(
                                context, sugar30, bp30, weight30, medicines, testReminders, emergencyCard
                            ).onSuccess { file ->
                                PdfReportGenerator.printPdfFile(context, file)
                            }.onFailure {
                                Toast.makeText(context, "PDF రూపొందించలేకపోయాము / PDF failed", Toast.LENGTH_LONG).show()
                            }
                        },
                        onSharePdf = {
                            PdfReportGenerator.generateDoctorReportPdf(
                                context, sugar30, bp30, weight30, medicines, testReminders, emergencyCard
                            ).onSuccess { file ->
                                PdfReportGenerator.sharePdfFile(context, file)
                            }.onFailure {
                                Toast.makeText(context, "PDF పంపలేకపోయాము / Share failed", Toast.LENGTH_LONG).show()
                            }
                        },
                        onShareWhatsApp = {
                            val summary = PdfReportGenerator.buildWhatsAppSummary(
                                emergencyCard, sugar30, bp30, weight30, medicines, testReminders
                            )
                            DateCalcUtils.shareOnWhatsApp(context, summary)
                        },
                        onClose = { showDoctorReport = false }
                    )
                } else {
                    // 3 Metric Tabs: Sugar, BP, Weight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GraphMetricTab.entries.forEach { tab ->
                            val selected = metricTab == tab
                            val tabColor = when (tab) {
                                GraphMetricTab.SUGAR -> SugarRed
                                GraphMetricTab.BP -> BpBlue
                                GraphMetricTab.WEIGHT -> CardTeal
                                GraphMetricTab.WALK -> MedGreen
                            }
                            Surface(
                                onClick = { metricTab = tab },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .testTag("graph_tab_${tab.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) tabColor else SurfaceWhite,
                                border = BorderStroke(2.dp, tabColor)
                            ) {
                                Column(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = tab.labelTe,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (selected) Color.White else tabColor
                                    )
                                    Text(
                                        text = tab.labelEn,
                                        fontFamily = JakartaFont,
                                        fontSize = 11.sp,
                                        color = if (selected) Color.White.copy(alpha = 0.9f) else InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Week / Month Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GraphPeriod.entries.forEach { option ->
                            val selected = period == option
                            Surface(
                                onClick = { period = option },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 64.dp)
                                    .testTag("graph_period_${option.name.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) GraphOrange else SurfaceWhite,
                                border = BorderStroke(2.5.dp, if (selected) GraphOrangeDark else BorderStone)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(
                                        text = option.labelTe,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 21.sp,
                                        color = if (selected) Color.White else InkPrimary
                                    )
                                    Text(
                                        text = "${option.labelEn} (${option.days} days)",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = if (selected) Color.White.copy(alpha = 0.92f) else InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    when (metricTab) {
                        GraphMetricTab.SUGAR -> SugarTrendCard(logs = filteredSugar, period = period)
                        GraphMetricTab.BP -> BpTrendCard(logs = filteredBp, period = period)
                        GraphMetricTab.WEIGHT -> WeightTrendCard(
                            logs = filteredWeight,
                            heightCm = emergencyCard.heightCm,
                            period = period,
                            useWeightLbs = useWeightLbs
                        )
                        GraphMetricTab.WALK -> WalkTrendCard(logs = filteredWalks, period = period, countryMode = countryMode)
                    }

                    // Big Green Doctor Report Button
                    Button(
                        onClick = { showDoctorReport = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp)
                            .testTag("graph_doctor_report_button"),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = "డాక్టర్ రిపోర్ట్",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "📄 డాక్టర్ రిపోర్ట్",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp
                            )
                            Text(
                                text = "Doctor Report • 30-Day PDF & WhatsApp Share",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                DisclaimerFooter()
            }
        }
    }
}

@Composable
private fun WeightTrendCard(
    logs: List<WeightLogEntity>,
    heightCm: String,
    period: GraphPeriod,
    useWeightLbs: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, CardTeal.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "⚖️ బరువు గ్రాఫ్ / Weight (${if (useWeightLbs) "lbs" else "kg"})",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = CardTeal
            )
            if (logs.isEmpty()) {
                EmptyChartBox(
                    textTe = "ఈ ${period.labelTe}లో బరువు నమోదులు లేవు",
                    textEn = "No weight entries in the last ${period.days} days."
                )
            } else {
                val latest = logs.last().weightKg
                val avg = logs.map { it.weightKg }.average()
                val bmi = DateCalcUtils.calculateBmi(latest, heightCm)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile("చివరి / Latest", com.example.utils.AppStrings.formatWeight(latest, useWeightLbs), CardTeal, Modifier.weight(1f))
                    StatMiniTile("సగటు / Avg", com.example.utils.AppStrings.formatWeight(avg, useWeightLbs), BpBlue, Modifier.weight(1f))
                    if (bmi != null) {
                        StatMiniTile("BMI", String.format(Locale.US, "%.1f", bmi), MedGreen, Modifier.weight(1f))
                    }
                }
                if (bmi == null) {
                    Text(
                        text = "మీ ఎత్తు Emergency Card లో ఉంటేనే BMI చూపించండి.",
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = InkSecondary
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(WarmPaperBg, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    val values = logs.map { it.weightKg.toFloat() }
                    val minY = (values.minOrNull() ?: 50f) - 5f
                    val maxY = (values.maxOrNull() ?: 80f) + 5f
                    val span = (maxY - minY).coerceAtLeast(1f)
                    fun yFor(v: Float): Float = size.height - ((v - minY) / span) * size.height

                    val points = values.mapIndexed { idx, v ->
                        val x = if (values.size == 1) size.width / 2f
                        else idx.toFloat() / (values.size - 1).toFloat() * size.width
                        Offset(x, yFor(v))
                    }
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, CardTeal, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    points.forEach { pt ->
                        drawCircle(Color.White, 11f, pt)
                        drawCircle(CardTeal, 7.5f, pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun SugarTrendCard(logs: List<SugarLogEntity>, period: GraphPeriod) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, SugarRed.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🩸 షుగర్ గ్రాఫ్ / Sugar (mg/dL)",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = SugarRed
            )
            if (logs.isEmpty()) {
                EmptyChartBox(
                    textTe = "ఈ ${period.labelTe}లో షుగర్ నమోదులు లేవు",
                    textEn = "No sugar readings in the last ${period.days} days."
                )
            } else {
                val avg = logs.map { it.value }.average().toInt()
                val min = logs.minOf { it.value }
                val max = logs.maxOf { it.value }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile("సగటు / Avg", "$avg", SugarRed, Modifier.weight(1f))
                    StatMiniTile("తక్కువ / Min", "$min", MedGreen, Modifier.weight(1f))
                    StatMiniTile("ఎక్కువ / Max", "$max", GraphOrange, Modifier.weight(1f))
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(WarmPaperBg, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    val values = logs.map { it.value.toFloat() }
                    val minY = minOf(50f, (values.minOrNull() ?: 70f) - 20f)
                    val maxY = maxOf(320f, (values.maxOrNull() ?: 180f) + 20f)
                    val span = (maxY - minY).coerceAtLeast(1f)
                    fun yFor(v: Float): Float = size.height - ((v - minY) / span) * size.height

                    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    listOf(70f, 300f).forEach { threshold ->
                        if (threshold in minY..maxY) {
                            val y = yFor(threshold)
                            drawLine(
                                color = EmergencyCrimson.copy(alpha = 0.45f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 2.5f,
                                pathEffect = dash
                            )
                        }
                    }

                    val points = values.mapIndexed { index, v ->
                        val x = if (values.size == 1) size.width / 2f
                        else index.toFloat() / (values.size - 1).toFloat() * size.width
                        Offset(x, yFor(v))
                    }
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, SugarRed, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    points.forEachIndexed { i, pt ->
                        val ptColor = if (HealthSafetyUtils.isSugarDanger(logs[i].value)) EmergencyCrimson else SugarRed
                        drawCircle(Color.White, 11f, pt)
                        drawCircle(ptColor, 7.5f, pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun BpTrendCard(logs: List<BpLogEntity>, period: GraphPeriod) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, BpBlue.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "❤️ బీపీ గ్రాఫ్ / Blood Pressure (mmHg)",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = BpBlue
            )
            if (logs.isEmpty()) {
                EmptyChartBox(
                    textTe = "ఈ ${period.labelTe}లో బీపీ నమోదులు లేవు",
                    textEn = "No BP readings in the last ${period.days} days."
                )
            } else {
                val avgSys = logs.map { it.systolic }.average().toInt()
                val avgDia = logs.map { it.diastolic }.average().toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile("పై సగటు / Sys", "$avgSys", BpBlue, Modifier.weight(1f))
                    StatMiniTile("కింది సగటు / Dia", "$avgDia", CardTeal, Modifier.weight(1f))
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(WarmPaperBg, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    val minY = 40f
                    val maxY = maxOf(200f, (logs.maxOfOrNull { it.systolic } ?: 160).toFloat() + 20f)
                    val span = (maxY - minY).coerceAtLeast(1f)
                    fun yFor(v: Float): Float = size.height - ((v - minY) / span) * size.height

                    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    drawLine(EmergencyCrimson.copy(alpha = 0.45f), Offset(0f, yFor(180f)), Offset(size.width, yFor(180f)), 2.5f, pathEffect = dash)
                    drawLine(EmergencyCrimson.copy(alpha = 0.35f), Offset(0f, yFor(110f)), Offset(size.width, yFor(110f)), 2f, pathEffect = dash)

                    val sysPoints = logs.mapIndexed { idx, e ->
                        val x = if (logs.size == 1) size.width / 2f
                        else idx.toFloat() / (logs.size - 1).toFloat() * size.width
                        Offset(x, yFor(e.systolic.toFloat()))
                    }
                    val diaPoints = logs.mapIndexed { idx, e ->
                        val x = if (logs.size == 1) size.width / 2f
                        else idx.toFloat() / (logs.size - 1).toFloat() * size.width
                        Offset(x, yFor(e.diastolic.toFloat()))
                    }
                    if (logs.size > 1) {
                        val sysPath = Path().apply { moveTo(sysPoints.first().x, sysPoints.first().y); sysPoints.drop(1).forEach { lineTo(it.x, it.y) } }
                        val diaPath = Path().apply { moveTo(diaPoints.first().x, diaPoints.first().y); diaPoints.drop(1).forEach { lineTo(it.x, it.y) } }
                        drawPath(sysPath, BpBlue, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(diaPath, CardTeal, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    sysPoints.forEach { pt -> drawCircle(Color.White, 10f, pt); drawCircle(BpBlue, 7f, pt) }
                    diaPoints.forEach { pt -> drawCircle(Color.White, 10f, pt); drawCircle(CardTeal, 7f, pt) }
                }
            }
        }
    }
}

@Composable
private fun DoctorReportPreviewCard(
    sugarLogs30: List<SugarLogEntity>,
    bpLogs30: List<BpLogEntity>,
    weightLogs30: List<WeightLogEntity>,
    medicines: List<MedicineEntity>,
    testReminders: List<TestReminderEntity>,
    card: EmergencyCardEntity,
    onPrintPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doctor_report_preview"),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(3.dp, MedGreen)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "డాక్టర్ రిపోర్ట్ (గత 30 రోజులు)",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                color = MedGreenDark
            )
            Text(
                text = "Patient: ${card.name.ifBlank { "-" }}  |  Age: ${card.age.ifBlank { "-" }}  |  Blood: ${card.bloodGroup.ifBlank { "-" }}",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = InkPrimary
            )
            HorizontalDivider()

            Text("🧪 టెస్ట్ విలువలు / Lab Tests", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkPrimary)
            testReminders.forEach { rem ->
                val t = TestType.fromCode(rem.testType)
                val v = rem.lastValue.ifBlank { "-" }
                Text(
                    text = "• ${t.titleEn}: $v ${if (v != "-") t.unitHint else ""}",
                    fontFamily = JakartaFont,
                    fontSize = 14.5.sp,
                    color = InkPrimary
                )
            }
            HorizontalDivider()

            Text("💊 మందుల జాబితా / Medicines (${medicines.size})", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkPrimary)
            if (medicines.isEmpty()) {
                Text("మందులు లేవు / None", fontFamily = NotoTeluguFont, fontSize = 15.sp, color = InkSecondary)
            } else {
                medicines.forEach { m ->
                    Text(
                        text = "• ${m.name} — ${m.dose.ifBlank { "-" }} @ ${m.timeLabel}",
                        fontFamily = NotoTeluguFont,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
                }
            }
            HorizontalDivider()

            Text("🩸 షుగర్ (30 రోజులు): ${sugarLogs30.size} నమోదులు", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SugarRed)
            sugarLogs30.sortedByDescending { it.timestamp }.take(10).forEach { e ->
                Text(
                    text = "• ${HealthSafetyUtils.formatShortDate(e.timestamp)}: ${e.value} mg/dL (${SugarMealType.fromCode(e.mealType).labelEn})",
                    fontFamily = JakartaFont,
                    fontSize = 14.sp
                )
            }
            HorizontalDivider()

            Text("❤️ బీపీ (30 రోజులు): ${bpLogs30.size} నమోదులు", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BpBlue)
            bpLogs30.sortedByDescending { it.timestamp }.take(10).forEach { e ->
                Text(
                    text = "• ${HealthSafetyUtils.formatShortDate(e.timestamp)}: ${e.systolic}/${e.diastolic} mmHg",
                    fontFamily = JakartaFont,
                    fontSize = 14.sp
                )
            }
            HorizontalDivider()

            Text("⚖️ బరువు (30 రోజులు): ${weightLogs30.size} నమోదులు", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = CardTeal)
            weightLogs30.sortedByDescending { it.timestamp }.take(10).forEach { e ->
                Text(
                    text = "• ${HealthSafetyUtils.formatShortDate(e.timestamp)}: ${e.weightKg} kg",
                    fontFamily = JakartaFont,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onPrintPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
                    .testTag("doctor_report_print_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Print / PDF Save", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }

            Button(
                onClick = onShareWhatsApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
                    .testTag("doctor_report_whatsapp_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("WhatsApp లో పంపండి / Share", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }

            OutlinedButton(
                onClick = onSharePdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("PDF ఫైల్ పంపండి / Share PDF File", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }

            OutlinedButton(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("వెనుకకు / Back to Graph", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun StatMiniTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = SoftCreamSurface, shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = color)
            Text(text = label, fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = InkSecondary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun WalkTrendCard(
    logs: List<com.example.data.WalkLogEntity>,
    period: GraphPeriod,
    countryMode: com.example.utils.CountryMode
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, MedGreen.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🚶 నడక గ్రాఫ్ / Walking (min)",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = MedGreenDark
            )
            if (logs.isEmpty()) {
                EmptyChartBox(
                    textTe = "ఈ ${period.labelTe}లో నడక నమోదులు లేవు",
                    textEn = "No walk entries in the last ${period.days} days."
                )
            } else {
                val totalMin = logs.sumOf { it.minutes }
                val totalSteps = logs.sumOf { it.steps }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile("మొత్తం / Total", "$totalMin min", MedGreenDark, Modifier.weight(1f))
                    StatMiniTile("అడుగులు / Steps", "$totalSteps", CardTeal, Modifier.weight(1f))
                }
                val maxMin = (logs.maxOfOrNull { it.minutes } ?: 30).coerceAtLeast(30).toFloat()
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(WarmPaperBg, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    val barCount = logs.size.coerceAtLeast(1)
                    val gap = 12f
                    val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(14f)
                    logs.forEachIndexed { idx, entry ->
                        val h = (entry.minutes.toFloat() / maxMin) * size.height
                        val x = idx * (barWidth + gap)
                        drawRect(
                            color = if (entry.minutes >= 30) MedGreen else CardTeal,
                            topLeft = Offset(x, size.height - h),
                            size = androidx.compose.ui.geometry.Size(barWidth, h)
                        )
                    }
                }
                logs.takeLast(5).reversed().forEach { e ->
                    Text(
                        text = "• ${com.example.utils.AppStrings.formatDate(e.timestamp, countryMode)}: ${e.minutes} min" + if (e.steps > 0) " (${e.steps} steps)" else "",
                        fontFamily = JakartaFont,
                        fontSize = 13.5.sp,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyChartBox(textTe: String, textEn: String) {
    Surface(modifier = Modifier.fillMaxWidth(), color = SoftCreamSurface, shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = textTe, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkSecondary, textAlign = TextAlign.Center)
            Text(text = textEn, fontFamily = JakartaFont, fontSize = 14.sp, color = InkSecondary, textAlign = TextAlign.Center)
        }
    }
}
