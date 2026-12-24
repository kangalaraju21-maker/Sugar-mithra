package com.example.ui.partner

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.PartnerRepository
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerSubmissionResult
import com.example.firebase.PartnerType
import com.example.ui.sahayam.VelaCareLogo
import com.example.utils.AppLanguage
import kotlinx.coroutines.launch

/**
 * Strict VelaCare Application Submitted tokens:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, white #FFFFFF.
 */
private object SubmittedColors {
    val DarkGreen = Color(0xFF0B4D2E)
    val Cream = Color(0xFFFFFDF0)
    val Orange = Color(0xFFF97316)
    val White = Color(0xFFFFFFFF)
    val SoftGreen = Color(0xFF0B4D2E).copy(alpha = 0.08f)
    val SoftGreenRing = Color(0xFF0B4D2E).copy(alpha = 0.14f)
    val SoftOrange = Color(0xFFF97316).copy(alpha = 0.12f)
    val SoftOrangeBorder = Color(0xFFF97316).copy(alpha = 0.35f)
    val Muted = Color(0xFF0B4D2E).copy(alpha = 0.72f)
    val Subtle = Color(0xFF0B4D2E).copy(alpha = 0.45f)
    val Border = Color(0xFF0B4D2E).copy(alpha = 0.15f)
    val PendingBg = Color(0xFF0B4D2E).copy(alpha = 0.07f)
}

private enum class StepVisualState {
    COMPLETED, IN_PROGRESS, PENDING, REJECTED
}

