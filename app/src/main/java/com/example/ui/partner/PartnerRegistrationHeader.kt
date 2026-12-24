package com.example.ui.partner

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.PartnerType
import com.example.ui.sahayam.VelaCareLogo
import com.example.ui.sahayam.VelaCareWordmark
import com.example.utils.AppLanguage

private const val REG_SUPPORT_PHONE = "9441900505"
private const val REG_SUPPORT_EMAIL = "knrtechgroup@gmail.com"

/**
 * Locked VelaCare Partner Registration tokens:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, white #FFFFFF.
 */
object RegColors {
    val DarkGreen = Color(0xFF0B4D2E)
    val Cream = Color(0xFFFFFDF0)
    val Orange = Color(0xFFF97316)
    val White = Color(0xFFFFFFFF)
    val SoftGreen = DarkGreen.copy(alpha = 0.08f)
    val SoftGreenTint = DarkGreen.copy(alpha = 0.12f)
    val SoftOrange = Orange.copy(alpha = 0.14f)
    val SoftOrangeBorder = Orange.copy(alpha = 0.32f)
    val Border = DarkGreen.copy(alpha = 0.14f)
    val Muted = DarkGreen.copy(alpha = 0.72f)
    val Subtle = DarkGreen.copy(alpha = 0.45f)
}

