package com.example.ui.partner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.PartnerType
import com.example.firebase.formatPartnerAmount
import com.example.firebase.isCurrentUserVerifiedAdmin
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private enum class PartnerHubView {
    JOIN_LANDING,
    MY_LISTINGS
}

@Composable
fun PartnerHubScreen(
    lang: AppLanguage,
    defaultCountry: CountryMode,
    defaultName: String,
    defaultMobile: String,
    onOpenAdminPanel: () -> Unit,
    onBack: () -> Unit,
    onGoHome: () -> Unit = onBack
) {
    val context = LocalContext.current
    val repository = remember(context) { PartnerRepository(context) }

    var authRefreshKey by remember { mutableIntStateOf(0) }
    val currentUser = remember(authRefreshKey) { runCatching { Firebase.auth.currentUser }.getOrNull() }
    val isAdmin = rememberIsVerifiedAdmin()

    var currentView by remember { mutableStateOf(PartnerHubView.JOIN_LANDING) }
    var selectedTypeForNew by remember { mutableStateOf<PartnerType?>(null) }
    var editingDoctor by remember { mutableStateOf<PartnerDoctor?>(null) }
    var editingStore by remember { mutableStateOf<PartnerMedicalStore?>(null) }
    var editingLab by remember { mutableStateOf<PartnerDiagnosticCenter?>(null) }
    var submittedApplication by remember { mutableStateOf<PartnerSubmissionResult?>(null) }
    var submittedTrackMode by remember { mutableStateOf(false) }

    var showSignInDialog by remember { mutableStateOf(false) }
    var pendingPartnerTypeAfterSignIn by remember { mutableStateOf<PartnerType?>(null) }
    var pendingOpenDashboardAfterSignIn by remember { mutableStateOf(false) }

    var myDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    var myStores by remember { mutableStateOf<List<PartnerMedicalStore>>(emptyList()) }
    var myLabs by remember { mutableStateOf<List<PartnerDiagnosticCenter>>(emptyList()) }

    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        launch {
            repository.observeMyDoctors(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myDoctors = it }
        }
        launch {
            repository.observeMyMedicalStores(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myStores = it }
        }
        launch {
            repository.observeMyDiagnosticCenters(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { myLabs = it }
        }
    }

    when {
        submittedApplication != null -> {
            ApplicationSubmittedScreen(
                initialResult = submittedApplication!!,
                repository = repository,
                lang = lang,
                startInTrackMode = submittedTrackMode,
                onGoHome = {
                    submittedApplication = null
                    onGoHome()
                },
                onBack = {
                    submittedApplication = null
                    currentView = PartnerHubView.MY_LISTINGS
                }
            )
            return
        }
        editingDoctor != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.DOCTOR,
                lang = lang,
                defaultCountry = defaultCountry,
                editingDoctor = editingDoctor,
                repository = repository,
                onBack = { editingDoctor = null },
                onSubmitted = {
                    editingDoctor = null
                    currentView = PartnerHubView.MY_LISTINGS
                }
            )
            return
        }
        editingStore != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.MEDICAL_STORE,
                lang = lang,
                defaultCountry = defaultCountry,
                editingStore = editingStore,
                repository = repository,
                onBack = { editingStore = null },
                onSubmitted = {
                    editingStore = null
                    currentView = PartnerHubView.MY_LISTINGS
                }
            )
            return
        }
        editingLab != null -> {
            PartnerRegistrationFormScreen(
                partnerType = PartnerType.DIAGNOSTIC_CENTER,
                lang = lang,
                defaultCountry = defaultCountry,
                editingLab = editingLab,
                repository = repository,
                onBack = { editingLab = null },
                onSubmitted = {
                    editingLab = null
                    currentView = PartnerHubView.MY_LISTINGS
                }
            )
            return
        }
        selectedTypeForNew == PartnerType.DOCTOR -> {
            DoctorPartnerRegistrationScreen(
                lang = lang,
                defaultCountry = defaultCountry,
                repository = repository,
                onBack = { selectedTypeForNew = null },
                onSubmitted = { result ->
                    selectedTypeForNew = null
                    submittedTrackMode = false
                    submittedApplication = result
                }
            )
            return
        }
        selectedTypeForNew == PartnerType.MEDICAL_STORE -> {
            MedicalStorePartnerRegistrationScreen(
                lang = lang,
                defaultCountry = defaultCountry,
                repository = repository,
                onBack = { selectedTypeForNew = null },
                onSubmitted = { result ->
                    selectedTypeForNew = null
                    submittedTrackMode = false
                    submittedApplication = result
                }
            )
            return
        }
        selectedTypeForNew == PartnerType.DIAGNOSTIC_CENTER -> {
            DiagnosticCenterPartnerRegistrationScreen(
                lang = lang,
                defaultCountry = defaultCountry,
                repository = repository,
                onBack = { selectedTypeForNew = null },
                onSubmitted = { result ->
                    selectedTypeForNew = null
                    submittedTrackMode = false
                    submittedApplication = result
                }
            )
            return
        }
        selectedTypeForNew != null -> {
            PartnerRegistrationFormScreen(
                partnerType = selectedTypeForNew!!,
                lang = lang,
                defaultCountry = defaultCountry,
                defaultEmail = currentUser?.email.orEmpty(),
                defaultName = defaultName.ifBlank { currentUser?.displayName.orEmpty() },
                defaultMobile = defaultMobile,
                repository = repository,
                onBack = { selectedTypeForNew = null },
                onSubmitted = { result ->
                    selectedTypeForNew = null
                    if (result != null) {
                        submittedTrackMode = false
                        submittedApplication = result
                    } else {
                        currentView = PartnerHubView.MY_LISTINGS
                    }
                }
            )
            return
        }
    }

    val totalMyListings = myDoctors.size + myStores.size + myLabs.size

    if (currentView == PartnerHubView.JOIN_LANDING) {
        BackHandler { onBack() }
        PartnerJoinLandingContent(
            lang = lang,
            isSignedIn = currentUser != null,
            isAdmin = isAdmin,
            totalMyListings = totalMyListings,
            onBack = onBack,
            onSelectPartnerType = { chosenType ->
                if (currentUser != null) {
                    selectedTypeForNew = chosenType
                } else {
                    pendingPartnerTypeAfterSignIn = chosenType
                    pendingOpenDashboardAfterSignIn = false
                    showSignInDialog = true
                }
            },
            onOpenDashboardOrLogin = {
                if (currentUser != null) {
                    currentView = PartnerHubView.MY_LISTINGS
                } else {
                    pendingPartnerTypeAfterSignIn = null
                    pendingOpenDashboardAfterSignIn = true
                    showSignInDialog = true
                }
            },
            onOpenAdminPanel = onOpenAdminPanel,
            modifier = Modifier
                .navigationBarsPadding()
                .testTag("partner_hub_screen")
        )
    } else {
        BackHandler { currentView = PartnerHubView.JOIN_LANDING }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(EmPalette.MintBg)
                .navigationBarsPadding()
                .testTag("partner_dashboard_screen")
        ) {
            PartnerTopHeader(
                title = pt(
                    lang,
                    en = "My Partner Dashboard",
                    te = "నా పార్ట్‌నర్ డాష్‌బోర్డ్",
                    hi = "मेरा पार्टनर डैशबोर्ड",
                    ta = "எனது கூட்டாளர் டாஷ்போர்டு",
                    kn = "ನನ್ನ ಪಾಲುದಾರ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
                    es = "Mi panel de socio"
                ),
                subtitle = pt(
                    lang,
                    en = "Track status & edit your prices or timings",
                    te = "స్థితి చూడండి & మీ ధరలు లేదా సమయాలు మార్చండి",
                    hi = "स्थिति देखें और अपने शुल्क या समय बदलें",
                    ta = "நிலையைப் பார்த்து கட்டணம் அல்லது நேரத்தை மாற்றவும்",
                    kn = "ಸ್ಥಿತಿಯನ್ನು ನೋಡಿ ಬೆಲೆ ಅಥವಾ ಸಮಯ ಬದಲಾಯಿಸಿ",
                    es = "Revisa el estado y edita tus precios u horarios"
                ),
                lang = lang,
                onBack = { currentView = PartnerHubView.JOIN_LANDING }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isAdmin) {
                    Surface(
                        onClick = onOpenAdminPanel,
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.Orange,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("open_admin_panel_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = EmPalette.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = pt(
                                        lang,
                                        en = "Admin Panel • Pending Partners",
                                        te = "అడ్మిన్ ప్యానెల్ • పెండింగ్ పార్ట్‌నర్లు",
                                        hi = "एडमिन पैनल • लंबित पार्टनर",
                                        ta = "நிர்வாகப் பலகம் • நிலுவை கூட்டாளர்கள்",
                                        kn = "ಆಡ್ಮಿನ್ ಪ್ಯಾನೆಲ್ • ಬಾಕಿ ಪಾಲುದಾರರು",
                                        es = "Panel Admin • Socios pendientes"
                                    ),
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmPalette.White,
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = EmPalette.White
                            )
                        }
                    }
                }

                if (totalMyListings == 0) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = pt(
                                    lang,
                                    en = "No partner listings yet.",
                                    te = "ఇంకా ఏ పార్ట్‌నర్ నమోదు లేదు.",
                                    hi = "अभी तक कोई पार्टनर लिस्टिंग नहीं है।",
                                    ta = "இன்னும் கூட்டாளர் பதிவுகள் இல்லை.",
                                    kn = "ಇನ್ನೂ ಯಾವುದೇ ಪಾಲುದಾರ ಪಟ್ಟಿಗಳಿಲ್ಲ.",
                                    es = "Aún no tienes registros de socio."
                                ),
                                style = partnerTextStyle(
                                    lang = lang,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmPalette.Deep,
                                    lineHeight = 22.sp
                                )
                            )
                            Button(
                                onClick = { currentView = PartnerHubView.JOIN_LANDING },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = pt(
                                        lang,
                                        en = "Register as Partner",
                                        te = "పార్ట్‌నర్‌గా నమోదు చేయండి",
                                        hi = "पार्टनर के रूप में पंजीकरण करें",
                                        ta = "கூட்டாளராகப் பதிவு செய்யுங்கள்",
                                        kn = "ಪಾಲುದಾರರಾಗಿ ನೋಂದಾಯಿಸಿ",
                                        es = "Registrarse como socio"
                                    ),
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmPalette.White
                                    )
                                )
                            }
                        }
                    }
                }

                myDoctors.forEach { doc ->
                    MyPartnerListingCard(
                        title = doc.ownerName,
                        category = "${pt(lang, "Doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "Médico")} • ${doc.speciality}",
                        status = doc.statusEnum,
                        priceLine = pt(
                            lang,
                            en = "Clinic: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  Video: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                            te = "క్లినిక్: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  వీడియో: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                            hi = "क्लिनिक: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  वीडियो: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                            ta = "நேரடி: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  வீடியோ: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                            kn = "ಕ್ಲಿನಿಕ್: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  ವೀಡಿಯೊ: ${formatPartnerAmount(doc.country, doc.videoFee)}",
                            es = "Clínica: ${formatPartnerAmount(doc.country, doc.clinicFee)}  |  Video: ${formatPartnerAmount(doc.country, doc.videoFee)}"
                        ),
                        timingLine = "${doc.openingTime} - ${doc.closingTime} • ${doc.availableDays}",
                        photoUrl = doc.profilePhotoUrl,
                        lang = lang,
                        onTrackStatus = {
                            val sub = listOf(doc.qualification, doc.speciality).filter { it.isNotBlank() }.joinToString(" — ")
                            submittedTrackMode = true
                            submittedApplication = PartnerSubmissionResult(
                                docId = doc.id,
                                collectionName = com.example.firebase.COLLECTION_DOCTORS,
                                applicationId = doc.applicationId.ifBlank { "VC-DR-PENDING" },
                                partnerType = PartnerType.DOCTOR,
                                displayName = doc.ownerName,
                                subtitle = sub.ifBlank { "Doctor" },
                                licenseNumber = doc.registrationNumber,
                                documentsCount = doc.documentsCount,
                                profilePhotoUrl = doc.profilePhotoUrl,
                                countryCode = doc.country,
                                status = doc.statusEnum,
                                rejectionReason = doc.rejectionReason
                            )
                        },
                        onEdit = { editingDoctor = doc }
                    )
                }

                myStores.forEach { store ->
                    MyPartnerListingCard(
                        title = store.storeName,
                        category = "${pt(lang, "Medical Store", "మెడికల్ స్టోర్", "मेडिकल स्टोर", "மருந்தகம்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್", "Farmacia")} • ${store.city}",
                        status = store.statusEnum,
                        priceLine = pt(
                            lang,
                            en = "Delivery: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  Min Order: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                            te = "డెలివరీ: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  కనీస ఆర్డర్: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                            hi = "डिलीवरी: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  न्यूनतम ऑर्डर: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                            ta = "டெலிவரி: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  குறைந்தபட்சம்: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                            kn = "ಡೆಲಿವರಿ: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  ಕನಿಷ್ಠ ಆರ್ಡರ್: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                            es = "Envío: ${formatPartnerAmount(store.country, store.deliveryCharge)}  |  Pedido mín.: ${formatPartnerAmount(store.country, store.minOrderAmount)}"
                        ),
                        timingLine = "${store.openingTime} - ${store.closingTime}",
                        photoUrl = store.profilePhotoUrl,
                        lang = lang,
                        onTrackStatus = {
                            submittedTrackMode = true
                            submittedApplication = PartnerSubmissionResult(
                                docId = store.id,
                                collectionName = com.example.firebase.COLLECTION_MEDICAL_STORES,
                                applicationId = store.applicationId.ifBlank { "VC-MS-PENDING" },
                                partnerType = PartnerType.MEDICAL_STORE,
                                displayName = store.storeName.ifBlank { store.ownerName },
                                subtitle = "Medical Store • ${store.city}",
                                licenseNumber = store.drugLicenseNumber,
                                documentsCount = store.documentsCount,
                                profilePhotoUrl = store.profilePhotoUrl,
                                countryCode = store.country,
                                status = store.statusEnum,
                                rejectionReason = store.rejectionReason
                            )
                        },
                        onEdit = { editingStore = store }
                    )
                }

                myLabs.forEach { lab ->
                    MyPartnerListingCard(
                        title = lab.centerName,
                        category = pt(
                            lang,
                            en = "Diagnostic Center • ${lab.tests.size} tests",
                            te = "డయాగ్నస్టిక్ సెంటర్ • ${lab.tests.size} పరీక్షలు",
                            hi = "डायग्नोस्टिक सेंटर • ${lab.tests.size} जांच",
                            ta = "பரிசோதனை மையம் • ${lab.tests.size} சோதனைகள்",
                            kn = "ಲ್ಯಾಬ್ ಕೇಂದ್ರ • ${lab.tests.size} ಪರೀಕ್ಷೆಗಳು",
                            es = "Centro diagnóstico • ${lab.tests.size} pruebas"
                        ),
                        status = lab.statusEnum,
                        priceLine = pt(
                            lang,
                            en = "Home Collection: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                            te = "హోమ్ కలెక్షన్: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                            hi = "होम सैंपल संग्रह: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                            ta = "வீட்டு மாதிரி சேகரிப்பு: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                            kn = "ಮನೆ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                            es = "Toma a domicilio: ${formatPartnerAmount(lab.country, lab.collectionCharge)}"
                        ),
                        timingLine = "${lab.openingTime} - ${lab.closingTime}",
                        photoUrl = lab.profilePhotoUrl,
                        lang = lang,
                        onTrackStatus = {
                            submittedTrackMode = true
                            submittedApplication = PartnerSubmissionResult(
                                docId = lab.id,
                                collectionName = com.example.firebase.COLLECTION_DIAGNOSTIC_CENTERS,
                                applicationId = lab.applicationId.ifBlank { "VC-DC-PENDING" },
                                partnerType = PartnerType.DIAGNOSTIC_CENTER,
                                displayName = lab.centerName.ifBlank { lab.ownerName },
                                subtitle = "Diagnostic Center • ${lab.tests.size} tests",
                                licenseNumber = lab.labRegistrationNumber,
                                documentsCount = lab.documentsCount,
                                profilePhotoUrl = lab.profilePhotoUrl,
                                countryCode = lab.country,
                                status = lab.statusEnum,
                                rejectionReason = lab.rejectionReason
                            )
                        },
                        onEdit = { editingLab = lab }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSignInDialog) {
        Dialog(onDismissRequest = { showSignInDialog = false }) {
            Column(horizontalAlignment = Alignment.End) {
                PartnerGoogleSignInCard(
                    lang = lang,
                    onSignedIn = {
                        authRefreshKey++
                        showSignInDialog = false
                        val pendingType = pendingPartnerTypeAfterSignIn
                        val goDashboard = pendingOpenDashboardAfterSignIn
                        pendingPartnerTypeAfterSignIn = null
                        pendingOpenDashboardAfterSignIn = false
                        when {
                            pendingType != null -> selectedTypeForNew = pendingType
                            goDashboard -> currentView = PartnerHubView.MY_LISTINGS
                        }
                    }
                )
                TextButton(onClick = { showSignInDialog = false }) {
                    Text(
                        text = pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து செய்", "ರದ್ದುಮಾಡಿ", "Cancelar"),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.MintBg
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MyPartnerListingCard(
    title: String,
    category: String,
    status: PartnerStatus,
    priceLine: String,
    timingLine: String,
    photoUrl: String,
    lang: AppLanguage,
    onTrackStatus: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PartnerAvatarCircle(
                    name = title,
                    photoUrl = photoUrl,
                    size = 48.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.Deep,
                            lineHeight = 22.sp
                        )
                    )
                    Text(
                        text = category,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmPalette.Muted,
                            lineHeight = 18.sp
                        )
                    )
                }
                PartnerStatusBadge(status = status, lang = lang)
            }

            Text(
                text = priceLine,
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmPalette.Orange,
                    lineHeight = 19.sp
                )
            )
            Text(
                text = timingLine,
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = EmPalette.Ink,
                    lineHeight = 18.sp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onTrackStatus,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, EmPalette.Deep),
                    modifier = Modifier
                        .weight(0.46f)
                        .heightIn(min = 48.dp)
                        .testTag("partner_track_status_button")
                ) {
                    Text(
                        text = pt(lang, "Track Status", "స్థితి చూడండి", "स्थिति देखें", "நிலை பார்", "ಸ್ಥಿತಿ ನೋಡಿ", "Ver estado"),
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Deep),
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Deep,
                        contentColor = EmPalette.White
                    ),
                    modifier = Modifier
                        .weight(0.54f)
                        .heightIn(min = 48.dp)
                        .testTag("partner_edit_listing_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(
                            lang,
                            en = "Edit",
                            te = "మార్చండి",
                            hi = "बदलें",
                            ta = "மாற்று",
                            kn = "ಬದಲಿಸಿ",
                            es = "Editar"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.White
                        )
                    )
                }
            }
        }
    }
}
