package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClinicCatalog
import com.example.data.ClinicFilterMode
import com.example.data.ClinicItem
import com.example.data.ClinicType
import com.example.data.CustomClinicEntity
import com.example.data.MedicineEntity
import com.example.data.OfflineDirectoryStorage
import com.example.data.RefillOrderHistory
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.utils.DetectedLocation
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocationUtils
import com.example.utils.NetworkUtils
import java.net.URLEncoder

@Composable
fun PharmacyRefillDialog(
    medicine: MedicineEntity,
    customClinics: List<CustomClinicEntity> = emptyList(),
    cloudClinics: List<ClinicItem> = emptyList(),
    userName: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var detectedLocation by remember { mutableStateOf<DetectedLocation?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val offlineDefaults = remember { OfflineDirectoryStorage.loadOfflineDirectory(context) }

    LaunchedEffect(Unit) {
        if (LocationUtils.hasCoarseLocationPermission(context)) {
            detectedLocation = LocationUtils.detectCurrentLocation(context)
        }
    }

    val stores = remember(customClinics, cloudClinics, offlineDefaults, detectedLocation, searchQuery) {
        val customMapped = customClinics
            .map {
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
        val combined = (cloudClinics + customMapped + offlineDefaults + ClinicCatalog.DEMO_CLINICS)
            .distinctBy {
                "${it.name.trim().lowercase()}_${it.address.trim().lowercase()}_${it.phone.filter(Char::isDigit)}_${it.village.trim().lowercase()}"
            }
        LocationUtils.resolveClinicsForLocation(
            clinics = combined,
            userLat = detectedLocation?.latitude,
            userLng = detectedLocation?.longitude,
            detectedAreaName = detectedLocation?.areaName.orEmpty(),
            searchQuery = searchQuery,
            filterMode = ClinicFilterMode.PHARMACIES
        ).take(20)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalPharmacy,
                    contentDescription = "Refill Pharmacy",
                    tint = MedGreenDark,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "టెలి-ఆర్డర్ / Order Refill",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "${medicine.name} (${medicine.tabletsLeft} left)",
                        fontFamily = JakartaFont,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.dp, CautionAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "వెళ్లే ముందు ఫోన్ చేసి confirm చేసుకోండి / Call and confirm before going",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(9.dp)
                    )
                }

                val lastOrder = remember { RefillOrderHistory.getLastOrder(context) }
                if (lastOrder != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TealTint,
                        border = BorderStroke(1.5.dp, PrimaryTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🔄 గత ఆర్డర్ మళ్లీ పంపండి / Repeat Order",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = TealGradientDark
                            )
                            Text(
                                text = "${lastOrder.storeName} (${HealthSafetyUtils.formatShortDate(lastOrder.timestamp)})",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = InkPrimary
                            )
                            if (lastOrder.medicinesSummary.isNotBlank()) {
                                Text(
                                    text = lastOrder.medicinesSummary,
                                    fontFamily = NotoTeluguFont,
                                    fontSize = 12.5.sp,
                                    color = InkSecondary
                                )
                            }
                            Button(
                                onClick = {
                                    val msg = LocationUtils.buildTeleOrderMessage(
                                        storeName = lastOrder.storeName,
                                        patientName = userName,
                                        areaName = lastOrder.village,
                                        medicinesSummary = lastOrder.medicinesSummary
                                    )
                                    HealthSafetyUtils.sendWhatsAppAlert(context, lastOrder.storePhone, msg)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("repeat_last_order_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = "Repeat Order", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("1-ట్యాప్ Repeat Order", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = CardTeal) },
                    label = { Text("పేరు / ఊరు సెర్చ్", fontFamily = NotoTeluguFont, fontSize = 13.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClinicCatalog.BHADRADRI_AREA_CHIPS.forEach { chip ->
                        val selected = if (chip.query.isBlank()) {
                            searchQuery.isBlank()
                        } else {
                            searchQuery.equals(chip.query, ignoreCase = true)
                        }
                        Surface(
                            onClick = { searchQuery = chip.query },
                            shape = RoundedCornerShape(50),
                            color = if (selected) CardTeal else SurfaceWhite,
                            border = BorderStroke(1.2.dp, if (selected) CardTeal else BorderStone),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = chip.displayLabel,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (selected) Color.White else InkPrimary
                                )
                            }
                        }
                    }
                }

                stores.forEach { resolved ->
                    val store = resolved.item
                    val hasPhone = store.phone.isNotBlank()
                    val hasMobile = hasPhone && LocationUtils.isMobileNumber(store.phone)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftCreamSurface,
                        border = BorderStroke(1.5.dp, if (store.isCustom) BpBlue else BorderStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = store.name,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = InkPrimary
                            )
                            val distPart = if (resolved.isLiveDistance) {
                                "📍 ${resolved.computedDistanceKm} km దూరం"
                            } else {
                                "${store.village} • ~${resolved.computedDistanceKm} km"
                            }
                            val timePart = when {
                                store.openTimeText.isNotBlank() -> store.openTimeText
                                store.open24Hours -> "24x7"
                                else -> "Day Only"
                            }
                            Text(
                                text = "$distPart • $timePart",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = InkSecondary
                            )
                            if (!hasPhone) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SugarRedTint
                                ) {
                                    Text(
                                        text = "నంబర్ లేదు / No number",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = SugarRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        HealthSafetyUtils.dialPhone(context, store.phone.ifBlank { "108" })
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("pharmacy_call_${store.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (hasPhone) CardTeal else SugarRed
                                    )
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (hasPhone) "కాల్" else "Call 108",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                if (hasMobile) {
                                    Button(
                                        onClick = {
                                            val medSummary = "• ${medicine.name} ${medicine.dose} (${medicine.tabletsLeft} left)"
                                            RefillOrderHistory.recordOrder(
                                                context = context,
                                                storeName = store.name,
                                                storePhone = store.phone,
                                                village = store.village,
                                                medicinesSummary = medSummary
                                            )
                                            val msg = LocationUtils.buildTeleOrderMessage(
                                                storeName = store.name,
                                                patientName = userName,
                                                areaName = detectedLocation?.areaName.orEmpty().ifBlank { store.village },
                                                medicinesSummary = medSummary
                                            )
                                            HealthSafetyUtils.sendWhatsAppAlert(context, store.phone, msg)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("pharmacy_whatsapp_${store.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                                    ) {
                                        Icon(Icons.Rounded.Send, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("WhatsApp", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            val launched = NetworkUtils.openDirectionsIfOnline(
                                                context,
                                                "${store.name}, ${store.address}"
                                            )
                                            if (!launched) {
                                                Toast.makeText(context, store.address, Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, CardTeal)
                                    ) {
                                        Icon(Icons.Rounded.Directions, contentDescription = "Directions", tint = CardTeal, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("దారి", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, color = CardTeal)
                                    }
                                }
                            }
                            if (hasMobile) {
                                OutlinedButton(
                                    onClick = {
                                        val launched = NetworkUtils.openDirectionsIfOnline(
                                            context,
                                            "${store.name}, ${store.address}"
                                        )
                                        if (!launched) {
                                            Toast.makeText(context, store.address, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.2.dp, CardTeal)
                                ) {
                                    Icon(Icons.Rounded.Directions, contentDescription = "Directions", tint = CardTeal, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("దారి / Directions", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CardTeal)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("మూసివేయి / Close", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
            }
        }
    )
}
