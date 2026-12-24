package com.example.ui.partner

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.firebase.PartnerType
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.VelaCareLogo
import com.example.ui.sahayam.VelaCareWordmark
import com.example.utils.AppLanguage

private const val SUPPORT_PHONE = "9441900505"
private const val SUPPORT_EMAIL = "knrtechgroup@gmail.com"

/**
 * Partner Join landing page aligned 1:1 with VelaCare's locked app-wide theme (EmPalette),
 * crystal-clear typography (SahayamTypography style), and pure 6-language copy (EN, TE, HI, TA, KN, ES).
 */
@Composable
fun PartnerJoinLandingContent(
    lang: AppLanguage,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    totalMyListings: Int,
    onBack: () -> Unit,
    onSelectPartnerType: (PartnerType) -> Unit,
    onOpenDashboardOrLogin: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
    ) {
        // 1. Clean Top Bar: Back | VelaCare Logo + Name + Localized Subtitle | Help (?)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = EmPalette.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("partner_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = pt(lang, "Back", "వెనక్కి", "वापस", "பின்னால்", "ಹಿಂದಕ್ಕೆ", "Atrás"),
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VelaCareLogo(size = 38.dp, showBorder = true)
                    VelaCareWordmark(fontSize = 23.sp, onDark = false)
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
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Muted,
                        letterSpacing = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 1.2.sp else 0.2.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = { showHelpDialog = true },
                shape = CircleShape,
                color = EmPalette.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("partner_help_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = pt(lang, "Help", "సహాయం", "सहायता", "உதவி", "ಸಹಾಯ", "Ayuda"),
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Optional Admin Panel strip strictly for verified admin email
            if (isAdmin) {
                Surface(
                    onClick = onOpenAdminPanel,
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.Orange,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(22.dp)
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
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmPalette.White,
                                    lineHeight = 19.sp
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

            // 2. Big Dark Green Hero Banner Card (24dp corners)
            PartnerHeroBannerCard(lang = lang)

            // 3. Heading Row: "Choose your partner type"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = pt(
                            lang,
                            en = "Choose your partner type",
                            te = "మీ పార్ట్‌నర్ రకాన్ని ఎంచుకోండి",
                            hi = "अपना पार्टनर प्रकार चुनें",
                            ta = "உங்கள் கூட்டாளர் வகையைத் தேர்ந்தெடுக்கவும்",
                            kn = "ನಿಮ್ಮ ಪಾಲುದಾರರ ಪ್ರಕಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ",
                            es = "Elige tu tipo de socio"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmPalette.Deep,
                            lineHeight = 26.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(EmPalette.Orange)
                    )
                }
                Text(
                    text = pt(
                        lang,
                        en = "Select one to\nget started",
                        te = "ప్రారంభించడానికి\nఒకటి ఎంచుకోండి",
                        hi = "शुरू करने के लिए\nएक चुनें",
                        ta = "தொடங்க\nஒன்றைத் தேரவும்",
                        kn = "ಪ್ರಾರಂಭಿಸಲು\nಒಂದನ್ನು ಆರಿಸಿ",
                        es = "Selecciona uno\npara empezar"
                    ),
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmPalette.Muted,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.End
                    )
                )
            }

            // 4. Three Crisp White Partner Type Cards (EmPalette + BorderStone)
            PartnerPremiumTypeCard(
                icon = Icons.Rounded.MedicalServices,
                iconContainerColor = EmPalette.Mint,
                iconTint = EmPalette.Deep,
                title = pt(lang, "Doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "Médico"),
                badge = pt(
                    lang,
                    en = "For Clinics & Practitioners",
                    te = "క్లినిక్‌లు & ప్రాక్టీషనర్ల కోసం",
                    hi = "क्लिनिक और चिकित्सकों के लिए",
                    ta = "மருத்துவமனைகள் மற்றும் மருத்துவர்களுக்கு",
                    kn = "ಕ್ಲಿನಿಕ್ ಮತ್ತು ವೈದ್ಯರಿಗಾಗಿ",
                    es = "Para clínicas y médicos"
                ),
                description = pt(
                    lang,
                    en = "Connect with patients, share care plans & grow your practice.",
                    te = "రోగులతో కనెక్ట్ అవ్వండి, కేర్ ప్లాన్లు పంచుకోండి మరియు మీ ప్రాక్టీస్ పెంచుకోండి.",
                    hi = "मरीजों से जुड़ें, देखभाल योजना साझा करें और अपनी प्रैक्टिस बढ़ाएं।",
                    ta = "நோயாளிகளுடன் இணைந்து, பராமரிப்புத் திட்டங்களைப் பகிர்ந்து உங்கள் சேவையை வளர்த்துக் கொள்ளுங்கள்.",
                    kn = "ರೋಗಿಗಳೊಂದಿಗೆ ಸಂಪರ್ಕ ಸಾಧಿಸಿ, ಆರೈಕೆ ಯೋಜನೆಗಳನ್ನು ಹಂಚಿಕೊಳ್ಳಿ ಮತ್ತು ನಿಮ್ಮ ಸೇವೆಯನ್ನು ಬೆಳೆಸಿ.",
                    es = "Conecta con pacientes, comparte planes de cuidado y haz crecer tu consulta."
                ),
                ticks = listOf(
                    pt(lang, "Patient Connect", "పేషెంట్ కనెక్ట్", "मरीज संपर्क", "நோயாளி இணைப்பு", "ರೋಗಿಗಳ ಸಂಪರ್ಕ", "Conexión paciente"),
                    pt(lang, "Digital Prescriptions", "డిజిటల్ ప్రిస్క్రిప్షన్లు", "डिजिटल पर्चे", "டிஜிட்டல் மருந்துச் சீட்டு", "ಡಿಜಿಟಲ್ ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್", "Recetas digitales"),
                    pt(lang, "Care Insights", "కేర్ ఇన్‌సైట్స్", "स्वास्थ्य जानकारी", "பராமரிப்புத் தகவல்", "ಆರೈಕೆ ಮಾಹಿತಿ", "Información médica")
                ),
                lang = lang,
                testTag = "partner_choice_doctor",
                joinButtonTag = "partner_join_doctor_button",
                onClick = { onSelectPartnerType(PartnerType.DOCTOR) }
            )

            PartnerPremiumTypeCard(
                icon = Icons.Outlined.Storefront,
                iconContainerColor = EmPalette.CardPeach,
                iconTint = EmPalette.Orange,
                title = pt(lang, "Medical Store", "మెడికల్ స్టోర్", "मेडिकल स्टोर", "மருந்தகம்", "ಮೆಡಿಕಲ್ ಸ್ಟೋರ್", "Farmacia"),
                badge = pt(
                    lang,
                    en = "For Pharmacies & Retailers",
                    te = "ఫార్మసీలు & రిటైలర్ల కోసం",
                    hi = "फार्मेसी और विक्रेताओं के लिए",
                    ta = "மருந்தகங்கள் மற்றும் விற்பனையாளர்களுக்கு",
                    kn = "ಫಾರ್ಮಸಿ ಮತ್ತು ವ್ಯಾಪಾರಿಗಳಿಗಾಗಿ",
                    es = "Para farmacias y tiendas"
                ),
                description = pt(
                    lang,
                    en = "Get digital orders, manage refills & support daily medication adherence.",
                    te = "డిజిటల్ ఆర్డర్లు పొందండి, రిఫిల్స్ నిర్వహించండి మరియు మందుల సమయానికి సహాయపడండి.",
                    hi = "डिजिटल ऑर्डर प्राप्त करें, रिफिल संभालें और नियमित दवा में सहायता करें।",
                    ta = "டிஜிட்டல் ஆர்டர்களைப் பெற்று, மறுநிரப்பல்களை நிர்வகித்து தினசரி மருந்துகளுக்கு உதவுங்கள்.",
                    kn = "ಡಿಜಿಟಲ್ ಆರ್ಡರ್ ಪಡೆಯಿರಿ, ರಿಫಿಲ್ ನಿರ್ವಹಿಸಿ ಮತ್ತು ದೈನಂದಿನ ಔಷಧಿ ಸೇವನೆಗೆ ಸಹಾಯ ಮಾಡಿ.",
                    es = "Recibe pedidos digitales, gestiona recargas y apoya la toma diaria de medicación."
                ),
                ticks = listOf(
                    pt(lang, "Order Management", "ఆర్డర్ మేనేజ్‌మెంట్", "ऑर्डर प्रबंधन", "ஆர்டர் மேலாண்மை", "ಆರ್ಡರ್ ನಿರ್ವಹಣೆ", "Gestión de pedidos"),
                    pt(lang, "Refill Reminders", "రిఫిల్ రిమైండర్లు", "रिफिल रिमाइंडर", "மறுநிரப்பல் நினைவூட்டல்", "ರಿಫಿಲ್ ಜ್ಞಾಪನೆಗಳು", "Recordatorios"),
                    pt(lang, "Wider Reach", "ఎక్కువ మందికి చేరువ", "अधिक ग्राहकों तक पहुँच", "விரிவான அணுகல்", "ಹೆಚ್ಚು ಗ್ರಾಹಕರ ತಲುಪುವಿಕೆ", "Mayor alcance")
                ),
                lang = lang,
                testTag = "partner_choice_medical_store",
                joinButtonTag = "partner_join_store_button",
                onClick = { onSelectPartnerType(PartnerType.MEDICAL_STORE) }
            )

            PartnerPremiumTypeCard(
                icon = Icons.Outlined.Science,
                iconContainerColor = EmPalette.Mint,
                iconTint = EmPalette.Deep,
                title = pt(lang, "Diagnostic Center", "డయాగ్నస్టిక్ సెంటర్", "डायग्नोस्टिक सेंटर", "பரிசோதனை மையம்", "ಲ್ಯಾಬ್ ಕೇಂದ್ರ", "Centro diagnóstico"),
                badge = pt(
                    lang,
                    en = "For Labs & Test Centers",
                    te = "ల్యాబ్‌లు & టెస్ట్ సెంటర్ల కోసం",
                    hi = "लैब और जांच केंद्रों के लिए",
                    ta = "ஆய்வகங்கள் மற்றும் பரிசோதனை மையங்களுக்கு",
                    kn = "ಲ್ಯಾಬ್ ಮತ್ತು ಪರೀಕ್ಷಾ ಕೇಂದ್ರಗಳಿಗಾಗಿ",
                    es = "Para laboratorios"
                ),
                description = pt(
                    lang,
                    en = "Offer lab tests, health checkups & share reports digitally.",
                    te = "ల్యాబ్ పరీక్షలు, హెల్త్ చెకప్‌లు అందించి రిపోర్టులను డిజిటల్‌గా పంచుకోండి.",
                    hi = "लैब जांच, स्वास्थ्य परीक्षण प्रदान करें और डिजिटल रिपोर्ट साझा करें।",
                    ta = "ஆய்வகப் பரிசோதனைகள், உடல்நலச் சோதனைகள் வழங்கி டிஜிட்டல் அறிக்கைகளைப் பகிருங்கள்.",
                    kn = "ಲ್ಯಾಬ್ ಪರೀಕ್ಷೆಗಳು, ಆರೋಗ್ಯ ತಪಾಸಣೆ ನೀಡಿ ಮತ್ತು ಡಿಜಿಟಲ್ ವರದಿಗಳನ್ನು ಹಂಚಿಕೊಳ್ಳಿ.",
                    es = "Ofrece análisis clínicos, chequeos y entrega resultados digitales."
                ),
                ticks = listOf(
                    pt(lang, "Test Booking", "టెస్ట్ బుకింగ్", "जांच बुकिंग", "பரிசோதனை முன்பதிவு", "ಪರೀಕ್ಷಾ ಬುಕಿಂಗ್", "Reserva de pruebas"),
                    pt(lang, "Digital Reports", "డిజిటల్ రిపోర్టులు", "डिजिटल रिपोर्ट", "டிஜிட்டல் அறிக்கைகள்", "ಡಿಜಿಟಲ್ ವರದಿಗಳು", "Informes digitales"),
                    pt(lang, "Health Packages", "హెల్త్ ప్యాకేజీలు", "स्वास्थ्य पैकेज", "ஆரோக்கியத் தொகுப்புகள்", "ಆರೋಗ್ಯ ಪ್ಯಾಕೇಜುಗಳು", "Paquetes de salud")
                ),
                lang = lang,
                testTag = "partner_choice_diagnostic_center",
                joinButtonTag = "partner_join_lab_button",
                onClick = { onSelectPartnerType(PartnerType.DIAGNOSTIC_CENTER) }
            )

            // 6. Light Green (EmPalette.Mint) 4-Point Trust Strip
            PartnerTrustStrip(lang = lang)

            // 7. Bottom White Card: Already a partner? Login
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmPalette.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmPalette.CardPeach,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = EmPalette.Orange,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = pt(
                                lang,
                                en = "Already a partner?",
                                te = "ఇప్పటికే పార్ట్‌నర్‌గా ఉన్నారా?",
                                hi = "क्या आप पहले से पार्टनर हैं?",
                                ta = "ஏற்கனவே கூட்டாளரா?",
                                kn = "ಈಗಾಗಲೇ ಪಾಲುದಾರರಾಗಿದ್ದೀರಾ?",
                                es = "¿Ya eres socio?"
                            ),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmPalette.Deep,
                                lineHeight = 20.sp
                            )
                        )
                        Text(
                            text = if (isSignedIn && totalMyListings > 0) {
                                pt(
                                    lang,
                                    en = "Manage your $totalMyListings partner listing(s)",
                                    te = "మీ $totalMyListings పార్ట్‌నర్ నమోదులను నిర్వహించండి",
                                    hi = "अपनी $totalMyListings पार्टनर लिस्टिंग प्रबंधित करें",
                                    ta = "உங்கள் $totalMyListings கூட்டாளர் பதிவுகளை நிர்வகிக்கவும்",
                                    kn = "ನಿಮ್ಮ $totalMyListings ಪಾಲುದಾರ ಪಟ್ಟಿಗಳನ್ನು ನಿರ್ವಹಿಸಿ",
                                    es = "Gestiona tus $totalMyListings registros"
                                )
                            } else {
                                pt(
                                    lang,
                                    en = "Log in to your partner dashboard",
                                    te = "మీ పార్ట్‌నర్ డాష్‌బోర్డ్‌లోకి లాగిన్ అవ్వండి",
                                    hi = "अपने पार्टनर डैशबोर्ड में लॉग इन करें",
                                    ta = "உங்கள் கூட்டாளர் டாஷ்போர்டில் உள்நுழையவும்",
                                    kn = "ನಿಮ್ಮ ಪಾಲುದಾರ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್‌ಗೆ ಲಾಗಿನ್ ಮಾಡಿ",
                                    es = "Inicia sesión en tu panel de socio"
                                )
                            },
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = EmPalette.Muted,
                                lineHeight = 17.sp
                            )
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenDashboardOrLogin,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = EmPalette.MintBg,
                            contentColor = EmPalette.Deep
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("partner_login_dashboard_button")
                    ) {
                        Text(
                            text = if (isSignedIn) {
                                pt(lang, "Dashboard", "డాష్‌బోర్డ్", "डैशबोर्ड", "டாஷ்போர்டு", "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್", "Panel")
                            } else {
                                pt(lang, "Login", "లాగిన్", "लॉग इन", "உள்நுழைக", "ಲಾಗಿನ್", "Entrar")
                            },
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmPalette.Deep,
                                lineHeight = 18.sp
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Subtle support line at bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$SUPPORT_EMAIL")))
                        }
                    }
                    .padding(top = 2.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pt(
                        lang,
                        en = "Need help? Contact us • ",
                        te = "సహాయం కావాలా? సంప్రదించండి • ",
                        hi = "सहायता चाहिए? संपर्क करें • ",
                        ta = "உதவி தேவையா? தொடர்பு கொள்ளவும் • ",
                        kn = "ಸಹಾಯ ಬೇಕೇ? ಸಂಪರ್ಕಿಸಿ • ",
                        es = "¿Necesitas ayuda? Contáctanos • "
                    ),
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmPalette.Muted,
                        lineHeight = 17.sp
                    )
                )
                Text(
                    text = SUPPORT_EMAIL,
                    style = partnerTextStyle(
                        lang = AppLanguage.EN,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Deep,
                        lineHeight = 17.sp
                    )
                )
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = EmPalette.White,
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
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Deep,
                        lineHeight = 24.sp
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = pt(
                            lang,
                            en = "Questions about onboarding, approval, commissions, or updating your prices?",
                            te = "నమోదు, ఆమోదం, కమీషన్ లేదా ధరలు మార్చడంలో సహాయం కావాలా?",
                            hi = "पंजीकरण, स्वीकृति, कमीशन या शुल्क बदलने में सहायता चाहिए?",
                            ta = "பதிவு, ஒப்புதல், கமிஷன் அல்லது கட்டணம் மாற்ற உதவி தேவையா?",
                            kn = "ನೋಂದಣಿ, ಅನುಮೋದನೆ, ಕಮಿಷನ್ ಅಥವಾ ಬೆಲೆ ಬದಲಾಯಿಸಲು ಸಹಾಯ ಬೇಕೇ?",
                            es = "¿Preguntas sobre registro, aprobación, comisiones o actualización de precios?"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmPalette.Ink,
                            lineHeight = 20.sp
                        )
                    )
                    Text(
                        text = "📞 +91 $SUPPORT_PHONE",
                        style = partnerTextStyle(
                            lang = AppLanguage.EN,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.Deep,
                            lineHeight = 20.sp
                        )
                    )
                    Text(
                        text = "✉️ $SUPPORT_EMAIL",
                        style = partnerTextStyle(
                            lang = AppLanguage.EN,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.Orange,
                            lineHeight = 20.sp
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHelpDialog = false
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$SUPPORT_PHONE")))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Deep,
                        contentColor = EmPalette.White
                    )
                ) {
                    Text(
                        text = pt(lang, "Call Support", "కాల్ చేయండి", "कॉल करें", "அழைக்கவும்", "ಕರೆ ಮಾಡಿ", "Llamar"),
                        style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.White)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(
                        text = pt(lang, "Close", "మూసివేయి", "बंद करें", "மூடு", "ಮುಚ್ಚಿ", "Cerrar"),
                        style = partnerTextStyle(lang, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                    )
                }
            }
        )
    }
}

