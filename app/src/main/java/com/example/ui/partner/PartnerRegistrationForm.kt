package com.example.ui.partner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.firebase.DuplicatePartnerFieldException
import com.example.firebase.LabTestPrice
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerSecurityHelper
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.PartnerType
import com.example.firebase.partnerCurrencySymbol
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

@Composable
fun PartnerRegistrationFormScreen(
    partnerType: PartnerType,
    lang: AppLanguage,
    defaultCountry: CountryMode,
    defaultEmail: String = "",
    defaultName: String = "",
    defaultMobile: String = "",
    editingDoctor: PartnerDoctor? = null,
    editingStore: PartnerMedicalStore? = null,
    editingLab: PartnerDiagnosticCenter? = null,
    repository: PartnerRepository,
    onBack: () -> Unit,
    onSubmitted: (PartnerSubmissionResult?) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEditMode = editingDoctor != null || editingStore != null || editingLab != null
    var showHelpDialog by remember { mutableStateOf(false) }

    var ownerName by remember {
        mutableStateOf(editingDoctor?.ownerName ?: editingStore?.ownerName ?: editingLab?.ownerName ?: defaultName)
    }
    var mobile by remember {
        mutableStateOf(editingDoctor?.mobile ?: editingStore?.mobile ?: editingLab?.mobile ?: defaultMobile)
    }
    var email by remember {
        mutableStateOf(editingDoctor?.email ?: editingStore?.email ?: editingLab?.email ?: defaultEmail)
    }
    var country by remember {
        mutableStateOf(
            CountryMode.fromCode(
                editingDoctor?.country ?: editingStore?.country ?: editingLab?.country ?: defaultCountry.code
            )
        )
    }
    var city by remember {
        mutableStateOf(editingDoctor?.city ?: editingStore?.city ?: editingLab?.city ?: "")
    }
    var address by remember {
        mutableStateOf(editingDoctor?.address ?: editingStore?.address ?: editingLab?.address ?: "")
    }
    var openingTime by remember {
        mutableStateOf(editingDoctor?.openingTime ?: editingStore?.openingTime ?: editingLab?.openingTime ?: "09:00 AM")
    }
    var closingTime by remember {
        mutableStateOf(editingDoctor?.closingTime ?: editingStore?.closingTime ?: editingLab?.closingTime ?: "08:00 PM")
    }
    var homeService by remember {
        mutableStateOf(editingDoctor?.homeService ?: editingStore?.homeService ?: editingLab?.homeService ?: false)
    }

    var speciality by remember { mutableStateOf(editingDoctor?.speciality ?: "") }
    var qualification by remember { mutableStateOf(editingDoctor?.qualification ?: "") }
    var registrationNumber by remember { mutableStateOf(editingDoctor?.registrationNumber ?: "") }
    var clinicFeeText by remember {
        mutableStateOf(editingDoctor?.let { if (it.clinicFee % 1.0 == 0.0) it.clinicFee.toLong().toString() else it.clinicFee.toString() } ?: "")
    }
    var videoFeeText by remember {
        mutableStateOf(editingDoctor?.let { if (it.videoFee % 1.0 == 0.0) it.videoFee.toLong().toString() else it.videoFee.toString() } ?: "")
    }
    var availableDays by remember { mutableStateOf(editingDoctor?.availableDays ?: "Mon - Sat") }
    var timeSlots by remember { mutableStateOf(editingDoctor?.timeSlots ?: "09:30 AM, 11:30 AM, 05:00 PM") }

    var storeName by remember { mutableStateOf(editingStore?.storeName ?: "") }
    var drugLicenseNumber by remember { mutableStateOf(editingStore?.drugLicenseNumber ?: "") }
    var deliveryChargeText by remember {
        mutableStateOf(editingStore?.let { if (it.deliveryCharge % 1.0 == 0.0) it.deliveryCharge.toLong().toString() else it.deliveryCharge.toString() } ?: "0")
    }
    var minOrderAmountText by remember {
        mutableStateOf(editingStore?.let { if (it.minOrderAmount % 1.0 == 0.0) it.minOrderAmount.toLong().toString() else it.minOrderAmount.toString() } ?: "0")
    }
    var acceptsPrescription by remember { mutableStateOf(editingStore?.acceptsPrescription ?: true) }

    var centerName by remember { mutableStateOf(editingLab?.centerName ?: "") }
    var labRegNumber by remember { mutableStateOf(editingLab?.labRegistrationNumber ?: "") }
    var collectionChargeText by remember {
        mutableStateOf(editingLab?.let { if (it.collectionCharge % 1.0 == 0.0) it.collectionCharge.toLong().toString() else it.collectionCharge.toString() } ?: "0")
    }
    val testsList = remember {
        mutableStateListOf<LabTestPrice>().apply {
            if (editingLab != null && editingLab.tests.isNotEmpty()) addAll(editingLab.tests)
        }
    }
    var newTestName by remember { mutableStateOf("") }
    var newTestPrice by remember { mutableStateOf("") }

    var termsAccepted by remember { mutableStateOf(isEditMode) }
    var localPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var existingPhotoUrl by remember {
        mutableStateOf(
            editingDoctor?.profilePhotoUrl
                ?: editingStore?.profilePhotoUrl
                ?: editingLab?.profilePhotoUrl
                ?: ""
        )
    }
    var photoError by remember { mutableStateOf<String?>(null) }
    var mobileVerified by remember {
        mutableStateOf(isEditMode || PartnerSecurityHelper.isPhoneCurrentlyVerified(mobile))
    }
    var emailVerified by remember {
        mutableStateOf(isEditMode || PartnerSecurityHelper.isEmailCurrentlyVerified(email))
    }
    var localLicenseDocUri by remember { mutableStateOf<Uri?>(null) }
    var licenseDocName by remember { mutableStateOf<String?>(null) }
    var licenseDocMimeType by remember { mutableStateOf("image/jpeg") }
    var licenseDocError by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currSym = partnerCurrencySymbol(country.code)

    val editTitleText = when (partnerType) {
        PartnerType.DOCTOR -> pt(lang, "Edit Doctor Fees & Timings", "డాక్టర్ ఫీజులు & సమయాలు మార్చండి", "डॉक्टर शुल्क और समय बदलें", "மருத்துவர் கட்டணம் & நேரம்", "ವೈದ್ಯರ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ", "Editar tarifas y horarios")
        PartnerType.MEDICAL_STORE -> pt(lang, "Edit Store Charges & Timings", "స్టోర్ ఛార్జీలు & సమయాలు మార్చండి", "स्टोर शुल्क और समय बदलें", "மருந்தகக் கட்டணம் & நேரம்", "ಸ್ಟೋರ್ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ", "Editar farmacia y horarios")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Edit Lab Tests & Prices", "ల్యాబ్ పరీక్షలు & ధరలు మార్చండి", "लैब जांच और शुल्क बदलें", "ஆய்வக சோதனை & கட்டணம்", "ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆ ಮತ್ತು ಬೆಲೆ", "Editar pruebas y precios")
    }

    val homeServiceLabel = when (partnerType) {
        PartnerType.DOCTOR -> pt(lang, "Home Visit Available?", "ఇంటికి వచ్చి చూసే సౌకర్యం ఉందా?", "क्या होम विज़िट उपलब्ध है?", "வீட்டு வருகை உள்ளதா?", "ಮನೆ ಭೇಟಿ ಲಭ್ಯವಿದೆಯೇ?", "¿Visita a domicilio disponible?")
        PartnerType.MEDICAL_STORE -> pt(lang, "Home Delivery Available?", "హోమ్ డెలివరీ ఉందా?", "क्या होम डिलीवरी उपलब्ध है?", "வீட்டு டெலிவரி உள்ளதா?", "ಮನೆ ಡೆಲಿವರಿ ಲಭ್ಯವಿದೆಯೇ?", "¿Entrega a domicilio disponible?")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Home Sample Collection Available?", "ఇంటి వద్ద శాంపిల్ కలెక్షన్ ఉందా?", "क्या घर से सैंपल संग्रह उपलब्ध है?", "வீட்டில் மாதிரி சேகரிப்பு உள்ளதா?", "ಮನೆಯಲ್ಲೇ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ ಇದೆಯೇ?", "¿Toma de muestras a domicilio?")
    }

    fun submit() {
        if (isSubmitting) return
        errorMsg = null

        if (!isEditMode) {
            if (ownerName.trim().length < 2) {
                errorMsg = pt(lang, "Enter owner / contact person name.", "యజమాని / కాంటాక్ట్ పేరు నమోదు చేయండి.", "मालिक / संपर्क व्यक्ति का नाम दर्ज करें।", "உரிமையாளர் / தொடர்பு பெயரை உள்ளிடவும்.", "ಮಾಲೀಕರು / ಸಂಪರ್ಕ ಹೆಸರು ನಮೂದಿಸಿ.", "Ingresa el nombre del responsable.")
                return
            }
            if (mobile.trim().length < 6) {
                errorMsg = pt(lang, "Enter valid mobile number.", "సరైన మొబైల్ నంబర్ నమోదు చేయండి.", "मान्य मोबाइल नंबर दर्ज करें।", "சரியான மொபைல் எண்ணை உள்ளிடவும்.", "ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa un número móvil válido.")
                return
            }
            if (!email.trim().contains("@") || email.trim().length < 5) {
                errorMsg = pt(lang, "Enter valid email address.", "సరైన ఇమెయిల్ నమోదు చేయండి.", "मान्य ईमेल पता दर्ज करें।", "சரியான மின்னஞ்சலை உள்ளிடவும்.", "ಸರಿಯಾದ ಇಮೇಲ್ ನಮೂದಿಸಿ.", "Ingresa un correo electrónico válido.")
                return
            }
            if (city.trim().length < 2) {
                errorMsg = pt(lang, "Enter city name.", "నగరం పేరు నమోదు చేయండి.", "शहर का नाम दर्ज करें।", "நகரத்தின் பெயரை உள்ளிடவும்.", "ನಗರದ ಹೆಸರು ನಮೂದಿಸಿ.", "Ingresa la ciudad.")
                return
            }
            if (address.trim().length < 4) {
                errorMsg = pt(lang, "Enter full address.", "పూర్తి చిరునామా నమోదు చేయండి.", "पूरा पता दर्ज करें।", "முழு முகவரியை உள்ளிடவும்.", "ಪೂರ್ಣ ವಿಳಾಸ ನಮೂದಿಸಿ.", "Ingresa la dirección completa.")
                return
            }
            if (!mobileVerified) {
                errorMsg = pt(lang, "Please verify your mobile number with OTP before submitting.", "సబ్మిట్ చేయడానికి ముందు మొబైల్ నంబర్‌ను OTP తో ధృవీకరించండి.", "जमा करने से पहले OTP से मोबाइल नंबर सत्यापित करें।", "சமர்ப்பிக்கும் முன் OTP மூலம் மொபைல் எண்ணைச் சரிபார்க்கவும்.", "ಸಲ್ಲಿಸುವ ಮೊದಲು OTP ಮೂಲಕ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಪರಿಶೀಲಿಸಿ.", "Verifica tu número móvil con OTP antes de enviar.")
                return
            }
            if (!emailVerified) {
                errorMsg = pt(lang, "Please verify your email address before submitting.", "సబ్మిట్ చేయడానికి ముందు మీ ఇమెయిల్‌ను ధృవీకరించండి.", "जमा करने से पहले अपना ईमेल सत्यापित करें।", "சமர்ப்பிக்கும் முன் உங்கள் மின்னஞ்சலைச் சரிபார்க்கவும்.", "ಸಲ್ಲಿಸುವ ಮೊದಲು ನಿಮ್ಮ ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ.", "Verifica tu correo electrónico antes de enviar.")
                return
            }
            if (localLicenseDocUri == null) {
                errorMsg = pt(lang, "Please upload your license / registration document.", "దయచేసి మీ లైసెన్స్ / రిజిస్ట్రేషన్ డాక్యుమెంట్ అప్‌లోడ్ చేయండి.", "कृपया अपना लाइसेंस / पंजीकरण दस्तावेज़ अपलोड करें।", "உங்கள் உரிம / பதிவு ஆவணத்தைப் பதிவேற்றவும்.", "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪರವಾನಗಿ ದಾಖಲೆ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.", "Sube tu documento de licencia o registro.")
                return
            }
            if (!termsAccepted) {
                errorMsg = pt(lang, "Please tick the terms checkbox before submitting.", "సబ్మిట్ చేయడానికి ముందు నిబంధనల చెక్‌బాక్స్ టిక్ చేయండి.", "जमा करने से पहले कृपया नियमों के बॉक्स को चुनें।", "சமர்ப்பிக்கும் முன் விதிமுறைகளைத் தேர்வு செய்யவும்.", "ಸಲ್ಲಿಸುವ ಮೊದಲು ನಿಯಮಗಳ ಚೆಕ್‌ಬಾಕ್ಸ್ ಆಯ್ಕೆಮಾಡಿ.", "Marca la casilla de términos antes de enviar.")
                return
            }
        }

        if (openingTime.trim().isEmpty() || closingTime.trim().isEmpty()) {
            errorMsg = pt(lang, "Enter opening and closing times.", "తెరిచే మరియు మూసే సమయాలు నమోదు చేయండి.", "खुलने और बंद होने का समय दर्ज करें।", "திறக்கும் மற்றும் மூடும் நேரத்தை உள்ளிடவும்.", "ತೆರೆಯುವ ಮತ್ತು ಮುಚ್ಚುವ ಸಮಯ ನಮೂದಿಸಿ.", "Ingresa el horario de apertura y cierre.")
            return
        }

        isSubmitting = true
        scope.launch {
            val result: Result<Any> = when (partnerType) {
                PartnerType.DOCTOR -> {
                    val cFee = clinicFeeText.trim().toDoubleOrNull()
                    val vFee = videoFeeText.trim().toDoubleOrNull()
                    if (cFee == null || cFee < 0 || vFee == null || vFee < 0) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter valid clinic and video fees.", "సరైన క్లినిక్ మరియు వీడియో ఫీజు నమోదు చేయండి.", "मान्य क्लिनिक और वीडियो शुल्क दर्ज करें।", "சரியான நேரடி மற்றும் வீடியோ கட்டணத்தை உள்ளிடவும்.", "ಸರಿಯಾದ ಕ್ಲಿನಿಕ್ ಮತ್ತು ವೀಡಿಯೊ ಶುಲ್ಕ ನಮೂದಿಸಿ.", "Ingresa tarifas válidas.")
                        return@launch
                    }
                    if (availableDays.trim().length < 2 || timeSlots.trim().length < 2) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter available days and time slots.", "అందుబాటులో ఉండే రోజులు మరియు సమయాలు నమోదు చేయండి.", "उपलब्ध दिन और समय स्लॉट दर्ज करें।", "கிடைக்கும் நாட்கள் மற்றும் நேரங்களை உள்ளிடவும்.", "ಲಭ್ಯವಿರುವ ದಿನಗಳು ಮತ್ತು ಸಮಯಗಳನ್ನು ನಮೂದಿಸಿ.", "Ingresa días y horarios disponibles.")
                        return@launch
                    }
                    if (isEditMode && editingDoctor != null) {
                        repository.updateDoctorPricingAndTimings(
                            docId = editingDoctor.id,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            clinicFee = cFee,
                            videoFee = vFee,
                            availableDays = availableDays,
                            timeSlots = timeSlots,
                            localPhotoUri = localPhotoUri,
                            profilePhotoUrl = if (localPhotoUri == null) existingPhotoUrl else null
                        )
                    } else {
                        if (speciality.trim().length < 2 || qualification.trim().length < 2 || registrationNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(lang, "Enter speciality, qualification and medical registration number.", "స్పెషాలిటీ, అర్హత మరియు మెడికల్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి.", "विशेषज्ञता, योग्यता और पंजीकरण संख्या दर्ज करें।", "சிறப்பு, தகுதி மற்றும் பதிவு எண்ணை உள்ளிடவும்.", "ವಿಶೇಷತೆ, ವಿದ್ಯಾರ್ಹತೆ ಮತ್ತು ನೋಂದಣಿ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa especialidad, título y número de registro.")
                            return@launch
                        }
                        repository.registerDoctor(
                            ownerName = ownerName, mobile = mobile, email = email, country = country,
                            city = city, address = address, openingTime = openingTime, closingTime = closingTime,
                            homeService = homeService, termsAccepted = termsAccepted, speciality = speciality,
                            qualification = qualification, registrationNumber = registrationNumber,
                            clinicFee = cFee, videoFee = vFee, availableDays = availableDays, timeSlots = timeSlots,
                            localPhotoUri = localPhotoUri,
                            localLicenseDocUri = localLicenseDocUri,
                            licenseDocMimeType = licenseDocMimeType,
                            mobileVerified = mobileVerified,
                            emailVerified = emailVerified
                        )
                    }
                }

                PartnerType.MEDICAL_STORE -> {
                    val dCharge = deliveryChargeText.trim().toDoubleOrNull() ?: -1.0
                    val minOrder = minOrderAmountText.trim().toDoubleOrNull() ?: -1.0
                    if (dCharge < 0 || minOrder < 0) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter valid delivery charge and minimum order.", "సరైన డెలివరీ ఛార్జ్ మరియు కనీస ఆర్డర్ నమోదు చేయండి.", "मान्य डिलीवरी शुल्क और न्यूनतम ऑर्डर दर्ज करें।", "சரியான டெலிவரி கட்டணம் மற்றும் குறைந்தபட்ச ஆர்டரை உள்ளிடவும்.", "ಸರಿಯಾದ ಡೆಲಿವರಿ ಶುಲ್ಕ ಮತ್ತು ಕನಿಷ್ಠ ಆರ್ಡರ್ ನಮೂದಿಸಿ.", "Ingresa cargo de envío y pedido mínimo válidos.")
                        return@launch
                    }
                    if (isEditMode && editingStore != null) {
                        repository.updateMedicalStorePricingAndTimings(
                            docId = editingStore.id, openingTime = openingTime, closingTime = closingTime,
                            homeService = homeService, deliveryCharge = dCharge, minOrderAmount = minOrder,
                            acceptsPrescription = acceptsPrescription,
                            localPhotoUri = localPhotoUri,
                            profilePhotoUrl = if (localPhotoUri == null) existingPhotoUrl else null
                        )
                    } else {
                        if (storeName.trim().length < 2 || drugLicenseNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(lang, "Enter store name and drug license number.", "స్టోర్ పేరు మరియు డ్రగ్ లైసెన్స్ నంబర్ నమోదు చేయండి.", "स्टोर का नाम और ड्रग लाइसेंस नंबर दर्ज करें।", "மருந்தகப் பெயர் மற்றும் உரிம எண்ணை உள்ளிடவும்.", "ಸ್ಟೋರ್ ಹೆಸರು ಮತ್ತು ಡ್ರಗ್ ಲೈಸೆನ್ಸ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa nombre de farmacia y número de licencia.")
                            return@launch
                        }
                        repository.registerMedicalStore(
                            ownerName = ownerName, mobile = mobile, email = email, country = country,
                            city = city, address = address, openingTime = openingTime, closingTime = closingTime,
                            homeService = homeService, termsAccepted = termsAccepted, storeName = storeName,
                            drugLicenseNumber = drugLicenseNumber, deliveryCharge = dCharge,
                            minOrderAmount = minOrder, acceptsPrescription = acceptsPrescription,
                            localPhotoUri = localPhotoUri,
                            localLicenseDocUri = localLicenseDocUri,
                            licenseDocMimeType = licenseDocMimeType,
                            mobileVerified = mobileVerified,
                            emailVerified = emailVerified
                        )
                    }
                }

                PartnerType.DIAGNOSTIC_CENTER -> {
                    val cCharge = collectionChargeText.trim().toDoubleOrNull() ?: -1.0
                    if (cCharge < 0) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter valid collection charge.", "సరైన కలెక్షన్ ఛార్జ్ నమోదు చేయండి.", "मान्य संग्रह शुल्क दर्ज करें।", "சரியான சேகரிப்புக் கட்டணத்தை உள்ளிடவும்.", "ಸರಿಯಾದ ಸಂಗ್ರಹ ಶುಲ್ಕ ನಮೂದಿಸಿ.", "Ingresa un cargo válido.")
                        return@launch
                    }
                    if (testsList.isEmpty()) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Please add at least one test with price.", "దయచేసి కనీసం ఒక పరీక్ష మరియు దాని ధరను జోడించండి.", "कृपया कम से कम एक जांच और उसका शुल्क जोड़ें।", "குறைந்தது ஒரு சோதனையும் கட்டணத்தையும் சேர்க்கவும்.", "ಕನಿಷ್ಠ ಒಂದು ಪರೀಕ್ಷೆ ಮತ್ತು ಬೆಲೆ ಸೇರಿಸಿ.", "Agrega al menos una prueba con precio.")
                        return@launch
                    }
                    if (isEditMode && editingLab != null) {
                        repository.updateDiagnosticCenterPricingAndTimings(
                            docId = editingLab.id, openingTime = openingTime, closingTime = closingTime,
                            homeService = homeService, collectionCharge = cCharge, tests = testsList.toList(),
                            localPhotoUri = localPhotoUri,
                            profilePhotoUrl = if (localPhotoUri == null) existingPhotoUrl else null
                        )
                    } else {
                        if (centerName.trim().length < 2 || labRegNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(lang, "Enter center name and lab registration number.", "సెంటర్ పేరు మరియు ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి.", "केंद्र का नाम और लैब पंजीकरण संख्या दर्ज करें।", "மையத்தின் பெயர் மற்றும் பதிவு எண்ணை உள்ளிடவும்.", "ಕೇಂದ್ರದ ಹೆಸರು ಮತ್ತು ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa nombre del centro y registro del laboratorio.")
                            return@launch
                        }
                        repository.registerDiagnosticCenter(
                            ownerName = ownerName, mobile = mobile, email = email, country = country,
                            city = city, address = address, openingTime = openingTime, closingTime = closingTime,
                            homeService = homeService, termsAccepted = termsAccepted, centerName = centerName,
                            labRegistrationNumber = labRegNumber, collectionCharge = cCharge, tests = testsList.toList(),
                            localPhotoUri = localPhotoUri,
                            localLicenseDocUri = localLicenseDocUri,
                            licenseDocMimeType = licenseDocMimeType,
                            mobileVerified = mobileVerified,
                            emailVerified = emailVerified
                        )
                    }
                }
            }
            isSubmitting = false
            result.onSuccess { value ->
                if (isEditMode) {
                    Toast.makeText(
                        context,
                        pt(lang, "Updated successfully!", "విజయవంతంగా అప్‌డేట్ చేయబడింది!", "सफलतापूर्वक अपडेट हुआ!", "வெற்றிகரமாக புதுப்பிக்கப்பட்டது!", "ಯಶಸ್ವಿಯಾಗಿ ನವೀಕರಿಸಲಾಗಿದೆ!", "¡Actualizado correctamente!"),
                        Toast.LENGTH_LONG
                    ).show()
                    onSubmitted(null)
                } else {
                    onSubmitted(value as? PartnerSubmissionResult)
                }
            }.onFailure { err ->
                errorMsg = if (err is DuplicatePartnerFieldException) {
                    val fieldText = when (err.fieldKey) {
                        "license" -> pt(lang, "license/registration number", "లైసెన్స్/రిజిస్ట్రేషన్ నంబర్", "लाइसेंस/पंजीकरण संख्या", "உரிம/பதிவு எண்", "ಪರವಾನಗಿ ಸಂಖ್ಯೆ", "número de licencia")
                        "mobile" -> pt(lang, "mobile number", "మొబైల్ నంబర్", "मोबाइल नंबर", "மொபைல் எண்", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ", "número móvil")
                        else -> pt(lang, "email address", "ఇమెయిల్", "ईमेल पता", "மின்னஞ்சல்", "ಇಮೇಲ್", "correo electrónico")
                    }
                    pt(
                        lang,
                        "Already registered with this $fieldText.",
                        "ఈ $fieldText తో ఇప్పటికే నమోదు అయింది.",
                        "इस $fieldText से पहले ही पंजीकरण हो चुका है।",
                        "இந்த $fieldText உடன் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளது.",
                        "ಈ $fieldText ನೊಂದಿಗೆ ಈಗಾಗಲೇ ನೋಂದಾಯಿಸಲಾಗಿದೆ.",
                        "Ya está registrado con este $fieldText."
                    )
                } else {
                    err.message ?: pt(lang, "Save failed. Try again.", "సేవ్ విఫలమైంది. మళ్లీ ప్రయత్నించండి.", "सहेजा नहीं जा सका। पुनः प्रयास करें।", "சேமிக்க முடியவில்லை. மீண்டும் முயற்சிக்கவும்.", "ಉಳಿಸಲು ವಿಫಲವಾಗಿದೆ. ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.", "Error al guardar. Inténtalo de nuevo.")
                }
            }
        }
    }

    val licenseCardTitle = when (partnerType) {
        PartnerType.DOCTOR -> pt(lang, "Clinic & License Information", "క్లినిక్ & లైసెన్స్ వివరాలు", "क्लिनिक और लाइसेंस जानकारी", "கிளினிக் & உரிம விவரம்", "ಕ್ಲಿನಿಕ್ & ಪರವಾನಗಿ ಮಾಹಿತಿ", "Clínica y licencia")
        PartnerType.MEDICAL_STORE -> pt(lang, "Store & License Information", "స్టోర్ & లైసెన్స్ వివరాలు", "स्टोर और लाइसेंस जानकारी", "மருந்தகம் & உரிம விவரம்", "ಸ್ಟೋರ್ & ಪರವಾನಗಿ ಮಾಹಿತಿ", "Farmacia y licencia")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Lab & License Information", "ల్యాబ్ & లైసెన్స్ వివరాలు", "लैब और लाइसेंस जानकारी", "ஆய்வகம் & உரிம விவரம்", "ಲ್ಯಾಬ್ & ಪರವಾನಗಿ ಮಾಹಿತಿ", "Laboratorio y licencia")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RegColors.Cream)
            .navigationBarsPadding()
            .testTag("partner_registration_form")
    ) {
        if (isEditMode) {
            PartnerTopHeader(
                title = editTitleText,
                subtitle = pt(lang, "Update your prices, timings & availability", "మీ ధరలు, సమయాలు & అందుబాటు మార్చుకోండి", "अपने शुल्क, समय और उपलब्धता बदलें", "கட்டணம், நேரம் & கிடைப்பைப் புதுப்பிக்கவும்", "ಬೆಲೆ, ಸಮಯ & ಲಭ್ಯತೆ ನವೀಕರಿಸಿ", "Actualiza tus precios y horarios"),
                lang = lang,
                onBack = onBack
            )
        } else {
            PartnerRegistrationTopBar(
                lang = lang,
                onBack = onBack,
                onHelp = { showHelpDialog = true }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!isEditMode) {
                PartnerRegistrationHeadingRow(lang = lang)
                SelectedPartnerTypeCard(partnerType = partnerType, lang = lang)
                PartnerRegistrationStepper(lang = lang)

                // Card 1: Personal & Professional Details
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = RegColors.White,
                    border = BorderStroke(1.dp, RegColors.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        PartnerSectionHeaderRow(
                            icon = Icons.Outlined.Person,
                            title = pt(lang, "Personal & Professional Details", "వ్యక్తిగత & వృత్తిపరమైన వివరాలు", "व्यक्तिगत और व्यावसायिक विवरण", "தனிப்பட்ட & தொழில்முறை விவரங்கள்", "ವೈಯಕ್ತಿಕ ಮತ್ತು ವೃತ್ತಿಪರ ವಿವರಗಳು", "Datos personales y profesionales"),
                            lang = lang,
                            badgeText = pt(lang, "Step 1 of 1", "దశ 1 / 1", "चरण 1 / 1", "படி 1 / 1", "ಹಂತ 1 / 1", "Paso 1 de 1")
                        )

                        PartnerProfilePhotoCard(
                            localPhotoUri = localPhotoUri,
                            existingPhotoUrl = existingPhotoUrl,
                            photoError = photoError,
                            lang = lang,
                            onLocalPhotoSelected = { localPhotoUri = it },
                            onClearExistingPhoto = { existingPhotoUrl = "" },
                            onPhotoError = { photoError = it }
                        )

                        PartnerTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = pt(lang, "Full Name *", "పూర్తి పేరు *", "पूरा नाम *", "முழுப் பெயர் *", "ಪೂರ್ಣ ಹೆಸರು *", "Nombre completo *"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Person,
                            testTag = "partner_owner_name_input"
                        )

                        PartnerTextField(
                            value = mobile,
                            onValueChange = {
                                mobile = it
                                mobileVerified = PartnerSecurityHelper.isPhoneCurrentlyVerified(it)
                            },
                            label = pt(lang, "Mobile Number *", "మొబైల్ నంబర్ *", "मोबाइल नंबर *", "மொபைல் எண் *", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ *", "Número móvil *"),
                            lang = lang,
                            keyboardType = KeyboardType.Phone,
                            trailingIcon = Icons.Outlined.Phone,
                            testTag = "partner_mobile_input"
                        )

                        PartnerMobileOtpSection(
                            mobile = mobile,
                            country = country,
                            isVerified = mobileVerified,
                            lang = lang,
                            onVerifiedChanged = { mobileVerified = it }
                        )

                        PartnerTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailVerified = PartnerSecurityHelper.isEmailCurrentlyVerified(it)
                            },
                            label = pt(lang, "Email Address *", "ఇమెయిల్ చిరునామా *", "ईमेल पता *", "மின்னஞ்சல் முகவரி *", "ಇಮೇಲ್ ವಿಳಾಸ *", "Correo electrónico *"),
                            lang = lang,
                            keyboardType = KeyboardType.Email,
                            trailingIcon = Icons.Outlined.Email,
                            testTag = "partner_email_input"
                        )

                        PartnerEmailVerifySection(
                            email = email,
                            isVerified = emailVerified,
                            lang = lang,
                            onVerifiedChanged = { emailVerified = it }
                        )

                        if (partnerType == PartnerType.DOCTOR) {
                            PartnerTextField(
                                value = qualification,
                                onValueChange = { qualification = it },
                                label = pt(lang, "Qualification *", "అర్హత *", "योग्यता *", "தகுதி *", "ವಿದ್ಯಾರ್ಹತೆ *", "Título *"),
                                lang = lang,
                                placeholder = "MBBS, MD",
                                trailingIcon = Icons.Outlined.School,
                                testTag = "doctor_qualification_input"
                            )
                            PartnerTextField(
                                value = speciality,
                                onValueChange = { speciality = it },
                                label = pt(lang, "Specialization *", "స్పెషలైజేషన్ *", "विशेषज्ञता *", "சிறப்பு *", "ವಿಶೇಷತೆ *", "Especialidad *"),
                                lang = lang,
                                placeholder = pt(lang, "Diabetologist, Cardiologist", "డయాబెటాలజిస్ట్", "मधुमेह विशेषज्ञ", "சர்க்கரை நோய் நிபுணர்", "ಮಧುಮೇಹ ತಜ್ಞರು", "Diabetólogo, Cardiólogo"),
                                trailingIcon = Icons.Outlined.MedicalServices,
                                testTag = "doctor_speciality_input"
                            )
                        }
                    }
                }
            }

            // Card 2: Clinic / Store / Lab & License Information (always shown; condensed in edit mode)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RegColors.White,
                border = BorderStroke(1.dp, RegColors.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.VerifiedUser,
                        title = licenseCardTitle,
                        lang = lang,
                        showTrailingCheck = !isEditMode
                    )

                    if (!isEditMode) {
                        when (partnerType) {
                            PartnerType.DOCTOR -> {
                                PartnerTextField(
                                    value = registrationNumber,
                                    onValueChange = { registrationNumber = it },
                                    label = pt(lang, "Registration / License No. *", "మెడికల్ రిజిస్ట్రేషన్ నంబర్ *", "मेडिकल पंजीकरण संख्या *", "மருத்துவப் பதிவு எண் *", "ವೈದ್ಯಕೀಯ ನೋಂದಣಿ ಸಂಖ್ಯೆ *", "N.º de registro médico *"),
                                    lang = lang,
                                    trailingIcon = Icons.Outlined.Description,
                                    testTag = "doctor_reg_no_input"
                                )
                            }
                            PartnerType.MEDICAL_STORE -> {
                                PartnerTextField(
                                    value = storeName,
                                    onValueChange = { storeName = it },
                                    label = pt(lang, "Store Name *", "స్టోర్ పేరు *", "स्टोर का नाम *", "மருந்தகப் பெயர் *", "ಸ್ಟೋರ್ ಹೆಸರು *", "Nombre de la farmacia *"),
                                    lang = lang,
                                    trailingIcon = Icons.Outlined.Storefront,
                                    testTag = "store_name_input"
                                )
                                PartnerTextField(
                                    value = drugLicenseNumber,
                                    onValueChange = { drugLicenseNumber = it },
                                    label = pt(lang, "Drug License Number *", "డ్రగ్ లైసెన్స్ నంబర్ *", "ड्रग लाइसेंस नंबर *", "மருந்து உரிம எண் *", "ಡ್ರಗ್ ಲೈಸೆನ್ಸ್ ಸಂಖ್ಯೆ *", "N.º de licencia *"),
                                    lang = lang,
                                    trailingIcon = Icons.Outlined.Description,
                                    testTag = "store_license_input"
                                )
                            }
                            PartnerType.DIAGNOSTIC_CENTER -> {
                                PartnerTextField(
                                    value = centerName,
                                    onValueChange = { centerName = it },
                                    label = pt(lang, "Center Name *", "సెంటర్ పేరు *", "केंद्र का नाम *", "மையத்தின் பெயர் *", "ಕೇಂದ್ರದ ಹೆಸರು *", "Nombre del centro *"),
                                    lang = lang,
                                    trailingIcon = Icons.Outlined.Science,
                                    testTag = "lab_name_input"
                                )
                                PartnerTextField(
                                    value = labRegNumber,
                                    onValueChange = { labRegNumber = it },
                                    label = pt(lang, "Lab Registration Number *", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ *", "लैब पंजीकरण संख्या *", "ஆய்வக பதிவு எண் *", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆ *", "N.º de registro *"),
                                    lang = lang,
                                    trailingIcon = Icons.Outlined.Description,
                                    testTag = "lab_reg_no_input"
                                )
                            }
                        }

                        PartnerCountryDropdown(country, { country = it }, lang)

                        PartnerTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = pt(lang, "City *", "నగరం *", "शहर *", "நகரம் *", "ನಗರ *", "Ciudad *"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            testTag = "partner_city_input"
                        )

                        PartnerTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = pt(lang, "Full Address *", "పూర్తి చిరునామా *", "पूरा पता *", "முழு முகவரி *", "ಪೂರ್ಣ ವಿಳಾಸ *", "Dirección completa *"),
                            lang = lang,
                            singleLine = false,
                            maxLines = 3,
                            trailingIcon = Icons.Outlined.LocationOn,
                            testTag = "partner_address_input"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PartnerTextField(
                            value = openingTime,
                            onValueChange = { openingTime = it },
                            label = pt(lang, "Opening Time *", "తెరిచే సమయం *", "खुलने का समय *", "திறக்கும் நேரம் *", "ತೆರೆಯುವ ಸಮಯ *", "Apertura *"),
                            lang = lang,
                            placeholder = "09:00 AM",
                            trailingIcon = Icons.Outlined.Schedule,
                            modifier = Modifier.weight(1f),
                            testTag = "partner_open_time_input"
                        )
                        PartnerTextField(
                            value = closingTime,
                            onValueChange = { closingTime = it },
                            label = pt(lang, "Closing Time *", "మూసే సమయం *", "बंद होने का समय *", "மூடும் நேரம் *", "ಮುಚ್ಚುವ ಸಮಯ *", "Cierre *"),
                            lang = lang,
                            placeholder = "08:00 PM",
                            trailingIcon = Icons.Outlined.Schedule,
                            modifier = Modifier.weight(1f),
                            testTag = "partner_close_time_input"
                        )
                    }

                    PartnerYesNoToggle(homeServiceLabel, homeService, { homeService = it }, lang, testTagPrefix = "partner_home_service")

                    when (partnerType) {
                        PartnerType.DOCTOR -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PartnerTextField(
                                    value = clinicFeeText,
                                    onValueChange = { clinicFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Clinic Fee ($currSym) *", "క్లినిక్ ఫీజు ($currSym) *", "क्लिनिक शुल्क ($currSym) *", "நேரடி கட்டணம் ($currSym) *", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ ($currSym) *", "Clínica ($currSym) *"),
                                    lang = lang,
                                    keyboardType = KeyboardType.Decimal,
                                    trailingIcon = Icons.Outlined.Payments,
                                    modifier = Modifier.weight(1f),
                                    testTag = "doctor_clinic_fee_input"
                                )
                                PartnerTextField(
                                    value = videoFeeText,
                                    onValueChange = { videoFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Video Fee ($currSym) *", "వీడియో ఫీజు ($currSym) *", "वीडियो शुल्क ($currSym) *", "வீடியோ கட்டணம் ($currSym) *", "ವೀಡಿಯೊ ಶುಲ್ಕ ($currSym) *", "Video ($currSym) *"),
                                    lang = lang,
                                    keyboardType = KeyboardType.Decimal,
                                    trailingIcon = Icons.Outlined.Payments,
                                    modifier = Modifier.weight(1f),
                                    testTag = "doctor_video_fee_input"
                                )
                            }
                            PartnerTextField(
                                value = availableDays,
                                onValueChange = { availableDays = it },
                                label = pt(lang, "Available Days *", "అందుబాటులో ఉండే రోజులు *", "उपलब्ध दिन *", "கிடைக்கும் நாட்கள் *", "ಲಭ್ಯವಿರುವ ದಿನಗಳು *", "Días disponibles *"),
                                lang = lang,
                                placeholder = "Mon - Sat",
                                trailingIcon = Icons.Outlined.CalendarMonth,
                                testTag = "doctor_days_input"
                            )
                            PartnerTextField(
                                value = timeSlots,
                                onValueChange = { timeSlots = it },
                                label = pt(lang, "Time Slots *", "టైమ్ స్లాట్లు *", "समय स्लॉट *", "நேரங்கள் *", "ಸಮಯ ಸ್ಲಾಟ್‌ಗಳು *", "Horarios *"),
                                lang = lang,
                                placeholder = "09:30 AM, 11:30 AM, 05:00 PM",
                                singleLine = false,
                                maxLines = 2,
                                trailingIcon = Icons.Outlined.Schedule,
                                testTag = "doctor_slots_input"
                            )
                        }

                        PartnerType.MEDICAL_STORE -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PartnerTextField(
                                    value = deliveryChargeText,
                                    onValueChange = { deliveryChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Delivery Charge ($currSym)", "డెలివరీ ఛార్జ్ ($currSym)", "डिलीवरी शुल्क ($currSym)", "டெலிவரி கட்டணம் ($currSym)", "ಡೆಲಿವರಿ ಶುಲ್ಕ ($currSym)", "Envío ($currSym)"),
                                    lang = lang,
                                    keyboardType = KeyboardType.Decimal,
                                    trailingIcon = Icons.Outlined.Payments,
                                    modifier = Modifier.weight(1f),
                                    testTag = "store_delivery_charge_input"
                                )
                                PartnerTextField(
                                    value = minOrderAmountText,
                                    onValueChange = { minOrderAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Min Order ($currSym)", "కనీస ఆర్డర్ ($currSym)", "न्यूनतम ऑर्डर ($currSym)", "குறைந்தபட்சம் ($currSym)", "ಕನಿಷ್ಠ ಆರ್ಡರ್ ($currSym)", "Pedido mín. ($currSym)"),
                                    lang = lang,
                                    keyboardType = KeyboardType.Decimal,
                                    trailingIcon = Icons.Outlined.Payments,
                                    modifier = Modifier.weight(1f),
                                    testTag = "store_min_order_input"
                                )
                            }
                            PartnerYesNoToggle(
                                label = pt(lang, "Accept Prescription Upload Orders?", "ప్రిస్క్రిప్షన్ అప్‌లోడ్ ఆర్డర్లు తీసుకుంటారా?", "क्या पर्चे वाले ऑर्डर स्वीकार करते हैं?", "மருந்துச் சீட்டு ஆர்டர்களை ஏற்பீர்களா?", "ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್ ಆರ್ಡರ್ ಸ್ವೀಕರಿಸುತ್ತೀರಾ?", "¿Aceptas pedidos con receta?"),
                                value = acceptsPrescription,
                                onValueChange = { acceptsPrescription = it },
                                lang = lang,
                                testTagPrefix = "store_prescription"
                            )
                        }

                        PartnerType.DIAGNOSTIC_CENTER -> {
                            PartnerTextField(
                                value = collectionChargeText,
                                onValueChange = { collectionChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = pt(lang, "Home Collection Charge ($currSym)", "హోమ్ కలెక్షన్ ఛార్జ్ ($currSym)", "होम संग्रह शुल्क ($currSym)", "வீட்டு சேகரிப்புக் கட்டணம் ($currSym)", "ಮನೆ ಸಂಗ್ರಹ ಶುಲ್ಕ ($currSym)", "Toma a domicilio ($currSym)"),
                                lang = lang,
                                keyboardType = KeyboardType.Decimal,
                                trailingIcon = Icons.Outlined.Payments,
                                testTag = "lab_collection_charge_input"
                            )
                            HorizontalDivider(color = RegColors.Border)
                            Text(
                                text = pt(lang, "Tests List with Prices", "పరీక్షలు & ధరల జాబితా", "जांच और शुल्क सूची", "சோதனைகள் & கட்டணப் பட்டியல்", "ಪರೀಕ್ಷೆಗಳು ಮತ್ತು ಬೆಲೆ ಪಟ್ಟಿ", "Lista de pruebas y precios"),
                                style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RegColors.DarkGreen)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                                PartnerTextField(newTestName, { newTestName = it }, pt(lang, "Test Name", "పరీక్ష పేరు", "जांच का नाम", "சோதனைப் பெயர்", "ಪರೀಕ್ಷೆ ಹೆಸರು", "Prueba"), lang, placeholder = "HbA1c", modifier = Modifier.weight(1.4f), testTag = "lab_new_test_name_input")
                                PartnerTextField(newTestPrice, { newTestPrice = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Price ($currSym)", "ధర ($currSym)", "शुल्क ($currSym)", "கட்டணம் ($currSym)", "ಬೆಲೆ ($currSym)", "Precio ($currSym)"), lang, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(0.9f), testTag = "lab_new_test_price_input")
                            }
                            Button(
                                onClick = {
                                    val tName = newTestName.trim()
                                    val tPrice = newTestPrice.trim().toDoubleOrNull()
                                    if (tName.isNotEmpty() && tPrice != null && tPrice >= 0.0) {
                                        testsList.add(LabTestPrice(name = tName, price = tPrice))
                                        newTestName = ""
                                        newTestPrice = ""
                                        errorMsg = null
                                    } else {
                                        errorMsg = pt(lang, "Enter both test name and valid price.", "పరీక్ష పేరు మరియు సరైన ధర రెండూ నమోదు చేయండి.", "जांच का नाम और मान्य शुल्क दोनों दर्ज करें।", "சோதனைப் பெயர் மற்றும் கட்டணத்தை உள்ளிடவும்.", "ಪರೀಕ್ಷೆ ಹೆಸರು ಮತ್ತು ಸರಿಯಾದ ಬೆಲೆ ನಮೂದಿಸಿ.", "Ingresa el nombre y un precio válido.")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RegColors.Orange, contentColor = RegColors.White),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("lab_add_test_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = pt(lang, "Add Test", "పరీక్ష జోడించండి", "जांच जोड़ें", "சோதனை சேர்", "ಪರೀಕ್ಷೆ ಸೇರಿಸಿ", "Agregar prueba"),
                                    style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RegColors.White)
                                )
                            }

                            if (testsList.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    testsList.forEachIndexed { idx, test ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = RegColors.Cream,
                                            border = BorderStroke(1.dp, RegColors.Border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = test.name,
                                                    style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = RegColors.DarkGreen),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "$currSym${if (test.price % 1.0 == 0.0) test.price.toLong() else test.price}",
                                                    style = partnerTextStyle(AppLanguage.EN, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RegColors.Orange)
                                                )
                                                IconButton(onClick = { if (idx in testsList.indices) testsList.removeAt(idx) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = pt(lang, "Remove", "తొలగించు", "हटाएं", "நீக்கு", "ತೆಗೆದುಹಾಕಿ", "Eliminar"),
                                                        tint = RegColors.DarkGreen
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!isEditMode) {
                        PartnerLicenseVerificationBanner(lang = lang)
                    }
                }
            }

            if (!isEditMode) {
                val docHeading = when (partnerType) {
                    PartnerType.DOCTOR -> pt(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్", "दस्तावेज़ अपलोड करें", "ஆவணங்களைப் பதிவேற்றவும்", "ದಾಖಲೆಗಳನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ", "Subir documentos")
                    PartnerType.MEDICAL_STORE -> pt(lang, "Upload Drug License", "డ్రగ్ లైసెన్స్ అప్‌లోడ్", "ड्रग लाइसेंस अपलोड करें", "மருந்து உரிமம் பதிவேற்று", "ಡ್ರಗ್ ಲೈಸೆನ್ಸ್ ಅಪ್‌ಲೋಡ್", "Subir licencia")
                    PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Upload Lab License", "ల్యాబ్ లైసెన్స్ అప్‌లోడ్", "लैब लाइसेंस अपलोड करें", "ஆய்வக உரிமம் பதிவேற்று", "ಲ್ಯಾಬ್ ಲೈಸೆನ್ಸ್ ಅಪ್‌ಲೋಡ್", "Subir registro lab")
                }
                PartnerLicenseDocumentCard(
                    heading = docHeading,
                    selectedFileName = licenseDocName,
                    docError = licenseDocError,
                    lang = lang,
                    onDocumentSelected = { uri, displayName, mimeType ->
                        localLicenseDocUri = uri
                        licenseDocName = displayName
                        licenseDocMimeType = mimeType
                        licenseDocError = null
                    },
                    onClearDocument = {
                        localLicenseDocUri = null
                        licenseDocName = null
                        licenseDocError = null
                    },
                    onError = { licenseDocError = it }
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RegColors.White,
                    border = BorderStroke(
                        width = if (termsAccepted) 1.4.dp else 1.2.dp,
                        color = if (termsAccepted) RegColors.DarkGreen else RegColors.Orange
                    ),
                    modifier = Modifier.fillMaxWidth().clickable { termsAccepted = !termsAccepted }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = RegColors.DarkGreen,
                                uncheckedColor = RegColors.Orange,
                                checkmarkColor = RegColors.White
                            ),
                            modifier = Modifier.testTag("partner_terms_checkbox")
                        )
                        Text(
                            text = partnerTermsText(lang),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RegColors.DarkGreen,
                                lineHeight = 19.sp
                            ),
                            modifier = Modifier.padding(top = 10.dp, end = 10.dp)
                        )
                    }
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RegColors.SoftOrange,
                    border = BorderStroke(1.dp, RegColors.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = partnerTextStyle(lang, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RegColors.DarkGreen, lineHeight = 19.sp),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { submit() },
                enabled = !isSubmitting && (isEditMode || termsAccepted),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEditMode) RegColors.DarkGreen else RegColors.Orange,
                    contentColor = RegColors.White,
                    disabledContainerColor = (if (isEditMode) RegColors.DarkGreen else RegColors.Orange).copy(alpha = 0.42f),
                    disabledContentColor = RegColors.White.copy(alpha = 0.92f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("partner_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = RegColors.White, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isEditMode) {
                        pt(lang, "Save Changes", "మార్పులు సేవ్ చేయండి", "बदलाव सहेजें", "மாற்றங்களைச் சேமி", "ಬದಲಾವಣೆಗಳನ್ನು ಉಳಿಸಿ", "Guardar cambios")
                    } else {
                        pt(lang, "Submit for Approval", "ఆమోదం కోసం సమర్పించండి", "स्वीकृति के लिए जमा करें", "ஒப்புதலுக்குச் சமர்ப்பிக்கவும்", "ಅನುಮೋದನೆಗಾಗಿ ಸಲ್ಲಿಸಿ", "Enviar para aprobación")
                    },
                    style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RegColors.White)
                )
                if (!isEditMode && !isSubmitting) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(RegColors.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = RegColors.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (!isEditMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = RegColors.DarkGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = pt(
                            lang,
                            en = "Admin approval required • Usually within 24–48 hours",
                            te = "అడ్మిన్ ఆమోదం అవసరం • సాధారణంగా 24–48 గంటల్లో",
                            hi = "एडमिन स्वीकृति आवश्यक • आमतौर पर 24–48 घंटे में",
                            ta = "நிர்வாக ஒப்புதல் தேவை • பொதுவாக 24–48 மணி நேரத்தில்",
                            kn = "ಆಡ್ಮಿನ್ ಅನುಮೋದನೆ ಅಗತ್ಯ • ಸಾಮಾನ್ಯವಾಗಿ 24–48 ಗಂಟೆಗಳಲ್ಲಿ",
                            es = "Aprobación admin requerida • Normalmente en 24–48 horas"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = RegColors.Muted,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showHelpDialog) {
        PartnerRegistrationHelpDialog(
            lang = lang,
            onDismiss = { showHelpDialog = false }
        )
    }
}
