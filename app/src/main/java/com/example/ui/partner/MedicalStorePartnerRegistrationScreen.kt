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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Exact 5-color palette requested for the Medical Store Partner Registration screen:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, light green #E8F5E9, white #FFFFFF.
 */
private object StoreRegPalette {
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

private val STORE_DAYS_OPTIONS = listOf(
    "Mon - Sun",
    "Mon - Sat",
    "Mon - Fri",
    "Tue - Sun",
    "24/7 Open"
)

private val DRUG_AUTHORITY_OPTIONS = listOf(
    "Andhra Pradesh DCA",
    "Telangana DCA",
    "Maharashtra FDA",
    "Karnataka Drugs Control Dept",
    "Tamil Nadu Drugs Control Dept",
    "Delhi Drugs Control Dept",
    "CDSCO (India)",
    "FDA (USA)",
    "MHRA (UK)",
    "DHA / MOH (UAE)",
    "Health Canada",
    "TGA (Australia)"
)

private fun storeCountryFlag(mode: CountryMode): String = when (mode) {
    CountryMode.INDIA -> "🇮🇳"
    CountryMode.USA -> "🇺🇸"
    CountryMode.UK -> "🇬🇧"
    CountryMode.UAE -> "🇦🇪"
    CountryMode.CANADA -> "🇨🇦"
    CountryMode.AUSTRALIA -> "🇦🇺"
}

private fun storeCountryName(mode: CountryMode, lang: AppLanguage): String = when (mode) {
    CountryMode.INDIA -> if (lang == AppLanguage.TE) "భారతదేశం" else "India"
    CountryMode.USA -> if (lang == AppLanguage.TE) "అమెరికా" else "USA"
    CountryMode.UK -> if (lang == AppLanguage.TE) "యూకే" else "UK"
    CountryMode.UAE -> if (lang == AppLanguage.TE) "యూఏఈ" else "UAE"
    CountryMode.CANADA -> if (lang == AppLanguage.TE) "కెనడా" else "Canada"
    CountryMode.AUSTRALIA -> if (lang == AppLanguage.TE) "ఆస్ట్రేలియా" else "Australia"
}

private fun msText(lang: AppLanguage, en: String, te: String): String =
    if (lang == AppLanguage.TE) te else en

private fun msStyle(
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

    // Rule 14: ALL fields open EMPTY with placeholder text only (no demo values).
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
                    val field = when (err.fieldKey) {
                        "license" -> msText(lang, "drug license number", "డ్రగ్ లైసెన్స్ నంబర్")
                        "mobile" -> msText(lang, "mobile number", "మొబైల్ నంబర్")
                        else -> msText(lang, "email address", "ఇమెయిల్")
                    }
                    msText(
                        lang,
                        "Already registered with this $field.",
                        "ఈ $field తో ఇప్పటికే పార్ట్‌నర్ నమోదు అయింది."
                    )
                } else {
                    err.message ?: msText(lang, "Submission failed. Please try again.", "సబ్మిట్ విఫలమైంది. మళ్లీ ప్రయత్నించండి.")
                }
            }
        }
    }

    fun onSubmitClick() {
        if (isSubmitting) return
        errorMsg = null

        when {
            ownerName.trim().length < 2 -> {
                errorMsg = msText(lang, "Please enter owner name.", "యజమాని పేరు నమోదు చేయండి.")
                return
            }
            storeName.trim().length < 2 -> {
                errorMsg = msText(lang, "Please enter store name.", "స్టోర్ పేరు నమోదు చేయండి.")
                return
            }
            mobile.trim().length < 6 -> {
                errorMsg = msText(lang, "Please enter a valid mobile number.", "సరైన మొబైల్ నంబర్ నమోదు చేయండి.")
                return
            }
            !email.trim().contains("@") || email.trim().length < 5 -> {
                errorMsg = msText(lang, "Please enter a valid email address.", "సరైన ఇమెయిల్ చిరునామా నమోదు చేయండి.")
                return
            }
            storeAddress.trim().length < 4 -> {
                errorMsg = msText(lang, "Please enter full store address.", "పూర్తి స్టోర్ చిరునామా నమోదు చేయండి.")
                return
            }
            city.trim().length < 2 -> {
                errorMsg = msText(lang, "Please enter city name.", "నగరం పేరు నమోదు చేయండి.")
                return
            }
            storeDays.trim().isEmpty() || storeTimeRange.trim().isEmpty() -> {
                errorMsg = msText(lang, "Please enter store days and timings.", "స్టోర్ రోజులు మరియు సమయాలు నమోదు చేయండి.")
                return
            }
            drugLicenseNo.trim().length < 2 -> {
                errorMsg = msText(lang, "Please enter drug license number.", "డ్రగ్ లైసెన్స్ నంబర్ నమోదు చేయండి.")
                return
            }
            licenseValidity.trim().isEmpty() -> {
                errorMsg = msText(lang, "Please select license validity date.", "లైసెన్స్ గడువు తేదీని ఎంచుకోండి.")
                return
            }
            drugAuthority.trim().isEmpty() -> {
                errorMsg = msText(lang, "Please select State Drug Authority.", "స్టేట్ డ్రగ్ అథారిటీని ఎంచుకోండి.")
                return
            }
            homeDeliveryAvailable && (deliveryChargeText.trim().toDoubleOrNull() == null || deliveryChargeText.trim().toDouble() < 0) -> {
                errorMsg = msText(lang, "Please enter valid delivery charge.", "సరైన డెలివరీ ఛార్జ్ నమోదు చేయండి.")
                return
            }
            homeDeliveryAvailable && (minOrderAmountText.trim().toDoubleOrNull() == null || minOrderAmountText.trim().toDouble() < 0) -> {
                errorMsg = msText(lang, "Please enter valid minimum order amount.", "సరైన కనీస ఆర్డర్ మొత్తం నమోదు చేయండి.")
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = msText(lang, "Drug license document upload is compulsory.", "డ్రగ్ లైసెన్స్ డాక్యుమెంట్ అప్‌లోడ్ తప్పనిసరి.")
                return
            }
            !termsAccepted -> {
                errorMsg = msText(lang, "Please agree to the VelaCare Partner Terms.", "దయచేసి VelaCare పార్ట్‌నర్ నిబంధనలను అంగీకరించండి.")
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
            .background(StoreRegPalette.Cream)
            .navigationBarsPadding()
            .testTag("medical_store_registration_screen")
    ) {
        // 1. Top row
        StoreRegTopBar(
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
                        text = msText(lang, "Partner Registration", "పార్ట్‌నర్ నమోదు"),
                        style = msStyle(lang, 28.sp, FontWeight.ExtraBold, StoreRegPalette.DarkGreen, lineHeight = 33.sp),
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
                            color = StoreRegPalette.Orange,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = msText(lang, "Complete details\nfor quick approval", "త్వరిత ఆమోదానికి\nవివరాలు పూర్తి చేయండి"),
                    style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 16.sp, textAlign = TextAlign.End),
                    maxLines = 2
                )
            }

            // 3. White Selected Partner Type Card
            StoreSelectedTypeCard(lang = lang)

            // 4. Step indicator row
            StoreStepIndicatorRow(lang = lang)

            // 5. White Card: "Store & Owner Details"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StoreRegPalette.White,
                border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StoreCardHeaderRow(
                        icon = Icons.Outlined.Storefront,
                        title = msText(lang, "Store & Owner Details", "స్టోర్ & యజమాని వివరాలు"),
                        lang = lang,
                        badgeText = msText(lang, "Step 1 of 1", "దశ 1 / 1")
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
                            label = msText(lang, "Owner Name", "యజమాని పేరు"),
                            required = true,
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            placeholder = msText(lang, "Enter owner name", "యజమాని పేరు"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            testTag = "store_owner_name_input"
                        )
                        StoreTextField(
                            label = msText(lang, "Store Name", "స్టోర్ పేరు"),
                            required = true,
                            value = storeName,
                            onValueChange = { storeName = it },
                            placeholder = msText(lang, "Enter store name", "స్టోర్ పేరు"),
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
                            label = msText(lang, "Mobile Number", "మొబైల్ నంబర్"),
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
                            testTag = "store_mobile_input"
                        )
                        StoreTextField(
                            label = msText(lang, "Email Address", "ఇమెయిల్ చిరునామా"),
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
                        label = msText(lang, "Store Address", "స్టోర్ చిరునామా"),
                        required = true,
                        value = storeAddress,
                        onValueChange = { storeAddress = it },
                        placeholder = msText(lang, "Shop no., street, area & postal code", "షాప్ నం., వీధి, ప్రాంతం & పిన్ కోడ్"),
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
                            label = msText(lang, "City", "నగరం"),
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = msText(lang, "Enter city", "నగరం పేరు"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "store_city_input"
                        )
                    }

                    // Store Timings*: day dropdown and time
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StoreRequiredLabel(
                            text = msText(lang, "Store Timings", "స్టోర్ సమయాలు"),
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
                                placeholder = msText(lang, "Days", "రోజులు"),
                                options = STORE_DAYS_OPTIONS,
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
                color = StoreRegPalette.White,
                border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StoreCardHeaderRow(
                        icon = Icons.Outlined.Shield,
                        title = msText(lang, "Drug License Information", "డ్రగ్ లైసెన్స్ వివరాలు"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    // Drug License No.* | License Validity* date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreTextField(
                            label = msText(lang, "Drug License No.", "డ్రగ్ లైసెన్స్ నం."),
                            required = true,
                            value = drugLicenseNo,
                            onValueChange = { drugLicenseNo = it },
                            placeholder = msText(lang, "License number", "లైసెన్స్ నంబర్"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "store_license_input"
                        )
                        StoreDateField(
                            label = msText(lang, "License Validity", "లైసెన్స్ గడువు"),
                            required = true,
                            value = licenseValidity,
                            placeholder = msText(lang, "Select date", "తేదీ ఎంచుకోండి"),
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
                            label = msText(lang, "State Drug Authority", "స్టేట్ డ్రగ్ అథారిటీ"),
                            required = true,
                            selectedValue = drugAuthority,
                            placeholder = msText(lang, "Select authority", "అథారిటీ ఎంచుకోండి"),
                            options = DRUG_AUTHORITY_OPTIONS,
                            lang = lang,
                            onSelect = { drugAuthority = it },
                            modifier = Modifier.weight(1f),
                            testTag = "store_authority_dropdown"
                        )
                        StoreTextField(
                            label = msText(lang, "GST Number (Optional)", "GST నంబర్ (ఐచ్ఛికం)"),
                            required = false,
                            value = gstNumber,
                            onValueChange = { gstNumber = it.uppercase() },
                            placeholder = msText(lang, "Enter GST number", "GST నంబర్"),
                            lang = lang,
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "store_gst_input"
                        )
                    }

                    StoreMintNoteStrip(
                        icon = Icons.Rounded.VerifiedUser,
                        text = msText(
                            lang,
                            "Your drug license will be verified by our admin team before approval.",
                            "ఆమోదానికి ముందు మా అడ్మిన్ బృందం మీ డ్రగ్ లైసెన్స్‌ను ధృవీకరిస్తుంది."
                        ),
                        lang = lang
                    )
                }
            }

            // 7. White Card: "Home Delivery"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StoreRegPalette.White,
                border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StoreCardHeaderRow(
                        icon = Icons.Outlined.LocalShipping,
                        title = msText(lang, "Home Delivery", "హోమ్ డెలివరీ"),
                        lang = lang,
                        showTrailingCheck = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StoreRequiredLabel(
                            text = msText(lang, "Home Delivery Available", "హోమ్ డెలివరీ ఉందా"),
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
                                label = msText(
                                    lang,
                                    "Delivery Charge (${currencySymbol.trim()})",
                                    "డెలివరీ ఛార్జ్ (${currencySymbol.trim()})"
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
                                label = msText(
                                    lang,
                                    "Minimum Order Amount (${currencySymbol.trim()})",
                                    "కనీస ఆర్డర్ (${currencySymbol.trim()})"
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
                        text = msText(
                            lang,
                            "Orders above the minimum amount qualify for home delivery.",
                            "కనీస ఆర్డర్ మొత్తానికి మించిన ఆర్డర్లు హోమ్ డెలివరీకి అర్హులు."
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
                        checkedColor = StoreRegPalette.DarkGreen,
                        uncheckedColor = StoreRegPalette.DarkGreen.copy(alpha = 0.55f),
                        checkmarkColor = StoreRegPalette.White
                    ),
                    modifier = Modifier.testTag("store_terms_checkbox")
                )
                Text(
                    text = buildAnnotatedString {
                        if (lang == AppLanguage.TE) {
                            append("నేను VelaCare ")
                            withStyle(
                                SpanStyle(
                                    color = StoreRegPalette.DarkGreen,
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
                                    color = StoreRegPalette.DarkGreen,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("Partner Terms")
                            }
                            append(" & verify that the details provided are correct.")
                        }
                    },
                    style = msStyle(lang, 12.5.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 17.sp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTermsDialog = true }
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StoreRegPalette.SoftOrange,
                    border = BorderStroke(1.dp, StoreRegPalette.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = msStyle(lang, 12.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 17.sp),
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
                    containerColor = StoreRegPalette.Orange,
                    contentColor = StoreRegPalette.White,
                    disabledContainerColor = StoreRegPalette.Orange.copy(alpha = 0.55f),
                    disabledContentColor = StoreRegPalette.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("store_submit_approval_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = StoreRegPalette.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = msText(lang, "Submit for Approval", "ఆమోదం కోసం సమర్పించండి"),
                    style = msStyle(lang, 16.sp, FontWeight.Bold, StoreRegPalette.White, lineHeight = 20.sp)
                )
                if (!isSubmitting) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(StoreRegPalette.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = StoreRegPalette.White,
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
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = StoreRegPalette.DarkGreen,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = msText(
                        lang,
                        "Admin approval required • Usually within 24-48 hours",
                        "అడ్మిన్ ఆమోదం అవసరం • సాధారణంగా 24-48 గంటల్లో"
                    ),
                    style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 16.sp),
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
            containerColor = StoreRegPalette.White,
            title = {
                Text(
                    msText(lang, "VelaCare Partner Terms", "VelaCare పార్ట్‌నర్ నిబంధనలు"),
                    style = msStyle(lang, 17.sp, FontWeight.Bold, StoreRegPalette.DarkGreen)
                )
            },
            text = {
                Text(
                    text = msText(
                        lang,
                        "I confirm that all store details, drug license number, validity date, delivery charges, and documents provided are accurate and genuine. I understand VelaCare will verify my drug license before activation.",
                        "నేను ఇచ్చిన స్టోర్ వివరాలు, డ్రగ్ లైసెన్స్ నంబర్, గడువు తేదీ, డెలివరీ ఛార్జీలు మరియు డాక్యుమెంట్లు నిజమైనవి అని ధృవీకరిస్తున్నాను. ఆమోదానికి ముందు VelaCare మా లైసెన్స్‌ను పరిశీలిస్తుంది."
                    ),
                    style = msStyle(lang, 13.5.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 20.sp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        termsAccepted = true
                        showTermsDialog = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StoreRegPalette.DarkGreen)
                ) {
                    Text(msText(lang, "I Agree", "అంగీకరిస్తున్నాను"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text(msText(lang, "Close", "మూసివేయి"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
                }
            }
        )
    }

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyDialog = false },
            containerColor = StoreRegPalette.White,
            title = {
                Text(
                    text = msText(lang, "Quick Identity Verification", "గుర్తింపు ధృవీకరణ"),
                    style = msStyle(lang, 17.sp, FontWeight.Bold, StoreRegPalette.DarkGreen)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = msText(
                            lang,
                            "Please verify your mobile number via OTP and email before submitting your medical store.",
                            "మీ మెడికల్ స్టోర్ సబ్మిట్ చేయడానికి ముందు మొబైల్ OTP మరియు ఇమెయిల్ ధృవీకరించండి."
                        ),
                        style = msStyle(lang, 12.5.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 18.sp)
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
                                msText(lang, "Complete both OTP and email verification.", "OTP మరియు ఇమెయిల్ ధృవీకరణ పూర్తి చేయండి."),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = mobileVerified && emailVerified,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StoreRegPalette.Orange,
                        disabledContainerColor = StoreRegPalette.Orange.copy(alpha = 0.4f)
                    )
                ) {
                    Text(msText(lang, "Complete & Submit", "సబ్మిట్ చేయండి"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDialog = false }) {
                    Text(msText(lang, "Cancel", "రద్దు"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
                }
            }
        )
    }
}

@Composable
private fun StoreRegTopBar(
    lang: AppLanguage,
    onBack: () -> Unit,
    onHelp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StoreRegPalette.Cream)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = StoreRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("store_reg_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = msText(lang, "Back", "వెనక్కి"),
                    tint = StoreRegPalette.DarkGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VelaCareLogo(size = 36.dp, showBorder = true)
                VelaCareWordmark(fontSize = 23.sp, onDark = false)
            }
            Text(
                text = "SUGAR • BP • TABLETS",
                style = msStyle(AppLanguage.EN, 11.sp, FontWeight.Bold, StoreRegPalette.Muted, lineHeight = 14.sp)
            )
        }

        Surface(
            onClick = onHelp,
            shape = CircleShape,
            color = StoreRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("store_reg_help_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = msText(lang, "Help", "సహాయం"),
                    tint = StoreRegPalette.DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun StoreSelectedTypeCard(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StoreRegPalette.White,
        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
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
                    .background(StoreRegPalette.LightGreen),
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
                    color = StoreRegPalette.SoftOrange
                ) {
                    Text(
                        text = msText(lang, "SELECTED PARTNER TYPE", "ఎంచుకున్న పార్ట్‌నర్ రకం"),
                        style = msStyle(lang, 11.sp, FontWeight.ExtraBold, StoreRegPalette.Orange, lineHeight = 13.sp),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = msText(lang, "Medical Store", "మెడికల్ స్టోర్"),
                        style = msStyle(lang, 20.sp, FontWeight.ExtraBold, StoreRegPalette.DarkGreen, lineHeight = 24.sp),
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StoreRegPalette.SoftOrange,
                        border = BorderStroke(0.6.dp, StoreRegPalette.SoftOrangeBorder)
                    ) {
                        Text(
                            text = msText(lang, "For Stores & Pharmacies", "స్టోర్లు & ఫార్మసీలకు"),
                            style = msStyle(lang, 11.sp, FontWeight.Bold, StoreRegPalette.Orange, lineHeight = 13.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = msText(
                        lang,
                        "Serve customers, manage orders & grow\nyour medicine business.",
                        "కస్టమర్లకు సేవ అందించండి, ఆర్డర్లు నిర్వహించండి\n& మీ మందుల వ్యాపారం పెంచుకోండి."
                    ),
                    style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 16.sp),
                    maxLines = 2
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(StoreRegPalette.LightGreen),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(StoreRegPalette.DarkGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = StoreRegPalette.White,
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
        val fillMint = StoreRegPalette.DarkGreen.copy(alpha = 0.14f)

        // Roof awning
        val awning = Path().apply {
            moveTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.34f)
            close()
        }
        drawPath(awning, color = fillMint)
        drawPath(awning, color = StoreRegPalette.DarkGreen, style = stroke)

        // Awning scallop dividers
        for (i in 1..3) {
            val x = w * (0.12f + i * 0.19f)
            drawLine(
                color = StoreRegPalette.DarkGreen,
                start = Offset(x, h * 0.14f),
                end = Offset(x, h * 0.34f),
                strokeWidth = 1.6.dp.toPx()
            )
        }

        // Store body
        drawRoundRect(
            color = fillMint,
            topLeft = Offset(w * 0.16f, h * 0.38f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = StoreRegPalette.DarkGreen,
            topLeft = Offset(w * 0.16f, h * 0.38f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke
        )

        // Plus cross on left window
        drawLine(
            color = StoreRegPalette.DarkGreen,
            start = Offset(w * 0.35f, h * 0.50f),
            end = Offset(w * 0.35f, h * 0.72f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = StoreRegPalette.DarkGreen,
            start = Offset(w * 0.24f, h * 0.61f),
            end = Offset(w * 0.46f, h * 0.61f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Shelf / pill bottles on right
        drawRect(
            color = StoreRegPalette.DarkGreen,
            topLeft = Offset(w * 0.58f, h * 0.54f),
            size = Size(w * 0.14f, h * 0.22f),
            style = Stroke(width = 1.8.dp.toPx())
        )
        // Base ground line
        drawLine(
            color = StoreRegPalette.DarkGreen,
            start = Offset(w * 0.10f, h * 0.86f),
            end = Offset(w * 0.90f, h * 0.86f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun StoreStepIndicatorRow(lang: AppLanguage) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(StoreRegPalette.DarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = StoreRegPalette.White, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .padding(horizontal = 6.dp)
                    .background(StoreRegPalette.DarkGreen, RoundedCornerShape(999.dp))
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(StoreRegPalette.Orange),
                contentAlignment = Alignment.Center
            ) {
                Text("2", style = msStyle(AppLanguage.EN, 13.sp, FontWeight.ExtraBold, StoreRegPalette.White, lineHeight = 14.sp))
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .padding(horizontal = 6.dp)
            ) {
                drawLine(
                    color = StoreRegPalette.DarkGreen.copy(alpha = 0.26f),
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
                    .background(StoreRegPalette.White)
                    .border(1.5.dp, StoreRegPalette.DarkGreen.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("3", style = msStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, StoreRegPalette.Muted, lineHeight = 14.sp))
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = msText(lang, "Your Details", "మీ వివరాలు"),
                style = msStyle(lang, 12.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 15.sp),
                modifier = Modifier.weight(1f)
            )
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(msText(lang, "Verification", "ధృవీకరణ"), style = msStyle(lang, 12.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 15.sp))
                Text(msText(lang, "Under review", "పరిశీలనలో"), style = msStyle(lang, 11.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 13.sp))
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(msText(lang, "Approval", "ఆమోదం"), style = msStyle(lang, 12.sp, FontWeight.SemiBold, StoreRegPalette.Muted, lineHeight = 15.sp))
                Text(msText(lang, "Admin review", "అడ్మిన్ సమీక్ష"), style = msStyle(lang, 11.sp, FontWeight.Medium, StoreRegPalette.Placeholder, lineHeight = 13.sp))
            }
        }
    }
}

@Composable
private fun StoreCardHeaderRow(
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
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(StoreRegPalette.LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = StoreRegPalette.DarkGreen, modifier = Modifier.size(17.dp))
        }
        Text(
            text = title,
            style = msStyle(lang, 17.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 21.sp),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(shape = RoundedCornerShape(8.dp), color = StoreRegPalette.SoftOrange) {
                Text(
                    text = badgeText,
                    style = msStyle(lang, 11.sp, FontWeight.Bold, StoreRegPalette.Orange, lineHeight = 14.sp),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        } else if (showTrailingCheck) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = StoreRegPalette.DarkGreen, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun StoreMintNoteStrip(
    icon: ImageVector,
    text: String,
    lang: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StoreRegPalette.LightGreen,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = StoreRegPalette.DarkGreen, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 16.sp)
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
        color = StoreRegPalette.White,
        border = BorderStroke(1.dp, StoreRegPalette.Border)
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onSelect(true) },
                shape = RoundedCornerShape(999.dp),
                color = if (selectedYes) StoreRegPalette.DarkGreen else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .testTag("store_home_delivery_yes")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = msText(lang, "Yes", "అవును"),
                        style = msStyle(lang, 12.5.sp, FontWeight.Bold, if (selectedYes) StoreRegPalette.White else StoreRegPalette.DarkGreen)
                    )
                    if (selectedYes) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = StoreRegPalette.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Surface(
                onClick = { onSelect(false) },
                shape = RoundedCornerShape(999.dp),
                color = if (!selectedYes) StoreRegPalette.DarkGreen else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .testTag("store_home_delivery_no")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msText(lang, "No", "కాదు"),
                        style = msStyle(lang, 12.5.sp, FontWeight.Bold, if (!selectedYes) StoreRegPalette.White else StoreRegPalette.Muted)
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

    fun handlePhoto(rawUri: Uri) {
        isProcessing = true
        onPhotoError(null)
        scope.launch {
            val res = PartnerPhotoHelper.validateAndSquareCrop(context, rawUri)
            isProcessing = false
            when (res) {
                is PhotoPrepareResult.Success -> onLocalPhotoSelected(res.croppedUri)
                PhotoPrepareResult.TooLarge -> onPhotoError(msText(lang, "Photo must be less than 5 MB", "ఫోటో 5 MB కంటే తక్కువ ఉండాలి"))
                PhotoPrepareResult.InvalidImage -> onPhotoError(msText(lang, "Please choose a valid JPG or PNG photo.", "సరైన JPG లేదా PNG ఫోటో ఎంచుకోండి."))
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) handlePhoto(uri)
    }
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
            onPhotoError(msText(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం."))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StoreRegPalette.LightGreen,
            border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.size(66.dp)) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(StoreRegPalette.White.copy(alpha = 0.72f))
                            .clickable { showSourceDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = StoreRegPalette.DashedRing,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                                )
                            )
                        }
                        if (localPhotoUri != null) {
                            SubcomposeAsyncImage(
                                model = localPhotoUri,
                                contentDescription = msText(lang, "Store photo preview", "స్టోర్ ఫోటో"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = StoreRegPalette.DarkGreen.copy(alpha = 0.55f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = (-1).dp, y = (-1).dp)
                            .clip(CircleShape)
                            .background(StoreRegPalette.DarkGreen)
                            .border(1.5.dp, StoreRegPalette.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = StoreRegPalette.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = msText(lang, "Add Store Photo", "స్టోర్ ఫోటో జోడించండి"),
                        style = msStyle(lang, 15.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 19.sp)
                    )
                    Text(
                        text = msText(lang, "Shown to customers after approval", "ఆమోదం తర్వాత కస్టమర్లకు కనిపిస్తుంది"),
                        style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 15.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Image, contentDescription = null, tint = StoreRegPalette.Muted, modifier = Modifier.size(13.dp))
                        Text(
                            text = "JPG, PNG up to 5 MB",
                            style = msStyle(AppLanguage.EN, 11.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 14.sp)
                        )
                    }
                }

                if (localPhotoUri != null) {
                    IconButton(onClick = { onLocalPhotoSelected(null) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = StoreRegPalette.Orange)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showSourceDialog = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, StoreRegPalette.DarkGreen),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = StoreRegPalette.White,
                            contentColor = StoreRegPalette.DarkGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("store_add_photo_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = StoreRegPalette.DarkGreen, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = msText(lang, "Add Photo", "ఫోటో"),
                                style = msStyle(lang, 12.sp, FontWeight.Bold, StoreRegPalette.DarkGreen),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        if (!photoError.isNullOrBlank()) {
            Text(photoError, style = msStyle(lang, 12.sp, FontWeight.Bold, StoreRegPalette.Orange))
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            containerColor = StoreRegPalette.White,
            title = {
                Text(msText(lang, "Add Store Photo", "స్టోర్ ఫోటో ఎంచుకోండి"), style = msStyle(lang, 17.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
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
                        color = StoreRegPalette.Cream,
                        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = StoreRegPalette.DarkGreen)
                            Text(msText(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి"), style = msStyle(lang, 14.sp, FontWeight.SemiBold, StoreRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showSourceDialog = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = StoreRegPalette.Cream,
                        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = StoreRegPalette.Orange)
                            Text(msText(lang, "Select from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి"), style = msStyle(lang, 14.sp, FontWeight.SemiBold, StoreRegPalette.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(msText(lang, "Cancel", "రద్దు"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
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
                withStyle(SpanStyle(color = StoreRegPalette.Orange, fontWeight = FontWeight.Bold)) {
                    append("*")
                }
            }
        },
        style = msStyle(lang, 13.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 16.sp),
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
    minHeightDp: Int = 42,
    trailingIcon: ImageVector? = null,
    trailingTextBadge: String? = null,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(text = label, required = required, lang = lang)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = StoreRegPalette.White,
            border = BorderStroke(1.dp, StoreRegPalette.Border),
            modifier = Modifier.fillMaxWidth().heightIn(min = minHeightDp.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = if (singleLine) 9.dp else 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = msStyle(lang, 14.sp, FontWeight.Normal, StoreRegPalette.Placeholder, lineHeight = 18.sp),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = if (singleLine) 1 else 3,
                        textStyle = msStyle(lang, 14.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 18.sp),
                        cursorBrush = SolidColor(StoreRegPalette.Orange),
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
                            .border(1.dp, StoreRegPalette.DarkGreen.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = trailingTextBadge.take(2),
                            style = msStyle(AppLanguage.EN, 10.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 12.sp),
                            maxLines = 1
                        )
                    }
                } else if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = StoreRegPalette.DarkGreen.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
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
            shape = RoundedCornerShape(10.dp),
            color = StoreRegPalette.White,
            border = BorderStroke(1.dp, StoreRegPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clickable(onClick = onClick)
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value.ifBlank { placeholder },
                    style = msStyle(
                        lang,
                        14.sp,
                        if (value.isBlank()) FontWeight.Normal else FontWeight.Medium,
                        if (value.isBlank()) StoreRegPalette.Placeholder else StoreRegPalette.DarkGreen,
                        lineHeight = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.6f), modifier = Modifier.size(15.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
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
    options: List<String>,
    lang: AppLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StoreRequiredLabel(text = label, required = required, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StoreRegPalette.White,
                border = BorderStroke(1.dp, StoreRegPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clickable { expanded = true }
                    .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedValue.ifBlank { placeholder },
                        style = msStyle(
                            lang,
                            14.sp,
                            if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                            if (selectedValue.isBlank()) StoreRegPalette.Placeholder else StoreRegPalette.DarkGreen,
                            lineHeight = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(StoreRegPalette.White)
            ) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                opt,
                                style = msStyle(
                                    AppLanguage.EN,
                                    13.5.sp,
                                    if (opt == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                    if (opt == selectedValue) StoreRegPalette.Orange else StoreRegPalette.DarkGreen
                                )
                            )
                        },
                        onClick = {
                            onSelect(opt)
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
        StoreRequiredLabel(text = msText(lang, "Country", "దేశం"), required = true, lang = lang)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StoreRegPalette.White,
                border = BorderStroke(1.dp, StoreRegPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clickable { expanded = true }
                    .testTag("store_country_dropdown")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${storeCountryFlag(selectedCountry)}  ${storeCountryName(selectedCountry, lang)}",
                        style = msStyle(lang, 14.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(StoreRegPalette.White)
            ) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                "${storeCountryFlag(mode)}  ${storeCountryName(mode, lang)} (+${mode.dialCode})",
                                style = msStyle(
                                    lang,
                                    13.5.sp,
                                    if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                    if (mode == selectedCountry) StoreRegPalette.Orange else StoreRegPalette.DarkGreen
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
private fun StoreInlineDropdown(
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
            color = StoreRegPalette.White,
            border = BorderStroke(1.dp, StoreRegPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clickable { expanded = true }
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(leadingIcon, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.6f), modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = selectedValue.ifBlank { placeholder },
                    style = msStyle(
                        lang,
                        13.5.sp,
                        if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                        if (selectedValue.isBlank()) StoreRegPalette.Placeholder else StoreRegPalette.DarkGreen,
                        lineHeight = 16.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.65f), modifier = Modifier.size(17.dp))
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(StoreRegPalette.White)
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            opt,
                            style = msStyle(
                                AppLanguage.EN,
                                13.5.sp,
                                if (opt == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                if (opt == selectedValue) StoreRegPalette.Orange else StoreRegPalette.DarkGreen
                            )
                        )
                    },
                    onClick = {
                        onSelect(opt)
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
        color = StoreRegPalette.White,
        border = BorderStroke(1.dp, StoreRegPalette.Border),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = msStyle(lang, 13.sp, FontWeight.Normal, StoreRegPalette.Placeholder, lineHeight = 16.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = msStyle(AppLanguage.EN, 13.5.sp, FontWeight.Medium, StoreRegPalette.DarkGreen, lineHeight = 16.sp),
                    cursorBrush = SolidColor(StoreRegPalette.Orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(trailingIcon, contentDescription = null, tint = StoreRegPalette.DarkGreen.copy(alpha = 0.55f), modifier = Modifier.size(15.dp))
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

    fun handleUri(rawUri: Uri) {
        isProcessing = true
        onError(null)
        scope.launch {
            val prep = PartnerSecurityHelper.validateAndCopyDocument(context, rawUri)
            isProcessing = false
            when (prep) {
                is DocumentPrepareResult.Success -> onDocumentSelected(prep.localUri, prep.displayName, prep.mimeType)
                DocumentPrepareResult.TooLarge -> onError(msText(lang, "Document must be less than 5 MB", "డాక్యుమెంట్ 5 MB కంటే తక్కువ ఉండాలి"))
                DocumentPrepareResult.InvalidDocument -> onError(msText(lang, "Please select a valid PDF, JPG, or PNG file.", "సరైన PDF, JPG లేదా PNG ఫైల్ ఎంచుకోండి."))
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
            onError(msText(lang, "Camera permission is required.", "కెమెరా అనుమతి అవసరం."))
        }
    }

    val hasDoc = !selectedFileName.isNullOrBlank()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasDoc) StoreRegPalette.LightGreen else StoreRegPalette.White,
            border = BorderStroke(1.dp, if (hasDoc) StoreRegPalette.DarkGreen else StoreRegPalette.CardBorder),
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
                        .background(if (hasDoc) StoreRegPalette.DarkGreen else StoreRegPalette.SoftOrange),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = StoreRegPalette.Orange, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(
                            imageVector = if (hasDoc) Icons.Rounded.Check else Icons.Outlined.UploadFile,
                            contentDescription = null,
                            tint = if (hasDoc) StoreRegPalette.White else StoreRegPalette.Orange,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = msText(lang, "Upload Documents", "డాక్యుమెంట్లు అప్‌లోడ్"),
                        style = msStyle(lang, 15.sp, FontWeight.Bold, StoreRegPalette.DarkGreen, lineHeight = 19.sp)
                    )
                    Text(
                        text = if (hasDoc) {
                            selectedFileName.orEmpty()
                        } else {
                            msText(
                                lang,
                                "Drug license, store photo, GST certificate (PDF, JPG up to 5 MB)",
                                "డ్రగ్ లైసెన్స్, స్టోర్ ఫోటో, GST సర్టిఫికేట్ (PDF, JPG గరిష్టంగా 5 MB)"
                            )
                        },
                        style = msStyle(lang, 12.sp, FontWeight.Medium, StoreRegPalette.Muted, lineHeight = 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasDoc) {
                    IconButton(onClick = onClearDocument) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove document", tint = StoreRegPalette.Orange)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, StoreRegPalette.DarkGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("store_upload_documents_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = StoreRegPalette.DarkGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(msText(lang, "Upload", "అప్‌లోడ్"), style = msStyle(lang, 13.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
                    }
                }
            }
        }
        if (!docError.isNullOrBlank()) {
            Text(docError, style = msStyle(lang, 12.sp, FontWeight.Bold, StoreRegPalette.Orange), modifier = Modifier.padding(horizontal = 4.dp))
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = StoreRegPalette.White,
            title = {
                Text(msText(lang, "Upload Drug License", "డ్రగ్ లైసెన్స్ అప్‌లోడ్"), style = msStyle(lang, 17.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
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
                        color = StoreRegPalette.Cream,
                        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = StoreRegPalette.DarkGreen)
                            Text(msText(lang, "Take Photo with Camera", "కెమెరాతో ఫోటో తీయండి"), style = msStyle(lang, 14.sp, FontWeight.SemiBold, StoreRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = StoreRegPalette.Cream,
                        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = StoreRegPalette.Orange)
                            Text(msText(lang, "Select Image from Gallery", "గ్యాలరీ నుండి ఎంచుకోండి"), style = msStyle(lang, 14.sp, FontWeight.SemiBold, StoreRegPalette.DarkGreen))
                        }
                    }
                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = StoreRegPalette.Cream,
                        border = BorderStroke(1.dp, StoreRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = StoreRegPalette.DarkGreen)
                            Text(msText(lang, "Choose PDF Document", "PDF డాక్యుమెంట్ ఎంచుకోండి"), style = msStyle(lang, 14.sp, FontWeight.SemiBold, StoreRegPalette.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text(msText(lang, "Cancel", "రద్దు"), style = msStyle(lang, 13.5.sp, FontWeight.Bold, StoreRegPalette.DarkGreen))
                }
            }
        )
    }
}
