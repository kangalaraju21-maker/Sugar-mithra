package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.BpLogEntity
import com.example.data.DemoDoctor
import com.example.data.EmergencyCardEntity
import com.example.data.Phase3DemoData
import com.example.data.SugarLogEntity
import com.example.data.TelemedicineBookingEntity
import com.example.notifications.AppointmentReminderScheduler
import com.example.notifications.BookingDetailsStore
import com.example.notifications.BookingExtraDetails
import com.example.ui.components.DisclaimerFooter
import com.example.ui.sahayam.EmPalette
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.locText
import com.example.utils.pickLangPair
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val PLATFORM_FEE_INR = 25
private const val GST_RATE = 0.18

private fun parseInrFee(feeLabel: String): Int {
    val match = Regex("₹\\s*(\\d+)").find(feeLabel)
    return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 300
}

private data class BookingSlotPreset(val label: String, val hour24: Int, val minute: Int)

private val QUICK_SLOTS = listOf(
    BookingSlotPreset("09:30 AM", 9, 30),
    BookingSlotPreset("11:00 AM", 11, 0),
    BookingSlotPreset("04:00 PM", 16, 0),
    BookingSlotPreset("06:00 PM", 18, 0)
)

private data class ConfirmedBannerInfo(
    val doctorName: String,
    val doctorPhone: String,
    val type: String,
    val dateLabel: String,
    val timeSlot: String,
    val symptoms: String,
    val totalInr: Int,
    val reminderEnabled: Boolean,
    val appointmentMillis: Long
)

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
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    val doctors = Phase3DemoData.demoDoctors

    var activeBookingDoctor by remember { mutableStateOf<DemoDoctor?>(null) }
    var activeBookingType by remember { mutableStateOf("APPOINTMENT") } // "APPOINTMENT" or "VIDEO"
    var justBooked by remember { mutableStateOf<ConfirmedBannerInfo?>(null) }
    var detailsVersion by remember { mutableIntStateOf(0) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun sendReportSummary(doc: DemoDoctor?, symptoms: String = "") {
        val lastSugar = sugarLogs.firstOrNull()?.let { "${it.value} mg/dL" } ?: "N/A"
        val lastBp = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic} mmHg" } ?: "N/A"
        val docName = doc?.nameEn ?: "Doctor"
        val msg = buildString {
            append("నమస్తే $docName గారు 🙏\n")
            append("VelaCare Health Report\n")
            append("👤 Patient: ${emergencyCard.name.ifBlank { "Member" }}\n")
            append("🩸 Last Sugar: $lastSugar\n")
            append("❤️ Last BP: $lastBp\n")
            if (symptoms.isNotBlank()) append("🩺 Symptoms: $symptoms\n")
            append("💊 Medicines: ${emergencyCard.medicinesSummary.ifBlank { "See app" }}")
        }
        HealthSafetyUtils.sendWhatsAppAlert(context, doc?.phone.orEmpty(), msg)
    }

    fun addToCalendar(info: ConfirmedBannerInfo) {
        val title = if (info.type == "VIDEO") {
            "Video Consult: ${info.doctorName}"
        } else {
            "Doctor Appointment: ${info.doctorName}"
        }
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, "VelaCare booking • Symptoms: ${info.symptoms.ifBlank { "General consult" }}")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, info.appointmentMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, info.appointmentMillis + 30 * 60_000L)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(
                context,
                locText(language, "No calendar app found", "క్యాలెండర్ యాప్ కనుగొనలేదు", "कैलेंडर ऐप नहीं मिला", "நாட்காட்டி ஆப் இல்லை", "ಕ್ಯಾಲೆಂಡರ್ ಆಪ್ ಇಲ್ಲ"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .navigationBarsPadding()
            .testTag("telemedicine_screen")
    ) {
        // Deep Emerald Header
        Surface(
            color = EmPalette.Deep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = EmPalette.White,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("telemedicine_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = EmPalette.Deep,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locText(
                            language,
                            en = "👨‍⚕️ Doctor Consultation",
                            te = "👨‍⚕️ డాక్టర్ కన్సల్టేషన్",
                            hi = "👨‍⚕️ डॉक्टर परामर्श",
                            ta = "👨‍⚕️ மருத்துவர் ஆலோசனை",
                            kn = "👨‍⚕️ ವೈದ್ಯರ ಸಮಾಲೋಚನೆ"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = EmPalette.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = locText(
                            language,
                            en = "Appointment • Video Call • Reminder",
                            te = "అపాయింట్‌మెంట్ • వీడియో కాల్ • రిమైండర్",
                            hi = "अपॉइंटमेंट • वीडियो कॉल • रिमाइंडर",
                            ta = "முன்பதிவு • வீடியோ அழைப்பு • நினைவூட்டல்",
                            kn = "ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್ • ವೀಡಿಯೊ ಕರೆ • ನೆನಪಿಸುವಿಕೆ"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = EmPalette.Mint
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Transparent Demo Notice
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.CardCream,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = locText(
                            language,
                            en = "ℹ️ Demo booking & payment preview — no real money is charged now.",
                            te = "ℹ️ ఇది డెమో బుకింగ్ & పేమెంట్ ప్రివ్యూ — ప్రస్తుతం నిజమైన డబ్బు కట్ కాదు.",
                            hi = "ℹ️ यह डेमो बुकिंग और भुगतान प्रीव्यू है — अभी कोई पैसे नहीं कटेंगे।",
                            ta = "ℹ️ இது மாதிரி முன்பதிவு மட்டுமே — இப்போது பணம் பிடித்தம் செய்யப்படாது.",
                            kn = "ℹ️ ಇದು ಡೆಮೊ ಬುಕಿಂಗ್ ಮತ್ತು ಪಾವತಿ ಪೂರ್ವವೀಕ್ಷಣೆ — ಹಣ ಕಡಿತವಾಗುವುದಿಲ್ಲ."
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = EmPalette.Deep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Booking Confirmed Banner
            justBooked?.let { info ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.5.dp, EmPalette.Primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("telemedicine_confirmation_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = locText(
                                        language,
                                        en = "🎉 Booking Confirmed (Demo)!",
                                        te = "🎉 బుకింగ్ ఖరారైంది (డెమో)!",
                                        hi = "🎉 बुकिंग कन्फर्म हो गई (डेमो)!",
                                        ta = "🎉 முன்பதிவு உறுதி (மாதிரி)!",
                                        kn = "🎉 ಬುಕಿಂಗ್ ಖಚಿತ (ಡೆಮೊ)!"
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.Deep
                                )
                            }
                            Text(
                                text = "${if (info.type == "VIDEO") "🎥 Video Consult" else "📅 Appointment"} • ${info.doctorName}\n📆 ${info.dateLabel} • ⏰ ${info.timeSlot} • 💰 ₹${info.totalInr}" +
                                    (if (info.symptoms.isNotBlank()) "\n🩺 ${info.symptoms}" else "") +
                                    (if (info.reminderEnabled) "\n🔔 " + locText(language, "Reminder alert set 15 min before", "15 నిమి. ముందు రిమైండర్ కాల్/అలర్ట్ సెట్ అయింది", "15 मिनट पहले रिमाइंडर सेट", "15 நிமி. முன் நினைவூட்டல் அமைப்பு", "15 ನಿಮಿ. ಮುನ್ನ ನೆನಪಿಸುವಿಕೆ") else ""),
                                fontFamily = fontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = EmPalette.Ink
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { HealthSafetyUtils.dialPhone(context, info.doctorPhone) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = locText(language, "Call", "కాల్", "कॉल", "அழை", "ಕರೆ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }
                                Button(
                                    onClick = {
                                        val matchDoc = doctors.firstOrNull { it.phone == info.doctorPhone }
                                        sendReportSummary(matchDoc, info.symptoms)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("telemedicine_send_report_button")
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "WhatsApp",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = { addToCalendar(info) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, EmPalette.Deep),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = locText(language, "Alert", "క్యాలెండర్", "कैलेंडर", "நினைவு", "ಕ್ಯಾಲೆಂಡರ್"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = EmPalette.Deep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = locText(
                        language,
                        en = "🩺 Choose a Doctor",
                        te = "🩺 డాక్టర్‌ను ఎంచుకోండి",
                        hi = "🩺 डॉक्टर चुनें",
                        ta = "🩺 மருத்துவரைத் தேர்ந்தெடுக்கவும்",
                        kn = "🩺 ವೈದ್ಯರನ್ನು ಆಯ್ಕೆಮಾಡಿ"
                    ),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EmPalette.Deep
                )
            }

            // Doctor Profile Cards — each with 2 action buttons: Appointment & Video Consult
            items(doctors, key = { it.id }) { doc ->
                DoctorProfileCard(
                    doctor = doc,
                    language = language,
                    fontFamily = fontFamily,
                    onBookAppointment = {
                        activeBookingDoctor = doc
                        activeBookingType = "APPOINTMENT"
                    },
                    onBookVideoConsult = {
                        activeBookingDoctor = doc
                        activeBookingType = "VIDEO"
                    }
                )
            }

            // Saved Bookings
            if (bookings.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = locText(
                            language,
                            en = "📋 My Appointments",
                            te = "📋 నా అపాయింట్‌మెంట్లు",
                            hi = "📋 मेरी बुकिंग",
                            ta = "📋 என் முன்பதிவுகள்",
                            kn = "📋 ನನ್ನ ಬುಕಿಂಗ್‌ಗಳು"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = EmPalette.Deep
                    )
                }

                items(bookings, key = { "${it.id}_$detailsVersion" }) { b ->
                    val extra = remember(b.id, detailsVersion) {
                        BookingDetailsStore.load(context, b.doctorName, b.dateLabel, b.timeSlot)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = b.doctorName,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = EmPalette.Ink
                                    )
                                    Text(
                                        text = "📆 ${b.dateLabel} • ⏰ ${b.timeSlot}",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = EmPalette.Primary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (extra?.consultationType == "VIDEO") EmPalette.CardPeach else EmPalette.Mint
                                ) {
                                    Text(
                                        text = if (extra?.consultationType == "VIDEO") {
                                            locText(language, "🎥 Video", "🎥 వీడియో", "🎥 वीडियो", "🎥 வீடியோ", "🎥 ವೀಡಿಯೊ")
                                        } else {
                                            locText(language, "📅 Appt", "📅 అపాయింట్", "📅 अपॉइंटमेंट", "📅 நேரில்", "📅 ಭೇಟಿ")
                                        },
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            if (!extra?.symptoms.isNullOrBlank()) {
                                Text(
                                    text = "🩺 ${extra?.symptoms}",
                                    fontFamily = fontFamily,
                                    fontSize = 12.sp,
                                    color = EmPalette.Ink
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (extra != null && extra.totalAmount > 0) {
                                        Text(
                                            text = "₹${extra.totalAmount} (Demo)",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                    if (extra?.reminderEnabled == true) {
                                        Text(
                                            text = locText(language, "🔔 Reminder ON", "🔔 రిమైండర్ ఆన్", "🔔 रिमाइंडर चालू", "🔔 நினைவு ஆன்", "🔔 ನೆನಪಿಸುವಿಕೆ ಆನ್"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = EmPalette.Primary
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!extra?.doctorPhone.isNullOrBlank()) {
                                        IconButton(
                                            onClick = { HealthSafetyUtils.dialPhone(context, extra!!.doctorPhone) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Call, contentDescription = "Call doctor", tint = EmPalette.Primary, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            if (extra != null) {
                                                AppointmentReminderScheduler.cancelReminder(context, extra.reminderRequestCode)
                                                BookingDetailsStore.delete(context, b.doctorName, b.dateLabel, b.timeSlot)
                                            }
                                            onDeleteBooking(b.id)
                                            detailsVersion += 1
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Cancel booking", tint = EmPalette.AlertRed, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
            DisclaimerFooter(language = language)
        }
    }

    // Booking Sheet Modal (Date, Time, Disease Message Box, Summary + Fee/Platform/Tax, Pay Now, Reminder Call)
    activeBookingDoctor?.let { doc ->
        DoctorBookingDialog(
            doctor = doc,
            consultationType = activeBookingType,
            language = language,
            fontFamily = fontFamily,
            onDismiss = { activeBookingDoctor = null },
            onPayAndConfirm = { dateLabel, timeSlot, appointmentMillis, symptoms, consultancyFee, platformFee, taxAmount, totalAmount, reminderEnabled ->
                val docLabel = pickLangPair(language, doc.nameEn, doc.nameTe)
                val reqCode = ((System.currentTimeMillis() / 1000L) % 90_000L).toInt() + 10_000

                if (reminderEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                onBookDoctor(docLabel, doc.specialityEn, dateLabel, timeSlot)

                BookingDetailsStore.save(
                    context = context,
                    doctorName = docLabel,
                    dateLabel = dateLabel,
                    timeSlot = timeSlot,
                    details = BookingExtraDetails(
                        consultationType = activeBookingType,
                        symptoms = symptoms,
                        consultancyFee = consultancyFee,
                        platformFee = platformFee,
                        taxAmount = taxAmount,
                        totalAmount = totalAmount,
                        doctorPhone = doc.phone,
                        reminderEnabled = reminderEnabled,
                        reminderRequestCode = reqCode,
                        appointmentMillis = appointmentMillis
                    )
                )

                if (reminderEnabled) {
                    AppointmentReminderScheduler.scheduleReminder(
                        context = context,
                        requestCode = reqCode,
                        doctorName = docLabel,
                        appointmentMillis = appointmentMillis,
                        timeSlot = timeSlot,
                        consultationType = activeBookingType,
                        doctorPhone = doc.phone
                    )
                }

                justBooked = ConfirmedBannerInfo(
                    doctorName = docLabel,
                    doctorPhone = doc.phone,
                    type = activeBookingType,
                    dateLabel = dateLabel,
                    timeSlot = timeSlot,
                    symptoms = symptoms,
                    totalInr = totalAmount,
                    reminderEnabled = reminderEnabled,
                    appointmentMillis = appointmentMillis
                )
                detailsVersion += 1
                activeBookingDoctor = null
            }
        )
    }
}

@Composable
private fun DoctorProfileCard(
    doctor: DemoDoctor,
    language: AppLanguage,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onBookAppointment: () -> Unit,
    onBookVideoConsult: () -> Unit
) {
    val inrFee = remember(doctor.feeLabel) { parseInrFee(doctor.feeLabel) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doctor_card_${doctor.id}"),
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmPalette.Mint,
                    border = BorderStroke(1.5.dp, EmPalette.Primary.copy(alpha = 0.4f)),
                    modifier = Modifier.size(50.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_doctor_consult_icon_1797933518463),
                        contentDescription = doctor.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = pickLangPair(language, doctor.nameEn, doctor.nameTe),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = EmPalette.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pickLangPair(language, doctor.specialityEn, doctor.specialityTe),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = EmPalette.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "🗣️ ${doctor.languages}",
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        color = EmPalette.Deep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmPalette.Mint
                ) {
                    Text(
                        text = "₹$inrFee",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = EmPalette.Deep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EmPalette.MintBg
            ) {
                Text(
                    text = "🕐 " + locText(language, "Next slot: ", "తదుపరి సమయం: ", "अगला स्लॉट: ", "அடுத்த நேரம்: ", "ಮುಂದಿನ ಸಮಯ: ") + doctor.nextAvailable,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = EmPalette.Primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Two clear action buttons on one row inside each Doctor Profile Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBookAppointment,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.3.dp, EmPalette.Deep),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = EmPalette.White,
                        contentColor = EmPalette.Deep
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("doctor_appt_button_${doctor.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = locText(
                            language,
                            en = "Appointment",
                            te = "అపాయింట్‌మెంట్",
                            hi = "अपॉइंटमेंट",
                            ta = "முன்பதிவு",
                            kn = "ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onBookVideoConsult,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("doctor_video_button_${doctor.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = EmPalette.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = locText(
                            language,
                            en = "Video Consult",
                            te = "వీడియో కాల్",
                            hi = "वीडियो कॉल",
                            ta = "வீடியோ கால்",
                            kn = "ವೀಡಿಯೊ ಕರೆ"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorBookingDialog(
    doctor: DemoDoctor,
    consultationType: String,
    language: AppLanguage,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onDismiss: () -> Unit,
    onPayAndConfirm: (
        dateLabel: String,
        timeSlot: String,
        appointmentMillis: Long,
        symptoms: String,
        consultancyFee: Int,
        platformFee: Int,
        taxAmount: Int,
        totalAmount: Int,
        reminderEnabled: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val isVideo = consultationType == "VIDEO"

    val todayMillis = remember { System.currentTimeMillis() }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    var selectedDateMillis by remember { mutableLongStateOf(todayMillis) }
    var selectedQuickDateIdx by remember { mutableIntStateOf(0) } // 0=Today, 1=Tomorrow, 2=+2 Days, -1=Custom
    var selectedHour by remember { mutableIntStateOf(QUICK_SLOTS.first().hour24) }
    var selectedMinute by remember { mutableIntStateOf(QUICK_SLOTS.first().minute) }
    var selectedTimeLabel by remember { mutableStateOf(QUICK_SLOTS.first().label) }
    var symptomsText by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(true) }

    val dateLabel = remember(selectedDateMillis, selectedQuickDateIdx, language) {
        when (selectedQuickDateIdx) {
            0 -> locText(language, "Today", "ఈరోజు", "आज", "இன்று", "ಇಂದು") + " (${SimpleDateFormat("dd MMM", Locale.US).format(Date(selectedDateMillis))})"
            1 -> locText(language, "Tomorrow", "రేపు", "कल", "நாளை", "ನಾಳೆ") + " (${SimpleDateFormat("dd MMM", Locale.US).format(Date(selectedDateMillis))})"
            2 -> locText(language, "+2 Days", "ఎల్లుండి", "परसों", "+2 நாட்கள்", "ನಾಡಿದ್ದು") + " (${SimpleDateFormat("dd MMM", Locale.US).format(Date(selectedDateMillis))})"
            else -> dateFormat.format(Date(selectedDateMillis))
        }
    }

    val consultancyFee = remember(doctor.feeLabel) { parseInrFee(doctor.feeLabel) }
    val platformFee = PLATFORM_FEE_INR
    val taxAmount = ((consultancyFee + platformFee) * GST_RATE).roundToInt()
    val totalAmount = consultancyFee + platformFee + taxAmount

    val quickDates = listOf(
        0 to locText(language, "Today", "ఈరోజు", "आज", "இன்று", "ಇಂದು"),
        1 to locText(language, "Tomorrow", "రేపు", "कल", "நாளை", "ನಾಳೆ"),
        2 to locText(language, "+2 Days", "ఎల్లుండి", "परसों", "+2 நாட்கள்", "ನಾಡಿದ್ದು")
    )

    fun openDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, selectedHour, selectedMinute, 0)
                }
                selectedDateMillis = picked.timeInMillis
                selectedQuickDateIdx = -1
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000L
        }.show()
    }

    fun openTimePicker() {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                selectedTimeLabel = AppointmentReminderScheduler.formatTime12Hour(hourOfDay, minute)
            },
            selectedHour,
            selectedMinute,
            false
        ).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = EmPalette.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("doctor_booking_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isVideo) EmPalette.CardPeach else EmPalette.Mint
                        ) {
                            Text(
                                text = if (isVideo) {
                                    locText(language, "🎥 Video Consultancy", "🎥 వీడియో కన్సల్టేషన్", "🎥 वीडियो परामर्श", "🎥 வீடியோ ஆலோசனை", "🎥 ವೀಡಿಯೊ ಸಮಾಲೋಚನೆ")
                                } else {
                                    locText(language, "📅 Doctor Appointment", "📅 డాక్టర్ అపాయింట్‌మెంట్", "📅 डॉक्टर अपॉइंटमेंट", "📅 மருத்துவர் முன்பதிவு", "📅 ವೈದ್ಯರ ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್")
                                },
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = EmPalette.Deep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pickLangPair(language, doctor.nameEn, doctor.nameTe),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmPalette.Ink
                        )
                        Text(
                            text = pickLangPair(language, doctor.specialityEn, doctor.specialityTe),
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            color = EmPalette.Muted
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EmPalette.Muted)
                    }
                }

                // Date Picker Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = locText(language, "📆 Select Date", "📆 తేదీ ఎంచుకోండి", "📆 तिथि चुनें", "📆 தேதி தேர்வு", "📆 ದಿನಾಂಕ ಆಯ್ಕೆ"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = EmPalette.Deep
                        )
                        Surface(
                            onClick = { openDatePicker() },
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.MintBg,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date", tint = EmPalette.Primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (selectedQuickDateIdx == -1) dateLabel else locText(language, "Pick Date", "ఇతర తేదీ", "अन्य तिथि", "வேறு தேதி", "ಬೇರೆ ದಿನಾಂಕ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickDates.forEach { (offset, label) ->
                            val selected = selectedQuickDateIdx == offset
                            Surface(
                                onClick = {
                                    selectedQuickDateIdx = offset
                                    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                                    selectedDateMillis = cal.timeInMillis
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EmPalette.Deep else EmPalette.MintBg,
                                border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                    Text(
                                        text = label,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (selected) EmPalette.White else EmPalette.Ink,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Time Picker Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = locText(language, "⏰ Select Time", "⏰ సమయం ఎంచుకోండి", "⏰ समय चुनें", "⏰ நேரம் தேர்வு", "⏰ ಸಮಯ ಆಯ್ಕೆ"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = EmPalette.Deep
                        )
                        Surface(
                            onClick = { openTimePicker() },
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.MintBg,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = "Pick time", tint = EmPalette.Primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = selectedTimeLabel,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_SLOTS.forEach { preset ->
                            val selected = selectedTimeLabel == preset.label
                            Surface(
                                onClick = {
                                    selectedHour = preset.hour24
                                    selectedMinute = preset.minute
                                    selectedTimeLabel = preset.label
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EmPalette.Primary else EmPalette.MintBg,
                                border = BorderStroke(1.dp, if (selected) EmPalette.Primary else EmPalette.Border),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                                    Text(
                                        text = preset.label.replace(" AM", "\nAM").replace(" PM", "\nPM"),
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        lineHeight = 12.sp,
                                        color = if (selected) EmPalette.White else EmPalette.Ink
                                    )
                                }
                            }
                        }
                    }
                }

                // Disease / Symptoms Message Box
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = locText(
                            language,
                            en = "🩺 Health Issue / Symptoms",
                            te = "🩺 రోగం / సమస్య వివరాలు రాయండి",
                            hi = "🩺 बीमारी / लक्षण लिखें",
                            ta = "🩺 நோய் / அறிகுறிகள்",
                            kn = "🩺 ಕಾಯಿಲೆ / ಲಕ್ಷಣಗಳು"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = EmPalette.Deep
                    )
                    OutlinedTextField(
                        value = symptomsText,
                        onValueChange = { if (it.length <= 300) symptomsText = it },
                        placeholder = {
                            Text(
                                text = locText(
                                    language,
                                    en = "e.g. Fever, high sugar, headache, chest discomfort...",
                                    te = "ఉదా: జ్వరం, షుగర్ ఎక్కువ, తలనొప్పి, బీపీ పెరుగుదల...",
                                    hi = "जैसे: बुखार, शुगर बढ़ना, सिरदर्द...",
                                    ta = "எ.கா: காய்ச்சல், சர்க்கரை அதிகம்...",
                                    kn = "ಉದಾ: ಜ್ವರ, ಶುಗರ್ ಹೆಚ್ಚು..."
                                ),
                                fontFamily = fontFamily,
                                fontSize = 12.5.sp,
                                color = EmPalette.Muted
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmPalette.Primary,
                            unfocusedBorderColor = EmPalette.Border,
                            focusedContainerColor = EmPalette.MintBg.copy(alpha = 0.4f),
                            unfocusedContainerColor = EmPalette.MintBg.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_symptoms_input")
                    )
                }

                // Reminder Call Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = locText(
                                        language,
                                        en = "⏰ Time Reminder Call / Alert",
                                        te = "⏰ టైమ్ రిమైండర్ కాల్ / అలర్ట్",
                                        hi = "⏰ समय रिमाइंडर अलर्ट",
                                        ta = "⏰ நேர நினைவூட்டல்",
                                        kn = "⏰ ಸಮಯ ನೆನಪಿಸುವಿಕೆ"
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = locText(
                                        language,
                                        en = "Notification with Call button 15 min before",
                                        te = "15 నిమి. ముందు కాల్ బటన్‌తో అలర్ట్",
                                        hi = "15 मिनट पहले कॉल बटन सहित अलर्ट",
                                        ta = "15 நிமி. முன் அழைப்பு பொத்தான் எச்சரிக்கை",
                                        kn = "15 ನಿಮಿ. ಮುನ್ನ ಕರೆ ಬಟನ್ ಅಲರ್ಟ್"
                                    ),
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    color = EmPalette.Ink
                                )
                            }
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { reminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EmPalette.White,
                                checkedTrackColor = EmPalette.Primary
                            )
                        )
                    }
                }

                // Booking Summary Card (Consultancy Fee, Platform Fee, Tax, Total)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.CardCream,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = locText(
                                language,
                                en = "🧾 Booking Summary",
                                te = "🧾 బుకింగ్ వివరాలు (Summary)",
                                hi = "🧾 बुकिंग सारांश",
                                ta = "🧾 முன்பதிவு சுருக்கம்",
                                kn = "🧾 ಬುಕಿಂಗ್ ಸಾರಾಂಶ"
                            ),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = EmPalette.Deep
                        )
                        SummaryRow(
                            label = locText(language, "Consultancy Fee", "కన్సల్టెన్సీ ఫీజు", "परामर्श शुल्क", "ஆலோசனைக் கட்டணம்", "ಸಮಾಲೋಚನೆ ಶುಲ್ಕ"),
                            value = "₹$consultancyFee",
                            fontFamily = fontFamily
                        )
                        SummaryRow(
                            label = locText(language, "Platform Fee", "ప్లాట్‌ఫారమ్ ఫీజు", "प्लेटफ़ॉर्म शुल्क", "தளக் கட்டணம்", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಶುಲ್ಕ"),
                            value = "₹$platformFee",
                            fontFamily = fontFamily
                        )
                        SummaryRow(
                            label = locText(language, "Tax (GST 18%)", "పన్ను (GST 18%)", "टैक्स (GST 18%)", "வரி (GST 18%)", "ತೆರಿಗೆ (GST 18%)"),
                            value = "₹$taxAmount",
                            fontFamily = fontFamily
                        )
                        HorizontalDivider(color = EmPalette.Border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = locText(language, "Total Payable", "మొత్తం చెల్లింపు", "कुल देय राशि", "மொத்த தொகை", "ಒಟ್ಟು ಮೊತ್ತ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = "₹$totalAmount",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp,
                                color = EmPalette.Deep
                            )
                        }
                        Text(
                            text = locText(
                                language,
                                en = "Demo checkout — payment gateway coming soon",
                                te = "డెమో చెక్‌అవుట్ — ప్రస్తుతం డబ్బు వసూలు చేయబడదు",
                                hi = "डेमो चेकआउट — अभी पैसे नहीं कटेंगे",
                                ta = "மாதிரி கட்டணம் — பணம் பிடித்தம் இல்லை",
                                kn = "ಡೆಮೊ ಚೆಕ್ಔಟ್ — ಹಣ ಕಡಿತವಾಗುವುದಿಲ್ಲ"
                            ),
                            fontFamily = fontFamily,
                            fontSize = 10.5.sp,
                            color = EmPalette.Muted
                        )
                    }
                }

                // Bottom Pay Now Button
                Button(
                    onClick = {
                        val apptMillis = AppointmentReminderScheduler.computeAppointmentMillis(
                            dateMillis = selectedDateMillis,
                            hourOfDay = selectedHour,
                            minute = selectedMinute
                        )
                        onPayAndConfirm(
                            dateLabel,
                            selectedTimeLabel,
                            apptMillis,
                            symptomsText.trim(),
                            consultancyFee,
                            platformFee,
                            taxAmount,
                            totalAmount,
                            reminderEnabled
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("booking_pay_now_button")
                ) {
                    Icon(Icons.Rounded.Payment, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = locText(
                            language,
                            en = "Pay Now • ₹$totalAmount",
                            te = "Pay Now • ₹$totalAmount",
                            hi = "अभी भुगतान करें • ₹$totalAmount",
                            ta = "பணம் செலுத்து • ₹$totalAmount",
                            kn = "ಈಗ ಪಾವತಿಸಿ • ₹$totalAmount"
                        ),
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = fontFamily,
            fontSize = 12.5.sp,
            color = EmPalette.Ink
        )
        Text(
            text = value,
            fontFamily = JakartaFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = EmPalette.Ink
        )
    }
}
