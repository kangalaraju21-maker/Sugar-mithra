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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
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
import androidx.compose.ui.text.TextStyle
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
import com.example.ui.sahayam.VelaCareLogo
import com.example.ui.sahayam.VelaCareWordmark
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

/**
 * Exact 5-color palette requested for Diagnostic Center Partner Registration:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, light green #E8F5E9, white #FFFFFF.
 */
private object LabRegPalette {
    val DarkGreen = Color(0xFF0B4D2E)
    val Cream = Color(0xFFFFFDF0)
    val Orange = Color(0xFFF97316)
    val LightGreen = Color(0xFFE8F5E9)
    val White = Color(0xFFFFFFFF)
    val SoftOrange = Orange.copy(alpha = 0.14f)
    val SoftOrangeBorder = Orange.copy(alpha = 0.30f)
    val Border = DarkGreen.copy(alpha = 0.16f)
    val CardBorder = DarkGreen.copy(alpha = 0.12f)
    val Muted = DarkGreen.copy(alpha = 0.65f)
    val Placeholder = DarkGreen.copy(alpha = 0.44f)
    val DashedRing = DarkGreen.copy(alpha = 0.42f)
}

private data class LabTestDraftRow(
    val id: Int,
    val name: String = "",
    val priceText: String = "",
    val placeholder: String = ""
)

private val LAB_DAYS_OPTIONS = listOf(
    "Mon - Sat",
    "Mon - Sun",
    "Mon - Fri",
    "Tue - Sun",
    "24/7 Open"
)

private val LAB_AUTHORITY_OPTIONS = listOf(
    "Telangana Clinical Establishments",
    "Andhra Pradesh Lab License",
    "Maharashtra Lab License",
    "Karnataka KPME Authority",
    "Tamil Nadu Lab Authority",
    "Delhi Clinical Establishments",
    "NABL Accredited (India)",
    "CLIA Certified (USA)",
    "UKAS Accredited (UK)",
    "DHA / DOH (UAE)",
    "IQMH / Accreditation Canada",
    "NATA Accredited (Australia)"
)

private fun labCountryFlag(mode: CountryMode): String = when (mode) {
    CountryMode.INDIA -> "🇮🇳"
    CountryMode.USA -> "🇺🇸"
    CountryMode.UK -> "🇬🇧"
    CountryMode.UAE -> "🇦🇪"
    CountryMode.CANADA -> "🇨🇦"
    CountryMode.AUSTRALIA -> "🇦🇺"
}

private fun labCountryName(mode: CountryMode, lang: AppLanguage): String = when (mode) {
    CountryMode.INDIA -> if (lang == AppLanguage.TE) "భారతదేశం" else "India"
    CountryMode.USA -> if (lang == AppLanguage.TE) "అమెరికా" else "USA"
    CountryMode.UK -> if (lang == AppLanguage.TE) "యూకే" else "UK"
    CountryMode.UAE -> if (lang == AppLanguage.TE) "యూఏఈ" else "UAE"
    CountryMode.CANADA -> if (lang == AppLanguage.TE) "కెనడా" else "Canada"
    CountryMode.AUSTRALIA -> if (lang == AppLanguage.TE) "ఆస్ట్రేలియా" else "Australia"
}

private fun dcText(lang: AppLanguage, en: String, te: String): String =
    if (lang == AppLanguage.TE) te else en

