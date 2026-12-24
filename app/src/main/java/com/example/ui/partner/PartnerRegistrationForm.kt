package com.example.ui.partner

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
import com.example.firebase.PartnerColors
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerType
import com.example.firebase.partnerCurrencySymbol
import com.example.ui.theme.JakartaFont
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

    // Common fields
    var ownerName by remember {
        mutableStateOf(
            editingDoctor?.ownerName ?: editingStore?.ownerName ?: editingLab?.ownerName ?: defaultName
        )
    }
    var mobile by remember {
        mutableStateOf(
            editingDoctor?.mobile ?: editingStore?.mobile ?: editingLab?.mobile ?: defaultMobile
        )
    }
    var email by remember {
        mutableStateOf(
            editingDoctor?.email ?: editingStore?.email ?: editingLab?.email ?: defaultEmail
        )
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
        mutableStateOf(
            editingDoctor?.openingTime ?: editingStore?.openingTime ?: editingLab?.openingTime ?: "09:00 AM"
        )
    }
    var closingTime by remember {
        mutableStateOf(
            editingDoctor?.closingTime ?: editingStore?.closingTime ?: editingLab?.closingTime ?: "08:00 PM"
        )
    }
    var homeService by remember {
        mutableStateOf(
            editingDoctor?.homeService ?: editingStore?.homeService ?: editingLab?.homeService ?: false
        )
    }

    // Doctor extra fields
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

    // Medical Store extra fields
    var storeName by remember { mutableStateOf(editingStore?.storeName ?: "") }
    var drugLicenseNumber by remember { mutableStateOf(editingStore?.drugLicenseNumber ?: "") }
    var deliveryChargeText by remember {
        mutableStateOf(editingStore?.let { if (it.deliveryCharge % 1.0 == 0.0) it.deliveryCharge.toLong().toString() else it.deliveryCharge.toString() } ?: "0")
    }
    var minOrderAmountText by remember {
        mutableStateOf(editingStore?.let { if (it.minOrderAmount % 1.0 == 0.0) it.minOrderAmount.toLong().toString() else it.minOrderAmount.toString() } ?: "0")
    }
    var acceptsPrescription by remember { mutableStateOf(editingStore?.acceptsPrescription ?: true) }

    // Diagnostic Center extra fields
    var centerName by remember { mutableStateOf(editingLab?.centerName ?: "") }
    var labRegNumber by remember { mutableStateOf(editingLab?.labRegistrationNumber ?: "") }
    var collectionChargeText by remember {
        mutableStateOf(editingLab?.let { if (it.collectionCharge % 1.0 == 0.0) it.collectionCharge.toLong().toString() else it.collectionCharge.toString() } ?: "0")
    }
    val testsList = remember {
        mutableStateListOf<LabTestPrice>().apply {
            if (editingLab != null && editingLab.tests.isNotEmpty()) {
                addAll(editingLab.tests)
            }
        }
    }
    var newTestName by remember { mutableStateOf("") }
    var newTestPrice by remember { mutableStateOf("") }

    // Compulsory Terms Checkbox
    var termsAccepted by remember { mutableStateOf(isEditMode) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val currSym = partnerCurrencySymbol(country.code)

    val titleText = when (partnerType) {
        PartnerType.DOCTOR -> if (isEditMode) {
            pt(lang, "Edit Doctor Fees & Timings", "డాక్టర్ ఫీజులు & సమయాలు మార్చండి")
        } else {
            pt(lang, "Doctor Registration", "డాక్టర్ నమోదు")
        }
        PartnerType.MEDICAL_STORE -> if (isEditMode) {
            pt(lang, "Edit Store Charges & Timings", "స్టోర్ ఛార్జీలు & సమయాలు మార్చండి")
        } else {
            pt(lang, "Medical Store Registration", "మెడికల్ స్టోర్ నమోదు")
        }
        PartnerType.DIAGNOSTIC_CENTER -> if (isEditMode) {
            pt(lang, "Edit Lab Tests & Prices", "ల్యాబ్ పరీక్షలు & ధరలు మార్చండి")
        } else {
            pt(lang, "Diagnostic Center Registration", "డయాగ్నస్టిక్ సెంటర్ నమోదు")
        }
    }

    val homeServiceLabel = when (partnerType) {
        PartnerType.DOCTOR -> pt(lang, "Home Visit Available?", "ఇంటికి వచ్చి చూసే సౌకర్యం ఉందా?")
        PartnerType.MEDICAL_STORE -> pt(lang, "Home Delivery Available?", "హోమ్ డెలివరీ ఉందా?")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Home Sample Collection Available?", "ఇంటి వద్ద శాంపిల్ కలెక్షన్ ఉందా?")
    }

    fun submit() {
        if (isSubmitting) return
        errorMsg = null

        if (!isEditMode) {
            if (ownerName.trim().length < 2) {
                errorMsg = pt(lang, "Enter owner / contact person name.", "యజమాని / కాంటాక్ట్ పేరు నమోదు చేయండి.")
                return
            }
            if (mobile.trim().length < 6) {
                errorMsg = pt(lang, "Enter valid mobile number.", "సరైన మొబైల్ నంబర్ నమోదు చేయండి.")
                return
            }
            if (!email.trim().contains("@") || email.trim().length < 5) {
                errorMsg = pt(lang, "Enter valid email address.", "సరైన ఇమెయిల్ నమోదు చేయండి.")
                return
            }
            if (city.trim().length < 2) {
                errorMsg = pt(lang, "Enter city name.", "నగరం పేరు నమోదు చేయండి.")
                return
            }
            if (address.trim().length < 4) {
                errorMsg = pt(lang, "Enter full address.", "పూర్తి చిరునామా నమోదు చేయండి.")
                return
            }
            if (!termsAccepted) {
                errorMsg = pt(
                    lang,
                    "Please tick the terms checkbox before submitting.",
                    "సబ్మిట్ చేయడానికి ముందు నిబంధనల చెక్‌బాక్స్ టిక్ చేయండి."
                )
                return
            }
        }

        if (openingTime.trim().isEmpty() || closingTime.trim().isEmpty()) {
            errorMsg = pt(lang, "Enter opening and closing times.", "తెరిచే మరియు మూసే సమయాలు నమోదు చేయండి.")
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
                        errorMsg = pt(lang, "Enter valid clinic and video fees.", "సరైన క్లినిక్ మరియు వీడియో ఫీజు నమోదు చేయండి.")
                        return@launch
                    }
                    if (availableDays.trim().length < 2 || timeSlots.trim().length < 2) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter available days and time slots.", "అందుబాటులో ఉండే రోజులు మరియు సమయాలు నమోదు చేయండి.")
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
                            timeSlots = timeSlots
                        )
                    } else {
                        if (speciality.trim().length < 2 || qualification.trim().length < 2 || registrationNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(
                                lang,
                                "Enter speciality, qualification and medical registration number.",
                                "స్పెషాలిటీ, అర్హత మరియు మెడికల్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి."
                            )
                            return@launch
                        }
                        repository.registerDoctor(
                            ownerName = ownerName,
                            mobile = mobile,
                            email = email,
                            country = country,
                            city = city,
                            address = address,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            termsAccepted = termsAccepted,
                            speciality = speciality,
                            qualification = qualification,
                            registrationNumber = registrationNumber,
                            clinicFee = cFee,
                            videoFee = vFee,
                            availableDays = availableDays,
                            timeSlots = timeSlots
                        )
                    }
                }

                PartnerType.MEDICAL_STORE -> {
                    val dCharge = deliveryChargeText.trim().toDoubleOrNull() ?: -1.0
                    val minOrder = minOrderAmountText.trim().toDoubleOrNull() ?: -1.0
                    if (dCharge < 0 || minOrder < 0) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter valid delivery charge and minimum order.", "సరైన డెలివరీ ఛార్జ్ మరియు కనీస ఆర్డర్ నమోదు చేయండి.")
                        return@launch
                    }
                    if (isEditMode && editingStore != null) {
                        repository.updateMedicalStorePricingAndTimings(
                            docId = editingStore.id,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            deliveryCharge = dCharge,
                            minOrderAmount = minOrder,
                            acceptsPrescription = acceptsPrescription
                        )
                    } else {
                        if (storeName.trim().length < 2 || drugLicenseNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(
                                lang,
                                "Enter store name and drug license number.",
                                "స్టోర్ పేరు మరియు డ్రగ్ లైసెన్స్ నంబర్ నమోదు చేయండి."
                            )
                            return@launch
                        }
                        repository.registerMedicalStore(
                            ownerName = ownerName,
                            mobile = mobile,
                            email = email,
                            country = country,
                            city = city,
                            address = address,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            termsAccepted = termsAccepted,
                            storeName = storeName,
                            drugLicenseNumber = drugLicenseNumber,
                            deliveryCharge = dCharge,
                            minOrderAmount = minOrder,
                            acceptsPrescription = acceptsPrescription
                        )
                    }
                }

                PartnerType.DIAGNOSTIC_CENTER -> {
                    val cCharge = collectionChargeText.trim().toDoubleOrNull() ?: -1.0
                    if (cCharge < 0) {
                        isSubmitting = false
                        errorMsg = pt(lang, "Enter valid collection charge.", "సరైన కలెక్షన్ ఛార్జ్ నమోదు చేయండి.")
                        return@launch
                    }
                    if (testsList.isEmpty()) {
                        isSubmitting = false
                        errorMsg = pt(
                            lang,
                            "Please add at least one test with price.",
                            "దయచేసి కనీసం ఒక పరీక్ష మరియు దాని ధరను జోడించండి."
                        )
                        return@launch
                    }
                    if (isEditMode && editingLab != null) {
                        repository.updateDiagnosticCenterPricingAndTimings(
                            docId = editingLab.id,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            collectionCharge = cCharge,
                            tests = testsList.toList()
                        )
                    } else {
                        if (centerName.trim().length < 2 || labRegNumber.trim().length < 2) {
                            isSubmitting = false
                            errorMsg = pt(
                                lang,
                                "Enter center name and lab registration number.",
                                "సెంటర్ పేరు మరియు ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ నమోదు చేయండి."
                            )
                            return@launch
                        }
                        repository.registerDiagnosticCenter(
                            ownerName = ownerName,
                            mobile = mobile,
                            email = email,
                            country = country,
                            city = city,
                            address = address,
                            openingTime = openingTime,
                            closingTime = closingTime,
                            homeService = homeService,
                            termsAccepted = termsAccepted,
                            centerName = centerName,
                            labRegistrationNumber = labRegNumber,
                            collectionCharge = cCharge,
                            tests = testsList.toList()
                        )
                    }
                }
            }
            isSubmitting = false
            result.onSuccess {
                Toast.makeText(
                    context,
                    if (isEditMode) {
                        pt(lang, "Updated successfully!", "విజయవంతంగా అప్‌డేట్ చేయబడింది!")
                    } else {
                        pt(
                            lang,
                            "Submitted! Status: Pending admin approval.",
                            "సబ్మిట్ చేయబడింది! స్థితి: అడ్మిన్ ఆమోదం పెండింగ్‌లో ఉంది."
                        )
                    },
                    Toast.LENGTH_LONG
                ).show()
                onSubmitted()
            }.onFailure { err ->
                errorMsg = err.message ?: pt(lang, "Save failed. Try again.", "సేవ్ విఫలమైంది. మళ్లీ ప్రయత్నించండి.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PartnerColors.Cream)
            .navigationBarsPadding()
            .testTag("partner_registration_form")
    ) {
        PartnerTopHeader(
            title = titleText,
            subtitle = if (isEditMode) {
                pt(lang, "Update your prices, timings & availability", "మీ ధరలు, సమయాలు & అందుబాటు మార్చుకోండి")
            } else {
                pt(lang, "Saved as Pending until Admin approves", "అడ్మిన్ ఆమోదించే వరకు పెండింగ్‌గా ఉంటుంది")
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
                // Common Details Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PartnerColors.White,
                    border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = pt(lang, "Basic Details", "సాధారణ వివరాలు"),
                            fontFamily = partnerFont(lang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = PartnerColors.DarkGreen
                        )
                        PartnerTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = pt(lang, "Owner / Contact Person Name *", "యజమాని / కాంటాక్ట్ పేరు *"),
                            lang = lang,
                            testTag = "partner_owner_name_input"
                        )
                        PartnerTextField(
                            value = mobile,
                            onValueChange = { mobile = it },
                            label = pt(lang, "Mobile Number *", "మొబైల్ నంబర్ *"),
                            lang = lang,
                            keyboardType = KeyboardType.Phone,
                            testTag = "partner_mobile_input"
                        )
                        PartnerTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = pt(lang, "Email *", "ఇమెయిల్ *"),
                            lang = lang,
                            keyboardType = KeyboardType.Email,
                            testTag = "partner_email_input"
                        )
                        PartnerCountryDropdown(
                            selectedCountry = country,
                            onSelectCountry = { country = it },
                            lang = lang
                        )
                        PartnerTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = pt(lang, "City *", "నగరం *"),
                            lang = lang,
                            testTag = "partner_city_input"
                        )
                        PartnerTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = pt(lang, "Full Address *", "పూర్తి చిరునామా *"),
                            lang = lang,
                            singleLine = false,
                            maxLines = 3,
                            testTag = "partner_address_input"
                        )
                    }
                }
            }

            // Timings & Home Service Card (editable in both create and edit modes)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PartnerColors.White,
                border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = pt(lang, "Timings & Home Service", "సమయాలు & హోమ్ సర్వీస్"),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PartnerTextField(
                            value = openingTime,
                            onValueChange = { openingTime = it },
                            label = pt(lang, "Opening Time *", "తెరిచే సమయం *"),
                            placeholder = "09:00 AM",
                            lang = lang,
                            modifier = Modifier.weight(1f),
                            testTag = "partner_open_time_input"
                        )
                        PartnerTextField(
                            value = closingTime,
                            onValueChange = { closingTime = it },
                            label = pt(lang, "Closing Time *", "మూసే సమయం *"),
                            placeholder = "08:00 PM",
                            lang = lang,
                            modifier = Modifier.weight(1f),
                            testTag = "partner_close_time_input"
                        )
                    }
                    PartnerYesNoToggle(
                        label = homeServiceLabel,
                        value = homeService,
                        onValueChange = { homeService = it },
                        lang = lang,
                        testTagPrefix = "partner_home_service"
                    )
                }
            }

            // Partner Type Specific Fields
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PartnerColors.White,
                border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (partnerType) {
                        PartnerType.DOCTOR -> {
                            Text(
                                text = pt(lang, "Doctor Details & Fees", "డాక్టర్ వివరాలు & ఫీజులు"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = PartnerColors.DarkGreen
                            )
                            if (!isEditMode) {
                                PartnerTextField(
                                    value = speciality,
                                    onValueChange = { speciality = it },
                                    label = pt(lang, "Speciality *", "స్పెషాలిటీ *"),
                                    placeholder = pt(lang, "e.g. Diabetologist, Cardiologist", "ఉదా: డయాబెటాలజిస్ట్"),
                                    lang = lang,
                                    testTag = "doctor_speciality_input"
                                )
                                PartnerTextField(
                                    value = qualification,
                                    onValueChange = { qualification = it },
                                    label = pt(lang, "Qualification *", "అర్హత *"),
                                    placeholder = "e.g. MBBS, MD",
                                    lang = lang,
                                    testTag = "doctor_qualification_input"
                                )
                                PartnerTextField(
                                    value = registrationNumber,
                                    onValueChange = { registrationNumber = it },
                                    label = pt(lang, "Medical Registration Number *", "మెడికల్ రిజిస్ట్రేషన్ నంబర్ *"),
                                    lang = lang,
                                    testTag = "doctor_reg_no_input"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PartnerTextField(
                                    value = clinicFeeText,
                                    onValueChange = { clinicFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Clinic Fee ($currSym) *", "క్లినిక్ ఫీజు ($currSym) *"),
                                    keyboardType = KeyboardType.Decimal,
                                    lang = lang,
                                    modifier = Modifier.weight(1f),
                                    testTag = "doctor_clinic_fee_input"
                                )
                                PartnerTextField(
                                    value = videoFeeText,
                                    onValueChange = { videoFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Video Fee ($currSym) *", "వీడియో ఫీజు ($currSym) *"),
                                    keyboardType = KeyboardType.Decimal,
                                    lang = lang,
                                    modifier = Modifier.weight(1f),
                                    testTag = "doctor_video_fee_input"
                                )
                            }
                            PartnerTextField(
                                value = availableDays,
                                onValueChange = { availableDays = it },
                                label = pt(lang, "Available Days *", "అందుబాటులో ఉండే రోజులు *"),
                                placeholder = "Mon, Tue, Wed, Thu, Fri",
                                lang = lang,
                                testTag = "doctor_days_input"
                            )
                            PartnerTextField(
                                value = timeSlots,
                                onValueChange = { timeSlots = it },
                                label = pt(lang, "Time Slots *", "టైమ్ స్లాట్లు *"),
                                placeholder = "09:30 AM, 11:30 AM, 05:00 PM",
                                lang = lang,
                                singleLine = false,
                                maxLines = 2,
                                testTag = "doctor_slots_input"
                            )
                        }

                        PartnerType.MEDICAL_STORE -> {
                            Text(
                                text = pt(lang, "Medical Store Details", "మెడికల్ స్టోర్ వివరాలు"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = PartnerColors.DarkGreen
                            )
                            if (!isEditMode) {
                                PartnerTextField(
                                    value = storeName,
                                    onValueChange = { storeName = it },
                                    label = pt(lang, "Store Name *", "స్టోర్ పేరు *"),
                                    lang = lang,
                                    testTag = "store_name_input"
                                )
                                PartnerTextField(
                                    value = drugLicenseNumber,
                                    onValueChange = { drugLicenseNumber = it },
                                    label = pt(lang, "Drug License Number *", "డ్రగ్ లైసెన్స్ నంబర్ *"),
                                    lang = lang,
                                    testTag = "store_license_input"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PartnerTextField(
                                    value = deliveryChargeText,
                                    onValueChange = { deliveryChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Delivery Charge ($currSym)", "డెలివరీ ఛార్జ్ ($currSym)"),
                                    keyboardType = KeyboardType.Decimal,
                                    lang = lang,
                                    modifier = Modifier.weight(1f),
                                    testTag = "store_delivery_charge_input"
                                )
                                PartnerTextField(
                                    value = minOrderAmountText,
                                    onValueChange = { minOrderAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Min Order ($currSym)", "కనీస ఆర్డర్ ($currSym)"),
                                    keyboardType = KeyboardType.Decimal,
                                    lang = lang,
                                    modifier = Modifier.weight(1f),
                                    testTag = "store_min_order_input"
                                )
                            }
                            PartnerYesNoToggle(
                                label = pt(
                                    lang,
                                    "Accept Prescription Upload Orders?",
                                    "ప్రిస్క్రిప్షన్ అప్‌లోడ్ ఆర్డర్లు తీసుకుంటారా?"
                                ),
                                value = acceptsPrescription,
                                onValueChange = { acceptsPrescription = it },
                                lang = lang,
                                testTagPrefix = "store_prescription"
                            )
                        }

                        PartnerType.DIAGNOSTIC_CENTER -> {
                            Text(
                                text = pt(lang, "Diagnostic Center & Tests", "డయాగ్నస్టిక్ సెంటర్ & పరీక్షలు"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = PartnerColors.DarkGreen
                            )
                            if (!isEditMode) {
                                PartnerTextField(
                                    value = centerName,
                                    onValueChange = { centerName = it },
                                    label = pt(lang, "Center Name *", "సెంటర్ పేరు *"),
                                    lang = lang,
                                    testTag = "lab_name_input"
                                )
                                PartnerTextField(
                                    value = labRegNumber,
                                    onValueChange = { labRegNumber = it },
                                    label = pt(lang, "Lab Registration Number *", "ల్యాబ్ రిజిస్ట్రేషన్ నంబర్ *"),
                                    lang = lang,
                                    testTag = "lab_reg_no_input"
                                )
                            }
                            PartnerTextField(
                                value = collectionChargeText,
                                onValueChange = { collectionChargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = pt(lang, "Home Collection Charge ($currSym)", "హోమ్ కలెక్షన్ ఛార్జ్ ($currSym)"),
                                keyboardType = KeyboardType.Decimal,
                                lang = lang,
                                testTag = "lab_collection_charge_input"
                            )

                            HorizontalDivider(color = PartnerColors.DarkGreen.copy(alpha = 0.14f))

                            Text(
                                text = pt(lang, "Tests List with Prices (Add as many as needed)", "పరీక్షలు & ధరల జాబితా (ఎన్ని అయినా జోడించండి)"),
                                fontFamily = partnerFont(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = PartnerColors.DarkGreen
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                PartnerTextField(
                                    value = newTestName,
                                    onValueChange = { newTestName = it },
                                    label = pt(lang, "Test Name", "పరీక్ష పేరు"),
                                    placeholder = "HbA1c",
                                    lang = lang,
                                    modifier = Modifier.weight(1.4f),
                                    testTag = "lab_new_test_name_input"
                                )
                                PartnerTextField(
                                    value = newTestPrice,
                                    onValueChange = { newTestPrice = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = pt(lang, "Price ($currSym)", "ధర ($currSym)"),
                                    keyboardType = KeyboardType.Decimal,
                                    lang = lang,
                                    modifier = Modifier.weight(0.9f),
                                    testTag = "lab_new_test_price_input"
                                )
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
                                        errorMsg = pt(
                                            lang,
                                            "Enter both test name and valid price.",
                                            "పరీక్ష పేరు మరియు సరైన ధర రెండూ నమోదు చేయండి."
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PartnerColors.Orange,
                                    contentColor = PartnerColors.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("lab_add_test_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = pt(lang, "Add Test", "పరీక్ష జోడించండి"),
                                    fontFamily = partnerFont(lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            if (testsList.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    testsList.forEachIndexed { idx, test ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = PartnerColors.Cream,
                                            border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.16f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = test.name,
                                                    fontFamily = partnerFont(lang),
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp,
                                                    color = PartnerColors.DarkGreen,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "$currSym${if (test.price % 1.0 == 0.0) test.price.toLong() else test.price}",
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = PartnerColors.Orange
                                                )
                                                IconButton(
                                                    onClick = {
                                                        if (idx in testsList.indices) testsList.removeAt(idx)
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = pt(lang, "Remove test", "తొలగించు"),
                                                        tint = PartnerColors.DarkGreen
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

            // Compulsory Terms Checkbox (new registrations)
            if (!isEditMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PartnerColors.White,
                    border = BorderStroke(
                        width = if (termsAccepted) 1.5.dp else 1.2.dp,
                        color = if (termsAccepted) PartnerColors.DarkGreen else PartnerColors.Orange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { termsAccepted = !termsAccepted }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = PartnerColors.DarkGreen,
                                uncheckedColor = PartnerColors.Orange,
                                checkmarkColor = PartnerColors.White
                            ),
                            modifier = Modifier.testTag("partner_terms_checkbox")
                        )
                        Text(
                            text = pt(
                                lang,
                                en = "Nenu ichina details and prices correct. Service quality ki nene badhyata. Prathi order/booking ki platform commission ki oppukuntunnanu.",
                                te = "నేను ఇచ్చిన వివరాలు మరియు ధరలు సరిగ్గా ఉన్నాయి. సేవా నాణ్యతకు నేనే బాధ్యత. ప్రతి ఆర్డర్/బుకింగ్‌కు ప్లాట్‌ఫారమ్ కమీషన్‌కు ఒప్పుకుంటున్నాను."
                            ),
                            fontFamily = partnerFont(lang),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = PartnerColors.DarkGreen,
                            modifier = Modifier.padding(top = 10.dp, end = 8.dp)
                        )
                    }
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PartnerColors.White,
                    border = BorderStroke(1.5.dp, PartnerColors.Orange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = PartnerColors.Orange,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { submit() },
                enabled = !isSubmitting && (isEditMode || termsAccepted),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PartnerColors.DarkGreen,
                    contentColor = PartnerColors.White,
                    disabledContainerColor = PartnerColors.DarkGreen.copy(alpha = 0.35f),
                    disabledContentColor = PartnerColors.White.copy(alpha = 0.85f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("partner_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = PartnerColors.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isEditMode) {
                        pt(lang, "Save Changes", "మార్పులు సేవ్ చేయండి")
                    } else {
                        pt(lang, "Submit Registration", "నమోదు సబ్మిట్ చేయండి")
                    },
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
