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
import com.example.firebase.DocumentPrepareResult
import com.example.firebase.DuplicatePartnerFieldException
import com.example.firebase.PartnerPhotoHelper
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerSecurityHelper
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.sahayam.VelaCareLogo
import com.example.ui.sahayam.VelaCareWordmark
import com.example.ui.theme.JakartaFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

/**
 * Exact 5-color palette requested for the Doctor Partner Registration screen:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, light green #E8F5E9, white #FFFFFF.
 */
private object DocRegPalette {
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
}

private val QUALIFICATION_OPTIONS = listOf(
    "MBBS",
    "MBBS, MD (General)",
    "MBBS, MD (Internal Medicine)",
    "MBBS, MS",
    "MBBS, DNB",
    "MBBS, DM (Endocrinology)",
    "MBBS, DM (Cardiology)",
    "BDS, MDS",
    "BAMS",
    "BHMS",
    "MD / DO"
)

private val SPECIALIZATION_OPTIONS = listOf(
    "General Physician",
    "Diabetologist",
    "Cardiologist",
    "Endocrinologist",
    "Internal Medicine",
    "Nephrologist",
    "Neurologist",
    "Pediatrician",
    "Gynecologist",
    "Dermatologist",
    "Orthopedic"
)

private val EXPERIENCE_OPTIONS = listOf(
    "1 Year", "2 Years", "3 Years", "5 Years", "8 Years",
    "10 Years", "12 Years", "15 Years", "20+ Years"
)

private val MEDICAL_COUNCIL_OPTIONS = listOf(
    "Andhra Pradesh Medical Council",
    "Telangana State Medical Council",
    "Maharashtra Medical Council",
    "Karnataka Medical Council",
    "Tamil Nadu Medical Council",
    "Delhi Medical Council",
    "National Medical Commission (NMC)",
    "General Medical Council (UK)",
    "State Medical Board (USA)",
    "DHA / HAAD / MOH (UAE)",
    "Provincial College (Canada)",
    "AHPRA (Australia)"
)

private val CLINIC_DAYS_OPTIONS = listOf(
    "Mon - Sat",
    "Mon - Fri",
    "Mon - Sun",
    "Tue - Sun",
    "Weekends Only"
)

private fun countryFlagEmoji(mode: CountryMode): String = when (mode) {
    CountryMode.INDIA -> "🇮🇳"
    CountryMode.USA -> "🇺🇸"
    CountryMode.UK -> "🇬🇧"
    CountryMode.UAE -> "🇦🇪"
    CountryMode.CANADA -> "🇨🇦"
    CountryMode.AUSTRALIA -> "🇦🇺"
}

