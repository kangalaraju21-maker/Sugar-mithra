package com.example.ui.sahayam

import android.app.TimePickerDialog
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MedicineCategory
import com.example.data.MedicineEntity
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import java.util.Locale

private val TABLET_CATALOG = listOf(
    "Metformin" to MedicineCategory.SUGAR,
    "Glimepiride" to MedicineCategory.SUGAR,
    "Telma" to MedicineCategory.BP,
    "Amlodipine" to MedicineCategory.BP,
    "Insulin" to MedicineCategory.INSULIN,
    "Gliclazide" to MedicineCategory.SUGAR,
    "Losartan" to MedicineCategory.BP,
    "Sitagliptin" to MedicineCategory.SUGAR,
    "Ecosprin" to MedicineCategory.BP,
    "Atorvastatin" to MedicineCategory.BP,
    "Other / ఇతర మందు" to MedicineCategory.SUGAR
)

private val TIME_SLOTS = listOf("07:00 AM", "08:00 AM", "01:00 PM", "08:00 PM", "09:00 PM")

/**
 * Screen 4 — Corporate Premium Medicines & Reminders.
 * Pending/Taken filter, Custom tablet & TimePickerDialog, Stock Refill badge, AlarmManager & Telugu voice prompt.
 */
@Composable
fun SahayamMedicineScreen(
    medicines: List<MedicineEntity>,
    onToggleTaken: (MedicineEntity) -> Unit,
    onUpdateTabletsLeft: (MedicineEntity, Int) -> Unit,
    onAddMedicine: (name: String, timeLabel: String, category: MedicineCategory, dose: String, whenToTake: String) -> Unit,
    onDeleteMedicine: (MedicineEntity) -> Unit
) {
    val speakTe = rememberLocalizedSpeaker(AppLanguage.TE)
    var showAddDialog by remember { mutableStateOf(false) }
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Pending, 2=Taken

    val todayKey = HealthSafetyUtils.todayDateKey()
    val takenCount = medicines.count { it.lastTakenDate == todayKey }
    val filteredMedicines = remember(medicines, filterMode, todayKey) {
        when (filterMode) {
            1 -> medicines.filter { it.lastTakenDate != todayKey }
            2 -> medicines.filter { it.lastTakenDate == todayKey }
            else -> medicines
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("sahayam_medicine_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BilingualLabel(
                te = "ఈరోజు మందులు",
                en = "Today's Medicines • $takenCount/${medicines.size} taken",
                teSize = 24.sp,
                enSize = 13.sp
            )
            Surface(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                color = EmPalette.Primary,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("medicine_add_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, null, tint = EmPalette.White, modifier = Modifier.size(20.dp))
                    Text("Add", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmPalette.White)
                }
            }
        }

        // Progress Banner
        Surface(shape = RoundedCornerShape(20.dp), color = EmPalette.Deep, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BilingualLabel(
                    te = if (medicines.isNotEmpty() && takenCount == medicines.size) "అన్నీ వేసుకున్నారు!" else "సమయానికి మందులు వేసుకోండి",
                    en = "$takenCount of ${medicines.size} medicines completed",
                    teSize = 18.sp,
                    enSize = 12.5.sp,
                    teColor = EmPalette.White,
                    enColor = EmPalette.Mint,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = {
                        speakTe(
                            "టాబ్లెట్ వేసుకునే టైమ్ అయింది. ఈరోజు ${medicines.size} మందులలో $takenCount వేసుకున్నారు.",
                            "It is time to take your tablet.",
                            1
                        )
                    },
                    shape = CircleShape,
                    color = EmPalette.White,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Speak reminder", tint = EmPalette.Primary)
                    }
                }
            }
        }

        // Filter Chips: All | Pending | Taken
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "All (${medicines.size})", 1 to "Pending (${medicines.size - takenCount})", 2 to "Taken ($takenCount)").forEach { (idx, lbl) ->
                val active = filterMode == idx
                Surface(
                    onClick = { filterMode = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) EmPalette.Primary else EmPalette.White,
                    border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(lbl, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = if (active) EmPalette.White else EmPalette.Deep)
                    }
                }
            }
        }

        if (filteredMedicines.isEmpty()) {
            EmeraldCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Medication, null, tint = EmPalette.Primary, modifier = Modifier.size(42.dp))
                    BilingualLabel(
                        te = if (medicines.isEmpty()) "ఇంకా మందులు చేర్చలేదు" else "ఈ లిస్ట్‌లో మందులు లేవు",
                        en = if (medicines.isEmpty()) "Tap + Add to add your tablets" else "Switch filter above to view all",
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                }
            }
        } else {
            filteredMedicines.forEach { med ->
                val isTaken = med.lastTakenDate == todayKey
                val isNight = med.timeLabel.contains("PM", ignoreCase = true) || med.whenToTake.contains("Night", ignoreCase = true)
                val lowStock = med.tabletsLeft <= 5
                EmeraldCard(
                    backgroundColor = if (isTaken) EmPalette.Mint else EmPalette.White,
                    borderColor = when {
                        lowStock -> EmPalette.AlertRed
                        isTaken -> EmPalette.Primary
                        else -> EmPalette.Border
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isTaken) EmPalette.Primary else EmPalette.Mint,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isTaken) Icons.Rounded.Check else Icons.Rounded.Medication,
                                            contentDescription = null,
                                            tint = if (isTaken) EmPalette.White else EmPalette.Deep,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "${med.name} ${med.dose}".trim(),
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = EmPalette.Ink
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Schedule, null, tint = EmPalette.Primary, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${med.timeLabel} • ${if (isNight) "రాత్రి / Night" else "ఉదయం / Morning"}",
                                            fontFamily = NotoTeluguFont,
                                            fontSize = 12.5.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                    if (med.whenToTake.isNotBlank()) {
                                        Text(med.whenToTake, fontFamily = NotoTeluguFont, fontSize = 12.sp, color = EmPalette.Deep)
                                    }
                                }
                            }
                            IconButton(onClick = { speakTe("${med.name} టాబ్లెట్ వేసుకునే టైమ్ అయింది.", "Time to take ${med.name}.", 1) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Speak", tint = EmPalette.Primary)
                            }
                        }

                        // Stock & Refill row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmeraldStatusPill(
                                label = if (lowStock) "Low Stock: ${med.tabletsLeft} left" else "Stock: ${med.tabletsLeft} tablets",
                                isWarning = lowStock
                            )
                            Surface(
                                onClick = { onUpdateTabletsLeft(med, med.tabletsLeft + 10) },
                                shape = RoundedCornerShape(10.dp),
                                color = EmPalette.MintBg,
                                border = BorderStroke(1.dp, EmPalette.Border),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text("+10 Refill", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmPalette.Deep)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onToggleTaken(med) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isTaken) EmPalette.Deep else EmPalette.Primary),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = EmPalette.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isTaken) "వేసుకున్నాను / Taken" else "వేసుకోండి / Mark Taken",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.White
                                )
                            }
                            IconButton(onClick = { onDeleteMedicine(med) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }

    if (showAddDialog) {
        AddMedicineDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, timeLabel, category, dose, whenText ->
                onAddMedicine(name, timeLabel, category, dose, whenText)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddMedicineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, MedicineCategory, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTablet by remember { mutableStateOf(TABLET_CATALOG.first()) }
    var customTabletName by remember { mutableStateOf("") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var doseText by remember { mutableStateOf("500 mg") }
    var selectedTime by remember { mutableStateOf("08:00 AM") }
    var isMorning by remember { mutableStateOf(true) }
    var isBeforeFood by remember { mutableStateOf(false) }

    val isOtherSelected = selectedTablet.first.startsWith("Other")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BilingualLabel(te = "కొత్త మందు చేర్చండి", en = "Add Sugar / BP Tablet", teSize = 21.sp, enSize = 12.5.sp)

                Box {
                    Surface(
                        onClick = { dropdownOpen = true },
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.2.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(selectedTablet.first, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmPalette.Ink)
                            Icon(Icons.Rounded.ArrowDropDown, "Select Tablet", tint = EmPalette.Deep)
                        }
                    }
                    DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }, modifier = Modifier.background(EmPalette.White)) {
                        TABLET_CATALOG.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.first, fontFamily = JakartaFont, fontWeight = FontWeight.SemiBold, color = EmPalette.Ink) },
                                onClick = {
                                    selectedTablet = item
                                    doseText = when (item.first) {
                                        "Telma", "Losartan" -> "40 mg"
                                        "Amlodipine" -> "5 mg"
                                        "Glimepiride" -> "1 mg"
                                        "Insulin" -> "10 Units"
                                        else -> "500 mg"
                                    }
                                    dropdownOpen = false
                                }
                            )
                        }
                    }
                }

                if (isOtherSelected) {
                    OutlinedTextField(
                        value = customTabletName,
                        onValueChange = { customTabletName = it.take(30) },
                        label = { Text("మందు పేరు / Tablet Name", fontFamily = NotoTeluguFont) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = doseText,
                    onValueChange = { doseText = it.take(20) },
                    label = { Text("డోస్ / Dose (e.g. 500 mg)", fontFamily = NotoTeluguFont) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("సమయం / Time", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmPalette.Ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TIME_SLOTS.take(3).forEach { slot ->
                        val active = selectedTime == slot
                        Surface(
                            onClick = { selectedTime = slot; isMorning = slot.contains("AM") },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(slot, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Deep)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TIME_SLOTS.drop(3).forEach { slot ->
                        val active = selectedTime == slot
                        Surface(
                            onClick = { selectedTime = slot; isMorning = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(slot, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Deep)
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            TimePickerDialog(context, { _, hour, minute ->
                                val isAm = hour < 12
                                val h12 = when {
                                    hour == 0 -> 12
                                    hour > 12 -> hour - 12
                                    else -> hour
                                }
                                selectedTime = String.format(Locale.ENGLISH, "%02d:%02d %s", h12, minute, if (isAm) "AM" else "PM")
                                isMorning = isAm
                            }, 8, 0, false).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.dp, EmPalette.Primary.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccessTime, "Custom Time", tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Custom", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "భోజనానికి ముందు\nBefore Food", false to "భోజనం తర్వాత\nAfter Food").forEach { (before, lbl) ->
                        val active = isBeforeFood == before
                        Surface(
                            onClick = { isBeforeFood = before },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                Text(lbl, fontFamily = NotoTeluguFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Ink)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.weight(1f).height(50.dp)) {
                        Text("రద్దు / Cancel", color = EmPalette.Muted)
                    }
                    Button(
                        onClick = {
                            val finalName = if (isOtherSelected) customTabletName.trim().ifBlank { "Tablet" } else selectedTablet.first
                            val whenText = "${if (isMorning) "ఉదయం / Morning" else "రాత్రి / Night"} • ${if (isBeforeFood) "భోజనానికి ముందు" else "భోజనం తర్వాత"}"
                            onSave(finalName, selectedTime, selectedTablet.second, doseText.ifBlank { "1 Tablet" }, whenText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("సేవ్ / Save", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
