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
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.firebase.PartnerMedicalStore
import com.example.firebase.formatPartnerAmount
import com.example.ui.sahayam.EmPalette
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
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                PartnerAvatarCircle(
                    name = doctor.ownerName,
                    photoUrl = doctor.profilePhotoUrl,
                    size = 50.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(doctor.ownerName, style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 22.sp))
                    Text("${doctor.speciality} • ${doctor.qualification}", style = partnerTextStyle(lang, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted, lineHeight = 18.sp))
                }
                Surface(shape = RoundedCornerShape(999.dp), color = EmPalette.Mint, border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f))) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(13.dp))
                        Text(pt(lang, "Verified", "ధృవీకరించబడింది", "सत्यापित", "சரிபார்க்கப்பட்டது", "ಪರಿಶೀಲಿತ", "Verificado"), style = partnerTextStyle(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 14.sp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = EmPalette.MintBg, border = BorderStroke(0.8.dp, EmPalette.Border), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(pt(lang, "Clinic Fee", "క్లినిక్ ఫీజు", "क्लिनिक शुल्क", "நேரடி கட்டணம்", "ಕ್ಲಿನಿಕ್ ಶುಲ್ಕ", "Clínica"), style = partnerTextStyle(lang, fontSize = 11.5.sp, color = EmPalette.Muted, lineHeight = 15.sp))
                        Text(formatPartnerAmount(doctor.country, doctor.clinicFee), style = partnerTextStyle(AppLanguage.EN, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange, lineHeight = 20.sp))
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = EmPalette.MintBg, border = BorderStroke(0.8.dp, EmPalette.Border), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(pt(lang, "Video Fee", "వీడియో ఫీజు", "वीडियो शुल्क", "வீடியோ கட்டணம்", "ವೀಡಿಯೊ ಶುಲ್ಕ", "Video"), style = partnerTextStyle(lang, fontSize = 11.5.sp, color = EmPalette.Muted, lineHeight = 15.sp))
                        Text(formatPartnerAmount(doctor.country, doctor.videoFee), style = partnerTextStyle(AppLanguage.EN, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange, lineHeight = 20.sp))
                    }
                }
            }

            Text("${doctor.city} • ${doctor.openingTime} - ${doctor.closingTime} • ${doctor.availableDays}", style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Ink, lineHeight = 18.sp))
            Text(
                text = "${pt(lang, "Slots", "స్లాట్లు", "स्लॉट", "நேரங்கள்", "ಸ್ಲಾಟ್‌ಗಳು", "Horarios")}: ${doctor.timeSlots}" +
                    if (doctor.homeService) " • ${pt(lang, "Home Visit Available", "హోమ్ విజిట్ ఉంది", "होम विज़िट उपलब्ध", "வீட்டு வருகை உண்டு", "ಮನೆ ಭೇಟಿ ಲಭ್ಯ", "Visita a domicilio")}" else "",
                style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted, lineHeight = 18.sp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, doctor.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context, doctor.country, doctor.mobile,
                            pt(
                                lang,
                                en = "Hello ${doctor.ownerName}, I found you on VelaCare and would like to book a consultation.",
                                te = "నమస్తే ${doctor.ownerName}, VelaCare ద్వారా సంప్రదింపు బుక్ చేసుకోవాలి అనుకుంటున్నాను.",
                                hi = "नमस्ते ${doctor.ownerName}, मैं VelaCare के माध्यम से परामर्श बुक करना चाहता हूँ।",
                                ta = "வணக்கம் ${doctor.ownerName}, VelaCare மூலம் ஆலோசனை முன்பதிவு செய்ய விரும்புகிறேன்.",
                                kn = "ನಮಸ್ಕಾರ ${doctor.ownerName}, VelaCare ಮೂಲಕ ಸಮಾಲೋಚನೆ ಬುಕ್ ಮಾಡಲು ಬಯಸುತ್ತೇನೆ.",
                                es = "Hola ${doctor.ownerName}, te encontré en VelaCare y quisiera reservar una consulta."
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EmPalette.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Book / Chat", "బుక్ / చాట్", "बुक / चैट", "முன்பதிவு", "ಬುಕ್ / ಚಾಟ್", "Reservar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange))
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
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                PartnerAvatarCircle(
                    name = store.storeName,
                    photoUrl = store.profilePhotoUrl,
                    size = 50.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(store.storeName, style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 22.sp))
                    Text("${store.city} • ${store.address}", style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted, lineHeight = 18.sp))
                }
                Surface(shape = RoundedCornerShape(999.dp), color = EmPalette.Mint, border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f))) {
                    Text(pt(lang, "Verified Store", "ధృవీకరించిన స్టోర్", "सत्यापित स्टोर", "சரிபார்க்கப்பட்டது", "ಪರಿಶೀಲಿತ ಸ್ಟೋರ್", "Verificada"), style = partnerTextStyle(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 14.sp), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }

            Text(
                text = "${pt(lang, "Delivery", "డెలివరీ", "डिलीवरी", "டெலிவரி", "ಡೆಲಿವರಿ", "Envío")}: ${formatPartnerAmount(store.country, store.deliveryCharge)} • ${pt(lang, "Min Order", "కనీస ఆర్డర్", "न्यूनतम ऑर्डर", "குறைந்தபட்சம்", "ಕನಿಷ್ಠ ಆರ್ಡರ್", "Mín.")}: ${formatPartnerAmount(store.country, store.minOrderAmount)}",
                style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange, lineHeight = 19.sp)
            )
            Text(
                text = "${store.openingTime} - ${store.closingTime}" +
                    (if (store.homeService) " • ${pt(lang, "Home Delivery", "హోమ్ డెలివరీ", "होम डिलीवरी", "வீட்டு டெலிவரி", "ಮನೆ ಡೆಲಿವರಿ", "Domicilio")}" else "") +
                    (if (store.acceptsPrescription) " • ${pt(lang, "Rx Upload OK", "ప్రిస్క్రిప్షన్ ఆర్డర్", "पर्चा अपलोड", "மருந்துச் சீட்டு", "ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್", "Receta OK")}" else ""),
                style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Ink, lineHeight = 18.sp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, store.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call Store", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context, store.country, store.mobile,
                            pt(
                                lang,
                                en = "Hello ${store.storeName}, I want to order medicines via VelaCare.",
                                te = "నమస్తే ${store.storeName}, VelaCare ద్వారా మందులు ఆర్డర్ చేయాలి.",
                                hi = "नमस्ते ${store.storeName}, मैं VelaCare से दवाइयाँ ऑर्डर करना चाहता हूँ।",
                                ta = "வணக்கம் ${store.storeName}, VelaCare மூலம் மருந்துகள் ஆர்டர் செய்ய விரும்புகிறேன்.",
                                kn = "ನಮಸ್ಕಾರ ${store.storeName}, VelaCare ಮೂಲಕ ಔಷಧಿಗಳನ್ನು ಆರ್ಡರ್ ಮಾಡಲು ಬಯಸುತ್ತೇನೆ.",
                                es = "Hola ${store.storeName}, quiero pedir medicamentos por VelaCare."
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EmPalette.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Order", "ఆర్డర్", "ऑर्डर", "ஆர்டர்", "ಆರ್ಡರ್", "Pedir"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange))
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
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                PartnerAvatarCircle(
                    name = lab.centerName,
                    photoUrl = lab.profilePhotoUrl,
                    size = 50.dp,
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White,
                    borderColor = EmPalette.Border
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(lab.centerName, style = partnerTextStyle(lang, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 22.sp))
                    Text("${lab.city} • ${lab.openingTime} - ${lab.closingTime}", style = partnerTextStyle(lang, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = EmPalette.Muted, lineHeight = 18.sp))
                }
                Surface(shape = RoundedCornerShape(999.dp), color = EmPalette.Mint, border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f))) {
                    Text(pt(lang, "Verified Lab", "ధృవీకరించిన ల్యాబ్", "सत्यापित लैब", "சரிபார்க்கப்பட்டது", "ಪರಿಶೀಲಿತ ಲ್ಯಾಬ್", "Verificado"), style = partnerTextStyle(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep, lineHeight = 14.sp), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }

            if (lab.homeService) {
                Text(
                    text = "${pt(lang, "Home Sample Collection", "హోమ్ శాంపిల్ కలెక్షన్", "होम सैंपल संग्रह", "வீட்டு மாதிரி சேகரிப்பு", "ಮನೆ ಸ್ಯಾಂಪಲ್ ಸಂಗ್ರಹ", "Toma a domicilio")}: ${formatPartnerAmount(lab.country, lab.collectionCharge)}",
                    style = partnerTextStyle(lang, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange, lineHeight = 18.sp)
                )
            }

            if (lab.tests.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(10.dp), color = EmPalette.MintBg, border = BorderStroke(0.8.dp, EmPalette.Border), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        lab.tests.forEachIndexed { i, test ->
                            if (i > 0) HorizontalDivider(color = EmPalette.Border)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(test.name, style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = EmPalette.Deep), modifier = Modifier.weight(1f))
                                Text(formatPartnerAmount(lab.country, test.price), style = partnerTextStyle(AppLanguage.EN, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange))
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dialPartner(context, lab.mobile) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep, contentColor = EmPalette.White),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Call Lab", "కాల్", "कॉल", "அழை", "ಕರೆ", "Llamar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White))
                }
                OutlinedButton(
                    onClick = {
                        whatsappPartner(
                            context, lab.country, lab.mobile,
                            pt(
                                lang,
                                en = "Hello ${lab.centerName}, I want to book a lab test via VelaCare.",
                                te = "నమస్తే ${lab.centerName}, VelaCare ద్వారా ల్యాబ్ పరీక్ష బుక్ చేయాలి.",
                                hi = "नमस्ते ${lab.centerName}, मैं VelaCare से लैब जांच बुक करना चाहता हूँ।",
                                ta = "வணக்கம் ${lab.centerName}, VelaCare மூலம் பரிசோதனை முன்பதிவு செய்ய விரும்புகிறேன்.",
                                kn = "ನಮಸ್ಕಾರ ${lab.centerName}, VelaCare ಮೂಲಕ ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆ ಬುಕ್ ಮಾಡಲು ಬಯಸುತ್ತೇನೆ.",
                                es = "Hola ${lab.centerName}, quiero reservar un análisis por VelaCare."
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EmPalette.Orange),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Message, contentDescription = null, tint = EmPalette.Orange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pt(lang, "Book", "బుక్", "बुक", "முன்பதிவு", "ಬುಕ್", "Reservar"), style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Orange))
                }
            }
        }
    }
}
