package com.example.ui.partner

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RefillOrderHistory
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerType
import com.example.firebase.formatPartnerAmount
import com.example.notifications.AppointmentReminderScheduler
import com.example.ui.sahayam.EmPalette
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun dialApprovedPartner(context: Context, phone: String) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    if (clean.isNotBlank()) {
        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
    }
}

internal fun whatsappApprovedPartner(
    context: Context,
    countryCode: String,
    phone: String,
    message: String
) {
    val wa = CountryMode.fromCode(countryCode).normalizeWhatsAppNumber(phone)
    if (wa.isNotBlank()) {
        val url = "https://wa.me/$wa?text=${Uri.encode(message)}"
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}

@Composable
fun NearbyPartnerTabsRow(
    selectedTab: NearbyPartnerTab,
    doctorCount: Int,
    storeCount: Int,
    labCount: Int,
    lang: AppLanguage,
    onSelectTab: (NearbyPartnerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(
            NearbyPartnerTab.DOCTORS,
            pt(lang, "Doctors", "డాక్టర్లు", "डॉक्टर", "மருத்துவர்கள்", "ವೈದ್ಯರು", "Médicos"),
            doctorCount
        ),
        Triple(
            NearbyPartnerTab.MEDICAL_STORES,
            pt(lang, "Medical Stores", "మెడికల్ స్టోర్స్", "मेडिकल स्टोर", "மருந்தகங்கள்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್", "Farmacias"),
            storeCount
        ),
        Triple(
            NearbyPartnerTab.DIAGNOSTIC_CENTERS,
            pt(lang, "Diagnostic Centers", "డయాగ్నోస్టిక్", "डायग्नोस्टिक्स", "ஆய்வகங்கள்", "ಡಯಾಗ್ನೋಸ್ಟಿಕ್", "Laboratorios"),
            labCount
        )
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (tab, label, count) ->
            val selected = selectedTab == tab
            Surface(
                onClick = { onSelectTab(tab) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) EmPalette.Deep else EmPalette.MintBg,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) EmPalette.Deep else EmPalette.Border
                ),
                shadowElevation = if (selected) 2.dp else 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("nearby_partner_tab_${tab.name.lowercase(Locale.US)}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = label,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) EmPalette.White else EmPalette.Deep,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$count",
                        style = partnerTextStyle(
                            lang = AppLanguage.EN,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) EmPalette.Orange else EmPalette.Muted,
                            lineHeight = 14.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerDistanceBadge(distanceKm: Double?, lang: AppLanguage) {
    if (distanceKm == null) return
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = EmPalette.MintBg,
        border = BorderStroke(1.dp, EmPalette.Border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = pt(lang, "Distance", "దూరం", "दूरी", "தூரம்", "ದೂರ", "Distancia"),
                tint = EmPalette.Orange,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = PartnerDistanceHelper.formatDistanceKm(distanceKm),
                style = partnerTextStyle(
                    AppLanguage.EN,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmPalette.Deep,
                    lineHeight = 14.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun NearbyDoctorPartnerCard(
    doctor: PartnerDoctor,
    distanceKm: Double?,
    lang: AppLanguage,
    onOpenProfile: () -> Unit,
    onBookAppointment: () -> Unit,
    onVideoConsultancy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenProfile,
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_doctor_card_${doctor.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                PartnerAvatarCircle(
                    name = doctor.ownerName,
                    photoUrl = doctor.profilePhotoUrl,
                    size = 56.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = doctor.ownerName,
                            style = partnerTextStyle(lang, 16.sp, FontWeight.Bold, EmPalette.Deep, 21.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        PartnerDistanceBadge(distanceKm = distanceKm, lang = lang)
                    }
                    Text(
                        text = listOf(doctor.speciality, doctor.qualification)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        style = partnerTextStyle(lang, 13.sp, FontWeight.SemiBold, EmPalette.Orange, 18.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (doctor.address.isNotBlank() || doctor.city.isNotBlank()) {
                        Text(
                            text = listOf(doctor.address, doctor.city)
                                .filter { it.isNotBlank() }
                                .distinct()
                                .joinToString(", "),
                            style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Muted, 16.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.MintBg,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(
                            text = pt(lang, "Clinic Fee", "క్లినిక్ ఫీజు", "क्लिनिक शुल्क", "நேரடி கட்டணம்", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ", "Tarifa clínica"),
                            style = partnerTextStyle(lang, 11.5.sp, FontWeight.Medium, EmPalette.Muted, 15.sp),
                            maxLines = 1
                        )
                        Text(
                            text = formatPartnerAmount(doctor.country, doctor.clinicFee),
                            style = partnerTextStyle(AppLanguage.EN, 15.sp, FontWeight.Bold, EmPalette.Deep, 20.sp),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.MintBg,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(
                            text = pt(lang, "Video Fee", "వీడియో ఫీజు", "वीडियो शुल्क", "வீடியோ கட்டணம்", "ವೀಡಿಯೊ ಶುಲ್ಕ", "Tarifa video"),
                            style = partnerTextStyle(lang, 11.5.sp, FontWeight.Medium, EmPalette.Muted, 15.sp),
                            maxLines = 1
                        )
                        Text(
                            text = formatPartnerAmount(doctor.country, doctor.videoFee),
                            style = partnerTextStyle(AppLanguage.EN, 15.sp, FontWeight.Bold, EmPalette.Orange, 20.sp),
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = EmPalette.Deep,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = listOf(
                        "${doctor.openingTime} - ${doctor.closingTime}".trim(' ', '-'),
                        doctor.availableDays
                    ).filter { it.isNotBlank() }.joinToString(" • "),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, EmPalette.Ink, 16.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBookAppointment,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Deep,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("doctor_book_appointment_${doctor.id}")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Book Appointment", "అపాయింట్‌మెంట్ బుక్", "अपॉइंटमेंट बुक करें", "முன்பதிவு செய்", "ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್ ಬುಕ್", "Reservar cita"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.White, 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = onVideoConsultancy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("doctor_video_consult_${doctor.id}")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Video Consultancy", "వీడియో కన్సల్టేషన్", "वीडियो परामर्श", "வீடியோ ஆலோசனை", "ವೀಡಿಯೊ ಸಮಾಲೋಚನೆ", "Videoconsulta"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.White, 15.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyMedicalStorePartnerCard(
    store: PartnerMedicalStore,
    distanceKm: Double?,
    lang: AppLanguage,
    onOpenProfile: () -> Unit,
    onOrderMedicines: () -> Unit,
    onCallStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenProfile,
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_store_card_${store.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                PartnerAvatarCircle(
                    name = store.storeName.ifBlank { store.ownerName },
                    photoUrl = store.profilePhotoUrl,
                    size = 56.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = store.storeName.ifBlank { store.ownerName },
                            style = partnerTextStyle(lang, 16.sp, FontWeight.Bold, EmPalette.Deep, 21.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        PartnerDistanceBadge(distanceKm = distanceKm, lang = lang)
                    }
                    Text(
                        text = store.city.ifBlank { store.address },
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Muted, 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${store.openingTime} - ${store.closingTime}",
                            style = partnerTextStyle(AppLanguage.EN, 12.sp, FontWeight.Medium, EmPalette.Ink, 16.sp),
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (store.homeService) EmPalette.MintBg else EmPalette.White,
                    border = BorderStroke(1.dp, if (store.homeService) EmPalette.Deep.copy(alpha = 0.35f) else EmPalette.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (store.homeService) Icons.Rounded.LocalShipping else Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = if (store.homeService) EmPalette.Deep else EmPalette.Muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (store.homeService) {
                                pt(lang, "Home Delivery", "హోమ్ డెలివరీ ఉంది", "होम डिलीवरी", "வீட்டு டெலிவரி", "ಮನೆ ಡೆಲಿವರಿ", "Entrega a domicilio")
                            } else {
                                pt(lang, "Store Pickup Only", "స్టోర్ పికప్ మాత్రమే", "केवल पिकअप", "கடையில் பெறுக", "ಸ್ಟೋರ್ ಪಿಕಪ್", "Solo retiro")
                            },
                            style = partnerTextStyle(lang, 11.5.sp, FontWeight.Bold, if (store.homeService) EmPalette.Deep else EmPalette.Muted, 15.sp),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = "${pt(lang, "Delivery", "డెలివరీ", "डिलीवरी", "டெலிவரி", "ಡೆಲಿವರಿ", "Envío")}: ${formatPartnerAmount(store.country, store.deliveryCharge)}",
                    style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Orange, 16.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOrderMedicines,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("store_order_medicines_${store.id}")
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Order Medicines", "మందులు ఆర్డర్", "दवाएँ ऑर्डर करें", "மருந்து ஆர்டர்", "ಔಷಧ ಆರ್ಡರ್", "Pedir medicinas"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.White, 15.sp),
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = onCallStore,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EmPalette.Deep),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("store_call_${store.id}")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Call Store", "స్టోర్‌కు కాల్", "स्टोर को कॉल", "கடைக்கு அழை", "ಸ್ಟೋರ್‌ಗೆ ಕರೆ", "Llamar"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Deep, 15.sp),
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyDiagnosticPartnerCard(
    lab: PartnerDiagnosticCenter,
    distanceKm: Double?,
    lang: AppLanguage,
    onOpenProfile: () -> Unit,
    onBookTest: () -> Unit,
    onCallCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenProfile,
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_lab_card_${lab.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                PartnerAvatarCircle(
                    name = lab.centerName.ifBlank { lab.ownerName },
                    photoUrl = lab.profilePhotoUrl,
                    size = 56.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = lab.centerName.ifBlank { lab.ownerName },
                            style = partnerTextStyle(lang, 16.sp, FontWeight.Bold, EmPalette.Deep, 21.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        PartnerDistanceBadge(distanceKm = distanceKm, lang = lang)
                    }
                    Text(
                        text = lab.city.ifBlank { lab.address },
                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Muted, 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${lab.openingTime} - ${lab.closingTime}",
                            style = partnerTextStyle(AppLanguage.EN, 12.sp, FontWeight.Medium, EmPalette.Ink, 16.sp),
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (lab.homeService) EmPalette.MintBg else EmPalette.White,
                    border = BorderStroke(1.dp, if (lab.homeService) EmPalette.Deep.copy(alpha = 0.35f) else EmPalette.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = if (lab.homeService) EmPalette.Deep else EmPalette.Muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (lab.homeService) {
                                pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "होम सैंपल संग्रह", "வீட்டு மாதிரி சேகரிப்பு", "ಮನೆ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ", "Toma a domicilio")
                            } else {
                                pt(lang, "Center Visit Only", "సెంటర్ విజిట్ మాత్రమే", "केवल सेंटर विज़िट", "மையத்தில் மட்டும்", "ಕೇಂದ್ರ ಭೇಟಿ ಮಾತ್ರ", "Solo en centro")
                            },
                            style = partnerTextStyle(lang, 11.5.sp, FontWeight.Bold, if (lab.homeService) EmPalette.Deep else EmPalette.Muted, 15.sp),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmPalette.MintBg,
                    border = BorderStroke(1.dp, EmPalette.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(13.dp))
                        Text(
                            text = "${lab.tests.size} ${pt(lang, "Tests", "టెస్టులు", "टेस्ट", "பரிசோதனை", "ಪರೀಕ್ಷೆ", "Pruebas")}",
                            style = partnerTextStyle(lang, 11.5.sp, FontWeight.Bold, EmPalette.Deep, 15.sp),
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBookTest,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lab_book_test_${lab.id}")
                ) {
                    Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Book Test", "టెస్ట్ బుక్", "टेस्ट बुक करें", "பரிசோதனை புக்", "ಪರೀಕ್ಷೆ ಬುಕ್", "Reservar"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.White, 15.sp),
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = onCallCenter,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EmPalette.Deep),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lab_call_${lab.id}")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = pt(lang, "Call Center", "సెంటర్‌కు కాల్", "सेंटर को कॉल", "மையத்திற்கு அழை", "ಕೇಂದ್ರಕ್ಕೆ ಕರೆ", "Llamar"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, EmPalette.Deep, 15.sp),
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun NearbyPartnerEmptyState(
    lang: AppLanguage,
    isLoading: Boolean = false,
    isSignedOut: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_partner_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = EmPalette.Deep,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = pt(
                        lang,
                        en = "Loading verified partners...",
                        te = "ధృవీకరించిన పార్ట్‌నర్లను లోడ్ చేస్తున్నాము...",
                        hi = "सत्यापित पार्टनर्स लोड हो रहे हैं...",
                        ta = "சரிபார்க்கப்பட்ட கூட்டாளர்களை ஏற்றுகிறது...",
                        kn = "ಪರಿಶೀಲಿತ ಪಾಲುದಾರರನ್ನು ಲೋಡ್ ಮಾಡುತ್ತಿದೆ...",
                        es = "Cargando aliados verificados..."
                    ),
                    style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, EmPalette.Deep, 20.sp, textAlign = TextAlign.Center)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(EmPalette.MintBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = EmPalette.Orange,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = if (isSignedOut) {
                        pt(
                            lang,
                            en = "Sign in to view verified partners in your area.",
                            te = "మీ ప్రాంతంలో ధృవీకరించిన పార్ట్‌నర్లను చూడటానికి సైన్ ఇన్ చేయండి.",
                            hi = "अपने क्षेत्र के सत्यापित पार्टनर्स देखने के लिए साइन इन करें।",
                            ta = "உங்கள் பகுதியில் சரிபார்க்கப்பட்ட கூட்டாளர்களைக் காண உள்நுழையவும்.",
                            kn = "ನಿಮ್ಮ ಪ್ರದೇಶದ ಪರಿಶೀಲಿತ ಪಾಲುದಾರರನ್ನು ನೋಡಲು ಸೈನ್ ಇನ್ ಮಾಡಿ.",
                            es = "Inicia sesión para ver aliados verificados en tu zona."
                        )
                    } else {
                        pt(
                            lang,
                            en = "No partners in your area yet. Coming soon.",
                            te = "మీ ప్రాంతంలో ఇంకా పార్ట్‌నర్స్ లేరు. త్వరలో వస్తారు.",
                            hi = "आपके क्षेत्र में अभी कोई पार्टनर नहीं है। जल्द ही आएँगे।",
                            ta = "உங்கள் பகுதியில் இன்னும் கூட்டாளர்கள் இல்லை. விரைவில் வருவார்கள்.",
                            kn = "ನಿಮ್ಮ ಪ್ರದೇಶದಲ್ಲಿ ಇನ್ನೂ ಪಾಲುದಾರರು ಇಲ್ಲ. ಶೀಘ್ರದಲ್ಲೇ ಬರುತ್ತಾರೆ.",
                            es = "Aún no hay aliados en tu zona. Próximamente."
                        )
                    },
                    style = partnerTextStyle(lang, 15.5.sp, FontWeight.Bold, EmPalette.Deep, 22.sp, textAlign = TextAlign.Center)
                )
            }
        }
    }
}

@Composable
fun MedicalStoreOrderDialog(
    store: PartnerMedicalStore,
    patientName: String,
    areaName: String,
    medicinesSummary: String,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = EmPalette.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 500.dp)
                .testTag("medical_store_order_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pt(lang, "Order Medicines", "మందులు ఆర్డర్", "दवाएँ ऑर्डर करें", "மருந்து ஆர்டர்", "ಔಷಧ ಆರ್ಡರ್", "Pedir medicinas"),
                            style = partnerTextStyle(lang, 18.sp, FontWeight.Bold, EmPalette.Deep, 24.sp)
                        )
                        Text(
                            text = store.storeName.ifBlank { store.ownerName },
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.SemiBold, EmPalette.Orange, 18.sp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EmPalette.Muted)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.MintBg,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = pt(lang, "Delivery Charge", "డెలివరీ ఛార్జ్", "डिलीवरी शुल्क", "டெலிவரி கட்டணம்", "ಡೆಲಿವರಿ ಶುಲ್ಕ", "Cargo de envío"),
                                style = partnerTextStyle(lang, 13.sp, FontWeight.Medium, EmPalette.Ink)
                            )
                            Text(
                                text = if (store.homeService) formatPartnerAmount(store.country, store.deliveryCharge)
                                else pt(lang, "Pickup Only", "పికప్ మాత్రమే", "केवल पिकअप", "பికప్", "ಪಿಕಪ್", "Solo retiro"),
                                style = partnerTextStyle(AppLanguage.EN, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = pt(lang, "Minimum Order", "కనీస ఆర్డర్", "न्यूनतम ऑर्डर", "குறைந்தபட்சம்", "ಕನಿಷ್ಠ ಆರ್ಡರ್", "Pedido mínimo"),
                                style = partnerTextStyle(lang, 13.sp, FontWeight.Medium, EmPalette.Ink)
                            )
                            Text(
                                text = formatPartnerAmount(store.country, store.minOrderAmount),
                                style = partnerTextStyle(AppLanguage.EN, 13.5.sp, FontWeight.Bold, EmPalette.Orange)
                            )
                        }
                        if (store.acceptsPrescription) {
                            Text(
                                text = pt(lang, "Prescription upload accepted on WhatsApp", "WhatsApp లో ప్రిస్క్రిప్షన్ పంపవచ్చు", "WhatsApp पर पर्चा भेज सकते हैं", "WhatsApp-இல் சீட்டு அனுப்பலாம்", "WhatsApp ನಲ್ಲಿ ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್ ಕಳುಹಿಸಿ", "Receta aceptada por WhatsApp"),
                                style = partnerTextStyle(lang, 12.sp, FontWeight.SemiBold, EmPalette.Deep, 16.sp)
                            )
                        }
                    }
                }

                if (medicinesSummary.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = pt(lang, "Medicines in Order", "ఆర్డర్‌లో ఉన్న మందులు", "ऑर्डर की दवाएँ", "ஆர்டர் மருந்துகள்", "ಆರ್ಡರ್ ಔಷಧಗಳು", "Medicinas"),
                                style = partnerTextStyle(lang, 12.5.sp, FontWeight.Bold, EmPalette.Deep)
                            )
                            Text(
                                text = medicinesSummary,
                                style = partnerTextStyle(lang, 13.sp, FontWeight.Medium, EmPalette.Ink, 18.sp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        isSubmitting = true
                        val today = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
                        val timeNow = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                        RefillOrderHistory.recordOrder(
                            context = context,
                            storeName = store.storeName.ifBlank { store.ownerName },
                            storePhone = store.mobile,
                            village = store.city,
                            medicinesSummary = medicinesSummary
                        )
                        scope.launch {
                            val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
                            if (!uid.isNullOrBlank()) {
                                PartnerRepository(context).createBooking(
                                    userName = patientName,
                                    partnerId = store.id,
                                    partnerName = store.storeName.ifBlank { store.ownerName },
                                    partnerType = PartnerType.MEDICAL_STORE,
                                    countryCode = store.country,
                                    dateLabel = today,
                                    timeLabel = timeNow,
                                    totalAmount = if (store.homeService) store.deliveryCharge else 0.0
                                )
                            }
                            isSubmitting = false
                            val msg = buildString {
                                append("Hello ${store.storeName.ifBlank { store.ownerName }}, I want to order medicines via VelaCare.")
                                if (patientName.isNotBlank()) append("\nName: $patientName")
                                if (areaName.isNotBlank()) append("\nArea: $areaName")
                                if (medicinesSummary.isNotBlank()) append("\n\nMedicines:\n$medicinesSummary")
                                if (store.homeService) {
                                    append("\n\nDelivery requested (charge: ${formatPartnerAmount(store.country, store.deliveryCharge)}).")
                                }
                            }
                            whatsappApprovedPartner(context, store.country, store.mobile, msg)
                            Toast.makeText(
                                context,
                                pt(lang, "Order sent to store", "ఆర్డర్ స్టోర్‌కు పంపబడింది", "ऑर्डर स्टोर को भेजा गया", "ஆர்டர் கடைக்கு அனுப்பப்பட்டது", "ಆರ್ಡರ್ ಸ್ಟೋರ್‌ಗೆ ಕಳುಹಿಸಲಾಗಿದೆ", "Pedido enviado"),
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("confirm_store_order_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = EmPalette.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Rounded.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = pt(lang, "Send Order on WhatsApp", "WhatsApp లో ఆర్డర్ పంపండి", "WhatsApp पर ऑर्डर भेजें", "WhatsApp-இல் ஆர்டர் அனுப்பு", "WhatsApp ನಲ್ಲಿ ಆರ್ಡರ್ ಕಳುಹಿಸಿ", "Enviar pedido por WhatsApp"),
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, EmPalette.White)
                    )
                }
            }
        }
    }
}

@Composable
fun DiagnosticTestBookingDialog(
    lab: PartnerDiagnosticCenter,
    patientName: String,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectedIndices = remember(lab.id) {
        mutableStateListOf<Int>().apply {
            if (lab.tests.isNotEmpty()) add(0)
        }
    }
    var homeCollection by remember(lab.id) { mutableStateOf(lab.homeService) }
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedHour by remember { mutableIntStateOf(8) }
    var selectedMinute by remember { mutableIntStateOf(30) }
    var selectedTimeLabel by remember { mutableStateOf("08:30 AM") }
    var isBooking by remember { mutableStateOf(false) }
    var bookingConfirmed by remember { mutableStateOf(false) }

    val dateLabel = remember(selectedDateMillis) {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(selectedDateMillis))
    }
    val testsSubtotal = selectedIndices.sumOf { idx -> lab.tests.getOrNull(idx)?.price ?: 0.0 }
    val collectionFee = if (homeCollection && lab.homeService) lab.collectionCharge else 0.0
    val totalAmount = testsSubtotal + collectionFee

    Dialog(
        onDismissRequest = { if (!isBooking) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = EmPalette.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("diagnostic_booking_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pt(lang, "Book Lab Test", "ల్యాబ్ టెస్ట్ బుకింగ్", "लैब टेस्ट बुकिंग", "பரிசோதனை முன்பதிவு", "ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆ ಬುಕಿಂಗ್", "Reservar prueba"),
                            style = partnerTextStyle(lang, 18.sp, FontWeight.Bold, EmPalette.Deep, 24.sp)
                        )
                        Text(
                            text = lab.centerName.ifBlank { lab.ownerName },
                            style = partnerTextStyle(lang, 13.5.sp, FontWeight.SemiBold, EmPalette.Orange, 18.sp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EmPalette.Muted)
                    }
                }

                if (bookingConfirmed) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(40.dp))
                            Text(
                                text = pt(lang, "Test Booking Saved", "టెస్ట్ బుకింగ్ నమోదైంది", "टेस्ट बुकिंग सहेजी गई", "முன்பதிவு சேமிக்கப்பட்டது", "ಪರೀಕ್ಷೆ ಬುಕಿಂಗ್ ಉಳಿಸಲಾಗಿದೆ", "Reserva guardada"),
                                style = partnerTextStyle(lang, 16.sp, FontWeight.Bold, EmPalette.Deep)
                            )
                            Text(
                                text = "$dateLabel • $selectedTimeLabel • ${formatPartnerAmount(lab.country, totalAmount)}",
                                style = partnerTextStyle(AppLanguage.EN, 13.5.sp, FontWeight.SemiBold, EmPalette.Orange)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { dialApprovedPartner(context, lab.mobile) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(pt(lang, "Call Center", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.White))
                                }
                                OutlinedButton(
                                    onClick = onDismiss,
                                    border = BorderStroke(1.5.dp, EmPalette.Deep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(pt(lang, "Done", "పూర్తయింది", "पूर्ण", "முடிந்தது", "ಮುಗಿಯಿತು", "Listo"), style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep))
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = pt(lang, "Select Tests", "టెస్టులు ఎంచుకోండి", "टेस्ट चुनें", "பரிசோதனைகள்", "ಪರೀಕ್ಷೆಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ", "Selecciona pruebas"),
                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                    )
                    lab.tests.forEachIndexed { idx, test ->
                        val checked = idx in selectedIndices
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checked) EmPalette.MintBg else EmPalette.White,
                            border = BorderStroke(1.dp, if (checked) EmPalette.Deep else EmPalette.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    if (checked) selectedIndices.remove(idx) else selectedIndices.add(idx)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            if (it && idx !in selectedIndices) selectedIndices.add(idx)
                                            else if (!it) selectedIndices.remove(idx)
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = EmPalette.Deep)
                                    )
                                    Text(
                                        text = test.name,
                                        style = partnerTextStyle(lang, 13.5.sp, FontWeight.SemiBold, EmPalette.Deep, 18.sp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = formatPartnerAmount(lab.country, test.price),
                                    style = partnerTextStyle(AppLanguage.EN, 14.sp, FontWeight.Bold, EmPalette.Orange)
                                )
                            }
                        }
                    }

                    if (lab.homeService) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmPalette.MintBg,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "होम सैंपल संग्रह", "வீட்டு மாதிரி சேகரிப்பு", "ಮನೆ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ", "Toma a domicilio"),
                                        style = partnerTextStyle(lang, 13.sp, FontWeight.Bold, EmPalette.Deep)
                                    )
                                    Text(
                                        text = formatPartnerAmount(lab.country, lab.collectionCharge),
                                        style = partnerTextStyle(AppLanguage.EN, 12.5.sp, FontWeight.Bold, EmPalette.Orange)
                                    )
                                }
                                Switch(
                                    checked = homeCollection,
                                    onCheckedChange = { homeCollection = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = EmPalette.White,
                                        checkedTrackColor = EmPalette.Deep
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        selectedDateMillis = Calendar.getInstance().apply {
                                            set(y, m, d, selectedHour, selectedMinute, 0)
                                        }.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).apply {
                                    datePicker.minDate = System.currentTimeMillis() - 1000L
                                }.show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(dateLabel, style = partnerTextStyle(AppLanguage.EN, 12.sp, FontWeight.Bold, EmPalette.Deep))
                        }
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        selectedHour = h
                                        selectedMinute = min
                                        selectedTimeLabel = AppointmentReminderScheduler.formatTime12Hour(h, min)
                                    },
                                    selectedHour,
                                    selectedMinute,
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(selectedTimeLabel, style = partnerTextStyle(AppLanguage.EN, 12.sp, FontWeight.Bold, EmPalette.Deep))
                        }
                    }

                    // Booking Summary with exact partner fees
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().testTag("lab_booking_summary_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = pt(lang, "Booking Summary", "బుకింగ్ వివరాలు", "बुकिंग सारांश", "முன்பதிவு சுருக்கம்", "ಬುಕಿಂಗ್ ಸಾರಾಂಶ", "Resumen"),
                                style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, EmPalette.Deep)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${pt(lang, "Tests", "టెస్టులు", "टेस्ट", "பரிசோதனை", "ಪರೀಕ್ಷೆ", "Pruebas")} (${selectedIndices.size})",
                                    style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Ink)
                                )
                                Text(
                                    text = formatPartnerAmount(lab.country, testsSubtotal),
                                    style = partnerTextStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, EmPalette.Ink)
                                )
                            }
                            if (homeCollection && lab.homeService) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "होम सैंपल संग्रह", "வீட்டு சேகரிப்பு", "ಮನೆ ಸಂಗ್ರಹ", "Toma a domicilio"),
                                        style = partnerTextStyle(lang, 12.5.sp, FontWeight.Medium, EmPalette.Ink)
                                    )
                                    Text(
                                        text = formatPartnerAmount(lab.country, collectionFee),
                                        style = partnerTextStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, EmPalette.Ink)
                                    )
                                }
                            }
                            HorizontalDivider(color = EmPalette.Border)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = pt(lang, "Total Payable", "మొత్తం చెల్లింపు", "कुल देय", "மொத்த தொகை", "ಒಟ್ಟು ಮೊತ್ತ", "Total"),
                                    style = partnerTextStyle(lang, 14.5.sp, FontWeight.Bold, EmPalette.Deep)
                                )
                                Text(
                                    text = formatPartnerAmount(lab.country, totalAmount),
                                    style = partnerTextStyle(AppLanguage.EN, 16.sp, FontWeight.Bold, EmPalette.Orange)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedIndices.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    pt(lang, "Select at least 1 test", "కనీసం 1 టెస్ట్ ఎంచుకోండి", "कम से कम 1 टेस्ट चुनें", "குறைந்தது 1 தேர்வு செய்க", "ಕನಿಷ್ಠ 1 ಪರೀಕ್ಷೆ ಆಯ್ಕೆಮಾಡಿ", "Selecciona al menos 1 prueba"),
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            isBooking = true
                            scope.launch {
                                val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
                                if (!uid.isNullOrBlank()) {
                                    PartnerRepository(context).createBooking(
                                        userName = patientName,
                                        partnerId = lab.id,
                                        partnerName = lab.centerName.ifBlank { lab.ownerName },
                                        partnerType = PartnerType.DIAGNOSTIC_CENTER,
                                        countryCode = lab.country,
                                        dateLabel = dateLabel,
                                        timeLabel = selectedTimeLabel,
                                        totalAmount = totalAmount
                                    )
                                }
                                isBooking = false
                                bookingConfirmed = true
                            }
                        },
                        enabled = !isBooking,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmPalette.Orange,
                            contentColor = EmPalette.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("confirm_lab_booking_button")
                    ) {
                        if (isBooking) {
                            CircularProgressIndicator(color = EmPalette.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = "${pt(lang, "Confirm Booking", "బుకింగ్ నిర్ధారించండి", "बुकिंग पक्की करें", "முன்பதிவு உறுதி", "ಬುಕಿಂಗ್ ದೃಢೀಕರಿಸಿ", "Confirmar")} • ${formatPartnerAmount(lab.country, totalAmount)}",
                            style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, EmPalette.White)
                        )
                    }
                }
            }
        }
    }
}
