package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BpLogEntity
import com.example.data.DemoDoctor
import com.example.data.EmergencyCardEntity
import com.example.data.Phase3DemoData
import com.example.data.SugarLogEntity
import com.example.data.TelemedicineBookingEntity
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.HealthSafetyUtils
import com.example.utils.locText
import com.example.utils.pickLangPair
import java.net.URLEncoder

@Composable
fun TelemedicineScreen(
    bookings: List<TelemedicineBookingEntity>,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    emergencyCard: EmergencyCardEntity,
    language: AppLanguage,
    onBookDoctor: (doctorName: String, speciality: String, dateLabel: String, timeSlot: String) -> Unit,
    onDeleteBooking: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = AppStrings.of(language)
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    val doctors = Phase3DemoData.demoDoctors

    var selectedDoctor by remember { mutableStateOf<DemoDoctor>(doctors.first()) }
    val dateOptions = remember(language) {
        listOf(
            locText(language, "Today", "ఈరోజు", "आज", "இன்று", "ಇಂದು"),
            locText(language, "Tomorrow", "రేపు", "कल", "நாளை", "ನಾಳೆ"),
            locText(language, "+2 Days", "ఎల్లుండి", "परसों", "+2 நாட்கள்", "ನಾಡಿದ್ದು")
        )
    }
    val slotOptions = listOf("09:30 AM", "11:00 AM", "04:00 PM", "06:00 PM")
    var selectedDateIndex by remember { mutableStateOf(0) }
    val selectedDate = dateOptions.getOrElse(selectedDateIndex) { dateOptions.first() }
    var selectedSlot by remember { mutableStateOf(slotOptions.first()) }
    var justBookedBanner by remember { mutableStateOf<String?>(null) }

    fun sendReportSummary() {
        val lastSugar = sugarLogs.firstOrNull()?.let { "${it.value} mg/dL" } ?: "N/A"
        val lastBp = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic} mmHg" } ?: "N/A"
        val msg = "Sahayam Report for ${selectedDoctor.nameEn}:\nPatient: ${emergencyCard.name.ifBlank { "Member" }}\nLast Sugar: $lastSugar\nLast BP: $lastBp\nMedicines: ${emergencyCard.medicinesSummary.ifBlank { "See app" }}"
        HealthSafetyUtils.sendWhatsAppAlert(context, "", msg)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .navigationBarsPadding()
            .testTag("telemedicine_screen")
    ) {
        SahayamTopBar(
            titleTe = strings.doctorCallTitle,
            titleEn = "Telemedicine Booking (Demo)",
            accentColor = BpBlue,
            onBack = onBack
        )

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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.5.dp, CautionAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ " + locText(language, "Demo booking only.", "ఇది demo booking మాత్రమే.", "यह केवल डेमो बुकिंग है।", "இது மாதிரி முன்பதிவு மட்டுமே.", "ಇದು ಡೆಮೊ ಬುಕಿಂಗ್ ಮಾತ್ರ."),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CautionAmber,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            justBookedBanner?.let { banner ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MedGreenTint,
                        border = BorderStroke(2.dp, MedGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("telemedicine_confirmation_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MedGreenDark, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = locText(language, "Booking Reminder Saved", "బుకింగ్ ఖరారైంది", "बुकिंग रिमाइंडर सेव", "முன்பதிவு சேமிக்கப்பட்டது", "ಬುಕಿಂಗ್ ಉಳಿಸಲಾಗಿದೆ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MedGreenDark
                                )
                            }
                            Text(text = banner, fontFamily = fontFamily, fontSize = 14.sp, color = InkPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { sendReportSummary() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("telemedicine_send_report_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = locText(language, "Send Report", "రిపోర్ట్ పంపండి", "रिपोर्ट भेजें", "அறிக்கை அனுப்பு", "ವರದಿ ಕಳುಹಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }
                                OutlinedButton(
                                    onClick = { HealthSafetyUtils.dialPhone(context, selectedDoctor.phone) },
                                    modifier = Modifier.heightIn(min = 52.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call", tint = MedGreenDark)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", color = MedGreenDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = locText(language, "Select Doctor", "డాక్టర్ ని ఎంచుకోండి", "डॉक्टर चुनें", "மருத்துவரைத் தேர்க", "ವೈದ್ಯರನ್ನು ಆಯ್ಕೆಮಾಡಿ"),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkPrimary
                )
            }

            items(doctors, key = { it.id }) { doc ->
                val isSelected = selectedDoctor.id == doc.id
                Surface(
                    onClick = { selectedDoctor = doc },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_card_${doc.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) BpBlueTint else SurfaceWhite,
                    border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, if (isSelected) BpBlue else BorderStone)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(1.5.dp, if (isSelected) BpBlue else BorderStone),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_doctor_consult_icon_1797933518463),
                                    contentDescription = doc.nameEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pickLangPair(language, doc.nameEn, doc.nameTe),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = doc.specialityEn,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                        Text(
                            text = locText(language, "Languages: ", "భాషలు: ", "भाषाएं: ", "மொழிகள்: ", "ಭಾಷೆಗಳು: ") + doc.languages,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            color = InkPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = locText(language, "Fee: ", "ఫీజు: ", "शुल्क: ", "கட்டணம்: ", "ಶುಲ್ಕ: ") + doc.feeLabel,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MedGreenDark
                            )
                            Text(
                                text = locText(language, "Next: ", "తదుపరి: ", "अगला: ", "அடுத்து: ", "ಮುಂದಿನ: ") + doc.nextAvailable,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = BpBlueDark
                            )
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
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BpBlue)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = locText(language, "Date & Time", "తేదీ & సమయం", "तिथि और समय", "தேதி மற்றும் நேரம்", "ದಿನಾಂಕ ಮತ್ತು ಸಮಯ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dateOptions.forEachIndexed { idx, d ->
                                val active = selectedDateIndex == idx
                                Surface(
                                    onClick = { selectedDateIndex = idx },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) BpBlue else SurfaceWhite,
                                    border = BorderStroke(1.5.dp, if (active) BpBlueDark else BorderStone)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                        Text(
                                            text = d,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = if (active) Color.White else InkPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            slotOptions.forEach { slot ->
                                val active = selectedSlot == slot
                                Surface(
                                    onClick = { selectedSlot = slot },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) MedGreen else SurfaceWhite,
                                    border = BorderStroke(1.5.dp, if (active) MedGreenDark else BorderStone)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                        Text(
                                            text = slot,
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = if (active) Color.White else InkPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val docLabel = pickLangPair(language, selectedDoctor.nameEn, selectedDoctor.nameTe)
                                onBookDoctor(
                                    docLabel,
                                    selectedDoctor.specialityEn,
                                    selectedDate,
                                    selectedSlot
                                )
                                justBookedBanner = "$docLabel • $selectedDate • $selectedSlot"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 66.dp)
                                .testTag("telemedicine_book_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                        ) {
                            Text(
                                text = locText(language, "Book Appointment", "బుక్ చేయండి", "अपॉइंटमेंट बुक करें", "முன்பதிவு செய்க", "ಬುಕ್ ಮಾಡಿ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = { sendReportSummary() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, tint = BpBlueDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = locText(language, "Send Report Before Call", "కాల్ ముందు రిపోర్ట్ పంపండి", "कॉल से पहले रिपोर्ट भेजें", "அழைப்புக்கு முன் அறிக்கை அனுப்பு", "ಕರೆಗೆ ಮುಂಚೆ ವರದಿ ಕಳುಹಿಸಿ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = BpBlueDark
                            )
                        }
                    }
                }
            }

            if (bookings.isNotEmpty()) {
                item {
                    Text(
                        text = locText(language, "Saved Bookings", "నా అపాయింట్‌మెంట్లు", "मेरी बुकिंग", "சேமித்த முன்பதிவுகள்", "ಉಳಿಸಿದ ಬುಕಿಂಗ್‌ಗಳು"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = InkPrimary
                    )
                }
                items(bookings, key = { it.id }) { b ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, BorderStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = b.doctorName,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${b.dateLabel} • ${b.timeSlot}",
                                    fontFamily = JakartaFont,
                                    fontSize = 13.sp,
                                    color = BpBlueDark
                                )
                            }
                            IconButton(onClick = { onDeleteBooking(b.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Cancel booking", tint = SugarRed)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            DisclaimerFooter(language = language)
        }
    }
}
