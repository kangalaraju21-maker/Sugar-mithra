package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.ClinicItem
import com.example.data.ClinicType
import com.example.data.CustomClinicEntity
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.NetworkUtils

@Composable
fun NearestClinicsScreen(
    customClinics: List<CustomClinicEntity>,
    language: AppLanguage,
    onAddCustomClinic: (name: String, village: String, phone: String, type: ClinicType, open24h: Boolean, distanceKm: Double, address: String) -> Unit,
    onDeleteCustomClinic: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var villageQuery by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }
    var offlineAddressClinic by remember { mutableStateOf<ClinicItem?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var villageInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }
    var distanceInput by remember { mutableStateOf("1.5") }
    var selectedType by remember { mutableStateOf(ClinicType.PHC) }
    var open24hInput by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val allClinics = remember(customClinics, villageQuery) {
        val customMapped = customClinics.map {
            ClinicItem(
                id = "custom_${it.id}",
                name = it.name,
                type = ClinicType.fromCode(it.type),
                village = it.village,
                distanceKm = it.distanceKm,
                phone = it.phone,
                open24Hours = it.open24Hours,
                address = it.address.ifBlank { "${it.name}, ${it.village}" },
                isCustom = true
            )
        }
        val combined = (customMapped + ClinicCatalog.DEMO_CLINICS).sortedBy { it.distanceKm }
        val q = villageQuery.trim().lowercase()
        if (q.isBlank()) combined else combined.filter {
            it.village.lowercase().contains(q) || it.name.lowercase().contains(q)
        }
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
                titleTe = "దగ్గరి ఆసుపత్రి",
                titleEn = "Nearest Hospitals & Clinics",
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.5.dp, Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ఈ list ముందే save చేసింది. Internet ఉన్నప్పుడు update అవుతుంది.\nOffline cached list.",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = villageQuery,
                    onValueChange = { villageQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clinic_village_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = CardTeal) },
                    label = {
                        Text(
                            text = "గ్రామం / పట్టణం పేరు / Search village",
                            fontFamily = NotoTeluguFont,
                            fontSize = 15.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                Button(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .testTag("clinic_toggle_add_form_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BpBlue, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showAddForm) "ఫారమ్ మూసివేయి / Close Form" else "నా దగ్గరి ఆసుపత్రి add చేయండి",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }

                if (showAddForm) {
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
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it; formError = null },
                                label = { Text("ఆసుపత్రి పేరు / Clinic Name", fontFamily = NotoTeluguFont) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_name_input")
                            )
                            OutlinedTextField(
                                value = villageInput,
                                onValueChange = { villageInput = it; formError = null },
                                label = { Text("గ్రామం / పట్టణం / Village", fontFamily = NotoTeluguFont) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_village_input")
                            )
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it; formError = null },
                                label = { Text("ఫోన్ నంబర్ / Phone", fontFamily = NotoTeluguFont) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("custom_clinic_phone_input")
                            )
                            OutlinedTextField(
                                value = distanceInput,
                                onValueChange = { distanceInput = it },
                                label = { Text("దూరం (km) / Distance km", fontFamily = NotoTeluguFont) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = addressInput,
                                onValueChange = { addressInput = it },
                                label = { Text("చిరునామా / Address (Optional)", fontFamily = NotoTeluguFont) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClinicType.entries.forEach { t ->
                                    val sel = selectedType == t
                                    Surface(
                                        onClick = { selectedType = t },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (sel) CardTeal else SoftCreamSurface,
                                        border = BorderStroke(1.5.dp, if (sel) CardTeal else BorderStone)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                            Text(
                                                text = t.labelEn,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (sel) Color.White else InkPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "24 గంటలు తెరిచి ఉంటుందా? / Open 24h",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = InkPrimary
                                )
                                Switch(checked = open24hInput, onCheckedChange = { open24hInput = it })
                            }

                            if (!formError.isNullOrBlank()) {
                                Text(
                                    text = formError.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    color = SugarRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Button(
                                onClick = {
                                    val n = nameInput.trim()
                                    val v = villageInput.trim()
                                    val p = phoneInput.trim()
                                    if (n.isBlank() || v.isBlank() || p.isBlank()) {
                                        formError = "పేరు, గ్రామం, ఫోన్ తప్పనిసరి / Enter name, village, phone"
                                        return@Button
                                    }
                                    val d = distanceInput.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                                    onAddCustomClinic(n, v, p, selectedType, open24hInput, d, addressInput.trim())
                                    nameInput = ""
                                    villageInput = ""
                                    phoneInput = ""
                                    addressInput = ""
                                    distanceInput = "1.5"
                                    open24hInput = false
                                    showAddForm = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("custom_clinic_save_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen, contentColor = Color.White)
                            ) {
                                Text(
                                    text = "భద్రపరచు / Save Clinic",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                allClinics.forEach { clinic ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.dp, if (clinic.isCustom) BpBlue else BorderStone),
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
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = clinic.name,
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${clinic.village} • ${clinic.distanceKm} km",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = InkSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (clinic.open24Hours) MedGreenTint else SugarRedTint
                                ) {
                                    Text(
                                        text = if (clinic.open24Hours) "24h ✓" else "Day Only",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (clinic.open24Hours) MedGreenDark else SugarRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = CardTealTint) {
                                    Text(
                                        text = "${clinic.type.labelTe} / ${clinic.type.labelEn}",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = CardTeal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (clinic.isCustom) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = SoftCreamSurface) {
                                        Text(
                                            text = "My Clinic",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = BpBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "📍 ${clinic.address}",
                                fontFamily = JakartaFont,
                                fontSize = 13.sp,
                                color = InkSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { HealthSafetyUtils.dialPhone(context, clinic.phone) },
                                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen, contentColor = Color.White)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("📞 కాల్", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val launched = NetworkUtils.openDirectionsIfOnline(
                                            context,
                                            "${clinic.name}, ${clinic.address}"
                                        )
                                        if (!launched) {
                                            offlineAddressClinic = clinic
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, CardTeal)
                                ) {
                                    Icon(Icons.Rounded.Directions, contentDescription = "Directions", tint = CardTeal, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("దారి / Map", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CardTeal)
                                }
                                if (clinic.isCustom) {
                                    val rawId = clinic.id.removePrefix("custom_").toLongOrNull()
                                    if (rawId != null) {
                                        Surface(
                                            onClick = { onDeleteCustomClinic(rawId) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = SugarRedTint,
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete clinic", tint = SugarRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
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
                    Text(
                        text = clinic.address,
                        fontFamily = JakartaFont,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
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
}
