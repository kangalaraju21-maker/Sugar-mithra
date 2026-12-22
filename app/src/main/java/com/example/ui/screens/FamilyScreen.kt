package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BpLogEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SahayamFamilyMember
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.firebase.FamilyLiveSyncRepository
import com.example.firebase.FamilyShareSnapshot
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocalSahayamLang
import com.example.utils.locText
import com.example.utils.pickLangPair
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private val SoftHeaderWave = EmPalette.Primary
private val PremiumGold = Color(0xFFD4AF37)
private val PremiumGoldSoft = Color(0xFFF6E29B)
private val UncheckedGrey = EmPalette.Border
private const val PREF_FAMILY_ACCESS = "sahayam_family_view_access"

@Composable
fun FamilyScreen(
    familyCode: String,
    emergencyCard: EmergencyCardEntity,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    medicines: List<MedicineEntity>,
    currentUserUid: String? = null,
    currentUserEmail: String? = null,
    familyMembers: List<SahayamFamilyMember> = emptyList(),
    onRegenerateCode: () -> Unit,
    onOpenFamilyPlus: () -> Unit = {},
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    val context = LocalContext.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val isCloudSignedIn = !currentUserUid.isNullOrBlank()
    val syncRepo = remember(currentUserUid) {
        if (isCloudSignedIn) FamilyLiveSyncRepository(context.applicationContext) else null
    }

    var enteredCode by remember { mutableStateOf("") }
    var viewingReadOnly by remember { mutableStateOf(false) }
    var watchingRemoteCode by remember { mutableStateOf<String?>(null) }
    var remoteSnapshot by remember { mutableStateOf<FamilyShareSnapshot?>(null) }
    var remoteLoading by remember { mutableStateOf(false) }
    var codeError by remember { mutableStateOf<String?>(null) }
    var syncStatusMsg by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }

    val handleBack: () -> Unit = {
        if (viewingReadOnly) {
            viewingReadOnly = false
        } else {
            onBack()
        }
    }
    BackHandler(onBack = handleBack)

    // Persist view-permission toggle per saved family member offline
    val prefs = remember(context) {
        context.getSharedPreferences(PREF_FAMILY_ACCESS, Context.MODE_PRIVATE)
    }
    val memberAccess = remember(familyMembers) {
        mutableStateMapOf<String, Boolean>().apply {
            familyMembers.forEach { member ->
                put(member.id, prefs.getBoolean("access_${member.id}", true))
            }
        }
    }

    val todayKey = HealthSafetyUtils.todayDateKey()
    val sugar7Days = remember(sugarLogs) { HealthSafetyUtils.filterSugarByDays(sugarLogs, 7).sortedByDescending { it.timestamp } }
    val bp7Days = remember(bpLogs) { HealthSafetyUtils.filterBpByDays(bpLogs, 7).sortedByDescending { it.timestamp } }

    fun syncNowToCloud(codeToUse: String = familyCode) {
        val repo = syncRepo ?: return
        if (isSyncing) return
        scope.launch {
            isSyncing = true
            val result = repo.publishSnapshot(
                shareCode = codeToUse,
                emergencyCard = emergencyCard,
                sugarLogs = sugarLogs,
                bpLogs = bpLogs,
                medicines = medicines
            )
            isSyncing = false
            syncStatusMsg = if (result.isSuccess) {
                locText(lang, en = "Updated in live cloud!", te = "లైవ్ క్లౌడ్‌లో అప్‌డేట్ అయింది!", hi = "लाइव क्लाउड में अपडेट हो गया!", ta = "நேரலை கிளவுடில் புதுப்பிக்கப்பட்டது!", kn = "ಲೈವ್ ಕ್ಲೌಡ್‌ನಲ್ಲಿ ನವೀಕರಿಸಲಾಗಿದೆ!")
            } else {
                locText(lang, en = "Sync failed. Check internet.", te = "సింక్ విఫలమైంది. ఇంటర్నెట్ చెక్ చేయండి.", hi = "सिंक विफल। इंटरनेट जांचें।", ta = "ஒத்திசைவு தோல்வி. இணையத்தை சரிபார்க்கவும்.", kn = "ಸಿಂಕ್ ವಿಫಲವಾಗಿದೆ. ಇಂಟರ್ನೆಟ್ ಪರಿಶೀಲಿಸಿ.")
            }
        }
    }

    LaunchedEffect(currentUserUid, familyCode) {
        if (syncRepo != null) syncNowToCloud(familyCode)
    }

    LaunchedEffect(watchingRemoteCode, currentUserUid) {
        val code = watchingRemoteCode ?: return@LaunchedEffect
        val repo = syncRepo ?: return@LaunchedEffect
        remoteLoading = true
        codeError = null
        repo.observeByShareCode(code)
            .catch {
                remoteLoading = false
                codeError = locText(lang, en = "Could not load data. Check internet.", te = "ఈ కోడ్‌తో డేటా చదవడం కుదరలేదు. ఇంటర్నెట్ చెక్ చేయండి.", hi = "डेटा लोड नहीं हो सका। इंटरनेट जांचें।", ta = "தரவை ஏற்ற முடியவில்லை. இணையத்தை சரிபார்க்கவும்.", kn = "ಡೇಟಾ ಲೋಡ್ ಮಾಡಲಾಗಲಿಲ್ಲ. ಇಂಟರ್ನೆಟ್ ಪರಿಶೀಲಿಸಿ.")
            }
            .collect { snap ->
                remoteLoading = false
                if (snap == null) {
                    remoteSnapshot = null
                    codeError = locText(lang, en = "No live data shared with code $code yet.", te = "ఈ కోడ్ ($code) తో లైవ్ డేటా ఇంకా షేర్ కాలేదు.", hi = "कोड $code के साथ अभी कोई लाइव डेटा साझा नहीं किया गया है।", ta = "குறியீடு $code உடன் நேரலை தரவு இன்னும் பகிரப்படவில்லை.", kn = "ಕೋಡ್ $code ನೊಂದಿಗೆ ಲೈವ್ ಡೇಟಾ ಇನ್ನೂ ಹಂಚಿಕೊಂಡಿಲ್ಲ.")
                } else {
                    remoteSnapshot = snap
                    codeError = null
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("family_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Emerald Header (#0B4F4A) + Overlapping Deep Green Family Plus Banner (tiny gold Premium badge)
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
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
                                onClick = handleBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("family_back_button")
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
                                    text = locText(lang, en = "Family View", te = "కుటుంబం వ్యూ", hi = "परिवार दृश्य", ta = "குடும்ப பார்வை", kn = "ಕುಟುಂಬ ವೀಕ್ಷಣೆ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.White
                                )
                                Text(
                                    text = locText(lang, en = "Share health updates safely", te = "ఆరోగ్య వివరాలను సురక్షితంగా పంచుకోండి", hi = "स्वास्थ्य अपडेट सुरक्षित साझा करें", ta = "ஆரோக்கிய விவரங்களை பாதுகாப்பாகப் பகிரவும்", kn = "ಆರೋಗ್ಯ ವಿವರಗಳನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ಹಂಚಿಕೊಳ್ಳಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = EmPalette.Mint
                                )
                            }

                            IconButton(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        locText(
                                            lang,
                                            en = "Your family can view your health summary using the 6-digit code",
                                            te = "6 అంకెల కోడ్ ద్వారా కుటుంబం మీ ఆరోగ్య వివరాలను చూడవచ్చు",
                                            hi = "आपका परिवार 6 अंकों के कोड से आपका स्वास्थ्य सारांश देख सकता है",
                                            ta = "6 இலக்க குறியீடு மூலம் குடும்பம் உங்கள் சுகாதார விவரங்களைப் பார்க்கலாம்",
                                            kn = "6 ಅಂಕಿಗಳ ಕೋಡ್ ಮೂಲಕ ಕುಟುಂಬವು ನಿಮ್ಮ ಆರೋಗ್ಯ ವಿವರಗಳನ್ನು ನೋಡಬಹುದು"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Family View Info",
                                    tint = EmPalette.Mint,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }
                    }

                    // Luxury Deep Green Family Plus Card with tiny Gold PREMIUM badge
                    Surface(
                        onClick = onOpenFamilyPlus,
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.Deep,
                        border = BorderStroke(1.dp, EmPalette.Primary),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 114.dp)
                            .testTag("family_plus_banner_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(EmPalette.Deep, Color(0xFF1A6B3A), EmPalette.Deep)
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmPalette.White,
                                        border = BorderStroke(1.5.dp, PremiumGoldSoft),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_premium_crown_icon_1797933539328),
                                            contentDescription = "Family Plus",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = locText(lang, en = "Family Plus", te = "ఫ్యామిలీ ప్లస్", hi = "फैमिली प्लस", ta = "ஃபேமிலி பிளஸ்", kn = "ಫ್ಯಾಮಿಲಿ ಪ್ಲಸ್"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = EmPalette.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = locText(
                                                lang,
                                                en = "Live sync & member permission controls",
                                                te = "లైవ్ సింక్ & సభ్యుల అనుమతితో సురక్షితంగా",
                                                hi = "लाइव सिंक और सदस्य अनुमति नियंत्रण",
                                                ta = "நேரலை ஒத்திசைவு & அனுமதி கட்டுப்பாடு",
                                                kn = "ಲೈವ್ ಸಿಂಕ್ & ಸದಸ್ಯರ ಅನುಮತಿ ನಿಯಂತ್ರಣ"
                                            ),
                                            fontFamily = fontFamily,
                                            fontSize = 11.5.sp,
                                            color = EmPalette.Mint,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Tiny gold PREMIUM badge only
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = PremiumGold.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.8f))
                                    ) {
                                        Text(
                                            text = locText(lang, en = "PREMIUM", te = "ప్రీమియం", hi = "प्रीमियम", ta = "பிரீமியம்", kn = "ಪ್ರೀಮಿಯಂ"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                            color = PremiumGoldSoft,
                                            letterSpacing = 0.6.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = EmPalette.Mint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!viewingReadOnly) {
                // 2. My Code White Card (Mint box 214 842 + Deep Green Share + Copy & New Code white buttons)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmPalette.IconYellow,
                                border = BorderStroke(1.5.dp, EmPalette.Border),
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(62.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_health_shield_1797913273586),
                                    contentDescription = "Family Share Shield",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = locText(lang, en = "My Code", te = "నా కోడ్", hi = "मेरा कोड", ta = "என் குறியீடு", kn = "ನನ್ನ ಕೋಡ್"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Ink
                                )
                                Text(
                                    text = locText(lang, en = "Share this code with your family", te = "ఈ కోడ్‌ను మీ కుటుంబంతో పంచుకోండి", hi = "यह कोड अपने परिवार के साथ साझा करें", ta = "இந்த குறியீட்டை உங்கள் குடும்பத்துடன் பகிரவும்", kn = "ಈ ಕೋಡ್ ಅನ್ನು ನಿಮ್ಮ ಕುಟುಂಬದೊಂದಿಗೆ ಹಂಚಿಕೊಳ್ಳಿ"),
                                    fontFamily = fontFamily,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Muted
                                )
                            }

                            // Big Mint Code Box with dashed emerald outline
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(EmPalette.CardCream)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    drawRoundRect(
                                        color = EmPalette.Deep.copy(alpha = 0.35f),
                                        style = Stroke(
                                            width = 3f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                        ),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(42f, 42f)
                                    )
                                }
                                Text(
                                    text = familyCode.chunked(3).joinToString(" "),
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 38.sp,
                                    letterSpacing = 6.sp,
                                    color = EmPalette.Deep,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .padding(vertical = 16.dp)
                                        .testTag("family_my_code_text")
                                )
                            }

                            // Share Code — Orange main action button
                            Button(
                                onClick = {
                                    val fallbackName = locText(lang, en = "My Health", te = "నా ఆరోగ్యం", hi = "मेरा स्वास्थ्य", ta = "என் ஆரோக்கியம்", kn = "ನನ್ನ ಆರೋಗ್ಯ")
                                    val name = emergencyCard.name.ifBlank { fallbackName }
                                    val msg = locText(
                                        lang,
                                        en = "VelaCare Family Code ($name): $familyCode\nUse this code in VelaCare Family View to see my sugar, BP, and medicine summary.",
                                        te = "VelaCare కుటుంబ కోడ్ ($name): $familyCode\nఈ కోడ్ ఉపయోగించి నా షుగర్, బీపీ మరియు మందుల వివరాలు చూడవచ్చు.",
                                        hi = "VelaCare परिवार कोड ($name): $familyCode\nमेरा शुगर, बीपी और दवाइयों का विवरण देखने के लिए इस कोड का उपयोग करें।",
                                        ta = "VelaCare குடும்ப குறியீடு ($name): $familyCode\nஎன் சர்க்கரை, பிபி மற்றும் மருந்து விவரங்களைப் பார்க்க இந்த குறியீட்டைப் பயன்படுத்தவும்.",
                                        kn = "VelaCare ಕುಟುಂಬ ಕೋಡ್ ($name): $familyCode\nನನ್ನ ಶುಗರ್, ಬಿಪಿ ಮತ್ತು ಔಷಧಿ ವಿವರಗಳನ್ನು ನೋಡಲು ಈ ಕೋಡ್ ಬಳಸಿ."
                                    )
                                    DateCalcUtils.shareOnWhatsApp(context, msg)
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("family_share_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = EmPalette.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = locText(lang, en = "Share Code", te = "కోడ్ షేర్ చేయండి", hi = "कोड शेयर करें", ta = "குறியீட்டைப் பகிர்", kn = "ಕೋಡ್ ಹಂಚಿಕೊಳ್ಳಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = EmPalette.White
                                )
                            }

                            // Side-by-side Copy & New Code White Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(familyCode))
                                        Toast.makeText(
                                            context,
                                            locText(lang, en = "Code copied: $familyCode", te = "కోడ్ కాపీ అయింది: $familyCode", hi = "कोड कॉपी हुआ: $familyCode", ta = "குறியீடு நகலெடுக்கப்பட்டது: $familyCode", kn = "ಕೋಡ್ ನಕಲಿಸಲಾಗಿದೆ: $familyCode"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                    border = BorderStroke(1.5.dp, EmPalette.Deep),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("family_copy_code_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = locText(lang, en = "Copy", te = "కాపీ", hi = "कॉपी", ta = "நகல்", kn = "ನಕಲಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = EmPalette.Deep
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val oldCode = familyCode
                                        onRegenerateCode()
                                        if (syncRepo != null) {
                                            scope.launch { syncRepo.deleteShare(oldCode) }
                                        }
                                        Toast.makeText(
                                            context,
                                            locText(lang, en = "New code created", te = "కొత్త కోడ్ సిద్ధమైంది", hi = "नया कोड बन गया", ta = "புதிய குறியீடு உருவாக்கப்பட்டது", kn = "ಹೊಸ ಕೋಡ್ ಸಿದ್ಧವಾಗಿದೆ"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                    border = BorderStroke(1.5.dp, EmPalette.Deep),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("family_new_code_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "New Code",
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = locText(lang, en = "New", te = "కొత్త కోడ్", hi = "नया", ta = "புதியது", kn = "ಹೊಸದು"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                            }

                            if (isCloudSignedIn) {
                                Button(
                                    onClick = { syncNowToCloud(familyCode) },
                                    enabled = !isSyncing,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("family_sync_now_button")
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            color = EmPalette.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(Icons.Rounded.CloudUpload, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = locText(lang, en = "Sync Now", te = "ఇప్పుడే సింక్ చేయండి", hi = "अभी सिंक करें", ta = "இப்போது ஒத்திசை", kn = "ಈಗ ಸಿಂಕ್ ಮಾಡಿ"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = locText(lang, en = "Change your code anytime • Secure", te = "మీ కోడ్ ఎప్పుడైనా మార్చుకోవచ్చు • సురక్షితం", hi = "अपना कोड कभी भी बदलें • सुरक्षित", ta = "எப்போதும் குறியீட்டை மாற்றலாம் • பாதுகாப்பானது", kn = "ನಿಮ್ಮ ಕೋಡ್ ಯಾವಾಗ ಬೇಕಾದರೂ ಬದಲಿಸಿ • ಸುರಕ್ಷಿತ"),
                                    fontFamily = fontFamily,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Muted
                                )
                            }
                        }
                    }
                }

                // 3. Family Members List Card with Green View Permission Toggle ON/OFF
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmPalette.Mint,
                                        border = BorderStroke(1.dp, EmPalette.Border),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_family_group_icon_1797933515877),
                                            contentDescription = "Family Members",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = locText(lang, en = "Family Members", te = "కుటుంబ సభ్యులు", hi = "परिवार के सदस्य", ta = "குடும்ப உறுப்பினர்கள்", kn = "ಕುಟುಂಬ ಸದಸ್ಯರು"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = locText(lang, en = "Choose who can view your health", te = "మీ ఆరోగ్యాన్ని ఎవరు చూడగలరో ఎంచుకోండి", hi = "चुनें कि कौन आपका स्वास्थ्य देख सकता है", ta = "யார் பார்க்கலாம் என்பதைத் தேர்வுசெய்யவும்", kn = "ನಿಮ್ಮ ಆರೋಗ್ಯವನ್ನು ಯಾರು ನೋಡಬಹುದು ಆಯ್ಕೆಮಾಡಿ"),
                                            fontFamily = fontFamily,
                                            fontSize = 11.5.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmPalette.Mint
                                ) {
                                    Text(
                                        text = locText(lang, en = "${familyMembers.size} members", te = "${familyMembers.size} సభ్యులు", hi = "${familyMembers.size} सदस्य", ta = "${familyMembers.size} பேர்", kn = "${familyMembers.size} ಸದಸ್ಯರು"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (familyMembers.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.MintBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = locText(
                                            lang,
                                            en = "Add family members in Profile to manage access.",
                                            te = "ప్రొఫైల్ పేజీలో కుటుంబ సభ్యులను చేర్చితే ఇక్కడ కనిపిస్తారు.",
                                            hi = "एक्सेस प्रबंधित करने के लिए प्रोफ़ाइल में परिवार के सदस्य जोड़ें।",
                                            ta = "அணுகலை நிர்வகிக்க சுயவிவரத்தில் குடும்ப உறுப்பினர்களைச் சேர்க்கவும்.",
                                            kn = "ಪ್ರವೇಶ ನಿರ್ವಹಿಸಲು ಪ್ರೊಫೈಲ್‌ನಲ್ಲಿ ಕುಟುಂಬ ಸದಸ್ಯರನ್ನು ಸೇರಿಸಿ."
                                        ),
                                        fontFamily = fontFamily,
                                        fontSize = 13.sp,
                                        color = EmPalette.Muted,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                familyMembers.forEachIndexed { idx, member ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = EmPalette.Border.copy(alpha = 0.7f))
                                    }
                                    val allowed = memberAccess[member.id] ?: true
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(EmPalette.IconYellow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = member.name.trim().firstOrNull()?.uppercase() ?: "?",
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = EmPalette.Deep
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = member.name,
                                                    fontFamily = fontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = EmPalette.Ink
                                                )
                                                Text(
                                                    text = "${member.relation} • ${if (allowed) locText(lang, en = "Can view", te = "చూడగలరు", hi = "देख सकते हैं", ta = "பார்க்கலாம்", kn = "ನೋಡಬಹುದು") else locText(lang, en = "Off", te = "ఆఫ్‌లో ఉంది", hi = "बंद", ta = "முடக்கம்", kn = "ಆಫ್")}",
                                                    fontFamily = fontFamily,
                                                    fontSize = 12.sp,
                                                    color = if (allowed) EmPalette.Primary else EmPalette.Muted
                                                )
                                            }
                                        }

                                        Switch(
                                            checked = allowed,
                                            onCheckedChange = { checked ->
                                                memberAccess[member.id] = checked
                                                prefs.edit().putBoolean("access_${member.id}", checked).apply()
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = EmPalette.White,
                                                checkedTrackColor = EmPalette.Primary,
                                                checkedBorderColor = EmPalette.Primary,
                                                uncheckedThumbColor = EmPalette.White,
                                                uncheckedTrackColor = UncheckedGrey,
                                                uncheckedBorderColor = UncheckedGrey
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Enter Another Member's 6-Digit Code Card (6 boxes + View with Code button)
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.Mint,
                                    border = BorderStroke(1.dp, EmPalette.Border),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_lock_pin_icon_1797933539198),
                                        contentDescription = "Family Code Lock",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column {
                                    Text(
                                        text = locText(lang, en = "Enter Family Code", te = "కుటుంబ కోడ్ నమోదు", hi = "परिवार कोड दर्ज करें", ta = "குடும்ப குறியீட்டை உள்ளிடவும்", kn = "ಕುಟುಂಬ ಕೋಡ್ ನಮೂದಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = locText(lang, en = "Enter 6-digit code to view summary", te = "సారాంశం చూడటానికి 6 అంకెల కోడ్ నమోదు చేయండి", hi = "सारांश देखने के लिए 6 अंकों का कोड दर्ज करें", ta = "சுருக்கத்தைக் காண 6 இலக்க குறியீட்டை உள்ளிடவும்", kn = "ಸಾರಾಂಶ ನೋಡಲು 6 ಅಂಕಿಗಳ ಕೋಡ್ ನಮೂದಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontSize = 12.sp,
                                        color = EmPalette.Muted
                                    )
                                }
                            }

                            // 6 Digit Boxes overlayed by real BasicTextField
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (i in 0 until 6) {
                                        val char = enteredCode.getOrNull(i)?.toString()
                                        val active = i == enteredCode.length && enteredCode.length < 6
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (char != null) EmPalette.MintBg else EmPalette.White,
                                            border = BorderStroke(
                                                width = if (active) 2.dp else 1.2.dp,
                                                color = if (active) EmPalette.Primary else EmPalette.Border
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (char != null) {
                                                    Text(
                                                        text = char,
                                                        fontFamily = JakartaFont,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 20.sp,
                                                        color = EmPalette.Deep
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(EmPalette.Border)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Transparent interactive input capturing digits directly
                                BasicTextField(
                                    value = enteredCode,
                                    onValueChange = { raw ->
                                        enteredCode = raw.filter { it.isDigit() }.take(6)
                                        codeError = null
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.Transparent),
                                    modifier = Modifier
                                        .matchParentSize()
                                        .testTag("family_enter_code_input")
                                )
                            }

                            if (!codeError.isNullOrBlank()) {
                                Text(
                                    text = codeError.orEmpty(),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = EmPalette.AlertRed
                                )
                            }

                            val ready = enteredCode.length == 6
                            Button(
                                onClick = {
                                    when {
                                        enteredCode.length != 6 -> {
                                            codeError = locText(lang, en = "Enter a 6-digit code", te = "6 అంకెల కోడ్ నమోదు చేయండి", hi = "6 अंकों का कोड दर्ज करें", ta = "6 இலக்க குறியீட்டை உள்ளிடவும்", kn = "6 ಅಂಕಿಗಳ ಕೋಡ್ ನಮೂದಿಸಿ")
                                        }
                                        isCloudSignedIn && enteredCode != familyCode -> {
                                            watchingRemoteCode = enteredCode
                                            remoteSnapshot = null
                                            viewingReadOnly = true
                                            codeError = null
                                        }
                                        enteredCode == familyCode -> {
                                            watchingRemoteCode = null
                                            remoteSnapshot = null
                                            viewingReadOnly = true
                                            codeError = null
                                        }
                                        else -> {
                                            codeError = locText(lang, en = "Sign in with Google below to view another person's code.", te = "ఇతరుల కోడ్ చూడటానికి క్రింది కార్డులో Google సైన్ ఇన్ చేయండి.", hi = "दूसरों का कोड देखने के लिए नीचे Google से साइन इन करें।", ta = "மற்றவரின் குறியீட்டைப் பார்க்க கீழே Google உள்நுழையவும்.", kn = "ಇತರರ ಕೋಡ್ ನೋಡಲು ಕೆಳಗೆ Google ಸೈನ್ ಇನ್ ಮಾಡಿ.")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ready) EmPalette.Orange else EmPalette.Mint,
                                    contentColor = if (ready) EmPalette.White else EmPalette.Deep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("family_open_view_button")
                            ) {
                                Text(
                                    text = locText(lang, en = "View with Code", te = "కోడ్ తో చూడండి", hi = "कोड से देखें", ta = "குறியீட்டுடன் பார்", kn = "ಕೋಡ್ ಮೂಲಕ ನೋಡಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // READ-ONLY FAMILY VIEW MODE (Pure Emerald/Mint/White cards)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.2.dp, EmPalette.Primary),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("family_readonly_summary")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val activeRemote = if (watchingRemoteCode != null) remoteSnapshot else null
                            if (watchingRemoteCode != null && remoteLoading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = EmPalette.Primary, strokeWidth = 2.5.dp)
                                    Text(
                                        text = locText(lang, en = "Loading live data...", te = "లైవ్ వివరాలు వస్తున్నాయి...", hi = "लाइव डेटा लोड हो रहा है...", ta = "நேரலை தரவு ஏற்றப்படுகிறது...", kn = "ಲೈವ್ ಡೇಟಾ ಲೋಡ್ ಆಗುತ್ತಿದೆ..."),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                            } else if (watchingRemoteCode != null && activeRemote == null) {
                                Text(
                                    text = codeError ?: locText(lang, en = "No live data found for this code.", te = "ఈ కోడ్‌తో లైవ్ డేటా కనపడలేదు.", hi = "इस कोड के लिए कोई लाइव डेटा नहीं मिला।", ta = "இந்த குறியீட்டிற்கு நேரலை தரவு இல்லை.", kn = "ಈ ಕೋಡ್‌ಗೆ ಲೈವ್ ಡೇಟಾ ಸಿಗಲಿಲ್ಲ."),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.AlertRed
                                )
                            } else if (activeRemote != null) {
                                val fallbackMember = locText(lang, en = "Family Member", te = "కుటుంబ సభ్యుడు", hi = "परिवार सदस्य", ta = "குடும்ப உறுப்பினர்", kn = "ಕುಟುಂಬ ಸದಸ್ಯ")
                                Text(
                                    text = "${activeRemote.patientName.ifBlank { fallbackMember }} — ${locText(lang, en = "Live Summary", te = "లైవ్ సారాంశం", hi = "लाइव सारांश", ta = "நேரலை சுருக்கம்", kn = "ಲೈವ್ ಸಾರಾಂಶ")}",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Deep
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    SummaryVitalTile(locText(lang, en = "Latest Sugar", te = "చివరి షుగర్", hi = "अंतिम शुगर", ta = "கடைசி சர்க்கரை", kn = "ಕೊನೆಯ ಶುಗರ್"), activeRemote.latestSugar, activeRemote.latestSugarDate, fontFamily, Modifier.weight(1f), bgColor = EmPalette.Mint)
                                    SummaryVitalTile(locText(lang, en = "Latest BP", te = "చివరి బీపీ", hi = "अंतिम बीपी", ta = "கடைசி பிபி", kn = "ಕೊನೆಯ ಬಿಪಿ"), activeRemote.latestBp, activeRemote.latestBpDate, fontFamily, Modifier.weight(1f), bgColor = EmPalette.CardCream)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.MintBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = locText(
                                            lang,
                                            en = "Today's medicines: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} taken",
                                            te = "ఈరోజు మందులు: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} తీసుకున్నారు",
                                            hi = "आज की दवाइयाँ: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} ली गईं",
                                            ta = "இன்றைய மருந்துகள்: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} எடுக்கப்பட்டது",
                                            kn = "ಇಂದಿನ ಔಷಧಿಗಳು: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} ತೆಗೆದುಕೊಂಡಿದ್ದಾರೆ"
                                        ),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                if (activeRemote.emergencyPhone.isNotBlank()) {
                                    Button(
                                        onClick = { HealthSafetyUtils.dialPhone(context, activeRemote.emergencyPhone) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                                    ) {
                                        Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(locText(lang, en = "Call", te = "కాల్ చేయండి", hi = "कॉल करें", ta = "அழைக்கவும்", kn = "ಕರೆ ಮಾಡಿ"), fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                val fallbackMember = locText(lang, en = "Family Member", te = "కుటుంబ సభ్యుడు", hi = "परिवार सदस्य", ta = "குடும்ப உறுப்பினர்", kn = "ಕುಟುಂಬ ಸದಸ್ಯ")
                                val noEntry = locText(lang, en = "No entry", te = "నమోదు లేదు", hi = "कोई प्रविष्टि नहीं", ta = "பதிவு இல்லை", kn = "ದಾಖಲೆ ಇಲ್ಲ")
                                Text(
                                    text = "${emergencyCard.name.ifBlank { fallbackMember }} — ${locText(lang, en = "Health Summary", te = "ఆరోగ్య సారాంశం", hi = "स्वास्थ्य सारांश", ta = "சுகாதார சுருக்கம்", kn = "ಆರೋಗ್ಯ ಸಾರಾಂಶ")}",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Deep
                                )
                                val lastSugar = sugarLogs.firstOrNull()
                                val lastBp = bpLogs.firstOrNull()
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    SummaryVitalTile(
                                        locText(lang, en = "Latest Sugar", te = "చివరి షుగర్", hi = "अंतिम शुगर", ta = "கடைசி சர்க்கரை", kn = "ಕೊನೆಯ ಶುಗರ್"),
                                        lastSugar?.let { "${it.value} mg/dL" } ?: "--",
                                        lastSugar?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: noEntry,
                                        fontFamily,
                                        Modifier.weight(1f),
                                        bgColor = EmPalette.Mint
                                    )
                                    SummaryVitalTile(
                                        locText(lang, en = "Latest BP", te = "చివరి బీపీ", hi = "अंतिम बीपी", ta = "கடைசி பிபி", kn = "ಕೊನೆಯ ಬಿಪಿ"),
                                        lastBp?.let { "${it.systolic}/${it.diastolic}" } ?: "--/--",
                                        lastBp?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: noEntry,
                                        fontFamily,
                                        Modifier.weight(1f),
                                        bgColor = EmPalette.CardCream
                                    )
                                }

                                HorizontalDivider(color = EmPalette.Border)
                                Text(
                                    text = locText(lang, en = "Today's Medicines", te = "ఈరోజు మందులు", hi = "आज की दवाइयाँ", ta = "இன்றைய மருந்துகள்", kn = "ಇಂದಿನ ಔಷಧಿಗಳು"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = EmPalette.Deep
                                )
                                medicines.forEach { med ->
                                    val taken = med.lastTakenDate == todayKey
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.MintBg, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(med.name, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Ink)
                                            Text("${med.dose} • ${med.timeLabel}", fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                                        }
                                        Text(
                                            text = if (taken) {
                                                locText(lang, en = "✓ Taken", te = "✓ తీసుకున్నారు", hi = "✓ लिया", ta = "✓ எடுக்கப்பட்டது", kn = "✓ ತೆಗೆದುಕೊಂಡಿದೆ")
                                            } else {
                                                locText(lang, en = "Pending", te = "పెండింగ్", hi = "बाकी", ta = "நிலுவை", kn = "ಬಾಕಿ")
                                            },
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (taken) EmPalette.Primary else EmPalette.Muted
                                        )
                                    }
                                }

                                if (sugar7Days.isNotEmpty() || bp7Days.isNotEmpty()) {
                                    HorizontalDivider(color = EmPalette.Border)
                                    Text(
                                        text = locText(lang, en = "Last 7 Days", te = "చివరి 7 రోజుల నమోదులు", hi = "पिछले 7 दिन", ta = "கடந்த 7 நாட்கள்", kn = "ಕಳೆದ 7 ದಿನಗಳು"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = EmPalette.Deep
                                    )
                                    sugar7Days.take(5).forEach { e ->
                                        val mealType = SugarMealType.fromCode(e.mealType)
                                        val meal = pickLangPair(lang, en = mealType.labelEn, te = mealType.labelTe)
                                        Text(
                                            text = "${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.value} mg/dL ($meal)",
                                            fontFamily = fontFamily,
                                            fontSize = 13.5.sp,
                                            color = EmPalette.Ink
                                        )
                                    }
                                    bp7Days.take(5).forEach { e ->
                                        Text(
                                            text = "${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.systolic}/${e.diastolic} mmHg",
                                            fontFamily = JakartaFont,
                                            fontSize = 13.5.sp,
                                            color = EmPalette.Ink
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    viewingReadOnly = false
                                    watchingRemoteCode = null
                                    remoteSnapshot = null
                                },
                                border = BorderStroke(1.2.dp, EmPalette.Primary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                            ) {
                                Text(
                                    text = locText(lang, en = "Exit Family View", te = "వెనుకకు", hi = "बाहर निकलें", ta = "வெளியேறு", kn = "ಹಿಂದೆ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                }
            }

            // 5. Compact Mint Google Sign-In / Cloud Status Card at Bottom
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.Mint,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmPalette.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCloudSignedIn) {
                                    syncStatusMsg ?: locText(lang, en = "Live cloud sync is ready", te = "లైవ్ సింక్ సిద్ధంగా ఉంది", hi = "लाइव सिंक तैयार है", ta = "நேரலை ஒத்திசைவு தயார்", kn = "ಲೈವ್ ಸಿಂಕ್ ಸಿದ್ಧವಾಗಿದೆ")
                                } else {
                                    locText(lang, en = "Offline Mode", te = "ఆఫ్‌లైన్ మోడ్", hi = "ऑफ़लाइन मोड", ta = "ஆஃப்லைன் பயன்முறை", kn = "ಆಫ್‌ಲೈನ್ ಮೋಡ್")
                                },
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = if (isCloudSignedIn) {
                                    currentUserEmail.orEmpty()
                                } else {
                                    locText(
                                        lang,
                                        en = "Sign in with Google in Settings for backup & live sync",
                                        te = "బ్యాకప్ & లైవ్ సింక్ కోసం సెట్టింగ్స్‌లో Google సైన్ ఇన్ చేయండి",
                                        hi = "बैकअप और लाइव सिंक के लिए सेटिंग्स में Google साइन इन करें",
                                        ta = "காப்புப்பிரதி & நேரலை ஒத்திசைவுக்கு அமைப்புகளில் Google உள்நுழையவும்",
                                        kn = "ಬ್ಯಾಕಪ್ & ಲೈವ್ ಸಿಂಕ್‌ಗಾಗಿ ಸೆಟ್ಟಿಂಗ್‌ಗಳಲ್ಲಿ Google ಸೈನ್ ಇನ್ ಮಾಡಿ"
                                    )
                                },
                                fontFamily = fontFamily,
                                fontSize = 11.5.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }
            }
        }

        // Persistent Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.PROFILE,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun SummaryVitalTile(
    label: String,
    value: String,
    date: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier,
    bgColor: Color = EmPalette.Mint
) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmPalette.Deep)
        Text(value, fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = EmPalette.Ink, textAlign = TextAlign.Center)
        Text(date, fontFamily = fontFamily, fontSize = 11.5.sp, color = EmPalette.Muted)
    }
}
