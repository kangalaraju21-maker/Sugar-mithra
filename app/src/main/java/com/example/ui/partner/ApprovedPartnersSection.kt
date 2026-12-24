package com.example.ui.partner

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.PartnerColors
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.formatPartnerAmount
import com.example.ui.theme.JakartaFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode

private fun dialPartner(context: android.content.Context, phone: String) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    if (clean.isNotBlank()) {
        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
    }
}

private fun whatsappPartner(context: android.content.Context, countryCode: String, phone: String, message: String) {
    val wa = CountryMode.fromCode(countryCode).normalizeWhatsAppNumber(phone)
    if (wa.isNotBlank()) {
        val url = "https://wa.me/$wa?text=${Uri.encode(message)}"
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}

@Composable
fun ApprovedDoctorPartnerCard(
    doctor: PartnerDoctor,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.5.dp, PartnerColors.DarkGreen),
        modifier = modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = doctor.ownerName,
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )
                    Text(
                        text = "${doctor.speciality} • ${doctor.qualification}",
                        fontFamily = partnerFont(lang),
                        fontSize = 12.5.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.78f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PartnerColors.Cream,
                    border = BorderStroke(1.dp, PartnerColors.DarkGreen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PartnerColors.DarkGreen, modifier = Modifier.size(13.dp))
                        Text(
                            text = pt(lang, "Verified", "ధృవీకరించబడింది"),
                            fontFamily = partnerFont(lang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = PartnerColors.DarkGreen
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PartnerColors.Cream,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = pt(lang, "Clinic Fee", "క్లినిక్ ఫీజు"),
                            fontFamily = partnerFont(lang),
                            fontSize = 11.sp,
                            color = PartnerColors.DarkGreen.copy(alpha = 0.7f)
                        )
                        Text(
                            text = formatPartnerAmount(doctor.country, doctor.clinicFee),
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = PartnerColors.Orange
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PartnerColors.Cream,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = pt(lang, "Video Fee", "వీడియో ఫీజు"),
                            fontFamily = partnerFont(lang),
                            fontSize = 11.sp,
                            color = PartnerColors.DarkGreen.copy(alpha = 0.7f)
                        )
                        Text(
                            text = formatPartnerAmount(doctor.country, doctor.videoFee),
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = PartnerColors.Orange
                        )
                    }
                }
            }

            Text(
                text = "${doctor.city} • ${doctor.openingTime} - ${doctor.closingTime} • ${doctor.availableDays}",
                fontFamily = JakartaFont,
                fontSize = 12.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.85f)
            )
            Text(
                text = pt(lang, "Slots: ${doctor.timeSlots}", "స్లాట్లు: ${doctor.timeSlots}") +
                    if (doctor.homeService) pt(lang, " • Home Visit Available", " • హోమ్ విజిట్ ఉంది") else "",
                fontFamily = partnerFont(lang),
                fontSize = 12.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.78f)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, doctor.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PartnerColors.DarkGreen, contentColor = PartnerColors.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call", "కాల్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context,
                            doctor.country,
                            doctor.mobile,
                            "Hello ${doctor.ownerName}, I found you on VelaCare and would like to book a consultation."
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, PartnerColors.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = PartnerColors.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Book / Chat", "బుక్ / చాట్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = PartnerColors.Orange)
                }
            }
        }
    }
}

@Composable
fun ApprovedMedicalStorePartnerCard(
    store: PartnerMedicalStore,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.5.dp, PartnerColors.DarkGreen),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = store.storeName,
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )
                    Text(
                        text = "${store.city} • ${store.address}",
                        fontFamily = JakartaFont,
                        fontSize = 12.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.78f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PartnerColors.Cream,
                    border = BorderStroke(1.dp, PartnerColors.DarkGreen)
                ) {
                    Text(
                        text = pt(lang, "Verified Store", "ధృవీకరించిన స్టోర్"),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = PartnerColors.DarkGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = pt(
                    lang,
                    "Delivery: ${formatPartnerAmount(store.country, store.deliveryCharge)} • Min Order: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                    "డెలివరీ ఛార్జ్: ${formatPartnerAmount(store.country, store.deliveryCharge)} • కనీస ఆర్డర్: ${formatPartnerAmount(store.country, store.minOrderAmount)}"
                ),
                fontFamily = partnerFont(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = PartnerColors.Orange
            )
            Text(
                text = "${store.openingTime} - ${store.closingTime}" +
                    (if (store.homeService) pt(lang, " • Home Delivery", " • హోమ్ డెలివరీ") else "") +
                    (if (store.acceptsPrescription) pt(lang, " • Rx Upload OK", " • ప్రిస్క్రిప్షన్ ఆర్డర్") else ""),
                fontFamily = partnerFont(lang),
                fontSize = 12.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.85f)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, store.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PartnerColors.DarkGreen, contentColor = PartnerColors.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call Store", "కాల్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context,
                            store.country,
                            store.mobile,
                            "Hello ${store.storeName}, I want to order medicines via VelaCare."
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, PartnerColors.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = PartnerColors.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Order on WA", "ఆర్డర్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PartnerColors.Orange)
                }
            }
        }
    }
}

@Composable
fun ApprovedDiagnosticPartnerCard(
    lab: PartnerDiagnosticCenter,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.5.dp, PartnerColors.DarkGreen),
        modifier = modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = lab.centerName,
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = PartnerColors.DarkGreen
                    )
                    Text(
                        text = "${lab.city} • ${lab.openingTime} - ${lab.closingTime}",
                        fontFamily = JakartaFont,
                        fontSize = 12.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.78f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PartnerColors.Cream,
                    border = BorderStroke(1.dp, PartnerColors.DarkGreen)
                ) {
                    Text(
                        text = pt(lang, "Verified Lab", "ధృవీకరించిన ల్యాబ్"),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = PartnerColors.DarkGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (lab.homeService) {
                Text(
                    text = pt(
                        lang,
                        "Home Sample Collection: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                        "హోమ్ శాంపిల్ కలెక్షన్ ఛార్జ్: ${formatPartnerAmount(lab.country, lab.collectionCharge)}"
                    ),
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = PartnerColors.Orange
                )
            }

            if (lab.tests.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PartnerColors.Cream,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        lab.tests.forEachIndexed { i, test ->
                            if (i > 0) HorizontalDivider(color = PartnerColors.DarkGreen.copy(alpha = 0.10f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = test.name,
                                    fontFamily = partnerFont(lang),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = PartnerColors.DarkGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatPartnerAmount(lab.country, test.price),
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = PartnerColors.Orange
                                )
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, lab.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PartnerColors.DarkGreen, contentColor = PartnerColors.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call Lab", "కాల్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context,
                            lab.country,
                            lab.mobile,
                            "Hello ${lab.centerName}, I want to book a lab test via VelaCare."
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, PartnerColors.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = PartnerColors.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Book on WA", "బుక్"), fontFamily = partnerFont(lang), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PartnerColors.Orange)
                }
            }
        }
    }
}
