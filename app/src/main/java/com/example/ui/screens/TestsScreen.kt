package com.example.ui.screens

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InsulinPurple
import com.example.ui.theme.InsulinPurpleDark
import com.example.ui.theme.InsulinPurpleTint
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.DateCalcUtils
import java.util.Calendar

@Composable
fun TestsScreen(
    reminders: List<TestReminderEntity>,
    onSaveReminder: (TestReminderEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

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
                titleTe = "టెస్టులు",
                titleEn = "Lab Test Reminders",
                accentColor = InsulinPurple,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val testsContext = LocalContext.current
                Button(
                    onClick = {
                        val opened = com.example.utils.NetworkUtils.openNearbyOnMap(
                            context = testsContext,
                            categoryQuery = "diagnostic lab blood test"
                        )
                        if (!opened) {
                            android.widget.Toast.makeText(
                                testsContext,
                                "ఇంటర్నెట్ ఆన్ చేసి మళ్లీ ప్రయత్నించండి / Connect to internet to open Maps",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InsulinPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("tests_nearby_labs_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = "Nearby Labs Map",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🧪 దగ్గరలోని ల్యాబ్స్ మ్యాప్‌లో / Nearby Labs",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                }

                reminders.forEach { reminder ->
                    TestReminderCard(
                        reminder = reminder,
                        onSave = onSaveReminder
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                DisclaimerFooter()
            }
        }
    }
}

@Composable
private fun TestReminderCard(
    reminder: TestReminderEntity,
    onSave: (TestReminderEntity) -> Unit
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

    val nextDateMillis = remember(lastDateMillis, testType) {
        DateCalcUtils.calculateNextTestDate(lastDateMillis, testType.intervalMonths)
    }
    val dueSoon = nextDateMillis != null && enabled && DateCalcUtils.daysUntil(nextDateMillis) <= 7L

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("test_card_${testType.code.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.5.dp, if (dueSoon) CautionAmber else InsulinPurple)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(InsulinPurpleTint, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Science,
                            contentDescription = null,
                            tint = InsulinPurple,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = testType.titleTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = InsulinPurpleDark
                        )
                        Text(
                            text = testType.titleEn,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = InkSecondary
                        )
                    }
                }
            }

            if (dueSoon && nextDateMillis != null) {
                Surface(
                    color = CautionAmberTint,
                    border = BorderStroke(1.5.dp, CautionAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ టెస్ట్ గడువు దగ్గరపడింది / Due soon (${DateCalcUtils.formatDateOnly(nextDateMillis)})",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Last Test Date Picker
            Surface(
                onClick = {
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
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                shape = RoundedCornerShape(14.dp),
                color = SoftCreamSurface,
                border = BorderStroke(1.5.dp, BorderStone)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InsulinPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "చివరి టెస్ట్ తేదీ / Last Test Date",
                            fontFamily = NotoTeluguFont,
                            fontSize = 14.sp,
                            color = InkSecondary
                        )
                        Text(
                            text = DateCalcUtils.formatDateOnly(lastDateMillis),
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkPrimary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = lastValue,
                onValueChange = { lastValue = it },
                singleLine = true,
                label = {
                    Text(
                        "చివరి విలువ / Last Value (${testType.unitHint})",
                        fontFamily = NotoTeluguFont,
                        fontSize = 16.sp
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Auto-calculated Next Date
            Surface(
                color = InsulinPurpleTint,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "తదుపరి టెస్ట్ తేదీ / Next Test Date",
                        fontFamily = NotoTeluguFont,
                        fontSize = 15.sp,
                        color = InsulinPurpleDark
                    )
                    Text(
                        text = DateCalcUtils.formatDateOnly(nextDateMillis),
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = InsulinPurpleDark
                    )
                }
            }

            // Reminder ON/OFF Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "రిమైండర్ / Reminder",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = if (enabled) "ON — 7 రోజుల ముందు అలర్ట్" else "OFF",
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = if (enabled) MedGreen else InkSecondary
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it }
                )
            }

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
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .testTag("test_save_${testType.code.lowercase()}"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedGreen,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "భద్రపరచు / Save",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }
    }
}