@Composable
fun ApplicationSubmittedScreen(
    initialResult: PartnerSubmissionResult,
    repository: PartnerRepository,
    lang: AppLanguage,
    startInTrackMode: Boolean = false,
    onGoHome: () -> Unit,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var trackingExpanded by remember { mutableStateOf(startInTrackMode) }

    // Live Firestore status stream so "Track Application Status" reflects real Admin updates immediately
    val liveFlow = remember(initialResult.collectionName, initialResult.docId) {
        repository.observePartnerSubmission(initialResult.collectionName, initialResult.docId)
    }
    val liveSnapshot by liveFlow.collectAsState(initial = initialResult)
    val data = liveSnapshot ?: initialResult

    val tickScale = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch {
            tickScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ringProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
    }

    BackHandler(onBack = onBack)

    val portalSubtitle = when (data.partnerType) {
        PartnerType.DOCTOR -> pt(lang, "DOCTOR PORTAL", "డాక్టర్ పోర్టల్", "डॉक्टर पोर्टल", "மருத்துவர் போர்டல்", "ವೈದ್ಯರ ಪೋರ್ಟಲ್", "PORTAL MÉDICO")
        PartnerType.MEDICAL_STORE -> pt(lang, "PHARMACY PORTAL", "ఫార్మసీ పోర్టల్", "फार्मेसी पोर्टल", "மருந்தக போர்டல்", "ಫಾರ್ಮಸಿ ಪೋರ್ಟಲ್", "PORTAL FARMACIA")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "DIAGNOSTIC PORTAL", "డయాగ్నోస్టిక్ పోర్టల్", "डायग्नोस्टिक पोर्टल", "ஆய்வக போர்டல்", "ಲ್ಯಾಬ್ ಪೋರ್ಟಲ್", "PORTAL LABORATORIO")
    }

    val partnerNoun = when (data.partnerType) {
        PartnerType.DOCTOR -> pt(lang, "Doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರೇ", "Doctor")
        PartnerType.MEDICAL_STORE -> pt(lang, "Partner", "భాగస్వామి", "पार्टनर", "பங்குதாரர்", "ಪಾಲುದಾರರೇ", "Socio")
        PartnerType.DIAGNOSTIC_CENTER -> pt(lang, "Partner", "భాగస్వామి", "पार्टनर", "பங்குதாரர்", "ಪಾಲುದಾರರೇ", "Socio")
    }

    val headingText = when (data.status) {
        PartnerStatus.PENDING -> pt(
            lang,
            "Application Submitted",
            "దరఖాస్తు సమర్పించబడింది",
            "आवेदन जमा हो गया",
            "விண்ணப்பம் சமர்ப்பிக்கப்பட்டது",
            "ಅರ್ಜಿ ಸಲ್ಲಿಸಲಾಗಿದೆ",
            "Solicitud enviada"
        )
        PartnerStatus.APPROVED -> pt(
            lang,
            "Application Approved",
            "దరఖాస్తు ఆమోదించబడింది",
            "आवेदन स्वीकृत",
            "விண்ணப்பம் அங்கீகரிக்கப்பட்டது",
            "ಅರ್ಜಿ ಅನುಮೋದಿಸಲಾಗಿದೆ",
            "Solicitud aprobada"
        )
        PartnerStatus.REJECTED -> pt(
            lang,
            "Application Rejected",
            "దరఖాస్తు తిరస్కరించబడింది",
            "आवेदन अस्वीकृत",
            "விண்ணப்பம் நிராகரிக்கப்பட்டது",
            "ಅರ್ಜಿ ತಿರಸ್ಕರಿಸಲಾಗಿದೆ",
            "Solicitud rechazada"
        )
        PartnerStatus.DISABLED -> pt(
            lang,
            "Listing Disabled",
            "ఖాతా నిలిపివేయబడింది",
            "खाता निष्क्रिय",
            "கணக்கு முடக்கப்பட்டது",
            "ಖಾತೆ ನಿಷ್ಕ್ರಿಯವಾಗಿದೆ",
            "Cuenta desactivada"
        )
    }

    val subtitleText = when (data.status) {
        PartnerStatus.PENDING -> pt(
            lang,
            "Thank you, $partnerNoun! Your registration has been successfully submitted for admin approval.",
            "ధన్యవాదాలు, $partnerNoun! మీ రిజిస్ట్రేషన్ అడ్మిన్ ఆమోదం కోసం విజయవంతంగా సమర్పించబడింది.",
            "धन्यवाद, $partnerNoun! आपका पंजीकरण व्यवस्थापक की स्वीकृति के लिए सफलतापूर्वक जमा कर दिया गया है।",
            "நன்றி, $partnerNoun! உங்கள் பதிவு நிர்வாகி ஒப்புதலுக்காக வெற்றிகரமாக சமர்ப்பிக்கப்பட்டது.",
            "ಧನ್ಯವಾದಗಳು, $partnerNoun! ನಿಮ್ಮ ನೋಂದಣಿ ನಿರ್ವಾಹಕರ ಅನುಮೋದನೆಗಾಗಿ ಯಶಸ್ವಿಯಾಗಿ ಸಲ್ಲಿಸಲಾಗಿದೆ.",
            "¡Gracias, $partnerNoun! Tu registro se ha enviado correctamente para la aprobación del administrador."
        )
        PartnerStatus.APPROVED -> pt(
            lang,
            "Congratulations! Your profile is now live and visible to VelaCare patients.",
            "అభినందనలు! మీ ప్రొఫైల్ ఇప్పుడు లైవ్‌లో ఉంది మరియు రోగులకు కనిపిస్తుంది.",
            "बधाई हो! आपका प्रोफ़ाइल अब लाइव है और मरीजों को दिखाई देगा।",
            "வாழ்த்துக்கள்! உங்கள் சுயவிவரம் இப்போது நோயாளிகளுக்குத் தெரியும்.",
            "ಅಭಿನಂದನೆಗಳು! ನಿಮ್ಮ ಪ್ರೊಫೈಲ್ ಈಗ ರೋಗಿಗಳಿಗೆ ಕಾಣಿಸುತ್ತದೆ.",
            "¡Felicidades! Tu perfil ya está activo y visible para los pacientes."
        )
        PartnerStatus.REJECTED -> pt(
            lang,
            "Your application could not be approved at this time. Please review the reason below.",
            "మీ దరఖాస్తు ఈ సమయంలో ఆమోదించబడలేదు. దయచేసి క్రింది కారణాన్ని చూడండి.",
            "इस समय आपका आवेदन स्वीकृत नहीं हो सका। कृपया नीचे दिया गया कारण देखें।",
            "உங்கள் விண்ணப்பத்தை இப்போது அங்கீகரிக்க முடியவில்லை. கீழே உள்ள காரணத்தைப் பார்க்கவும்.",
            "ಈ ಸಮಯದಲ್ಲಿ ನಿಮ್ಮ ಅರ್ಜಿಯನ್ನು ಅನುಮೋದಿಸಲಾಗಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಕೆಳಗಿನ ಕಾರಣವನ್ನು ನೋಡಿ.",
            "No pudimos aprobar tu solicitud. Revisa el motivo a continuación."
        )
        PartnerStatus.DISABLED -> pt(
            lang,
            "Your partner listing is currently paused and hidden from patients.",
            "మీ భాగస్వామి ఖాతా ప్రస్తుతం నిలిపివేయబడింది.",
            "आपकी पार्टनर लिस्टिंग अभी रोकी गई है।",
            "உங்கள் பங்குதாரர் பக்கம் தற்போது நிறுத்தப்பட்டுள்ளது.",
            "ನಿಮ್ಮ ಪಾಲುದಾರ ಪಟ್ಟಿ ಪ್ರಸ್ತುತ ನಿಲ್ಲಿಸಲಾಗಿದೆ.",
            "Tu perfil de socio está pausado actualmente."
        )
    }

    val copiedToast = pt(
        lang,
        "Application ID copied",
        "అప్లికేషన్ ID కాపీ చేయబడింది",
        "आवेदन आईडी कॉपी हो गई",
        "விண்ணப்ப ஐடி நகலெடுக்கப்பட்டது",
        "ಅರ್ಜಿ ID ನಕಲಿಸಲಾಗಿದೆ",
        "ID de solicitud copiado"
    )

    val step1State = StepVisualState.COMPLETED
    val step2State = when (data.status) {
        PartnerStatus.PENDING -> StepVisualState.IN_PROGRESS
        PartnerStatus.APPROVED -> StepVisualState.COMPLETED
        PartnerStatus.REJECTED -> StepVisualState.REJECTED
        PartnerStatus.DISABLED -> StepVisualState.COMPLETED
    }
    val step3State = when (data.status) {
        PartnerStatus.PENDING -> StepVisualState.PENDING
        PartnerStatus.APPROVED -> StepVisualState.COMPLETED
        PartnerStatus.REJECTED -> StepVisualState.REJECTED
        PartnerStatus.DISABLED -> StepVisualState.COMPLETED
    }
    val step4State = when (data.status) {
        PartnerStatus.PENDING -> StepVisualState.PENDING
        PartnerStatus.APPROVED -> StepVisualState.COMPLETED
        PartnerStatus.REJECTED -> StepVisualState.PENDING
        PartnerStatus.DISABLED -> StepVisualState.REJECTED
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SubmittedColors.Cream,
                        SubmittedColors.White,
                        SubmittedColors.Cream
                    )
                )
            )
    ) {
        // Subtle decorative background shapes
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = SubmittedColors.DarkGreen.copy(alpha = 0.06f),
                radius = size.width * 0.44f,
                center = Offset(size.width * 0.96f, size.height * 0.05f)
            )
            drawCircle(
                color = SubmittedColors.DarkGreen.copy(alpha = 0.04f),
                radius = size.width * 0.24f,
                center = Offset(size.width * 0.02f, size.height * 0.30f)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Scrollable body taking all space above the sticky bottom button
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(top = 12.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar: safe spacing so logo and bell never clip on any phone width
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VelaCareLogo(size = 38.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "Vela",
                                    style = partnerTextStyle(lang, 20.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 24.sp),
                                    maxLines = 1
                                )
                                Text(
                                    text = "Care",
                                    style = partnerTextStyle(lang, 20.sp, FontWeight.ExtraBold, SubmittedColors.Orange, lineHeight = 24.sp),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = portalSubtitle,
                                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.Muted, lineHeight = 15.sp),
                                softWrap = true
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Surface(
                        shape = CircleShape,
                        color = SubmittedColors.White,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, SubmittedColors.Border),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                trackingExpanded = true
                                Toast.makeText(
                                    context,
                                    pt(lang, "Live status tracking is active", "లైవ్ స్టేటస్ ట్రాకింగ్ యాక్టివ్‌గా ఉంది", "लाइव स्टेटस ट्रैकिंग सक्रिय है", "நேரலை நிலை கண்காணிப்பு செயலில் உள்ளது", "ಲೈವ್ ಸ್ಥಿತಿ ಟ್ರ್ಯಾಕಿಂಗ್ ಸಕ್ರಿಯವಾಗಿದೆ", "Seguimiento en vivo activo"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.testTag("application_submitted_bell_button")
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = pt(lang, "Notifications", "నోటిఫికేషన్లు", "सूचनाएं", "அறிவிப்புகள்", "ಅಧಿಸೂಚನೆಗಳು", "Notificaciones"),
                                    tint = SubmittedColors.DarkGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(SubmittedColors.Orange)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Compact animated tick circle (inner circle + white ring <= 90.dp on mobile)
                AnimatedStatusHero(
                    status = data.status,
                    scale = tickScale.value,
                    ringProgress = ringProgress.value
                )

                Spacer(Modifier.height(8.dp))

                // Heading capped at 26.sp max on mobile for clean readability
                Text(
                    text = headingText,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SubmittedColors.DarkGreen,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("application_submitted_title")
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitleText,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = SubmittedColors.Muted,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Rejection Reason Card (shown only when admin rejected)
                if (data.status == PartnerStatus.REJECTED && data.rejectionReason.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SubmittedColors.SoftOrange,
                        border = BorderStroke(1.2.dp, SubmittedColors.Orange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 14.dp)
                            .testTag("application_rejection_reason_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = SubmittedColors.Orange,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = pt(lang, "Reason for Rejection", "తిరస్కరణ కారణం", "अस्वीकृति का कारण", "நிராகரிப்பு காரணம்", "ತಿರಸ್ಕರಣೆಯ ಕಾರಣ", "Motivo del rechazo"),
                                    style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.Orange, lineHeight = 19.sp)
                                )
                                Text(
                                    text = data.rejectionReason,
                                    style = partnerTextStyle(lang, 14.sp, FontWeight.SemiBold, SubmittedColors.DarkGreen, lineHeight = 20.sp)
                                )
                            }
                        }
                    }
                }

                // Summary Card: 16.dp outer margin, 16.dp inner padding
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SubmittedColors.White,
                    border = BorderStroke(1.dp, SubmittedColors.Border),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Responsive Application ID + Copy button: moves Copy below ID on narrow widths so ID never truncates
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stackVertically = maxWidth < 330.dp || data.applicationId.length > 18

                            if (stackVertically) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ApplicationIdIconBox()
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pt(lang, "APPLICATION ID", "అప్లికేషన్ ID", "आवेदन आईडी", "விண்ணப்ப ஐடி", "ಅರ್ಜಿ ID", "ID DE SOLICITUD"),
                                                style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.Muted, lineHeight = 16.sp)
                                            )
                                            Text(
                                                text = data.applicationId,
                                                style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 22.sp),
                                                modifier = Modifier.testTag("application_submitted_id")
                                            )
                                        }
                                    }
                                    CopyApplicationIdButton(
                                        lang = lang,
                                        onClick = {
                                            clipboard.setText(AnnotatedString(data.applicationId))
                                            Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ApplicationIdIconBox()
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pt(lang, "APPLICATION ID", "అప్లికేషన్ ID", "आवेदन आईडी", "விண்ணப்ப ஐடி", "ಅರ್ಜಿ ID", "ID DE SOLICITUD"),
                                            style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.Muted, lineHeight = 16.sp)
                                        )
                                        Text(
                                            text = data.applicationId,
                                            style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 22.sp),
                                            modifier = Modifier.testTag("application_submitted_id")
                                        )
                                    }
                                    CopyApplicationIdButton(
                                        lang = lang,
                                        onClick = {
                                            clipboard.setText(AnnotatedString(data.applicationId))
                                            Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        // Dashed divider
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                        ) {
                            drawLine(
                                color = SubmittedColors.Border,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        }
                        Spacer(Modifier.height(14.dp))

                        // Real submitted partner details (wraps cleanly without clipping)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PartnerAvatarCircle(
                                name = data.displayName.ifBlank { partnerNoun },
                                photoUrl = data.profilePhotoUrl,
                                size = 56.dp,
                                containerColor = SubmittedColors.DarkGreen,
                                contentColor = SubmittedColors.White,
                                borderColor = SubmittedColors.Border
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = data.displayName.ifBlank { partnerNoun },
                                    style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 22.sp)
                                )
                                if (data.subtitle.isNotBlank()) {
                                    Text(
                                        text = data.subtitle,
                                        style = partnerTextStyle(lang, 14.sp, FontWeight.Medium, SubmittedColors.Muted, lineHeight = 19.sp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Badge,
                                        contentDescription = null,
                                        tint = SubmittedColors.DarkGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${pt(lang, "Reg. No", "రిజి. నెం", "रजि. नं.", "பதிவு எண்", "ನೋಂ. ಸಂ", "N.º reg.")}: ${data.licenseNumber.ifBlank { "—" }}",
                                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 17.sp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        // Real Documents Uploaded pill
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SubmittedColors.SoftGreen,
                            border = BorderStroke(1.dp, SubmittedColors.SoftGreenRing),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SubmittedColors.DarkGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                val countLabel = if (data.documentsCount == 1) {
                                    pt(lang, "1 Doc Uploaded", "1 డాక్యుమెంట్ అప్‌లోడ్", "1 दस्तावेज़ अपलोड", "1 ஆவணம் பதிவேற்றம்", "1 ದಾಖಲೆ ಅಪ್‌ಲೋಡ್", "1 Doc subido")
                                } else {
                                    pt(
                                        lang,
                                        "${data.documentsCount} Docs Uploaded",
                                        "${data.documentsCount} డాక్యుమెంట్లు అప్‌లోడ్",
                                        "${data.documentsCount} दस्तावेज़ अपलोड",
                                        "${data.documentsCount} ஆவணங்கள் பதிவேற்றம்",
                                        "${data.documentsCount} ದಾಖಲೆಗಳು ಅಪ್‌ಲೋಡ್",
                                        "${data.documentsCount} Docs subidos"
                                    )
                                }
                                Text(
                                    text = countLabel,
                                    style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 16.sp),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Verification Steps Timeline Card: 16.dp outer margin, 16.dp inner padding
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SubmittedColors.White,
                    border = BorderStroke(
                        width = if (trackingExpanded) 1.5.dp else 1.dp,
                        color = if (trackingExpanded) SubmittedColors.DarkGreen else SubmittedColors.Border
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("application_verification_timeline")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stackHeader = maxWidth < 300.dp
                            if (stackHeader) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = pt(lang, "Verification Steps", "వెరిఫికేషన్ దశలు", "सत्यापन चरण", "சரிபார்ப்பு படிகள்", "ಪರಿಶೀಲನೆ ಹಂತಗಳು", "Pasos de verificación"),
                                        style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 22.sp)
                                    )
                                    HoursEtaPill()
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = pt(lang, "Verification Steps", "వెరిఫికేషన్ దశలు", "सत्यापन चरण", "சரிபார்ப்பு படிகள்", "ಪರಿಶೀಲನೆ ಹಂತಗಳು", "Pasos de verificación"),
                                        style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.DarkGreen, lineHeight = 22.sp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    HoursEtaPill()
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        TimelineStepRow(
                            icon = Icons.Rounded.Check,
                            title = pt(lang, "Application Submitted", "దరఖాస్తు సమర్పించబడింది", "आवेदन जमा हुआ", "விண்ணப்பம் சமர்ப்பிக்கப்பட்டது", "ಅರ್ಜಿ ಸಲ್ಲಿಸಲಾಗಿದೆ", "Solicitud enviada"),
                            subtitle = pt(lang, "Your details & documents received", "మీ వివరాలు & డాక్యుమెంట్లు అందాయి", "आपका विवरण और दस्तावेज़ प्राप्त हुए", "உங்கள் விவரங்கள் பெறப்பட்டன", "ನಿಮ್ಮ ವಿವರಗಳು ಮತ್ತು ದಾಖಲೆಗಳು ಬಂದಿವೆ", "Tus detalles y documentos recibidos"),
                            badgeText = pt(lang, "Completed", "పూర్తయింది", "पूर्ण", "முடிந்தது", "ಪೂರ್ಣ", "Completado"),
                            state = step1State,
                            showTopLine = false,
                            showBottomLine = true,
                            lang = lang
                        )
                        TimelineStepRow(
                            icon = Icons.Rounded.Description,
                            title = pt(lang, "License Verification", "లైసెన్స్ వెరిఫికేషన్", "लाइसेंस सत्यापन", "உரிம சரிபார்ப்பு", "ಪರವಾನಗಿ ಪರಿಶೀಲನೆ", "Verificación de licencia"),
                            subtitle = pt(lang, "Admin will verify your license number", "అడ్మిన్ మీ లైసెన్స్ నంబర్‌ను పరిశీలిస్తారు", "एडमिन आपका लाइसेंस नंबर जाँचेंगे", "நிர்வாகி உங்கள் உரிம எண்ணைச் சரிபார்ப்பார்", "ನಿರ್ವಾಹಕರು ನಿಮ್ಮ ಪರವಾನಗಿ ಸಂಖ್ಯೆ ಪರಿಶೀಲಿಸುತ್ತಾರೆ", "El administrador verificará tu licencia"),
                            badgeText = when (step2State) {
                                StepVisualState.COMPLETED -> pt(lang, "Completed", "పూర్తయింది", "पूर्ण", "முடிந்தது", "ಪೂರ್ಣ", "Completado")
                                StepVisualState.IN_PROGRESS -> pt(lang, "In Progress", "ప్రగతిలో ఉంది", "प्रगति पर", "நடைபெறுகிறது", "ಪ್ರಗತಿಯಲ್ಲಿದೆ", "En progreso")
                                StepVisualState.REJECTED -> pt(lang, "Rejected", "తిరస్కరించబడింది", "अस्वीकृत", "நிராகரிக்கப்பட்டது", "ತಿರಸ್ಕೃತ", "Rechazado")
                                StepVisualState.PENDING -> pt(lang, "Pending", "పెండింగ్", "लंबित", "நிலுவை", "ಬಾಕಿ", "Pendiente")
                            },
                            state = step2State,
                            showTopLine = true,
                            showBottomLine = true,
                            lang = lang
                        )
                        TimelineStepRow(
                            icon = Icons.Rounded.Person,
                            title = pt(lang, "Admin Review", "అడ్మిన్ సమీక్ష", "एडमिन समीक्षा", "நிர்வாகி ஆய்வு", "ನಿರ್ವಾಹಕರ ಪರಿಶೀಲನೆ", "Revisión del admin"),
                            subtitle = pt(lang, "Final review of your profile & documents", "మీ ప్రొఫైల్ & డాక్యుమెంట్ల తుది సమీక్ష", "आपके प्रोफ़ाइल और दस्तावेज़ों की अंतिम समीक्षा", "உங்கள் சுயவிவரத்தின் இறுதி ஆய்வு", "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್ ಅಂತಿಮ ಪರಿಶೀಲನೆ", "Revisión final de perfil y documentos"),
                            badgeText = when (step3State) {
                                StepVisualState.COMPLETED -> pt(lang, "Completed", "పూర్తయింది", "पूर्ण", "முடிந்தது", "ಪೂರ್ಣ", "Completado")
                                StepVisualState.REJECTED -> pt(lang, "Rejected", "తిరస్కరించబడింది", "अस्वीकृत", "நிராகரிக்கப்பட்டது", "ತಿರಸ್ಕೃತ", "Rechazado")
                                else -> pt(lang, "Pending", "పెండింగ్", "लंबित", "நிலுவை", "ಬಾಕಿ", "Pendiente")
                            },
                            state = step3State,
                            showTopLine = true,
                            showBottomLine = true,
                            lang = lang
                        )
                        TimelineStepRow(
                            icon = Icons.Rounded.EmojiEvents,
                            title = pt(lang, "Approval & Activation", "ఆమోదం & యాక్టివేషన్", "स्वीकृति और सक्रियण", "ஒப்புதல் & செயல்பாடு", "ಅನುಮೋದನೆ ಮತ್ತು ಸಕ್ರಿಯಗೊಳಿಸುವಿಕೆ", "Aprobación y activación"),
                            subtitle = pt(lang, "Get access to VelaCare Partner Dashboard", "VelaCare భాగస్వామి డ్యాష్‌బోర్డ్ యాక్సెస్ పొందండి", "VelaCare पार्टनर डैशबोर्ड एक्सेस पाएं", "VelaCare பங்குதாரர் டாஷ்போர்டு அணுகல்", "VelaCare ಪಾಲುದಾರ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್ ಪ್ರವೇಶ", "Acceso al panel de socios VelaCare"),
                            badgeText = when (step4State) {
                                StepVisualState.COMPLETED -> pt(lang, "Active", "యాక్టివ్", "सक्रिय", "செயலில்", "ಸಕ್ರಿಯ", "Activo")
                                StepVisualState.REJECTED -> pt(lang, "Disabled", "నిలిపివేత", "निष्क्रिय", "முடக்கப்பட்டது", "ನಿಷ್ಕ್ರಿಯ", "Inactivo")
                                else -> pt(lang, "Pending", "పెండింగ్", "लंबित", "நிலுவை", "ಬಾಕಿ", "Pendiente")
                            },
                            state = step4State,
                            showTopLine = true,
                            showBottomLine = false,
                            lang = lang
                        )

                        if (trackingExpanded) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SubmittedColors.SoftGreen,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (data.status == PartnerStatus.REJECTED) SubmittedColors.Orange else SubmittedColors.DarkGreen)
                                    )
                                    Text(
                                        text = "${pt(lang, "Live Status", "లైవ్ స్టేటస్", "लाइव स्थिति", "நேரலை நிலை", "ಲೈವ್ ಸ್ಥಿತಿ", "Estado en vivo")}: ${data.status.rawValue}",
                                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 19.sp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Dark Green "What Happens Next?" Card: 16.dp outer margin, 16.dp inner padding, no overflow
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SubmittedColors.DarkGreen,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = SubmittedColors.White.copy(alpha = 0.05f),
                                radius = size.height * 0.55f,
                                center = Offset(size.width * 0.96f, size.height * 0.85f)
                            )
                            drawArc(
                                color = SubmittedColors.Orange.copy(alpha = 0.85f),
                                startAngle = 210f,
                                sweepAngle = 70f,
                                useCenter = false,
                                topLeft = Offset(size.width - 140f, -60f),
                                size = Size(200f, 120f),
                                style = Stroke(width = 14f)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SubmittedColors.White,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "?",
                                            style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.Orange, lineHeight = 20.sp)
                                        )
                                    }
                                }
                                Text(
                                    text = pt(lang, "What Happens Next?", "తరువాత ఏమి జరుగుతుంది?", "आगे क्या होगा?", "அடுத்து என்ன நடக்கும்?", "ಮುಂದೆ ಏನಾಗುತ್ತದೆ?", "¿Qué pasa después?"),
                                    style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.White, lineHeight = 22.sp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            NextStepRow(
                                icon = Icons.Rounded.Shield,
                                title = pt(lang, "We verify your license & documents", "మేము మీ లైసెన్స్ & డాక్యుమెంట్లను వెరిఫై చేస్తాము", "हम आपका लाइसेंस और दस्तावेज़ सत्यापित करते हैं", "உங்கள் உரிமம் மற்றும் ஆவணங்களைச் சரிபார்ப்போம்", "ನಿಮ್ಮ ಪರವಾನಗಿ ಮತ್ತು ದಾಖಲೆಗಳನ್ನು ಪರಿಶೀಲಿಸುತ್ತೇವೆ", "Verificamos tu licencia y documentos"),
                                subtitle = pt(lang, "This ensures patient safety and trust.", "ఇది రోగుల భద్రత మరియు నమ్మకాన్ని నిర్ధారిస్తుంది.", "यह मरीजों की सुरक्षा और विश्वास सुनिश्चित करता है।", "இது நோயாளிகளின் பாதுகாப்பை உறுதி செய்கிறது.", "ಇದು ರೋಗಿಗಳ ಸುರಕ್ಷತೆಯನ್ನು ಖಚಿತಪಡಿಸುತ್ತದೆ.", "Esto garantiza la seguridad y confianza."),
                                lang = lang
                            )
                            HorizontalDivider(color = SubmittedColors.White.copy(alpha = 0.16f), thickness = 0.8.dp)
                            NextStepRow(
                                icon = Icons.Rounded.NotificationsActive,
                                title = pt(lang, "You'll get a notification once approved", "ఆమోదం పొందిన వెంటనే నోటిఫికేషన్ వస్తుంది", "स्वीकृत होने पर आपको सूचना मिलेगी", "ஒப்புதல் கிடைத்ததும் அறிவிப்பு வரும்", "ಅನುಮೋದನೆಯಾದ ತಕ್ಷಣ ಅಧಿಸೂಚನೆ ಬರುತ್ತದೆ", "Recibirás una notificación al aprobar"),
                                subtitle = pt(lang, "On email, SMS & in-app.", "ఈమెయిల్, SMS & యాప్‌లో.", "ईमेल, एसएमएस और ऐप में।", "மின்னஞ்சல், SMS மற்றும் செயலியில்.", "ಇಮೇಲ್, SMS ಮತ್ತು ಆಪ್‌ನಲ್ಲಿ.", "Por correo, SMS y en la app."),
                                lang = lang
                            )
                            HorizontalDivider(color = SubmittedColors.White.copy(alpha = 0.16f), thickness = 0.8.dp)
                            NextStepRow(
                                icon = Icons.Rounded.Schedule,
                                title = pt(lang, "Approval usually within 24 to 48 hours", "సాధారణంగా 24 నుండి 48 గంటల్లో ఆమోదం", "आमतौर पर 24 से 48 घंटों में स्वीकृति", "பொதுவாக 24 முதல் 48 மணி நேரத்தில் ஒப்புதல்", "ಸಾಮಾನ್ಯವಾಗಿ 24 ರಿಂದ 48 ಗಂಟೆಗಳಲ್ಲಿ ಅನುಮೋದನೆ", "Aprobación habitual en 24 a 48 horas"),
                                subtitle = pt(lang, "You can track status anytime.", "మీరు ఎప్పుడైనా స్టేటస్ ట్రాక్ చేయవచ్చు.", "आप कभी भी स्थिति ट्रैक कर सकते हैं।", "எப்போதும் நிலையைப் பார்க்கலாம்.", "ನೀವು ಯಾವಾಗ ಬೇಕಾದರೂ ಸ್ಥಿತಿ ನೋಡಬಹುದು.", "Puedes seguir el estado siempre."),
                                lang = lang
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Track Application Status action
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            trackingExpanded = true
                            scope.launch { scrollState.animateScrollTo(420) }
                        }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("application_track_status_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = SubmittedColors.DarkGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = pt(lang, "Track Application Status", "దరఖాస్తు స్థితిని ట్రాక్ చేయండి", "आवेदन स्थिति ट्रैक करें", "விண்ணப்ப நிலையைக் கண்காணிக்கவும்", "ಅರ್ಜಿ ಸ್ಥಿತಿ ಟ್ರ್ಯಾಕ್ ಮಾಡಿ", "Seguir estado de solicitud"),
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 20.sp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = SubmittedColors.DarkGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Need help footer (stays cleanly above sticky bottom bar)
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenSupport)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = SubmittedColors.Muted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = pt(lang, "Need help?", "సహాయం కావాలా?", "मदद चाहिए?", "உதவி வேண்டுமா?", "ಸಹಾಯ ಬೇಕೇ?", "¿Necesitas ayuda?"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, SubmittedColors.Muted, lineHeight = 16.sp)
                    )
                    Text(
                        text = pt(lang, "Contact Support", "సపోర్ట్‌ను సంప్రదించండి", "सपोर्ट से संपर्क करें", "ஆதரவைத் தொடர்பு கொள்ளவும்", "ಸಪೋರ್ಟ್ ಸಂಪರ್ಕಿಸಿ", "Contactar soporte"),
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.Orange, lineHeight = 16.sp)
                    )
                }
            }

            // Sticky Bottom Bar with "Go to Home" button + safe gap above system navigation bar
            Surface(
                color = SubmittedColors.Cream,
                shadowElevation = 8.dp,
                border = BorderStroke(0.8.dp, SubmittedColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
                ) {
                    Button(
                        onClick = onGoHome,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SubmittedColors.DarkGreen,
                            contentColor = SubmittedColors.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("application_go_home_button")
                    ) {
                        Text(
                            text = pt(lang, "Go to Home", "హోమ్‌కు వెళ్ళండి", "होम पर जाएं", "முகப்புக்குச் செல்லவும்", "ಹೋಮ್‌ಗೆ ಹೋಗಿ", "Ir al inicio"),
                            style = partnerTextStyle(lang, 16.sp, FontWeight.ExtraBold, SubmittedColors.White, lineHeight = 22.sp),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = CircleShape,
                            color = SubmittedColors.White.copy(alpha = 0.18f),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = SubmittedColors.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationIdIconBox() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SubmittedColors.SoftGreen,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = SubmittedColors.DarkGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CopyApplicationIdButton(
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SubmittedColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SubmittedColors.Cream,
            contentColor = SubmittedColors.DarkGreen
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("application_copy_id_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = SubmittedColors.DarkGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = pt(lang, "Copy", "కాపీ", "कॉपी", "நகலெடு", "ನಕಲಿಸಿ", "Copiar"),
            style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 16.sp),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun HoursEtaPill() {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SubmittedColors.SoftOrange,
        border = BorderStroke(1.dp, SubmittedColors.SoftOrangeBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = SubmittedColors.Orange,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "24–48 hrs",
                style = partnerTextStyle(AppLanguage.EN, 12.sp, FontWeight.Bold, SubmittedColors.Orange, lineHeight = 16.sp),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun AnimatedStatusHero(
    status: PartnerStatus,
    scale: Float,
    ringProgress: Float
) {
    val mainColor = when (status) {
        PartnerStatus.REJECTED -> SubmittedColors.Orange
        PartnerStatus.DISABLED -> SubmittedColors.Muted
        else -> SubmittedColors.DarkGreen
    }
    val icon = when (status) {
        PartnerStatus.REJECTED -> Icons.Rounded.Close
        PartnerStatus.DISABLED -> Icons.Rounded.ErrorOutline
        else -> Icons.Rounded.Check
    }

    // Compact container sized cleanly for mobile; central tick circle is 76.dp (<= 90.dp max)
    Box(
        modifier = Modifier.size(122.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            drawCircle(
                color = mainColor.copy(alpha = 0.05f * ringProgress),
                radius = size.minDimension * 0.49f * ringProgress,
                center = c
            )
            drawCircle(
                color = mainColor.copy(alpha = 0.10f * ringProgress),
                radius = size.minDimension * 0.40f * ringProgress,
                center = c
            )
            drawCircle(
                color = mainColor.copy(alpha = 0.16f * ringProgress),
                radius = size.minDimension * 0.34f * ringProgress,
                center = c
            )
            if (ringProgress > 0.4f) {
                val p = (ringProgress - 0.4f) / 0.6f
                drawCircle(SubmittedColors.Orange.copy(alpha = p), 4.5.dp.toPx(), Offset(size.width * 0.18f, size.height * 0.16f))
                drawCircle(SubmittedColors.DarkGreen.copy(alpha = p), 3.5.dp.toPx(), Offset(size.width * 0.84f, size.height * 0.20f))
                drawCircle(SubmittedColors.Orange.copy(alpha = p), 3.5.dp.toPx(), Offset(size.width * 0.80f, size.height * 0.82f))
                drawCircle(SubmittedColors.DarkGreen.copy(alpha = p), 4.dp.toPx(), Offset(size.width * 0.16f, size.height * 0.78f))
            }
        }

        // Main green tick circle: 76.dp outer (strictly <= 90.dp on mobile)
        Surface(
            shape = CircleShape,
            color = mainColor,
            border = BorderStroke(4.dp, SubmittedColors.White),
            shadowElevation = 5.dp,
            modifier = Modifier
                .size(76.dp)
                .scale(scale)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SubmittedColors.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
    }
}

@Composable
private fun TimelineStepRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    state: StepVisualState,
    showTopLine: Boolean,
    showBottomLine: Boolean,
    lang: AppLanguage
) {
    val rowBg = if (state == StepVisualState.IN_PROGRESS) SubmittedColors.SoftOrange else Color.Transparent
    val circleColor = when (state) {
        StepVisualState.COMPLETED -> SubmittedColors.DarkGreen
        StepVisualState.IN_PROGRESS -> SubmittedColors.White
        StepVisualState.REJECTED -> SubmittedColors.Orange
        StepVisualState.PENDING -> SubmittedColors.PendingBg
    }
    val iconTint = when (state) {
        StepVisualState.COMPLETED -> SubmittedColors.White
        StepVisualState.IN_PROGRESS -> SubmittedColors.Orange
        StepVisualState.REJECTED -> SubmittedColors.White
        StepVisualState.PENDING -> SubmittedColors.Subtle
    }
    val badgeBg = when (state) {
        StepVisualState.COMPLETED -> SubmittedColors.DarkGreen
        StepVisualState.IN_PROGRESS -> SubmittedColors.SoftOrange
        StepVisualState.REJECTED -> SubmittedColors.Orange
        StepVisualState.PENDING -> SubmittedColors.PendingBg
    }
    val badgeFg = when (state) {
        StepVisualState.COMPLETED -> SubmittedColors.White
        StepVisualState.IN_PROGRESS -> SubmittedColors.Orange
        StepVisualState.REJECTED -> SubmittedColors.White
        StepVisualState.PENDING -> SubmittedColors.Muted
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        // Place status badge below text on narrow screens (e.g., 360.dp) or for longer localized badge text
        val stackBadgeBelow = maxWidth < 316.dp || badgeText.length > 13

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Left step icon + connecting line
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(if (stackBadgeBelow) 60.dp else 50.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = size.width / 2f
                    val lineColor = SubmittedColors.DarkGreen.copy(alpha = 0.25f)
                    if (showTopLine) {
                        drawLine(
                            color = if (state == StepVisualState.COMPLETED || state == StepVisualState.IN_PROGRESS) SubmittedColors.DarkGreen else lineColor,
                            start = Offset(x, 0f),
                            end = Offset(x, 8.dp.toPx()),
                            strokeWidth = 3f
                        )
                    }
                    if (showBottomLine) {
                        drawLine(
                            color = if (state == StepVisualState.COMPLETED) SubmittedColors.DarkGreen else lineColor,
                            start = Offset(x, 38.dp.toPx()),
                            end = Offset(x, size.height),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = circleColor,
                    border = if (state == StepVisualState.IN_PROGRESS) BorderStroke(2.dp, SubmittedColors.Orange) else null,
                    shadowElevation = if (state == StepVisualState.IN_PROGRESS) 2.dp else 0.dp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            if (stackBadgeBelow) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 19.sp)
                    )
                    Text(
                        text = subtitle,
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, SubmittedColors.Muted, lineHeight = 17.sp)
                    )
                    Spacer(Modifier.height(2.dp))
                    StepStatusBadge(text = badgeText, bg = badgeBg, fg = badgeFg, lang = lang)
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.DarkGreen, lineHeight = 19.sp)
                    )
                    Text(
                        text = subtitle,
                        style = partnerTextStyle(lang, 12.sp, FontWeight.Medium, SubmittedColors.Muted, lineHeight = 17.sp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    StepStatusBadge(text = badgeText, bg = badgeBg, fg = badgeFg, lang = lang)
                }
            }
        }
    }
}

@Composable
private fun StepStatusBadge(
    text: String,
    bg: Color,
    fg: Color,
    lang: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = partnerTextStyle(lang, 12.sp, FontWeight.Bold, fg, lineHeight = 16.sp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun NextStepRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    lang: AppLanguage
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = SubmittedColors.White.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, SubmittedColors.White.copy(alpha = 0.25f)),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SubmittedColors.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = partnerTextStyle(lang, 14.sp, FontWeight.Bold, SubmittedColors.White, lineHeight = 20.sp)
            )
            Text(
                text = subtitle,
                style = partnerTextStyle(lang, 12.sp, FontWeight.Normal, SubmittedColors.Cream.copy(alpha = 0.9f), lineHeight = 18.sp)
            )
        }
    }
}
