package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BpLogEntity
import com.example.data.SahayamFamilyMember
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen 3 — Corporate Premium Add Reading (Sugar & BP Tabs).
 * Big +/- controls, tap-to-type keyboard input, Telugu voice feedback,
 * Red Warning prompt (Call + WhatsApp family), and Recent Readings history with Delete.
 */
@Composable
fun SahayamAddReadingScreen(
    familyMembers: List<SahayamFamilyMember>,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    onSaveSugar: (value: Int, mealType: SugarMealType) -> Unit,
    onSaveBp: (systolic: Int, diastolic: Int) -> Unit,
    onDeleteSugar: (Long) -> Unit,
    onDeleteBp: (Long) -> Unit,
    onSavedGoHome: () -> Unit
) {
    val context = LocalContext.current
    val speakTe = rememberLocalizedSpeaker(AppLanguage.TE)

    var isSugarTab by remember { mutableStateOf(true) }
    var sugarValue by remember { mutableIntStateOf(128) }
    var sugarMeal by remember { mutableStateOf(SugarMealType.FASTING) }

    var systolic by remember { mutableIntStateOf(128) }
    var diastolic by remember { mutableIntStateOf(82) }
    var pulse by remember { mutableIntStateOf(72) }

    var showTypeSugarDialog by remember { mutableStateOf(false) }
    var warningPromptText by remember { mutableStateOf<Pair<String, String>?>(null) }

    val nowLabel = remember {
        SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).format(Date())
    }
    val histFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH) }

    val isSugarHigh = sugarValue >= 200
    val isSugarLow = sugarValue <= 70
    val isBpHigh = systolic >= 160 || diastolic >= 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("sahayam_add_reading_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BilingualLabel(
            te = "రీడింగ్ నమోదు",
            en = "Add Sugar or BP Reading",
            teSize = 25.sp,
            enSize = 13.5.sp
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Schedule, null, tint = EmPalette.Primary, modifier = Modifier.size(18.dp))
                Text(
                    text = nowLabel,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = EmPalette.Deep
                )
            }
        }

        // 2 Tabs: Sugar | BP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmPalette.Mint, RoundedCornerShape(18.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(true to ("షుగర్" to "Sugar"), false to ("బీపీ" to "BP")).forEach { (sugar, labels) ->
                val active = isSugarTab == sugar
                Surface(
                    onClick = { isSugarTab = sugar },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) EmPalette.Primary else EmPalette.Mint,
                    shadowElevation = if (active) 3.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag(if (sugar) "add_tab_sugar" else "add_tab_bp")
                ) {
                    BilingualLabel(
                        te = labels.first,
                        en = labels.second,
                        teSize = 17.sp,
                        enSize = 11.5.sp,
                        teColor = if (active) EmPalette.White else EmPalette.Deep,
                        enColor = if (active) EmPalette.Mint else EmPalette.Muted,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }

        if (isSugarTab) {
            EmeraldCard(
                borderColor = if (isSugarHigh || isSugarLow) EmPalette.AlertRed else EmPalette.Border,
                borderWidth = if (isSugarHigh || isSugarLow) 2.dp else 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EmeraldStatusPill(
                        label = when {
                            isSugarHigh -> "High Sugar Warning"
                            isSugarLow -> "Low Sugar Warning"
                            else -> "Normal Range"
                        },
                        isWarning = isSugarHigh || isSugarLow
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { showTypeSugarDialog = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$sugarValue",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 62.sp,
                            color = if (isSugarHigh || isSugarLow) EmPalette.AlertRed else EmPalette.Deep
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Icon(Icons.Rounded.Edit, "Tap to type", tint = EmPalette.Primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "mg/dL",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepperPillButton(label = "-5", onClick = { sugarValue = (sugarValue - 5).coerceAtLeast(30) }, modifier = Modifier.weight(1f))
                        StepperIconButton(icon = Icons.Rounded.Remove, cd = "Minus 1", onClick = { sugarValue = (sugarValue - 1).coerceAtLeast(30) })
                        StepperIconButton(icon = Icons.Rounded.Add, cd = "Plus 1", onClick = { sugarValue = (sugarValue + 1).coerceAtMost(600) })
                        StepperPillButton(label = "+5", onClick = { sugarValue = (sugarValue + 5).coerceAtMost(600) }, modifier = Modifier.weight(1f))
                    }

                    BilingualLabel(
                        te = "ఎప్పుడు తీశారు?",
                        en = "Select Reading Time",
                        teSize = 16.sp,
                        enSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            SugarMealType.FASTING to "Fasting",
                            SugarMealType.AFTER_FOOD to "Post Meal",
                            SugarMealType.RANDOM to "Random"
                        ).forEach { (type, en) ->
                            val active = sugarMeal == type
                            Surface(
                                onClick = { sugarMeal = type },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) EmPalette.Primary else EmPalette.MintBg,
                                border = BorderStroke(1.5.dp, if (active) EmPalette.Primary else EmPalette.Border),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                            ) {
                                BilingualLabel(
                                    te = type.labelTe,
                                    en = en,
                                    teSize = 13.sp,
                                    enSize = 11.sp,
                                    teColor = if (active) EmPalette.White else EmPalette.Ink,
                                    enColor = if (active) EmPalette.Mint else EmPalette.Muted,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            EmeraldCard(
                borderColor = if (isBpHigh) EmPalette.AlertRed else EmPalette.Border,
                borderWidth = if (isBpHigh) 2.dp else 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EmeraldStatusPill(
                        label = if (isBpHigh) "High BP Warning" else "Normal Range",
                        isWarning = isBpHigh
                    )

                    Text(
                        text = "$systolic / $diastolic",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 52.sp,
                        color = if (isBpHigh) EmPalette.AlertRed else EmPalette.Deep
                    )
                    Text(
                        text = "mmHg  •  Pulse: $pulse bpm",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = EmPalette.Muted
                    )

                    BpStepperRow(
                        te = "సిస్టోలిక్ (పైన)",
                        en = "Systolic",
                        value = systolic,
                        onMinus = { systolic = (systolic - 2).coerceAtLeast(70) },
                        onPlus = { systolic = (systolic + 2).coerceAtMost(240) }
                    )
                    BpStepperRow(
                        te = "డయాస్టోలిక్ (కింద)",
                        en = "Diastolic",
                        value = diastolic,
                        onMinus = { diastolic = (diastolic - 2).coerceAtLeast(40) },
                        onPlus = { diastolic = (diastolic + 2).coerceAtMost(150) }
                    )
                    BpStepperRow(
                        te = "పల్స్ రేట్",
                        en = "Pulse (bpm)",
                        value = pulse,
                        onMinus = { pulse = (pulse - 1).coerceAtLeast(40) },
                        onPlus = { pulse = (pulse + 1).coerceAtMost(180) }
                    )
                }
            }
        }

        if ((isSugarTab && (isSugarHigh || isSugarLow)) || (!isSugarTab && isBpHigh)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmPalette.AlertTint,
                border = BorderStroke(1.5.dp, EmPalette.AlertRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Warning, null, tint = EmPalette.AlertRed, modifier = Modifier.size(26.dp))
                    Text(
                        text = if (isSugarTab) {
                            if (isSugarHigh) "షుగర్ చాలా ఎక్కువగా ఉంది! సేవ్ చేసి కుటుంబానికి చెప్పండి."
                            else "షుగర్ తక్కువగా ఉంది! వెంటనే గ్లూకోజ్ తీసుకొని కుటుంబానికి చెప్పండి."
                        } else {
                            "బీపీ ఎక్కువగా ఉంది! విశ్రాంతి తీసుకొని కుటుంబానికి చెప్పండి."
                        },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = EmPalette.AlertRed
                    )
                }
            }
        }

        Button(
            onClick = {
                if (isSugarTab) {
                    onSaveSugar(sugarValue, sugarMeal)
                    val voiceTe = when {
                        isSugarHigh -> "జాగ్రత్త! మీ షుగర్ $sugarValue గా ఎక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?"
                        isSugarLow -> "జాగ్రత్త! మీ షుగర్ $sugarValue గా తక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?"
                        else -> "మీ షుగర్ $sugarValue, నార్మల్‌గా ఉంది."
                    }
                    speakTe(voiceTe, "Your sugar is $sugarValue.", 1)
                    if (isSugarHigh || isSugarLow) {
                        warningPromptText = "షుగర్: $sugarValue mg/dL" to "కుటుంబానికి వెంటనే చెప్పాలా? / Alert family member now?"
                    } else {
                        onSavedGoHome()
                    }
                } else {
                    onSaveBp(systolic, diastolic)
                    val voiceTe = if (isBpHigh) {
                        "జాగ్రత్త! మీ బీపీ $systolic బై $diastolic గా ఎక్కువగా ఉంది. కుటుంబానికి చెప్పాలా?"
                    } else {
                        "మీ బీపీ $systolic బై $diastolic, నార్మల్‌గా ఉంది."
                    }
                    speakTe(voiceTe, "Your BP is $systolic over $diastolic.", 1)
                    if (isBpHigh) {
                        warningPromptText = "బీపీ: $systolic/$diastolic mmHg" to "కుటుంబానికి వెంటనే చెప్పాలా? / Alert family member now?"
                    } else {
                        onSavedGoHome()
                    }
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .testTag("add_reading_save_button")
        ) {
            Icon(Icons.Rounded.Check, null, tint = EmPalette.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            BilingualLabel(
                te = "సేవ్ చేయండి",
                en = "Save Reading",
                teSize = 19.sp,
                enSize = 12.sp,
                teColor = EmPalette.White,
                enColor = EmPalette.Mint,
                horizontalAlignment = Alignment.CenterHorizontally
            )
        }

        // Recent Readings History List
        BilingualLabel(
            te = if (isSugarTab) "ఇటీవలి షుగర్ రీడింగ్స్" else "ఇటీవలి బీపీ రీడింగ్స్",
            en = "Recent Saved History",
            teSize = 17.sp,
            enSize = 12.sp
        )
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isSugarTab) {
                    val rec = sugarLogs.take(5)
                    if (rec.isEmpty()) {
                        Text("ఇంకా రీడింగ్స్ లేవు", fontFamily = NotoTeluguFont, color = EmPalette.Muted, modifier = Modifier.padding(8.dp))
                    } else {
                        rec.forEach { log ->
                            val high = log.value >= 200 || log.value <= 70
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EmPalette.MintBg, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.value} mg/dL • ${SugarMealType.fromCode(log.mealType).labelEn}", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                                    Text(histFmt.format(Date(log.timestamp)), fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                                }
                                IconButton(onClick = { onDeleteSugar(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                                }
                            }
                        }
                    }
                } else {
                    val rec = bpLogs.take(5)
                    if (rec.isEmpty()) {
                        Text("ఇంకా రీడింగ్స్ లేవు", fontFamily = NotoTeluguFont, color = EmPalette.Muted, modifier = Modifier.padding(8.dp))
                    } else {
                        rec.forEach { log ->
                            val high = log.systolic >= 160 || log.diastolic >= 100
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EmPalette.MintBg, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.systolic}/${log.diastolic} mmHg", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, color = if (high) EmPalette.AlertRed else EmPalette.Deep)
                                    Text(histFmt.format(Date(log.timestamp)), fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                                }
                                IconButton(onClick = { onDeleteBp(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }

    if (showTypeSugarDialog) {
        var draft by remember { mutableStateOf(sugarValue.toString()) }
        AlertDialog(
            onDismissRequest = { showTypeSugarDialog = false },
            containerColor = EmPalette.White,
            title = { BilingualLabel(te = "షుగర్ నంబర్ టైప్ చేయండి", en = "Enter Sugar (mg/dL)") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.filter { c -> c.isDigit() }.take(3) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        draft.toIntOrNull()?.let { sugarValue = it.coerceIn(30, 600) }
                        showTypeSugarDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary)
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTypeSugarDialog = false }) { Text("Cancel", color = EmPalette.Muted) }
            }
        )
    }

    warningPromptText?.let { (readingTitle, body) ->
        val primaryFamily = familyMembers.firstOrNull()
        val cleanPhone = primaryFamily?.phone.orEmpty().filter { it.isDigit() || it == '+' }
        AlertDialog(
            onDismissRequest = {
                warningPromptText = null
                onSavedGoHome()
            },
            containerColor = EmPalette.White,
            icon = { Icon(Icons.Rounded.Warning, null, tint = EmPalette.AlertRed, modifier = Modifier.size(38.dp)) },
            title = {
                Text(
                    text = readingTitle,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = EmPalette.AlertRed,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "$body\n\n${primaryFamily?.let { "${it.name} (${it.phone})" } ?: "మీ కుటుంబ సభ్యులకు కాల్ చేయండి"}",
                        fontFamily = NotoTeluguFont,
                        fontSize = 15.5.sp,
                        color = EmPalette.Ink,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = {
                            val msg = "SAHAYAM HEALTH ALERT: $readingTitle. Please check on me immediately."
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, msg)
                            }
                            runCatching { context.startActivity(Intent.createChooser(shareIntent, "Alert Family")) }
                        },
                        border = BorderStroke(1.dp, EmPalette.Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = EmPalette.Primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp / SMS పంపండి", color = EmPalette.Primary, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cleanPhone.isNotBlank()) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))) }
                        }
                        warningPromptText = null
                        onSavedGoHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed)
                ) {
                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("కాల్ చేయండి / Call", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        warningPromptText = null
                        onSavedGoHome()
                    }
                ) {
                    Text("తర్వాత / Later", color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun StepperIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = EmPalette.Primary,
        shadowElevation = 3.dp,
        modifier = Modifier.size(56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = cd, tint = EmPalette.White, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun StepperPillButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.Mint,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.height(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = EmPalette.Deep
            )
        }
    }
}

@Composable
private fun BpStepperRow(te: String, en: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EmPalette.MintBg, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BilingualLabel(te = te, en = en, teSize = 15.sp, enSize = 11.5.sp, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(onClick = onMinus, shape = CircleShape, color = EmPalette.White, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Remove, "Minus", tint = EmPalette.Deep)
                }
            }
            Text(
                text = "$value",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = EmPalette.Deep
            )
            Surface(onClick = onPlus, shape = CircleShape, color = EmPalette.Primary, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, "Plus", tint = EmPalette.White)
                }
            }
        }
    }
}
