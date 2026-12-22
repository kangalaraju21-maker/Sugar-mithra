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
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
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
                "లైవ్ క్లౌడ్‌లో అప్‌డేట్ అయింది!"
            } else {
                "సింక్ విఫలమైంది. ఇంటర్నెట్ చెక్ చేయండి."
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
                codeError = "ఈ కోడ్‌తో డేటా చదవడం కుదరలేదు. ఇంటర్నెట్ చెక్ చేయండి."
            }
            .collect { snap ->
                remoteLoading = false
                if (snap == null) {
                    remoteSnapshot = null
                    codeError = "ఈ కోడ్ ($code) తో లైవ్ డేటా ఇంకా షేర్ కాలేదు."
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
                                    text = "కుటుంబం వ్యూ",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.White
                                )
                                Text(
                                    text = "Family Remote View",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = EmPalette.Mint
                                )
                            }

                            IconButton(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "6 అంకెల కోడ్ ద్వారా కుటుంబం మీ ఆరోగ్య వివరాలను చూడవచ్చు",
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
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(EmPalette.White.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = PremiumGoldSoft,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "ఫ్యామిలీ ప్లస్ Family Plus",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = EmPalette.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "లైవ్ సింక్ & సభ్యుల అనుమతితో సురక్షితంగా",
                                            fontFamily = NotoTeluguFont,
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
                                            text = "PREMIUM",
                                            fontFamily = JakartaFont,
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
                                    text = "నా కోడ్ / My Code",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Ink
                                )
                                Text(
                                    text = "ఈ కోడ్‌ను మీ కుటుంబంతో పంచుకోండి",
                                    fontFamily = NotoTeluguFont,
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

                            // Share Code — Deep Green #0B4F4A
                            Button(
                                onClick = {
                                    val name = emergencyCard.name.ifBlank { "నా ఆరోగ్యం" }
                                    val msg = "సహాయం / Sahayam కుటుంబ కోడ్ ($name): $familyCode\nఈ కోడ్ ఉపయోగించి నా షుగర్, బీపీ మరియు మందుల వివరాలు చూడవచ్చు.\nUse this code in Sahayam Family View."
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
                                    text = "కోడ్ షేర్ చేయండి / Share Code",
                                    fontFamily = NotoTeluguFont,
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
                                            "కోడ్ కాపీ అయింది: $familyCode",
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
                                        text = "కాపీ / Copy",
                                        fontFamily = NotoTeluguFont,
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
                                            "కొత్త కోడ్ సిద్ధమైంది / New code created",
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
                                        text = "కొత్త కోడ్ / New",
                                        fontFamily = NotoTeluguFont,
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
                                            text = "Live Sync చేయండి / Sync Now",
                                            fontFamily = NotoTeluguFont,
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
                                    text = "మీ కోడ్ ఎప్పుడైనా మార్చుకోవచ్చు • సురక్షితం",
                                    fontFamily = NotoTeluguFont,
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
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "కుటుంబ సభ్యులు / Family Members",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = "మీ ఆరోగ్యాన్ని ఎవరు చూడగలరో ఎంచుకోండి",
                                            fontFamily = NotoTeluguFont,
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
                                        text = "${familyMembers.size} సభ్యులు",
                                        fontFamily = NotoTeluguFont,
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
                                        text = "ప్రొఫైల్ పేజీలో కుటుంబ సభ్యులను చేర్చితే ఇక్కడ కనిపిస్తారు.\nAdd family members in Profile to manage access.",
                                        fontFamily = NotoTeluguFont,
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
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = EmPalette.Ink
                                                )
                                                Text(
                                                    text = "${member.relation} • ${if (allowed) "చూడగలరు" else "ఆఫ్‌లో ఉంది"}",
                                                    fontFamily = NotoTeluguFont,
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
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EmPalette.Mint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "కుటుంబ కోడ్ నమోదు (Read-Only)",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = "Enter 6-digit code to view summary",
                                        fontFamily = JakartaFont,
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
                                    fontFamily = NotoTeluguFont,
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
                                            codeError = "6 అంకెల కోడ్ నమోదు చేయండి / Enter 6 digits"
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
                                            codeError = "ఇతరుల కోడ్ చూడటానికి క్రింది కార్డులో Google సైన్ ఇన్ చేయండి."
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
                                    text = "కోడ్ తో చూడండి / View with Code",
                                    fontFamily = NotoTeluguFont,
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
                                        text = "లైవ్ వివరాలు వస్తున్నాయి... / Loading live data",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                            } else if (watchingRemoteCode != null && activeRemote == null) {
                                Text(
                                    text = codeError ?: "ఈ కోడ్‌తో లైవ్ డేటా కనపడలేదు.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.AlertRed
                                )
                            } else if (activeRemote != null) {
                                Text(
                                    text = "${activeRemote.patientName.ifBlank { "కుటుంబ సభ్యుడు" }} — Live సారాంశం",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Deep
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    SummaryVitalTile("చివరి షుగర్", activeRemote.latestSugar, activeRemote.latestSugarDate, Modifier.weight(1f), bgColor = EmPalette.Mint)
                                    SummaryVitalTile("చివరి బీపీ", activeRemote.latestBp, activeRemote.latestBpDate, Modifier.weight(1f), bgColor = EmPalette.CardCream)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.MintBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "ఈరోజు మందులు: ${activeRemote.medsTakenCount}/${activeRemote.medsTotalCount} తీసుకున్నారు",
                                        fontFamily = NotoTeluguFont,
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
                                        Text("కాల్ చేయండి / Call", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Text(
                                    text = "${emergencyCard.name.ifBlank { "కుటుంబ సభ్యుడు" }} — ఆరోగ్య సారాంశం",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = EmPalette.Deep
                                )
                                val lastSugar = sugarLogs.firstOrNull()
                                val lastBp = bpLogs.firstOrNull()
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    SummaryVitalTile(
                                        "చివరి షుగర్",
                                        lastSugar?.let { "${it.value} mg/dL" } ?: "--",
                                        lastSugar?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: "No entry",
                                        Modifier.weight(1f),
                                        bgColor = EmPalette.Mint
                                    )
                                    SummaryVitalTile(
                                        "చివరి బీపీ",
                                        lastBp?.let { "${it.systolic}/${it.diastolic}" } ?: "--/--",
                                        lastBp?.let { HealthSafetyUtils.formatShortDate(it.timestamp) } ?: "No entry",
                                        Modifier.weight(1f),
                                        bgColor = EmPalette.CardCream
                                    )
                                }

                                HorizontalDivider(color = EmPalette.Border)
                                Text(
                                    text = "ఈరోజు మందులు / Today Medicines",
                                    fontFamily = NotoTeluguFont,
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
                                            Text(med.name, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Ink)
                                            Text("${med.dose} • ${med.timeLabel}", fontFamily = JakartaFont, fontSize = 12.sp, color = EmPalette.Muted)
                                        }
                                        Text(
                                            text = if (taken) "✓ Taken" else "Pending",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (taken) EmPalette.Primary else EmPalette.Muted
                                        )
                                    }
                                }

                                if (sugar7Days.isNotEmpty() || bp7Days.isNotEmpty()) {
                                    HorizontalDivider(color = EmPalette.Border)
                                    Text(
                                        text = "చివరి 7 రోజుల నమోదులు / Last 7 Days",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = EmPalette.Deep
                                    )
                                    sugar7Days.take(5).forEach { e ->
                                        val meal = SugarMealType.fromCode(e.mealType).labelTe
                                        Text(
                                            text = "${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.value} mg/dL ($meal)",
                                            fontFamily = NotoTeluguFont,
                                            fontSize = 13.5.sp,
                                            color = EmPalette.Ink
                                        )
                                    }
                                    bp7Days.take(5).forEach { e ->
                                        Text(
                                            text = "${HealthSafetyUtils.formatDateTime(e.timestamp)} — ${e.systolic}/${e.diastolic} mmHg",
                                            fontFamily = NotoTeluguFont,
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
                                    text = "వెనుకకు / Exit Family View",
                                    fontFamily = NotoTeluguFont,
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
                                    syncStatusMsg ?: "Firebase Live Sync సిద్ధంగా ఉంది"
                                } else {
                                    "ఆఫ్‌లైన్ మోడ్ / Offline Mode"
                                },
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = if (isCloudSignedIn) {
                                    currentUserEmail.orEmpty()
                                } else {
                                    "బ్యాకప్ & లైవ్ సింక్ కోసం సెట్టింగ్స్‌లో Google సైన్ ఇన్ చేయండి"
                                },
                                fontFamily = NotoTeluguFont,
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
    modifier: Modifier = Modifier,
    bgColor: Color = EmPalette.Mint
) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmPalette.Deep)
        Text(value, fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = EmPalette.Ink, textAlign = TextAlign.Center)
        Text(date, fontFamily = JakartaFont, fontSize = 11.5.sp, color = EmPalette.Muted)
    }
}