private fun countryShortName(mode: CountryMode): String = when (mode) {
    CountryMode.INDIA -> "India"
    CountryMode.USA -> "USA"
    CountryMode.UK -> "UK"
    CountryMode.UAE -> "UAE"
    CountryMode.CANADA -> "Canada"
    CountryMode.AUSTRALIA -> "Australia"
}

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

    // Rule 15: ALL fields open EMPTY with placeholder text only (no demo values pre-filled).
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
                        "license" -> "A doctor is already registered with this license number."
                        "mobile" -> "A partner is already registered with this mobile number."
                        else -> "A partner is already registered with this email address."
                    }
                } else {
                    err.message ?: "Submission failed. Please try again."
                }
            }
        }
    }

    fun onSubmitClick() {
        if (isSubmitting) return
        errorMsg = null

        when {
            fullName.trim().length < 2 -> {
                errorMsg = "Please enter your full name."
                return
            }
            mobile.trim().length < 6 -> {
                errorMsg = "Please enter a valid mobile number."
                return
            }
            !email.trim().contains("@") || email.trim().length < 5 -> {
                errorMsg = "Please enter a valid email address."
                return
            }
            qualification.trim().isEmpty() -> {
                errorMsg = "Please select your qualification."
                return
            }
            stateMedicalCouncil.trim().isEmpty() -> {
                errorMsg = "Please select your State Medical Council."
                return
            }
            registrationNo.trim().length < 2 -> {
                errorMsg = "Please enter your registration / license number."
                return
            }
            city.trim().length < 2 -> {
                errorMsg = "Please enter your city."
                return
            }
            clinicAddress.trim().length < 4 -> {
                errorMsg = "Please enter your full clinic address."
                return
            }
            clinicDays.trim().isEmpty() || clinicTimeRange.trim().isEmpty() -> {
                errorMsg = "Please select clinic days and timings."
                return
            }
            consultationFee.trim().toDoubleOrNull() == null || consultationFee.trim().toDouble() < 0 -> {
                errorMsg = "Please enter a valid consultation fee."
                return
            }
            localLicenseDocUri == null -> {
                errorMsg = "Please upload your medical license / degree certificate."
                return
            }
            !termsAccepted -> {
                errorMsg = "Please agree to the VelaCare Partner Terms."
                return
            }
        }

        // Sync live verification status from FirebaseAuth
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
            .background(DocRegPalette.Cream)
            .navigationBarsPadding()
            .testTag("doctor_partner_registration_screen")
    ) {
        // 1. Top row: round white back button | VelaCare logo + name + subtitle | round white help (?)
        DoctorRegTopBar(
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
                        text = "Partner Registration",
                        style = docTextStyle(28.sp, FontWeight.ExtraBold, DocRegPalette.DarkGreen, lineHeight = 33.sp),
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
                            color = DocRegPalette.Orange,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Complete details\nfor quick approval",
                    style = docTextStyle(12.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 16.sp, textAlign = TextAlign.End),
                    maxLines = 2
                )
            }

            // 3. White Selected Partner Type Card (rounded 20dp)
            DoctorSelectedTypeCard()

            // 4. Step Indicator Row
            DoctorStepIndicatorRow()

            // 5. White Card: "Personal & Professional Details"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DocRegPalette.White,
                border = BorderStroke(1.dp, DocRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                .background(DocRegPalette.LightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = DocRegPalette.DarkGreen,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Personal & Professional Details",
                            style = docTextStyle(17.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 21.sp),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DocRegPalette.SoftOrange
                        ) {
                            Text(
                                text = "Step 1 of 1",
                                style = docTextStyle(11.sp, FontWeight.Bold, DocRegPalette.Orange, lineHeight = 14.sp),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Light green profile photo card
                    PartnerProfilePhotoCard(
                        localPhotoUri = localPhotoUri,
                        existingPhotoUrl = "",
                        photoError = photoError,
                        lang = lang,
                        onLocalPhotoSelected = { localPhotoUri = it },
                        onClearExistingPhoto = {},
                        onPhotoError = { photoError = it }
                    )

                    // Row 1: Full Name* | Mobile Number* (strictly 2 columns on mobile, gap 12.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactFormTextField(
                            label = "Full Name",
                            required = true,
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = "Enter full name",
                            trailingIcon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_full_name_input"
                        )
                        CompactFormTextField(
                            label = "Mobile Number",
                            required = true,
                            value = mobile,
                            onValueChange = {
                                mobile = it
                                mobileVerified = PartnerSecurityHelper.isPhoneCurrentlyVerified(it)
                            },
                            placeholder = "+${country.dialCode} Mobile no.",
                            keyboardType = KeyboardType.Phone,
                            trailingIcon = Icons.Outlined.Phone,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_mobile_input"
                        )
                    }

                    // Row 2: Email Address* | Qualification* dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactFormTextField(
                            label = "Email Address",
                            required = true,
                            value = email,
                            onValueChange = {
                                email = it
                                emailVerified = PartnerSecurityHelper.isEmailCurrentlyVerified(it)
                            },
                            placeholder = "name@email.com",
                            keyboardType = KeyboardType.Email,
                            trailingIcon = Icons.Outlined.Email,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_email_input"
                        )
                        CompactDropdownField(
                            label = "Qualification",
                            required = true,
                            selectedValue = qualification,
                            placeholder = "Select",
                            options = QUALIFICATION_OPTIONS,
                            onSelect = { qualification = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_qualification_dropdown"
                        )
                    }

                    // Row 3: Specialization dropdown | Years of Experience dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactDropdownField(
                            label = "Specialization",
                            required = false,
                            selectedValue = specialization,
                            placeholder = "Select",
                            options = SPECIALIZATION_OPTIONS,
                            onSelect = { specialization = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_specialization_dropdown"
                        )
                        CompactDropdownField(
                            label = "Years of Experience",
                            required = false,
                            selectedValue = yearsOfExperience,
                            placeholder = "Select",
                            options = EXPERIENCE_OPTIONS,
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
                color = DocRegPalette.White,
                border = BorderStroke(1.dp, DocRegPalette.CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                .background(DocRegPalette.LightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = DocRegPalette.DarkGreen,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Clinic & License Information",
                            style = docTextStyle(17.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 21.sp),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = DocRegPalette.DarkGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Row 1: State Medical Council* | Registration / License No.*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactDropdownField(
                            label = "State Medical Council",
                            required = true,
                            selectedValue = stateMedicalCouncil,
                            placeholder = "Select council",
                            options = MEDICAL_COUNCIL_OPTIONS,
                            onSelect = { stateMedicalCouncil = it },
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_council_dropdown"
                        )
                        CompactFormTextField(
                            label = "Registration / License No.",
                            required = true,
                            value = registrationNo,
                            onValueChange = { registrationNo = it },
                            placeholder = "License number",
                            trailingIcon = Icons.Outlined.Description,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_license_input"
                        )
                    }

                    // Row 2: Country* dropdown with flag | City*
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactCountryDropdownField(
                            selectedCountry = country,
                            onSelectCountry = { country = it },
                            modifier = Modifier.weight(1f)
                        )
                        CompactFormTextField(
                            label = "City",
                            required = true,
                            value = city,
                            onValueChange = { city = it },
                            placeholder = "Enter city",
                            trailingIcon = Icons.Outlined.LocationOn,
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_city_input"
                        )
                    }

                    // Row 3: Clinic Address* full width big text box
                    CompactFormTextField(
                        label = "Clinic Address",
                        required = true,
                        value = clinicAddress,
                        onValueChange = { clinicAddress = it },
                        placeholder = "Enter clinic street, area & postal code",
                        singleLine = false,
                        minHeightDp = 64,
                        trailingIcon = Icons.Outlined.LocationOn,
                        testTag = "doctor_address_input"
                    )

                    // Row 4: Clinic Timings* with day dropdown and time range
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RequiredLabelText(label = "Clinic Timings", required = true)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactInlineDropdownBox(
                                selectedValue = clinicDays,
                                placeholder = "Mon - Sat",
                                options = CLINIC_DAYS_OPTIONS,
                                leadingIcon = Icons.Outlined.Schedule,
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
                            label = "Consultation Fee (${currencySymbol.trim()})",
                            required = true,
                            value = consultationFee,
                            onValueChange = { consultationFee = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "${currencySymbol}0",
                            keyboardType = KeyboardType.Decimal,
                            trailingTextBadge = currencySymbol.trim(),
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_consultation_fee_input"
                        )
                        CompactFormTextField(
                            label = "Follow-up Fee (${currencySymbol.trim()})",
                            required = false,
                            value = followUpFee,
                            onValueChange = { followUpFee = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            placeholder = "${currencySymbol}0",
                            keyboardType = KeyboardType.Decimal,
                            trailingTextBadge = currencySymbol.trim(),
                            modifier = Modifier.weight(1f),
                            testTag = "doctor_followup_fee_input"
                        )
                    }

                    // Light green verification strip
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DocRegPalette.LightGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = DocRegPalette.DarkGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Your license will be verified by our admin team before approval.",
                                style = docTextStyle(12.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 16.sp)
                            )
                        }
                    }
                }
            }

            // 7. White card row: Upload Documents
            DoctorUploadDocumentsCard(
                selectedFileName = licenseDocName,
                docError = licenseDocError,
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

            // 8. Terms checkbox row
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
                        checkedColor = DocRegPalette.DarkGreen,
                        uncheckedColor = DocRegPalette.DarkGreen.copy(alpha = 0.55f),
                        checkmarkColor = DocRegPalette.White
                    ),
                    modifier = Modifier.testTag("doctor_terms_checkbox")
                )
                Text(
                    text = buildAnnotatedString {
                        append("I agree to the VelaCare ")
                        withStyle(
                            SpanStyle(
                                color = DocRegPalette.DarkGreen,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("Partner Terms")
                        }
                        append(" & verify that the details provided are correct.")
                    },
                    style = docTextStyle(12.5.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 17.sp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTermsDialog = true }
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DocRegPalette.SoftOrange,
                    border = BorderStroke(1.dp, DocRegPalette.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = docTextStyle(12.5.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 17.sp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // 9. Full-width orange Submit for Approval button (rounded 16dp)
            Button(
                onClick = { onSubmitClick() },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DocRegPalette.Orange,
                    contentColor = DocRegPalette.White,
                    disabledContainerColor = DocRegPalette.Orange.copy(alpha = 0.55f),
                    disabledContentColor = DocRegPalette.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("doctor_submit_approval_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = DocRegPalette.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "Submit for Approval",
                    style = docTextStyle(16.sp, FontWeight.Bold, DocRegPalette.White, lineHeight = 20.sp)
                )
                if (!isSubmitting) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(DocRegPalette.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = DocRegPalette.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 10. Small centered footer text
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
                    tint = DocRegPalette.DarkGreen,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Admin approval required • Usually within 24-48 hours",
                    style = docTextStyle(12.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 16.sp),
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
            containerColor = DocRegPalette.White,
            title = {
                Text("VelaCare Partner Terms", style = docTextStyle(17.sp, FontWeight.Bold, DocRegPalette.DarkGreen))
            },
            text = {
                Text(
                    text = "I confirm that all personal details, medical qualifications, license numbers, clinic timings, and consultation fees provided are accurate and genuine. I understand that VelaCare will verify my license before activating my listing.",
                    style = docTextStyle(13.5.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 20.sp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        termsAccepted = true
                        showTermsDialog = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DocRegPalette.DarkGreen)
                ) {
                    Text("I Agree", style = docTextStyle(13.5.sp, FontWeight.Bold, DocRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", style = docTextStyle(13.5.sp, FontWeight.Bold, DocRegPalette.DarkGreen))
                }
            }
        )
    }

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyDialog = false },
            containerColor = DocRegPalette.White,
            title = {
                Text(
                    text = "Quick Identity Verification",
                    style = docTextStyle(17.sp, FontWeight.Bold, DocRegPalette.DarkGreen)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Before saving your application to VelaCare, please verify your mobile number and email address.",
                        style = docTextStyle(12.5.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 18.sp)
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
                            Toast.makeText(context, "Complete both OTP and email verification.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = mobileVerified && emailVerified,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DocRegPalette.Orange,
                        disabledContainerColor = DocRegPalette.Orange.copy(alpha = 0.4f)
                    )
                ) {
                    Text("Complete & Submit", style = docTextStyle(13.5.sp, FontWeight.Bold, DocRegPalette.White))
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDialog = false }) {
                    Text("Cancel", style = docTextStyle(13.5.sp, FontWeight.Bold, DocRegPalette.DarkGreen))
                }
            }
        )
    }
}

private fun docTextStyle(
    size: androidx.compose.ui.unit.TextUnit,
    weight: FontWeight,
    color: Color,
    lineHeight: androidx.compose.ui.unit.TextUnit = size * 1.25f,
    textAlign: TextAlign = TextAlign.Unspecified
): TextStyle = TextStyle(
    fontFamily = JakartaFont,
    fontSize = size,
    fontWeight = weight,
    color = color,
    lineHeight = lineHeight,
    textAlign = textAlign
)

@Composable
private fun DoctorRegTopBar(
    onBack: () -> Unit,
    onHelp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DocRegPalette.Cream)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = DocRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, DocRegPalette.CardBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("doctor_reg_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = DocRegPalette.DarkGreen,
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
                style = docTextStyle(11.sp, FontWeight.Bold, DocRegPalette.Muted, lineHeight = 14.sp)
            )
        }

        Surface(
            onClick = onHelp,
            shape = CircleShape,
            color = DocRegPalette.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, DocRegPalette.CardBorder),
            modifier = Modifier
                .size(48.dp)
                .testTag("doctor_reg_help_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "Help",
                    tint = DocRegPalette.DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun DoctorSelectedTypeCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DocRegPalette.White,
        border = BorderStroke(1.dp, DocRegPalette.CardBorder),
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
            // Light green rounded square with crisp outlined doctor & stethoscope vector icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DocRegPalette.LightGreen),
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
                    color = DocRegPalette.SoftOrange
                ) {
                    Text(
                        text = "SELECTED PARTNER TYPE",
                        style = docTextStyle(11.sp, FontWeight.ExtraBold, DocRegPalette.Orange, lineHeight = 13.sp),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Doctor",
                        style = docTextStyle(21.sp, FontWeight.ExtraBold, DocRegPalette.DarkGreen, lineHeight = 25.sp)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DocRegPalette.SoftOrange,
                        border = BorderStroke(0.6.dp, DocRegPalette.SoftOrangeBorder)
                    ) {
                        Text(
                            text = "For Clinics & Practitioners",
                            style = docTextStyle(11.sp, FontWeight.Bold, DocRegPalette.Orange, lineHeight = 13.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "Connect with patients, share care plans\n& grow your practice.",
                    style = docTextStyle(12.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 16.sp),
                    maxLines = 2
                )
            }

            // Dark green tick circle with soft light green halo
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(DocRegPalette.LightGreen),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(DocRegPalette.DarkGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = DocRegPalette.White,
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
        val fillMint = DocRegPalette.DarkGreen.copy(alpha = 0.16f)

        // Head
        drawCircle(
            color = fillMint,
            radius = w * 0.18f,
            center = Offset(w * 0.5f, h * 0.25f)
        )
        drawCircle(
            color = DocRegPalette.DarkGreen,
            radius = w * 0.18f,
            center = Offset(w * 0.5f, h * 0.25f),
            style = stroke
        )
        // Coat shoulders
        val coat = Path().apply {
            moveTo(w * 0.14f, h * 0.88f)
            quadraticTo(w * 0.14f, h * 0.50f, w * 0.36f, h * 0.46f)
            lineTo(w * 0.5f, h * 0.66f)
            lineTo(w * 0.64f, h * 0.46f)
            quadraticTo(w * 0.86f, h * 0.50f, w * 0.86f, h * 0.88f)
            close()
        }
        drawPath(coat, color = fillMint)
        drawPath(coat, color = DocRegPalette.DarkGreen, style = stroke)

        // Stethoscope loop
        drawArc(
            color = DocRegPalette.DarkGreen,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.44f),
            size = Size(w * 0.44f, h * 0.30f),
            style = stroke
        )
        drawCircle(
            color = DocRegPalette.DarkGreen,
            radius = w * 0.055f,
            center = Offset(w * 0.72f, h * 0.66f),
            style = stroke
        )
    }
}

