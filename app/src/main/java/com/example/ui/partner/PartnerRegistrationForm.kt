package com.example.ui.partner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.LabTestPrice
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerType
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.sahayam.EmPalette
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
    onSubmitted: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEditMode = editingDoctor != null || editingStore != null || editingLab != null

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
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currSym = partnerCurrencySymbol(country.code)

    val titleText = when (partnerType) {
        PartnerType.DOCTOR -> if (isEditMode) {
            pt(lang, "Edit Doctor Fees & Timings", "డాక్టర్ ఫీజులు & సమయాలు మార్చండి", "डॉक्टर शुल्क और समय बदलें", "மருத்துவர் கட்டணம் & நேரம்", "ವೈದ್ಯರ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ", "Editar tarifas y horarios")
        } else {
            pt(lang, "Doctor Registration", "డాక్టర్ నమోదు", "डॉक्टर पंजीकरण", "மருத்துவர் பதிவு", "ವೈದ್ಯರ ನೋಂದಣಿ", "Registro de médico")
        }
        PartnerType.MEDICAL_STORE -> if (isEditMode) {
            pt(lang, "Edit Store Charges & Timings", "స్టోర్ ఛార్జీలు & సమయాలు మార్చండి", "स्टोर शुल्क और समय बदलें", "மருந்தகக் கட்டணம் & நேரம்", "ಸ್ಟೋರ್ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ", "Editar farmacia y horarios")
        } else {
            pt(lang, "Medical Store Registration", "మెడికల్ స్టోర్ నమోదు", "मेडिकल स्टोर पंजीकरण", "மருந்தகப் பதிவு", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ನೋಂದಣಿ", "Registro de farmacia")
        }
        PartnerType.DIAGNOSTIC_CENTER -> if (isEditMode) {
            pt(lang, "Edit Lab Tests & Prices", "ల్యాబ్ పరీక్షలు & ధరలు మార్చండి", "लैब जांच और शुल्क बदलें", "ஆய்வக சோதனை & கட்டணம்", "ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆ ಮತ್ತು ಬೆಲೆ", "Editar pruebas y precios")
        } else {
            pt(lang, "Diagnostic Center Registration", "డయాగ్నస్టిక్ సెంటర్ నమోదు", "डायग्नोस्टिक सेंटर पंजीकरण", "பரிசோதனை மையப் பதிவு", "ಲ್ಯಾಬ್ ಕೇಂದ್ರ ನೋಂದಣಿ", "Registro de laboratorio")
        }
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
                            localPhotoUri = localPhotoUri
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
                            localPhotoUri = localPhotoUri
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
                            localPhotoUri = localPhotoUri
                        )
                    }
                }
            }
            isSubmitting = false
            result.onSuccess {
                Toast.makeText(
                    context,
                    if (isEditMode) {
                        pt(lang, "Updated successfully!", "విజయవంతంగా అప్‌డేట్ చేయబడింది!", "सफलतापूर्वक अपडेट हुआ!", "வெற்றிகரமாக புதுப்பிக்கப்பட்டது!", "ಯಶಸ್ವಿಯಾಗಿ ನವೀಕರಿಸಲಾಗಿದೆ!", "¡Actualizado correctamente!")
                    } else {
                        pt(lang, "Submitted! Status: Pending admin approval.", "సబ్మిట్ చేయబడింది! స్థితి: అడ్మిన్ ఆమోదం పెండింగ్‌లో ఉంది.", "जमा हो गया! स्थिति: एडमिन स्वीकृति लंबित है।", "சமர்ப்பிக்கப்பட்டது! நிலை: நிர்வாக ஒப்புதல் நிலுவையில்.", "ಸಲ್ಲಿಸಲಾಗಿದೆ! ಸ್ಥಿತಿ: ಆಡ್ಮಿನ್ ಅನುಮೋದನೆ ಬಾಕಿ.", "¡Enviado! Pendiente de aprobación.")
                    },
                    Toast.LENGTH_LONG
                ).show()
                onSubmitted()
            }.onFailure { err ->
                errorMsg = err.message ?: pt(lang, "Save failed. Try again.", "సేవ్ విఫలమైంది. మళ్లీ ప్రయత్నించండి.", "सहेजा नहीं जा सका। पुनः प्रयास करें।", "சேமிக்க முடியவில்லை. மீண்டும் முயற்சிக்கவும்.", "ಉಳಿಸಲು ವಿಫಲವಾಗಿದೆ. ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.", "Error al guardar. Inténtalo de nuevo.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .navigationBarsPadding()
            .testTag("partner_registration_form")
    ) {
        PartnerTopHeader(
            title = titleText,
            subtitle = if (isEditMode) {
                pt(lang, "Update your prices, timings & availability", "మీ ధరలు, సమయాలు & అందుబాటు మార్చుకోండి", "अपने शुल्क, समय और उपलब्धता बदलें", "கட்டணம், நேரம் & கிடைப்பைப் புதுப்பிக்கவும்", "ಬೆಲೆ, ಸಮಯ & ಲಭ್ಯತೆ ನವೀಕರಿಸಿ", "Actualiza tus precios y horarios")
            } else {
                pt(lang, "Saved as Pending until Admin approves", "అడ్మిన్ ఆమోదించే వరకు పెండింగ్‌గా ఉంటుంది", "एडमिन स्वीकृति तक लंबित रहेगा", "நிர்வாக ஒப்புதல் வரை நிலுவையில் இருக்கும்", "ಆಡ್ಮಿನ್ ಅನುಮೋದನೆಯವರೆಗೆ ಬಾಕಿಯಿರುತ್ತದೆ", "Queda pendiente hasta su aprobación")
            },
            lang = lang,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isEditMode) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = pt(lang, "Personal & Professional Details", "వ్యక్తిగత & వృత్తిపరమైన వివరాలు", "व्यक्तिगत और व्यावसायिक विवरण", "தனிப்பட்ட & தொழில்முறை விவரங்கள்", "ವೈಯಕ್ತಿಕ ಮತ್ತು ವೃತ್ತಿಪರ ವಿವರಗಳು", "Datos personales y profesionales"),
                            style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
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
                        PartnerTextField(ownerName, { ownerName = it }, pt(lang, "Owner / Contact Person Name *", "యజమాని / కాంటాక్ట్ పేరు *", "मालिक / संपर्क व्यक्ति का नाम *", "உரிமையாளர் / தொடர்பு பெயர் *", "ಮಾಲೀಕರು / ಸಂಪರ್ಕ ಹೆಸರು *", "Nombre del responsable *"), lang, testTag = "partner_owner_name_input")
                        PartnerTextField(mobile, { mobile = it }, pt(lang, "Mobile Number *", "మొబైల్ నంబర్ *", "मोबाइल नंबर *", "மொபைல் எண் *", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ *", "Número móvil *"), lang, keyboardType = KeyboardType.Phone, testTag = "partner_mobile_input")
                        PartnerTextField(email, { email = it }, pt(lang, "Email *", "ఇమెయిల్ *", "ईमेल *", "மின்னஞ்சல் *", "ಇಮೇಲ್ *", "Correo electrónico *"), lang, keyboardType = KeyboardType.Email, testTag = "partner_email_input")
                        PartnerCountryDropdown(country, { country = it }, lang)
                        PartnerTextField(city, { city = it }, pt(lang, "City *", "నగరం *", "शहर *", "நகரம் *", "ನಗರ *", "Ciudad *"), lang, testTag = "partner_city_input")
                        PartnerTextField(address, { address = it }, pt(lang, "Full Address *", "పూర్తి చిరునామా *", "पूरा पता *", "முழு முகவரி *", "ಪೂರ್ಣ ವಿಳಾಸ *", "Dirección completa *"), lang, singleLine = false, maxLines = 3, testTag = "partner_address_input")
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = pt(lang, "Timings & Home Service", "సమయాలు & హోమ్ సర్వీస్", "समय और होम सेवा", "நேரம் & வீட்டுச் சேவை", "ಸಮಯ & ಮನೆ ಸೇವೆ", "Horarios y domicilio"),
                        style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PartnerTextField(openingTime, { openingTime = it }, pt(lang, "Opening Time *", "తెరిచే సమయం *", "खुलने का समय *", "திறக்கும் நேரம் *", "ತೆರೆಯುವ ಸಮಯ *", "Apertura *"), lang, placeholder = "09:00 AM", modifier = Modifier.weight(1f), testTag = "partner_open_time_input")
                        PartnerTextField(closingTime, { closingTime = it }, pt(lang, "Closing Time *", "మూసే సమయం *", "बंद होने का समय *", "மூடும் நேரம் *", "ಮುಚ್ಚುವ ಸಮಯ *", "Cierre *"), lang, placeholder = "08:00 PM", modifier = Modifier.weight(1f), testTag = "partner_close_time_input")
                    }
                    PartnerYesNoToggle(homeServiceLabel, homeService, { homeService = it }, lang, testTagPrefix = "partner_home_service")
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (partnerType) {
                        PartnerType.DOCTOR -> {
                            Text(
                                text = pt(lang, "Doctor Details & Fees", "డాక్టర్ వివరాలు & ఫీజులు", "डॉक्टर विवरण और शुल्क", "மருத்துவர் விவரம் & கட்டணம்", "ವೈದ್ಯರ ವಿವರ ಮತ್ತು ಶುಲ್ಕ", "Datos y tarifas médicas"),
                                style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                            )
                            if (!isEditMode) {
                                PartnerTextField(speciality, { speciality = it }, pt(lang, "Speciality *", "స్పెషాలిటీ *", "विशेषज्ञता *", "சிறப்பு *", "ವಿಶೇಷತೆ *", "Especialidad *"), lang, placeholder = pt(lang, "Diabetologist, Cardiologist", "డయాబెటాలజిస్ట్", "मधुमेह विशेषज्ञ", "சர்க்கரை நோய் நிபுணர்", "ಮಧುಮೇಹ ತಜ್ಞರು", "Diabetólogo, Cardiólogo"), testTag = "doctor_speciality_input")
                                PartnerTextField(qualification, { qualification = it }, pt(lang, "Qualification *", "అర్హత *", "योग्यता *", "தகுதி *", "ವಿದ್ಯಾರ್ಹತೆ *", "Título *"), lang, placeholder = "MBBS, MD", testTag = "doctor_qualification_input")
                                PartnerTextField(registrationNumber, { registrationNumber = it }, pt(lang, "Medical Registration Number *", "మెడికల్ రిజిస్ట్రేషన్ నంబర్ *", "मेडिकल पंजीकरण संख्या *", "மருத்துவப் பதிவு எண் *", "ವೈದ್ಯಕೀಯ ನೋಂದಣಿ ಸಂಖ್ಯೆ *", "N.º de registro médico *"), lang, testTag = "doctor_reg_no_input")
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PartnerTextField(clinicFeeText, { clinicFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Clinic Fee ($currSym) *", "క్లినిక్ ఫీజు ($currSym) *", "क्लिनिक शुल्क ($currSym) *", "நேரடி கட்டணம் ($currSym) *", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ ($currSym) *", "Clínica ($currSym) *"), lang, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f), testTag = "doctor_clinic_fee_input")
                                PartnerTextField(videoFeeText, { videoFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Video Fee ($currSym) *", "వీడియో ఫీజు ($currSym) *", "वीडियो शुल्क ($currSym) *", "வீடியோ கட்டணம் ($currSym) *", "ವೀಡಿಯೊ ಶುಲ್ಕ ($currSym) *", "Video ($currSym) *"), lang, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f), testTag = "doctor_video_fee_input")
                            }
                            PartnerTextField(availableDays, { availableDays = it }, pt(lang, "Available Days *", "అందుబాటులో ఉండే రోజులు *", "उपलब्ध दिन *", "கிடைக்கும் நாட்கள் *", "ಲಭ್ಯವಿರುವ ದಿನಗಳು *", "Días disponibles *"), lang, placeholder = "Mon - Sat", testTag = "doctor_days_input")
                            PartnerTextField(timeSlots, { timeSlots = it }, pt(lang, "Time Slots *", "టైమ్ స్లాట్లు *", "समय स्लॉट *", "நேரங்கள் *", "ಸಮಯ ಸ್ಲಾಟ್‌ಗಳು *", "Horarios *"), lang, placeholder = "09:30 AM, 11:30 AM, 05:00 PM", singleLine = false, maxLines = 2, testTag = "doctor_slots_input")
                        }

                        PartnerType.MEDICAL_STORE -> {
                            Text(
                                text = pt(lang, "Medical Store Details", "మెడికల్ స్టోర్ వివరాలు", "मेडिकल स्टोर विवरण", "மருந்தக விவரங்கள்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ವಿವರಗಳು", "Datos de la farmacia"),
                                style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                            )
                            if (!isEditMode) {
                                PartnerTextField(storeName, { storeName = it }, pt(lang, "Store Name *", "స్టోర్ పేరు *", "स्टोर का नाम *", "மருந்தகப் பெயர் *", "ಸ್ಟೋರ್ ಹೆಸರು *", "Nombre de la farmacia *"), lang, testTag = "store_name_input")
                                PartnerTextField(drugLicenseNumber, { drugLicenseNumber = it }, pt(lang, "Drug License Number *", "డ్రగ్ లైసెన్స్ నంబర్ *", "ड्रग लाइसेंस नंबर *", "மருந்து உரிம எண் *", "ಡ್ರಗ್ ಲೈಸೆನ್ಸ್ ಸಂಖ್ಯೆ *", "N.º de licencia *"), lang, testTag = "store_license_input")
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PartnerTextField(deliveryChargeText, { deliveryChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Delivery Charge ($currSym)", "డెలివరీ ఛార్జ్ ($currSym)", "डिलीवरी शुल्क ($currSym)", "டெலிவரி கட்டணம் ($currSym)", "ಡೆಲಿವರಿ ಶುಲ್ಕ ($currSym)", "Envío ($currSym)"), lang, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f), testTag = "store_delivery_charge_input")
                                PartnerTextField(minOrderAmountText, { minOrderAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Min Order ($currSym)", "కనీస ఆర్డర్ ($currSym)", "न्यूनतम ऑर्डर ($currSym)", "குறைந்தபட்சம் ($currSym)", "ಕನಿಷ್ಠ ಆರ್ಡರ್ ($currSym)", "Pedido mín. ($currSym)"), lang, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f), testTag = "store_min_order_input")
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
                            Text(
                                text = pt(lang, "Diagnostic Center & Tests", "డయాగ్నస్టిక్ సెంటర్ & పరీక్షలు", "डायग्नोस्टिक सेंटर और जांच", "பரிசோதனை மையம் & சோதனைகள்", "ಲ್ಯಾಬ್ ಕೇಂದ್ರ & ಪರೀಕ್ಷೆಗಳು", "Centro y pruebas"),
                                style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                            )
                            if (!isEditMode) {
                                PartnerTextField(centerName, { centerName = it }, pt(lang, "Center Name *", "సెంటర్ పేరు *", "केंद्र का नाम *", "மையத்தின் பெயர் *", "ಕೇಂದ್ರದ ಹೆಸರು *", "Nombre del centro *"), lang, testTag = "lab_name_input")
                                PartnerTextField(labRegNumber, { labRegNumber = it }, pt(lang, "Lab Registration Number *", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ *", "लैब पंजीकरण संख्या *", "ஆய்வக பதிவு எண் *", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆ *", "N.º de registro *"), lang, testTag = "lab_reg_no_input")
                            }
                            PartnerTextField(collectionChargeText, { collectionChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } }, pt(lang, "Home Collection Charge ($currSym)", "హోమ్ కలెక్షన్ ఛార్జ్ ($currSym)", "होम संग्रह शुल्क ($currSym)", "வீட்டு சேகரிப்புக் கட்டணம் ($currSym)", "ಮನೆ ಸಂಗ್ರಹ ಶುಲ್ಕ ($currSym)", "Toma a domicilio ($currSym)"), lang, keyboardType = KeyboardType.Decimal, testTag = "lab_collection_charge_input")

                            HorizontalDivider(color = EmPalette.Border)

                            Text(
                                text = pt(lang, "Tests List with Prices", "పరీక్షలు & ధరల జాబితా", "जांच और शुल्क सूची", "சோதனைகள் & கட்டணப் பட்டியல்", "ಪರೀಕ್ಷೆಗಳು ಮತ್ತು ಬೆಲೆ ಪಟ್ಟಿ", "Lista de pruebas y precios"),
                                style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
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
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("lab_add_test_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = pt(lang, "Add Test", "పరీక్ష జోడించండి", "जांच जोड़ें", "சோதனை சேர்", "ಪರೀಕ್ಷೆ ಸೇರಿಸಿ", "Agregar prueba"),
                                    style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmPalette.White)
                                )
                            }

                            if (testsList.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    testsList.forEachIndexed { idx, test ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = EmPalette.MintBg,
                                            border = BorderStroke(1.dp, EmPalette.Border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = test.name,
                                                    style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = EmPalette.Deep),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "$currSym${if (test.price % 1.0 == 0.0) test.price.toLong() else test.price}",
                                                    style = partnerTextStyle(AppLanguage.EN, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange)
                                                )
                                                IconButton(onClick = { if (idx in testsList.indices) testsList.removeAt(idx) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = pt(lang, "Remove", "తొలగించు", "हटाएं", "நீக்கு", "ತೆಗೆದುಹಾಕಿ", "Eliminar"),
                                                        tint = EmPalette.Deep
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isEditMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.White,
                    border = BorderStroke(
                        width = if (termsAccepted) 1.5.dp else 1.2.dp,
                        color = if (termsAccepted) EmPalette.Deep else EmPalette.Orange
                    ),
                    modifier = Modifier.fillMaxWidth().clickable { termsAccepted = !termsAccepted }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmPalette.Deep,
                                uncheckedColor = EmPalette.Orange,
                                checkmarkColor = EmPalette.White
                            ),
                            modifier = Modifier.testTag("partner_terms_checkbox")
                        )
                        Text(
                            text = partnerTermsText(lang),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmPalette.Ink,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier.padding(top = 10.dp, end = 8.dp)
                        )
                    }
                }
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
                        style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Ink, lineHeight = 19.sp),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { submit() },
                enabled = !isSubmitting && (isEditMode || termsAccepted),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    disabledContainerColor = EmPalette.Deep.copy(alpha = 0.35f),
                    disabledContentColor = EmPalette.White.copy(alpha = 0.9f)
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("partner_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = EmPalette.White, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isEditMode) {
                        pt(lang, "Save Changes", "మార్పులు సేవ్ చేయండి", "बदलाव सहेजें", "மாற்றங்களைச் சேமி", "ಬದಲಾವಣೆಗಳನ್ನು ಉಳಿಸಿ", "Guardar cambios")
                    } else {
                        pt(lang, "Submit Registration", "నమోదు సబ్మిట్ చేయండి", "पंजीकरण जमा करें", "பதிவைச் சமர்ப்பிக்கவும்", "ನೋಂದಣಿ ಸಲ್ಲಿಸಿ", "Enviar registro")
                    },
                    style = partnerTextStyle(lang, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
