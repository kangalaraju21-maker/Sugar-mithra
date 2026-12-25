package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.CalendarContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
import com.example.ui.components.VelaCareSupportCard
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.NearbyDoctor
import com.example.data.NearbyDoctorsRepository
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
import com.example.utils.DetectedLocation
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocationUtils
import com.example.utils.locText
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerType
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.partner.ApprovedDoctorPartnerCard
import com.example.ui.partner.pt
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val PLATFORM_FEE_INR = 25
private const val GST_RATE = 0.18
private val RADIUS_OPTIONS_KM = listOf(5, 10, 25)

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
    val latitude: Double,
    val longitude: Double,
    val type: String,
    val dateLabel: String,
    val timeSlot: String,
    val symptoms: String,
    val totalInr: Int,
    val reminderEnabled: Boolean,
    val appointmentMillis: Long,
    val videoRoomUrl: String = ""
)

private fun formatDistanceKm(km: Double): String =
    if (km < 1.0) "${(km * 1000).roundToInt()} m" else String.format(Locale.US, "%.1f km", km)

@Composable
fun TelemedicineScreen(
    bookings: List<TelemedicineBookingEntity>,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    emergencyCard: EmergencyCardEntity,
    language: AppLanguage,
    onBookDoctor: (doctorName: String, speciality: String, dateLabel: String, timeSlot: String) -> Unit,
    onDeleteBooking: (Long) -> Unit,
    onBack: () -> Unit,
    preselectedPartnerDoctor: PartnerDoctor? = null,
    preselectedPartnerIsVideo: Boolean = false,
    onClearPreselectedPartner: () -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont

    // Strict GPS-only doctor list state (zero hardcoded demo doctors)
    var hasLocationPermission by remember { mutableStateOf(LocationUtils.hasCoarseLocationPermission(context)) }
    var detectedLocation by remember { mutableStateOf<DetectedLocation?>(null) }
    var selectedRadiusKm by remember { mutableIntStateOf(10) }
    var nearbyDoctors by remember { mutableStateOf<List<NearbyDoctor>>(emptyList()) }
    var isLocating by remember { mutableStateOf(false) }
    var isFetchingDoctors by remember { mutableStateOf(false) }
    var hasCompletedFirstLookup by remember { mutableStateOf(false) }
    var fromCache by remember { mutableStateOf(false) }
    var isSystemGpsOff by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    var activeBookingDoctor by remember { mutableStateOf<NearbyDoctor?>(null) }
    var activePartnerDoctorForBooking by remember { mutableStateOf<PartnerDoctor?>(null) }
    var activeBookingType by remember { mutableStateOf("APPOINTMENT") } // "APPOINTMENT" or "VIDEO"
    var justBooked by remember { mutableStateOf<ConfirmedBannerInfo?>(null) }
    var activeVideoRoom by remember { mutableStateOf<VideoConsultRoomData?>(null) }
    var activeVideoSaveKey by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var detailsVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(preselectedPartnerDoctor, preselectedPartnerIsVideo) {
        val partner = preselectedPartnerDoctor ?: return@LaunchedEffect
        val fee = if (preselectedPartnerIsVideo) partner.videoFee else partner.clinicFee
        activePartnerDoctorForBooking = partner
        activeBookingType = if (preselectedPartnerIsVideo) "VIDEO" else "APPOINTMENT"
        activeBookingDoctor = NearbyDoctor(
            id = "partner_${partner.id}",
            name = partner.ownerName,
            speciality = listOf(partner.speciality, partner.qualification).filter { it.isNotBlank() }.joinToString(" • "),
            address = listOf(partner.address, partner.city).filter { it.isNotBlank() }.distinct().joinToString(", "),
            areaName = partner.city,
            phone = partner.mobile,
            openingHours = "${partner.openingTime} - ${partner.closingTime}",
            latitude = 0.0,
            longitude = 0.0,
            distanceKm = 0.0,
            isDoctorOrClinic = true,
            isGovernment = false,
            estimatedFeeInr = fee.roundToInt()
        )
    }

    val partnerRepository = remember(context) { PartnerRepository(context) }
    var approvedPartnerDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    val firebaseUid = remember { runCatching { Firebase.auth.currentUser?.uid }.getOrNull() }
    LaunchedEffect(firebaseUid) {
        if (firebaseUid.isNullOrBlank()) return@LaunchedEffect
        partnerRepository.observeApprovedDoctors()
            .catch { e -> if (e is CancellationException) throw e }
            .collect { approvedPartnerDoctors = it }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun fetchDoctorsForLocation(loc: DetectedLocation, radiusKm: Int) {
        scope.launch {
            isFetchingDoctors = true
            locationError = null
            // Immediately show nearby cached doctors if within 10 km of current GPS
            val cachedNear = NearbyDoctorsRepository.loadNearbyCache(context, loc.latitude, loc.longitude, radiusKm)
            if (cachedNear.isNotEmpty()) {
                nearbyDoctors = cachedNear
                fromCache = true
            }
            val result = NearbyDoctorsRepository.fetchNearbyDoctors(
                context = context,
                latitude = loc.latitude,
                longitude = loc.longitude,
                areaName = loc.areaName,
                radiusKm = radiusKm
            )
            isFetchingDoctors = false
            hasCompletedFirstLookup = true
            nearbyDoctors = result.doctors
            fromCache = result.fromCache
            if (result.errorMessage != null && result.doctors.isEmpty()) {
                locationError = locText(
                    language,
                    en = "Unable to reach map server. Check internet and tap Retry.",
                    te = "మ్యాప్ సర్వర్ అందుబాటులో లేదు. ఇంటర్నెట్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి.",
                    hi = "मैप सर्वर उपलब्ध नहीं है। इंटरनेट जांचें और फिर से कोशिश करें।",
                    ta = "வரைபட சேவையகம் கிடைக்கவில்லை. இணையத்தை சரிபார்க்கவும்.",
                    kn = "ನಕ್ಷೆ ಸರ್ವರ್ ಲಭ್ಯವಿಲ್ಲ. ಇಂಟರ್ನೆಟ್ ಪರಿಶೀಲಿಸಿ."
                )
            }
        }
    }

    fun detectGpsAndLoad(radiusKm: Int = selectedRadiusKm) {
        scope.launch {
            isLocating = true
            locationError = null
            if (!LocationUtils.isDeviceLocationEnabled(context)) {
                isLocating = false
                isSystemGpsOff = true
                detectedLocation = null
                nearbyDoctors = emptyList()
                hasCompletedFirstLookup = true
                locationError = locText(
                    language,
                    en = "Phone Location / GPS is turned OFF. Tap 'Turn On GPS' below and return to see nearby doctors.",
                    te = "ఫోన్ GPS ఆఫ్‌లో ఉంది. కింద 'GPS ఆన్ చేయండి' నొక్కి ఆన్ చేసి తిరిగి రండి.",
                    hi = "फ़ोन का GPS बंद है। नीचे 'GPS चालू करें' दबाकर लोकेशन ऑन करें।",
                    ta = "போனில் GPS அணைந்துள்ளது. கீழே 'GPS இயக்கு' அழுத்தி இயக்கவும்.",
                    kn = "ಫೋನ್ GPS ಆಫ್ ಆಗಿದೆ. ಕೆಳಗೆ 'GPS ಆನ್ ಮಾಡಿ' ಒತ್ತಿ."
                )
                return@launch
            }
            isSystemGpsOff = false
            val loc = LocationUtils.detectCurrentLocation(context)
            isLocating = false
            if (loc != null) {
                detectedLocation = loc
                fetchDoctorsForLocation(loc, radiusKm)
            } else {
                detectedLocation = null
                nearbyDoctors = emptyList()
                hasCompletedFirstLookup = true
                locationError = locText(
                    language,
                    en = "Couldn't get a GPS fix yet. Enable Location Accuracy or move near a window, then tap Retry GPS.",
                    te = "GPS సిగ్నల్ ఇంకా అందలేదు. దయచేసి కిటికీ దగ్గరకు వెళ్లి లేదా Location Accuracy ఆన్ చేసి మళ్లీ ప్రయత్నించండి.",
                    hi = "GPS सिग्नल अभी नहीं मिला। Location Accuracy चालू करें और फिर कोशिश करें।",
                    ta = "GPS சிக்னல் கிடைக்கவில்லை. மீண்டும் முயற்சிக்கவும்.",
                    kn = "GPS ಸಿಗ್ನಲ್ ಇನ್ನೂ ಸಿಕ್ಕಿಲ್ಲ. ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
                )
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            LocationUtils.hasCoarseLocationPermission(context)
        hasLocationPermission = granted
        if (granted) {
            detectGpsAndLoad(selectedRadiusKm)
        } else {
            nearbyDoctors = emptyList()
            hasCompletedFirstLookup = true
            locationError = locText(
                language,
                en = "Location permission is required to show doctors near your GPS location.",
                te = "మీ GPS లొకేషన్ దగ్గర ఉన్న డాక్టర్లను మాత్రమే చూపించడానికి లొకేషన్ అనుమతి అవసరం.",
                hi = "आपके GPS स्थान के पास के डॉक्टर दिखाने के लिए अनुमति आवश्यक है।",
                ta = "உங்கள் GPS அருகிலுள்ள மருத்துவர்களைக் காட்ட அனுமதி தேவை.",
                kn = "ನಿಮ್ಮ GPS ಹತ್ತಿರದ ವೈದ್ಯರನ್ನು ತೋರಿಸಲು ಅನುಮತಿ ಅಗತ್ಯವಿದೆ."
            )
        }
    }

    LaunchedEffect(Unit) {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            hasLocationPermission = true
            detectGpsAndLoad(selectedRadiusKm)
        }
    }

    // Automatically detect GPS again when user returns from Phone Location Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val permNow = LocationUtils.hasCoarseLocationPermission(context)
                val gpsNow = LocationUtils.isDeviceLocationEnabled(context)
                hasLocationPermission = permNow
                if (permNow && gpsNow && detectedLocation == null && !isLocating && !isFetchingDoctors) {
                    isSystemGpsOff = false
                    detectGpsAndLoad(selectedRadiusKm)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val triggerGpsRefresh: () -> Unit = {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            hasLocationPermission = true
            detectGpsAndLoad(selectedRadiusKm)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun openDirections(name: String, lat: Double, lng: Double) {
        val label = Uri.encode(name)
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($label)")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        runCatching { context.startActivity(intent) }.onFailure {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }

    fun sendReportSummary(name: String, phone: String, symptoms: String = "") {
        val lastSugar = sugarLogs.firstOrNull()?.let { "${it.value} mg/dL" } ?: "N/A"
        val lastBp = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic} mmHg" } ?: "N/A"
        val msg = buildString {
            append("నమస్తే $name గారు 🙏\n")
            append("VelaCare Health Report\n")
            append("👤 Patient: ${emergencyCard.name.ifBlank { "Member" }}\n")
            append("🩸 Last Sugar: $lastSugar\n")
            append("❤️ Last BP: $lastBp\n")
            if (symptoms.isNotBlank()) append("🩺 Symptoms: $symptoms\n")
            append("💊 Medicines: ${emergencyCard.medicinesSummary.ifBlank { "See app" }}")
        }
        HealthSafetyUtils.sendWhatsAppAlert(context, phone, msg)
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

    val areaLabel = detectedLocation?.areaName?.takeIf { it.isNotBlank() }
        ?: detectedLocation?.let { String.format(Locale.US, "%.3f, %.3f", it.latitude, it.longitude) }
        ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .navigationBarsPadding()
            .testTag("telemedicine_screen")
    ) {
        // Deep Emerald Header with real photo banner
        HeaderBannerBackground(
            bannerRes = R.drawable.img_banner_doctor_1797987377367,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = EmPalette.White,
                    shadowElevation = 2.dp,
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
                Spacer(modifier = Modifier.width(10.dp))
                PageHeaderIconBadge(
                    iconRes = R.drawable.img_doctor_consult_icon_1797933518463,
                    contentDescription = null,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locText(
                            language,
                            en = "👨‍⚕️ Nearby Doctors",
                            te = "👨‍⚕️ దగ్గర్లోని డాక్టర్లు",
                            hi = "👨‍⚕️ नजदीकी डॉक्टर",
                            ta = "👨‍⚕️ அருகிலுள்ள மருத்துவர்கள்",
                            kn = "👨‍⚕️ ಹತ್ತಿರದ ವೈದ್ಯರು"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.5.sp,
                        color = EmPalette.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (areaLabel.isNotBlank()) {
                            "📍 $areaLabel • $selectedRadiusKm km GPS"
                        } else {
                            locText(
                                language,
                                en = "GPS location doctors only",
                                te = "మీ GPS లొకేషన్ డాక్టర్లు మాత్రమే",
                                hi = "केवल GPS लोकेशन के डॉक्टर",
                                ta = "GPS இருப்பிட மருத்துவர்கள் மட்டும்",
                                kn = "GPS ಸ್ಥಳದ ವೈದ್ಯರು ಮಾತ್ರ"
                            )
                        },
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = EmPalette.Mint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = triggerGpsRefresh,
                    enabled = !isLocating && !isFetchingDoctors,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("telemedicine_refresh_gps_button")
                ) {
                    if (isLocating || isFetchingDoctors) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = EmPalette.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Refresh GPS",
                            tint = EmPalette.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact GPS Status + Radius Filter Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.CardCream,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("telemedicine_gps_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when {
                                        isLocating -> locText(language, "Detecting GPS...", "GPS గుర్తిస్తున్నాము...", "GPS खोज रहे हैं...", "GPS கண்டறிகிறது...", "GPS ಹುಡುಕುತ್ತಿದೆ...")
                                        isFetchingDoctors -> locText(language, "Finding nearby doctors...", "దగ్గర్లోని డాక్టర్లను వెతుకుతున్నాము...", "पास के डॉक्टर खोज रहे हैं...", "மருத்துவர்களைத் தேடுகிறது...", "ವೈದ್ಯರನ್ನು ಹುಡುಕುತ್ತಿದೆ...")
                                        areaLabel.isNotBlank() -> {
                                            val tag = if (fromCache) {
                                                locText(language, "saved", "సేవ్", "सेव", "சேமிப்பு", "ಉಳಿಸಿದ")
                                            } else {
                                                locText(language, "live GPS", "లైవ్ GPS", "लाइव GPS", "நேரலை GPS", "ಲೈವ್ GPS")
                                            }
                                            "$areaLabel • $tag (${nearbyDoctors.size})"
                                        }
                                        else -> locText(language, "GPS location required", "GPS లొకేషన్ అవసరం", "GPS लोकेशन आवश्यक", "GPS இடம் தேவை", "GPS ಸ್ಥಳ ಅಗತ್ಯ")
                                    },
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = EmPalette.Deep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (detectedLocation != null) {
                                Text(
                                    text = locText(language, "Demo booking", "డెమో బుకింగ్", "डेमो बुकिंग", "மாதிரி", "ಡೆಮೊ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = EmPalette.Muted
                                )
                            }
                        }

                        // Compact radius chips: 5 km / 10 km / 25 km
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RADIUS_OPTIONS_KM.forEach { km ->
                                val selected = selectedRadiusKm == km
                                Surface(
                                    onClick = {
                                        if (selectedRadiusKm != km) {
                                            selectedRadiusKm = km
                                            val loc = detectedLocation
                                            if (loc != null) {
                                                fetchDoctorsForLocation(loc, km)
                                            } else if (hasLocationPermission) {
                                                detectGpsAndLoad(km)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) EmPalette.Deep else EmPalette.White,
                                    border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("telemedicine_radius_${km}km")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$km km",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (selected) EmPalette.White else EmPalette.Deep
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                            if (info.type == "VIDEO" && info.videoRoomUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        activeVideoSaveKey = Triple(info.doctorName, info.dateLabel, info.timeSlot)
                                        activeVideoRoom = VideoConsultRoomData(
                                            doctorName = info.doctorName,
                                            doctorPhone = info.doctorPhone,
                                            dateLabel = info.dateLabel,
                                            timeSlot = info.timeSlot,
                                            symptoms = info.symptoms,
                                            roomUrl = info.videoRoomUrl
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmPalette.Orange,
                                        contentColor = EmPalette.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("confirmed_open_video_room_button")
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(19.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = locText(
                                            language,
                                            en = "Setup & Join Video Room",
                                            te = "వీడియో రూమ్ సెటప్ & జాయిన్",
                                            hi = "वीडियो रूम सेटअप व जॉइन करें",
                                            ta = "வீடியோ அறை அமைப்பு & சேர்க",
                                            kn = "ವೀಡಿಯೊ ರೂಮ್ ಸೆಟಪ್ & ಸೇರಿ"
                                        ),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (info.doctorPhone.isNotBlank()) {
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
                                        onClick = { sendReportSummary(info.doctorName, info.doctorPhone, info.symptoms) },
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
                                } else {
                                    Button(
                                        onClick = { openDirections(info.doctorName, info.latitude, info.longitude) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = locText(language, "Directions", "దిశలు", "दिशाएं", "வழி", "ದಿಕ್ಕುಗಳು"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1
                                        )
                                    }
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

            if (approvedPartnerDoctors.isNotEmpty()) {
                item {
                    Text(
                        text = pt(language, "Verified VelaCare Doctors", "ధృవీకరించబడిన VelaCare డాక్టర్లు"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = com.example.firebase.PartnerColors.DarkGreen
                    )
                }
                items(approvedPartnerDoctors, key = { "partner_doc_${it.id}" }) { pDoc ->
                    ApprovedDoctorPartnerCard(doctor = pDoc, lang = language)
                }
            }

            // Section Heading
            item {
                Text(
                    text = locText(
                        language,
                        en = "🩺 Doctors Near Your GPS Location",
                        te = "🩺 మీ GPS లొకేషన్ దగ్గర డాక్టర్లు",
                        hi = "🩺 आपके GPS के पास डॉक्टर",
                        ta = "🩺 உங்கள் GPS அருகிலுள்ள மருத்துவர்கள்",
                        kn = "🩺 ನಿಮ್ಮ GPS ಹತ್ತಿರದ ವೈದ್ಯರು"
                    ),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = EmPalette.Deep
                )
            }

            // Strictly GPS-gated content states (no fake demo doctors!)
            when {
                !hasLocationPermission -> {
                    item {
                        GpsStateCard(
                            emoji = "📍",
                            title = locText(
                                language,
                                en = "Enable GPS to See Nearby Doctors",
                                te = "దగ్గర్లోని డాక్టర్ల కోసం GPS ఆన్ చేయండి",
                                hi = "पास के डॉक्टर देखने के लिए GPS चालू करें",
                                ta = "அருகிலுள்ள மருத்துவர்களைப் பார்க்க GPS இயக்கவும்",
                                kn = "ಹತ್ತಿರದ ವೈದ್ಯರನ್ನು ನೋಡಲು GPS ಆನ್ ಮಾಡಿ"
                            ),
                            message = locText(
                                language,
                                en = "Only real doctors and clinics near your current GPS location will be shown here.",
                                te = "మీ ప్రస్తుత GPS లొకేషన్ దగ్గర ఉన్న నిజమైన డాక్టర్లు మరియు క్లినిక్‌లు మాత్రమే ఇక్కడ కనిపిస్తాయి.",
                                hi = "यहाँ केवल आपके वर्तमान GPS स्थान के पास के असली डॉक्टर और क्लिनिक दिखाए जाएंगे।",
                                ta = "உங்கள் தற்போதைய GPS அருகிலுள்ள உண்மையான மருத்துவர்கள் மட்டுமே காண்பிக்கப்படுவர்.",
                                kn = "ನಿಮ್ಮ ಪ್ರಸ್ತುತ GPS ಹತ್ತಿರದ ನಿಜವಾದ ವೈದ್ಯರು ಮತ್ತು ಕ್ಲಿನಿಕ್‌ಗಳು ಮಾತ್ರ ಇಲ್ಲಿ ಕಾಣಿಸುತ್ತವೆ."
                            ),
                            buttonLabel = locText(
                                language,
                                en = "Allow GPS Location",
                                te = "GPS లొకేషన్ అనుమతించండి",
                                hi = "GPS लोकेशन की अनुमति दें",
                                ta = "GPS அனுமதி வழங்கவும்",
                                kn = "GPS ಸ್ಥಳ ಅನುಮತಿಸಿ"
                            ),
                            fontFamily = fontFamily,
                            onAction = triggerGpsRefresh,
                            buttonTestTag = "telemedicine_enable_gps_button"
                        )
                    }
                }

                (isLocating || isFetchingDoctors) && nearbyDoctors.isEmpty() -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = EmPalette.Primary)
                                Text(
                                    text = if (isLocating) {
                                        locText(language, "Detecting your GPS location...", "మీ GPS లొకేషన్ గుర్తిస్తున్నాము...", "आपका GPS स्थान खोज रहे हैं...", "உங்கள் GPS இருப்பிடத்தை கண்டறிகிறது...", "ನಿಮ್ಮ GPS ಸ್ಥಳ ಪತ್ತೆಹಚ್ಚುತ್ತಿದೆ...")
                                    } else {
                                        locText(language, "Searching doctors within $selectedRadiusKm km...", "$selectedRadiusKm కి.మీ. పరిధిలో డాక్టర్లను వెతుకుతున్నాము...", "$selectedRadiusKm किमी के भीतर डॉक्टर खोज रहे हैं...", "$selectedRadiusKm கி.மீ.க்குள் மருத்துவர்களைத் தேடுகிறது...", "$selectedRadiusKm ಕಿ.ಮೀ. ವ್ಯಾಪ್ತಿಯಲ್ಲಿ ವೈದ್ಯರನ್ನು ಹುಡುಕುತ್ತಿದೆ...")
                                    },
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = EmPalette.Deep,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                nearbyDoctors.isEmpty() && hasCompletedFirstLookup -> {
                    item {
                        val nextRadius = RADIUS_OPTIONS_KM.firstOrNull { it > selectedRadiusKm }
                        GpsStateCard(
                            emoji = if (detectedLocation == null) "📡" else "🔎",
                            title = if (detectedLocation == null) {
                                locText(
                                    language,
                                    en = "GPS Location Unavailable",
                                    te = "GPS లొకేషన్ దొరకలేదు",
                                    hi = "GPS स्थान उपलब्ध नहीं",
                                    ta = "GPS இருப்பிடம் கிடைக்கவில்லை",
                                    kn = "GPS ಸ್ಥಳ ಲಭ್ಯವಿಲ್ಲ"
                                )
                            } else {
                                locText(
                                    language,
                                    en = "No doctors found within $selectedRadiusKm km",
                                    te = "$selectedRadiusKm కి.మీ. లోపల డాక్టర్లు కనబడలేదు",
                                    hi = "$selectedRadiusKm किमी के भीतर कोई डॉक्टर नहीं मिला",
                                    ta = "$selectedRadiusKm கி.மீ.க்குள் மருத்துவர்கள் இல்லை",
                                    kn = "$selectedRadiusKm ಕಿ.ಮೀ. ಒಳಗೆ ವೈದ್ಯರು ಕಂಡುಬಂದಿಲ್ಲ"
                                )
                            },
                            message = locationError ?: locText(
                                language,
                                en = if (nextRadius != null) "Try expanding the search radius to $nextRadius km or refresh GPS." else "Try refreshing your GPS location or checking your internet connection.",
                                te = if (nextRadius != null) "పరిధిని $nextRadius కి.మీ.కు పెంచి చూడండి లేదా GPS రీఫ్రెష్ చేయండి." else "GPS రీఫ్రెష్ చేసి లేదా ఇంటర్నెట్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి.",
                                hi = if (nextRadius != null) "दूरी बढ़ाकर $nextRadius किमी करें या GPS रीफ्रेश करें।" else "GPS रीफ्रेश करें या इंटरनेट जांचें।",
                                ta = if (nextRadius != null) "தூரத்தை $nextRadius கி.மீ. ஆக விரிவுபடுத்தவும்." else "GPS புதுப்பித்து மீண்டும் முயற்சிக்கவும்.",
                                kn = if (nextRadius != null) "ದೂರವನ್ನು $nextRadius ಕಿ.ಮೀ. ಗೆ ವಿಸ್ತರಿಸಿ." else "GPS ರಿಫ್ರೆಶ್ ಮಾಡಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
                            ),
                            buttonLabel = when {
                                detectedLocation != null && nextRadius != null -> locText(
                                    language,
                                    en = "Search $nextRadius km",
                                    te = "$nextRadius కి.మీ. లో వెతకండి",
                                    hi = "$nextRadius किमी में खोजें",
                                    ta = "$nextRadius கி.மீ. தேடு",
                                    kn = "$nextRadius ಕಿ.ಮೀ. ಹುಡುಕಿ"
                                )
                                isSystemGpsOff -> locText(
                                    language,
                                    en = "Turn On GPS",
                                    te = "GPS ఆన్ చేయండి",
                                    hi = "GPS चालू करें",
                                    ta = "GPS இயக்கு",
                                    kn = "GPS ಆನ್ ಮಾಡಿ"
                                )
                                else -> locText(
                                    language,
                                    en = "Retry GPS",
                                    te = "GPS మళ్లీ ప్రయత్నించండి",
                                    hi = "GPS पुनः प्रयास करें",
                                    ta = "மீண்டும் முயற்சி",
                                    kn = "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ"
                                )
                            },
                            fontFamily = fontFamily,
                            onAction = {
                                val loc = detectedLocation
                                when {
                                    loc != null && nextRadius != null -> {
                                        selectedRadiusKm = nextRadius
                                        fetchDoctorsForLocation(loc, nextRadius)
                                    }
                                    isSystemGpsOff -> {
                                        runCatching {
                                            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                        }.onFailure {
                                            triggerGpsRefresh()
                                        }
                                    }
                                    else -> triggerGpsRefresh()
                                }
                            },
                            buttonTestTag = "telemedicine_retry_gps_button"
                        )
                    }
                }

                else -> {
                    items(nearbyDoctors, key = { it.id }) { doc ->
                        NearbyDoctorProfileCard(
                            doctor = doc,
                            language = language,
                            fontFamily = fontFamily,
                            onDirections = { openDirections(doc.name, doc.latitude, doc.longitude) },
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
                }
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

                            if (extra?.consultationType == "VIDEO") {
                                val resolvedRoomUrl = extra.videoRoomUrl.ifBlank {
                                    AppointmentReminderScheduler.generateVideoRoomUrl(b.doctorName, b.id)
                                }
                                val roomData = VideoConsultRoomData(
                                    doctorName = b.doctorName,
                                    doctorPhone = extra.doctorPhone,
                                    dateLabel = b.dateLabel,
                                    timeSlot = b.timeSlot,
                                    symptoms = extra.symptoms,
                                    roomUrl = resolvedRoomUrl
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            activeVideoSaveKey = Triple(b.doctorName, b.dateLabel, b.timeSlot)
                                            activeVideoRoom = roomData
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmPalette.Orange,
                                            contentColor = EmPalette.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("booking_open_video_room_${b.id}")
                                    ) {
                                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = locText(language, "Video Room", "వీడియో రూమ్", "वीडियो रूम", "வீடியோ அறை", "ವೀಡಿಯೊ ರೂಮ್"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { shareVideoRoomOnWhatsApp(context, roomData, language) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFF16A34A)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("booking_share_video_link_${b.id}")
                                    ) {
                                        Icon(Icons.Rounded.Send, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = locText(language, "Share Link", "లింక్ పంపండి", "लिंक भेजें", "இணைப்பு பகிர்", "ಲಿಂಕ್ ಹಂಚಿ"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF16A34A),
                                            maxLines = 1
                                        )
                                    }
                                }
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

            item {
                VelaCareSupportCard(
                    language = language,
                    issueTopic = "Doctor Booking / Payment Issue"
                )
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
            DisclaimerFooter(language = language)
        }
    }

    // Booking Sheet Modal (Date, Time, Disease Message Box, Summary + Fee/Platform/Tax, Pay Now, Reminder Call)
    activeBookingDoctor?.let { doc ->
        val bookingPartner = activePartnerDoctorForBooking
        val currencySym = bookingPartner?.let { partnerCurrencySymbol(it.country) } ?: "₹"
        DoctorBookingDialog(
            doctor = doc,
            consultationType = activeBookingType,
            language = language,
            fontFamily = fontFamily,
            currencySymbol = currencySym,
            isApprovedPartner = bookingPartner != null,
            onDismiss = {
                activeBookingDoctor = null
                activePartnerDoctorForBooking = null
                onClearPreselectedPartner()
            },
            onPayAndConfirm = { dateLabel, timeSlot, appointmentMillis, symptoms, consultancyFee, platformFee, taxAmount, totalAmount, reminderEnabled ->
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

                val videoRoomUrl = if (activeBookingType == "VIDEO") {
                    AppointmentReminderScheduler.generateVideoRoomUrl(doc.name)
                } else {
                    ""
                }

                onBookDoctor(doc.name, doc.speciality, dateLabel, timeSlot)

                if (bookingPartner != null) {
                    scope.launch {
                        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
                        if (!uid.isNullOrBlank()) {
                            partnerRepository.createBooking(
                                userName = emergencyCard.name.ifBlank { "Patient" },
                                partnerId = bookingPartner.id,
                                partnerName = bookingPartner.ownerName,
                                partnerType = PartnerType.DOCTOR,
                                countryCode = bookingPartner.country,
                                dateLabel = dateLabel,
                                timeLabel = timeSlot,
                                totalAmount = totalAmount.toDouble()
                            )
                        }
                    }
                }

                BookingDetailsStore.save(
                    context = context,
                    doctorName = doc.name,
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
                        appointmentMillis = appointmentMillis,
                        videoRoomUrl = videoRoomUrl
                    )
                )

                if (reminderEnabled) {
                    AppointmentReminderScheduler.scheduleReminder(
                        context = context,
                        requestCode = reqCode,
                        doctorName = doc.name,
                        appointmentMillis = appointmentMillis,
                        timeSlot = timeSlot,
                        consultationType = activeBookingType,
                        doctorPhone = doc.phone,
                        videoRoomUrl = videoRoomUrl
                    )
                }

                justBooked = ConfirmedBannerInfo(
                    doctorName = doc.name,
                    doctorPhone = doc.phone,
                    latitude = doc.latitude,
                    longitude = doc.longitude,
                    type = activeBookingType,
                    dateLabel = dateLabel,
                    timeSlot = timeSlot,
                    symptoms = symptoms,
                    totalInr = totalAmount,
                    reminderEnabled = reminderEnabled,
                    appointmentMillis = appointmentMillis,
                    videoRoomUrl = videoRoomUrl
                )
                detailsVersion += 1
                activeBookingDoctor = null
                activePartnerDoctorForBooking = null
                onClearPreselectedPartner()
            }
        )
    }

    // Video Consultancy Setup & Waiting Room Dialog
    activeVideoRoom?.let { room ->
        VideoConsultRoomDialog(
            room = room,
            language = language,
            fontFamily = fontFamily,
            onSaveRoomUrl = { newUrl ->
                val clean = newUrl.trim()
                if (clean.isNotBlank()) {
                    activeVideoRoom = room.copy(roomUrl = clean)
                    activeVideoSaveKey?.let { (docName, dLabel, tSlot) ->
                        val existing = BookingDetailsStore.load(context, docName, dLabel, tSlot)
                        if (existing != null) {
                            BookingDetailsStore.save(
                                context,
                                docName,
                                dLabel,
                                tSlot,
                                existing.copy(videoRoomUrl = clean)
                            )
                            detailsVersion += 1
                        }
                    }
                    justBooked = justBooked?.let { cur ->
                        if (cur.doctorName == room.doctorName && cur.dateLabel == room.dateLabel && cur.timeSlot == room.timeSlot) {
                            cur.copy(videoRoomUrl = clean)
                        } else cur
                    }
                }
            },
            onDismiss = {
                activeVideoRoom = null
                activeVideoSaveKey = null
            }
        )
    }
}

@Composable
private fun GpsStateCard(
    emoji: String,
    title: String,
    message: String,
    buttonLabel: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onAction: () -> Unit,
    buttonTestTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = emoji, fontSize = 32.sp)
            Text(
                text = title,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = EmPalette.Deep,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                fontFamily = fontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = EmPalette.Muted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmPalette.Orange,
                    contentColor = EmPalette.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(buttonTestTag)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonLabel,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

@Composable
private fun NearbyDoctorProfileCard(
    doctor: NearbyDoctor,
    language: AppLanguage,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onDirections: () -> Unit,
    onBookAppointment: () -> Unit,
    onBookVideoConsult: () -> Unit
) {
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
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_doctor_consult_icon_1797933518463),
                        contentDescription = doctor.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = doctor.name,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = EmPalette.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = doctor.speciality,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = EmPalette.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "📍 ${doctor.address}",
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        color = EmPalette.Deep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (doctor.isGovernment) EmPalette.CardCream else EmPalette.Mint
                ) {
                    Text(
                        text = if (doctor.isGovernment) {
                            locText(language, "Govt", "ప్రభుత్వ", "सरकारी", "அரசு", "ಸರ್ಕಾರಿ")
                        } else {
                            "₹${doctor.estimatedFeeInr}"
                        },
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = EmPalette.Deep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Live GPS distance + optional hours + Directions tap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmPalette.MintBg
                    ) {
                        Text(
                            text = "📏 ${formatDistanceKm(doctor.distanceKm)}",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = EmPalette.Primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (doctor.openingHours.isNotBlank()) {
                        Text(
                            text = "🕐 ${doctor.openingHours}",
                            fontFamily = JakartaFont,
                            fontSize = 10.5.sp,
                            color = EmPalette.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (doctor.phone.isNotBlank()) {
                        Text(
                            text = "📞 ${doctor.phone}",
                            fontFamily = JakartaFont,
                            fontSize = 10.5.sp,
                            color = EmPalette.Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .minimumInteractiveHeightOrPad()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDirections)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Directions",
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = locText(language, "Map", "మ్యాప్", "मैप", "வரைபடம்", "ನಕ್ಷೆ"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = EmPalette.Deep
                    )
                }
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

private fun Modifier.minimumInteractiveHeightOrPad(): Modifier = this.heightIn(min = 48.dp)

@Composable
private fun DoctorBookingDialog(
    doctor: NearbyDoctor,
    consultationType: String,
    language: AppLanguage,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    currencySymbol: String = "₹",
    isApprovedPartner: Boolean = false,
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
    var selectedQuickDateIdx by remember { mutableIntStateOf(0) }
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

    val consultancyFee = doctor.estimatedFeeInr
    val platformFee = if (doctor.isGovernment || isApprovedPartner) 0 else PLATFORM_FEE_INR
    val taxAmount = if (doctor.isGovernment || isApprovedPartner) 0 else ((consultancyFee + platformFee) * GST_RATE).roundToInt()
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
                            text = doctor.name,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = EmPalette.Ink
                        )
                        Text(
                            text = "${doctor.speciality} • ${formatDistanceKm(doctor.distanceKm)}",
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            color = EmPalette.Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "📍 ${doctor.address}",
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            color = EmPalette.Muted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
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
                            label = if (isApprovedPartner) {
                                if (isVideo) pt(language, "Video Consultation Fee", "వీడియో కన్సల్టేషన్ ఫీజు", "वीडियो परामर्श शुल्क", "வீடியோ கட்டணம்", "ವೀಡಿಯೊ ಶುಲ್ಕ", "Tarifa video")
                                else pt(language, "Clinic Consultation Fee", "క్లినిక్ కన్సల్టేషన్ ఫీజు", "क्लिनिक परामर्श शुल्क", "நேரடி கட்டணம்", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ", "Tarifa clínica")
                            } else {
                                locText(language, "Consultancy Fee (est.)", "కన్సల్టెన్సీ ఫీజు (అంచనా)", "परामर्श शुल्क (अनुमानित)", "ஆலோசனைக் கட்டணம்", "ಸಮಾಲೋಚನೆ ಶುಲ್ಕ")
                            },
                            value = if (doctor.isGovernment) locText(language, "Free", "ఉచితం", "निःशुल्क", "இலவசம்", "ಉಚಿತ") else "$currencySymbol$consultancyFee",
                            fontFamily = fontFamily
                        )
                        if (!isApprovedPartner) {
                            SummaryRow(
                                label = locText(language, "Platform Fee", "ప్లాట్‌ఫారమ్ ఫీజు", "प्लेटफ़ॉर्म शुल्क", "தளக் கட்டணம்", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಶುಲ್ಕ"),
                                value = "$currencySymbol$platformFee",
                                fontFamily = fontFamily
                            )
                            SummaryRow(
                                label = locText(language, "Tax (GST 18%)", "పన్ను (GST 18%)", "टैक्स (GST 18%)", "வரி (GST 18%)", "ತೆರಿಗೆ (GST 18%)"),
                                value = "$currencySymbol$taxAmount",
                                fontFamily = fontFamily
                            )
                        }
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
                                text = "$currencySymbol$totalAmount",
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
                            en = "Pay Now • $currencySymbol$totalAmount",
                            te = "చెల్లించండి • $currencySymbol$totalAmount",
                            hi = "अभी भुगतान करें • $currencySymbol$totalAmount",
                            ta = "பணம் செலுத்து • $currencySymbol$totalAmount",
                            kn = "ಈಗ ಪಾವತಿಸಿ • $currencySymbol$totalAmount"
                        ),
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    )
                }

                VelaCareSupportCard(
                    language = language,
                    issueTopic = "Booking Checkout (${doctor.name})",
                    compact = true
                )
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
