package com.example.ui.partner

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.DOCTOR_REPORT_REASONS
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.formatPartnerAmount
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

sealed interface SelectedPartnerProfile {
    data class Doctor(val data: PartnerDoctor, val distanceKm: Double?) : SelectedPartnerProfile
    data class MedicalStore(val data: PartnerMedicalStore, val distanceKm: Double?) : SelectedPartnerProfile
    data class DiagnosticCenter(val data: PartnerDiagnosticCenter, val distanceKm: Double?) : SelectedPartnerProfile
}

@Composable
fun PartnerProfileDetailScreen(
    profile: SelectedPartnerProfile,
    lang: AppLanguage,
    onBack: () -> Unit,
    onBookDoctorAppointment: (PartnerDoctor) -> Unit,
    onBookDoctorVideo: (PartnerDoctor) -> Unit,
    onOrderFromStore: (PartnerMedicalStore) -> Unit,
    onBookDiagnosticTest: (PartnerDiagnosticCenter) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showReportDialog by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf(DOCTOR_REPORT_REASONS.first()) }
    var reportDetails by remember { mutableStateOf("") }
    var isReporting by remember { mutableStateOf(false) }

    val displayName = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.ownerName
        is SelectedPartnerProfile.MedicalStore -> profile.data.storeName.ifBlank { profile.data.ownerName }
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.centerName.ifBlank { profile.data.ownerName }
    }
    val photoUrl = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.profilePhotoUrl
        is SelectedPartnerProfile.MedicalStore -> profile.data.profilePhotoUrl
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.profilePhotoUrl
    }
    val city = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.city
        is SelectedPartnerProfile.MedicalStore -> profile.data.city
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.city
    }
    val address = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.address
        is SelectedPartnerProfile.MedicalStore -> profile.data.address
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.address
    }
    val countryCode = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.country
        is SelectedPartnerProfile.MedicalStore -> profile.data.country
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.country
    }
    val openingTime = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.openingTime
        is SelectedPartnerProfile.MedicalStore -> profile.data.openingTime
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.openingTime
    }
    val closingTime = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.closingTime
        is SelectedPartnerProfile.MedicalStore -> profile.data.closingTime
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.closingTime
    }
    val phone = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.data.mobile
        is SelectedPartnerProfile.MedicalStore -> profile.data.mobile
        is SelectedPartnerProfile.DiagnosticCenter -> profile.data.mobile
    }
    val distanceKm = when (profile) {
        is SelectedPartnerProfile.Doctor -> profile.distanceKm
        is SelectedPartnerProfile.MedicalStore -> profile.distanceKm
        is SelectedPartnerProfile.DiagnosticCenter -> profile.distanceKm
    }
    val headerTitle = when (profile) {
        is SelectedPartnerProfile.Doctor -> pt(lang, "Doctor Profile", "డాక్టర్ ప్రొఫైల్", "डॉक्टर प्रोफ़ाइल", "மருத்துவர் சுயவிவரம்", "ವೈದ್ಯರ ಪ್ರೊಫೈಲ್", "Perfil médico")
        is SelectedPartnerProfile.MedicalStore -> pt(lang, "Medical Store Profile", "మెడికల్ స్టోర్ వివరాలు", "मेडिकल स्टोर प्रोफ़ाइल", "மருந்தக விவரம்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ವಿವರ", "Perfil farmacia")
        is SelectedPartnerProfile.DiagnosticCenter -> pt(lang, "Diagnostic Center Profile", "డయాగ్నోస్టిక్ సెంటర్ వివరాలు", "डायग्नोस्टिक प्रोफ़ाइल", "ஆய்வக விவரம்", "ಡಯಾಗ್ನೋಸ್ಟಿಕ್ ವಿವರ", "Perfil laboratorio")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("partner_profile_detail_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top App Bar
            Surface(color = EmPalette.Deep, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = EmPalette.White,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("partner_profile_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = pt(lang, "Back", "వెనుకకు", "वापस", "பின்னால்", "ಹಿಂದೆ", "Atrás"),
                                tint = EmPalette.Deep,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = headerTitle,
                        style = partnerTextStyle(lang, 19.sp, FontWeight.Bold, EmPalette.White, 25.sp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PartnerAvatarCircle(
                            name = displayName,
                            photoUrl = photoUrl,
                            size = 86.dp,
                            containerColor = EmPalette.Deep,
                            contentColor = EmPalette.White,
                            borderColor = EmPalette.Orange
                        )
                        Text(
                            text = displayName,
                            style = partnerTextStyle(lang, 20.sp, FontWeight.Bold, EmPalette.Deep, 26.sp, textAlign = TextAlign.Center)
                        )
                        when (profile) {
                            is SelectedPartnerProfile.Doctor -> {
                                Text(
                                    text = listOf(profile.data.speciality, profile.data.qualification)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Orange, 19.sp, textAlign = TextAlign.Center)
                                )
                            }
                            is SelectedPartnerProfile.MedicalStore -> {
                                Text(
                                    text = "${pt(lang, "Owner", "యజమాని", "मालिक", "உரிமையாளர்", "ಮಾಲೀಕ", "Propietario")}: ${profile.data.ownerName}",
                                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Muted, 18.sp)
                                )
                            }
                            is SelectedPartnerProfile.DiagnosticCenter -> {
                                Text(
                                    text = "${profile.data.tests.size} ${pt(lang, "Diagnostic Tests Available", "డయాగ్నోస్టిక్ టెస్టులు అందుబాటులో", "जांच उपलब्ध", "பரிசோதனைகள்", "ಪರೀಕ್ಷೆಗಳು ಲಭ್ಯ", "Pruebas disponibles")}",
                                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.SemiBold, EmPalette.Orange, 18.sp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.MintBg,
                                border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = pt(lang, "VelaCare Verified", "VelaCare ధృవీకరించిన", "VelaCare सत्यापित", "சரிபார்க்கப்பட்டது", "ಪರಿಶೀಲಿತ", "Verificado"),
                                        style = partnerTextStyle(lang, 11.5.sp, FontWeight.Bold, EmPalette.Deep, 15.sp)
                                    )
                                }
                            }
                            if (distanceKm != null) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmPalette.MintBg,
                                    border = BorderStroke(1.dp, EmPalette.Border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = PartnerDistanceHelper.formatDistanceKm(distanceKm),
                                            style = partnerTextStyle(AppLanguage.EN, 11.5.sp, FontWeight.Bold, EmPalette.Deep, 15.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Type-specific Fees / Services Card
                when (profile) {
                    is SelectedPartnerProfile.Doctor -> {
                        val d = profile.data
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = pt(lang, "Consultation Fees", "కన్సల్టేషన్ ఫీజులు", "परामर्श शुल्क", "ஆலோசனைக் கட்டணம்", "ಸಮಾಲೋಚನೆ ಶುಲ್ಕ", "Tarifas de consulta"),
                                    style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep)
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = EmPalette.MintBg, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(pt(lang, "Clinic Visit", "క్లినిక్ విజిట్", "क्लिनिक", "நேரடி", "ಕ್ಲಿನಿಕ್", "Clínica"), style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted))
                                            Text(formatPartnerAmount(d.country, d.clinicFee), style = partnerTextStyle(AppLanguage.EN, 19.sp, FontWeight.Bold, EmPalette.Deep))
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(14.dp), color = EmPalette.MintBg, border = BorderStroke(1.dp, EmPalette.Border), modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(pt(lang, "Video Consult", "వీడియో కన్సల్ట్", "वीडियो", "வீடியோ", "ವೀಡಿಯೊ", "Video"), style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted))
                                            Text(formatPartnerAmount(d.country, d.videoFee), style = partnerTextStyle(AppLanguage.EN, 19.sp, FontWeight.Bold, EmPalette.Orange))
                                        }
                                    }
                                }
                                if (d.availableDays.isNotBlank()) {
                                    DetailInfoRow(
                                        label = pt(lang, "Available Days", "అందుబాటులో ఉన్న రోజులు", "उपलब्ध दिन", "கிடைக்கும் நாட்கள்", "ಲಭ್ಯವಿರುವ ದಿನಗಳು", "Días"),
                                        value = d.availableDays,
                                        lang = lang
                                    )
                                }
                                if (d.timeSlots.isNotBlank()) {
                                    DetailInfoRow(
                                        label = pt(lang, "Time Slots", "టైమ్ స్లాట్లు", "समय स्लॉट", "நேரங்கள்", "ಸಮಯ ಸ್ಲಾಟ್‌ಗಳು", "Horarios"),
                                        value = d.timeSlots,
                                        lang = lang
                                    )
                                }
                                if (d.homeService) {
                                    DetailInfoRow(
                                        label = pt(lang, "Home Visit", "హోమ్ విజిట్", "होम विज़िट", "வீட்டு வருகை", "ಮನೆ ಭೇಟಿ", "Visita domicilio"),
                                        value = pt(lang, "Available", "అందుబాటులో ఉంది", "उपलब्ध", "உள்ளது", "ಲಭ್ಯವಿದೆ", "Disponible"),
                                        lang = lang
                                    )
                                }
                                if (d.registrationNumber.isNotBlank()) {
                                    DetailInfoRow(
                                        label = pt(lang, "Registration No.", "రిజిస్ట్రేషన్ నం.", "पंजीकरण सं.", "பதிவு எண்", "ನೋಂದಣಿ ಸಂ.", "N.º registro"),
                                        value = d.registrationNumber,
                                        lang = AppLanguage.EN
                                    )
                                }
                            }
                        }
                    }

                    is SelectedPartnerProfile.MedicalStore -> {
                        val s = profile.data
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = pt(lang, "Delivery & Order Details", "డెలివరీ & ఆర్డర్ వివరాలు", "डिलीवरी विवरण", "டெலிவரி விவரம்", "ಡೆಲಿವರಿ ವಿವರಗಳು", "Detalles de envío"),
                                    style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep)
                                )
                                DetailInfoRow(
                                    label = pt(lang, "Home Delivery", "హోమ్ డెలివరీ", "होम डिलीवरी", "வீட்டு டெலிவரி", "ಮನೆ ಡೆಲಿವರಿ", "Entrega domicilio"),
                                    value = if (s.homeService) pt(lang, "Available", "అందుబాటులో ఉంది", "उपलब्ध", "உள்ளது", "ಲಭ್ಯವಿದೆ", "Disponible")
                                    else pt(lang, "Store Pickup Only", "స్టోర్ పికప్ మాత్రమే", "केवल पिकअप", "கடையில் மட்டும்", "ಪಿಕಪ್ ಮಾತ್ರ", "Solo retiro"),
                                    lang = lang
                                )
                                DetailInfoRow(
                                    label = pt(lang, "Delivery Charge", "డెలివరీ ఛార్జ్", "डिलीवरी शुल्क", "டெலிவரி கட்டணம்", "ಡೆಲಿವರಿ ಶುಲ್ಕ", "Cargo de envío"),
                                    value = formatPartnerAmount(s.country, s.deliveryCharge),
                                    lang = AppLanguage.EN
                                )
                                DetailInfoRow(
                                    label = pt(lang, "Minimum Order", "కనీస ఆర్డర్", "न्यूनतम ऑर्डर", "குறைந்தபட்சம்", "ಕನಿಷ್ಠ ಆರ್ಡರ್", "Pedido mínimo"),
                                    value = formatPartnerAmount(s.country, s.minOrderAmount),
                                    lang = AppLanguage.EN
                                )
                                DetailInfoRow(
                                    label = pt(lang, "Prescription Upload", "ప్రిస్క్రిప్షన్ అప్‌లోడ్", "पर्चा अपलोड", "மருந்துச் சீட்டு", "ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್", "Receta médica"),
                                    value = if (s.acceptsPrescription) pt(lang, "Accepted", "ఆమోదించబడుతుంది", "स्वीकार्य", "ஏற்கப்படும்", "ಸ್ವೀಕರಿಸಲಾಗುತ್ತದೆ", "Aceptada")
                                    else pt(lang, "Not Required", "అవసరం లేదు", "आवश्यक नहीं", "தேவையில்லை", "ಅಗತ್ಯವಿಲ್ಲ", "No requerida"),
                                    lang = lang
                                )
                                if (s.drugLicenseNumber.isNotBlank()) {
                                    DetailInfoRow(
                                        label = pt(lang, "Drug License No.", "డ్రగ్ లైసెన్స్ నం.", "ड्रग लाइसेंस सं.", "மருந்து உரிமம்", "ಡ್ರಗ್ ಲೈಸೆನ್ಸ್", "Licencia"),
                                        value = s.drugLicenseNumber,
                                        lang = AppLanguage.EN
                                    )
                                }
                            }
                        }
                    }

                    is SelectedPartnerProfile.DiagnosticCenter -> {
                        val c = profile.data
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = pt(lang, "Tests & Prices", "టెస్టులు & ధరలు", "टेस्ट और दरें", "பரிசோதனை & கட்டணம்", "ಪರೀಕ್ಷೆಗಳು & ದರಗಳು", "Pruebas y precios"),
                                    style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep)
                                )
                                DetailInfoRow(
                                    label = pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "होम सैंपल संग्रह", "வீட்டு மாதிரி சேகரிப்பு", "ಮನೆ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ", "Toma a domicilio"),
                                    value = if (c.homeService) formatPartnerAmount(c.country, c.collectionCharge)
                                    else pt(lang, "Center Visit Only", "సెంటర్ విజిట్ మాత్రమే", "केवल सेंटर विज़िट", "மையத்தில் மட்டும்", "ಕೇಂದ್ರ ಭೇಟಿ ಮಾತ್ರ", "Solo en centro"),
                                    lang = lang
                                )
                                HorizontalDivider(color = EmPalette.Border)
                                c.tests.forEachIndexed { idx, test ->
                                    if (idx > 0) HorizontalDivider(color = EmPalette.Border.copy(alpha = 0.6f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = test.name,
                                            style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep, 19.sp),
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        Text(
                                            text = formatPartnerAmount(c.country, test.price),
                                            style = partnerTextStyle(AppLanguage.EN, 14.5.sp, FontWeight.Bold, EmPalette.Orange)
                                        )
                                    }
                                }
                                if (c.labRegistrationNumber.isNotBlank()) {
                                    HorizontalDivider(color = EmPalette.Border)
                                    DetailInfoRow(
                                        label = pt(lang, "Lab Registration No.", "ల్యాబ్ రిజిస్ట్రేషన్ నం.", "लैब पंजीकरण सं.", "ஆய்வக பதிவு எண்", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂ.", "N.º registro"),
                                        value = c.labRegistrationNumber,
                                        lang = AppLanguage.EN
                                    )
                                }
                            }
                        }
                    }
                }

                // Location, Timings & Contact Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = pt(lang, "Location & Timings", "లొకేషన్ & సమయాలు", "स्थान और समय", "இடம் & நேரம்", "ಸ್ಥಳ & ಸಮಯ", "Ubicación y horario"),
                            style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep)
                        )
                        DetailInfoRow(
                            label = pt(lang, "Address", "చిరునామా", "पता", "முகவரி", "ವಿಳಾಸ", "Dirección"),
                            value = listOf(address, city, CountryMode.fromCode(countryCode).labelPrimary)
                                .filter { it.isNotBlank() }
                                .joinToString(", "),
                            lang = lang
                        )
                        DetailInfoRow(
                            label = pt(lang, "Timings", "సమయాలు", "समय", "நேரம்", "ಸಮಯ", "Horario"),
                            value = "$openingTime - $closingTime",
                            lang = AppLanguage.EN
                        )
                        if (phone.isNotBlank()) {
                            DetailInfoRow(
                                label = pt(lang, "Phone", "ఫోన్", "फ़ोन", "தொலைபேசி", "ಫೋನ್", "Teléfono"),
                                value = phone,
                                lang = AppLanguage.EN
                            )
                        }
                    }
                }

                if (profile is SelectedPartnerProfile.Doctor) {
                    OutlinedButton(
                        onClick = { showReportDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_report_doctor_button")
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = pt(lang, "Report Doctor", "డాక్టర్‌ను రిపోర్ట్ చేయండి", "डॉक्टर की रिपोर्ट करें", "மருத்துவரைப் புகாரளி", "ವೈದ್ಯರನ್ನು ವರದಿ ಮಾಡಿ", "Reportar médico"),
                            style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sticky Bottom Booking Action Bar
            Surface(
                color = EmPalette.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (profile) {
                        is SelectedPartnerProfile.Doctor -> {
                            Button(
                                onClick = { onBookDoctorAppointment(profile.data) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_book_appointment")
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Book Appointment", "అపాయింట్‌మెంట్", "अपॉइंटमेंट", "முன்பதிவு", "ಬುಕ್ ಮಾಡಿ", "Reservar cita"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.White), maxLines = 1)
                            }
                            Button(
                                onClick = { onBookDoctorVideo(profile.data) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_video_consult")
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Video Consult", "వీడియో కాల్", "वीडियो", "வீடியோ", "ವೀಡಿಯೊ", "Video"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.White), maxLines = 1)
                            }
                        }

                        is SelectedPartnerProfile.MedicalStore -> {
                            Button(
                                onClick = { onOrderFromStore(profile.data) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_order_medicines")
                            ) {
                                Icon(Icons.Rounded.Message, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Order Medicines", "మందులు ఆర్డర్", "ऑर्डर करें", "ஆர்டர்", "ಆರ್ಡರ್", "Pedir"), style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.White), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { dialApprovedPartner(context, profile.data.mobile) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_call_store")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Call Store", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep), maxLines = 1)
                            }
                        }

                        is SelectedPartnerProfile.DiagnosticCenter -> {
                            Button(
                                onClick = { onBookDiagnosticTest(profile.data) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_book_test")
                            ) {
                                Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Book Test", "టెస్ట్ బుక్", "टेस्ट बुक करें", "பரிசோதனை", "ಪರೀಕ್ಷೆ ಬುಕ್", "Reservar"), style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.White), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { dialApprovedPartner(context, profile.data.mobile) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_call_center")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(pt(lang, "Call Center", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog && profile is SelectedPartnerProfile.Doctor) {
        val doc = profile.data
        AlertDialog(
            onDismissRequest = { if (!isReporting) showReportDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = pt(lang, "Report Doctor", "డాక్టర్‌ను రిపోర్ట్ చేయండి", "डॉक्टर की रिपोर्ट करें", "மருத்துவரைப் புகாரளி", "ವೈದ್ಯರನ್ನು ವರದಿ ಮಾಡಿ", "Reportar médico"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DOCTOR_REPORT_REASONS.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { selectedReason = reason },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                colors = RadioButtonDefaults.colors(selectedColor = EmPalette.Orange)
                            )
                            Text(reason, style = partnerTextStyle(lang, 13.sp, FontWeight.Medium, EmPalette.Deep))
                        }
                    }
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it.take(400) },
                        label = { Text(pt(lang, "Additional details (optional)", "అదనపు వివరాలు", "अतिरिक्त विवरण", "கூடுதல் விவரம்", "ಹೆಚ್ಚುವರಿ ವಿವರ", "Detalles")) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isReporting = true
                        scope.launch {
                            val res = PartnerRepository(context).submitDoctorReport(doc, selectedReason, reportDetails)
                            isReporting = false
                            res.onSuccess {
                                showReportDialog = false
                                reportDetails = ""
                                Toast.makeText(
                                    context,
                                    pt(lang, "Report submitted for Admin review.", "రిపోర్ట్ అడ్మిన్ సమీక్షకు పంపబడింది.", "रिपोर्ट भेजी गई।", "புகார் அனுப்பப்பட்டது.", "ವರದಿ ಸಲ್ಲಿಸಲಾಗಿದೆ.", "Reporte enviado."),
                                    Toast.LENGTH_LONG
                                ).show()
                            }.onFailure { err ->
                                Toast.makeText(context, err.localizedMessage ?: "Failed.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isReporting,
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    if (isReporting) CircularProgressIndicator(color = EmPalette.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Text(pt(lang, "Submit Report", "పంపండి", "जमा करें", "சமர்ப்பி", "ಸಲ್ಲಿಸಿ", "Enviar"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }, enabled = !isReporting, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(pt(lang, "Cancel", "రద్దు", "रद्द", "ரத்து", "ರದ್ದು", "Cancelar"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep))
                }
            }
        )
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, lang: AppLanguage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Muted, 17.sp),
            modifier = Modifier.weight(0.42f).padding(end = 8.dp)
        )
        Text(
            text = value,
            style = partnerTextStyle(lang, 13.sp, FontWeight.SemiBold, EmPalette.Deep, 18.sp, textAlign = TextAlign.End),
            modifier = Modifier.weight(0.58f)
        )
    }
}
