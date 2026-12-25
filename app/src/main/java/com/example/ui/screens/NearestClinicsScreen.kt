package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
import com.example.data.ClinicCatalog
import com.example.data.ClinicFilterMode
import com.example.data.ClinicItem
import com.example.data.ClinicType
import com.example.data.CustomClinicEntity
import com.example.data.MedicineEntity
import com.example.data.NearbyLivePlacesRepository
import com.example.data.OfflineDirectoryStorage
import com.example.data.RefillOrderHistory
import com.example.firebase.CloudConnectedBadge
import com.example.firebase.CloudSignInCard
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.DetectedLocation
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocationUtils
import com.example.utils.NetworkUtils
import com.example.utils.ResolvedClinic
import com.example.utils.locText
import com.example.utils.pickLangPair
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerStatus
import com.example.ui.partner.MedicalStoreOrderDialog
import com.example.ui.partner.NearbyDiagnosticPartnerCard
import com.example.ui.partner.NearbyDoctorPartnerCard
import com.example.ui.partner.NearbyMedicalStorePartnerCard
import com.example.ui.partner.NearbyPartnerEmptyState
import com.example.ui.partner.NearbyPartnerTab
import com.example.ui.partner.NearbyPartnerTabsRow
import com.example.ui.partner.PartnerCoords
import com.example.ui.partner.PartnerDistanceHelper
import com.example.ui.partner.PartnerProfileDetailScreen
import com.example.ui.partner.SelectedPartnerProfile
import com.example.ui.partner.dialApprovedPartner
import com.example.ui.partner.pt
import com.example.utils.CountryMode
import com.example.utils.LocalCountryMode
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Locale

private val SoftHeaderWave = EmPalette.Primary
private val OpenBadgeBg = EmPalette.PillMint
private val OpenDotGreen = EmPalette.Primary
private val WhatsAppGreen = Color(0xFF16A34A)
private val UncheckedGrey = EmPalette.Border

