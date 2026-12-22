package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.ui.sahayam.BilingualLabel
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.DateCalcUtils
import com.example.utils.NetworkUtils
import java.util.Calendar

private val SoftHeaderWave = EmPalette.Primary
private val UncheckedTrackGrey = EmPalette.Border

@Composable
fun TestsScreen(
    reminders: List<TestReminderEntity>,
    onSaveReminder: (TestReminderEntity) -> Unit,
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val orderedReminders = remember(reminders) {
        val byCode = reminders.associateBy { it.testType }
        TestType.entries.map { type ->
            byCode[type.code] ?: TestReminderEntity(testType = type.code)
        }
    }

    val openNearbyLabs: () -> Unit = {
        val opened = NetworkUtils.openNearbyOnMap(
            context = context,
            categoryQuery = "diagnostic lab blood test"
        )
        if (!opened) {
            Toast.makeText(
                context,
                "ఇంటర్నెట్ ఆన్ చేసి మళ్లీ ప్రయత్నించండి / Connect to internet to open Maps",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("tests_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Emerald Header + Overlapping White Nearby Labs Button with Green Border
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(EmPalette.Deep)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = SoftHeaderWave.copy(alpha = 0.55f),
                                radius = h * 0.9f,
                                center = Offset(w * 0.92f, h * 0.1f)
                            )
                            val wavePath = Path().apply {
                                moveTo(0f, h * 0.72f)
                                quadraticTo(w * 0.4f, h * 0.5f, w * 0.78f, h * 0.78f)
                                quadraticTo(w * 0.92f, h * 0.88f, w, h * 0.68f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wavePath, color = EmPalette.Primary.copy(alpha = 0.32f))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("tests_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "టెస్టులు",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = EmPalette.White
                                )
                                Text(
                                    text = "Lab Test Reminders",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.Mint
                                )
                            }

                            Surface(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "టెస్ట్ తేదీకి 7 రోజుల ముందే రిమైండర్ వస్తుంది",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = CircleShape,
                                color = EmPalette.Primary.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, EmPalette.Mint.copy(alpha = 0.3f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "Reminder info",
                                        tint = EmPalette.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                        }
                    }

                    // White Nearby Labs button with Emerald border (NO purple!)
                    Surface(
                        onClick = openNearbyLabs,
                        shape = RoundedCornerShape(18.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.5.dp, EmPalette.Primary),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 112.dp)
                            .heightIn(min = 58.dp)
                            .testTag("tests_nearby_labs_map_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(EmPalette.IconYellow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Text(
                                    text = "దగ్గరలో ల్యాబ్స్ చూడండి / Nearby Labs",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.Deep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open Maps",
                                    tint = EmPalette.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. HbA1c, Cholesterol, Kidney, Eye Test — identical Emerald White 20px Cards
            items(orderedReminders, key = { it.testType }) { reminder ->
                TestReminderCard(
                    reminder = reminder,
                    onSave = onSaveReminder,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Persistent Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.REPORTS,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

private fun testIconFor(type: TestType): ImageVector = when (type) {
    TestType.HBA1C -> Icons.Rounded.Science
    TestType.CHOLESTEROL -> Icons.Rounded.WaterDrop
    TestType.KIDNEY -> Icons.Rounded.HealthAndSafety
    TestType.EYE -> Icons.Rounded.Visibility
}

@Composable
private fun TestReminderCard(
    reminder: TestReminderEntity,
    onSave: (TestReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val testType = TestType.fromCode(reminder.testType)

    var lastDateMillis by remember(reminder.lastTestDateMillis) {
        mutableStateOf(reminder.lastTestDateMillis)
    }
    var lastValue by remember(reminder.lastValue) {
        mutableStateOf(reminder.lastValue)
    }
    var enabled by remember(reminder.reminderEnabled) {
        mutableStateOf(reminder.reminderEnabled)
    }
    var showValueDialog by remember { mutableStateOf(false) }

    val nextDateMillis = remember(lastDateMillis, testType) {
        DateCalcUtils.calculateNextTestDate(lastDateMillis, testType.intervalMonths)
    }
    val daysRemaining = nextDateMillis?.let { DateCalcUtils.daysUntil(it) }
    val totalCycleDays = (testType.intervalMonths * 30f).coerceAtLeast(30f)
    val cycleProgress = if (daysRemaining != null) {
        ((totalCycleDays - daysRemaining.coerceAtLeast(0L)) / totalCycleDays).coerceIn(0.08f, 1f)
    } else 0f

    val openDatePicker: () -> Unit = {
        val cal = Calendar.getInstance().apply {
            if (lastDateMillis != null) timeInMillis = lastDateMillis!!
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, day, 9, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                lastDateMillis = picked.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Pure White 20px Rounded Card with soft shadow & neutral mint border (NO purple!)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("test_card_${testType.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header: Mint circle icon + Deep Green title + small status/interval badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(EmPalette.IconYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = testIconFor(testType),
                            contentDescription = testType.titleEn,
                            tint = EmPalette.Deep,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = testType.titleTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = EmPalette.Deep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = testType.titleEn,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = EmPalette.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Small Normal / Interval pill badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmPalette.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (lastValue.isNotBlank()) "Normal" else "${testType.intervalMonths}m",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = EmPalette.Deep
                        )
                    }
                }
            }

            // Side-by-side Mint Boxes: Last Test Date | Next Test Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = openDatePicker,
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("test_date_picker_${testType.code.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Pick last date",
                            tint = EmPalette.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "గత టెస్ట్ తేదీ",
                                fontFamily = NotoTeluguFont,
                                fontSize = 10.5.sp,
                                color = EmPalette.Muted
                            )
                            Text(
                                text = if (lastDateMillis != null) {
                                    DateCalcUtils.formatDateOnly(lastDateMillis)
                                } else {
                                    "సెట్ చేయలేదు"
                                },
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmPalette.Deep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (lastDateMillis != null) "Last Test Date" else "Not set • Tap",
                                fontFamily = JakartaFont,
                                fontSize = 10.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.CardPeach,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "తదుపరి టెస్ట్ తేదీ",
                                fontFamily = NotoTeluguFont,
                                fontSize = 10.5.sp,
                                color = EmPalette.Muted
                            )
                            Text(
                                text = if (nextDateMillis != null) {
                                    DateCalcUtils.formatDateOnly(nextDateMillis)
                                } else {
                                    "సెట్ చేయలేదు"
                                },
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmPalette.Deep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (nextDateMillis != null) "Next Test Date" else "Not set",
                                fontFamily = JakartaFont,
                                fontSize = 10.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }
            }

            // Side-by-side Row: Last Value (Big Green + small Normal badge) | Due Days + Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clickable { showValueDialog = true }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "చివరి విలువ / Value",
                                fontFamily = NotoTeluguFont,
                                fontSize = 10.5.sp,
                                color = EmPalette.Muted
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit value",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (lastValue.isNotBlank()) {
                                    "$lastValue ${testType.unitHint}"
                                } else {
                                    "— ${testType.unitHint}"
                                },
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp,
                                color = EmPalette.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val dueLabelTe = when {
                            daysRemaining == null -> "తేదీ ఎంచుకోండి"
                            daysRemaining <= 0L -> "ఈరోజే డ్యూ!"
                            else -> "$daysRemaining రోజుల్లో డ్యూ"
                        }
                        val dueLabelEn = when {
                            daysRemaining == null -> "Select last date"
                            daysRemaining <= 0L -> "Due now"
                            else -> "Due in $daysRemaining days"
                        }
                        Text(
                            text = dueLabelTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = EmPalette.Deep,
                            maxLines = 1
                        )
                        Text(
                            text = dueLabelEn,
                            fontFamily = JakartaFont,
                            fontSize = 10.sp,
                            color = EmPalette.Muted,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Mint)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(cycleProgress)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.Primary)
                            )
                        }
                    }
                }
            }

            // Reminder Toggle Row (Emerald Green)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = if (enabled) EmPalette.Primary else EmPalette.Muted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "రిమైండర్ / Reminder",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = EmPalette.Ink
                        )
                        Text(
                            text = if (enabled) "ఆన్ - 7 రోజుల ముందు అలర్ట్ / ON - 7 days before" else "ఆఫ్ - ఆన్ చేయండి / OFF - Turn ON",
                            fontFamily = NotoTeluguFont,
                            fontSize = 11.5.sp,
                            color = if (enabled) EmPalette.Primary else EmPalette.Muted
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = EmPalette.White,
                        checkedTrackColor = EmPalette.Primary,
                        checkedBorderColor = EmPalette.Primary,
                        uncheckedThumbColor = EmPalette.White,
                        uncheckedTrackColor = UncheckedTrackGrey,
                        uncheckedBorderColor = UncheckedTrackGrey
                    )
                )
            }

            // Deep Green Save Button (#0B4F4A)
            Button(
                onClick = {
                    onSave(
                        TestReminderEntity(
                            testType = testType.code,
                            lastTestDateMillis = lastDateMillis,
                            lastValue = lastValue.trim(),
                            reminderEnabled = enabled
                        )
                    )
                    Toast.makeText(
                        context,
                        "${testType.titleTe} సేవ్ అయింది / Saved",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmPalette.Orange,
                    contentColor = EmPalette.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("test_save_${testType.code.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    tint = EmPalette.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "సేవ్ చేయండి / Save",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EmPalette.White
                )
            }
        }
    }

    if (showValueDialog) {
        var draft by remember(lastValue) { mutableStateOf(lastValue) }
        Dialog(onDismissRequest = { showValueDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BilingualLabel(
                        te = testType.titleTe,
                        en = "Enter last value (${testType.unitHint})",
                        teSize = 19.sp,
                        enSize = 12.5.sp
                    )
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(16) },
                        singleLine = true,
                        label = {
                            Text(
                                text = "విలువ / Value (${testType.unitHint})",
                                fontFamily = NotoTeluguFont
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmPalette.Primary,
                            unfocusedBorderColor = EmPalette.Border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showValueDialog = false },
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                            border = BorderStroke(1.5.dp, EmPalette.Deep),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Cancel", color = EmPalette.Deep, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                lastValue = draft.trim()
                                showValueDialog = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("OK", color = EmPalette.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
