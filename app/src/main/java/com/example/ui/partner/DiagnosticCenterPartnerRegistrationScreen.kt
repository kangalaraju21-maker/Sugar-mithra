package com.example.ui.partner

import android.Manifest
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
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.firebase.LabTestPrice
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

private data class LabTestDraftRow(
    val id: Int,
    val name: String = "",
    val priceText: String = ""
)

/**
 * Diagnostic Center Partner Registration screen aligned 1:1 with VelaCare's locked app-wide
 * theme (EmPalette), crystal-clear typography (partnerTextStyle matching Type.kt),
 * and pure single-language copy across all 6 app languages (EN, TE, HI, TA, KN, ES).
 */
@Composable
fun DiagnosticCenterPartnerRegistrationScreen(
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
    val authorityOptions = remember(lang) { labAuthorityOptions(lang) }

    // ALL fields open EMPTY with localized placeholders only (no demo values).
    var centerName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var labRegNumber by remember { mutableStateOf("") }
    var stateLicenseAuthority by remember { mutableStateOf("") }
    var country by remember { mutableStateOf(defaultCountry) }
    var city by remember { mutableStateOf("") }
    var centerAddress by remember { mutableStateOf("") }
    var centerDays by remember { mutableStateOf("") }
    var centerTimeRange by remember { mutableStateOf("") }

    var homeCollectionAvailable by remember { mutableStateOf(true) }
    var collectionChargeText by remember { mutableStateOf("") }

    // Start with 4 EMPTY test rows using localized placeholder examples dynamically.
    var nextRowId by remember { mutableIntStateOf(5) }
    val testRows = remember {
        mutableStateListOf(
            LabTestDraftRow(id = 1),
            LabTestDraftRow(id = 2),
            LabTestDraftRow(id = 3),
            LabTestDraftRow(id = 4)
        )
    }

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

    fun addEmptyTestRow() {
        testRows.add(LabTestDraftRow(id = nextRowId++))
    }

    fun parseTimings(raw: String): Pair<String, String> {
        val cleaned = raw.trim()
        val parts = cleaned.split("-", "–", "to").map { it.trim() }.filter { it.isNotEmpty() }
        return if (parts.size >= 2) {
            parts[0].take(20) to parts[1].take(20)
        } else {
            val fallback = cleaned.ifBlank { "07:00 AM" }.take(20)
            fallback to fallback
        }
    }

    fun collectValidTests(): List<LabTestPrice> =
        testRows.mapNotNull { row ->
            val cleanName = row.name.trim()
            val parsedPrice = row.priceText.trim().toDoubleOrNull()
            if (cleanName.isNotEmpty() && parsedPrice != null && parsedPrice >= 0.0) {
                LabTestPrice(name = cleanName, price = parsedPrice)
            } else {
                null
            }
        }

    fun executeFirestoreSave() {
        val cCharge = if (homeCollectionAvailable) collectionChargeText.trim().toDoubleOrNull() ?: 0.0 else 0.0
        val (openTime, closeTime) = parseTimings(centerTimeRange)
        val validTests = collectValidTests()

        isSubmitting = true
        errorMsg = null
        scope.launch {
            val result = repository.registerDiagnosticCenter(
                ownerName = ownerName.trim(),
                mobile = mobile.trim(),
                email = email.trim(),
                country = country,
                city = city.trim(),
                address = centerAddress.trim(),
                openingTime = openTime,
                closingTime = closeTime,
                homeService = homeCollectionAvailable,
                termsAccepted = termsAccepted,
                centerName = centerName.trim(),
                labRegistrationNumber = labRegNumber.trim(),
                collectionCharge = cCharge,
                tests = validTests,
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
                            "A diagnostic center is already registered with this lab registration number.",
                            "ఈ ల్యాబ్ రిజిస్ట్రేషన్ నంబర్‌తో సెంటర్ ఇప్పటికే నమోదు అయింది.",
                            "इस लैब पंजीकरण संख्या से एक केंद्र पहले ही पंजीकृत है।",
                            "இந்த ஆய்வகப் பதிவு எண்ணுடன் மையம் ஏற்கனவே பதிவு செய்யப்பட்டுள்ளது.",
                            "ಈ ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆಯೊಂದಿಗೆ ಕೇಂದ್ರ ಈಗಾಗಲೇ ನೋಂದಾಯಿತವಾಗಿದೆ.",
                            "Ya existe un laboratorio registrado con este número de registro."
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
        val validTests = collectValidTests()

        when {
            centerName.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter center name.", "సెంటర్ పేరు నమోదు చేయండి.", "कृपया केंद्र का नाम दर्ज करें।", "மையத்தின் பெயரை உள்ளிடவும்.", "ಕೇಂದ್ರದ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre del centro.")
                return
            }
            ownerName.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter owner name.", "యజమాని పేరు నమోదు చేయండి.", "कृपया मालिक का नाम दर्ज करें।", "உரிமையாளர் பெயரை உள்ளிடவும்.", "ಮಾಲೀಕರ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre del propietario.")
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
            labRegNumber.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter lab registration number.", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి.", "कृपया लैब पंजीकरण संख्या दर्ज करें।", "ஆய்வகப் பதிவு எண்ணை உள்ளிடவும்.", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ.", "Ingresa el número de registro del laboratorio.")
                return
            }
            stateLicenseAuthority.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please select State License Authority.", "స్టేట్ లైసెన్స్ అథారిటీని ఎంచుకోండి.", "कृपया राज्य लाइसेंस प्राधिकरण चुनें।", "மாநில உரிம ஆணையத்தைத் தேர்ந்தெடுக்கவும்.", "ರಾಜ್ಯ ಪರವಾನಗಿ ಪ್ರಾಧಿಕಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ.", "Selecciona la autoridad de licencias.")
                return
            }
            city.trim().length < 2 -> {
                errorMsg = pt(lang, "Please enter city name.", "నగరం పేరు నమోదు చేయండి.", "कृपया शहर का नाम दर्ज करें।", "நகரத்தின் பெயரை உள்ளிடவும்.", "ನಗರದ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.", "Ingresa el nombre de la ciudad.")
                return
            }
            centerAddress.trim().length < 4 -> {
                errorMsg = pt(lang, "Please enter full center address.", "పూర్తి సెంటర్ చిరునామా నమోదు చేయండి.", "कृपया केंद्र का पूरा पता दर्ज करें।", "முழு மைய முகவரியை உள்ளிடவும்.", "ಪೂರ್ಣ ಕೇಂದ್ರದ ವಿಳಾಸ ನಮೂದಿಸಿ.", "Ingresa la dirección completa del centro.")
                return
            }
            centerDays.trim().isEmpty() || centerTimeRange.trim().isEmpty() -> {
                errorMsg = pt(lang, "Please enter center days and timings.", "సెంటర్ రోజులు మరియు సమయాలు నమోదు చేయండి.", "कृपया केंद्र के दिन और समय दर्ज करें।", "மைய நாட்கள் மற்றும் நேரத்தை உள்ளிடவும்.", "ಕೇಂದ್ರದ ದಿನಗಳು ಮತ್ತು ಸಮಯವನ್ನು ನಮೂದಿಸಿ.", "Ingresa los días y el horario del centro.")
                return
            }
            homeCollectionAvailable && collectionChargeText.trim().isNotEmpty() &&
                (collectionChargeText.trim().toDoubleOrNull() == null || collectionChargeText.trim().toDouble() < 0) -> {
                errorMsg = pt(lang, "Please enter a valid collection charge.", "సరైన కలెక్షన్ ఛార్జ్ నమోదు చేయండి.", "कृपया मान्य संग्रह शुल्क दर्ज करें।", "சரியான சேகரிப்பு கட்டணத்தை உள்ளிடவும்.", "ಸರಿಯಾದ ಸಂಗ್ರಹ ಶುಲ್ಕ ನಮೂದಿಸಿ.", "Ingresa un costo de recolección válido.")
                return
            }
            validTests.isEmpty() -> {
                errorMsg = pt(
                    lang,
                    "Please enter at least 1 test name with a valid price.",
                    "దయచేసి కనీసం 1 పరీక్ష పేరు మరియు ధరను నమోదు చేయండి.",
                    "कृपया कम से कम 1 जांच का नाम और मान्य शुल्क दर्ज करें।",
                    "குறைந்தது 1 பரிசோதனை பெயர் மற்றும் கட்டணத்தை உள்ளிடவும்.",
                    "ದಯವಿಟ್ಟು ಕನಿಷ್ಠ 1 ಪರೀಕ್ಷೆಯ ಹೆಸರು ಮತ್ತು ಬೆಲೆ ನಮೂದಿಸಿ.",
                    "Ingresa al menos 1 prueba con un precio válido."
                )
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = pt(
                    lang,
                    "Lab license document upload is compulsory.",
                    "ల్యాబ్ లైసెన్స్ డాక్యుమెంట్ అప్‌లోడ్ తప్పనిసరి.",
                    "लैब लाइसेंस दस्तावेज़ अपलोड करना अनिवार्य है।",
                    "ஆய்வக உரிம ஆவணப் பதிவேற்றம் கட்டாயம்.",
                    "ಲ್ಯಾಬ್ ಪರವಾನಗಿ ದಾಖಲೆ ಅಪ್‌ಲೋಡ್ ಕಡ್ಡಾಯ.",
                    "Subir la licencia del laboratorio es obligatorio."
                )
                return
            }
            !termsAccepted -> {
                errorMsg = pt(
                    lang,
                    "Please agree to the VelaCare Partner Terms.",
                    "దయచేసి VelaCare పార్ట్‌నర్ నిబంధనలను అంగీకరించండి.",
                    "कृपया VelaCare पार्टनर शर्तों से सहमत हों।",
                    "தயவுசெய்து VelaCare கூட்டாளர் விதிகளை ஏற்கவும்.",
                    "ದಯವಿಟ್ಟು VelaCare ಪಾಲುದಾರ ನಿಯಮಗಳಿಗೆ ಒಪ್ಪಿಕೊಳ್ಳಿ.",
                    "Acepta los términos de socio de VelaCare."
                )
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
            .testTag("diagnostic_center_registration_screen")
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

            // 3. White Selected Partner Type Card with Lab Vector Illustration
            LabSelectedTypeCard(lang = lang)

            // 4. App-consistent Step indicator row
            PartnerRegistrationStepper(lang = lang)

            // 5. White Card: "Center Details"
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
                        icon = Icons.Outlined.Apartment,
                        title = pt(lang, "Center Details", "సెంటర్ వివరాలు", "केंद्र का विवरण", "மைய விவரங்கள்", "ಕೇಂದ್ರದ ವಿವರಗಳು", "Datos del centro"),
                        lang = lang,
                        badgeText = pt(lang, "Step 1 of 1", "దశ 1 / 1", "चरण 1 / 1", "படி 1 / 1", "ಹಂತ 1 / 1", "Paso 1 de 1")
                    )

                    LabPhotoPickerCard(
                        localPhotoUri = localPhotoUri,
                        photoError = photoError,
                        lang = lang,
                        onLocalPhotoSelected = { localPhotoUri = it },
                        onPhotoError = { photoError = it }
                    )

                    // Center Name* | Owner Name*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabTextField(
                            label = pt(lang, "Center Name", "సెంటర్ పేరు", "केंद्र का नाम", "மையப் பெயர்", "ಕೇಂದ್ರದ ಹೆಸರು", "Nombre del centro"),
                            required = true,
                            value = centerName,
                            onValueChange = { centerName = it },
                            placeholder = pt(lang, "Enter center name", "సెంటర్ పేరు", "केंद्र का नाम", "மையப் பெயர்", "ಕೇಂದ್ರದ ಹೆಸರು", "Nombre del centro"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Apartment,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_center_name_input"
                        )
                        LabTextField(
                            label = pt(lang, "Owner Name", "యజమాని పేరు", "मालिक का नाम", "உரிமையாளர் பெயர்", "ಮಾಲೀಕರ ಹೆಸರು", "Nombre del titular"),
                            required = true,
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            placeholder = pt(lang, "Enter owner name", "యజమాని పేరు", "मालिक का नाम", "உரிமையாளர் பெயர்", "ಮಾಲೀಕರ ಹೆಸರು", "Nombre del titular"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_owner_name_input"
                        )
                    }

                    // Mobile Number* | Email Address*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabTextField(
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
                            testTag = "lab_mobile_input"
                        )
                        LabTextField(
                            label = pt(lang, "Email Address", "ఇమెయిల్ చిరునామా", "ईमेल पता", "மின்னஞ்சல் முகவரி", "ಇಮೇಲ್ ವಿಳಾಸ", "Correo electrónico"),
                            required = true,
                            value = email,
                            onValueChange = {
                                email = it
                                emailVerified = PartnerSecurityHelper.isEmailCurrentlyVerified(it)
                            },
                            placeholder = "lab@email.com",
                            lang = lang,
                            keyboardType = KeyboardType.Email,
                            trailingIcon = Icons.Outlined.Email,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_email_input"
                        )
                    }
                }
            }

            // 6. White Card: "Lab License Information"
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
                        title = pt(lang, "Lab License Information", "ల్యాబ్ లైసెన్స్ వివరాలు", "लैब लाइसेंस जानकारी", "ஆய்வக உரிம விவரம்", "ಲ್ಯಾಬ್ ಪರವಾನಗಿ ವಿವರಗಳು", "Licencia del laboratorio"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    // Lab Registration Number* | State License Authority*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabTextField(
                            label = pt(lang, "Lab Registration Number", "ల్యాబ్ రిజిస్ట్రేషన్ నం.", "लैब पंजीकरण संख्या", "ஆய்வகப் பதிவு எண்", "ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂ.", "N.º de registro"),
                            required = true,
                            value = labRegNumber,
                            onValueChange = { labRegNumber = it },
                            placeholder = pt(lang, "Registration no.", "రిజిస్ట్రేషన్ నంబర్", "पंजीकरण सं.", "பதிவு எண்", "ನೋಂದಣಿ ಸಂಖ್ಯೆ", "N.º de registro"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_reg_no_input"
                        )
                        LabDropdownField(
                            label = pt(lang, "State License Authority", "స్టేట్ లైసెన్స్ అథారిటీ", "राज्य लाइसेंस प्राधिकरण", "மாநில உரிம ஆணையம்", "ರಾಜ್ಯ ಪರವಾನಗಿ ಪ್ರಾಧಿಕಾರ", "Autoridad sanitaria"),
                            required = true,
                            selectedValue = stateLicenseAuthority,
                            placeholder = pt(lang, "Select authority", "అథారిటీ ఎంచుకోండి", "प्राधिकरण चुनें", "ஆணையம் தேர்ந்தெடு", "ಪ್ರಾಧಿಕಾರ ಆಯ್ಕೆ", "Elegir autoridad"),
                            options = authorityOptions,
                            lang = lang,
                            onSelect = { stateLicenseAuthority = it },
                            modifier = Modifier.weight(1f),
                            testTag = "lab_authority_dropdown"
                        )
                    }

                    // Country* dropdown with flag | City*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabCountryDropdown(
                            selectedCountry = country,
                            onSelectCountry = { country = it },
                            lang = lang,
                            modifier = Modifier.weight(1f)
                        )
                        LabTextField(
                            label = pt(lang, "City", "నగరం", "शहर", "நகரம்", "ನಗರ", "Ciudad"),
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = pt(lang, "Enter city", "నగరం పేరు", "शहर का नाम", "நகரம்", "ನಗರ", "Ciudad"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_city_input"
                        )
                    }

                    // Center Address* full width
                    LabTextField(
                        label = pt(lang, "Center Address", "సెంటర్ చిరునామా", "केंद्र का पता", "மைய முகவரி", "ಕೇಂದ್ರದ ವಿಳಾಸ", "Dirección del centro"),
                        required = true,
                        value = centerAddress,
                        onValueChange = { centerAddress = it },
                        placeholder = pt(
                            lang,
                            "Shop/floor, street, area & postal code",
                            "షాప్/ఫ్లోర్, వీధి, ప్రాంతం & పిన్ కోడ్",
                            "दुकान/मंजिल, गली, क्षेत्र और पिन कोड",
                            "கடை/தளம், தெரு, பகுதி & அஞ்சல் குறியீடு",
                            "ಅಂಗಡಿ/ಮಹಡಿ, ರಸ್ತೆ, ಪ್ರದೇಶ ಮತ್ತು ಪಿನ್ ಕೋಡ್",
                            "Local/piso, calle, zona y código postal"
                        ),
                        lang = lang,
                        singleLine = false,
                        minHeightDp = 64,
                        trailingIcon = Icons.Outlined.LocationOn,
                        testTag = "lab_address_input"
                    )

                    // Center Timings*: day dropdown and time
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LabRequiredLabel(
                            text = pt(lang, "Center Timings", "సెంటర్ సమయాలు", "केंद्र का समय", "மைய நேரம்", "ಕೇಂದ್ರದ ಸಮಯ", "Horario del centro"),
                            required = true,
                            lang = lang
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LabInlineDropdown(
                                selectedValue = centerDays,
                                placeholder = pt(lang, "Days", "రోజులు", "दिन", "நாட்கள்", "ದಿನಗಳು", "Días"),
                                options = daysOptions,
                                leadingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                onSelect = { centerDays = it },
                                modifier = Modifier.weight(0.45f),
                                testTag = "lab_days_dropdown"
                            )
                            LabInlineTextInput(
                                value = centerTimeRange,
                                onValueChange = { centerTimeRange = it },
                                placeholder = "7:00 AM - 9:00 PM",
                                trailingIcon = Icons.Outlined.Schedule,
                                lang = lang,
                                modifier = Modifier.weight(0.55f),
                                testTag = "lab_timings_input"
                            )
                        }
                    }

                    // Light green verification strip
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
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                            Text(
                                text = pt(
                                    lang,
                                    "Your lab license will be verified by our admin team before approval.",
                                    "ఆమోదానికి ముందు మా అడ్మిన్ బృందం మీ ల్యాబ్ లైసెన్స్‌ను ధృవీకరిస్తుంది.",
                                    "स्वीकृति से पहले हमारी एडमिन टीम आपके लैब लाइसेंस की जांच करेगी।",
                                    "ஒப்புதலுக்கு முன் எங்கள் நிர்வாகக் குழு உங்கள் ஆய்வக உரிமத்தைச் சரிபார்க்கும்.",
                                    "ಅನುಮೋದನೆಯ ಮೊದಲು ನಮ್ಮ ಆಡ್ಮಿನ್ ತಂಡ ನಿಮ್ಮ ಲ್ಯಾಬ್ ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                                    "Nuestro equipo verificará la licencia del laboratorio antes de aprobarla."
                                ),
                                style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Deep, lineHeight = 16.sp)
                            )
                        }
                    }
                }
            }

            // 7. White Card: "Home Sample Collection"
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
                    // Header with "+ Add Test" right top
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Mint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Science, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(19.dp))
                        }
                        Text(
                            text = pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "घर से सैंपल संग्रह", "வீட்டு மாதிரி சேகரிப்பு", "ಮನೆ ಮಾದರಿ ಸಂಗ್ರಹ", "Toma de muestras"),
                            style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 20.sp),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            onClick = { addEmptyTestRow() },
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.CardPeach,
                            border = BorderStroke(1.dp, EmPalette.Orange.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("lab_header_add_test_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(14.dp))
                                Text(
                                    text = pt(lang, "Add Test", "పరీక్ష", "जांच", "சோதனை", "ಪರೀಕ್ಷೆ", "Prueba"),
                                    style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Orange, lineHeight = 14.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // SEPARATE clean row below heading: Yes/No toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LabRequiredLabel(
                            text = pt(lang, "Home Sample Collection Available", "హోమ్ శాంపిల్ కలెక్షన్ ఉందా", "घर से सैंपल सुविधा उपलब्ध", "வீட்டு மாதிரி சேகரிப்பு உள்ளதா", "ಮನೆ ಮಾದರಿ ಸಂಗ್ರಹ ಲಭ್ಯವಿದೆಯೇ", "Recolección a domicilio disponible"),
                            required = true,
                            lang = lang,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LabYesNoPill(
                            selectedYes = homeCollectionAvailable,
                            lang = lang,
                            onSelect = { homeCollectionAvailable = it }
                        )
                    }

                    // Collection Charge shown ONLY when Yes is selected
                    AnimatedVisibility(visible = homeCollectionAvailable) {
                        LabTextField(
                            label = pt(
                                lang,
                                "Collection Charge (${currencySymbol.trim()})",
                                "కలెక్షన్ ఛార్జ్ (${currencySymbol.trim()})",
                                "संग्रह शुल्क (${currencySymbol.trim()})",
                                "சேகரிப்பு கட்டணம் (${currencySymbol.trim()})",
                                "ಸಂಗ್ರಹ ಶುಲ್ಕ (${currencySymbol.trim()})",
                                "Costo de recolección (${currencySymbol.trim()})"
                            ),
                            required = false,
                            value = collectionChargeText,
                            onValueChange = { collectionChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "${currencySymbol}0",
                            lang = lang,
                            keyboardType = KeyboardType.Decimal,
                            trailingTextBadge = currencySymbol.trim(),
                            testTag = "lab_collection_charge_input"
                        )
                    }

                    HorizontalDivider(color = EmPalette.Border)

                    // Tests List header label
                    Text(
                        text = pt(lang, "Tests List & Prices", "పరీక్షలు & ధరల జాబితా", "जांच सूची और शुल्क", "பரிசோதனைகள் & கட்டணங்கள்", "ಪರೀಕ್ಷೆಗಳು & ದರ ಪಟ್ಟಿ", "Lista de pruebas y precios"),
                        style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 17.sp)
                    )

                    // Test rows: number | Test Name input | Price input | delete icon
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        testRows.forEachIndexed { index, row ->
                            LabTestEditableRow(
                                rowNumber = index + 1,
                                placeholder = labTestPlaceholder(index, lang),
                                row = row,
                                currencySymbol = currencySymbol,
                                lang = lang,
                                onNameChange = { newName ->
                                    testRows[index] = row.copy(name = newName)
                                },
                                onPriceChange = { newPrice ->
                                    testRows[index] = row.copy(priceText = newPrice.filter { ch -> ch.isDigit() || ch == '.' })
                                },
                                onDelete = {
                                    if (testRows.size > 1 && index in testRows.indices) {
                                        testRows.removeAt(index)
                                    } else if (index in testRows.indices) {
                                        testRows[index] = row.copy(name = "", priceText = "")
                                    }
                                }
                            )
                        }
                    }

                    Text(
                        text = pt(
                            lang,
                            "Enter 0 if collection is free for patients",
                            "రోగులకు ఉచితం అయితే 0 నమోదు చేయండి",
                            "यदि मरीजों के लिए निःशुल्क हो तो 0 लिखें",
                            "நோயாளிகளுக்கு இலவசமெனில் 0 என உள்ளிடவும்",
                            "ರೋಗಿಗಳಿಗೆ ಉಚಿತವಾಗಿದ್ದರೆ 0 ನಮೂದಿಸಿ",
                            "Escribe 0 si la recolección es gratis"
                        ),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, lineHeight = 16.sp)
                    )

                    // "+ Add Another Test" button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmPalette.MintBg)
                            .border(1.dp, EmPalette.Border, RoundedCornerShape(10.dp))
                            .clickable { addEmptyTestRow() }
                            .heightIn(min = 48.dp)
                            .testTag("lab_add_another_test_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = null,
                            tint = EmPalette.Deep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pt(lang, "Add Another Test", "మరో పరీక్ష జోడించండి", "एक और जांच जोड़ें", "மற்றொரு சோதனையைச் சேர்", "ಮತ್ತೊಂದು ಪರೀಕ್ಷೆ ಸೇರಿಸಿ", "Añadir otra prueba"),
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Orange)
                        )
                    }
                }
            }

            // 8. White card row: Upload Documents
            LabUploadDocumentsCard(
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
                    modifier = Modifier.testTag("lab_terms_checkbox")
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
                    .testTag("lab_submit_approval_button")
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
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(15.dp))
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
                        "I confirm that all diagnostic center details, lab registration number, test prices, collection charges, and uploaded documents are accurate and genuine. VelaCare will verify my lab license before activation.",
                        "నేను ఇచ్చిన డయాగ్నస్టిక్ సెంటర్ వివరాలు, ల్యాబ్ రిజిస్ట్రేషన్ నంబర్, పరీక్ష ధరలు, కలెక్షన్ ఛార్జ్ మరియు డాక్యుమెంట్లు నిజమైనవని ధృవీకరిస్తున్నాను. ఆమోదానికి ముందు VelaCare మా లైసెన్స్‌ను పరిశీలిస్తుంది.",
                        "मैं पुष्टि करता हूँ कि दिए गए सभी केंद्र विवरण, लैब पंजीकरण संख्या, जांच शुल्क, संग्रह शुल्क और दस्तावेज़ सही हैं। सक्रिय करने से पहले VelaCare लाइसेंस की जांच करेगा।",
                        "நான் அளித்த மைய விவரங்கள், ஆய்வகப் பதிவு எண், பரிசோதனை கட்டணங்கள் மற்றும் ஆவணங்கள் சரியானவை என உறுதிப்படுத்துகிறேன். செயல்பாட்டிற்கு முன் VelaCare உரிமத்தைச் சரிபார்க்கும்.",
                        "ನಾನು ನೀಡಿದ ಕೇಂದ್ರದ ವಿವರಗಳು, ಲ್ಯಾಬ್ ನೋಂದಣಿ ಸಂಖ್ಯೆ, ಪರೀಕ್ಷಾ ದರಗಳು, ಸಂಗ್ರಹ ಶುಲ್ಕ ಮತ್ತು ದಾಖಲೆಗಳು ನಿಜವೆಂದು ದೃಢೀಕರಿಸುತ್ತೇನೆ. ಸಕ್ರಿಯಗೊಳಿಸುವ ಮೊದಲು VelaCare ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                        "Confirmo que los datos del centro, número de registro, precios de pruebas, recolección y documentos son reales. VelaCare verificará la licencia antes de activar el perfil."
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
                            "Please verify your mobile number via OTP and email before submitting your diagnostic center.",
                            "మీ డయాగ్నస్టిక్ సెంటర్ సబ్మిట్ చేయడానికి ముందు మొబైల్ OTP మరియు ఇమెయిల్ ధృవీకరించండి.",
                            "केंद्र सबमिट करने से पहले कृपया मोबाइल OTP और ईमेल सत्यापित करें।",
                            "மையத்தைச் சமர்ப்பிக்கும் முன் மொபைல் OTP மற்றும் மின்னஞ்சலைச் சரிபார்க்கவும்.",
                            "ಕೇಂದ್ರ ಸಲ್ಲಿಸುವ ಮೊದಲು ಮೊಬೈಲ್ OTP ಮತ್ತು ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ.",
                            "Verifica tu móvil por OTP y correo antes de enviar tu centro."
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
private fun LabSelectedTypeCard(lang: AppLanguage) {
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
                DiagnosticLabIllustration(modifier = Modifier.size(46.dp))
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
                        text = pt(lang, "Diagnostic Center", "డయాగ్నస్టిక్ సెంటర్", "डायग्नोस्टिक सेंटर", "பரிசோதனை மையம்", "ಲ್ಯಾಬ್ ಕೇಂದ್ರ", "Laboratorio"),
                        style = partnerTextStyle(lang, 18.sp, FontWeight.ExtraBold, EmPalette.Deep, lineHeight = 23.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmPalette.CardPeach,
                        border = BorderStroke(0.6.dp, EmPalette.Orange.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = pt(lang, "For Labs & Diagnostics", "ల్యాబ్‌లు & పరీక్షలకు", "लैब और जांच हेतु", "ஆய்வகங்கள் & சோதனைக்கு", "ಲ್ಯಾಬ್ & ಪರೀಕ್ಷೆಗಳಿಗೆ", "Para laboratorios"),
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
                        "Offer tests, home sample collection\n& share reports digitally.",
                        "పరీక్షలు, హోమ్ శాంపిల్ కలెక్షన్\n& డిజిటల్ రిపోర్టులు అందించండి.",
                        "जांच, घर से सैंपल संग्रह और\nडिजिटल रिपोर्ट साझा करें।",
                        "பரிசோதனைகள், வீட்டு மாதிரி சேகரிப்பு\nமற்றும் டிஜிட்டல் அறிக்கைகள்.",
                        "ಪರೀಕ್ಷೆಗಳು, ಮನೆ ಮಾದರಿ ಸಂಗ್ರಹ\nಮತ್ತು ಡಿಜಿಟಲ್ ವರದಿ ನೀಡಿ.",
                        "Ofrece pruebas, recolección a domicilio\ny reportes digitales."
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
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = EmPalette.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DiagnosticLabIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val fillMint = EmPalette.Deep.copy(alpha = 0.14f)

        drawRoundRect(
            color = fillMint,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.42f, h * 0.50f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = EmPalette.Deep,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.42f, h * 0.50f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke
        )
        drawCircle(color = EmPalette.Deep, radius = w * 0.13f, center = Offset(w * 0.35f, h * 0.20f))
        drawLine(EmPalette.White, Offset(w * 0.35f, h * 0.13f), Offset(w * 0.35f, h * 0.27f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(EmPalette.White, Offset(w * 0.28f, h * 0.20f), Offset(w * 0.42f, h * 0.20f), 2.2.dp.toPx(), StrokeCap.Round)

        val flask = Path().apply {
            moveTo(w * 0.68f, h * 0.36f)
            lineTo(w * 0.68f, h * 0.52f)
            lineTo(w * 0.54f, h * 0.84f)
            lineTo(w * 0.88f, h * 0.84f)
            lineTo(w * 0.74f, h * 0.52f)
            lineTo(w * 0.74f, h * 0.36f)
            close()
        }
        drawPath(flask, color = fillMint)
        drawPath(flask, color = EmPalette.Deep, style = stroke)
        drawLine(EmPalette.Deep, Offset(w * 0.62f, h * 0.36f), Offset(w * 0.80f, h * 0.36f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(EmPalette.Deep, Offset(w * 0.10f, h * 0.86f), Offset(w * 0.90f, h * 0.86f), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun LabTestEditableRow(
    rowNumber: Int,
    placeholder: String,
    row: LabTestDraftRow,
    currencySymbol: String,
    lang: AppLanguage,
    onNameChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$rowNumber",
            style = partnerTextStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, EmPalette.Muted),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(18.dp)
        )

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .weight(1.45f)
                .heightIn(min = 42.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (row.name.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = partnerTextStyle(lang, 13.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.72f), lineHeight = 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = row.name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    textStyle = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, EmPalette.Ink, lineHeight = 17.sp),
                    cursorBrush = SolidColor(EmPalette.Orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lab_test_name_row_$rowNumber")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier
                .weight(0.75f)
                .heightIn(min = 42.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = partnerTextStyle(AppLanguage.EN, 12.5.sp, FontWeight.Bold, EmPalette.Deep)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (row.priceText.isEmpty()) {
                        Text(
                            text = pt(lang, "Price", "ధర", "शुल्क", "கட்டணம்", "ದರ", "Precio"),
                            style = partnerTextStyle(lang, 12.5.sp, FontWeight.Normal, EmPalette.Muted.copy(alpha = 0.72f), lineHeight = 16.sp),
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = row.priceText,
                        onValueChange = onPriceChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = partnerTextStyle(AppLanguage.EN, 13.5.sp, FontWeight.Bold, EmPalette.Ink, lineHeight = 16.sp),
                        cursorBrush = SolidColor(EmPalette.Orange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lab_test_price_row_$rowNumber")
                    )
                }
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("lab_delete_test_row_$rowNumber")
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = pt(lang, "Delete test", "పరీక్ష తొలగించు", "जांच हटाएं", "சோதனையை நீக்கு", "ಪರೀಕ್ಷೆ ತೆಗೆಯಿರಿ", "Eliminar prueba"),
                tint = EmPalette.Orange,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun LabYesNoPill(
    selectedYes: Boolean,
    lang: AppLanguage,
    onSelect: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border)
    ) {
        Row(modifier = Modifier.padding(2.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { onSelect(true) },
                shape = RoundedCornerShape(999.dp),
                color = if (selectedYes) EmPalette.Deep else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("lab_home_collection_yes")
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
                    .testTag("lab_home_collection_no")
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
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
private fun LabPhotoPickerCard(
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
                                contentDescription = pt(lang, "Center photo preview", "సెంటర్ ఫోటో", "केंद्र फ़ोटो", "மையப் படம்", "ಕೇಂದ್ರದ ಫೋಟೋ", "Foto del centro"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Apartment,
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
                                .testTag("lab_remove_photo_button"),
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
                        text = pt(lang, "Add Center Photo", "సెంటర్ ఫోటో జోడించండి", "केंद्र फ़ोटो जोड़ें", "மையப் படம் சேர்க்கவும்", "ಕೇಂದ್ರದ ಫೋಟೋ ಸೇರಿಸಿ", "Añadir foto del centro"),
                        style = partnerTextStyle(lang, 15.sp, FontWeight.Bold, EmPalette.Deep, lineHeight = 19.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pt(lang, "Shown to patients after approval", "ఆమోదం తర్వాత రోగులకు కనిపిస్తుంది", "स्वीकृति के बाद मरीजों को दिखेगी", "ஒப்புதலுக்குப் பிறகு நோயாளிகளுக்குக் காட்டப்படும்", "ಅನುಮೋದನೆಯ ನಂತರ ರೋಗಿಗಳಿಗೆ ಕಾಣಿಸುತ್ತದೆ", "Visible para pacientes tras aprobar"),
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
                        .testTag("lab_add_photo_button")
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
                    pt(lang, "Add Center Photo", "సెంటర్ ఫోటో ఎంచుకోండి", "केंद्र फ़ोटो चुनें", "மையப் படம் தேர்ந்தெடுக்கவும்", "ಕೇಂದ್ರದ ಫೋಟೋ ಆಯ್ಕೆಮಾಡಿ", "Elegir foto del centro"),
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
private fun LabRequiredLabel(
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
private fun LabTextField(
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
        LabRequiredLabel(text = label, required = required, lang = lang)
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
                    .padding(horizontal = 10.dp, vertical = 10.dp),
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
                    Icon(trailingIcon, contentDescription = null, tint = EmPalette.Muted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun LabDropdownField(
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
        LabRequiredLabel(text = label, required = required, lang = lang)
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
                            lang,
                            13.5.sp,
                            if (displayText.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                            if (displayText.isNotEmpty()) EmPalette.Ink else EmPalette.Muted.copy(alpha = 0.72f),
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
private fun LabCountryDropdown(
    selectedCountry: CountryMode,
    onSelectCountry: (CountryMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabRequiredLabel(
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
                    .testTag("lab_country_dropdown")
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
private fun LabInlineDropdown(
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
private fun LabInlineTextInput(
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
private fun LabUploadDocumentsCard(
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
                            "Lab license, accreditation certificate (PDF, JPG up to 5 MB)",
                            "ల్యాబ్ లైసెన్స్, అక్రిడిటేషన్ (PDF, JPG గరిష్టంగా 5 MB)",
                            "लैब लाइसेंस, मान्यता प्रमाणपत्र (PDF, JPG अधिकतम 5 MB)",
                            "ஆய்வக உரிமம், அங்கீகார சான்றிதழ் (PDF, JPG 5 MB வரை)",
                            "ಲ್ಯಾಬ್ ಪರವಾನಗಿ, ಮಾನ್ಯತೆ ಪ್ರಮಾಣಪತ್ರ (PDF, JPG 5 MB)",
                            "Licencia y acreditación (PDF, JPG hasta 5 MB)"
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
                            .testTag("lab_upload_documents_button")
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
                    pt(lang, "Upload Lab License", "ల్యాబ్ లైసెన్స్ అప్‌లోడ్", "लैब लाइसेंस अपलोड", "ஆய்வக உரிமப் பதிவேற்றம்", "ಲ್ಯಾಬ್ ಪರವಾನಗಿ ಅಪ್‌ಲೋಡ್", "Subir licencia de laboratorio"),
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
