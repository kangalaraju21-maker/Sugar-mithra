package com.example.ui.partner

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.layout.ContentScale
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
import coil.compose.SubcomposeAsyncImage
import com.example.firebase.DocumentPrepareResult
import com.example.firebase.DuplicatePartnerFieldException
import com.example.firebase.PartnerPhotoHelper
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerSecurityHelper
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.PhotoPrepareResult
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Medical Store Partner Registration screen aligned 1:1 with VelaCare's locked app-wide
 * theme (EmPalette), crystal-clear typography (partnerTextStyle matching Type.kt),
 * and pure single-language copy across all 6 app languages (EN, TE, HI, TA, KN, ES).
 */
@Composable
fun MedicalStorePartnerRegistrationScreen(
    lang: AppLanguage,
    defaultCountry: CountryMode,
    repository: PartnerRepository,
    onBack: () -> Unit,
    onSubmitted: (PartnerSubmissionResult) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val daysOptions = remember(lang) { partnerDaysOptions(lang, includeWeekendsOnly = false, include247 = true) }
    val authorityOptions = remember(lang) { storeAuthorityOptions(lang) }

    // ALL fields open EMPTY with localized placeholders only (no demo values).
    var ownerName by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var storeAddress by remember { mutableStateOf("") }
    var country by remember { mutableStateOf(defaultCountry) }
    var city by remember { mutableStateOf("") }
    var storeDays by remember { mutableStateOf("") }
    var storeTimeRange by remember { mutableStateOf("") }

    var drugLicenseNo by remember { mutableStateOf("") }
    var licenseValidity by remember { mutableStateOf("") }
    var drugAuthority by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }

    var homeDeliveryAvailable by remember { mutableStateOf(true) }
    var deliveryChargeText by remember { mutableStateOf("") }
    var minOrderAmountText by remember { mutableStateOf("") }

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
    var showTermsDialog by remember { mutableStateOf(false) }
    var showVerifyDialog by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currencySymbol = partnerCurrencySymbol(country.code)

    fun openValidityDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                licenseValidity = SimpleDateFormat("dd MMM yyyy", Locale.US).format(picked.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun parseTimings(raw: String): Pair<String, String> {
        val cleaned = raw.trim()
        val parts = cleaned.split("-", "–", "to").map { it.trim() }.filter { it.isNotEmpty() }
        return if (parts.size >= 2) {
            parts[0].take(20) to parts[1].take(20)
        } else {
            val fallback = cleaned.ifBlank { "09:00 AM" }.take(20)
            fallback to fallback
        }
    }

    fun executeFirestoreSave() {
        val dCharge = if (homeDeliveryAvailable) deliveryChargeText.trim().toDoubleOrNull() ?: 0.0 else 0.0
        val minOrder = if (homeDeliveryAvailable) minOrderAmountText.trim().toDoubleOrNull() ?: 0.0 else 0.0
        val (openTime, closeTime) = parseTimings(storeTimeRange)

        isSubmitting = true
        errorMsg = null
        scope.launch {
            val result = repository.registerMedicalStore(
                ownerName = ownerName.trim(),
                mobile = mobile.trim(),
                email = email.trim(),
                country = country,
                city = city.trim(),
                address = storeAddress.trim(),
                openingTime = openTime,
                closingTime = closeTime,
                homeService = homeDeliveryAvailable,
                termsAccepted = termsAccepted,
                storeName = storeName.trim(),
                drugLicenseNumber = drugLicenseNo.trim(),
                deliveryCharge = dCharge,
                minOrderAmount = minOrder,
                acceptsPrescription = true,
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
                            "A store is already registered with this drug license number.",
                            "ఈ డ్రగ్ లైసెన్స్ నంబర్‌తో స్టోర్ ఇప్పటికే నమోదు అయింది.",
                            "इस ड्रग लाइसेंस नंबर से एक स्टोर पहले ही पंजीकृत है।",
                            "இந்த மருந்து உரிம எண்ணுடன் மருந்தகம் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளது.",
                            "ಈ ಔಷಧ ಪರವಾನಗಿ ಸಂಖ್ಯೆಯೊಂದಿಗೆ ಅಂಗಡಿ ಈಗಾಗಲೇ ನೋಂದಾಯಿತವಾಗಿದೆ.",
                            "Ya existe una farmacia registrada con este número de licencia."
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
                        "Error al enviar. Inténtalo de nuevo."
                    )
                }
            }
        }
    }

    fun onSubmitClick() {
        if (isSubmitting) return
        errorMsg = null

        when {
            ownerName.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter owner name.", "యజమాని పేరు నమోదు చేయండి.", "कृपया मालिक का नाम दर्ज करें।", "உரிமையாளர் பெயரை உள்ளிடவும்.", "ಮಾಲೀಕರ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre del propietario.")
                return
            }
            storeName.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter store name.", "స్టోర్ పేరు నమోదు చేయండి.", "कृपया स्टोर का नाम दर्ज करें।", "மருந்தகப் பெயரை உள்ளிடவும்.", "ಅಂಗಡಿ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre de la farmacia.")
                return
            }
            mobile.trim().length < 6 -> {
                errorMsg = pt(lang, "Please enter a valid mobile number.", "సరైన మొబైల్ నంబర్ నమోదు చేయండి.", "कृपया मान्य मोबाइल नंबर दर्ज करें।", "சரியான மொபைல் எண்ணை உள்ளிடவும்.", "ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa un número móvil válido.")
                return
            }
            !email.trim().contains("@") || email.trim().length < 5 -> {
                errorMsg = pt(lang, "Please enter a valid email address.", "సరైన ఇమెయిల్ చిరునామా నమోదు చేయండి.", "कृपया मान्य ईमेल पता दर्ज करें।", "சரியான மின்னஞ்சலை உள்ளிடவும்.", "ಸರಿಯಾದ ಇಮೇಲ್ ವಿಳಾಸ ನಮೂದಿಸಿ.", "Ingresa un correo electrónico válido.")
                return
            }
            storeAddress.trim().length < 4 -> {
                errorMsg = pt(lang, "Please enter full store address.", "పూర్తి స్టోర్ చిరునామా నమోదు చేయండి.", "कृपया पूरा स्टोर पता दर्ज करें।", "முழு மருந்தக முகவரியை உள்ளிடவும்.", "ಪೂರ್ಣ ಅಂಗಡಿ ವಿಳಾಸ ನಮೂದಿಸಿ.", "Ingresa la dirección completa de la farmacia.")
                return
            }
            city.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter city name.", "నగరం పేరు నమోదు చేయండి.", "कृपया शहर का नाम दर्ज करें।", "நகரத்தின் பெயரை உள்ளிடவும்.", "ನಗರದ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre de la ciudad.")
                return
            }
            storeDays.trim().isEmpty() || storeTimeRange.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please enter store days and timings.", "స్టోర్ రోజులు మరియు సమయాలు నమోదు చేయండి.", "कृपया स्टोर के दिन और समय दर्ज करें।", "மருந்தக நாட்கள் மற்றும் நேரத்தை உள்ளிடவும்.", "ಅಂಗಡಿ ದಿನಗಳು ಮತ್ತು ಸಮಯವನ್ನು ನಮೂದಿಸಿ.", "Ingresa los días y el horario de la farmacia.")
                return
            }
            drugLicenseNo.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter drug license number.", "డ్రగ్ లైసెన్స్ నంబర్ నమోదు చేయండి.", "कृपया ड्रग लाइसेंस नंबर दर्ज करें।", "மருந்து உரிம எண்ணை உள்ளிடவும்.", "ಔಷಧ ಪರವಾನಗಿ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa el número de licencia sanitaria.")
                return
            }
            licenseValidity.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select license validity date.", "లైసెన్స్ గడువు తేదీని ఎంచుకోండి.", "कृपया लाइसेंस वैधता तिथि चुनें।", "உரிம செல்லுபடியாகும் தேதியைத் தேர்ந்தெடுக்கவும்.", "ಪರವಾನಗಿ ಅವಧಿ ದಿನಾಂಕವನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona la fecha de validez de la licencia.")
                return
            }
            drugAuthority.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select State Drug Authority.", "స్టేట్ డ్రగ్ అథారిటీని ఎంచుకోండి.", "कृपया राज्य औषधि प्राधिकरण चुनें।", "மாநில மருந்து ஆணையத்தைத் தேர்ந்தெடுக்கவும்.", "ರಾಜ್ಯ ಔಷಧ ಪ್ರಾಧಿಕಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona la autoridad farmacéutica.")
                return
            }
            homeDeliveryAvailable && (deliveryChargeText.trim().toDoubleOrNull() == null || deliveryChargeText.trim().toDouble() < 0) -> {
                errorMsg = pt(lang, "Please enter valid delivery charge.", "సరైన డెలివరీ ఛార్జ్ నమోదు చేయండి.", "कृपया मान्य डिलीवरी शुल्क दर्ज करें।", "சரியான டெலிவரி கட்டணத்தை உள்ளிடவும்.", "ಸರಿಯಾದ ವಿತರಣಾ ಶುಲ್ಕ ನಮೂದಿಸಿ.", "Ingresa un costo de entrega válido.")
                return
            }
            homeDeliveryAvailable && (minOrderAmountText.trim().toDoubleOrNull() == null || minOrderAmountText.trim().toDouble() < 0) -> {
                errorMsg = pt(lang, "Please enter valid minimum order amount.", "సరైన కనీస ఆర్డర్ మొత్తం నమోదు చేయండి.", "कृपया मान्य न्यूनतम ऑर्डर राशि दर्ज करें।", "சரியான குறைந்தபட்ச ஆர்டர் தொகையை உள்ளிடவும்.", "ಸರಿಯಾದ ಕನಿಷ್ಠ ಆರ್ಡರ್ ಮೊತ್ತ ನಮೂದಿಸಿ.", "Ingresa un monto mínimo de pedido válido.")
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = pt(lang, "Drug license document upload is compulsory.", "డ్రగ్ లైసెన్స్ డాక్యుమెంట్ అప్‌లోడ్ తప్పనిసరి.", "ड्रग लाइसेंस दस्तावेज़ अपलोड करना अनिवार्य है।", "மருந்து உரிம ஆவணப் பதிவேற்றம் கட்டாயம்.", "ಔಷಧ ಪರವಾನಗಿ ದಾಖಲೆ ಅಪ್‌ಲೋಡ್ ಕಡ್ಡಾಯ.", "Subir la licencia sanitaria es obligatorio.")
                return
            }
            !termsAccepted -> {
                errorMsg = pt(lang, "Please agree to the VelaCare Partner Terms.", "దయచేసి VelaCare పార్ట్‌నర్ నిబంధనలను అంగీకరించండి.", "कृपया VelaCare पार्टनर शर्तों से सहमत हों।", "தயவுசெய்து VelaCare கூட்டாளர் விதிகளை ஏற்கவும்.", "ದಯವಿಟ್ಟು VelaCare ಪಾಲುದಾರ ನಿಯಮಗಳಿಗೆ ಒಪ್ಪಿಕೊಳ್ಳಿ.", "Acepta los términos de socio de VelaCare.")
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
            .testTag("medical_store_registration_screen")
    ) {
        // 1. App-consistent Top bar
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
            // 2. App-consistent Heading row
            PartnerRegistrationHeadingRow(lang = lang)

            // 3. White Selected Partner Type Card with Pharmacy Vector Illustration
            StoreSelectedTypeCard(lang = lang)

            // 4. App-consistent Step indicator row
            PartnerRegistrationStepper(lang = lang)

            // 5. White Card: "Store & Owner Details"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.Storefront,
                        title = pt(lang, "Store & Owner Details", "స్టోర్ & యజమాని వివరాలు", "स्टोर और मालिक का विवरण", "மருந்தகம் & உரிமையாளர் விவரம்", "ಅಂಗಡಿ & ಮಾಲೀಕರ ವಿವರಗಳು", "Datos de farmacia y titular"),
                        lang = lang,
                        badgeText = pt(lang, "Step 1 of 1", "దశ 1 / 1", "चरण 1 / 1", "படி 1 / 1", "ಹಂತ 1 / 1", "Paso 1 de 1")
                    )

                    StorePhotoPickerCard(
                        localPhotoUri = localPhotoUri,
                        photoError = photoError,
                        lang = lang,
                        onLocalPhotoSelected = { localPhotoUri = it },
                        onPhotoError = { photoError = it }
                    )

                    // Owner Name* | Store Name*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreTextField(
                            label = pt(lang, "Owner Name", "యజమాని పేరు", "मालिक का नाम", "உரிமையாளர் பெயர்", "ಮಾಲೀಕರ ಹೆಸರು", "Nombre del titular"),
                            required = true,
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            placeholder = pt(lang, "Enter owner name", "యజమాని పేరు", "मालिक का नाम", "உரிமையாளர் பெயர்", "ಮಾಲೀಕರ ಹೆಸರು", "Nombre del titular"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            testTag = "store_owner_name_input"
                        )
                        StoreTextField(
                            label = pt(lang, "Store Name", "స్టోర్ పేరు", "स्टोर का नाम", "மருந்தகப் பெயர்", "ಅಂಗಡಿ ಹೆಸರು", "Nombre de farmacia"),
                            required = true,
                            value = storeName,
                            onValueChange = { storeName = it },
                            placeholder = pt(lang, "Enter store name", "స్టోర్ పేరు", "स्टोर का नाम", "மருந்தகப் பெயர்", "ಅಂಗಡಿ ಹೆಸರು", "Nombre de farmacia"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Storefront,
                            modifier = Modifier.weight(1f),
                            testTag = "store_name_input"
                        )
                    }

                    // Mobile Number* | Email Address*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreTextField(
                            label = pt(lang, "Mobile Number", "మొబైల్ నంబర్", "मोबाइल नंबर", "மொபைல் எண்", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ", "Número móvil"),
                            required = true,
                            value = mobile,
                            onValueChange = {
                                mobile = it
                                mobileVerified = PartnerSecurityHelper.isPhoneCurrentlyVerified(it)
                            },
                            placeholder = "+${country.dialCode} " + pt(lang, "Mobile no.", "మొబైల్ నం.", "मोबाइल नं.", "எண்", "ಸಂಖ್ಯೆ", "Móvil"),
                            lang = lang,
                            keyboardType = KeyboardType.Phone,
                            trailingIcon = Icons.Outlined.Phone,
                            modifier = Modifier.weight(1f),
                            testTag = "store_mobile_input"
                        )
                        StoreTextField(
                            label = pt(lang, "Email Address", "ఇమెయిల్ చిరునామా", "ईमेल पता", "மின்னஞ்சல் முகவரி", "ಇಮೇಲ್ ವಿಳಾಸ", "Correo electrónico"),
                            required = true,
                            value = email,
                            onValueChange = {
                                email = it
                                emailVerified = PartnerSecurityHelper.isEmailCurrentlyVerified(it)
                            },
                            placeholder = "store@email.com",
                            lang = lang,
                            keyboardType = KeyboardType.Email,
                            trailingIcon = Icons.Outlined.Email,
                            modifier = Modifier.weight(1f),
                            testTag = "store_email_input"
                        )
                    }

                    // Store Address* full width
                    StoreTextField(
                        label = pt(lang, "Store Address", "స్టోర్ చిరునామా", "स्टोर का पता", "மருந்தக முகவரி", "ಅಂಗಡಿ ವಿಳಾಸ", "Dirección de la farmacia"),
                        required = true,
                        value = storeAddress,
                        onValueChange = { storeAddress = it },
                        placeholder = pt(
                            lang,
                            "Shop no., street, area & postal code",
                            "షాప్ నం., వీధి, ప్రాంతం & పిన్ కోడ్",
                            "दुकान सं., गली, क्षेत्र और पिन कोड",
                            "கடை எண், தெரு, பகுதி & அஞ்சல் குறியீடு",
                            "ಅಂಗಡಿ ಸಂ., ರಸ್ತೆ, ಪ್ರದೇಶ ಮತ್ತು ಪಿನ್ ಕೋಡ್",
                            "Local, calle, zona y código postal"
                        ),
                        lang = lang,
                        singleLine = false,
                        minHeightDp = 64,
                        trailingIcon = Icons.Outlined.LocationOn,
                        testTag = "store_address_input"
                    )

                    // Country* dropdown with flag | City*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreCountryDropdown(
                            selectedCountry = country,
                            onSelectCountry = { country = it },
                            lang = lang,
                            modifier = Modifier.weight(1f)
                        )
                        StoreTextField(
                            label = pt(lang, "City", "నగరం", "शहर", "நகரம்", "ನಗರ", "Ciudad"),
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = pt(lang, "Enter city", "నగరం పేరు", "शहर का नाम", "நகரம்", "ನಗರ", "Ciudad"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "store_city_input"
                        )
                    }

                    // Store Timings*: day dropdown and time
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StoreRequiredLabel(
                            text = pt(lang, "Store Timings", "స్టోర్ సమయాలు", "स्टोर का समय", "மருந்தக நேரம்", "ಅಂಗಡಿ ಸಮಯ", "Horario de atención"),
                            required = true,
                            lang = lang
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoreInlineDropdown(
                                selectedValue = storeDays,
                                placeholder = pt(lang, "Days", "రోజులు", "दिन", "நாட்கள்", "ದಿನಗಳು", "Días"),
                                options = daysOptions,
                                leadingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                onSelect = { storeDays = it },
                                modifier = Modifier.weight(0.45f),
                                testTag = "store_days_dropdown"
                            )
                            StoreInlineTextInput(
                                value = storeTimeRange,
                                onValueChange = { storeTimeRange = it },
                                placeholder = "9:00 AM - 10:00 PM",
                                trailingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                modifier = Modifier.weight(0.55f),
                                testTag = "store_timings_input"
                            )
                        }
                    }
                }
            }

            // 6. White Card: "Drug License Information"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.Shield,
                        title = pt(lang, "Drug License Information", "డ్రగ్ లైసెన్స్ వివరాలు", "ड्रग लाइसेंस जानकारी", "மருந்து உரிம விவரம்", "ಔಷಧ ಪರವಾನಗಿ ವಿವರಗಳು", "Información de licencia sanitaria"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    // Drug License No.* | License Validity* date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreTextField(
                            label = pt(lang, "Drug License No.", "డ్రగ్ లైసెన్స్ నం.", "ड्रग लाइसेंस नं.", "மருந்து உரிம எண்", "ಔಷಧ ಪರವಾನಗಿ ಸಂ.", "N.º de licencia"),
                            required = true,
                            value = drugLicenseNo,
                            onValueChange = { drugLicenseNo = it },
                            placeholder = pt(lang, "License number", "లైసెన్స్ నంబర్", "लाइसेंस नंबर", "உரிம எண்", "ಪರವಾನಗಿ ಸಂಖ್ಯೆ", "Número de licencia"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "store_license_input"
                        )
                        StoreDateField(
                            label = pt(lang, "License Validity", "లైసెన్స్ గడువు", "लाइसेंस वैधता", "உரிம செல்லுபடி", "ಪರವಾನಗಿ ಅವಧಿ", "Validez de licencia"),
                            required = true,
                            value = licenseValidity,
                            placeholder = pt(lang, "Select date", "తేదీ ఎంచుకోండి", "तिथि चुनें", "தேதி தேர்ந்தெடு", "ದಿನಾಂಕ ಆಯ್ಕೆ", "Elegir fecha"),
                            lang = lang,
                            onClick = { openValidityDatePicker() },
                            modifier = Modifier.weight(1f),
                            testTag = "store_license_validity_input"
                        )
                    }

                    // State Drug Authority* | GST Number (Optional)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreDropdownField(
                            label = pt(lang, "State Drug Authority", "స్టేట్ డ్రగ్ అథారిటీ", "राज्य औषधि प्राधिकरण", "மாநில மருந்து ஆணையம்", "ರಾಜ್ಯ ಔಷಧ ಪ್ರಾಧಿಕಾರ", "Autoridad farmacéutica"),
                            required = true,
                            selectedValue = drugAuthority,
                            placeholder = pt(lang, "Select authority", "అథారిటీ ఎంచుకోండి", "प्राधिकरण चुनें", "ஆணையம் தேர்ந்தெடு", "ಪ್ರಾಧಿಕಾರ ಆಯ್ಕೆ", "Elegir autoridad"),
                            options = authorityOptions,
                            lang = lang,
                            onSelect = { drugAuthority = it },
                            modifier = Modifier.weight(1f),
                            testTag = "store_authority_dropdown"
                        )
                        StoreTextField(
                            label = pt(lang, "GST Number (Optional)", "జీఎస్‌టీ నంబర్ (ఐచ్ఛికం)", "जीएसटी नंबर (वैकल्पिक)", "ஜிஎஸ்டி எண் (விருப்பம்)", "ಜಿಎಸ್‌ಟಿ ಸಂಖ್ಯೆ (ಐಚ್ಛಿಕ)", "N.º fiscal (opcional)"),
                            required = false,
                            value = gstNumber,
                            onValueChange = { gstNumber = it.uppercase() },
                            placeholder = pt(lang, "Enter GST number", "జీఎస్‌టీ నంబర్", "जीएसटी नंबर", "ஜிஎஸ்டி எண்", "ಜಿಎಸ್‌ಟಿ ಸಂಖ್ಯೆ", "Número fiscal"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "store_gst_input"
                        )
                    }

                    StoreMintNoteStrip(
                        icon = Icons.Rounded.VerifiedUser,
                        text = pt(
                            lang,
                            "Your drug license will be verified by our admin team before approval.",
                            "ఆమోదానికి ముందు మా అడ్మిన్ బృందం మీ డ్రగ్ లైసెన్స్‌ను ధృవీకరిస్తుంది.",
                            "स्वीकृति से पहले हमारी एडमिन टीम आपके ड्रग लाइसेंस की जांच करेगी।",
                            "ஒப்புதலுக்கு முன் எங்கள் நிர்வாகக் குழு உங்கள் மருந்து உரிமத்தைச் சரிபார்க்கும்.",
                            "ಅನುಮೋದನೆಯ ಮೊದಲು ನಮ್ಮ ಆಡ್ಮಿನ್ ತಂಡ ನಿಮ್ಮ ಔಷಧ ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                            "Nuestro equipo verificará tu licencia sanitaria antes de aprobarla."
                        ),
                        lang = lang
                    )
                }
            }

            // 7. White Card: "Home Delivery"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    PartnerSectionHeaderRow(
                        icon = Icons.Outlined.LocalShipping,
                        title = pt(lang, "Home Delivery", "హోమ్ డెలివరీ", "होम डिलीवरी", "வீட்டு விநியோகம்", "ಮನೆ ವಿತರಣೆ", "Entrega a domicilio"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StoreRequiredLabel(
                            text = pt(lang, "Home Delivery Available", "హోమ్ డెలివరీ ఉందా", "होम डिलीवरी उपलब्ध", "வீட்டு விநியோகம் உள்ளதா", "ಮನೆ ವಿತರಣೆ ಲಭ್ಯವಿದೆಯೇ", "Entrega a domicilio disponible"),
                            required = true,
                            lang = lang,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HomeDeliveryYesNoPill(
                            selectedYes = homeDeliveryAvailable,
                            lang = lang,
                            onSelect = { homeDeliveryAvailable = it }
                        )
                    }

                    // Show Delivery Charge* & Minimum Order Amount* ONLY when Yes is selected
                    AnimatedVisibility(visible = homeDeliveryAvailable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StoreTextField(
                                label = pt(
                                    lang,
                                    "Delivery Charge (${currencySymbol.trim()})",
                                    "డెలివరీ ఛార్జ్ (${currencySymbol.trim()})",
                                    "डिलीवरी शुल्क (${currencySymbol.trim()})",
                                    "டெலிவரி கட்டணம் (${currencySymbol.trim()})",
                                    "ವಿತರಣಾ ಶುಲ್ಕ (${currencySymbol.trim()})",
                                    "Costo de entrega (${currencySymbol.trim()})"
                                ),
                                required = true,
                                value = deliveryChargeText,
                                onValueChange = { deliveryChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                placeholder = "${currencySymbol}0",
                                lang = lang,
                                keyboardType = KeyboardType.Decimal,
                                trailingTextBadge = currencySymbol.trim(),
                                modifier = Modifier.weight(1f),
                                testTag = "store_delivery_charge_input"
                            )
                            StoreTextField(
                                label = pt(
                                    lang,
                                    "Minimum Order (${currencySymbol.trim()})",
                                    "కనీస ఆర్డర్ (${currencySymbol.trim()})",
                                    "न्यूनतम ऑर्डर (${currencySymbol.trim()})",
                                    "குறைந்தபட்ச ஆர்டர் (${currencySymbol.trim()})",
                                    "ಕನಿಷ್ಠ ಆರ್ಡರ್ (${currencySymbol.trim()})",
                                    "Pedido mínimo (${currencySymbol.trim()})"
                                ),
                                required = true,
                                value = minOrderAmountText,
                                onValueChange = { minOrderAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                placeholder = "${currencySymbol}0",
                                lang = lang,
                                keyboardType = KeyboardType.Decimal,
                                trailingTextBadge = currencySymbol.trim(),
                                modifier = Modifier.weight(1f),
                                testTag = "store_min_order_input"
                            )
                        }
                    }

                    StoreMintNoteStrip(
                        icon = Icons.Outlined.LocalShipping,
                        text = pt(
                            lang,
                            "Orders above the minimum amount qualify for home delivery.",
                            "కనీస ఆర్డర్ మొత్తానికి మించిన ఆర్డర్లు హోమ్ డెలివరీకి అర్హులు.",
                            "न्यूनतम राशि से अधिक के ऑर्डर होम डिलीवरी के योग्य हैं।",
                            "குறைந்தபட்ச தொகைக்கு மேல் உள்ள ஆர்டர்கள் வீட்டு விநியோகத்திற்கு தகுதியானவை.",
                            "ಕನಿಷ್ಠ ಮೊತ್ತಕ್ಕಿಂತ ಹೆಚ್ಚಿನ ಆರ್ಡರ್‌ಗಳು ಮನೆ ವಿತರಣೆಗೆ ಅರ್ಹವಾಗಿವೆ.",
                            "Los pedidos superiores al monto mínimo aplican para entrega."
                        ),
                        lang = lang
                    )
                }
            }

            // 8. White card row: Upload Documents
            StoreUploadDocumentsCard(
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

            // 9. Terms checkbox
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
                        uncheckedColor = EmPalette.Deep.copy(alpha = 0.55f),
                        checkmarkColor = EmPalette.White
                    ),
                    modifier = Modifier.testTag("store_terms_checkbox")
                )
                val termsPrefix = pt(lang, "I agree to the VelaCare ", "నేను VelaCare ", "मैं VelaCare ", "நான் VelaCare ", "ನಾನು VelaCare ", "Acepto los ")
                val termsLink = pt(lang, "Partner Terms", "పార్ట్‌నర్ నిబంధనలకు", "पार्टनर शर्तों", "கூட்டாளர் விதிகளை", "ಪಾಲುದಾರ ನಿಯಮಗಳಿಗೆ", "Términos de socio")
                val termsSuffix = pt(
                    lang,
                    " & verify that the details provided are correct.",
                    " అంగీకరిస్తున్నాను & ఇచ్చిన వివరాలు సరైనవని ధృవీకరిస్తున్నాను.",
                    " से सहमत हूँ और पुष्टि करता हूँ कि दिए गए विवरण सही हैं।",
                    " ஏற்கிறேன் மற்றும் வழங்கிய விவரங்கள் சரியானவை என உறுதிப்படுத்துகிறேன்.",
                    " ಒಪ್ಪುತ್ತೇನೆ ಮತ್ತು ನೀಡಿದ ವಿವರಗಳು ಸರಿಯಾಗಿವೆ ಎಂದು ದೃಢೀಕರಿಸುತ್ತೇನೆ.",
                    " de VelaCare y confirmo que los datos son correctos."
                )
                Text(
                    text = buildAnnotatedString {
                        append(termsPrefix)
                        withStyle(
                            SpanStyle(
                                color = EmPalette.Deep,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(termsLink)
                        }
                        append(termsSuffix)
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
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 18.sp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // 10. Full-width orange Submit for Approval button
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
                    .testTag("store_submit_approval_button")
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
                    text = pt(lang, "Submit for Approval", "ఆమోదం కోసం సమర్పించండి", "स्वीकृति हेतु सबमिट करें", "ஒப்புதலுக்குச் சமர்ப்பிக்கவும்", "ಅನುಮೋದನೆಗಾಗಿ ಸಲ್ಲಿಸಿ", "Enviar para aprobación"),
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

            // 11. Footer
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
                        "I confirm that all store details, owner information, drug license number, validity date, delivery charges, and uploaded documents are accurate and genuine. VelaCare will verify my license before activating my store listing.",
                        "నేను ఇచ్చిన స్టోర్ వివరాలు, యజమాని వివరాలు, డ్రగ్ లైసెన్స్ నంబర్, గడువు తేదీ, డెలివరీ ఛార్జీలు మరియు అప్‌లోడ్ చేసిన డాక్యుమెంట్లు నిజమైనవి అని ధృవీకరిస్తున్నాను. ఆమోదానికి ముందు VelaCare నా లైసెన్స్‌ను పరిశీలిస్తుంది.",
                        "मैं पुष्टि करता हूँ कि दिए गए सभी स्टोर विवरण, मालिक जानकारी, ड्रग लाइसेंस नंबर, वैधता तिथि, डिलीवरी शुल्क और दस्तावेज़ सही हैं। सक्रिय करने से पहले VelaCare लाइसेंस की जांच करेगा।",
                        "நான் அளித்த மருந்தக விவரங்கள், உரிமையாளர் தகவல், மருந்து உரிம எண், செல்லுபடி தேதி, டெலிவரி கட்டணம் மற்றும் ஆவணங்கள் சரியானவை என உறுதிப்படுத்துகிறேன். செயல்பாட்டிற்கு முன் VelaCare உரிமத்தைச் சரிபார்க்கும்.",
                        "ನಾನು ನೀಡಿದ ಅಂಗಡಿ ವಿವರಗಳು, ಮಾಲೀಕರ ಮಾಹಿತಿ, ಔಷಧ ಪರವಾನಗಿ ಸಂಖ್ಯೆ, ಅವಧಿ ದಿನಾಂಕ, ವಿತರಣಾ ಶುಲ್ಕ ಮತ್ತು ದಾಖಲೆಗಳು ನಿಜವೆಂದು ದೃಢೀಕರಿಸುತ್ತೇನೆ. ಸಕ್ರಿಯಗೊಳಿಸುವ ಮೊದಲು VelaCare ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                        "Confirmo que todos los datos de la farmacia, titular, número de licencia sanitaria, vigencia, costos de entrega y documentos son reales. VelaCare verificará la licencia antes de activar el perfil."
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
                    pt(lang, "Quick Identity Verification", "గుర్తింపు ధృవీకరణ", "पहचान सत्यापन", "அடையாளச் சரிபார்ப்பு", "ಗುರುತು ಪರಿಶೀಲನೆ", "Verificación de identidad"),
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
                            "Please verify your mobile number via OTP and email before submitting your medical store.",
                            "మీ మెడికల్ స్టోర్ సబ్మిట్ చేయడానికి ముందు మొబైల్ OTP మరియు ఇమెయిల్ ధృవీకరించండి.",
                            "मेडिकल स्टोर सबमिट करने से पहले कृपया मोबाइल OTP और ईमेल सत्यापित करें।",
                            "மருந்தகத்தைச் சமர்ப்பிக்கும் முன் மொபைல் OTP மற்றும் மின்னஞ்சலைச் சரிபார்க்கவும்.",
                            "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಸಲ್ಲಿಸುವ ಮೊದಲು ಮೊಬೈಲ್ OTP ಮತ್ತು ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ.",
                            "Verifica tu móvil por OTP y correo antes de enviar tu farmacia."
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
private fun StoreSelectedTypeCard(lang: AppLanguage) {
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
                PharmacyStoreIllustration(modifier = Modifier.size(46.dp))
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
                        text = pt(lang, "SELECTED PARTNER TYPE", "ఎంచుకున్న పార్ట్‌నర్ రకం", "चयनित पार्टनर प्रकार", "தேர்ந்தெடுத்த வகை", "ಆಯ್ಕೆಮಾಡಿದ ಪಾಲುದಾರ ಪ್ರಕಾರ", "TIPO DE SOCIO"),
                        style = partnerTextStyle(
                            lang,
                            11.sp,
                            FontWeight.ExtraBold,
                            EmPalette.Orange,
                            lineHeight = 14.sp,
                            letterSpacing = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 0.5.sp else 0.sp
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pt(lang, "Medical Store", "మెడికల్ స్టోర్", "मेडिकल स्टोर", "மருந்தகம்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್", "Farmacia"),
                        style = partnerTextStyle(lang, 19.sp, FontWeight.ExtraBold, EmPalette.Deep, lineHeight = 24.sp),
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmPalette.CardPeach,
                        border = BorderStroke(0.6.dp, EmPalette.Orange.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = pt(lang, "For Stores & Pharmacies", "స్టోర్లు & ఫార్మసీలకు", "स्टोर और फार्मेसी हेतु", "மருந்தகங்கள் & கடைகளுக்கு", "ಅಂಗಡಿ & ಫಾರ್ಮಸಿಗಳಿಗೆ", "Para farmacias"),
                            style = partnerTextStyle(lang, 11.sp, FontWeight.Bold, EmPalette.Orange, lineHeight = 14.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = pt(
                        lang,
                        "Serve customers, manage orders & grow\nyour medicine business.",
                        "కస్టమర్లకు సేవ అందించండి, ఆర్డర్లు నిర్వహించండి\n& మీ మందుల వ్యాపారం పెంచుకోండి.",
                        "ग्राहकों की सेवा करें, ऑर्डर संभालें और\nअपना दवा व्यवसाय बढ़ाएं।",
                        "வாடிக்கையாளர்களுக்கு சேவை செய்து,\nமருந்து வணிகத்தை வளர்க்கவும்.",
                        "ಗ್ರಾಹಕರಿಗೆ ಸೇವೆ ನೀಡಿ, ಆರ್ಡರ್ ನಿರ್ವಹಿಸಿ\nಮತ್ತು ವ್ಯಾಪಾರ ಬೆಳೆಸಿ.",
                        "Atiende clientes, gestiona pedidos y\nhaz crecer tu farmacia."
                    ),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 16.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EmPalette.Mint),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(29.dp)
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
private fun PharmacyStoreIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val fillMint = EmPalette.Deep.copy(alpha = 0.14f)

        val awning = Path().apply {
            moveTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.34f)
            close()
        }
        drawPath(awning, color = fillMint)
        drawPath(awning, color = EmPalette.Deep, style = stroke)

        for (i in 1..3) {
            val x = w * (0.12f + i * 0.19f)
            drawLine(EmPalette.Deep, Offset(x, h * 0.14f), Offset(x, h * 0.34f), 1.6.dp.toPx())
        }

        drawRoundRect(fillMint, Offset(w * 0.16f, h * 0.38f), Size(w * 0.68f, h * 0.46f), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        drawRoundRect(EmPalette.Deep, Offset(w * 0.16f, h * 0.38f), Size(w * 0.68f, h * 0.46f), CornerRadius(4.dp.toPx(), 4.dp.toPx()), style = stroke)

        drawLine(EmPalette.Deep, Offset(w * 0.35f, h * 0.50f), Offset(w * 0.35f, h * 0.72f), 3.dp.toPx(), StrokeCap.Round)
        drawLine(EmPalette.Deep, Offset(w * 0.24f, h * 0.61f), Offset(w * 0.46f, h * 0.61f), 3.dp.toPx(), StrokeCap.Round)

        drawRect(EmPalette.Deep, Offset(w * 0.58f, h * 0.54f), Size(w * 0.14f, h * 0.22f), style = Stroke(width = 1.8.dp.toPx()))
        drawLine(EmPalette.Deep, Offset(w * 0.10f, h * 0.86f), Offset(w * 0.90f, h * 0.86f), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun StoreMintNoteStrip(icon: ImageVector, text: String, lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = EmPalette.Mint,
        border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Deep, lineHeight = 16.sp)
            )
        }
    }
}

@Composable
private fun HomeDeliveryYesNoPill(
    selectedYes: Boolean,
    lang: AppLanguage,
    onSelect: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border)
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onSelect(true) },
                shape = RoundedCornerShape(999.dp),
                color = if (selectedYes) EmPalette.Deep else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("store_home_delivery_yes")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = partnerYesNo(lang, true),
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, if (selectedYes) EmPalette.White else EmPalette.Deep, lineHeight = 15.sp)
                    )
                    if (selectedYes) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = EmPalette.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Surface(
                onClick = { onSelect(false) },
                shape = RoundedCornerShape(999.dp),
                color = if (!selectedYes) EmPalette.Deep else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("store_home_delivery_no")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = partnerYesNo(lang, false),
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, if (!selectedYes) EmPalette.White else EmPalette.Muted, lineHeight = 15.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StorePhotoPickerCard(
    localPhotoUri: Uri?,
    photoError: String?,
    lang: AppLanguage,
    onLocalPhotoSelected: (Uri?) -> Unit,
    onPhotoError: (String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSourceDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val tooLargeMsg = pt(
        lang,
        "Photo must be less than 5 MB",
        "ఫోటో 5 MB కంటే తక్కువ ఉండాలి",
        "फोटो 5 MB से कम होनी चाहिए",
        "புகைப்படம் 5 MB-க்கும் குறைவாக இருக்க வேண்டும்",
        "ಫೋಟೋ 5 MB ಗಿಂತ ಕಡಿಮೆ ಇರಬೇಕು",
        "La foto debe pesar menos de 5 MB"
    )
    val invalidMsg = pt(
        lang,
        "Unable to read this photo. Please try JPG or PNG.",
        "ఈ ఫోటోను చదవలేకపోయాము. దయచేసి JPG లేదా PNG ప్రయత్నించండి.",
        "यह फोटो पढ़ी नहीं जा सकी। कृपया JPG या PNG चुनें।",
        "இந்தப் புகைப்படத்தைப் படிக்க முடியவில்லை. JPG அல்லது PNG முயற்சிக்கவும்.",
        "ಈ ಫೋಟೋವನ್ನು ಓದಲಾಗಲಿಲ್ಲ. JPG ಅಥವಾ PNG ಪ್ರಯತ್ನಿಸಿ.",
        "No se pudo leer la foto. Usa JPG o PNG."
    )
    val cameraPermissionMsg = pt(
        lang,
        "Camera permission is required.",
        "కెమెరా అనుమతి అవసరం.",
        "कैमरा अनुमति आवश्यक है।",
        "கேமரா அனுமதி தேவை.",
        "ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.",
        "Se requiere permiso de cámara."
    )

    fun processUri(rawUri: Uri) {
        isProcessing = true
        onPhotoError(null)
        scope.launch {
            when (val res = PartnerPhotoHelper.validateAndSquareCrop(context, rawUri)) {
                is PhotoPrepareResult.Success -> onLocalPhotoSelected(res.croppedUri)
                PhotoPrepareResult.TooLarge -> onPhotoError(tooLargeMsg)
                PhotoPrepareResult.InvalidImage -> onPhotoError(invalidMsg)
            }
            isProcessing = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) processUri(uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val captured = pendingCameraUri
        pendingCameraUri = null
        if (ok && captured != null) processUri(captured)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onPhotoError(cameraPermissionMsg)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmPalette.Mint,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(72.dp)) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(EmPalette.White)
                            .clickable(enabled = !isProcessing) { showSourceDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val strokePx = 1.5.dp.toPx()
                            drawCircle(
                                color = if (localPhotoUri != null) EmPalette.Deep else EmPalette.Deep.copy(alpha = 0.42f),
                                radius = (size.minDimension - strokePx) / 2f,
                                style = Stroke(
                                    width = strokePx,
                                    pathEffect = if (localPhotoUri != null) null else PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                                )
                            )
                        }
                        if (isProcessing) {
                            CircularProgressIndicator(color = EmPalette.Deep, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                        } else if (localPhotoUri != null) {
                            SubcomposeAsyncImage(
                                model = localPhotoUri,
                                contentDescription = pt(lang, "Store photo preview", "స్టోర్ ఫోటో", "स्टोर फ़ोटो", "மருந்தகப் படம்", "ಅಂಗಡಿ ಫೋಟೋ", "Foto de farmacia"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = EmPalette.Deep.copy(alpha = 0.62f),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = (-1).dp, y = (-1).dp)
                            .clip(CircleShape)
                            .background(EmPalette.Deep)
                            .border(2.dp, EmPalette.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = EmPalette.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    if (localPhotoUri != null && !isProcessing) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-6).dp)
                                .minimumInteractiveComponentSize()
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Orange)
                                .clickable {
                                    onLocalPhotoSelected(null)
                                    onPhotoError(null)
                                }
                                .testTag("store_remove_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = pt(lang, "Remove photo", "ఫోటో తొలగించు", "फोटो हटाएं", "படத்தை நீக்கு", "ಫೋಟೋ ತೆಗೆಯಿರಿ", "Quitar foto"),
                                tint = EmPalette.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = pt(lang, "Add Store Photo", "స్టోర్ ఫోటో జోడించండి", "स्टोर फ़ोटो जोड़ें", "மருந்தகப் படம் சேர்க்கவும்", "ಅಂಗಡಿ ಫೋಟೋ ಸೇರಿಸಿ", "Añadir foto de farmacia"),
                        style = partnerTextStyle(lang, 15.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 19.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pt(lang, "Shown to customers after approval", "ఆమోదం తర్వాత కస్టమర్లకు కనిపిస్తుంది", "स्वीकृति के बाद ग्राहकों को दिखेगी", "ஒப்புதலுக்குப் பிறகு வாடிக்கையாளர்களுக்குக் காட்டப்படும்", "ಅನುಮೋದನೆಯ ನಂತರ ಗ್ರಾಹಕರಿಗೆ ಕಾಣಿಸುತ್ತದೆ", "Visible para clientes tras aprobar"),
                        style = partnerTextStyle(lang, 11.5.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Image, contentDescription = null, tint = EmPalette.Muted, modifier = Modifier.size(13.dp))
                        Text(
                            text = pt(lang, "JPG, PNG up to 5 MB", "JPG, PNG గరిష్టంగా 5 MB", "JPG, PNG अधिकतम 5 MB", "JPG, PNG அதிகபட்சம் 5 MB", "JPG, PNG ಗರಿಷ್ಠ 5 MB", "JPG, PNG hasta 5 MB"),
                            style = partnerTextStyle(lang, 11.sp, FontWeight.Normal, EmPalette.Muted, lineHeight = 14.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showSourceDialog = true },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, EmPalette.Deep),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = EmPalette.White,
                        contentColor = EmPalette.Deep
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("store_add_photo_button")
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (localPhotoUri != null) {
                            pt(lang, "Change Photo", "ఫోటో మార్చండి", "फोटो बदलें", "படத்தை மாற்று", "ಫೋಟೋ ಬದಲಿಸಿ", "Cambiar")
                        } else {
                            pt(lang, "Add Photo", "ఫోటో జోడించు", "फोटो जोड़ें", "படம் சேர்", "ಫೋಟೋ ಸೇರಿಸಿ", "Añadir")
                        },
                        style = partnerTextStyle(lang, 11.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 14.sp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        if (!photoError.isNullOrBlank()) {
            Text(photoError, style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Orange))
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    pt(lang, "Add Store Photo", "స్టోర్ ఫోటో ఎంచుకోండి", "स्टोर फ़ोटो चुनें", "மருந்தகப் படம் தேர்ந்தெடுக்கவும்", "ಅಂಗಡಿ ಫೋಟೋ ಆಯ್ಕೆಮಾಡಿ", "Elegir foto de farmacia"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            showSourceDialog = false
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
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = EmPalette.Deep)
                            Text(
                                pt(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి", "कैमरे से फोटो लें", "கேமராவில் புகைப்படம் எடுக்கவும்", "ಕ್ಯಾಮೆರಾದಿಂದ ಫೋಟೋ ತೆಗೆಯಿರಿ", "Tomar foto con la cámara"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            showSourceDialog = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EmPalette.Orange)
                            Text(
                                pt(lang, "Select from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి", "गैलरी से चुनें", "கேலரியில் இருந்து தேர்ந்தெடுக்கவும்", "ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ", "Seleccionar de la galería"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(
                        pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து செய்", "ರದ್ದುಮಾಡಿ", "Cancelar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                }
            }
        )
    }
}

@Composable
private fun StoreRequiredLabel(
    text: String,
    required: Boolean,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) {
                withStyle(SpanStyle(color = EmPalette.Orange, fontWeight = FontWeight.Bold)) {
                    append("*")
                }
            }
        },
        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 16.sp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun StoreTextField(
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
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(text = label, required = required, lang = lang)
        Surface(
            shape = RoundedCornerShape(10.dp),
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
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.72f), lineHeight = 18.sp),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = if (singleLine) 1 else 3,
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                        textStyle = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 18.sp),
                        cursorBrush = SolidColor(EmPalette.Orange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                    )
                }
                if (trailingTextBadge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, EmPalette.Deep.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = trailingTextBadge,
                            style = partnerTextStyle(AppLanguage.EN, 11.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 12.sp)
                        )
                    }
                } else if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = EmPalette.Muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreDateField(
    label: String,
    required: Boolean,
    value: String,
    placeholder: String,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(text = label, required = required, lang = lang)
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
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
                    text = value.ifEmpty { placeholder },
                    style = partnerTextStyle(
                        lang = if (value.isNotEmpty()) AppLanguage.EN else lang,
                        fontSize = 13.5.sp,
                        fontWeight = if (value.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                        color = if (value.isNotEmpty()) EmPalette.Ink else EmPalette.Muted.copy(alpha = 0.72f),
                        lineHeight = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = EmPalette.Muted, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StoreDropdownField(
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
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(text = label, required = required, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(10.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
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
                        text = displayText.ifEmpty { placeholder },
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.5.sp,
                            fontWeight = if (displayText.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                            color = if (displayText.isNotEmpty()) EmPalette.Ink else EmPalette.Muted.copy(alpha = 0.72f),
                            lineHeight = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(19.dp))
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
                                    if (option.value == selectedValue) EmPalette.Orange else EmPalette.Deep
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
private fun StoreCountryDropdown(
    selectedCountry: CountryMode,
    onSelectCountry: (CountryMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(
            text = pt(lang, "Country", "దేశం", "देश", "நாடு", "ದೇಶ", "País"),
            required = true,
            lang = lang
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(10.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .testTag("store_country_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = partnerCountryFlagEmoji(selectedCountry), fontSize = 15.sp)
                        Text(
                            text = partnerCountryShortName(selectedCountry, lang),
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 18.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(19.dp))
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = partnerCountryFlagEmoji(mode), fontSize = 15.sp)
                                Text(
                                    text = "${partnerCountryShortName(mode, lang)} (+${mode.dialCode})",
                                    style = partnerTextStyle(
                                        lang,
                                        13.5.sp,
                                        if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                        if (mode == selectedCountry) EmPalette.Orange else EmPalette.Deep
                                    )
                                )
                            }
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
private fun StoreInlineDropdown(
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
            onClick = { expanded = true },
            shape = RoundedCornerShape(10.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(leadingIcon, contentDescription = null, tint = EmPalette.Muted, modifier = Modifier.size(16.dp))
                    Text(
                        text = displayText.ifEmpty { placeholder },
                        style = partnerTextStyle(
                            lang,
                            13.sp,
                            if (displayText.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                            if (displayText.isNotEmpty()) EmPalette.Ink else EmPalette.Muted.copy(alpha = 0.72f),
                            lineHeight = 16.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(18.dp))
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
                                if (option.value == selectedValue) EmPalette.Orange else EmPalette.Deep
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

@Composable
private fun StoreInlineTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    trailingIcon: ImageVector,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = partnerTextStyle(lang, 13.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.72f), lineHeight = 16.sp),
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
            Spacer(modifier = Modifier.width(6.dp))
            Icon(trailingIcon, contentDescription = null, tint = EmPalette.Muted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun StoreUploadDocumentsCard(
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

    val tooLargeMsg = pt(
        lang,
        "File must be under 5 MB.",
        "ఫైల్ 5 MB లోపు ఉండాలి.",
        "फ़ाइल 5 MB से कम होनी चाहिए।",
        "கோப்பு 5 MB-க்கும் குறைவாக இருக்க வேண்டும்.",
        "ಫೈಲ್ 5 MB ಒಳಗೆ ಇರಬೇಕು.",
        "El archivo debe pesar menos de 5 MB."
    )
    val invalidMsg = pt(
        lang,
        "Please select a PDF, JPG, or PNG file.",
        "దయచేసి PDF, JPG లేదా PNG ఫైల్ ఎంచుకోండి.",
        "कृपया PDF, JPG या PNG फ़ाइल चुनें।",
        "PDF, JPG அல்லது PNG கோப்பைத் தேர்ந்தெடுக்கவும்.",
        "PDF, JPG ಅಥವಾ PNG ಫೈಲ್ ಆಯ್ಕೆಮಾಡಿ.",
        "Selecciona un archivo PDF, JPG o PNG."
    )
    val cameraPermissionMsg = pt(
        lang,
        "Camera permission required.",
        "కెమెరా అనుమతి అవసరం.",
        "कैमरा अनुमति आवश्यक है।",
        "கேமரா அனுமதி தேவை.",
        "ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.",
        "Se requiere permiso de cámara."
    )

    fun processDoc(uri: Uri) {
        isProcessing = true
        onError(null)
        scope.launch {
            when (val res = PartnerSecurityHelper.validateAndCopyDocument(context, uri)) {
                is DocumentPrepareResult.Success -> onDocumentSelected(res.localUri, res.displayName, res.mimeType)
                DocumentPrepareResult.TooLarge -> onError(tooLargeMsg)
                DocumentPrepareResult.InvalidDocument -> onError(invalidMsg)
            }
            isProcessing = false
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) processDoc(uri)
    }
    val imageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) processDoc(uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val captured = pendingCameraUri
        pendingCameraUri = null
        if (ok && captured != null) processDoc(captured)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onError(cameraPermissionMsg)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, if (selectedFileName != null) EmPalette.Deep.copy(alpha = 0.35f) else EmPalette.Border),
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
                        .background(EmPalette.CardPeach),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (selectedFileName != null) Icons.Rounded.Check else Icons.Outlined.UploadFile,
                        contentDescription = null,
                        tint = if (selectedFileName != null) EmPalette.Deep else EmPalette.Orange,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = pt(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్", "दस्तावेज़ अपलोड करें", "ஆவணங்களைப் பதிவேற்று", "ದಾಖಲೆಗಳನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ", "Subir documentos"),
                        style = partnerTextStyle(lang, 14.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedFileName ?: pt(
                            lang,
                            "Drug license, store photo, GST certificate (PDF, JPG up to 5 MB)",
                            "డ్రగ్ లైసెన్స్, స్టోర్ ఫోటో, జీఎస్‌టీ (PDF, JPG గరిష్టంగా 5 MB)",
                            "ड्रग लाइसेंस, स्टोर फ़ोटो, जीएसटी (PDF, JPG अधिकतम 5 MB)",
                            "மருந்து உரிமம், கடை படம், ஜிஎஸ்டி (PDF, JPG 5 MB வரை)",
                            "ಔಷಧ ಪರವಾನಗಿ, ಅಂಗಡಿ ಫೋಟೋ, ಜಿಎಸ್‌ಟಿ (PDF, JPG 5 MB)",
                            "Licencia sanitaria, foto, fiscal (PDF, JPG hasta 5 MB)"
                        ),
                        style = partnerTextStyle(
                            lang,
                            11.5.sp,
                            if (selectedFileName != null) FontWeight.SemiBold else FontWeight.Medium,
                            if (selectedFileName != null) EmPalette.Deep else EmPalette.Muted,
                            lineHeight = 15.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedFileName != null) {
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
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = EmPalette.White,
                            contentColor = EmPalette.Deep
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("store_upload_documents_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = EmPalette.Deep, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = pt(lang, "Upload", "అప్‌లోడ్", "अपलोड", "பதிவேற்று", "ಅಪ್‌ಲೋಡ್", "Subir"),
                                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Deep)
                            )
                        }
                    }
                }
            }
        }
        if (!docError.isNullOrBlank()) {
            Text(docError, style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Orange))
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    pt(lang, "Upload Drug License", "డ్రగ్ లైసెన్స్ అప్‌లోడ్", "ड्रग लाइसेंस अपलोड", "மருந்து உரிமப் பதிவேற்றம்", "ಔಷಧ ಪರವಾನಗಿ ಅಪ್‌ಲೋಡ್", "Subir licencia sanitaria"),
                    style = partnerTextStyle(lang, 17.sp, FontWeight.Bold, EmPalette.Deep)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = EmPalette.Orange)
                            Text(
                                pt(lang, "Select PDF or File", "PDF లేదా ఫైల్ ఎంచుకోండి", "PDF या फ़ाइल चुनें", "PDF அல்லது கோப்பு தேர்வு", "PDF ಅಥವಾ ಫೈಲ್ ಆಯ್ಕೆ", "Seleccionar PDF o archivo"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            showChooser = false
                            imageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EmPalette.Deep)
                            Text(
                                pt(lang, "Select Photo from Gallery", "గ్యాలరీ నుండి ఫోటో", "गैलरी से फोटो चुनें", "கேலரியில் இருந்து படம்", "ಗ್ಯಾಲರಿಯಿಂದ ಫೋಟೋ", "Foto de la galería"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep)
                            )
                        }
                    }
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
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = EmPalette.Deep)
                            Text(
                                pt(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి", "कैमरे से फोटो लें", "கேமராவில் புகைப்படம் எடுக்கவும்", "ಕ್ಯಾಮೆರಾದಿಂದ ಫೋಟೋ ತೆಗೆಯಿರಿ", "Tomar foto con la cámara"),
                                style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text(
                        pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து செய்", "ರದ್ದುಮಾಡಿ", "Cancelar"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                }
            }
        )
    }
}