@Composable
private fun DoctorStepIndicatorRow() {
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
                    .background(DocRegPalette.DarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = DocRegPalette.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .padding(horizontal = 6.dp)
                    .background(DocRegPalette.DarkGreen, RoundedCornerShape(999.dp))
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DocRegPalette.Orange),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "2",
                    style = docTextStyle(13.sp, FontWeight.ExtraBold, DocRegPalette.White, lineHeight = 14.sp)
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .padding(horizontal = 6.dp)
            ) {
                drawLine(
                    color = DocRegPalette.DarkGreen.copy(alpha = 0.26f),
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
                    .background(DocRegPalette.White)
                    .border(1.5.dp, DocRegPalette.DarkGreen.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "3",
                    style = docTextStyle(13.sp, FontWeight.Bold, DocRegPalette.Muted, lineHeight = 14.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Your Details",
                style = docTextStyle(12.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 15.sp),
                modifier = Modifier.weight(1f)
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Verification",
                    style = docTextStyle(12.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 15.sp)
                )
                Text(
                    text = "Under review",
                    style = docTextStyle(11.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 13.sp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Approval",
                    style = docTextStyle(12.sp, FontWeight.SemiBold, DocRegPalette.Muted, lineHeight = 15.sp)
                )
                Text(
                    text = "Admin review",
                    style = docTextStyle(11.sp, FontWeight.Medium, DocRegPalette.Placeholder, lineHeight = 13.sp)
                )
            }
        }
    }
}