@Composable
private fun PartnerHeroBannerCard(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = EmPalette.Deep,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 224.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Photorealistic doctor image blended cleanly on the right
            Image(
                painter = painterResource(id = R.drawable.img_banner_doctor_1797987377367),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.matchParentSize()
            )

            // Dark green gradient scrim so left text is crystal clear
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.00f to EmPalette.Deep,
                            0.46f to EmPalette.Deep.copy(alpha = 0.96f),
                            0.66f to EmPalette.Deep.copy(alpha = 0.62f),
                            1.00f to EmPalette.Deep.copy(alpha = 0.12f)
                        )
                    )
            )

            // Subtle geometric dots & soft cream arc
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val dotColor = EmPalette.White.copy(alpha = 0.22f)
                for (row in 0..2) {
                    for (col in 0..4) {
                        drawCircle(
                            color = dotColor,
                            radius = 2.dp.toPx(),
                            center = Offset(w * 0.50f + col * 8.dp.toPx(), 16.dp.toPx() + row * 8.dp.toPx())
                        )
                    }
                }
                val arc = Path().apply {
                    moveTo(w * 0.62f, h)
                    quadraticTo(w * 0.84f, h * 0.84f, w, h * 0.72f)
                    lineTo(w, h)
                    close()
                }
                drawPath(arc, color = EmPalette.MintBg.copy(alpha = 0.14f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Badge: "PARTNER PROGRAM"
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmPalette.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmPalette.White.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmPalette.Orange)
                        )
                        Text(
                            text = pt(
                                lang,
                                en = "PARTNER PROGRAM",
                                te = "పార్ట్‌నర్ ప్రోగ్రామ్",
                                hi = "पार्टनर प्रोग्राम",
                                ta = "கூட்டாளர் திட்டம்",
                                kn = "ಪಾಲುದಾರ ಕಾರ್ಯಕ್ರಮ",
                                es = "PROGRAMA DE SOCIOS"
                            ),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmPalette.MintBg,
                                letterSpacing = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 0.8.sp else 0.1.sp,
                                lineHeight = 14.sp
                            )
                        )
                    }
                }

                // Big Heading + orange accent swoosh
                Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                    Text(
                        text = pt(
                            lang,
                            en = "Partner with\nVelaCare",
                            te = "VelaCare తో\nభాగస్వామి అవ్వండి",
                            hi = "VelaCare के साथ\nपार्टनर बनें",
                            ta = "VelaCare உடன்\nஇணைந்து பணியாற்றுங்கள்",
                            kn = "VelaCare ಜೊತೆ\nಪಾಲುದಾರರಾಗಿ",
                            es = "Únete como socio\na VelaCare"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = if (lang == AppLanguage.EN || lang == AppLanguage.ES) 26.sp else 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmPalette.White,
                            lineHeight = 31.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Canvas(
                        modifier = Modifier
                            .width(120.dp)
                            .height(6.dp)
                    ) {
                        val swoosh = Path().apply {
                            moveTo(0f, size.height * 0.8f)
                            quadraticTo(size.width * 0.5f, 0f, size.width, size.height * 0.55f)
                        }
                        drawPath(
                            path = swoosh,
                            color = EmPalette.Orange,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Description
                Text(
                    text = pt(
                        lang,
                        en = "Join a trusted network helping people manage sugar, BP & daily medication with care.",
                        te = "షుగర్, బీపీ మరియు రోజువారీ మందులను జాగ్రత్తగా నిర్వహించే నమ్మకమైన నెట్‌వర్క్‌లో చేరండి.",
                        hi = "शुगर, बीपी और दैनिक दवाइयों की देखभाल करने वाले विश्वसनीय नेटवर्क से जुड़ें।",
                        ta = "சர்க்கரை, ரத்த அழுத்தம் மற்றும் தினசரி மருந்துகளை கவனிக்கும் நம்பகமான வலையமைப்பில் இணையுங்கள்.",
                        kn = "ಶುಗರ್, ಬಿಪಿ ಮತ್ತು ದೈನಂದಿನ ಔಷಧಿಗಳನ್ನು ಕಾಳಜಿಯಿಂದ ನಿರ್ವಹಿಸುವ ವಿಶ್ವಾಸಾರ್ಹ ನೆಟ್‌ವರ್ಕ್‌ಗೆ ಸೇರಿ.",
                        es = "Únete a una red confiable que ayuda a controlar el azúcar, la presión y la medicación diaria."
                    ),
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmPalette.MintBg,
                        lineHeight = 19.sp
                    ),
                    modifier = Modifier.fillMaxWidth(0.68f)
                )

                // Floating highlight pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.Mint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = pt(
                                        lang,
                                        en = "Sugar, BP & Tablets",
                                        te = "షుగర్, బీపీ & మందులు",
                                        hi = "शुगर, बीपी और दवाइयाँ",
                                        ta = "சர்க்கரை, பிபி & மாத்திரை",
                                        kn = "ಶುಗರ್, ಬಿಪಿ & ಮಾತ್ರೆಗಳು",
                                        es = "Azúcar, presión y pastillas"
                                    ),
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmPalette.Deep,
                                        lineHeight = 14.sp
                                    )
                                )
                                Text(
                                    text = pt(
                                        lang,
                                        en = "Now expanding",
                                        te = "ఇప్పుడు విస్తరిస్తోంది",
                                        hi = "अब विस्तार जारी है",
                                        ta = "இப்போது விரிவடைகிறது",
                                        kn = "ಈಗ ವಿಸ್ತರಿಸುತ್ತಿದೆ",
                                        es = "En expansión"
                                    ),
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = EmPalette.Muted,
                                        lineHeight = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // 3 Mini Badges Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroMiniBadge(
                        icon = Icons.Rounded.Language,
                        label = pt(lang, "6 Countries", "6 దేశాలు", "6 देश", "6 நாடுகள்", "6 ದೇಶಗಳು", "6 Países"),
                        lang = lang,
                        modifier = Modifier.weight(1f)
                    )
                    HeroMiniBadge(
                        icon = Icons.Rounded.Groups,
                        label = pt(lang, "Growing Network", "పెరుగుతున్న నెట్‌వర్క్", "बढ़ता नेटवर्क", "வளரும் வலையமைப்பு", "ಬೆಳೆಯುತ್ತಿರುವ ಜಾಲ", "Red en crecimiento"),
                        lang = lang,
                        modifier = Modifier.weight(1.25f)
                    )
                    HeroMiniBadge(
                        icon = Icons.Rounded.Shield,
                        label = pt(lang, "Trusted Care", "నమ్మకమైన కేర్", "विश्वसनीय देखभाल", "நம்பகமான பராமரிப்பு", "ವಿಶ್ವಾಸಾರ್ಹ ಆರೈಕೆ", "Atención confiable"),
                        lang = lang,
                        modifier = Modifier.weight(1.05f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniBadge(
    icon: ImageVector,
    label: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = EmPalette.Deep.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, EmPalette.White.copy(alpha = 0.36f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmPalette.MintBg,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmPalette.White,
                    lineHeight = 14.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartnerPremiumTypeCard(
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    badge: String,
    description: String,
    ticks: List<String>,
    lang: AppLanguage,
    testTag: String,
    joinButtonTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = iconContainerColor,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmPalette.Deep,
                                lineHeight = 23.sp
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmPalette.CardPeach,
                            border = BorderStroke(0.8.dp, EmPalette.Orange.copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = badge,
                                style = partnerTextStyle(
                                    lang = lang,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmPalette.Ink,
                                    lineHeight = 14.sp
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = description,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmPalette.Muted,
                            lineHeight = 19.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom Tick Pills + Orange "Join Now →" Button (never wraps/clips in any language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ticks.forEach { tickLabel ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.Mint,
                            border = BorderStroke(0.8.dp, EmPalette.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tickLabel,
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmPalette.Deep,
                                        lineHeight = 15.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(joinButtonTag)
                ) {
                    Text(
                        text = pt(lang, "Join Now", "చేరండి", "जुड़ें", "இணையுங்கள்", "ಸೇರಿಕೊಳ್ಳಿ", "Unirse"),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.White,
                            lineHeight = 18.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerTrustStrip(lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.Mint,
        border = BorderStroke(1.dp, EmPalette.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustStripItem(
                icon = Icons.Rounded.VerifiedUser,
                label = pt(
                    lang,
                    en = "Verified\nOnboarding",
                    te = "ధృవీకరించిన\nనమోదు",
                    hi = "सत्यापित\nपंजीकरण",
                    ta = "சரிபார்க்கப்பட்ட\nபதிவு",
                    kn = "ಪರಿಶೀಲಿಸಿದ\nನೋಂದಣಿ",
                    es = "Registro\nverificado"
                ),
                lang = lang,
                modifier = Modifier.weight(1f)
            )
            TrustDivider()
            TrustStripItem(
                icon = Icons.Rounded.Groups,
                label = pt(
                    lang,
                    en = "Pan-Region\nReach",
                    te = "అన్ని ప్రాంతాల\nచేరువ",
                    hi = "सभी क्षेत्रों\nतक पहुँच",
                    ta = "பல பகுதி\nஅணுகல்",
                    kn = "ಎಲ್ಲಾ ಪ್ರದೇಶ\nತಲುಪುವಿಕೆ",
                    es = "Alcance\nregional"
                ),
                lang = lang,
                modifier = Modifier.weight(1f)
            )
            TrustDivider()
            TrustStripItem(
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                label = pt(
                    lang,
                    en = "Grow Your\nBusiness",
                    te = "మీ వ్యాపారం\nపెంచుకోండి",
                    hi = "अपना व्यापार\nबढ़ाएं",
                    ta = "வணிகத்தை\nவளர்க்கவும்",
                    kn = "ನಿಮ್ಮ ವ್ಯಾಪಾರ\nಬೆಳೆಸಿ",
                    es = "Haz crecer\ntu negocio"
                ),
                lang = lang,
                modifier = Modifier.weight(1f)
            )
            TrustDivider()
            TrustStripItem(
                icon = Icons.Outlined.Lock,
                label = pt(
                    lang,
                    en = "Secure &\nCompliant",
                    te = "సురక్షితం &\nనమ్మకం",
                    hi = "सुरक्षित और\nविश्वसनीय",
                    ta = "பாதுகாப்பு &\nநம்பிக்கை",
                    kn = "ಸುರಕ್ಷಿತ &\nವಿಶ್ವಾಸಾರ್ಹ",
                    es = "Seguro y\nconfiable"
                ),
                lang = lang,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TrustStripItem(
    icon: ImageVector,
    label: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmPalette.Deep,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = partnerTextStyle(
                lang = lang,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmPalette.Deep,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun TrustDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(EmPalette.Deep.copy(alpha = 0.16f))
    )
}
