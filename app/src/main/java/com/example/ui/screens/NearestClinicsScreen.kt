package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.DetectedLocation
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocationUtils
import com.example.utils.NetworkUtils
import com.example.utils.ResolvedClinic
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.Locale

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
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var villageQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(ClinicFilterMode.ALL) }
    var showAddForm by remember { mutableStateOf(false) }
    var offlineAddressClinic by remember { mutableStateOf<ClinicItem?>(null) }
    var phoneEditClinic by remember { mutableStateOf<ClinicItem?>(null) }
    var phoneEditInput by remember { mutableStateOf("") }
    var phoneEditError by remember { mutableStateOf<String?>(null) }

    // Live coarse GPS location state + worldwide live Hospitals/Stores/Labs from OpenStreetMap
    var detectedLocation by remember { mutableStateOf<DetectedLocation?>(null) }
    var liveNearbyPlaces by remember { mutableStateOf(NearbyLivePlacesRepository.loadCachedPlaces(context)) }
    var isLocating by remember { mutableStateOf(false) }
    var isFetchingLivePlaces by remember { mutableStateOf(false) }
    var locationStatusMsg by remember { mutableStateOf<String?>(null) }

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
            locationStatusMsg = "మీ లొకేషన్ గుర్తిస్తున్నాము... / Detecting location..."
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
                locationStatusMsg = "📡 $label చుట్టూ ఆసుపత్రులు, స్టోర్లు & ల్యాబ్స్ వెతుకుతున్నాము..."
                val liveResult = NearbyLivePlacesRepository.fetchNearbyPlaces(
                    context = context,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    areaName = loc.areaName
                )
                isFetchingLivePlaces = false
                if (liveResult.places.isNotEmpty()) {
                    liveNearbyPlaces = liveResult.places
                    val hospCount = liveResult.places.count { it.type != ClinicType.PHARMACY && !it.isLab }
                    val storeCount = liveResult.places.count { it.type == ClinicType.PHARMACY }
                    val labCount = liveResult.places.count { it.isLab }
                    val sourceNote = if (liveResult.fromCache) "సేవ్ అయినవి" else "${liveResult.radiusKm}km లైవ్"
                    locationStatusMsg = "📍 $label ($sourceNote): $hospCount ఆసుపత్రులు • $storeCount స్టోర్లు • $labCount ల్యాబ్స్"
                } else {
                    locationStatusMsg = "📍 గుర్తించిన ప్రాంతం: $label (లైవ్ ఫలితాలు దొరకలేదు — Google Maps బటన్ వాడండి)"
                }
            } else {
                locationStatusMsg = "GPS ఆఫ్‌లో ఉంది. కింది ప్రాంతాలలో మీ ఊరును ఎంచుకోండి లేదా సెర్చ్ చేయండి."
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchLocationNow(fillFormAlso = showAddForm)
        } else {
            locationStatusMsg = "లొకేషన్ అనుమతి లేదు. ఊరు పేరు సెర్చ్ చేసి దగ్గరి స్టోర్లు చూడవచ్చు."
        }
    }

    // Automatically read coarse location if already granted on screen open
    LaunchedEffect(Unit) {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            fetchLocationNow(fillFormAlso = false)
        }
    }

    val medicinesSummary = remember(savedMedicines) {
        savedMedicines.take(8).joinToString("\n") { med ->
            val dosePart = if (med.dose.isNotBlank()) " (${med.dose})" else ""
            "• ${med.name}$dosePart"
        }
    }

    // Seed and load Bhadradri Kothagudem offline defaults (SharedPreferences keys "clinics" & "pharmacies")
    var offlineDefaultsVersion by remember { mutableStateOf(0) }
    val offlineDefaults = remember(offlineDefaultsVersion) {
        OfflineDirectoryStorage.loadOfflineDirectory(context)
    }

    val resolvedClinics = remember(customClinics, cloudClinics, offlineDefaults, liveNearbyPlaces, villageQuery, filterMode, detectedLocation) {
        val customMapped = customClinics.map {
            val type = ClinicType.fromCode(it.type)
            ClinicItem(
                id = "custom_${it.id}",
                name = it.name,
                type = type,
                village = it.village,
                distanceKm = it.distanceKm,
                phone = it.phone,
                open24Hours = it.open24Hours,
                address = it.address.ifBlank { "${it.name}, ${it.village}" },
                isCustom = true,
                latitude = it.latitude,
                longitude = it.longitude,
                supportsTeleOrder = it.supportsTeleOrder || type == ClinicType.PHARMACY
            )
        }
        val combined = (cloudClinics + customMapped + liveNearbyPlaces + offlineDefaults + ClinicCatalog.DEMO_CLINICS)
            .sortedByDescending { it.phone.isNotBlank() }
            .distinctBy {
                "${it.name.trim().lowercase()}_${it.village.trim().lowercase()}_${it.isLab}"
            }
        LocationUtils.resolveClinicsForLocation(
            clinics = combined,
            userLat = detectedLocation?.latitude,
            userLng = detectedLocation?.longitude,
            detectedAreaName = detectedLocation?.areaName.orEmpty(),
            searchQuery = villageQuery,
            filterMode = filterMode
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("nearest_clinics_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            SahayamTopBar(
                titleTe = "ఆసుపత్రులు & మెడికల్ స్టోర్లు",
                titleEn = "Nearby Hospitals & Medical Stores",
                accentColor = CardTeal,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Firebase Cloud Directory Banner
                if (currentUserUid == null) {
                    CloudSignInCard(
                        titleTe = "లైవ్ ఆసుపత్రి & మెడికల్ స్టోర్ క్లౌడ్",
                        subtitleTe = "Google తో సైన్ ఇన్ చేస్తే అన్ని ప్రాంతాల్లో నమోదైన ఆసుపత్రులు & స్టోర్లు లైవ్‌లో అందరికీ కనిపిస్తాయి."
                    )
                } else {
                    CloudConnectedBadge(
                        userEmail = currentUserEmail,
                        syncedCount = cloudClinics.size
                    )
                    if (!cloudError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SugarRedTint,
                            border = BorderStroke(1.dp, SugarRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "క్లౌడ్ సింక్ తాత్కాలికంగా ఆగింది (ఆఫ్‌లైన్ జాబితా చూపిస్తున్నాము).",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SugarRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                // Live Location Detection Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TealTint,
                    border = BorderStroke(1.5.dp, PrimaryTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Your Location",
                                tint = TealGradientDark,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "మీ ప్రాంతం ఆధారంగా దగ్గరివి చూపిస్తాము",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TealGradientDark
                                )
                                Text(
                                    text = locationStatusMsg
                                        ?: "Tap Detect Location to sort registered hospitals & medical stores near you.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = InkSecondary
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (LocationUtils.hasCoarseLocationPermission(context)) {
                                    fetchLocationNow(fillFormAlso = showAddForm)
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            enabled = !isLocating && !isFetchingLivePlaces,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryTeal,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("detect_location_button")
                        ) {
                            if (isLocating || isFetchingLivePlaces) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isFetchingLivePlaces) "దగ్గరివి వెతుకుతున్నాము..." else "గుర్తిస్తున్నాము... / Locating...",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                )
                            } else {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "📍 నా లొకేషన్ గుర్తించు / Detect Location",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                // Live Google Maps Nearby Quick Search (Hospitals, Medical Stores, Labs)
                val mapAreaHint = detectedLocation?.areaName.orEmpty().ifBlank { villageQuery.trim() }
                val mapCaption = when {
                    detectedLocation != null -> "ప్రస్తుత లొకేషన్ చుట్టూ (Live GPS) • Google Maps"
                    mapAreaHint.isNotBlank() -> "$mapAreaHint చుట్టూ Google Maps లో తెరుస్తుంది"
                    else -> "మీ దగ్గరలోని వాటిని Google Maps లో చూపిస్తుంది"
                }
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
                            "ఇంటర్నెట్ ఆన్ చేసి మళ్లీ ప్రయత్నించండి / Connect to internet to open Maps",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, PrimaryTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nearby_map_quick_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = "Live Map",
                                tint = PrimaryTeal,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "మ్యాప్‌లో చుట్టుపక్కల చూడండి",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                    color = TealGradientDark
                                )
                                Text(
                                    text = mapCaption,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = InkSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { launchNearbyMap("hospitals") },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.5.dp, BpBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("map_nearby_hospitals_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("🏥", fontSize = 20.sp)
                                    Text(
                                        text = "ఆసుపత్రులు",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = BpBlue,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Hospitals",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = InkSecondary
                                    )
                                }
                            }

                            Surface(
                                onClick = { launchNearbyMap("medical store pharmacy") },
                                shape = RoundedCornerShape(14.dp),
                                color = MedGreenTint,
                                border = BorderStroke(1.5.dp, MedGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("map_nearby_stores_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("💊", fontSize = 20.sp)
                                    Text(
                                        text = "మెడికల్ స్టోర్లు",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = MedGreenDark,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Stores",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = InkSecondary
                                    )
                                }
                            }

                            Surface(
                                onClick = { launchNearbyMap("diagnostic lab blood test") },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF3E8FF),
                                border = BorderStroke(1.5.dp, Color(0xFF7E22CE)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("map_nearby_labs_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("🧪", fontSize = 20.sp)
                                    Text(
                                        text = "ల్యాబ్స్",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF6B21A8),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Labs",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Tabs: All / Hospitals / Stores / Labs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClinicFilterMode.entries.forEach { mode ->
                        val selected = filterMode == mode
                        val accent = when (mode) {
                            ClinicFilterMode.PHARMACIES -> MedGreen
                            ClinicFilterMode.HOSPITALS -> BpBlue
                            ClinicFilterMode.LABS -> Color(0xFF7E22CE)
                            ClinicFilterMode.ALL -> CardTeal
                        }
                        Surface(
                            onClick = { filterMode = mode },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .testTag("clinic_filter_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent else SurfaceWhite,
                            border = BorderStroke(if (selected) 2.dp else 1.5.dp, accent)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = mode.labelTe,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (selected) Color.White else InkPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = mode.labelEn,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.92f) else InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Search Input
                OutlinedTextField(
                    value = villageQuery,
                    onValueChange = { villageQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clinic_village_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = CardTeal) },
                    label = {
                        Text(
                            text = "పేరు / ఊరు సెర్చ్ / Search by name or area",
                            fontFamily = NotoTeluguFont,
                            fontSize = 15.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                // Area Filter Chips: All, Kothagudem కొత్తగూడెం, Palwancha పాల్వంచ, Yellandu ఇల్లందు, Bhadrachalam భద్రాచలం
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClinicCatalog.BHADRADRI_AREA_CHIPS.forEach { chip ->
                        val selected = if (chip.query.isBlank()) {
                            villageQuery.isBlank()
                        } else {
                            villageQuery.equals(chip.query, ignoreCase = true)
                        }
                        Surface(
                            onClick = { villageQuery = chip.query },
                            shape = RoundedCornerShape(50),
                            color = if (selected) CardTeal else SurfaceWhite,
                            border = BorderStroke(1.5.dp, if (selected) CardTeal else BorderStone),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("area_chip_${chip.labelEn.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = chip.displayLabel,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = if (selected) Color.White else InkPrimary
                                )
                            }
                        }
                    }
                    ClinicCatalog.QUICK_AREAS
                        .filterNot { area -> ClinicCatalog.BHADRADRI_AREA_CHIPS.any { it.query.equals(area, ignoreCase = true) } }
                        .forEach { area ->
                            val selected = villageQuery.equals(area, ignoreCase = true)
                            Surface(
                                onClick = { villageQuery = area },
                                shape = RoundedCornerShape(50),
                                color = if (selected) CardTeal else SurfaceWhite,
                                border = BorderStroke(1.5.dp, if (selected) CardTeal else BorderStone),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = area,
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = if (selected) Color.White else InkPrimary
                                    )
                                }
                            }
                        }
                }

                // Required Confirmation Disclaimer
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.5.dp, CautionAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clinic_confirm_disclaimer")
                ) {
                    Text(
                        text = "వెళ్లే ముందు ఫోన్ చేసి confirm చేసుకోండి / Call and confirm before going",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(11.dp)
                    )
                }

                // Toggle Registration Form Button
                Button(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("clinic_toggle_add_form_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BpBlue, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showAddForm) "ఫారమ్ మూసివేయి / Close Form" else "ఆసుపత్రి / మెడికల్ స్టోర్ నమోదు చేయండి",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                if (showAddForm) {
                    ClinicRegistrationFormCard(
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
                        onStampGps = {
                            if (LocationUtils.hasCoarseLocationPermission(context)) {
                                fetchLocationNow(fillFormAlso = true)
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        formError = formError,
                        onSave = {
                            val n = nameInput.trim()
                            val v = villageInput.trim()
                            val p = phoneInput.trim()
                            if (n.length < 2 || v.length < 2 || (p.isNotEmpty() && p.length < 6)) {
                                formError = "పేరు (2+), గ్రామం (2+) తప్పనిసరి / Enter valid name & city"
                                return@ClinicRegistrationFormCard
                            }
                            val d = distanceInput.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                            onAddCustomClinic(
                                n,
                                v,
                                p,
                                selectedType,
                                open24hInput,
                                d,
                                addressInput.trim(),
                                formLat,
                                formLng,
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

                // Empty State
                if (resolvedClinics.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, BorderStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ఈ ప్రాంతంలో ఇంకా నమోదు కాలేదు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "పైన ఉన్న బటన్ నొక్కి మీ ఊరి ఆసుపత్రి లేదా మెడికల్ స్టోర్‌ను నమోదు చేయండి.",
                                fontFamily = NotoTeluguFont,
                                fontSize = 14.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    resolvedClinics.forEach { resolved ->
                        NearbyClinicCard(
                            resolved = resolved,
                            patientName = userName,
                            areaName = detectedLocation?.areaName.orEmpty().ifBlank { villageQuery },
                            medicinesSummary = medicinesSummary,
                            onCall = {
                                val target = resolved.item.phone.ifBlank { "108" }
                                HealthSafetyUtils.dialPhone(context, target)
                            },
                            onMap = {
                                val clinic = resolved.item
                                val launched = NetworkUtils.openDirectionsIfOnline(
                                    context,
                                    "${clinic.name}, ${clinic.address}"
                                )
                                if (!launched) offlineAddressClinic = clinic
                            },
                            onTeleOrderWhatsApp = {
                                val clinic = resolved.item
                                RefillOrderHistory.recordOrder(
                                    context = context,
                                    storeName = clinic.name,
                                    storePhone = clinic.phone,
                                    village = clinic.village,
                                    medicinesSummary = medicinesSummary
                                )
                                val msg = LocationUtils.buildTeleOrderMessage(
                                    storeName = clinic.name,
                                    patientName = userName,
                                    areaName = detectedLocation?.areaName.orEmpty().ifBlank { clinic.village },
                                    medicinesSummary = medicinesSummary
                                )
                                HealthSafetyUtils.sendWhatsAppAlert(context, clinic.phone, msg)
                            },
                            onDeleteCustom = onDeleteCustomClinic,
                            onDeleteCloud = onDeleteCloudClinic,
                            onAddPhoneClick = { clinic ->
                                phoneEditClinic = clinic
                                phoneEditInput = clinic.phone
                                phoneEditError = null
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(72.dp))
                DisclaimerFooter(language = language)
            }
        }
    }

    offlineAddressClinic?.let { clinic ->
        AlertDialog(
            onDismissRequest = { offlineAddressClinic = null },
            title = {
                Text(
                    text = "📍 ${clinic.name}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ఇంటర్నెట్ లేదు లేదా మ్యాప్స్ యాప్ లేదు. ఈ చిరునామా చూపండి:",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
                    Text(text = clinic.address, fontFamily = JakartaFont, fontSize = 15.sp, color = InkPrimary)
                    Text(
                        text = "📞 ${clinic.phone}",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MedGreenDark
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        HealthSafetyUtils.dialPhone(context, clinic.phone)
                        offlineAddressClinic = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                ) {
                    Text("📞 కాల్ / Call", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { offlineAddressClinic = null }) {
                    Text("సరే / OK", fontFamily = NotoTeluguFont)
                }
            }
        )
    }

    phoneEditClinic?.let { clinic ->
        AlertDialog(
            onDismissRequest = { phoneEditClinic = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "📞 ఫోన్ నంబర్ జోడించండి / Add Phone",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${clinic.name} (${clinic.village})",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TealGradientDark
                    )
                    OutlinedTextField(
                        value = phoneEditInput,
                        onValueChange = {
                            phoneEditInput = it
                            phoneEditError = null
                        },
                        label = { Text("ఫోన్ / WhatsApp నంబర్", fontFamily = NotoTeluguFont) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clinic_add_phone_input")
                    )
                    if (!phoneEditError.isNullOrBlank()) {
                        Text(
                            text = phoneEditError.orEmpty(),
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SugarRed
                        )
                    }
                    Text(
                        text = if (currentUserUid != null) {
                            "ఇది మీ ఫోన్‌లోనూ మరియు Firebase క్లౌడ్‌లో అందరికీ అప్‌డేట్ అవుతుంది."
                        } else {
                            "ఇది మీ ఫోన్‌లో ఆఫ్‌లైన్‌లో భద్రపరచబడుతుంది."
                        },
                        fontFamily = NotoTeluguFont,
                        fontSize = 12.5.sp,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = phoneEditInput.trim()
                        if (cleaned.filter { it.isDigit() }.length < 6) {
                            phoneEditError = "సరైన ఫోన్ నంబర్ నమోదు చేయండి (కనీసం 6 అంకెలు)"
                            return@Button
                        }
                        OfflineDirectoryStorage.updateEntryPhone(context, clinic, cleaned)
                        offlineDefaultsVersion += 1
                        if (currentUserUid != null) {
                            onAddCustomClinic(
                                clinic.name,
                                clinic.village,
                                cleaned,
                                clinic.type,
                                clinic.open24Hours,
                                clinic.distanceKm,
                                clinic.address,
                                clinic.latitude,
                                clinic.longitude,
                                clinic.supportsTeleOrder || clinic.type == ClinicType.PHARMACY
                            )
                        } else {
                            Toast.makeText(context, "ఫోన్ నంబర్ సేవ్ అయింది! / Phone saved", Toast.LENGTH_SHORT).show()
                        }
                        phoneEditClinic = null
                    },
                    modifier = Modifier.testTag("clinic_add_phone_save_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                ) {
                    Text("సేవ్ / Save", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { phoneEditClinic = null }) {
                    Text("రద్దు / Cancel", fontFamily = NotoTeluguFont)
                }
            }
        )
    }
}

@Composable
private fun ClinicRegistrationFormCard(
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, BpBlue),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "కొత్త ఆసుపత్రి / మెడికల్ స్టోర్ నమోదు",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkPrimary
            )

            // Type Selector Grid (2x2 clean)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHARMACY, ClinicType.PRIVATE).forEach { t ->
                        TypeChoiceChip(
                            type = t,
                            selected = selectedType == t,
                            onClick = { onTypeChange(t) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHC, ClinicType.GOVT).forEach { t ->
                        TypeChoiceChip(
                            type = t,
                            selected = selectedType == t,
                            onClick = { onTypeChange(t) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = {
                    Text(
                        if (selectedType == ClinicType.PHARMACY) "మెడికల్ స్టోర్ పేరు / Store Name" else "ఆసుపత్రి పేరు / Hospital Name",
                        fontFamily = NotoTeluguFont
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_name_input")
            )
            OutlinedTextField(
                value = villageInput,
                onValueChange = onVillageChange,
                label = { Text("గ్రామం / పట్టణం / City", fontFamily = NotoTeluguFont) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_village_input")
            )
            OutlinedTextField(
                value = phoneInput,
                onValueChange = onPhoneChange,
                label = { Text("ఫోన్ / WhatsApp నంబర్ / Phone", fontFamily = NotoTeluguFont) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_phone_input")
            )
            OutlinedTextField(
                value = addressInput,
                onValueChange = onAddressChange,
                label = { Text("చిరునామా / Address (Optional)", fontFamily = NotoTeluguFont) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = distanceInput,
                onValueChange = onDistanceChange,
                label = { Text("అంచనా దూరం (km) / Distance km", fontFamily = NotoTeluguFont) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = onStampGps,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, if (hasGpsPin) MedGreen else PrimaryTeal),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(
                    Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = if (hasGpsPin) MedGreenDark else PrimaryTeal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasGpsPin) "✓ GPS లొకేషన్ జతచేయబడింది" else "📍 ప్రస్తుత GPS లొకేషన్ జతచేయండి",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (hasGpsPin) MedGreenDark else PrimaryTeal
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "24 గంటలు తెరిచి ఉంటుందా?",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary
                )
                Switch(checked = open24hInput, onCheckedChange = onOpen24hChange)
            }

            if (selectedType == ClinicType.PHARMACY) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "టెలి-ఆర్డర్ / హోమ్ డెలివరీ ఉందా?",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MedGreenDark
                    )
                    Switch(checked = teleOrderInput, onCheckedChange = onTeleOrderChange)
                }
            }

            if (!formError.isNullOrBlank()) {
                Text(
                    text = formError,
                    fontFamily = NotoTeluguFont,
                    color = SugarRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("custom_clinic_save_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedGreen, contentColor = Color.White)
            ) {
                Text(
                    text = if (selectedType == ClinicType.PHARMACY) "మెడికల్ స్టోర్ నమోదు / Save Store" else "భద్రపరచు / Save Hospital",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
private fun TypeChoiceChip(
    type: ClinicType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = if (type == ClinicType.PHARMACY) MedGreen else CardTeal
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 50.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeColor else SoftCreamSurface,
        border = BorderStroke(1.5.dp, if (selected) activeColor else BorderStone)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
            Text(
                text = type.labelTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (selected) Color.White else InkPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NearbyClinicCard(
    resolved: ResolvedClinic,
    patientName: String,
    areaName: String,
    medicinesSummary: String,
    onCall: () -> Unit,
    onMap: () -> Unit,
    onTeleOrderWhatsApp: () -> Unit,
    onDeleteCustom: (Long) -> Unit,
    onDeleteCloud: (String) -> Unit,
    onAddPhoneClick: (ClinicItem) -> Unit
) {
    val clinic = resolved.item
    val isPharmacy = clinic.type == ClinicType.PHARMACY
    val isLab = clinic.isLab
    val labPurple = Color(0xFF7E22CE)
    val borderColor = when {
        isLab -> labPurple
        isPharmacy -> MedGreen
        clinic.isCustom -> BpBlue
        else -> BorderStone
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(if (isLab || isPharmacy || clinic.isCustom) 2.dp else 1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clinic_card_${clinic.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = when {
                        isLab -> Icons.Rounded.Science
                        isPharmacy -> Icons.Rounded.LocalPharmacy
                        else -> Icons.Rounded.LocalHospital
                    },
                    contentDescription = if (isLab) "Diagnostic Lab" else clinic.type.labelEn,
                    tint = when {
                        isLab -> labPurple
                        isPharmacy -> MedGreenDark
                        else -> CardTeal
                    },
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = clinic.name,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        color = InkPrimary
                    )
                    val distText = if (resolved.isLiveDistance) {
                        "${clinic.village} • 📍 ${resolved.computedDistanceKm} km దూరం"
                    } else {
                        "${clinic.village} • ~${resolved.computedDistanceKm} km"
                    }
                    Text(
                        text = distText,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (resolved.isLiveDistance || resolved.matchesAreaName) TealGradientDark else InkSecondary
                    )
                }
                val openBadgeLabel = when {
                    clinic.openTimeText.isNotBlank() -> clinic.openTimeText
                    clinic.open24Hours -> "24h ✓"
                    else -> "Day Only"
                }
                val isOpen24OrTimed = clinic.open24Hours || clinic.openTimeText.isNotBlank()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isOpen24OrTimed) MedGreenTint else SugarRedTint
                ) {
                    Text(
                        text = openBadgeLabel,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (isOpen24OrTimed) MedGreenDark else SugarRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        isLab -> Color(0xFFF3E8FF)
                        isPharmacy -> MedGreenTint
                        else -> CardTealTint
                    }
                ) {
                    Text(
                        text = when {
                            isLab -> "🧪 ల్యాబ్ / Diagnostic Lab"
                            isPharmacy -> "💊 మెడికల్ స్టోర్ • టెలి-ఆర్డర్"
                            else -> "${clinic.type.labelTe} / ${clinic.type.labelEn}"
                        },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = when {
                            isLab -> Color(0xFF6B21A8)
                            isPharmacy -> MedGreenDark
                            else -> CardTeal
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (clinic.isLiveOsm) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TealTint
                    ) {
                        Text(
                            text = "Live",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = TealGradientDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                if (resolved.matchesAreaName) {
                    Surface(shape = RoundedCornerShape(8.dp), color = TealTint) {
                        Text(
                            text = "మీ ప్రాంతం",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TealGradientDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (clinic.isCloud) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F6EE)) {
                        Text(
                            text = "☁ Live",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Color(0xFF1E6E42),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (clinic.isCustom) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SoftCreamSurface) {
                        Text(
                            text = "Saved",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = BpBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = "📍 ${clinic.address}",
                fontFamily = JakartaFont,
                fontSize = 13.5.sp,
                color = InkSecondary
            )

            val hasPhone = clinic.phone.isNotBlank()
            val hasMobile = hasPhone && LocationUtils.isMobileNumber(clinic.phone)

            if (!hasPhone) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SugarRedTint,
                        border = BorderStroke(1.dp, SugarRed.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "నంబర్ లేదు / No number",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SugarRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { onAddPhoneClick(clinic) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, PrimaryTeal),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_phone_clinic_${clinic.id}")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Phone", tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "నంబర్ యాడ్",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PrimaryTeal
                        )
                    }
                }
            } else {
                Text(
                    text = "📞 ${clinic.phone}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = TealGradientDark
                )
            }

            // Action Buttons: Call / Call 108, WhatsApp (if mobile), Directions (Google Maps search link)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag(if (hasPhone) "call_clinic_${clinic.id}" else "call_108_clinic_${clinic.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!hasPhone) SugarRed else if (isPharmacy) BpBlue else CardTeal,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (!hasPhone) "Call 108" else "కాల్ / Call",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }

                if (hasMobile) {
                    Button(
                        onClick = onTeleOrderWhatsApp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("tele_order_whatsapp_${clinic.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onMap,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("directions_clinic_${clinic.id}"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, CardTeal)
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = "Directions", tint = CardTeal, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("దారి / Map", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CardTeal)
                    }
                }

                if (clinic.isCloud && clinic.isOwnedByCurrentUser && clinic.cloudId != null) {
                    Surface(
                        onClick = { onDeleteCloud(clinic.cloudId) },
                        shape = RoundedCornerShape(12.dp),
                        color = SugarRedTint,
                        modifier = Modifier.size(50.dp).testTag("delete_cloud_clinic_${clinic.cloudId}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Cloud Listing", tint = SugarRed)
                        }
                    }
                } else if (clinic.isCustom) {
                    val rawId = clinic.id.removePrefix("custom_").toLongOrNull()
                    if (rawId != null) {
                        Surface(
                            onClick = { onDeleteCustom(rawId) },
                            shape = RoundedCornerShape(12.dp),
                            color = SugarRedTint,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = SugarRed)
                            }
                        }
                    }
                }
            }

            // Always show Google Maps Directions button when WhatsApp already occupies the second slot
            if (hasMobile) {
                OutlinedButton(
                    onClick = onMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("directions_clinic_${clinic.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, CardTeal)
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = "Directions", tint = CardTeal, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "దారి / Directions (Google Maps)",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = CardTeal
                    )
                }
            }
        }
    }
}