@Composable
private fun RequiredLabelText(label: String, required: Boolean) {
    Text(
        text = buildAnnotatedString {
            append(label)
            if (required) {
                withStyle(SpanStyle(color = DocRegPalette.Orange, fontWeight = FontWeight.Bold)) {
                    append("*")
                }
            }
        },
        style = docTextStyle(13.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 16.sp),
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
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minHeightDp: Int = 42,
    trailingIcon: ImageVector? = null,
    trailingTextBadge: String? = null,
    testTag: String = ""
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(label = label, required = required)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = DocRegPalette.White,
            border = BorderStroke(1.dp, DocRegPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp)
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
                            style = docTextStyle(14.sp, FontWeight.Normal, DocRegPalette.Placeholder, lineHeight = 18.sp),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = if (singleLine) 1 else 3,
                        textStyle = docTextStyle(14.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 18.sp),
                        cursorBrush = SolidColor(DocRegPalette.Orange),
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
                            .border(1.dp, DocRegPalette.DarkGreen.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = trailingTextBadge.take(2),
                            style = docTextStyle(10.5.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 12.sp),
                            maxLines = 1
                        )
                    }
                } else if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = DocRegPalette.DarkGreen.copy(alpha = 0.55f),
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
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(label = label, required = required)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DocRegPalette.White,
                border = BorderStroke(1.dp, DocRegPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clickable { expanded = true }
                    .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedValue.ifBlank { placeholder },
                        style = docTextStyle(
                            14.sp,
                            if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                            if (selectedValue.isBlank()) DocRegPalette.Placeholder else DocRegPalette.DarkGreen,
                            lineHeight = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DocRegPalette.DarkGreen.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DocRegPalette.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = docTextStyle(
                                    13.5.sp,
                                    if (option == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                    if (option == selectedValue) DocRegPalette.Orange else DocRegPalette.DarkGreen
                                )
                            )
                        },
                        onClick = {
                            onSelect(option)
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
    onSelectCountry: (CountryMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RequiredLabelText(label = "Country", required = true)
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DocRegPalette.White,
                border = BorderStroke(1.dp, DocRegPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .clickable { expanded = true }
                    .testTag("doctor_country_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${countryFlagEmoji(selectedCountry)}  ${countryShortName(selectedCountry)}",
                        style = docTextStyle(14.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DocRegPalette.DarkGreen.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DocRegPalette.White)
            ) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${countryFlagEmoji(mode)}  ${countryShortName(mode)} (+${mode.dialCode})",
                                style = docTextStyle(
                                    13.5.sp,
                                    if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                    if (mode == selectedCountry) DocRegPalette.Orange else DocRegPalette.DarkGreen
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
    options: List<String>,
    leadingIcon: ImageVector,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = DocRegPalette.White,
            border = BorderStroke(1.dp, DocRegPalette.Border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clickable { expanded = true }
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = DocRegPalette.DarkGreen.copy(alpha = 0.6f),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = selectedValue.ifBlank { placeholder },
                    style = docTextStyle(
                        13.5.sp,
                        if (selectedValue.isBlank()) FontWeight.Normal else FontWeight.Medium,
                        if (selectedValue.isBlank()) DocRegPalette.Placeholder else DocRegPalette.DarkGreen,
                        lineHeight = 16.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = DocRegPalette.DarkGreen.copy(alpha = 0.65f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(DocRegPalette.White)
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = opt,
                            style = docTextStyle(
                                13.5.sp,
                                if (opt == selectedValue) FontWeight.Bold else FontWeight.Medium,
                                if (opt == selectedValue) DocRegPalette.Orange else DocRegPalette.DarkGreen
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
private fun CompactInlineTextBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DocRegPalette.White,
        border = BorderStroke(1.dp, DocRegPalette.Border),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = DocRegPalette.DarkGreen.copy(alpha = 0.6f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = docTextStyle(13.sp, FontWeight.Normal, DocRegPalette.Placeholder, lineHeight = 16.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = docTextStyle(13.5.sp, FontWeight.Medium, DocRegPalette.DarkGreen, lineHeight = 16.sp),
                    cursorBrush = SolidColor(DocRegPalette.Orange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = DocRegPalette.DarkGreen.copy(alpha = 0.55f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun DoctorUploadDocumentsCard(
    selectedFileName: String?,
    docError: String?,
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
                    onError("Document must be less than 5 MB")
                }
                DocumentPrepareResult.InvalidDocument -> {
                    onError("Please select a valid PDF, JPG, or PNG file.")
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
            onError("Camera permission is required to capture document.")
        }
    }

    val hasDoc = !selectedFileName.isNullOrBlank()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasDoc) DocRegPalette.LightGreen else DocRegPalette.White,
            border = BorderStroke(1.dp, if (hasDoc) DocRegPalette.DarkGreen else DocRegPalette.CardBorder),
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
                        .background(if (hasDoc) DocRegPalette.DarkGreen else DocRegPalette.SoftOrange),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = DocRegPalette.Orange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (hasDoc) Icons.Rounded.Check else Icons.Outlined.UploadFile,
                            contentDescription = null,
                            tint = if (hasDoc) DocRegPalette.White else DocRegPalette.Orange,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Upload Documents",
                        style = docTextStyle(15.sp, FontWeight.Bold, DocRegPalette.DarkGreen, lineHeight = 19.sp)
                    )
                    Text(
                        text = if (hasDoc) selectedFileName.orEmpty() else "Medical license, degree certificate (PDF, JPG up to 5 MB)",
                        style = docTextStyle(12.sp, FontWeight.Medium, DocRegPalette.Muted, lineHeight = 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasDoc) {
                    IconButton(onClick = onClearDocument) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove document", tint = DocRegPalette.Orange)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, DocRegPalette.DarkGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("doctor_upload_documents_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = DocRegPalette.DarkGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Upload",
                            style = docTextStyle(13.sp, FontWeight.Bold, DocRegPalette.DarkGreen)
                        )
                    }
                }
            }
        }

        if (!docError.isNullOrBlank()) {
            Text(
                text = docError,
                style = docTextStyle(12.sp, FontWeight.Bold, DocRegPalette.Orange),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            containerColor = DocRegPalette.White,
            title = {
                Text("Upload Documents", style = docTextStyle(17.sp, FontWeight.Bold, DocRegPalette.DarkGreen))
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
                        color = DocRegPalette.Cream,
                        border = BorderStroke(1.dp, DocRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = DocRegPalette.DarkGreen)
                            Text("Take Photo with Camera", style = docTextStyle(14.sp, FontWeight.SemiBold, DocRegPalette.DarkGreen))
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = DocRegPalette.Cream,
                        border = BorderStroke(1.dp, DocRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = DocRegPalette.Orange)
                            Text("Select Image from Gallery", style = docTextStyle(14.sp, FontWeight.SemiBold, DocRegPalette.DarkGreen))
                        }
                    }

                    Surface(
                        onClick = {
                            showChooser = false
                            pdfLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = DocRegPalette.Cream,
                        border = BorderStroke(1.dp, DocRegPalette.CardBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = DocRegPalette.DarkGreen)
                            Text("Choose PDF Document", style = docTextStyle(14.sp, FontWeight.SemiBold, DocRegPalette.DarkGreen))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChooser = false }) {
                    Text("Cancel", style = docTextStyle(13.5.sp, FontWeight.Bold, DocRegPalette.DarkGreen))
                }
            }
        )
    }
}
