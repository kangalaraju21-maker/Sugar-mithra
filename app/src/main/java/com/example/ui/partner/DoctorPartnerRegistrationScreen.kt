package com.example.ui.partner

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.firebase.DocumentPrepareResult
import com.example.firebase.DuplicatePartnerFieldException
import com.example.firebase.PartnerPhotoHelper
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerSecurityHelper
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

/**
 * Doctor Partner Registration screen aligned 1:1 with VelaCare's locked app-wide
 * theme (EmPalette), crystal-clear typography (partnerTextStyle matching Type.kt),
 * and pure single-language copy across all 6 app languages (EN, TE, HI, TA, KN, ES).
 */
@Composable
fun DoctorPartnerRegistrationScreen(
    lang: AppLanguage,
    defaultCountry: CountryMode,
    repository: PartnerRepository,
    onBack: () -> Unit,
    onSubmitted: (PartnerSubmissionResult) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val qualificationOptions = remember(lang) { doctorQualificationOptions(lang) }
    val specializationOptions = remember(lang) { doctorSpecializationOptions(lang) }
    val experienceOptions = remember(lang) { doctorExperienceOptions(lang) }
    val councilOptions = remember(lang) { doctorCouncilOptions(lang) }
    val daysOptions = remember(lang) { partnerDaysOptions(lang, includeWeekendsOnly = true, include247 = false) }

    // ALL fields open EMPTY with localized placeholders only (no demo values pre-filled).
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var yearsOfExperience by remember { mutableStateOf("") }

    var stateMedicalCouncil by remember { mutableStateOf("") }
    var registrationNo by remember { mutableStateOf("") }
    var country by remember { mutableStateOf(defaultCountry) }
    var city by remember { mutableStateOf("") }
    var clinicAddress by remember { mutableStateOf("") }
    var clinicDays by remember { mutableStateOf("") }
    var clinicTimeRange by remember { mutableStateOf("") }
    var consultationFee by remember { mutableStateOf("") }
    var followUpFee by remember { mutableStateOf("") }

    var localPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoError by remember { mutableStateOf<String?>(null) }

    var localLicenseDocUri by remember { mutableStateOf<Uri?>(null) }
    var licenseDocName by remember { mutableStateOf<String?>(null) }
    var licenseDocMimeType by remember { mutableStateOf("image/jpeg") }
    var licenseDocError by remember { mutableStateOf<String?>(null) }

    var termsAccepted by remember { mutableStateOf(false) }
    var mobileVerified by remember { mutableStateOf(false) }
    var emailVerified by remember { mutableStateOf(false) }

    var showHelpDialog by remember { mutableStateOf(false) }
    var showVerifyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currencySymbol = partnerCurrencySymbol(country.code)

    fun parseTimings(raw: String): Pair<String, String> {
        val cleaned = raw.trim()
        val parts = cleaned.split("-", "–", "to").map { it.trim() }.filter { it.isNotEmpty() }
        return if (parts.size >= 2) {
            parts[0].take(20) to parts[1].take(20)
        } else {
            cleaned.take(20) to cleaned.take(20)
        }
    }

    fun executeFirestoreSave() {
        val cFee = consultationFee.trim().toDoubleOrNull() ?: 0.0
        val fFee = followUpFee.trim().toDoubleOrNull() ?: 0.0
        val (openTime, closeTime) = parseTimings(clinicTimeRange)
        val combinedQualification = if (yearsOfExperience.isNotBlank()) {
            "$qualification ($yearsOfExperience)"
        } else qualification
        val combinedDays = clinicDays.ifBlank { "Mon - Sat" }
        val combinedSlots = clinicTimeRange.trim()

        isSubmitting = true
        errorMsg = null
        scope.launch {
            val result = repository.registerDoctor(
                ownerName = fullName.trim(),
                mobile = mobile.trim(),
                email = email.trim(),
                country = country,
                city = city.trim(),
                address = clinicAddress.trim(),
                openingTime = openTime,
                closingTime = closeTime,
                homeService = false,
                termsAccepted = termsAccepted,
                speciality = specialization.ifBlank { "General Physician" },
                qualification = combinedQualification,
                registrationNumber = registrationNo.trim(),
                clinicFee = cFee,
                videoFee = fFee,
                availableDays = combinedDays,
                timeSlots = combinedSlots,
                localPhotoUri = localPhotoUri,
                localLicenseDocUri = localLicenseDocUri,
                licenseDocMimeType = licenseDocMimeType,
                mobileVerified = mobileVerified,
                emailVerified = emailVerified
            )
            isSubmitting = false
            result.onSuccess { submission ->
                onSubmitted(submission)
            }.onFailure { err ->
                errorMsg = if (err is DuplicatePartnerFieldException) {
                    when (err.fieldKey) {
                        "license" -> pt(
                            lang,
                            "A doctor is already registered with this license number.",
                            "ఈ లైసెన్స్ నంబర్‌తో డాక్టర్ ఇప్పటికే నమోదు అయ్యారు.",
                            "इस लाइसेंस नंबर से एक डॉक्टर पहले ही पंजीकृत हैं।",
                            "இந்த உரிம எண்ணுடன் மருத்துவர் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளார்.",
                            "ಈ ಪರವಾನಗಿ ಸಂಖ್ಯೆಯೊಂದಿಗೆ ವೈದ್ಯರು ಈಗಾಗಲೇ ನೋಂದಾಯಿತರಾಗಿದ್ದಾರೆ.",
                            "Ya existe un médico registrado con este número de licencia."
                        )
                        "mobile" -> pt(
                            lang,
                            "A partner is already registered with this mobile number.",
                            "ఈ మొబైల్ నంబర్‌తో పార్ట్‌నర్ ఇప్పటికే నమోదు అయ్యారు.",
                            "इस मोबाइल नंबर से एक पार्टनर पहले ही पंजीकृत हैं।",
                            "இந்த மொபைல் எண்ணுடன் கூட்டாளர் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளார்.",
                            "ಈ ಮೊಬೈಲ್ ಸಂಖ್ಯೆಯೊಂದಿಗೆ ಪಾಲುದಾರರು ಈಗಾಗಲೇ ನೋಂದಾಯಿತರಾಗಿದ್ದಾರೆ.",
                            "Ya existe un socio registrado con este número móvil."
                        )
                        else -> pt(
                            lang,
                            "A partner is already registered with this email address.",
                            "ఈ ఇమెయిల్ చిరునామాతో పార్ట్‌నర్ ఇప్పటికే నమోదు అయ్యారు.",
                            "इस ईमेल पते से एक पार्टनर पहले ही पंजीकृत हैं।",
                            "இந்த மின்னஞ்சல் முகவரியுடன் கூட்டாளர் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளார்.",
                            "ಈ ಇಮೇಲ್ ವಿಳಾಸದೊಂದಿಗೆ ಪಾಲುದಾರರು ಈಗಾಗಲೇ ನೋಂದಾಯಿತರಾಗಿದ್ದಾರೆ.",
                            "Ya existe un socio registrado con este correo electrónico."
                        )
                    }
                } else {
                    err.message ?: pt(
                        lang,
                        "Submission failed. Please try again.",
                        "సబ్మిట్ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి.",
                        "सबमिट विफल रहा। कृपया पुनः प्रयास करें।",
                        "சமர்ப்பிப்பு தோல்வியடைந்தது. மீண்டும் முயற்சிக்கவும்.",
                        "ಸಲ್ಲಿಕೆ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
                        "El envío falló. Inténtalo de nuevo."
                    )
                }
            }
        }
    }

    fun onSubmitClick() {
        if (isSubmitting) return
        errorMsg = null

        when {
            fullName.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter your full name.", "దయచేసి మీ పూర్తి పేరు నమోదు చేయండి.", "कृपया अपना पूरा नाम दर्ज करें।", "உங்கள் முழுப் பெயரை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪೂರ್ಣ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa tu nombre completo.")
                return
            }
            mobile.trim().length < 6 -> {
                errorMsg = pt(lang, "Please enter a valid mobile number.", "దయచేసి సరైన మొబైల్ నంబర్ నమోదు చేయండి.", "कृपया मान्य मोबाइल नंबर दर्ज करें।", "சரியான மொபைல் எண்ணை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆಯನ್ನು ನಮೂದಿಸಿ.", "Ingresa un número móvil válido.")
                return
            }
            !email.trim().contains("@") || email.trim().length < 5 -> {
                errorMsg = pt(lang, "Please enter a valid email address.", "దయచేసి సరైన ఇమెయిల్ చిరునామా నమోదు చేయండి.", "कृपया मान्य ईमेल पता दर्ज करें।", "சரியான மின்னஞ்சல் முகவரியை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ಸರಿಯಾದ ಇಮೇಲ್ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.", "Ingresa un correo electrónico válido.")
                return
            }
            qualification.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select your qualification.", "దయచేసి మీ అర్హతను ఎంచుకోండి.", "कृपया अपनी योग्यता चुनें।", "உங்கள் தகுதியைத் தேர்ந்தெடுக்கவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಅರ್ಹತೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona tu titulación.")
                return
            }
            stateMedicalCouncil.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select your State Medical Council.", "దయచేసి మీ రాష్ట్ర మెడికల్ కౌన్సిల్ ఎంచుకోండి.", "कृपया अपनी राज्य मेडिकल काउंसिल चुनें।", "உங்கள் மாநில மருத்துவக் கவுன்சிலைத் தேர்ந்தெடுக்கவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ರಾಜ್ಯ ವೈದ್ಯಕೀಯ ಮಂಡಳಿಯನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona tu consejo médico.")
                return
            }
            registrationNo.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter your registration / license number.", "దయచేసి మీ రిజిస్ట్రేషన్ / లైసెన్స్ నంబర్ నమోదు చేయండి.", "कृपया अपना पंजीकरण / लाइसेंस नंबर दर्ज करें।", "உங்கள் பதிவு / உரிம எண்ணை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ನೋಂದಣಿ / ಪರವಾನಗಿ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa tu número de licencia.")
                return
            }
            city.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter your city.", "దయచేసి మీ నగరం పేరు నమోదు చేయండి.", "कृपया अपना शहर दर्ज करें।", "உங்கள் நகரத்தை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ನಗರವನ್ನು ನಮೂದಿಸಿ.", "Ingresa tu ciudad.")
                return
            }
            clinicAddress.trim().length < 4 -> {
                errorMsg = pt(lang, "Please enter your full clinic address.", "దయచేసి పూర్తి క్లినిక్ చిరునామా నమోదు చేయండి.", "कृपया पूरा क्लिनिक पता दर्ज करें।", "முழு மருத்துவமனை முகவரியை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ಪೂರ್ಣ ಕ್ಲಿನಿಕ್ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.", "Ingresa la dirección completa de la clínica.")
                return
            }
            clinicDays.trim().isEmpty() || clinicTimeRange.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select clinic days and timings.", "దయచేసి క్లినిక్ రోజులు మరియు సమయాలు నమోదు చేయండి.", "कृपया क्लिनिक के दिन और समय चुनें।", "மருத்துவமனை நாட்கள் மற்றும் நேரங்களைத் தேர்ந்தெடுக்கவும்.", "ದಯವಿಟ್ಟು ಕ್ಲಿನಿಕ್ ದಿನಗಳು ಮತ್ತು ಸಮಯಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona los días y horarios de atención.")
                return
            }
            consultationFee.trim().toDoubleOrNull() == null || consultationFee.trim().toDouble() < 0 -> {
                errorMsg = pt(lang, "Please enter a valid consultation fee.", "దయచేసి సరైన కన్సల్టేషన్ ఫీజు నమోదు చేయండి.", "कृपया मान्य परामर्श शुल्क दर्ज करें।", "சரியான ஆலோசனைக் கட்டணத்தை உள்ளிடவும்.", "ದಯವಿಟ್ಟು ಸರಿಯಾದ ಸಮಾಲೋಚನೆ ಶುಲ್ಕವನ್ನು ನಮೂದಿಸಿ.", "Ingresa una tarifa de consulta válida.")
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = pt(lang, "Please upload your medical license / degree certificate.", "దయచేసి మీ మెడికల్ లైసెన్స్ / డిగ్రీ సర్టిఫికేట్ అప్‌లోడ్ చేయండి.", "कृपया अपना मेडिकल लाइसेंस / डिग्री प्रमाणपत्र अपलोड करें।", "உங்கள் மருத்துவ உரிமம் / பட்டச் சான்றிதழைப் பதிவேற்றவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ವೈದ್ಯಕೀಯ ಪರವಾನಗಿ / ಪದವಿ ಪ್ರಮಾಣಪತ್ರವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.", "Sube tu licencia médica o certificado.")
                return
            }
            !termsAccepted -> {
                errorMsg = pt(lang, "Please agree to the partner terms.", "దయచేసి పార్ట్‌నర్ నిబంధనలను అంగీకరించండి.", "कृपया पार्टनर शर्तों से सहमत हों।", "கூட்டாளர் விதிமுறைகளை ஏற்கவும்.", "ದಯವಿಟ್ಟು ಪಾಲುದಾರ ನಿಯಮಗಳಿಗೆ ಒಪ್ಪಿರಿ.", "Acepta los términos para socios.")
                return
            }
        }

        mobileVerified = mobileVerified || PartnerSecurityHelper.isPhoneCurrentlyVerified(mobile)
        emailVerified = emailVerified || PartnerSecurityHelper.isEmailCurrentlyVerified(email)

        if (!mobileVerified || !emailVerified) {
            showVerifyDialog = true
            return
        }

        executeFirestoreSave()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .navigationBarsPadding()
            .testTag("doctor_partner_registration_screen")
    ) {
        // 1. Unified app-quality top bar
        PartnerRegistrationTopBar(
            lang = lang,
            onBack = onBack,
            onHelp = { showHelpDialog = true }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 2. Heading row matching PartnerJoinLanding crystal-clear typography
            PartnerRegistrationHeadingRow(lang = lang)

            // 3. White Selected Partner Type Card
            DoctorSelectedTypeCard(lang = lang)

            // 4. Step Indicator Row
            PartnerRegistrationStepper(lang = lang)

            // 5. White Card: "Personal & Professional Details"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.Person,
                        title = pt(
                            lang,
                            "Personal & Professional Details",
                            "వ్యక్తిగత & వృత్తిపరమైన వివరాలు",
                            "व्यक्तिगत और व्यावसायिक विवरण",
                            "தனிப்பட்ட மற்றும் தொழில் விவரங்கள்",
                            "ವೈಯಕ್ತಿಕ ಮತ್ತು ವೃತ್ತಿಪರ ವಿವರಗಳು",
                            "Datos personales y profesionales"
                        ),
                        lang = lang,
                        badgeText = pt(lang, "Step 1 of 1", "దశ 1 / 1", "चरण 1 / 1", "படி 1 / 1", "ಹಂತ 1 / 1", "Paso 1 de 1")
                    )

                    PartnerProfilePhotoCard(
                        localPhotoUri = localPhotoUri,
                        existingPhotoUrl = "",
                        photoError = photoError,
                        lang = lang,
                        onLocalPhotoSelected = { localPhotoUri = it },
                        onClearExistingPhoto = {},
                        onPhotoError = { photoError = it }
                    )

                    // Row 1: Full Name* | Mobile Number*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactFormTextField(
                            label = pt(lang, "Full Name", "పూర్తి పేరు", "पूरा नाम", "முழுப் பெயர்", "ಪೂರ್ಣ ಹೆಸರು", "Nombre completo"),
                            required = true,
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = pt(lang, "Enter full name", "పూర్తి పేరు నమోదు", "पूरा नाम लिखें", "பெயரை உள்ளிடவும்", "ಹೆಸರು ನಮೂದಿಸಿ", "Ingresa nombre"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_full_name_input"
                        )
                        CompactFormTextField(
                            label = pt(lang, "Mobile Number", "మొబైల్ నంబర్", "मोबाइल नंबर", "மொபைல் எண்", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ", "Número móvil"),
                            required = true,
                            value = mobile,
                            onValueChange = {
                                mobile = it
                                mobileVerified = PartnerSecurityHelper.isPhoneCurrentlyVerified(it)
                            },
                            placeholder = pt(lang, "+${country.dialCode} Mobile", "+${country.dialCode} నంబర్", "+${country.dialCode} नंबर", "+${country.dialCode} எண்", "+${country.dialCode} ಸಂಖ್ಯೆ", "+${country.dialCode} Móvil"),
                            lang = lang,
                            keyboardType = KeyboardType.Phone,
                            trailingIcon = Icons.Outlined.Phone,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_mobile_input"
                        )
                    }

                    // Row 2: Email Address* | Qualification*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactFormTextField(
                            label = pt(lang, "Email Address", "ఇమెయిల్ చిరునామా", "ईमेल पता", "மின்னஞ்சல் முகவரி", "ಇಮೇಲ್ ವಿಳಾಸ", "Correo electrónico"),
                            required = true,
                            value = email,
                            onValueChange = {
                                email = it
                                emailVerified = PartnerSecurityHelper.isEmailCurrentlyVerified(it)
                            },
                            placeholder = "name@email.com",
                            lang = lang,
                            keyboardType = KeyboardType.Email,
                            trailingIcon = Icons.Outlined.Email,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_email_input"
                        )
                        CompactDropdownField(
                            label = pt(lang, "Qualification", "అర్హత", "योग्यता", "தகுதி", "ಅರ್ಹತೆ", "Titulación"),
                            required = true,
                            selectedValue = qualification,
                            placeholder = pt(lang, "Select", "ఎంచుకోండి", "चुनें", "தேர்வு", "ಆಯ್ಕೆ", "Elegir"),
                            options = qualificationOptions,
                            lang = lang,
                            onSelect = { qualification = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_qualification_dropdown"
                        )
                    }

                    // Row 3: Specialization | Years of Experience
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactDropdownField(
                            label = pt(lang, "Specialization", "ప్రత్యేకత", "विशेषज्ञता", "சிறப்புத் துறை", "ವಿಶೇಷತೆ", "Especialidad"),
                            required = false,
                            selectedValue = specialization,
                            placeholder = pt(lang, "Select", "ఎంచుకోండి", "चुनें", "தேர்வு", "ಆಯ್ಕೆ", "Elegir"),
                            options = specializationOptions,
                            lang = lang,
                            onSelect = { specialization = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_specialization_dropdown"
                        )
                        CompactDropdownField(
                            label = pt(lang, "Experience", "అనుభవం", "अनुभव", "அனுபவம்", "ಅನುಭವ", "Experiencia"),
                            required = false,
                            selectedValue = yearsOfExperience,
                            placeholder = pt(lang, "Select", "ఎంచుకోండి", "चुनें", "தேர்வு", "ಆಯ್ಕೆ", "Elegir"),
                            options = experienceOptions,
                            lang = lang,
                            onSelect = { yearsOfExperience = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_experience_dropdown"
                        )
                    }
                }
            }

            // 6. White Card: "Clinic & License Information"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.Shield,
                        title = pt(
                            lang,
                            "Clinic & License Information",
                            "క్లినిక్ & లైసెన్స్ వివరాలు",
                            "क्लिनिक और लाइसेंस विवरण",
                            "மருத்துவமனை & உரிம விவரங்கள்",
                            "ಕ್ಲಿನಿಕ್ ಮತ್ತು ಪರವಾನಗಿ ವಿವರಗಳು",
                            "Clínica y licencia"
                        ),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    // Row 1: State Medical Council* | Registration / License No.*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactDropdownField(
                            label = pt(lang, "Medical Council", "మెడికల్ కౌన్సిల్", "मेडिकल काउंसिल", "மருத்துவக் கவுன்சில்", "ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo médico"),
                            required = true,
                            selectedValue = stateMedicalCouncil,
                            placeholder = pt(lang, "Select council", "కౌన్సిల్ ఎంచుకోండి", "काउंसिल चुनें", "தேர்வு செய்க", "ಮಂಡಳಿ ಆಯ್ಕೆ", "Elegir consejo"),
                            options = councilOptions,
                            lang = lang,
                            onSelect = { stateMedicalCouncil = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_council_dropdown"
                        )
                        CompactFormTextField(
                            label = pt(lang, "License No.", "లైసెన్స్ నం.", "लाइसेंस नं.", "உரிம எண்", "ಪರವಾನಗಿ ಸಂ.", "N.º licencia"),
                            required = true,
                            value = registrationNo,
                            onValueChange = { registrationNo = it },
                            placeholder = pt(lang, "License number", "లైసెన్స్ నంబర్", "लाइसेंस नंबर", "உரிம எண்", "ಪರವಾನಗಿ ಸಂಖ್ಯೆ", "Número licencia"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_license_input"
                        )
                    }

                    // Row 2: Country* | City*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactCountryDropdownField(
                            selectedCountry = country,
                            lang = lang,
                            onSelectCountry = { country = it },
                            modifier = Modifier.weight(1f)
                        )
                        CompactFormTextField(
                            label = pt(lang, "City", "నగరం", "शहर", "நகரம்", "ನಗರ", "Ciudad"),
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = pt(lang, "Enter city", "నగరం పేరు", "शहर का नाम", "நகரம் உள்ளிடவும்", "ನಗರದ ಹೆಸರು", "Ingresa ciudad"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_city_input"
                        )
                    }

                    // Row 3: Clinic Address*
                    CompactFormTextField(
                        label = pt(lang, "Clinic Address", "క్లినిక్ చిరునామా", "क्लिनिक का पता", "மருத்துவமனை முகவரி", "ಕ್ಲಿನಿಕ್ ವಿಳಾಸ", "Dirección de clínica"),
                        required = true,
                        value = clinicAddress,
                        onValueChange = { clinicAddress = it },
                        placeholder = pt(
                            lang,
                            "Enter clinic street, area & postal code",
                            "వీధి, ప్రాంతం & పోస్టల్ కోడ్ నమోదు చేయండి",
                            "गली, क्षेत्र और पिन कोड दर्ज करें",
                            "தெரு, பகுதி மற்றும் அஞ்சல் குறியீடு",
                            "ರಸ್ತೆ, ಪ್ರದೇಶ ಮತ್ತು ಪಿನ್ ಕೋಡ್ ನಮೂದಿಸಿ",
                            "Calle, zona y código postal"
                        ),
                        lang = lang,
                        singleLine = false,
                        minHeightDp = 64,
                        trailingIcon = Icons.Outlined.LocationOn,
                        testTag = "doctor_address_input"
                    )

                    // Row 4: Clinic Timings*
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        RequiredLabelText(
                            label = pt(lang, "Clinic Timings", "క్లినిక్ సమయాలు", "क्लिनिक का समय", "மருத்துவமனை நேரம்", "ಕ್ಲಿನಿಕ್ ಸಮಯ", "Horario de clínica"),
                            required = true,
                            lang = lang
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactInlineDropdownBox(
                                selectedValue = clinicDays,
                                placeholder = pt(lang, "Days", "రోజులు", "दिन", "நாட்கள்", "ದಿನಗಳು", "Días"),
                                options = daysOptions,
                                leadingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                onSelect = { clinicDays = it },
                                modifier = Modifier.weight(0.45f),
                                testTag = "doctor_days_dropdown"
                            )
                            CompactInlineTextBox(
                                value = clinicTimeRange,
                                onValueChange = { clinicTimeRange = it },
                                placeholder = "10:00 AM - 8:00 PM",
                                leadingIcon = Icons.Outlined.Schedule,
                                trailingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                modifier = Modifier.weight(0.55f),
                                testTag = "doctor_timings_input"
                            )
                        }
                    }

                    // Row 5: Consultation Fee* | Follow-up Fee
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactFormTextField(
                            label = pt(
                                lang,
                                "Consultation Fee (${currencySymbol.trim()})",
                                "సంప్రదింపు ఫీజు (${currencySymbol.trim()})",
                                "परामर्श शुल्क (${currencySymbol.trim()})",
                                "ஆலோசனைக் கட்டணம் (${currencySymbol.trim()})",
                                "ಸಮಾಲೋಚನೆ ಶುಲ್ಕ (${currencySymbol.trim()})",
                                "Tarifa consulta (${currencySymbol.trim()})"
                            ),
                            required = true,
                            value = consultationFee,
                            onValueChange = { consultationFee = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "${currencySymbol}0",
                            lang = lang,
                            keyboardType = KeyboardType.Decimal,
                            trailingTextBadge = currencySymbol.trim(),
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_consultation_fee_input"
                        )
                        CompactFormTextField(
                            label = pt(
                                lang,
                                "Follow-up Fee (${currencySymbol.trim()})",
                                "ఫాలో-అప్ ఫీజు (${currencySymbol.trim()})",
                                "फॉलो-अप शुल्क (${currencySymbol.trim()})",
                                "மறுபரிசீலனைக் கட்டணம் (${currencySymbol.trim()})",
                                "ಮರುಪರಿಶೀಲನೆ ಶುಲ್ಕ (${currencySymbol.trim()})",
                                "Tarifa seguimiento (${currencySymbol.trim()})"
                            ),
                            required = false,
                            value = followUpFee,
                            onValueChange = { followUpFee = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "${currencySymbol}0",
                            lang = lang,
                            keyboardType = KeyboardType.Decimal,
                            trailingTextBadge = currencySymbol.trim(),
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_followup_fee_input"
                        )
                    }

                    // Verification banner matching app's EmPalette.Mint
                    PartnerLicenseVerificationBanner(lang = lang)
                }
            }

            // 7. Upload Documents card
            DoctorUploadDocumentsCard(
                selectedFileName = licenseDocName,
                docError = licenseDocError,
                lang = lang,
                onDocumentSelected = { uri, name, mime ->
                    localLicenseDocUri = uri
                    licenseDocName = name
                    licenseDocMimeType = mime
                    licenseDocError = null
                    errorMsg = null
                },
                onClearDocument = {
                    localLicenseDocUri = null
                    licenseDocName = null
                },
                onError = { licenseDocError = it }
            )

            // 8. Terms checkbox row (pure single-language per selected locale)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { termsAccepted = !termsAccepted }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = EmPalette.Deep,
                        uncheckedColor = EmPalette.Muted,
                        checkmarkColor = EmPalette.White
                    ),
                    modifier = Modifier.testTag("doctor_terms_checkbox")
                )
                Text(
                    text = buildAnnotatedString {
                        append(pt(lang, "I agree to the ", "నేను ", "मैं ", "நான் ", "ನಾನು ", "Acepto los "))
                        withStyle(
                            SpanStyle(
                                color = EmPalette.Deep,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(
                                pt(
                                    lang,
                                    "VelaCare Partner Terms",
                                    "VelaCare పార్ట్‌నర్ నిబంధనలకు",
                                    "VelaCare पार्टनर शर्तों",
                                    "VelaCare கூட்டாளர் விதிமுறைகளை",
                                    "VelaCare ಪಾಲುದಾರ ನಿಯಮಗಳಿಗೆ",
                                    "Términos de VelaCare"
                                )
                            )
                        }
                        append(
                            pt(
                                lang,
                                " and confirm my details are correct.",
                                " అంగీకరిస్తున్నాను & ఇచ్చిన వివరాలు సరైనవే.",
                                " से सहमत हूँ और विवरण सही हैं।",
                                " ஏற்கிறேன், விவரங்கள் சரியானவை.",
                                " ಒಪ್ಪುತ್ತೇನೆ ಮತ್ತು ವಿವರಗಳು ಸರಿಯಾಗಿವೆ.",
                                " y confirmo que mis datos son correctos."
                            )
                        )
                    },
                    style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 18.sp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTermsDialog = true }
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.CardPeach,
                    border = BorderStroke(1.dp, EmPalette.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Ink, lineHeight = 18.sp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // 9. Full-width orange Submit for Approval button
            Button(
                onClick = { onSubmitClick() },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmPalette.Orange,
                    contentColor = EmPalette.White,
                    disabledContainerColor = EmPalette.Orange.copy(alpha = 0.55f),
                    disabledContentColor = EmPalette.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("doctor_submit_approval_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = EmPalette.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = pt(
                        lang,
                        "Submit for Approval",
                        "ఆమోదం కోసం సమర్పించండి",
                        "स्वीकृति हेतु सबमिट करें",
                        "ஒப்புதலுக்குச் சமர்ப்பிக்கவும்",
                        "ಅನುಮೋದನೆಗಾಗಿ ಸಲ್ಲಿಸಿ",
                        "Enviar para aprobación"
                    ),
                    style = partnerTextStyle(lang, 16.sp, FontWeight.Bold, EmPalette.White, lineHeight = 21.sp)
                )
                if (!isSubmitting) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(EmPalette.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmPalette.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 10. Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = EmPalette.Deep,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pt(
                        lang,
                        "Admin approval required • Usually within 24-48 hours",
                        "అడ్మిన్ ఆమోదం అవసరం • సాధారణంగా 24-48 గంటల్లో",
                        "एडमिन स्वीकृति आवश्यक • प्रायः 24-48 घंटे में",
                        "நிர்வாக ஒப்புதல் தேவை • பொதுவாக 24-48 மணிநேரம்",
                        "ಆಡ್ಮಿನ್ ಅನುಮೋದನೆ ಅಗತ್ಯ • ಸಾಮಾನ್ಯವಾಗಿ 24-48 ಗಂಟೆ",
                        "Aprobación admin requerida • Normalmente 24-48 horas"
                    ),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 16.sp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showHelpDialog) {
        PartnerRegistrationHelpDialog(lang = lang, onDismiss = { showHelpDialog = false })
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    pt(lang, "VelaCare Partner Terms", "VelaCare పార్ట్‌నర్ నిబంధనలు", "VelaCare पार्टनर शर्तें", "VelaCare கூட்டாளர் விதிகள்", "VelaCare ಪಾಲುದಾರ ನಿಯಮಗಳು", "Términos de VelaCare"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Text(
                    text = pt(
                        lang,
                        "I confirm that all personal details, medical qualifications, license numbers, clinic timings, and consultation fees provided are accurate and genuine. I understand that VelaCare will verify my license before activating my listing.",
                        "నేను ఇచ్చిన వ్యక్తిగత వివరాలు, వైద్య అర్హతలు, లైసెన్స్ నంబర్, క్లినిక్ సమయాలు మరియు ఫీజులు నిజమైనవి అని ధృవీకరిస్తున్నాను. ఆమోదానికి ముందు VelaCare నా లైసెన్స్‌ను పరిశీలిస్తుంది.",
                        "मैं पुष्टि करता हूँ कि दिए गए सभी व्यक्तिगत विवरण, योग्यता, लाइसेंस नंबर, समय और शुल्क सही हैं। सक्रिय करने से पहले VelaCare लाइसेंस की जांच करेगा।",
                        "நான் அளித்த விவரங்கள், தகுதிகள், உரிம எண், நேரம் மற்றும் கட்டணம் சரியானவை என உறுதிப்படுத்துகிறேன். செயல்பாட்டிற்கு முன் VelaCare உரிமத்தைச் சரிபார்க்கும்.",
                        "ನಾನು ನೀಡಿದ ವಿವರಗಳು, ಅರ್ಹತೆ, ಪರವಾನಗಿ ಸಂಖ್ಯೆ, ಸಮಯ ಮತ್ತು ಶುಲ್ಕಗಳು ನಿಜವೆಂದು ದೃಢೀಕರಿಸುತ್ತೇನೆ. ಸಕ್ರಿಯಗೊಳಿಸುವ ಮೊದಲು VelaCare ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                        "Confirmo que todos mis datos, titulación, número de licencia, horarios y tarifas son reales. VelaCare verificará mi licencia antes de activar el perfil."
                    ),
                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 20.sp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        termsAccepted = true
                        showTermsDialog = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep)
                ) {
                    Text(
                        pt(lang, "I Agree", "అంగీకరిస్తున్నాను", "सहमत हूँ", "ஒப்புக்கொள்கிறேன்", "ಒಪ್ಪುತ್ತೇನೆ", "Acepto"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.White)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text(
                        pt(lang, "Close", "మూసివేయి", "बंद करें", "மூடு", "ಮುಚ್ಚಿ", "Cerrar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                }
            }
        )
    }

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = pt(lang, "Quick Identity Verification", "గుర్తింపు ధృవీకరణ", "पहचान सत्यापन", "அடையாளச் சரிபார்ப்பு", "ಗುರುತು ಪರಿಶೀಲನೆ", "Verificación de identidad"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = pt(
                            lang,
                            "Before saving your application, please verify your mobile number and email address.",
                            "మీ దరఖాస్తును సేవ్ చేయడానికి ముందు మొబైల్ నంబర్ మరియు ఇమెయిల్ ధృవీకరించండి.",
                            "आवेदन सहेजने से पहले कृपया मोबाइल नंबर और ईमेल सत्यापित करें।",
                            "விண்ணப்பத்தைச் சேமிக்கும் முன் மொபைல் மற்றும் மின்னஞ்சலைச் சரிபார்க்கவும்.",
                            "ಅರ್ಜಿ ಉಳಿಸುವ ಮೊದಲು ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಮತ್ತು ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ.",
                            "Antes de guardar tu solicitud, verifica tu móvil y correo."
                        ),
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 18.sp)
                    )
                    PartnerMobileOtpSection(
                        mobile = mobile,
                        country = country,
                        isVerified = mobileVerified,
                        lang = lang,
                        onVerifiedChanged = { mobileVerified = it }
                    )
                    PartnerEmailVerifySection(
                        email = email,
                        isVerified = emailVerified,
                        lang = lang,
                        onVerifiedChanged = { emailVerified = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mobileVerified && emailVerified) {
                            showVerifyDialog = false
                            executeFirestoreSave()
                        } else {
                            Toast.makeText(
                                context,
                                pt(lang, "Complete both OTP and email verification.", "OTP మరియు ఇమెయిల్ ధృవీకరణ పూర్తి చేయండి.", "OTP और ईमेल सत्यापन पूरा करें।", "OTP மற்றும் மின்னஞ்சல் சரிபார்ப்பை முடிக்கவும்.", "OTP ಮತ್ತು ಇಮೇಲ್ ಪರಿಶೀಲನೆ ಪೂರ್ಣಗೊಳಿಸಿ.", "Completa la verificación OTP y correo."),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = mobileVerified && emailVerified,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        disabledContainerColor = EmPalette.Orange.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        pt(lang, "Complete & Submit", "సబ్మిట్ చేయండి", "पूरा करें और भेजें", "சமர்ப்பிக்கவும்", "ಸಲ್ಲಿಸಿ", "Enviar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.White)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDialog = false }) {
                    Text(
                        pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து", "ರದ್ದು", "Cancelar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                }
            }
        )
    }
}

@Composable
private fun DoctorSelectedTypeCard(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(EmPalette.Mint)
                    .border(1.dp, EmPalette.Border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                DoctorVectorIllustration(modifier = Modifier.size(46.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmPalette.CardPeach
                ) {
                    Text(
                        text = pt(
                            lang,
                            "SELECTED PARTNER TYPE",
                            "ఎంచుకున్న పార్ట్‌నర్ రకం",
                            "चयनित पार्टनर प्रकार",
                            "தேர்ந்தெடுத்த வகை",
                            "ಆಯ್ಕೆಮಾಡಿದ ಪಾಲುದಾರ ಪ್ರಕಾರ",
                            "TIPO DE SOCIO"
                        ),
                        style = partnerTextStyle(lang, 10.5.sp, FontWeight.ExtraBold, EmPalette.Orange, lineHeight = 14.sp),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pt(lang, "Doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "Médico"),
                        style = partnerTextStyle(lang, 20.sp, FontWeight.ExtraBold, EmPalette.Deep, lineHeight = 25.sp),
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmPalette.CardPeach,
                        border = BorderStroke(0.6.dp, EmPalette.Orange.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = pt(
                                lang,
                                "For Clinics & Practitioners",
                                "క్లినిక్‌లు & వైద్యులకు",
                                "क्लिनिक हेतु",
                                "மருத்துவர்களுக்கு",
                                "ಕ್ಲಿನಿಕ್ & ವೈದ್ಯರಿಗೆ",
                                "Para clínicas"
                            ),
                            style = partnerTextStyle(lang, 10.5.sp, FontWeight.Bold, EmPalette.Orange, lineHeight = 14.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = pt(
                        lang,
                        "Connect with patients, share care plans\n& grow your practice.",
                        "రోగులతో కనెక్ట్ అవ్వండి, కేర్ ప్లాన్‌లు ఇవ్వండి\n& మీ ప్రాక్టీస్ పెంచుకోండి.",
                        "मरीजों से जुड़ें, देखभाल योजनाएं साझा करें\nऔर अपनी प्रैक्टिस बढ़ाएं।",
                        "நோயாளிகளுடன் இணையுங்கள், சிகிச்சைத்\nதிட்டங்களைப் பகிருங்கள்.",
                        "ರೋಗಿಗಳೊಂದಿಗೆ ಸಂಪರ್ಕ ಸಾಧಿಸಿ, ಆರೈಕೆ ಯೋಜನೆ\nಹಂಚಿಕೊಳ್ಳಿ & ಬೆಳೆಯಿರಿ.",
                        "Conecta con pacientes, comparte planes\ny haz crecer tu consulta."
                    ),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 17.sp),
                    maxLines = 2
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(EmPalette.Mint),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(EmPalette.Deep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = EmPalette.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorVectorIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val fillMint = EmPalette.Deep.copy(alpha = 0.14f)

        drawCircle(color = fillMint, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.25f))
        drawCircle(color = EmPalette.Deep, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.25f), style = stroke)
        val coat = Path().apply {
            moveTo(w * 0.14f, h * 0.88f)
            quadraticTo(w * 0.14f, h * 0.50f, w * 0.36f, h * 0.46f)
            lineTo(w * 0.5f, h * 0.66f)
            lineTo(w * 0.64f, h * 0.46f)
            quadraticTo(w * 0.86f, h * 0.50f, w * 0.86f, h * 0.88f)
            close()
        }
        drawPath(coat, color = fillMint)
        drawPath(coat, color = EmPalette.Deep, style = stroke)
        drawArc(
            color = EmPalette.Deep,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.44f),
            size = Size(w * 0.44f, h * 0.30f),
            style = stroke
        )
        drawCircle(color = EmPalette.Deep, radius = w * 0.055f, center = Offset(w * 0.72f, h * 0.66f), style = stroke)
    }
}

@Composable
private fun RequiredLabelText(label: String, required: Boolean, lang: AppLanguage) {
    Text(
        text = buildAnnotatedString {
            append(label)
            if (required) {
                withStyle(SpanStyle(color = EmPalette.Orange, fontWeight = FontWeight.Bold)) {
                    append("*")
                }
            }
        },
        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 17.sp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun CompactFormTextField(
    label: String,
    required: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minHeightDp: Int = 44,
    trailingIcon: ImageVector? = null,
    trailingTextBadge: String? = null,
    testTag: String = ""
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(label = label, required = required, lang = lang)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = if (singleLine) 10.dp else 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.7f), lineHeight = 18.sp),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = if (singleLine) 1 else 3,
                        textStyle = partnerTextStyle(lang, 14.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 19.sp),
                        cursorBrush = SolidColor(EmPalette.Orange),
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                    )
                }
                if (trailingTextBadge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(1.dp, EmPalette.Deep.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = trailingTextBadge.take(2),
                            style = partnerTextStyle(AppLanguage.EN, 10.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 12.sp),
                            maxLines = 1
                        )
                    }
                } else if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = EmPalette.Muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactDropdownField(
    label: String,
    required: Boolean,
    selectedValue: String,
    placeholder: String,
    options: List<LocalizedOption>,
    lang: AppLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = localizedOptionLabel(options, selectedValue)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(label = label, required = required, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clickable { expanded = true }
                    .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = displayText.ifBlank { placeholder },
                        style = partnerTextStyle(
                            lang,
                            13.5.sp,
                            if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                            if (selectedValue.isBlank()) EmPalette.Muted.copy(alpha = 0.7f) else EmPalette.Ink,
                            lineHeight = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = EmPalette.Muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(EmPalette.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.label,
                                style = partnerTextStyle(
                                    lang,
                                    13.5.sp,
                                    if (option.value == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                    if (option.value == selectedValue) EmPalette.Orange else EmPalette.Ink
                                )
                            )
                        },
                        onClick = {
                            onSelect(option.value)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactCountryDropdownField(
    selectedCountry: CountryMode,
    lang: AppLanguage,
    onSelectCountry: (CountryMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(
            label = pt(lang, "Country", "దేశం", "देश", "நாடு", "ದೇಶ", "País"),
            required = true,
            lang = lang
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clickable { expanded = true }
                    .testTag("doctor_country_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${partnerCountryFlagEmoji(selectedCountry)}  ${partnerCountryShortName(selectedCountry, lang)}",
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = EmPalette.Muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(EmPalette.White)
            ) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${partnerCountryFlagEmoji(mode)}  ${partnerCountryShortName(mode, lang)} (+${mode.dialCode})",
                                style = partnerTextStyle(
                                    lang,
                                    13.5.sp,
                                    if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                    if (mode == selectedCountry) EmPalette.Orange else EmPalette.Ink
                                )
                            )
                        },
                        onClick = {
                            onSelectCountry(mode)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactInlineDropdownBox(
    selectedValue: String,
    placeholder: String,
    options: List<LocalizedOption>,
    leadingIcon: ImageVector,
    lang: AppLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val displayText = localizedOptionLabel(options, selectedValue)

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable { expanded = true }
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = EmPalette.Muted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = displayText.ifBlank { placeholder },
                    style = partnerTextStyle(
                        lang,
                        13.sp,
                        if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                        if (selectedValue.isBlank()) EmPalette.Muted.copy(alpha = 0.7f) else EmPalette.Ink,
                        lineHeight = 17.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = EmPalette.Muted,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(EmPalette.White)
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = opt.label,
                            style = partnerTextStyle(
                                lang,
                                13.5.sp,
                                if (opt.value == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                if (opt.value == selectedValue) EmPalette.Orange else EmPalette.Ink
                            )
                        )
                    },
                    onClick = {
                        onSelect(opt.value)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CompactInlineTextBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = EmPalette.Muted,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = partnerTextStyle(lang, 13.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.7f), lineHeight = 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 18.sp),
                    cursorBrush = SolidColor(EmPalette.Orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = EmPalette.Muted,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun DoctorUploadDocumentsCard(
    selectedFileName: String?,
    docError: String?,
    lang: AppLanguage,
    onDocumentSelected: (Uri, String, String) -> Unit,
    onClearDocument: () -> Unit,
    onError: (String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showChooser by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun handleUri(rawUri: Uri) {
        isProcessing = true
        onError(null)
        scope.launch {
            val prep = PartnerSecurityHelper.validateAndCopyDocument(context, rawUri)
            isProcessing = false
            when (prep) {
                is DocumentPrepareResult.Success -> {
                    onDocumentSelected(prep.localUri, prep.displayName, prep.mimeType)
                }
                DocumentPrepareResult.TooLarge -> {
                    onError(pt(lang, "Document must be less than 5 MB", "డాక్యుమెంట్ 5 MB కంటే తక్కువ ఉండాలి", "दस्तावेज़ 5 MB से कम होना चाहिए", "ஆவணம் 5 MB க்கு குறைவாக இருக்க வேண்டும்", "ದಾಖಲೆ 5 MB ಗಿಂತ ಕಡಿಮೆ ಇರಬೇಕು", "El documento debe pesar menos de 5 MB"))
                }
                DocumentPrepareResult.InvalidDocument -> {
                    onError(pt(lang, "Please select a valid PDF, JPG, or PNG file.", "సరైన PDF, JPG లేదా PNG ఫైల్ ఎంచుకోండి.", "कृपया मान्य PDF, JPG या PNG फ़ाइल चुनें।", "சரியான PDF, JPG அல்லது PNG கோப்பைத் தேர்ந்தெடுக்கவும்.", "ದಯವಿಟ್ಟು ಸರಿಯಾದ PDF, JPG ಅಥವಾ PNG ಫೈಲ್ ಆಯ್ಕೆಮಾಡಿ.", "Selecciona un archivo PDF, JPG o PNG válido."))
                }
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) handleUri(uri)
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) handleUri(uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) handleUri(uri)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onError(pt(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం.", "कैमरा अनुमति आवश्यक है।", "கேமரா அனுமதி தேவை.", "ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯ.", "Se requiere permiso de cámara."))
        }
    }

    val hasDoc = !selectedFileName.isNullOrBlank()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasDoc) EmPalette.Mint else EmPalette.White,
            border = BorderStroke(1.dp, if (hasDoc) EmPalette.Deep else EmPalette.Border),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (hasDoc) EmPalette.Deep else EmPalette.CardPeach),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = EmPalette.Orange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (hasDoc) Icons.Rounded.Check else Icons.Outlined.UploadFile,
                            contentDescription = null,
                            tint = if (hasDoc) EmPalette.White else EmPalette.Orange,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pt(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్", "दस्तावेज़ अपलोड करें", "ஆவணங்கள் பதிவேற்று", "ದಾಖಲೆಗಳನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ", "Subir documentos"),
                        style = partnerTextStyle(lang, 15.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 20.sp)
                    )
                    Text(
                        text = if (hasDoc) selectedFileName.orEmpty() else pt(
                            lang,
                            "Medical license, degree certificate (PDF, JPG up to 5 MB)",
                            "మెడికల్ లైసెన్స్, డిగ్రీ సర్టిఫికేట్ (PDF, JPG 5 MB వరకు)",
                            "मेडिकल लाइसेंस, डिग्री प्रमाणपत्र (PDF, JPG 5 MB तक)",
                            "மருத்துவ உரிமம், சான்றிதழ் (PDF, JPG 5 MB வரை)",
                            "ವೈದ್ಯಕೀಯ ಪರವಾನಗಿ, ಪ್ರಮಾಣಪತ್ರ (PDF, JPG 5 MB ವರೆಗೆ)",
                            "Licencia médica y título (PDF, JPG hasta 5 MB)"
                        ),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 16.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasDoc) {
                    IconButton(onClick = onClearDocument) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = pt(lang, "Remove document", "డాక్యుమెంట్ తొలగించు", "दस्तावेज़ हटाएं", "ஆவணத்தை நீக்கு", "ದಾಖಲೆ ತೆಗೆಯಿರಿ", "Quitar documento"),
                            tint = EmPalette.Orange
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, EmPalette.Deep),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("doctor_upload_documents_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = EmPalette.Deep,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = pt(lang, "Upload", "అప్‌లోడ్", "अपलोड", "பதிவேற்று", "ಅಪ್‌ಲೋಡ್", "Subir"),
                            style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep)
                        )
                    }
                }
            }
        }

        if (!docError.isNullOrBlank()) {
            Text(
                text = docError,
                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Orange),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    pt(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్", "दस्तावेज़ अपलोड करें", "ஆவணங்கள் பதிவேற்று", "ದಾಖಲೆ ಅಪ್‌ಲೋಡ್", "Subir documentos"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            showChooser = false
                            val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (ok) {
                                val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = EmPalette.Deep)
                            Text(
                                pt(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి", "कैमरे से फोटो लें", "கேமராவில் படம் எடுக்கவும்", "ಕ್ಯಾಮೆರಾದಿಂದ ಫೋಟೋ ತೆಗೆಯಿರಿ", "Tomar foto"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Ink)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EmPalette.Orange)
                            Text(
                                pt(lang, "Select Image from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి", "गैलरी से चुनें", "கேலரியில் தேர்வு செய்க", "ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ", "Elegir de galería"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Ink)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = EmPalette.Deep)
                            Text(
                                pt(lang, "Choose PDF Document", "PDF డాక్యుమెంట్ ఎంచుకోండి", "PDF दस्तावेज़ चुनें", "PDF ஆவணம் தேர்வு", "PDF ದಾಖಲೆ ಆಯ್ಕೆಮಾಡಿ", "Elegir PDF"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Ink)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text(
                        pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து", "ರದ್ದು", "Cancelar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                }
            }
        )
    }
}