private fun dcStyle(
    lang: AppLanguage,
    size: androidx.compose.ui.unit.TextUnit,
    weight: FontWeight,
    color: Color,
    lineHeight: androidx.compose.ui.unit.TextUnit = size * 1.28f,
    textAlign: TextAlign = TextAlign.Unspecified
): TextStyle = TextStyle(
    fontFamily = if (lang == AppLanguage.TE) NotoTeluguFont else JakartaFont,
    fontSize = size,
    fontWeight = weight,
    color = color,
    lineHeight = lineHeight,
    textAlign = textAlign
)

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

    // Rule 14: ALL fields open EMPTY with placeholder text only.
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

    // Rule 7: Start with 4 EMPTY test rows using placeholder examples only.
    var nextRowId by remember { mutableIntStateOf(5) }
    val testRows = remember {
        mutableStateListOf(
            LabTestDraftRow(id = 1, placeholder = "CBC"),
            LabTestDraftRow(id = 2, placeholder = "HbA1c"),
            LabTestDraftRow(id = 3, placeholder = "Lipid Profile"),
            LabTestDraftRow(id = 4, placeholder = "Thyroid Profile")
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
        testRows.add(
            LabTestDraftRow(
                id = nextRowId++,
                placeholder = dcText(lang, "Enter test name", "పరీక్ష పేరు")
            )
        )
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
                    val field = when (err.fieldKey) {
                        "license" -> dcText(lang, "lab registration number", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్")
                        "mobile" -> dcText(lang, "mobile number", "మొబైల్ నంబర్")
                        else -> dcText(lang, "email address", "ఇమెయిల్")
                    }
                    dcText(
                        lang,
                        "Already registered with this $field.",
                        "ఈ $field తో ఇప్పటికే పార్ట్‌నర్ నమోదు అయింది."
                    )
                } else {
                    err.message ?: dcText(lang, "Submission failed. Please try again.", "సబ్మిట్ విఫలమైంది. మళ్లీ ప్రయత్నించండి.")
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
                errorMsg = dcText(lang, "Please enter center name.", "సెంటర్ పేరు నమోదు చేయండి.")
                return
            }
            ownerName.trim().length < 2 -> {
                errorMsg = dcText(lang, "Please enter owner name.", "యజమాని పేరు నమోదు చేయండి.")
                return
            }
            mobile.trim().length < 6 -> {
                errorMsg = dcText(lang, "Please enter a valid mobile number.", "సరైన మొబైల్ నంబర్ నమోదు చేయండి.")
                return
            }
            !email.trim().contains("@") || email.trim().length < 5 -> {
                errorMsg = dcText(lang, "Please enter a valid email address.", "సరైన ఇమెయిల్ చిరునామా నమోదు చేయండి.")
                return
            }
            labRegNumber.trim().length < 2 -> {
                errorMsg = dcText(lang, "Please enter lab registration number.", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి.")
                return
            }
            stateLicenseAuthority.trim().isEmpty() -> {
                errorMsg = dcText(lang, "Please select State License Authority.", "స్టేట్ లైసెన్స్ అథారిటీని ఎంచుకోండి.")
                return
            }
            city.trim().length < 2 -> {
                errorMsg = dcText(lang, "Please enter city name.", "నగరం పేరు నమోదు చేయండి.")
                return
            }
            centerAddress.trim().length < 4 -> {
                errorMsg = dcText(lang, "Please enter full center address.", "పూర్తి సెంటర్ చిరునామా నమోదు చేయండి.")
                return
            }
            centerDays.trim().isEmpty() || centerTimeRange.trim().isEmpty() -> {
                errorMsg = dcText(lang, "Please enter center days and timings.", "సెంటర్ రోజులు మరియు సమయాలు నమోదు చేయండి.")
                return
            }
            homeCollectionAvailable && collectionChargeText.trim().isNotEmpty() &&
                (collectionChargeText.trim().toDoubleOrNull() == null || collectionChargeText.trim().toDouble() < 0) -> {
                errorMsg = dcText(lang, "Please enter a valid collection charge.", "సరైన కలెక్షన్ ఛార్జ్ నమోదు చేయండి.")
                return
            }
            validTests.isEmpty() -> {
                errorMsg = dcText(
                    lang,
                    "Please enter at least 1 test name with a valid price.",
                    "దయచేసి కనీసం 1 పరీక్ష పేరు మరియు ధరను నమోదు చేయండి."
                )
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = dcText(
                    lang,
                    "Lab license document upload is compulsory.",
                    "ల్యాబ్ లైసెన్స్ డాక్యుమెంట్ అప్‌లోడ్ తప్పనిసరి."
                )
                return
            }
            !termsAccepted -> {
                errorMsg = dcText(
                    lang,
                    "Please agree to the VelaCare Partner Terms.",
                    "దయచేసి VelaCare పార్ట్‌నర్ నిబంధనలను అంగీకరించండి."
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
            .background(LabRegPalette.Cream)
            .navigationBarsPadding()
            .testTag("diagnostic_center_registration_screen")
    ) {
        // 1. Top row
        LabRegTopBar(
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
            // 2. Heading row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dcText(lang, "Partner Registration", "పార్ట్‌నర్ నమోదు"),
                        style = dcStyle(lang, 28.sp, FontWeight.ExtraBold, LabRegPalette.DarkGreen, lineHeight = 33.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Canvas(modifier = Modifier.width(68.dp).height(5.dp)) {
                        val swoosh = Path().apply {
                            moveTo(0f, size.height * 0.72f)
                            quadraticTo(size.width * 0.5f, 0f, size.width, size.height * 0.55f)
                        }
                        drawPath(
                            path = swoosh,
                            color = LabRegPalette.Orange,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = dcText(lang, "Complete details\nfor quick approval", "త్వరిత ఆమోదానికి\nవివరాలు పూర్తి చేయండి"),
                    style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 16.sp, textAlign = TextAlign.End),
                    maxLines = 2
                )
            }

            // 3. White Selected Partner Type Card
            LabSelectedTypeCard(lang = lang)

            // 4. Step indicator row
            LabStepIndicatorRow(lang = lang)

            // 5. White Card: "Center Details"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LabRegPalette.White,
                border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabCardHeaderRow(
                        icon = Icons.Outlined.Apartment,
                        title = dcText(lang, "Center Details", "సెంటర్ వివరాలు"),
                        lang = lang,
                        badgeText = dcText(lang, "Step 1 of 1", "దశ 1 / 1")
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
                            label = dcText(lang, "Center Name", "సెంటర్ పేరు"),
                            required = true,
                            value = centerName,
                            onValueChange = { centerName = it },
                            placeholder = dcText(lang, "Enter center name", "సెంటర్ పేరు"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Apartment,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_center_name_input"
                        )
                        LabTextField(
                            label = dcText(lang, "Owner Name", "యజమాని పేరు"),
                            required = true,
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            placeholder = dcText(lang, "Enter owner name", "యజమాని పేరు"),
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
                            label = dcText(lang, "Mobile Number", "మొబైల్ నంబర్"),
                            required = true,
                            value = mobile,
                            onValueChange = {
                                mobile = it
                                mobileVerified = PartnerSecurityHelper.isPhoneCurrentlyVerified(it)
                            },
                            placeholder = "+${country.dialCode} Mobile no.",
                            lang = lang,
                            keyboardType = KeyboardType.Phone,
                            trailingIcon = Icons.Outlined.Phone,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_mobile_input"
                        )
                        LabTextField(
                            label = dcText(lang, "Email Address", "ఇమెయిల్ చిరునామా"),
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
                color = LabRegPalette.White,
                border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabCardHeaderRow(
                        icon = Icons.Outlined.Shield,
                        title = dcText(lang, "Lab License Information", "ల్యాబ్ లైసెన్స్ వివరాలు"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    // Lab Registration Number* | State License Authority*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabTextField(
                            label = dcText(lang, "Lab Registration Number", "ల్యాబ్ రిజిస్ట్రేషన్ నం."),
                            required = true,
                            value = labRegNumber,
                            onValueChange = { labRegNumber = it },
                            placeholder = dcText(lang, "Registration no.", "రిజిస్ట్రేషన్ నంబర్"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_reg_no_input"
                        )
                        LabDropdownField(
                            label = dcText(lang, "State License Authority", "స్టేట్ లైసెన్స్ అథారిటీ"),
                            required = true,
                            selectedValue = stateLicenseAuthority,
                            placeholder = dcText(lang, "Select authority", "అథారిటీ ఎంచుకోండి"),
                            options = LAB_AUTHORITY_OPTIONS,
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
                            label = dcText(lang, "City", "నగరం"),
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = dcText(lang, "Enter city", "నగరం పేరు"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "lab_city_input"
                        )
                    }

                    // Center Address* full width big text box
                    LabTextField(
                        label = dcText(lang, "Center Address", "సెంటర్ చిరునామా"),
                        required = true,
                        value = centerAddress,
                        onValueChange = { centerAddress = it },
                        placeholder = dcText(lang, "Shop/floor, street, area & postal code", "షాప్/ఫ్లోర్, వీధి, ప్రాంతం & పిన్ కోడ్"),
                        lang = lang,
                        singleLine = false,
                        minHeightDp = 64,
                        trailingIcon = Icons.Outlined.LocationOn,
                        testTag = "lab_address_input"
                    )

                    // Center Timings*: day dropdown and time
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LabRequiredLabel(
                            text = dcText(lang, "Center Timings", "సెంటర్ సమయాలు"),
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
                                placeholder = dcText(lang, "Days", "రోజులు"),
                                options = LAB_DAYS_OPTIONS,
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
                        color = LabRegPalette.LightGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(16.dp))
                            Text(
                                text = dcText(
                                    lang,
                                    "Your lab license will be verified by our admin team before approval.",
                                    "ఆమోదానికి ముందు మా అడ్మిన్ బృందం మీ ల్యాబ్ లైసెన్స్‌ను ధృవీకరిస్తుంది."
                                ),
                                style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 16.sp)
                            )
                        }
                    }
                }
            }

            // 7. White Card: "Home Sample Collection"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LabRegPalette.White,
                border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header with "+ Add Test" right top
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(LabRegPalette.LightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Science, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(17.dp))
                        }
                        Text(
                            text = dcText(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్"),
                            style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 21.sp),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            onClick = { addEmptyTestRow() },
                            shape = RoundedCornerShape(999.dp),
                            color = LabRegPalette.SoftOrange,
                            border = BorderStroke(1.dp, LabRegPalette.SoftOrangeBorder),
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .testTag("lab_header_add_test_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = LabRegPalette.Orange, modifier = Modifier.size(14.dp))
                                Text(
                                    text = dcText(lang, "Add Test", "టెస్ట్"),
                                    style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.Orange, lineHeight = 14.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // SEPARATE clean row below heading: Yes/No toggle (NEVER mixed inside test rows!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LabRequiredLabel(
                            text = dcText(lang, "Home Sample Collection Available", "హోమ్ శాంపిల్ కలెక్షన్ ఉందా"),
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
                            label = dcText(
                                lang,
                                "Collection Charge (${currencySymbol.trim()})",
                                "కలెక్షన్ ఛార్జ్ (${currencySymbol.trim()})"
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

                    HorizontalDivider(color = LabRegPalette.CardBorder)

                    // Tests List header label
                    Text(
                        text = dcText(lang, "Tests List & Prices", "పరీక్షలు & ధరల జాబితా"),
                        style = dcStyle(lang, 13.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 16.sp)
                    )

                    // Test rows: number | Test Name input | Price input | delete icon
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        testRows.forEachIndexed { index, row ->
                            LabTestEditableRow(
                                rowNumber = index + 1,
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
                        text = dcText(
                            lang,
                            "Enter 0 if collection is free for patients",
                            "రోగులకు ఉచితం అయితే 0 నమోదు చేయండి"
                        ),
                        style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 16.sp)
                    )

                    // "+ Add Another Test" button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LabRegPalette.Cream)
                            .border(1.dp, LabRegPalette.CardBorder, RoundedCornerShape(10.dp))
                            .clickable { addEmptyTestRow() }
                            .heightIn(min = 44.dp)
                            .testTag("lab_add_another_test_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = null,
                            tint = LabRegPalette.DarkGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dcText(lang, "Add Another Test", "మరో పరీక్ష జోడించండి"),
                            style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.Orange)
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
                        checkedColor = LabRegPalette.DarkGreen,
                        uncheckedColor = LabRegPalette.DarkGreen.copy(alpha = 0.55f),
                        checkmarkColor = LabRegPalette.White
                    ),
                    modifier = Modifier.testTag("lab_terms_checkbox")
                )
                Text(
                    text = buildAnnotatedString {
                        if (lang == AppLanguage.TE) {
                            append("నేను VelaCare ")
                            withStyle(
                                SpanStyle(
                                    color = LabRegPalette.DarkGreen,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("పార్ట్‌నర్ నిబంధనలకు")
                            }
                            append(" అంగీకరిస్తున్నాను & ఇచ్చిన వివరాలు సరైనవని ధృవీకరిస్తున్నాను.")
                        } else {
                            append("I agree to the VelaCare ")
                            withStyle(
                                SpanStyle(
                                    color = LabRegPalette.DarkGreen,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("Partner Terms")
                            }
                            append(" & verify that the details provided are correct.")
                        }
                    },
                    style = dcStyle(lang, 12.5.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 17.sp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTermsDialog = true }
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LabRegPalette.SoftOrange,
                    border = BorderStroke(1.dp, LabRegPalette.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = dcStyle(lang, 12.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 17.sp),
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
                    containerColor = LabRegPalette.Orange,
                    contentColor = LabRegPalette.White,
                    disabledContainerColor = LabRegPalette.Orange.copy(alpha = 0.55f),
                    disabledContentColor = LabRegPalette.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("lab_submit_approval_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = LabRegPalette.White, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = dcText(lang, "Submit for Approval", "ఆమోదం కోసం సమర్పించండి"),
                    style = dcStyle(lang, 16.sp, FontWeight.Bold, LabRegPalette.White, lineHeight = 20.sp)
                )
                if (!isSubmitting) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(LabRegPalette.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = LabRegPalette.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dcText(
                        lang,
                        "Admin approval required • Usually within 24-48 hours",
                        "అడ్మిన్ ఆమోదం అవసరం • సాధారణంగా 24-48 గంటల్లో"
                    ),
                    style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 16.sp),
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
            containerColor = LabRegPalette.White,
            title = {
                Text(dcText(lang, "VelaCare Partner Terms", "VelaCare పార్ట్‌నర్ నిబంధనలు"), style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
            },
            text = {
                Text(
                    text = dcText(
                        lang,
                        "I confirm that all diagnostic center details, lab registration number, test prices, collection charges, and uploaded documents are accurate and genuine. VelaCare will verify my lab license before activation.",
                        "నేను ఇచ్చిన డయాగ్నస్టిక్ సెంటర్ వివరాలు, ల్యాబ్ రిజిస్ట్రేషన్ నంబర్, పరీక్ష ధరలు, కలెక్షన్ ఛార్జ్ మరియు డాక్యుమెంట్లు నిజమైనవని ధృవీకరిస్తున్నాను. ఆమోదానికి ముందు VelaCare మా లైసెన్స్‌ను పరిశీలిస్తుంది."
                    ),
                    style = dcStyle(lang, 13.5.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 20.sp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        termsAccepted = true
                        showTermsDialog = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LabRegPalette.DarkGreen)
                ) {
                    Text(dcText(lang, "I Agree", "అంగీకరిస్తున్నాను"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text(dcText(lang, "Close", "మూసివేయి"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
                }
            }
        )
    }

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyDialog = false },
            containerColor = LabRegPalette.White,
            title = {
                Text(dcText(lang, "Quick Identity Verification", "గుర్తింపు ధృవీకరణ"), style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = dcText(
                            lang,
                            "Please verify your mobile number via OTP and email before submitting your diagnostic center.",
                            "మీ డయాగ్నస్టిక్ సెంటర్ సబ్మిట్ చేయడానికి ముందు మొబైల్ OTP మరియు ఇమెయిల్ ధృవీకరించండి."
                        ),
                        style = dcStyle(lang, 12.5.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 18.sp)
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
                                dcText(lang, "Complete both OTP and email verification.", "OTP మరియు ఇమెయిల్ ధృవీకరణ పూర్తి చేయండి."),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = mobileVerified && emailVerified,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LabRegPalette.Orange,
                        disabledContainerColor = LabRegPalette.Orange.copy(alpha = 0.4f)
                    )
                ) {
                    Text(dcText(lang, "Complete & Submit", "సబ్మిట్ చేయండి"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDialog = false }) {
                    Text(dcText(lang, "Cancel", "రద్దు"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
                }
            }
        )
    }
}

@Composable
private fun LabTestEditableRow(
    rowNumber: Int,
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
            style = dcStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, LabRegPalette.Muted),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(18.dp)
        )

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = LabRegPalette.White,
            border = BorderStroke(1.dp, LabRegPalette.Border),
            modifier = Modifier.weight(1.45f).heightIn(min = 40.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (row.name.isEmpty()) {
                    Text(
                        text = row.placeholder,
                        style = dcStyle(lang, 13.5.sp, FontWeight.Normal, LabRegPalette.Placeholder, lineHeight = 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = row.name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    textStyle = dcStyle(lang, 13.5.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 17.sp),
                    cursorBrush = SolidColor(LabRegPalette.Orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lab_test_name_row_$rowNumber")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = LabRegPalette.White,
            border = BorderStroke(1.dp, LabRegPalette.Border),
            modifier = Modifier.weight(0.75f).heightIn(min = 40.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencySymbol.trim(),
                    style = dcStyle(AppLanguage.EN, 12.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (row.priceText.isEmpty()) {
                        Text(
                            text = dcText(lang, "Price", "ధర"),
                            style = dcStyle(lang, 13.sp, FontWeight.Normal, LabRegPalette.Placeholder, lineHeight = 16.sp),
                            maxLines = 1
                        )
                    }
                    BasicTextField(
                        value = row.priceText,
                        onValueChange = onPriceChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = dcStyle(AppLanguage.EN, 13.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 16.sp),
                        cursorBrush = SolidColor(LabRegPalette.Orange),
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
                contentDescription = dcText(lang, "Delete test", "పరీక్ష తొలగించు"),
                tint = LabRegPalette.Orange,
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
        color = LabRegPalette.White,
        border = BorderStroke(1.dp, LabRegPalette.Border)
    ) {
        Row(modifier = Modifier.padding(2.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { onSelect(true) },
                shape = RoundedCornerShape(999.dp),
                color = if (selectedYes) LabRegPalette.DarkGreen else Color.Transparent,
                modifier = Modifier.heightIn(min = 34.dp).testTag("lab_home_collection_yes")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dcText(lang, "Yes", "అవును"),
                        style = dcStyle(lang, 12.5.sp, FontWeight.Bold, if (selectedYes) LabRegPalette.White else LabRegPalette.DarkGreen)
                    )
                    if (selectedYes) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = LabRegPalette.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Surface(
                onClick = { onSelect(false) },
                shape = RoundedCornerShape(999.dp),
                color = if (!selectedYes) LabRegPalette.DarkGreen else Color.Transparent,
                modifier = Modifier.heightIn(min = 34.dp).testTag("lab_home_collection_no")
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = dcText(lang, "No", "కాదు"),
                        style = dcStyle(lang, 12.5.sp, FontWeight.Bold, if (!selectedYes) LabRegPalette.White else LabRegPalette.Muted)
                    )
                }
            }
        }
    }
}

@Composable
private fun LabRegTopBar(lang: AppLanguage, onBack: () -> Unit, onHelp: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LabRegPalette.Cream)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = LabRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, LabRegPalette.CardBorder),
            modifier = Modifier.size(48.dp).testTag("lab_reg_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = dcText(lang, "Back", "వెనక్కి"), tint = LabRegPalette.DarkGreen, modifier = Modifier.size(28.dp))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VelaCareLogo(size = 36.dp, showBorder = true)
                VelaCareWordmark(fontSize = 23.sp, onDark = false)
            }
            Text("SUGAR • BP • TABLETS", style = dcStyle(AppLanguage.EN, 11.sp, FontWeight.Bold, LabRegPalette.Muted, lineHeight = 14.sp))
        }
        Surface(
            onClick = onHelp,
            shape = CircleShape,
            color = LabRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, LabRegPalette.CardBorder),
            modifier = Modifier.size(48.dp).testTag("lab_reg_help_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = dcText(lang, "Help", "సహాయం"), tint = LabRegPalette.DarkGreen, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun LabSelectedTypeCard(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LabRegPalette.White,
        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LabRegPalette.LightGreen),
                contentAlignment = Alignment.Center
            ) {
                DiagnosticLabIllustration(modifier = Modifier.size(46.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = LabRegPalette.SoftOrange) {
                    Text(
                        text = dcText(lang, "SELECTED PARTNER TYPE", "ఎంచుకున్న పార్ట్‌నర్ రకం"),
                        style = dcStyle(lang, 11.sp, FontWeight.ExtraBold, LabRegPalette.Orange, lineHeight = 13.sp),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = dcText(lang, "Diagnostic Center", "డయాగ్నస్టిక్ సెంటర్"),
                        style = dcStyle(lang, 19.sp, FontWeight.ExtraBold, LabRegPalette.DarkGreen, lineHeight = 23.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = LabRegPalette.SoftOrange,
                        border = BorderStroke(0.6.dp, LabRegPalette.SoftOrangeBorder)
                    ) {
                        Text(
                            text = dcText(lang, "For Labs & Diagnostics", "ల్యాబ్‌లు & పరీక్షలకు"),
                            style = dcStyle(lang, 11.sp, FontWeight.Bold, LabRegPalette.Orange, lineHeight = 13.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = dcText(
                        lang,
                        "Offer tests, home sample collection\n& share reports digitally.",
                        "పరీక్షలు, హోమ్ శాంపిల్ కలెక్షన్\n& డిజిటల్ రిపోర్టులు అందించండి."
                    ),
                    style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 16.sp),
                    maxLines = 2
                )
            }

            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(LabRegPalette.LightGreen),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).background(LabRegPalette.DarkGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = LabRegPalette.White, modifier = Modifier.size(18.dp))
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
        val fillMint = LabRegPalette.DarkGreen.copy(alpha = 0.14f)

        // Building
        drawRoundRect(
            color = fillMint,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.42f, h * 0.50f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = LabRegPalette.DarkGreen,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.42f, h * 0.50f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke
        )
        // Cross badge above building
        drawCircle(color = LabRegPalette.DarkGreen, radius = w * 0.13f, center = Offset(w * 0.35f, h * 0.20f))
        drawLine(LabRegPalette.White, Offset(w * 0.35f, h * 0.13f), Offset(w * 0.35f, h * 0.27f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(LabRegPalette.White, Offset(w * 0.28f, h * 0.20f), Offset(w * 0.42f, h * 0.20f), 2.2.dp.toPx(), StrokeCap.Round)

        // Conical flask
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
        drawPath(flask, color = LabRegPalette.DarkGreen, style = stroke)
        drawLine(LabRegPalette.DarkGreen, Offset(w * 0.62f, h * 0.36f), Offset(w * 0.80f, h * 0.36f), 2.2.dp.toPx(), StrokeCap.Round)
        drawLine(LabRegPalette.DarkGreen, Offset(w * 0.10f, h * 0.86f), Offset(w * 0.90f, h * 0.86f), 2.2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun LabStepIndicatorRow(lang: AppLanguage) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(LabRegPalette.DarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = LabRegPalette.White, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier.weight(1f).height(2.dp).padding(horizontal = 6.dp).background(LabRegPalette.DarkGreen, RoundedCornerShape(999.dp))
            )
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(LabRegPalette.Orange),
                contentAlignment = Alignment.Center
            ) {
                Text("2", style = dcStyle(AppLanguage.EN, 13.sp, FontWeight.ExtraBold, LabRegPalette.White, lineHeight = 14.sp))
            }
            Canvas(modifier = Modifier.weight(1f).height(4.dp).padding(horizontal = 6.dp)) {
                drawLine(
                    color = LabRegPalette.DarkGreen.copy(alpha = 0.26f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(LabRegPalette.White)
                    .border(1.5.dp, LabRegPalette.DarkGreen.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("3", style = dcStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, LabRegPalette.Muted, lineHeight = 14.sp))
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(dcText(lang, "Your Details", "మీ వివరాలు"), style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 15.sp), modifier = Modifier.weight(1f))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dcText(lang, "Verification", "ధృవీకరణ"), style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 15.sp))
                Text(dcText(lang, "Under review", "పరిశీలనలో"), style = dcStyle(lang, 11.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 13.sp))
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(dcText(lang, "Approval", "ఆమోదం"), style = dcStyle(lang, 12.sp, FontWeight.SemiBold, LabRegPalette.Muted, lineHeight = 15.sp))
                Text(dcText(lang, "Admin review", "అడ్మిన్ సమీక్ష"), style = dcStyle(lang, 11.sp, FontWeight.Medium, LabRegPalette.Placeholder, lineHeight = 13.sp))
            }
        }
    }
}

@Composable
private fun LabCardHeaderRow(
    icon: ImageVector,
    title: String,
    lang: AppLanguage,
    badgeText: String? = null,
    showTrailingCheck: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(LabRegPalette.LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(17.dp))
        }
        Text(
            text = title,
            style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 21.sp),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(shape = RoundedCornerShape(8.dp), color = LabRegPalette.SoftOrange) {
                Text(
                    text = badgeText,
                    style = dcStyle(lang, 11.sp, FontWeight.Bold, LabRegPalette.Orange, lineHeight = 14.sp),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        } else if (showTrailingCheck) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(20.dp))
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

    fun handlePhoto(rawUri: Uri) {
        isProcessing = true
        onPhotoError(null)
        scope.launch {
            val res = PartnerPhotoHelper.validateAndSquareCrop(context, rawUri)
            isProcessing = false
            when (res) {
                is PhotoPrepareResult.Success -> onLocalPhotoSelected(res.croppedUri)
                PhotoPrepareResult.TooLarge -> onPhotoError(dcText(lang, "Photo must be less than 5 MB", "ఫోటో 5 MB కంటే తక్కువ ఉండాలి"))
                PhotoPrepareResult.InvalidImage -> onPhotoError(dcText(lang, "Please choose a valid JPG or PNG photo.", "సరైన JPG లేదా PNG ఫోటో ఎంచుకోండి."))
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) handlePhoto(uri) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) handlePhoto(uri)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onPhotoError(dcText(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం."))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = LabRegPalette.LightGreen,
            border = BorderStroke(1.dp, LabRegPalette.CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.size(66.dp)) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(LabRegPalette.White.copy(alpha = 0.72f))
                            .clickable { showSourceDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = LabRegPalette.DashedRing,
                                style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f))
                            )
                        }
                        if (localPhotoUri != null) {
                            SubcomposeAsyncImage(
                                model = localPhotoUri,
                                contentDescription = dcText(lang, "Center photo preview", "సెంటర్ ఫోటో"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(CircleShape)
                            )
                        } else {
                            Icon(Icons.Outlined.Apartment, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.55f), modifier = Modifier.size(30.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = (-1).dp, y = (-1).dp)
                            .clip(CircleShape)
                            .background(LabRegPalette.DarkGreen)
                            .border(1.5.dp, LabRegPalette.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = LabRegPalette.White, modifier = Modifier.size(12.dp))
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(dcText(lang, "Add Center Photo", "సెంటర్ ఫోటో జోడించండి"), style = dcStyle(lang, 15.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 19.sp))
                    Text(dcText(lang, "Shown to patients after approval", "ఆమోదం తర్వాత రోగులకు కనిపిస్తుంది"), style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 15.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Image, contentDescription = null, tint = LabRegPalette.Muted, modifier = Modifier.size(13.dp))
                        Text("JPG, PNG up to 5 MB", style = dcStyle(AppLanguage.EN, 11.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 14.sp))
                    }
                }

                if (localPhotoUri != null) {
                    IconButton(onClick = { onLocalPhotoSelected(null) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = LabRegPalette.Orange)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showSourceDialog = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, LabRegPalette.DarkGreen),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = LabRegPalette.White, contentColor = LabRegPalette.DarkGreen),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("lab_add_photo_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = LabRegPalette.DarkGreen, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(dcText(lang, "Add Photo", "ఫోటో"), style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.DarkGreen), maxLines = 1)
                        }
                    }
                }
            }
        }
        if (!photoError.isNullOrBlank()) {
            Text(photoError, style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.Orange))
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            containerColor = LabRegPalette.White,
            title = { Text(dcText(lang, "Add Center Photo", "సెంటర్ ఫోటో ఎంచుకోండి"), style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen)) },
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
                        color = LabRegPalette.Cream,
                        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = LabRegPalette.DarkGreen)
                            Text(dcText(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి"), style = dcStyle(lang, 14.sp, FontWeight.SemiBold, LabRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showSourceDialog = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = LabRegPalette.Cream,
                        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = LabRegPalette.Orange)
                            Text(dcText(lang, "Select from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి"), style = dcStyle(lang, 14.sp, FontWeight.SemiBold, LabRegPalette.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(dcText(lang, "Cancel", "రద్దు"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
                }
            }
        )
    }
}

@Composable
private fun LabRequiredLabel(text: String, required: Boolean, lang: AppLanguage, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) {
                withStyle(SpanStyle(color = LabRegPalette.Orange, fontWeight = FontWeight.Bold)) { append("*") }
            }
        },
        style = dcStyle(lang, 13.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 16.sp),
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
    minHeightDp: Int = 42,
    trailingIcon: ImageVector? = null,
    trailingTextBadge: String? = null,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabRequiredLabel(text = label, required = required, lang = lang)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = LabRegPalette.White,
            border = BorderStroke(1.dp, LabRegPalette.Border),
            modifier = Modifier.fillMaxWidth().heightIn(min = minHeightDp.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = if (singleLine) 9.dp else 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = dcStyle(lang, 14.sp, FontWeight.Normal, LabRegPalette.Placeholder, lineHeight = 18.sp), maxLines = if (singleLine) 1 else 2, overflow = TextOverflow.Ellipsis)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = if (singleLine) 1 else 3,
                        textStyle = dcStyle(lang, 14.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 18.sp),
                        cursorBrush = SolidColor(LabRegPalette.Orange),
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                        modifier = Modifier.fillMaxWidth().then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                    )
                }
                if (trailingTextBadge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier.size(20.dp).border(1.dp, LabRegPalette.DarkGreen.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trailingTextBadge.take(2), style = dcStyle(AppLanguage.EN, 10.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 12.sp), maxLines = 1)
                    }
                } else if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(trailingIcon, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.55f), modifier = Modifier.size(16.dp))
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
    options: List<String>,
    lang: AppLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabRequiredLabel(text = label, required = required, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = LabRegPalette.White,
                border = BorderStroke(1.dp, LabRegPalette.Border),
                modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp).clickable { expanded = true }.then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        selectedValue.ifBlank { placeholder },
                        style = dcStyle(lang, 14.sp, if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium, if (selectedValue.isBlank()) LabRegPalette.Placeholder else LabRegPalette.DarkGreen, lineHeight = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(LabRegPalette.White)) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt, style = dcStyle(AppLanguage.EN, 13.5.sp, if (opt == selectedValue) FontWeight.Bold else FontWeight.Medium, if (opt == selectedValue) LabRegPalette.Orange else LabRegPalette.DarkGreen)) },
                        onClick = { onSelect(opt); expanded = false }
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
        LabRequiredLabel(text = dcText(lang, "Country", "దేశం"), required = true, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = LabRegPalette.White,
                border = BorderStroke(1.dp, LabRegPalette.Border),
                modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp).clickable { expanded = true }.testTag("lab_country_dropdown")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${labCountryFlag(selectedCountry)}  ${labCountryName(selectedCountry, lang)}", style = dcStyle(lang, 14.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(LabRegPalette.White)) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text("${labCountryFlag(mode)}  ${labCountryName(mode, lang)} (+${mode.dialCode})", style = dcStyle(lang, 13.5.sp, if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium, if (mode == selectedCountry) LabRegPalette.Orange else LabRegPalette.DarkGreen)) },
                        onClick = { onSelectCountry(mode); expanded = false }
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
    options: List<String>,
    leadingIcon: ImageVector,
    lang: AppLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = LabRegPalette.White,
            border = BorderStroke(1.dp, LabRegPalette.Border),
            modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp).clickable { expanded = true }.then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(leadingIcon, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.6f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(selectedValue.ifBlank { placeholder }, style = dcStyle(lang, 13.5.sp, if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium, if (selectedValue.isBlank()) LabRegPalette.Placeholder else LabRegPalette.DarkGreen, lineHeight = 16.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(17.dp))
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(LabRegPalette.White)) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = dcStyle(AppLanguage.EN, 13.5.sp, if (opt == selectedValue) FontWeight.Bold else FontWeight.Medium, if (opt == selectedValue) LabRegPalette.Orange else LabRegPalette.DarkGreen)) },
                    onClick = { onSelect(opt); expanded = false }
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
        color = LabRegPalette.White,
        border = BorderStroke(1.dp, LabRegPalette.Border),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, style = dcStyle(lang, 13.sp, FontWeight.Normal, LabRegPalette.Placeholder, lineHeight = 16.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = dcStyle(AppLanguage.EN, 13.5.sp, FontWeight.Medium, LabRegPalette.DarkGreen, lineHeight = 16.sp),
                    cursorBrush = SolidColor(LabRegPalette.Orange),
                    modifier = Modifier.fillMaxWidth().then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(trailingIcon, contentDescription = null, tint = LabRegPalette.DarkGreen.copy(alpha = 0.55f), modifier = Modifier.size(15.dp))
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

    fun handleUri(rawUri: Uri) {
        isProcessing = true
        onError(null)
        scope.launch {
            val prep = PartnerSecurityHelper.validateAndCopyDocument(context, rawUri)
            isProcessing = false
            when (prep) {
                is DocumentPrepareResult.Success -> onDocumentSelected(prep.localUri, prep.displayName, prep.mimeType)
                DocumentPrepareResult.TooLarge -> onError(dcText(lang, "Document must be less than 5 MB", "డాక్యుమెంట్ 5 MB కంటే తక్కువ ఉండాలి"))
                DocumentPrepareResult.InvalidDocument -> onError(dcText(lang, "Please select a valid PDF, JPG, or PNG file.", "సరైన PDF, JPG లేదా PNG ఫైల్ ఎంచుకోండి."))
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) handleUri(uri) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) handleUri(uri) }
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
            onError(dcText(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం."))
        }
    }

    val hasDoc = !selectedFileName.isNullOrBlank()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasDoc) LabRegPalette.LightGreen else LabRegPalette.White,
            border = BorderStroke(1.dp, if (hasDoc) LabRegPalette.DarkGreen else LabRegPalette.CardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(if (hasDoc) LabRegPalette.DarkGreen else LabRegPalette.SoftOrange),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = LabRegPalette.Orange, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(if (hasDoc) Icons.Rounded.Check else Icons.Outlined.UploadFile, contentDescription = null, tint = if (hasDoc) LabRegPalette.White else LabRegPalette.Orange, modifier = Modifier.size(21.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(dcText(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్"), style = dcStyle(lang, 15.sp, FontWeight.Bold, LabRegPalette.DarkGreen, lineHeight = 19.sp))
                    Text(
                        if (hasDoc) selectedFileName.orEmpty() else dcText(lang, "Lab license, accreditation certificate (PDF, JPG up to 5 MB)", "ల్యాబ్ లైసెన్స్, అక్రిడిటేషన్ సర్టిఫికేట్ (PDF, JPG గరిష్టంగా 5 MB)"),
                        style = dcStyle(lang, 12.sp, FontWeight.Medium, LabRegPalette.Muted, lineHeight = 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (hasDoc) {
                    IconButton(onClick = onClearDocument) { Icon(Icons.Rounded.Close, contentDescription = "Remove document", tint = LabRegPalette.Orange) }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, LabRegPalette.DarkGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("lab_upload_documents_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = LabRegPalette.DarkGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(dcText(lang, "Upload", "అప్‌లోడ్"), style = dcStyle(lang, 13.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
                    }
                }
            }
        }
        if (!docError.isNullOrBlank()) {
            Text(docError, style = dcStyle(lang, 12.sp, FontWeight.Bold, LabRegPalette.Orange), modifier = Modifier.padding(horizontal = 4.dp))
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = LabRegPalette.White,
            title = { Text(dcText(lang, "Upload Lab License", "ల్యాబ్ లైసెన్స్ అప్‌లోడ్"), style = dcStyle(lang, 17.sp, FontWeight.Bold, LabRegPalette.DarkGreen)) },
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
                        color = LabRegPalette.Cream,
                        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = LabRegPalette.DarkGreen)
                            Text(dcText(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి"), style = dcStyle(lang, 14.sp, FontWeight.SemiBold, LabRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = LabRegPalette.Cream,
                        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = LabRegPalette.Orange)
                            Text(dcText(lang, "Select Image from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి"), style = dcStyle(lang, 14.sp, FontWeight.SemiBold, LabRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = LabRegPalette.Cream,
                        border = BorderStroke(1.dp, LabRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = LabRegPalette.DarkGreen)
                            Text(dcText(lang, "Choose PDF Document", "PDF డాక్యుమెంట్ ఎంచుకోండి"), style = dcStyle(lang, 14.sp, FontWeight.SemiBold, LabRegPalette.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text(dcText(lang, "Cancel", "రద్దు"), style = dcStyle(lang, 13.5.sp, FontWeight.Bold, LabRegPalette.DarkGreen))
                }
            }
        )
    }
}
