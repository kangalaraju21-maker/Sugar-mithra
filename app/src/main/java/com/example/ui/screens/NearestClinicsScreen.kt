package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Science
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.launch
import java.util.Locale

private val SoftHeaderWave = Color(0xFF146B64)
private val OpenBadgeBg = Color(0xFFE6F7EE)
private val OpenDotGreen = Color(0xFF16A34A)
private val UncheckedGrey = Color(0xFFCBD5E1)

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
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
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

    // Live coarse GPS location state + cached OSM nearby places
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
            locationStatusMsg = "లొకేషన్ గుర్తిస్తున్నాము... / Detecting..."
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
                    val sourceNote = if (liveResult.fromCache) "Offline saved" else "${liveResult.radiusKm}km live"
                    locationStatusMsg = "$label • $sourceNote (${liveResult.places.size} places)"
                } else {
                    locationStatusMsg = "గుర్తించిన ప్రాంతం: $label"
                }
            } else {
                locationStatusMsg = "GPS ఆఫ్‌లో ఉంది / Select area chip below"
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchLocationNow(fillFormAlso = showAddForm)
        } else {
            locationStatusMsg = "లొకేషన్ అనుమతి లేదు / Search by area name"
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

    val medicinesSummary = remember(savedMedicines) {
        savedMedicines.take(8).joinToString("\n") { med ->
            val dosePart = if (med.dose.isNotBlank()) " (${med.dose})" else ""
            "• ${med.name}$dosePart"
        }
    }

    var offlineDefaultsVersion by remember { mutableIntStateOf(0) }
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
                "ఇంటర్నెట్ ఆన్ చేసి మళ్లీ ప్రయత్నించండి / Connect to internet",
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
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Deep Emerald Header (#0B4F4A) + Immediate Overlapping Search Bar
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(EmPalette.Deep)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = SoftHeaderWave.copy(alpha = 0.55f),
                                radius = h * 0.9f,
                                center = Offset(w * 0.92f, h * 0.1f)
                            )
                            val wavePath = Path().apply {
                                moveTo(0f, h * 0.72f)
                                quadraticTo(w * 0.4f, h * 0.5f, w * 0.78f, h * 0.78f)
                                quadraticTo(w * 0.92f, h * 0.88f, w, h * 0.68f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wavePath, color = EmPalette.Primary.copy(alpha = 0.32f))
                        }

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

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ఆసుపత్రులు & మెడికల్ స్టోర్స్",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = EmPalette.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Nearby Hospitals & Medical Stores",
                                    fontFamily = JakartaFont,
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
                                        text = "పేరు / ఊరు వెతకండి / Search",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 14.5.sp,
                                        color = EmPalette.Muted
                                    )
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = NotoTeluguFont,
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
                                    text = "మీ ప్రస్తుత లొకేషన్",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = locationStatusMsg ?: "Detect location to find nearest places",
                                    fontFamily = NotoTeluguFont,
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
                                    text = "గుర్తించు",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.White
                                )
                            }
                        }
                    }
                }
            }

            // 3. Filter Chips: Anni | Asupatrulu | Stores | Labs (Selected = Deep Green, NO blue/purple!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClinicFilterMode.entries.forEach { mode ->
                        val selected = filterMode == mode
                        val icon = when (mode) {
                            ClinicFilterMode.ALL -> Icons.Rounded.GridView
                            ClinicFilterMode.HOSPITALS -> Icons.Rounded.LocalHospital
                            ClinicFilterMode.PHARMACIES -> Icons.Rounded.LocalPharmacy
                            ClinicFilterMode.LABS -> Icons.Rounded.Science
                        }
                        Surface(
                            onClick = { filterMode = mode },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) EmPalette.Deep else EmPalette.White,
                            border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                            shadowElevation = if (selected) 2.dp else 1.dp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("clinic_filter_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) EmPalette.White else EmPalette.Primary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "${mode.labelTe} ${mode.labelEn}",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selected) EmPalette.White else EmPalette.Ink,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 4. Area Chips (Kothagudem, Palwancha, All Areas, etc.) + Results Count
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ప్రాంతం / Area",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = EmPalette.Muted
                        )
                        ClinicCatalog.BHADRADRI_AREA_CHIPS.forEach { chip ->
                            val selected = if (chip.query.isBlank()) {
                                villageQuery.isBlank()
                            } else {
                                villageQuery.equals(chip.query, ignoreCase = true)
                            }
                            Surface(
                                onClick = { villageQuery = chip.query },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) EmPalette.Deep else EmPalette.White,
                                border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("area_chip_${chip.labelEn.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (selected && chip.query.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = EmPalette.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = chip.displayLabel,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = if (selected) EmPalette.White else EmPalette.Ink
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${resolvedClinics.size} ఫలితాలు ${resolvedClinics.size} Results",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = EmPalette.Primary
                        )
                    }
                }
            }

            // 5. White 20px Hospital / Medical Store / Lab Cards
            if (resolvedClinics.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ఈ ప్రాంతంలో ఇంకా నమోదు కాలేదు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = "క్రింది బటన్ నొక్కి కొత్త ఆసుపత్రి లేదా మెడికల్ స్టోర్ నమోదు చేయండి.",
                                fontFamily = NotoTeluguFont,
                                fontSize = 13.sp,
                                color = EmPalette.Muted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = resolvedClinics,
                    key = { "${it.item.id}_${it.item.name}_${it.item.village}" }
                ) { resolved ->
                    EmeraldClinicCard(
                        resolved = resolved,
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
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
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
                            text = "వెళ్లే ముందు ఫోన్ చేసి confirm చేసుకోండి / Call and confirm before going",
                            fontFamily = NotoTeluguFont,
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
                                text = "మ్యాప్‌లో చుట్టుపక్కల చూడండి / Open in Google Maps",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = EmPalette.Deep
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MapMiniChip("ఆసుపత్రులు", "Hospitals", Modifier.weight(1f).testTag("map_nearby_hospitals_button")) {
                                    launchNearbyMap("hospitals")
                                }
                                MapMiniChip("స్టోర్లు", "Stores", Modifier.weight(1f).testTag("map_nearby_stores_button")) {
                                    launchNearbyMap("medical store pharmacy")
                                }
                                MapMiniChip("ల్యాబ్స్", "Labs", Modifier.weight(1f).testTag("map_nearby_labs_button")) {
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
                            text = if (showAddForm) "ఫారమ్ మూసివేయి / Close Form" else "కొత్త ఆసుపత్రి / స్టోర్ నమోదు చేయండి",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EmPalette.Deep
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
                            onStampGps = triggerDetect,
                            formError = formError,
                            onSave = {
                                val n = nameInput.trim()
                                val v = villageInput.trim()
                                val p = phoneInput.trim()
                                if (n.length < 2 || v.length < 2 || (p.isNotEmpty() && p.length < 6)) {
                                    formError = "పేరు (2+), ఊరు (2+) తప్పనిసరి / Enter valid name & city"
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
                            titleTe = "లైవ్ ఆసుపత్రి క్లౌడ్ (ఐచ్ఛికం)",
                            subtitleTe = "ఆఫ్‌లైన్ జాబితా ఎల్లప్పుడూ పనిచేస్తుంది. లైవ్ అప్‌డేట్ల కోసం Google సైన్ ఇన్ చేయండి."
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
                                    text = "ఆఫ్‌లైన్ జాబితా చూపిస్తున్నాము.",
                                    fontFamily = NotoTeluguFont,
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
                        text = "ఇంటర్నెట్ లేదు లేదా మ్యాప్స్ యాప్ లేదు. చిరునామా:",
                        fontFamily = NotoTeluguFont,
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
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep)
                ) {
                    Text("కాల్ / Call", fontFamily = NotoTeluguFont, color = EmPalette.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { offlineAddressClinic = null }) {
                    Text("సరే / OK", fontFamily = NotoTeluguFont, color = EmPalette.Muted)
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
                    text = "ఫోన్ నంబర్ జోడించండి / Add Phone",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = EmPalette.Deep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${clinic.name} (${clinic.village})",
                        fontFamily = NotoTeluguFont,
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
                        label = { Text("ఫోన్ / WhatsApp నంబర్", fontFamily = NotoTeluguFont) },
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
                            fontFamily = NotoTeluguFont,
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
                            phoneEditError = "సరైన ఫోన్ నంబర్ ఇవ్వండి (6+ అంకెలు)"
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
                            Toast.makeText(context, "ఫోన్ నంబర్ సేవ్ అయింది!", Toast.LENGTH_SHORT).show()
                        }
                        phoneEditClinic = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                    modifier = Modifier.testTag("clinic_add_phone_save_button")
                ) {
                    Text("సేవ్ / Save", fontFamily = NotoTeluguFont, color = EmPalette.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { phoneEditClinic = null }) {
                    Text("రద్దు / Cancel", fontFamily = NotoTeluguFont, color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun MapMiniChip(
    labelTe: String,
    labelEn: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = EmPalette.MintBg,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier.heightIn(min = 50.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(labelTe, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmPalette.Deep)
            Text(labelEn, fontFamily = JakartaFont, fontSize = 10.sp, color = EmPalette.Muted)
        }
    }
}

@Composable
private fun EmeraldClinicCard(
    resolved: ResolvedClinic,
    onCall: () -> Unit,
    onMap: () -> Unit,
    onTeleOrderWhatsApp: () -> Unit,
    onDeleteCustom: (Long) -> Unit,
    onDeleteCloud: (String) -> Unit,
    onAddPhoneClick: (ClinicItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val clinic = resolved.item
    val isPharmacy = clinic.type == ClinicType.PHARMACY
    val isLab = clinic.isLab
    val hasPhone = clinic.phone.isNotBlank()
    val hasMobile = hasPhone && LocationUtils.isMobileNumber(clinic.phone)
    val isOpen = clinic.open24Hours || clinic.openTimeText.isNotBlank()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("clinic_card_${clinic.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left: Mint rounded illustrated photo badge
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmPalette.Mint),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = EmPalette.White.copy(alpha = 0.55f),
                            radius = size.minDimension * 0.38f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                    Icon(
                        imageVector = when {
                            isLab -> Icons.Rounded.Science
                            isPharmacy -> Icons.Rounded.LocalPharmacy
                            else -> Icons.Rounded.LocalHospital
                        },
                        contentDescription = clinic.type.labelEn,
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(38.dp)
                    )
                }

                // Right: Name + Village/Type + Distance + Open Now green badge
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = clinic.name,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.5.sp,
                        lineHeight = 22.sp,
                        color = EmPalette.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isLab -> "Diagnostic Lab • ${clinic.village}"
                            isPharmacy -> "Medical Store • ${clinic.village}"
                            else -> "${clinic.type.labelEn} • ${clinic.village}"
                        },
                        fontFamily = JakartaFont,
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
                                        "Open Now • 24h"
                                    } else {
                                        "Day Only"
                                    },
                                    fontFamily = JakartaFont,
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

            // Bottom 2 Main Buttons: Call (Deep Green #0B4F4A) & Direction (White + Green Border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCall,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(if (hasPhone) "call_clinic_${clinic.id}" else "call_108_clinic_${clinic.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call",
                        tint = EmPalette.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasPhone) "కాల్ చేయండి Call" else "Call 108",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmPalette.White,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onMap,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.4.dp, EmPalette.Primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("directions_clinic_${clinic.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Directions",
                        tint = EmPalette.Primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "దిశ Direction",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmPalette.Deep,
                        maxLines = 1
                    )
                }
            }

            // Secondary row only when extra actions exist (WhatsApp order / Add phone / Delete custom)
            val showDelete = (clinic.isCloud && clinic.isOwnedByCurrentUser && clinic.cloudId != null) ||
                (clinic.isCustom && clinic.id.removePrefix("custom_").toLongOrNull() != null)
            if (hasMobile || !hasPhone || showDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasMobile) {
                        Surface(
                            onClick = onTeleOrderWhatsApp,
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.Mint,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tele_order_whatsapp_${clinic.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Send, null, tint = EmPalette.Deep, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "WhatsApp",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = EmPalette.Primary, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "నంబర్ యాడ్ / Add Phone",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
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
                text = "కొత్త ఆసుపత్రి / మెడికల్ స్టోర్ నమోదు",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = EmPalette.Deep
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHARMACY, ClinicType.PRIVATE).forEach { t ->
                        TypeChoiceChip(t, selectedType == t, { onTypeChange(t) }, Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ClinicType.PHC, ClinicType.GOVT).forEach { t ->
                        TypeChoiceChip(t, selectedType == t, { onTypeChange(t) }, Modifier.weight(1f))
                    }
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = { Text(if (selectedType == ClinicType.PHARMACY) "మెడికల్ స్టోర్ పేరు" else "ఆసుపత్రి పేరు", fontFamily = NotoTeluguFont) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_name_input")
            )
            OutlinedTextField(
                value = villageInput,
                onValueChange = onVillageChange,
                label = { Text("గ్రామం / పట్టణం / City", fontFamily = NotoTeluguFont) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_village_input")
            )
            OutlinedTextField(
                value = phoneInput,
                onValueChange = onPhoneChange,
                label = { Text("ఫోన్ / WhatsApp నంబర్", fontFamily = NotoTeluguFont) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_phone_input")
            )
            OutlinedTextField(
                value = addressInput,
                onValueChange = onAddressChange,
                label = { Text("చిరునామా / Address (Optional)", fontFamily = NotoTeluguFont) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = distanceInput,
                onValueChange = onDistanceChange,
                label = { Text("దూరం (km) / Distance", fontFamily = NotoTeluguFont) },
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
                    text = if (hasGpsPin) "GPS లొకేషన్ జతచేయబడింది" else "ప్రస్తుత GPS లొకేషన్ జతచేయండి",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = EmPalette.Deep
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("24 గంటలు తెరిచి ఉంటుందా?", fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = EmPalette.Ink)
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
                    Text("టెలి-ఆర్డర్ / హోమ్ డెలివరీ", fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = EmPalette.Deep)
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
                Text(formError, fontFamily = NotoTeluguFont, color = EmPalette.AlertRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = onSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("custom_clinic_save_button")
            ) {
                Text(
                    text = if (selectedType == ClinicType.PHARMACY) "మెడికల్ స్టోర్ నమోదు / Save" else "సేవ్ చేయండి / Save",
                    fontFamily = NotoTeluguFont,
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
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EmPalette.Deep else EmPalette.MintBg,
        border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
            Text(
                text = type.labelTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (selected) EmPalette.White else EmPalette.Ink,
                textAlign = TextAlign.Center
            )
        }
    }
}