@Composable
fun PartnerRegistrationTopBar(
    lang: AppLanguage,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(RegColors.Cream)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = RegColors.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, RegColors.Border),
            modifier = Modifier
                .size(48.dp)
                .testTag("partner_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = pt(lang, "Back", "వెనక్కి", "वापस", "பின்னால்", "ಹಿಂದಕ್ಕೆ", "Atrás"),
                    tint = RegColors.DarkGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VelaCareLogo(size = 36.dp, showBorder = true)
                VelaCareWordmark(fontSize = 22.sp, onDark = false)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = pt(
                    lang,
                    en = "SUGAR • BP • TABLETS",
                    te = "షుగర్ • బీపీ • మాత్రలు",
                    hi = "शुगर • बीपी • दवाइयाँ",
                    ta = "சர்க்கரை • ரத்த அழுத்தம் • மாத்திரைகள்",
                    kn = "ಶುಗರ್ • ಬಿಪಿ • ಮಾತ್ರೆಗಳು",
                    es = "AZÚCAR • PRESIÓN • PASTILLAS"
                ),
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegColors.Muted,
                    letterSpacing = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 1.1.sp else 0.2.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            onClick = onHelp,
            shape = CircleShape,
            color = RegColors.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, RegColors.Border),
            modifier = Modifier
                .size(48.dp)
                .testTag("partner_help_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = pt(lang, "Help", "సహాయం", "सहायता", "உதவி", "ಸಹಾಯ", "Ayuda"),
                    tint = RegColors.DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun PartnerRegistrationHeadingRow(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pt(
                    lang,
                    en = "Partner Registration",
                    te = "పార్ట్‌నర్ నమోదు",
                    hi = "पार्टनर पंजीकरण",
                    ta = "கூட்டாளர் பதிவு",
                    kn = "ಪಾಲುದಾರ ನೋಂದಣಿ",
                    es = "Registro de socio"
                ),
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RegColors.DarkGreen,
                    lineHeight = 29.sp
                )
            )
            Spacer(modifier = Modifier.height(3.dp))
            Canvas(
                modifier = Modifier
                    .width(74.dp)
                    .height(5.dp)
            ) {
                val p = Path().apply {
                    moveTo(0f, size.height * 0.7f)
                    quadraticTo(size.width * 0.5f, 0f, size.width, size.height * 0.55f)
                }
                drawPath(
                    path = p,
                    color = RegColors.Orange,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = pt(
                lang,
                en = "Complete details\nfor quick approval",
                te = "త్వరిత ఆమోదానికి\nవివరాలు పూర్తి చేయండి",
                hi = "जल्द स्वीकृति हेतु\nविवरण भरें",
                ta = "விரைவான ஒப்புதலுக்கு\nவிவரம் நிரப்பவும்",
                kn = "ತ್ವರಿತ ಅನುಮೋದನೆಗೆ\nವಿವರ ಭರ್ತಿ ಮಾಡಿ",
                es = "Completa los datos\npara aprobación rápida"
            ),
            style = partnerTextStyle(
                lang = lang,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = RegColors.Muted,
                lineHeight = 16.sp,
                textAlign = TextAlign.End
            ),
            maxLines = 2
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectedPartnerTypeCard(
    partnerType: PartnerType,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector
    val iconBg: Color
    val iconTint: Color
    val typeTitle: String
    val typeBadge: String
    val typeDesc: String

    when (partnerType) {
        PartnerType.DOCTOR -> {
            icon = Icons.Rounded.MedicalServices
            iconBg = RegColors.SoftGreen
            iconTint = RegColors.DarkGreen
            typeTitle = pt(lang, "Doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "Médico")
            typeBadge = pt(lang, "For Clinics & Practitioners", "క్లినిక్‌లు & వైద్యులకు", "क्लिनिक और चिकित्सकों हेतु", "கிளினிக் & மருத்துவர்களுக்கு", "ಕ್ಲಿನಿಕ್ & ವೈದ್ಯರಿಗೆ", "Para clínicas")
            typeDesc = pt(
                lang,
                "Connect with patients, share care plans & grow your practice.",
                "రోగులతో కనెక్ట్ అవ్వండి, కేర్ ప్లాన్‌లు అందించండి & మీ ప్రాక్టీస్ పెంచుకోండి.",
                "मरीजों से जुड़ें, देखभाल योजनाएं साझा करें और अपनी प्रैक्टिस बढ़ाएं।",
                "நோயாளிகளுடன் இணையுங்கள், சிகிச்சைத் திட்டங்களைப் பகிருங்கள்.",
                "ರೋಗಿಗಳೊಂದಿಗೆ ಸಂಪರ್ಕ ಸಾಧಿಸಿ, ಆರೈಕೆ ಯೋಜನೆ ಹಂಚಿಕೊಳ್ಳಿ.",
                "Conecta con pacientes y haz crecer tu consulta."
            )
        }
        PartnerType.MEDICAL_STORE -> {
            icon = Icons.Outlined.Storefront
            iconBg = RegColors.SoftOrange
            iconTint = RegColors.Orange
            typeTitle = pt(lang, "Medical Store", "మెడికల్ స్టోర్", "मेडिकल स्टोर", "மருந்தகம்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್", "Farmacia")
            typeBadge = pt(lang, "For Pharmacies & Retailers", "ఫార్మసీలు & రిటైలర్లకు", "फार्मेसी और विक्रेताओं हेतु", "மருந்தகங்கள் & கடைகளுக்கு", "ಫಾರ್ಮಸಿ & ಅಂಗಡಿಗಳಿಗೆ", "Para farmacias")
            typeDesc = pt(
                lang,
                "Get digital orders, manage refills & support daily medication adherence.",
                "డిజిటల్ ఆర్డర్లు పొందండి, రీఫిల్స్ నిర్వహించండి & మందుల సేవ అందించండి.",
                "डिजिटल ऑर्डर प्राप्त करें और दैनिक दवा वितरण का समर्थन करें।",
                "டிஜிட்டல் ஆர்டர்களைப் பெற்று மருந்து சேவையை விரிவாக்குங்கள்.",
                "ಡಿಜಿಟಲ್ ಆರ್ಡರ್‌ಗಳನ್ನು ಪಡೆದು ಔಷಧಿ ಸೇವೆ ನೀಡಿ.",
                "Recibe pedidos digitales y gestiona recargas."
            )
        }
        PartnerType.DIAGNOSTIC_CENTER -> {
            icon = Icons.Outlined.Science
            iconBg = RegColors.SoftGreen
            iconTint = RegColors.DarkGreen
            typeTitle = pt(lang, "Diagnostic Center", "డయాగ్నస్టిక్ సెంటర్", "डायग्नोस्टिक सेंटर", "பரிசோதனை மையம்", "ಲ್ಯಾಬ್ ಕೇಂದ್ರ", "Laboratorio")
            typeBadge = pt(lang, "For Labs & Test Centers", "ల్యాబ్‌లు & పరీక్ష కేంద్రాలకు", "लैब और जांच केंद्रों हेतु", "ஆய்வகங்கள் & மையங்களுக்கு", "ಲ್ಯಾಬ್ & ಪರೀಕ್ಷಾ ಕೇಂದ್ರಗಳಿಗೆ", "Para laboratorios")
            typeDesc = pt(
                lang,
                "Offer lab tests, health checkups & share reports digitally.",
                "ల్యాబ్ పరీక్షలు, ఆరోగ్య చెకప్‌లు అందించండి & రిపోర్టులు డిజిటల్‌గా పంపండి.",
                "लैब जांच, स्वास्थ्य चेकअप और डिजिटल रिपोर्ट सेवा दें।",
                "ஆய்வக சோதனைகள் மற்றும் டிஜிட்டல் அறிக்கைகளை வழங்குங்கள்.",
                "ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆಗಳು ಮತ್ತು ಡಿಜಿಟಲ್ ವರದಿಗಳನ್ನು ಒದಗಿಸಿ.",
                "Ofrece pruebas y reportes digitales."
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = RegColors.White,
        border = BorderStroke(1.dp, RegColors.Border),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = iconBg,
                border = BorderStroke(1.dp, RegColors.Border),
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = typeTitle,
                        tint = iconTint,
                        modifier = Modifier.size(31.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RegColors.SoftOrange
                ) {
                    Text(
                        text = pt(
                            lang,
                            en = "SELECTED PARTNER TYPE",
                            te = "ఎంచుకున్న పార్ట్‌నర్ రకం",
                            hi = "चयनित पार्टनर प्रकार",
                            ta = "தேர்ந்தெடுத்த வகை",
                            kn = "ಆಯ್ಕೆಮಾಡಿದ ಪಾಲುದಾರ ಪ್ರಕಾರ",
                            es = "TIPO DE SOCIO"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RegColors.Orange,
                            letterSpacing = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 0.5.sp else 0.sp,
                            lineHeight = 14.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = typeTitle,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RegColors.DarkGreen,
                            lineHeight = 23.sp
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = RegColors.SoftOrange,
                        border = BorderStroke(0.8.dp, RegColors.SoftOrangeBorder)
                    ) {
                        Text(
                            text = typeBadge,
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RegColors.DarkGreen,
                                lineHeight = 14.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = typeDesc,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = RegColors.Muted,
                        lineHeight = 17.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(RegColors.DarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = RegColors.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun PartnerRegistrationStepper(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Step 1: Completed / Current details
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(RegColors.DarkGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = RegColors.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Solid green connector 1 -> 2
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .padding(horizontal = 6.dp)
                    .background(RegColors.DarkGreen, RoundedCornerShape(999.dp))
            )

            // Step 2: Active orange circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(RegColors.Orange),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "2",
                    style = partnerTextStyle(AppLanguage.EN, 13.sp, FontWeight.ExtraBold, RegColors.White, lineHeight = 15.sp)
                )
            }

            // Dashed connector 2 -> 3
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .padding(horizontal = 6.dp)
            ) {
                drawLine(
                    color = RegColors.DarkGreen.copy(alpha = 0.25f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            // Step 3: Upcoming gray-outlined circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(RegColors.White)
                    .border(1.5.dp, RegColors.DarkGreen.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "3",
                    style = partnerTextStyle(AppLanguage.EN, 13.sp, FontWeight.Bold, RegColors.Subtle, lineHeight = 15.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = pt(lang, "Your Details", "మీ వివరాలు", "आपका विवरण", "உங்கள் விவரம்", "ನಿಮ್ಮ ವಿವರ", "Tus datos"),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, RegColors.DarkGreen, lineHeight = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = pt(lang, "Verification", "ధృవీకరణ", "सत्यापन", "சரிபார்ப்பு", "ಪರಿಶೀಲನೆ", "Verificación"),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, RegColors.DarkGreen, lineHeight = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = pt(lang, "Under review", "పరిశీలనలో", "समीक्षाधीन", "பரிசீலனையில்", "ಪರಿಶೀಲನೆ", "En revisión"),
                    style = partnerTextStyle(lang, 11.sp, FontWeight.Medium, RegColors.Muted, lineHeight = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = pt(lang, "Approval", "ఆమోదం", "स्वीकृति", "ஒப்புதல்", "ಅನುಮೋದನೆ", "Aprobación"),
                    style = partnerTextStyle(lang, 12.sp, FontWeight.SemiBold, RegColors.Subtle, lineHeight = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
                Text(
                    text = pt(lang, "Admin review", "అడ్మిన్ సమీక్ష", "एडमिन समीक्षा", "நிர்வாக ஆய்வு", "ಆಡ್ಮಿನ್ ವಿಮರ್ಶೆ", "Revisión admin"),
                    style = partnerTextStyle(lang, 11.sp, FontWeight.Medium, RegColors.Subtle, lineHeight = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun PartnerSectionHeaderRow(
    icon: ImageVector,
    title: String,
    lang: AppLanguage,
    badgeText: String? = null,
    showTrailingCheck: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = RegColors.SoftGreen,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RegColors.DarkGreen,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Text(
            text = title,
            style = partnerTextStyle(lang, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = RegColors.DarkGreen),
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = RegColors.SoftOrange
            ) {
                Text(
                    text = badgeText,
                    style = partnerTextStyle(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RegColors.Orange, lineHeight = 14.sp),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else if (showTrailingCheck) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = RegColors.DarkGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PartnerLicenseVerificationBanner(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = RegColors.SoftGreen,
        border = BorderStroke(1.dp, RegColors.DarkGreen.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = RegColors.DarkGreen,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = pt(
                    lang,
                    en = "Your license will be verified by our admin team before approval.",
                    te = "ఆమోదానికి ముందు మా అడ్మిన్ బృందం మీ లైసెన్స్‌ను ధృవీకరిస్తుంది.",
                    hi = "स्वीकृति से पहले हमारी एडमिन टीम आपके लाइसेंस की जांच करेगी।",
                    ta = "ஒப்புதலுக்கு முன் எங்கள் நிர்வாகக் குழு உங்கள் உரிமத்தைச் சரிபார்க்கும்.",
                    kn = "ಅನುಮೋದನೆಯ ಮೊದಲು ನಮ್ಮ ಆಡ್ಮಿನ್ ತಂಡ ನಿಮ್ಮ ಪರವಾನಗಿ ಪರಿಶೀಲಿಸುತ್ತದೆ.",
                    es = "Nuestro equipo verificará tu licencia antes de aprobarla."
                ),
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = RegColors.DarkGreen,
                    lineHeight = 16.sp
                )
            )
        }
    }
}

@Composable
fun PartnerRegistrationHelpDialog(
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RegColors.White,
        title = {
            Text(
                text = pt(
                    lang,
                    en = "VelaCare Partner Support",
                    te = "VelaCare పార్ట్‌నర్ సపోర్ట్",
                    hi = "VelaCare पार्टनर सहायता",
                    ta = "VelaCare கூட்டாளர் உதவி",
                    kn = "VelaCare ಪಾಲುದಾರ ಸಹಾಯ",
                    es = "Soporte para socios VelaCare"
                ),
                style = partnerTextStyle(lang, 17.5.sp, FontWeight.Bold, RegColors.DarkGreen, lineHeight = 24.sp)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = pt(
                        lang,
                        en = "Need help completing registration, verifying OTP, or uploading your license?",
                        te = "నమోదు పూర్తి చేయడానికి, OTP ధృవీకరణ లేదా లైసెన్స్ అప్‌లోడ్‌లో సహాయం కావాలా?",
                        hi = "पंजीकरण, OTP सत्यापन या लाइसेंस अपलोड में सहायता चाहिए?",
                        ta = "பதிவு, OTP சரிபார்ப்பு அல்லது உரிம பதிவேற்றத்தில் உதவி தேவையா?",
                        kn = "ನೋಂದಣಿ, OTP ಪರಿಶೀಲನೆ ಅಥವಾ ಪರವಾನಗಿ ಅಪ್‌ಲೋಡ್‌ನಲ್ಲಿ ಸಹಾಯ ಬೇಕೇ?",
                        es = "¿Necesitas ayuda con el registro, OTP o licencia?"
                    ),
                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.Medium, RegColors.DarkGreen, lineHeight = 20.sp)
                )
                Text(
                    text = "+91 $REG_SUPPORT_PHONE",
                    style = partnerTextStyle(AppLanguage.EN, 14.5.sp, FontWeight.Bold, RegColors.DarkGreen, lineHeight = 20.sp)
                )
                Text(
                    text = REG_SUPPORT_EMAIL,
                    style = partnerTextStyle(AppLanguage.EN, 14.sp, FontWeight.Bold, RegColors.Orange, lineHeight = 20.sp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$REG_SUPPORT_PHONE")))
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RegColors.DarkGreen, contentColor = RegColors.White)
            ) {
                Text(
                    text = pt(lang, "Call Support", "కాల్ చేయండి", "कॉल करें", "அழைக்கவும்", "ಕರೆ ಮಾಡಿ", "Llamar"),
                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, RegColors.White)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = pt(lang, "Close", "మూసివేయి", "बंद करें", "மூடு", "ಮುಚ್ಚಿ", "Cerrar"),
                    style = partnerTextStyle(lang, 13.5.sp, FontWeight.Bold, RegColors.DarkGreen)
                )
            }
        }
    )
}