@Composable
fun NearestClinicsScreen(
    customClinics: List<CustomClinicEntity>,
    cloudClinics: List<ClinicItem> = emptyList(),
    currentUserUid: String? = null,
    currentUserEmail: String? = null,
    cloudError: String? = null,
    language: AppLanguage,
    userName: String = "",
    savedMedicines: List<MedicineEntity> = emptyList(),
    initialFilterMode: ClinicFilterMode = ClinicFilterMode.ALL,
    refillMedicine: MedicineEntity? = null,
    onClearRefillMedicine: () -> Unit = {},
    onAddCustomClinic: (
        name: String,
        village: String,
        phone: String,
        type: ClinicType,
        open24h: Boolean,
        distanceKm: Double,
        address: String,
        latitude: Double?,
        longitude: Double?,
        supportsTeleOrder: Boolean
    ) -> Unit,
    onDeleteCustomClinic: (Long) -> Unit,
    onDeleteCloudClinic: (String) -> Unit = {},
    onSaveCloudArea: (String) -> Unit = {},
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null,
    onBookPartnerDoctor: (doctor: PartnerDoctor, isVideo: Boolean) -> Unit = { _, _ -> },
    onBookPartnerDiagnostic: (lab: PartnerDiagnosticCenter) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentCountry = LocalCountryMode.current
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont

    var villageQuery by remember { mutableStateOf("") }
    var filterMode by remember(initialFilterMode) { mutableStateOf(initialFilterMode) }
    var selectedPartnerTab by remember(initialFilterMode) {
        mutableStateOf(
            when (initialFilterMode) {
                ClinicFilterMode.PHARMACIES -> NearbyPartnerTab.MEDICAL_STORES
                ClinicFilterMode.LABS -> NearbyPartnerTab.DIAGNOSTIC_CENTERS
                else -> NearbyPartnerTab.DOCTORS
            }
        )
    }
    var selectedProfile by remember { mutableStateOf<SelectedPartnerProfile?>(null) }
    var orderingStore by remember { mutableStateOf<PartnerMedicalStore?>(null) }
    var refillStrips by remember(refillMedicine) { mutableIntStateOf(1) }
    var orderAllMeds by remember(refillMedicine) { mutableStateOf(false) }
    var showAddForm by remember { mutableStateOf(false) }
    var offlineAddressClinic by remember { mutableStateOf<ClinicItem?>(null) }
    var phoneEditClinic by remember { mutableStateOf<ClinicItem?>(null) }
    var phoneEditInput by remember { mutableStateOf("") }
    var phoneEditError by remember { mutableStateOf<String?>(null) }

    // Live coarse GPS location state + cached OSM nearby places
    var detectedLocation by remember { mutableStateOf<DetectedLocation?>(null) }
    var liveNearbyPlaces by remember { mutableStateOf(NearbyLivePlacesRepository.loadCachedPlaces(context)) }
    var isLocating by remember { mutableStateOf(false) }
    var isFetchingLivePlaces by remember { mutableStateOf(false) }
    var locationStatusMsg by remember { mutableStateOf<String?>(null) }

    val partnerRepository = remember(context) { PartnerRepository(context) }
    var approvedPartnerDoctors by remember { mutableStateOf<List<PartnerDoctor>>(emptyList()) }
    var approvedPartnerStores by remember { mutableStateOf<List<PartnerMedicalStore>>(emptyList()) }
    var approvedPartnerLabs by remember { mutableStateOf<List<PartnerDiagnosticCenter>>(emptyList()) }
    var doctorsLoaded by remember { mutableStateOf(false) }
    var storesLoaded by remember { mutableStateOf(false) }
    var labsLoaded by remember { mutableStateOf(false) }
    val partnerCoordsMap = remember { mutableStateMapOf<String, PartnerCoords?>() }

    var firebaseUid by remember(currentUserUid) {
        mutableStateOf(currentUserUid ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull())
    }
    DisposableEffect(currentUserUid) {
        val auth = runCatching { Firebase.auth }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener { fa ->
            firebaseUid = currentUserUid ?: fa.currentUser?.uid
        }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    // Real-time Firestore snapshot listeners (Approved partners ONLY)
    LaunchedEffect(firebaseUid) {
        if (firebaseUid.isNullOrBlank()) {
            approvedPartnerDoctors = emptyList()
            approvedPartnerStores = emptyList()
            approvedPartnerLabs = emptyList()
            doctorsLoaded = true
            storesLoaded = true
            labsLoaded = true
            return@LaunchedEffect
        }
        doctorsLoaded = false
        storesLoaded = false
        labsLoaded = false
        launch {
            partnerRepository.observeApprovedDoctors()
                .catch { e ->
                    if (e is CancellationException) throw e
                    doctorsLoaded = true
                }
                .collect {
                    approvedPartnerDoctors = it.filter { d -> d.statusEnum == PartnerStatus.APPROVED }
                    doctorsLoaded = true
                }
        }
        launch {
            partnerRepository.observeApprovedMedicalStores()
                .catch { e ->
                    if (e is CancellationException) throw e
                    storesLoaded = true
                }
                .collect {
                    approvedPartnerStores = it.filter { s -> s.statusEnum == PartnerStatus.APPROVED }
                    storesLoaded = true
                }
        }
        launch {
            partnerRepository.observeApprovedDiagnosticCenters()
                .catch { e ->
                    if (e is CancellationException) throw e
                    labsLoaded = true
                }
                .collect {
                    approvedPartnerLabs = it.filter { l -> l.statusEnum == PartnerStatus.APPROVED }
                    labsLoaded = true
                }
        }
    }

    // Resolve real coordinates via Geocoder when location permission is granted (never fabricates distances)
    LaunchedEffect(detectedLocation, approvedPartnerDoctors, approvedPartnerStores, approvedPartnerLabs) {
        if (detectedLocation == null) return@LaunchedEffect
        approvedPartnerDoctors.forEach { d ->
            val key = "dr_${d.id}"
            if (!partnerCoordsMap.containsKey(key)) {
                partnerCoordsMap[key] = PartnerDistanceHelper.geocodePartnerAddress(context, d.address, d.city, d.country)
            }
        }
        approvedPartnerStores.forEach { s ->
            val key = "ms_${s.id}"
            if (!partnerCoordsMap.containsKey(key)) {
                partnerCoordsMap[key] = PartnerDistanceHelper.geocodePartnerAddress(context, s.address, s.city, s.country)
            }
        }
        approvedPartnerLabs.forEach { l ->
            val key = "dc_${l.id}"
            if (!partnerCoordsMap.containsKey(key)) {
                partnerCoordsMap[key] = PartnerDistanceHelper.geocodePartnerAddress(context, l.address, l.city, l.country)
            }
        }
    }

    // Registration form state
    var nameInput by remember { mutableStateOf("") }
    var villageInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }
    var distanceInput by remember { mutableStateOf("1.5") }
    var selectedType by remember { mutableStateOf(ClinicType.PHARMACY) }
    var open24hInput by remember { mutableStateOf(true) }
    var teleOrderInput by remember { mutableStateOf(true) }
    var formLat by remember { mutableStateOf<Double?>(null) }
    var formLng by remember { mutableStateOf<Double?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    fun fetchLocationNow(fillFormAlso: Boolean = false) {
        scope.launch {
            isLocating = true
            locationStatusMsg = locText(language, en = "Detecting location...", te = "లొకేషన్ గుర్తిస్తున్నాము...", hi = "स्थान खोज रहे हैं...", ta = "இடத்தை கண்டறிகிறது...", kn = "ಸ್ಥಳ ಪತ್ತೆಹಚ್ಚುತ್ತಿದೆ...")
            val loc = LocationUtils.detectCurrentLocation(context)
            isLocating = false
            if (loc != null) {
                detectedLocation = loc
                val label = loc.areaName.ifBlank {
                    String.format(Locale.US, "%.3f, %.3f", loc.latitude, loc.longitude)
                }
                if (loc.areaName.isNotBlank() && currentUserUid != null) {
                    onSaveCloudArea(loc.areaName)
                }
                if (fillFormAlso) {
                    formLat = loc.latitude
                    formLng = loc.longitude
                    if (loc.areaName.isNotBlank() && villageInput.isBlank()) {
                        villageInput = loc.areaName
                    }
                }
                isFetchingLivePlaces = true
                val liveResult = NearbyLivePlacesRepository.fetchNearbyPlaces(
                    context = context,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    areaName = loc.areaName
                )
                isFetchingLivePlaces = false
                if (liveResult.places.isNotEmpty()) {
                    liveNearbyPlaces = liveResult.places
                    val sourceNote = if (liveResult.fromCache) {
                        locText(language, en = "Offline saved", te = "ఆఫ్‌లైన్ సేవ్", hi = "ऑफ़लाइन सहेजा", ta = "ஆஃப்லைன் சேமிப்பு", kn = "ಆಫ್‌ಲೈನ್ ಉಳಿಸಲಾಗಿದೆ")
                    } else {
                        locText(language, en = "${liveResult.radiusKm}km live", te = "${liveResult.radiusKm}km లైవ్", hi = "${liveResult.radiusKm}km लाइव", ta = "${liveResult.radiusKm}km நேரலை", kn = "${liveResult.radiusKm}km ಲೈವ್")
                    }
                    locationStatusMsg = "$label • $sourceNote (${liveResult.places.size})"
                } else {
                    locationStatusMsg = locText(language, en = "Detected area: $label", te = "గుర్తించిన ప్రాంతం: $label", hi = "पहचाना गया क्षेत्र: $label", ta = "கண்டறியப்பட்ட பகுதி: $label", kn = "ಪತ್ತೆಯಾದ ಪ್ರದೇಶ: $label")
                }
            } else {
                locationStatusMsg = locText(language, en = "GPS is off. Select an area chip below", te = "GPS ఆఫ్‌లో ఉంది. క్రింది ప్రాంతం ఎంచుకోండి", hi = "GPS बंद है। नीचे क्षेत्र चुनें", ta = "GPS முடக்கம். கீழே பகுதியைத் தேர்வுசெய்க", kn = "GPS ಆಫ್ ಆಗಿದೆ. ಕೆಳಗೆ ಪ್ರದೇಶ ಆಯ್ಕೆಮಾಡಿ")
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchLocationNow(fillFormAlso = showAddForm)
        } else {
            locationStatusMsg = locText(language, en = "Location permission denied. Search by area name", te = "లొకేషన్ అనుమతి లేదు. ఊరు పేరుతో వెతకండి", hi = "स्थान अनुमति नहीं। क्षेत्र नाम से खोजें", ta = "இட அனுமதி இல்லை. ஊர் பெயரால் தேடவும்", kn = "ಸ್ಥಳ ಅನುಮತಿ ಇಲ್ಲ. ಪ್ರದೇಶದ ಹೆಸರಿನಿಂದ ಹುಡುಕಿ")
        }
    }

    LaunchedEffect(Unit) {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            fetchLocationNow(fillFormAlso = false)
        }
    }

    val triggerDetect: () -> Unit = {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            fetchLocationNow(fillFormAlso = showAddForm)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val medicinesSummary = remember(savedMedicines, refillMedicine, refillStrips, orderAllMeds) {
        if (refillMedicine != null && !orderAllMeds) {
            val dosePart = if (refillMedicine.dose.isNotBlank()) " (${refillMedicine.dose})" else ""
            val stripText = if (refillStrips == 1) "1 strip (10 tablets)" else "$refillStrips strips (${refillStrips * 10} tablets)"
            "• ${refillMedicine.name}$dosePart — $stripText"
        } else {
            savedMedicines.take(8).joinToString("\n") { med ->
                val dosePart = if (med.dose.isNotBlank()) " (${med.dose})" else ""
                "• ${med.name}$dosePart"
            }
        }
    }

    var offlineDefaultsVersion by remember { mutableIntStateOf(0) }
    val offlineDefaults = remember(offlineDefaultsVersion) {
        OfflineDirectoryStorage.loadOfflineDirectory(context)
    }

    val filteredDoctors = remember(approvedPartnerDoctors, currentCountry, villageQuery, detectedLocation, partnerCoordsMap.size) {
        val q = villageQuery.trim().lowercase(Locale.US)
        val area = detectedLocation?.areaName.orEmpty()
        approvedPartnerDoctors
            .filter { CountryMode.fromCode(it.country) == currentCountry && it.statusEnum == PartnerStatus.APPROVED }
            .filter { d ->
                q.isBlank() ||
                    d.ownerName.lowercase(Locale.US).contains(q) ||
                    d.speciality.lowercase(Locale.US).contains(q) ||
                    d.qualification.lowercase(Locale.US).contains(q) ||
                    d.city.lowercase(Locale.US).contains(q) ||
                    d.address.lowercase(Locale.US).contains(q)
            }
            .map { d ->
                val dist = PartnerDistanceHelper.distanceFrom(detectedLocation, partnerCoordsMap["dr_${d.id}"])
                val cityHit = PartnerDistanceHelper.cityMatches(d.city, d.address, area)
                Triple(d, dist, cityHit)
            }
            .sortedWith(
                if (detectedLocation != null) {
                    compareBy<Triple<PartnerDoctor, Double?, Boolean>> { it.second ?: Double.MAX_VALUE }
                        .thenByDescending { it.third }
                        .thenBy { it.first.ownerName }
                } else {
                    compareByDescending<Triple<PartnerDoctor, Double?, Boolean>> { it.third }
                        .thenBy { it.first.city }
                        .thenBy { it.first.ownerName }
                }
            )
    }

    val filteredStores = remember(approvedPartnerStores, currentCountry, villageQuery, detectedLocation, partnerCoordsMap.size) {
        val q = villageQuery.trim().lowercase(Locale.US)
        val area = detectedLocation?.areaName.orEmpty()
        approvedPartnerStores
            .filter { CountryMode.fromCode(it.country) == currentCountry && it.statusEnum == PartnerStatus.APPROVED }
            .filter { s ->
                q.isBlank() ||
                    s.storeName.lowercase(Locale.US).contains(q) ||
                    s.ownerName.lowercase(Locale.US).contains(q) ||
                    s.city.lowercase(Locale.US).contains(q) ||
                    s.address.lowercase(Locale.US).contains(q)
            }
            .map { s ->
                val dist = PartnerDistanceHelper.distanceFrom(detectedLocation, partnerCoordsMap["ms_${s.id}"])
                val cityHit = PartnerDistanceHelper.cityMatches(s.city, s.address, area)
                Triple(s, dist, cityHit)
            }
            .sortedWith(
                if (detectedLocation != null) {
                    compareBy<Triple<PartnerMedicalStore, Double?, Boolean>> { it.second ?: Double.MAX_VALUE }
                        .thenByDescending { it.third }
                        .thenBy { it.first.storeName }
                } else {
                    compareByDescending<Triple<PartnerMedicalStore, Double?, Boolean>> { it.third }
                        .thenBy { it.first.city }
                        .thenBy { it.first.storeName }
                }
            )
    }

    val filteredLabs = remember(approvedPartnerLabs, currentCountry, villageQuery, detectedLocation, partnerCoordsMap.size) {
        val q = villageQuery.trim().lowercase(Locale.US)
        val area = detectedLocation?.areaName.orEmpty()
        approvedPartnerLabs
            .filter { CountryMode.fromCode(it.country) == currentCountry && it.statusEnum == PartnerStatus.APPROVED }
            .filter { l ->
                q.isBlank() ||
                    l.centerName.lowercase(Locale.US).contains(q) ||
                    l.ownerName.lowercase(Locale.US).contains(q) ||
                    l.city.lowercase(Locale.US).contains(q) ||
                    l.address.lowercase(Locale.US).contains(q) ||
                    l.tests.any { t -> t.name.lowercase(Locale.US).contains(q) }
            }
            .map { l ->
                val dist = PartnerDistanceHelper.distanceFrom(detectedLocation, partnerCoordsMap["dc_${l.id}"])
                val cityHit = PartnerDistanceHelper.cityMatches(l.city, l.address, area)
                Triple(l, dist, cityHit)
            }
            .sortedWith(
                if (detectedLocation != null) {
                    compareBy<Triple<PartnerDiagnosticCenter, Double?, Boolean>> { it.second ?: Double.MAX_VALUE }
                        .thenByDescending { it.third }
                        .thenBy { it.first.centerName }
                } else {
                    compareByDescending<Triple<PartnerDiagnosticCenter, Double?, Boolean>> { it.third }
                        .thenBy { it.first.city }
                        .thenBy { it.first.centerName }
                }
            )
    }

    // If user clicked a card, display the full Partner Profile Detail screen with BackHandler
    selectedProfile?.let { profile ->
        PartnerProfileDetailScreen(
            profile = profile,
            lang = language,
            onBack = { selectedProfile = null },
            onBookDoctorAppointment = { doc ->
                selectedProfile = null
                onBookPartnerDoctor(doc, false)
            },
            onBookDoctorVideo = { doc ->
                selectedProfile = null
                onBookPartnerDoctor(doc, true)
            },
            onOrderFromStore = { store ->
                orderingStore = store
            },
            onBookDiagnosticTest = { lab ->
                selectedProfile = null
                onBookPartnerDiagnostic(lab)
            }
        )
        orderingStore?.let { store ->
            MedicalStoreOrderDialog(
                store = store,
                patientName = userName,
                areaName = detectedLocation?.areaName.orEmpty().ifBlank { store.city },
                medicinesSummary = medicinesSummary,
                lang = language,
                onDismiss = { orderingStore = null }
            )
        }
        return
    }

    val mapAreaHint = detectedLocation?.areaName.orEmpty().ifBlank { villageQuery.trim() }
    fun launchNearbyMap(query: String) {
        val launched = NetworkUtils.openNearbyOnMap(
            context = context,
            categoryQuery = query,
            latitude = detectedLocation?.latitude,
            longitude = detectedLocation?.longitude,
            areaHint = mapAreaHint
        )
        if (!launched) {
            Toast.makeText(
                context,
                locText(language, en = "Turn on internet and try again", te = "ఇంటర్నెట్ ఆన్ చేసి మళ్లీ ప్రయత్నించండి", hi = "इंटरनेट चालू करके फिर प्रयास करें", ta = "இணையத்தை இயக்கி மீண்டும் முயற்சிக்கவும்", kn = "ಇಂಟರ್ನೆಟ್ ಆನ್ ಮಾಡಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ"),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("nearest_clinics_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 92.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Deep Emerald Header (#0B4F4A) + Immediate Overlapping Search Bar
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HeaderBannerBackground(
                        bannerRes = R.drawable.img_banner_clinics_1797987377867,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clinics_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            PageHeaderIconBadge(
                                iconRes = if (filterMode == ClinicFilterMode.PHARMACIES) R.drawable.img_medical_store_1797913271804 else R.drawable.img_hospital_building_1797913271419,
                                contentDescription = null,
                                size = 40.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = locText(language, en = "Hospitals & Medical Stores", te = "ఆసుపత్రులు & మెడికల్ స్టోర్స్", hi = "अस्पताल और मेडिकल स्टोर", ta = "மருத்துவமனைகள் & மருந்தகங்கள்", kn = "ಆಸ್ಪತ್ರೆಗಳು & ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ಸ್"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = EmPalette.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = locText(language, en = "Find care nearby", te = "దగ్గరలో ఉన్న వైద్య సేవలు", hi = "पास की स्वास्थ्य सेवाएँ खोजें", ta = "அருகிலுள்ள மருத்துவ சேவைகள்", kn = "ಸಮೀಪದ ವೈದ್ಯಕೀಯ ಸೇವೆಗಳು"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Mint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                onClick = triggerDetect,
                                shape = CircleShape,
                                color = EmPalette.Primary.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, EmPalette.Mint.copy(alpha = 0.3f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "Detect location",
                                        tint = EmPalette.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar immediately below header
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 112.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = villageQuery,
                                onValueChange = { villageQuery = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clinic_village_search_input"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search",
                                        tint = EmPalette.Primary
                                    )
                                },
                                trailingIcon = {
                                    if (villageQuery.isNotEmpty()) {
                                        IconButton(onClick = { villageQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = EmPalette.Muted)
                                        }
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = pt(
                                            language,
                                            en = "Search doctor, speciality, store, test",
                                            te = "డాక్టర్, స్పెషాలిటీ, స్టోర్, టెస్ట్ వెతకండి",
                                            hi = "डॉक्टर, विशेषज्ञता, स्टोर, टेस्ट खोजें",
                                            ta = "மருத்துவர், மருந்தகம், பரிசோதனை தேடுக",
                                            kn = "ವೈದ್ಯರು, ಸ್ಟೋರ್, ಪರೀಕ್ಷೆ ಹುಡುಕಿ",
                                            es = "Buscar médico, especialidad, farmacia, prueba"
                                        ),
                                        fontFamily = fontFamily,
                                        fontSize = 13.5.sp,
                                        color = EmPalette.Muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = EmPalette.Ink
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )

                            Surface(
                                onClick = {
                                    villageQuery = ""
                                    filterMode = ClinicFilterMode.ALL
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = EmPalette.Mint,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Reset filters",
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Top 3 Partner Tabs: Doctors | Medical Stores | Diagnostic Centers
            item {
                NearbyPartnerTabsRow(
                    selectedTab = selectedPartnerTab,
                    doctorCount = filteredDoctors.size,
                    storeCount = filteredStores.size,
                    labCount = filteredLabs.size,
                    lang = language,
                    onSelectTab = { selectedPartnerTab = it },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 2. Compact Mint Location Detect Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Location",
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = locText(language, en = "Your Current Location", te = "మీ ప్రస్తుత లొకేషన్", hi = "आपका वर्तमान स्थान", ta = "உங்கள் தற்போதைய இடம்", kn = "ನಿಮ್ಮ ಪ್ರಸ್ತುತ ಸ್ಥಳ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = locationStatusMsg ?: locText(language, en = "Detect location to find nearest places", te = "దగ్గరలో ఉన్న ప్రదేశాలు కనుగొనడానికి గుర్తించండి", hi = "पास के स्थान खोजने के लिए पता लगाएँ", ta = "அருகிலுள்ள இடங்களைக் காண கண்டறியவும்", kn = "ಸಮೀಪದ ಸ್ಥಳಗಳನ್ನು ಹುಡುಕಲು ಪತ್ತೆಹಚ್ಚಿ"),
                                    fontFamily = fontFamily,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = triggerDetect,
                            enabled = !isLocating && !isFetchingLivePlaces,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("detect_location_button")
                        ) {
                            if (isLocating || isFetchingLivePlaces) {
                                CircularProgressIndicator(
                                    color = EmPalette.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = EmPalette.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = locText(language, en = "Detect", te = "గుర్తించు", hi = "खोजें", ta = "கண்டறி", kn = "ಪತ್ತೆಹಚ್ಚಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.White
                                )
                            }
                        }
                    }
                }
            }

            // Country Badge & Result Count
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentCountry.labelPrimary,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmPalette.Deep
                    )
                    val activeCount = when (selectedPartnerTab) {
                        NearbyPartnerTab.DOCTORS -> filteredDoctors.size
                        NearbyPartnerTab.MEDICAL_STORES -> filteredStores.size
                        NearbyPartnerTab.DIAGNOSTIC_CENTERS -> filteredLabs.size
                    }
                    Text(
                        text = pt(
                            language,
                            en = "$activeCount verified partners",
                            te = "$activeCount ధృవీకరించిన పార్ట్‌నర్స్",
                            hi = "$activeCount सत्यापित पार्टनर्स",
                            ta = "$activeCount சரிபார்க்கப்பட்ட கூட்டாளர்கள்",
                            kn = "$activeCount ಪರಿಶೀಲಿತ ಪಾಲುದಾರರು",
                            es = "$activeCount aliados verificados"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = EmPalette.Orange
                    )
                }
            }

            // 4b. Tablet Refill WhatsApp Booking Banner (shown when opened from Medicine Refill button)
            if (refillMedicine != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.5.dp, WhatsAppGreen),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("clinic_refill_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "💊 ${refillMedicine.name}" + if (refillMedicine.dose.isNotBlank()) " (${refillMedicine.dose})" else "",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = EmPalette.Deep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = locText(
                                            language,
                                            en = "Tap green WhatsApp on any medical store to book 👇",
                                            te = "ఏ మెడికల్ స్టోర్‌లోనైనా గ్రీన్ WhatsApp నొక్కి బుక్ చేయండి 👇",
                                            hi = "बुक करने के लिए किसी भी मेडिकल स्टोर पर हरा WhatsApp दबाएँ 👇",
                                            ta = "புக் செய்ய மருந்தகத்தில் பச்சை WhatsApp-ஐ அழுத்தவும் 👇",
                                            kn = "ಬುಕ್ ಮಾಡಲು ಮೆಡಿಕಲ್ ಸ್ಟೋರ್‌ನಲ್ಲಿ ಹಸಿರು WhatsApp ಒತ್ತಿರಿ 👇"
                                        ),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Ink
                                    )
                                }
                                IconButton(
                                    onClick = onClearRefillMedicine,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear refill",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Scope toggle: selected tablet vs all saved medicines
                                listOf(
                                    false to locText(language, en = "This tablet", te = "ఈ మందు", hi = "यह दवा", ta = "இந்த மருந்து", kn = "ಈ ಔಷಧ"),
                                    true to locText(language, en = "All meds", te = "అన్ని మందులు", hi = "सभी दवाएँ", ta = "அனைத்தும்", kn = "ಎಲ್ಲಾ")
                                ).forEach { (isAll, label) ->
                                    val selected = orderAllMeds == isAll
                                    Surface(
                                        onClick = { orderAllMeds = isAll },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) WhatsAppGreen else EmPalette.White,
                                        border = BorderStroke(1.dp, if (selected) WhatsAppGreen else EmPalette.Border),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (selected) EmPalette.White else EmPalette.Deep,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                if (!orderAllMeds) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    listOf(1, 2, 3).forEach { count ->
                                        val selected = refillStrips == count
                                        Surface(
                                            onClick = { refillStrips = count },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) EmPalette.Deep else EmPalette.White,
                                            border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .widthIn(min = 48.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            ) {
                                                Text(
                                                    text = "${count}x",
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (selected) EmPalette.White else EmPalette.Deep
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

            // 5. Real-time Firestore Approved Partners ONLY (no demo doctors/stores/centers)
            when (selectedPartnerTab) {
                NearbyPartnerTab.DOCTORS -> {
                    if (filteredDoctors.isEmpty()) {
                        item {
                            NearbyPartnerEmptyState(
                                lang = language,
                                isLoading = !doctorsLoaded,
                                isSignedOut = firebaseUid.isNullOrBlank(),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredDoctors, key = { "approved_doc_${it.first.id}" }) { (doc, dist, _) ->
                            NearbyDoctorPartnerCard(
                                doctor = doc,
                                distanceKm = dist,
                                lang = language,
                                onOpenProfile = { selectedProfile = SelectedPartnerProfile.Doctor(doc, dist) },
                                onBookAppointment = { onBookPartnerDoctor(doc, false) },
                                onVideoConsultancy = { onBookPartnerDoctor(doc, true) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                NearbyPartnerTab.MEDICAL_STORES -> {
                    if (filteredStores.isEmpty()) {
                        item {
                            NearbyPartnerEmptyState(
                                lang = language,
                                isLoading = !storesLoaded,
                                isSignedOut = firebaseUid.isNullOrBlank(),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredStores, key = { "approved_store_${it.first.id}" }) { (store, dist, _) ->
                            NearbyMedicalStorePartnerCard(
                                store = store,
                                distanceKm = dist,
                                lang = language,
                                onOpenProfile = { selectedProfile = SelectedPartnerProfile.MedicalStore(store, dist) },
                                onOrderMedicines = { orderingStore = store },
                                onCallStore = { dialApprovedPartner(context, store.mobile) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                NearbyPartnerTab.DIAGNOSTIC_CENTERS -> {
                    if (filteredLabs.isEmpty()) {
                        item {
                            NearbyPartnerEmptyState(
                                lang = language,
                                isLoading = !labsLoaded,
                                isSignedOut = firebaseUid.isNullOrBlank(),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(filteredLabs, key = { "approved_lab_${it.first.id}" }) { (lab, dist, _) ->
                            NearbyDiagnosticPartnerCard(
                                lab = lab,
                                distanceKm = dist,
                                lang = language,
                                onOpenProfile = { selectedProfile = SelectedPartnerProfile.DiagnosticCenter(lab, dist) },
                                onBookTest = { onBookPartnerDiagnostic(lab) },
                                onCallCenter = { dialApprovedPartner(context, lab.mobile) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // 6. Moved-to-bottom compact extras: Maps Quick Search, Add Form, Cloud Info & Confirm Note
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Compact Mint Confirm Tip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinic_confirm_disclaimer")
                    ) {
                        Text(
                            text = locText(language, en = "Call and confirm before visiting", te = "వెళ్లే ముందు ఫోన్ చేసి నిర్ధారించుకోండి", hi = "जाने से पहले कॉल करके पुष्टि करें", ta = "செல்வதற்கு முன் அழைத்து உறுதிசெய்யவும்", kn = "ಹೋಗುವ ಮೊದಲು ಕರೆ ಮಾಡಿ ಖಚಿತಪಡಿಸಿಕೊಳ್ಳಿ"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = EmPalette.Deep,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    // Compact Google Maps Search Box (strictly Emerald/White — moved below list!)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nearby_map_quick_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = locText(language, en = "Open in Google Maps", te = "మ్యాప్‌లో చుట్టుపక్కల చూడండి", hi = "Google Maps में खोजें", ta = "Google Maps இல் காண்க", kn = "Google Maps ನಲ್ಲಿ ತೆರೆಯಿರಿ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = EmPalette.Deep
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MapMiniChip(
                                    label = locText(language, en = "Hospitals", te = "ఆసుపత్రులు", hi = "अस्पताल", ta = "மருத்துவமனை", kn = "ಆಸ್ಪತ್ರೆ"),
                                    imageRes = R.drawable.img_hospital_building_1797913271419,
                                    fontFamily = fontFamily,
                                    modifier = Modifier.weight(1f).testTag("map_nearby_hospitals_button")
                                ) {
                                    launchNearbyMap("hospitals")
                                }
                                MapMiniChip(
                                    label = locText(language, en = "Medical Stores", te = "మెడికల్ స్టోర్స్", hi = "मेडिकल स्टोर", ta = "மருந்தகம்", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್"),
                                    imageRes = R.drawable.img_medical_store_1797913271804,
                                    fontFamily = fontFamily,
                                    modifier = Modifier.weight(1f).testTag("map_nearby_stores_button")
                                ) {
                                    launchNearbyMap("medical store pharmacy")
                                }
                                MapMiniChip(
                                    label = locText(language, en = "Diagnostics", te = "డయాగ్నోస్టిక్స్", hi = "डायग्नोस्टिक्स", ta = "ஆய்வகம்", kn = "ಡಯಾಗ್ನೋಸ್ಟಿಕ್ಸ್"),
                                    imageRes = R.drawable.img_diagnostic_lab_1797932969099,
                                    fontFamily = fontFamily,
                                    modifier = Modifier.weight(1f).testTag("map_nearby_labs_button")
                                ) {
                                    launchNearbyMap("diagnostic lab blood test")
                                }
                            }
                        }
                    }

                    // Compact Add Custom Clinic / Store button
                    OutlinedButton(
                        onClick = { showAddForm = !showAddForm },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.4.dp, EmPalette.Primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("clinic_toggle_add_form_button")
                    ) {
                        Icon(
                            imageVector = if (showAddForm) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = EmPalette.Primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showAddForm) {
                                locText(language, en = "Close Form", te = "ఫారమ్ మూసివేయి", hi = "फ़ॉर्म बंद करें", ta = "படிவத்தை மூடு", kn = "ಫಾರ್ಮ್ ಮುಚ್ಚಿ")
                            } else {
                                locText(language, en = "Add Hospital / Medical Store", te = "కొత్త ఆసుపత్రి / స్టోర్ నమోదు చేయండి", hi = "अस्पताल / मेडिकल स्टोर जोड़ें", ta = "மருத்துவமனை / மருந்தகம் சேர்", kn = "ಆಸ್ಪತ್ರೆ / ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಸೇರಿಸಿ")
                            },
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EmPalette.Deep
                        )
                    }

                    if (showAddForm) {
                        ClinicRegistrationFormCard(
                            language = language,
                            nameInput = nameInput,
                            onNameChange = { nameInput = it; formError = null },
                            villageInput = villageInput,
                            onVillageChange = { villageInput = it; formError = null },
                            phoneInput = phoneInput,
                            onPhoneChange = { phoneInput = it; formError = null },
                            distanceInput = distanceInput,
                            onDistanceChange = { distanceInput = it },
                            addressInput = addressInput,
                            onAddressChange = { addressInput = it },
                            selectedType = selectedType,
                            onTypeChange = {
                                selectedType = it
                                if (it == ClinicType.PHARMACY) teleOrderInput = true
                            },
                            open24hInput = open24hInput,
                            onOpen24hChange = { open24hInput = it },
                            teleOrderInput = teleOrderInput,
                            onTeleOrderChange = { teleOrderInput = it },
                            hasGpsPin = formLat != null && formLng != null,
                            onStampGps = triggerDetect,
                            formError = formError,
                            onSave = {
                                val n = nameInput.trim()
                                val v = villageInput.trim()
                                val p = phoneInput.trim()
                                if (n.length < 2 || v.length < 2 || (p.isNotEmpty() && p.length < 6)) {
                                    formError = locText(language, en = "Enter a valid name (2+) and city (2+)", te = "పేరు (2+), ఊరు (2+) తప్పనిసరి", hi = "मान्य नाम (2+) और शहर (2+) दर्ज करें", ta = "சரியான பெயர் (2+) மற்றும் ஊர் (2+) உள்ளிடவும்", kn = "ಮಾನ್ಯ ಹೆಸರು (2+) ಮತ್ತು ನಗರ (2+) ನಮೂದಿಸಿ")
                                    return@ClinicRegistrationFormCard
                                }
                                val d = distanceInput.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                                onAddCustomClinic(
                                    n, v, p, selectedType, open24hInput, d,
                                    addressInput.trim(), formLat, formLng,
                                    teleOrderInput || selectedType == ClinicType.PHARMACY
                                )
                                OfflineDirectoryStorage.appendUserEntry(
                                    context,
                                    ClinicItem(
                                        id = "user_${System.currentTimeMillis()}",
                                        name = n,
                                        type = selectedType,
                                        village = v,
                                        distanceKm = d,
                                        phone = p,
                                        open24Hours = open24hInput,
                                        address = addressInput.trim().ifBlank { "$n, $v" },
                                        isCustom = true,
                                        latitude = formLat,
                                        longitude = formLng,
                                        supportsTeleOrder = teleOrderInput || selectedType == ClinicType.PHARMACY,
                                        openTimeText = if (open24hInput) "24 Hours" else ""
                                    )
                                )
                                offlineDefaultsVersion += 1
                                nameInput = ""
                                villageInput = ""
                                phoneInput = ""
                                addressInput = ""
                                distanceInput = "1.5"
                                formLat = null
                                formLng = null
                                showAddForm = false
                            }
                        )
                    }

                    // Cloud sync card moved softly to bottom
                    if (currentUserUid == null) {
                        CloudSignInCard(
                            titleTe = locText(language, en = "Live Hospital Cloud (Optional)", te = "లైవ్ ఆసుపత్రి క్లౌడ్ (ఐచ్ఛికం)", hi = "लाइव अस्पताल क्लाउड (वैकल्पिक)", ta = "நேரலை மருத்துவமனை கிளவுட் (விருப்பம்)", kn = "ಲೈವ್ ಆಸ್ಪತ್ರೆ ಕ್ಲೌಡ್ (ಐಚ್ಛಿಕ)"),
                            subtitleTe = locText(language, en = "Offline list always works. Sign in with Google for live updates.", te = "ఆఫ్‌లైన్ జాబితా ఎల్లప్పుడూ పనిచేస్తుంది. లైవ్ అప్‌డేట్ల కోసం Google సైన్ ఇన్ చేయండి.", hi = "ऑफ़लाइन सूची हमेशा काम करती है। लाइव अपडेट के लिए Google साइन इन करें।", ta = "ஆஃப்லைன் பட்டியல் எப்போதும் இயங்கும். நேரலை தகவலுக்கு Google உள்நுழையவும்.", kn = "ಆಫ್‌ಲೈನ್ ಪಟ್ಟಿ ಯಾವಾಗಲೂ ಕಾರ್ಯನಿರ್ವಹಿಸುತ್ತದೆ. ಲೈವ್ ಅಪ್‌ಡೇಟ್‌ಗಳಿಗೆ Google ಸೈನ್ ಇನ್ ಮಾಡಿ.")
                        )
                    } else {
                        CloudConnectedBadge(
                            userEmail = currentUserEmail,
                            syncedCount = cloudClinics.size
                        )
                        if (!cloudError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmPalette.Mint,
                                border = BorderStroke(1.dp, EmPalette.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = locText(language, en = "Showing offline directory.", te = "ఆఫ్‌లైన్ జాబితా చూపిస్తున్నాము.", hi = "ऑफ़लाइन सूची दिखाई जा रही है।", ta = "ஆஃப்லைன் பட்டியல் காட்டப்படுகிறது.", kn = "ಆಫ್‌ಲೈನ್ ಪಟ್ಟಿಯನ್ನು ತೋರಿಸಲಾಗುತ್ತಿದೆ."),
                                    fontFamily = fontFamily,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Persistent Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.HOME,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    orderingStore?.let { store ->
        MedicalStoreOrderDialog(
            store = store,
            patientName = userName,
            areaName = detectedLocation?.areaName.orEmpty().ifBlank { store.city },
            medicinesSummary = medicinesSummary,
            lang = language,
            onDismiss = { orderingStore = null }
        )
    }

    offlineAddressClinic?.let { clinic ->
        AlertDialog(
            onDismissRequest = { offlineAddressClinic = null },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = clinic.name,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = EmPalette.Deep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = locText(language, en = "No internet or Maps app available. Address:", te = "ఇంటర్నెట్ లేదు లేదా మ్యాప్స్ యాప్ లేదు. చిరునామా:", hi = "इंटरनेट या मैप्स ऐप उपलब्ध नहीं है। पता:", ta = "இணையம் அல்லது Maps செயலி இல்லை. முகவரி:", kn = "ಇಂಟರ್ನೆಟ್ ಅಥವಾ ಮ್ಯಾಪ್ಸ್ ಆ್ಯಪ್ ಲಭ್ಯವಿಲ್ಲ. ವಿಳಾಸ:"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = EmPalette.Ink
                    )
                    Text(text = clinic.address, fontFamily = JakartaFont, fontSize = 14.sp, color = EmPalette.Muted)
                    if (clinic.phone.isNotBlank()) {
                        Text(
                            text = clinic.phone,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EmPalette.Primary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        HealthSafetyUtils.dialPhone(context, clinic.phone.ifBlank { "108" })
                        offlineAddressClinic = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange)
                ) {
                    Text(locText(language, en = "Call", te = "కాల్", hi = "कॉल", ta = "அழைப்பு", kn = "ಕರೆ"), fontFamily = fontFamily, color = EmPalette.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { offlineAddressClinic = null }) {
                    Text(locText(language, en = "OK", te = "సరే", hi = "ठीक है", ta = "சரி", kn = "ಸರಿ"), fontFamily = fontFamily, color = EmPalette.Muted)
                }
            }
        )
    }

    phoneEditClinic?.let { clinic ->
        AlertDialog(
            onDismissRequest = { phoneEditClinic = null },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = locText(language, en = "Add Phone Number", te = "ఫోన్ నంబర్ జోడించండి", hi = "फोन नंबर जोड़ें", ta = "தொலைபேசி எண் சேர்", kn = "ಫೋನ್ ಸಂಖ್ಯೆ ಸೇರಿಸಿ"),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = EmPalette.Deep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${clinic.name} (${clinic.village})",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = EmPalette.Primary
                    )
                    OutlinedTextField(
                        value = phoneEditInput,
                        onValueChange = {
                            phoneEditInput = it
                            phoneEditError = null
                        },
                        label = { Text(locText(language, en = "Phone / WhatsApp Number", te = "ఫోన్ / WhatsApp నంబర్", hi = "फोन / WhatsApp नंबर", ta = "தொலைபேசி / WhatsApp எண்", kn = "ಫೋನ್ / WhatsApp ಸಂಖ್ಯೆ"), fontFamily = fontFamily) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmPalette.Primary,
                            unfocusedBorderColor = EmPalette.Border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinic_add_phone_input")
                    )
                    if (!phoneEditError.isNullOrBlank()) {
                        Text(
                            text = phoneEditError.orEmpty(),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = EmPalette.AlertRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = phoneEditInput.trim()
                        if (cleaned.filter { it.isDigit() }.length < 6) {
                            phoneEditError = locText(language, en = "Enter a valid phone number (6+ digits)", te = "సరైన ఫోన్ నంబర్ ఇవ్వండి (6+ అంకెలు)", hi = "मान्य फोन नंबर दर्ज करें (6+ अंक)", ta = "சரியான தொலைபேசி எண்ணை உள்ளிடவும் (6+ இலக்கம்)", kn = "ಮಾನ್ಯ ಫೋನ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ (6+ ಅಂಕೆಗಳು)")
                            return@Button
                        }
                        OfflineDirectoryStorage.updateEntryPhone(context, clinic, cleaned)
                        offlineDefaultsVersion += 1
                        if (currentUserUid != null) {
                            onAddCustomClinic(
                                clinic.name, clinic.village, cleaned, clinic.type,
                                clinic.open24Hours, clinic.distanceKm, clinic.address,
                                clinic.latitude, clinic.longitude,
                                clinic.supportsTeleOrder || clinic.type == ClinicType.PHARMACY
                            )
                        } else {
                            Toast.makeText(
                                context,
                                locText(language, en = "Phone number saved!", te = "ఫోన్ నంబర్ సేవ్ అయింది!", hi = "फोन नंबर सहेजा गया!", ta = "எண் சேமிக்கப்பட்டது!", kn = "ಫೋನ್ ಸಂಖ್ಯೆ ಉಳಿಸಲಾಗಿದೆ!"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        phoneEditClinic = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                    modifier = Modifier.testTag("clinic_add_phone_save_button")
                ) {
                    Text(locText(language, en = "Save", te = "సేవ్", hi = "सहेजें", ta = "சேமி", kn = "ಉಳಿಸಿ"), fontFamily = fontFamily, color = EmPalette.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { phoneEditClinic = null }) {
                    Text(locText(language, en = "Cancel", te = "రద్దు", hi = "रद्द करें", ta = "ரத்து", kn = "ರದ್ದು"), fontFamily = fontFamily, color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun ClinicCategoryCard(
    title: String,
    @DrawableRes imageRes: Int,
    count: Int,
    selected: Boolean,
    unselectedColor: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) EmPalette.Deep else unselectedColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
        shadowElevation = if (selected) 6.dp else 2.dp,
        modifier = modifier.heightIn(min = 128.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) EmPalette.Orange else EmPalette.White,
                border = if (selected) null else BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = count.toString(),
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = if (selected) EmPalette.White else EmPalette.Deep,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.White,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) EmPalette.White else EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(62.dp)
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = title,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    color = if (selected) EmPalette.White else EmPalette.Ink,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MapMiniChip(
    label: String,
    @DrawableRes imageRes: Int,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = EmPalette.CardCream,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.heightIn(min = 86.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.size(40.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = label,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = EmPalette.Deep,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmeraldClinicCard(
    resolved: ResolvedClinic,
    language: AppLanguage,
    onCall: () -> Unit,
    onMap: () -> Unit,
    onTeleOrderWhatsApp: () -> Unit,
    onDeleteCustom: (Long) -> Unit,
    onDeleteCloud: (String) -> Unit,
    onAddPhoneClick: (ClinicItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val clinic = resolved.item
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    val isPharmacy = clinic.type == ClinicType.PHARMACY
    val isLab = clinic.isLab
    val hasPhone = clinic.phone.isNotBlank()
    val hasMobile = hasPhone && LocationUtils.isMobileNumber(clinic.phone)
    val isOpen = clinic.open24Hours || clinic.openTimeText.isNotBlank()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("clinic_card_${clinic.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left: Real 3D illustrated hospital / medical store / diagnostic lab photo badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.size(64.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = when {
                                isLab -> R.drawable.img_diagnostic_lab_1797932969099
                                isPharmacy -> R.drawable.img_medical_store_1797913271804
                                else -> R.drawable.img_hospital_building_1797913271419
                            }
                        ),
                        contentDescription = when {
                            isLab -> locText(language, en = "Diagnostic Lab", te = "డయాగ్నోస్టిక్ ల్యాబ్", hi = "डायग्नोस्टिक लैब", ta = "பரிசோதனை ஆய்வகம்", kn = "ಡಯಾಗ್ನೋಸ್ಟಿಕ್ ಲ್ಯಾಬ್")
                            isPharmacy -> locText(language, en = "Medical Store", te = "మెడికల్ స్టోర్", hi = "मेडिकल स्टोर", ta = "மருந்தகம்", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್")
                            else -> pickLangPair(language, en = clinic.type.labelEn, te = clinic.type.labelTe)
                        },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Right: Name + Village/Type + Distance + Open Now green badge
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = clinic.name,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        lineHeight = 20.sp,
                        color = EmPalette.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isLab -> "${locText(language, en = "Diagnostic Lab", te = "డయాగ్నోస్టిక్ ల్యాబ్", hi = "डायग्नोस्टिक लैब", ta = "பரிசோதனை ஆய்வகம்", kn = "ಡಯಾಗ್ನೋಸ್ಟಿಕ್ ಲ್ಯಾಬ್")} • ${clinic.village}"
                            isPharmacy -> "${locText(language, en = "Medical Store", te = "మెడికల్ స్టోర్", hi = "मेडिकल स्टोर", ta = "மருந்தகம்", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್")} • ${clinic.village}"
                            else -> "${pickLangPair(language, en = clinic.type.labelEn, te = clinic.type.labelTe)} • ${clinic.village}"
                        },
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = EmPalette.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${resolved.computedDistanceKm} km",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = EmPalette.Deep
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isOpen) OpenBadgeBg else EmPalette.MintBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isOpen) OpenDotGreen else EmPalette.Muted)
                                )
                                Text(
                                    text = if (clinic.openTimeText.isNotBlank()) {
                                        clinic.openTimeText
                                    } else if (clinic.open24Hours) {
                                        locText(language, en = "Open Now • 24h", te = "తెరిచి ఉంది • 24గం", hi = "अभी खुला • 24घं", ta = "திறந்துள்ளது • 24மணி", kn = "ತೆರೆದಿದೆ • 24ಗಂ")
                                    } else {
                                        locText(language, en = "Day Only", te = "పగటిపూట మాత్రమే", hi = "केवल दिन में", ta = "பகல் மட்டும்", kn = "ಹಗಲು ಮಾತ್ರ")
                                    },
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = if (isOpen) EmPalette.Deep else EmPalette.Muted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Single row: Call (Orange) | Directions (White Outlined) | WhatsApp (Green)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCall,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(if (hasPhone) "call_clinic_${clinic.id}" else "call_108_clinic_${clinic.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call",
                        tint = EmPalette.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasPhone) {
                            locText(language, en = "Call", te = "కాల్", hi = "कॉल", ta = "அழை", kn = "ಕರೆ")
                        } else {
                            locText(language, en = "Call 108", te = "108", hi = "108", ta = "108", kn = "108")
                        },
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = EmPalette.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onMap,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                    border = BorderStroke(1.2.dp, EmPalette.Deep),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("directions_clinic_${clinic.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Directions",
                        tint = EmPalette.Primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = locText(language, en = "Directions", te = "దిశలు", hi = "दिशा", ta = "திசை", kn = "ದಿಕ್ಕು"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = EmPalette.Deep,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasMobile) {
                    Button(
                        onClick = onTeleOrderWhatsApp,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.18f)
                            .heightIn(min = 48.dp)
                            .testTag("tele_order_whatsapp_${clinic.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = "WhatsApp",
                            tint = EmPalette.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "WhatsApp",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = EmPalette.White,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Secondary row only when extra actions exist (Add phone / Delete custom)
            val showDelete = (clinic.isCloud && clinic.isOwnedByCurrentUser && clinic.cloudId != null) ||
                (clinic.isCustom && clinic.id.removePrefix("custom_").toLongOrNull() != null)
            if (!hasPhone || showDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasPhone) {
                        Surface(
                            onClick = { onAddPhoneClick(clinic) },
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.MintBg,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_phone_clinic_${clinic.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = EmPalette.Primary, modifier = Modifier.size(14.dp))
                                Text(
                                    text = locText(language, en = "Add Phone", te = "నంబర్ జోడించు", hi = "नंबर जोड़ें", ta = "எண் சேர்", kn = "ಸಂಖ್ಯೆ ಸೇರಿಸಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (clinic.isCloud && clinic.isOwnedByCurrentUser && clinic.cloudId != null) {
                        IconButton(
                            onClick = { onDeleteCloud(clinic.cloudId) },
                            modifier = Modifier.testTag("delete_cloud_clinic_${clinic.cloudId}")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                        }
                    } else if (clinic.isCustom) {
                        val rawId = clinic.id.removePrefix("custom_").toLongOrNull()
                        if (rawId != null) {
                            IconButton(onClick = { onDeleteCustom(rawId) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClinicRegistrationFormCard(
    language: AppLanguage,
    nameInput: String,
    onNameChange: (String) -> Unit,
    villageInput: String,
    onVillageChange: (String) -> Unit,
    phoneInput: String,
    onPhoneChange: (String) -> Unit,
    distanceInput: String,
    onDistanceChange: (String) -> Unit,
    addressInput: String,
    onAddressChange: (String) -> Unit,
    selectedType: ClinicType,
    onTypeChange: (ClinicType) -> Unit,
    open24hInput: Boolean,
    onOpen24hChange: (Boolean) -> Unit,
    teleOrderInput: Boolean,
    onTeleOrderChange: (Boolean) -> Unit,
    hasGpsPin: Boolean,
    onStampGps: () -> Unit,
    formError: String?,
    onSave: () -> Unit
) {
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.2.dp, EmPalette.Primary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = locText(language, en = "Add Hospital / Medical Store", te = "కొత్త ఆసుపత్రి / మెడికల్ స్టోర్ నమోదు", hi = "नया अस्पताल / मेडिकल स्टोर जोड़ें", ta = "புதிய மருத்துவமனை / மருந்தகம் சேர்", kn = "ಹೊಸ ಆಸ್ಪತ್ರೆ / ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಸೇರಿಸಿ"),
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = EmPalette.Deep
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHARMACY, ClinicType.PRIVATE).forEach { t ->
                        TypeChoiceChip(t, language, selectedType == t, { onTypeChange(t) }, Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHC, ClinicType.GOVT).forEach { t ->
                        TypeChoiceChip(t, language, selectedType == t, { onTypeChange(t) }, Modifier.weight(1f))
                    }
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = {
                    Text(
                        if (selectedType == ClinicType.PHARMACY) {
                            locText(language, en = "Medical Store Name", te = "మెడికల్ స్టోర్ పేరు", hi = "मेडिकल स्टोर का नाम", ta = "மருந்தக பெயர்", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಹೆಸರು")
                        } else {
                            locText(language, en = "Hospital Name", te = "ఆసుపత్రి పేరు", hi = "अस्पताल का नाम", ta = "மருத்துவமனை பெயர்", kn = "ಆಸ್ಪತ್ರೆಯ ಹೆಸರು")
                        },
                        fontFamily = fontFamily
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_name_input")
            )
            OutlinedTextField(
                value = villageInput,
                onValueChange = onVillageChange,
                label = { Text(locText(language, en = "Village / City", te = "గ్రామం / పట్టణం", hi = "गाँव / शहर", ta = "கிராமம் / நகரம்", kn = "ಗ್ರಾಮ / ನಗರ"), fontFamily = fontFamily) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_village_input")
            )
            OutlinedTextField(
                value = phoneInput,
                onValueChange = onPhoneChange,
                label = { Text(locText(language, en = "Phone / WhatsApp Number", te = "ఫోన్ / WhatsApp నంబర్", hi = "फोन / WhatsApp नंबर", ta = "தொலைபேசி / WhatsApp எண்", kn = "ಫೋನ್ / WhatsApp ಸಂಖ್ಯೆ"), fontFamily = fontFamily) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_phone_input")
            )
            OutlinedTextField(
                value = addressInput,
                onValueChange = onAddressChange,
                label = { Text(locText(language, en = "Address (Optional)", te = "చిరునామా (ఐచ్ఛికం)", hi = "पता (वैकल्पिक)", ta = "முகவரி (விருப்பம்)", kn = "ವಿಳಾಸ (ಐಚ್ಛಿಕ)"), fontFamily = fontFamily) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = distanceInput,
                onValueChange = onDistanceChange,
                label = { Text(locText(language, en = "Distance (km)", te = "దూరం (km)", hi = "दूरी (km)", ta = "தூரம் (km)", kn = "ದೂರ (km)"), fontFamily = fontFamily) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = onStampGps,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, EmPalette.Primary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.MyLocation, null, tint = EmPalette.Primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasGpsPin) {
                        locText(language, en = "GPS location attached", te = "GPS లొకేషన్ జతచేయబడింది", hi = "GPS स्थान जुड़ गया", ta = "GPS இடம் இணைக்கப்பட்டது", kn = "GPS ಸ್ಥಳ ಜೋಡಿಸಲಾಗಿದೆ")
                    } else {
                        locText(language, en = "Attach current GPS location", te = "ప్రస్తుత GPS లొకేషన్ జతచేయండి", hi = "वर्तमान GPS स्थान जोड़ें", ta = "தற்போதைய GPS இடத்தை இணை", kn = "ಪ್ರಸ್ತುತ GPS ಸ್ಥಳ ಜೋಡಿಸಿ")
                    },
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = EmPalette.Deep
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(locText(language, en = "Open 24 Hours?", te = "24 గంటలు తెరిచి ఉంటుందా?", hi = "24 घंटे खुला?", ta = "24 மணி நேரம் திறந்திருக்குமா?", kn = "24 ಗಂಟೆ ತೆರೆದಿರುತ್ತದೆಯೇ?"), fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = EmPalette.Ink)
                Switch(
                    checked = open24hInput,
                    onCheckedChange = onOpen24hChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = EmPalette.White,
                        checkedTrackColor = EmPalette.Primary,
                        uncheckedThumbColor = EmPalette.White,
                        uncheckedTrackColor = UncheckedGrey
                    )
                )
            }

            if (selectedType == ClinicType.PHARMACY) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(locText(language, en = "Tele-order / Home Delivery", te = "టెలి-ఆర్డర్ / హోమ్ డెలివరీ", hi = "टेली-ऑर्डर / होम डिलीवरी", ta = "டெலி-ஆர்டர் / வீட்டு விநியோகம்", kn = "ಟೆಲಿ-ಆರ್ಡರ್ / ಹೋಮ್ ಡೆಲಿವರಿ"), fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = EmPalette.Deep)
                    Switch(
                        checked = teleOrderInput,
                        onCheckedChange = onTeleOrderChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmPalette.White,
                            checkedTrackColor = EmPalette.Primary,
                            uncheckedThumbColor = EmPalette.White,
                            uncheckedTrackColor = UncheckedGrey
                        )
                    )
                }
            }

            if (!formError.isNullOrBlank()) {
                Text(formError, fontFamily = fontFamily, color = EmPalette.AlertRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = onSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("custom_clinic_save_button")
            ) {
                Text(
                    text = if (selectedType == ClinicType.PHARMACY) {
                        locText(language, en = "Save Medical Store", te = "మెడికల్ స్టోర్ నమోదు చేయండి", hi = "मेडिकल स्टोर सहेजें", ta = "மருந்தகத்தை சேமி", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಉಳಿಸಿ")
                    } else {
                        locText(language, en = "Save", te = "సేవ్ చేయండి", hi = "सहेजें", ta = "சேமி", kn = "ಉಳಿಸಿ")
                    },
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = EmPalette.White
                )
            }
        }
    }
}

@Composable
private fun TypeChoiceChip(
    type: ClinicType,
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EmPalette.Deep else EmPalette.MintBg,
        border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
            Text(
                text = when (type) {
                    ClinicType.PHC -> "PHC"
                    ClinicType.GOVT -> locText(language, en = "Govt Hospital", te = type.labelTe, hi = "सरकारी अस्पताल", ta = "அரசு மருத்துவமனை", kn = "ಸರ್ಕಾರಿ ಆಸ್ಪತ್ರೆ")
                    ClinicType.PRIVATE -> locText(language, en = "Private", te = type.labelTe, hi = "निजी", ta = "தனியார்", kn = "ಖಾಸಗಿ")
                    ClinicType.PHARMACY -> locText(language, en = "Medical Store", te = type.labelTe, hi = "मेडिकल स्टोर", ta = "மருந்தகம்", kn = "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್")
                },
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (selected) EmPalette.White else EmPalette.Ink,
                textAlign = TextAlign.Center
            )
        }
    }
}
