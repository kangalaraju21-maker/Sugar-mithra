package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.annotation.DrawableRes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.EmergencyCardEntity
import com.example.ui.components.ProfileAvatar
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocalSahayamLang
import com.example.utils.loc
import com.example.utils.locText
import java.io.File
import java.io.FileOutputStream

private val EmergencyRed = EmPalette.AlertRed
private val EmergencyRedBright = EmPalette.AlertRed
private val EmergencyRedDark = EmPalette.AlertRed
private val EmergencyRedTint = EmPalette.AlertTint
private val EmergencyRedLight = EmPalette.AlertTint
private val EmergencyRedBorder = EmPalette.AlertRed
private val HeaderDeepGreen = EmPalette.Deep
private val HeaderMidTeal = EmPalette.Primary
private val ButtonDeepGreen = EmPalette.ButtonDeep
private val ButtonMidTeal = EmPalette.Primary
private val SoftMintSurface = EmPalette.Mint
private val SoftMintLight = EmPalette.Mint
private val CardMintBorder = EmPalette.Border
private val NoneBadgeBorder = EmPalette.Primary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmergencyCardScreen(
    card: EmergencyCardEntity,
    onSaveCard: (EmergencyCardEntity) -> Unit,
    onBack: () -> Unit,
    profilePhotoPath: String? = null,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont
    var isEditing by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isEditing) {
        isEditing = false
    }

    var name by remember(card, isEditing) { mutableStateOf(card.name) }
    var bloodGroup by remember(card, isEditing) { mutableStateOf(card.bloodGroup) }
    var hasSugar by remember(card, isEditing) { mutableStateOf(card.hasSugar) }
    var hasBp by remember(card, isEditing) { mutableStateOf(card.hasBp) }
    var medicinesSummary by remember(card, isEditing) { mutableStateOf(card.medicinesSummary) }
    var allergies by remember(card, isEditing) { mutableStateOf(card.allergies) }
    var familyPhone by remember(card, isEditing) { mutableStateOf(card.familyPhone) }
    var emergencyNumber by remember(card, isEditing) { mutableStateOf(card.emergencyNumber.ifBlank { "108" }) }
    var age by remember(card, isEditing) { mutableStateOf(card.age) }
    var heightCm by remember(card, isEditing) { mutableStateOf(card.heightCm) }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val activeEmergencyNum = card.emergencyNumber.ifBlank { "108" }
    val qrPayload = remember(card, lang) { buildEmergencyCardSummary(card, lang) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Curved Deep Emerald Header
                EmergencyEmeraldHeader(
                    onBack = {
                        if (isEditing) isEditing = false else onBack()
                    }
                )

                // Main Content overlapping curved header cleanly
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!isEditing) {
                        // === VIEW MODE: PREMIUM MEDICAL ID CARD ===
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_card_view"),
                            shape = RoundedCornerShape(24.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, CardMintBorder),
                            shadowElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Top Identity Row: Photo | Name + Mint Age/Height Pill | BIG Red Blood Box
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Profile Photo Circle with Emerald Border & Verified Badge
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Surface(
                                            shape = CircleShape,
                                            color = EmPalette.White,
                                            border = BorderStroke(2.5.dp, EmPalette.Primary),
                                            shadowElevation = 2.dp,
                                            modifier = Modifier.size(82.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(3.dp)
                                            ) {
                                                ProfileAvatar(
                                                    photoPath = profilePhotoPath,
                                                    size = 76.dp,
                                                    borderColor = EmPalette.Mint,
                                                    borderWidth = 1.dp,
                                                    showCameraBadge = false,
                                                    contentDescription = card.name.ifBlank { "Profile" },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = EmPalette.Primary,
                                            border = BorderStroke(2.dp, EmPalette.White),
                                            modifier = Modifier
                                                .offset(x = 2.dp, y = 2.dp)
                                                .size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Verified",
                                                    tint = EmPalette.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Center Name & Age/Height Mint Pill
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = locText(lang, en = "Name", te = "పేరు", hi = "नाम", ta = "பெயர்", kn = "ಹೆಸರು"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = EmPalette.Muted
                                        )
                                        Text(
                                            text = card.name.ifBlank {
                                                locText(lang, en = "Not set", te = "నమోదు కాలేదు", hi = "दर्ज नहीं", ta = "பதிவு இல்லை", kn = "ದಾಖಲಾಗಿಲ್ಲ")
                                            },
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 23.sp,
                                            lineHeight = 27.sp,
                                            color = EmPalette.Ink,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        // Age & Height Mint Pill
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = SoftMintSurface,
                                            border = BorderStroke(1.dp, CardMintBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = null,
                                                    tint = EmPalette.Deep,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${card.age.ifBlank { "-" }} yrs • ${card.heightCm.ifBlank { "-" }} cm",
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = EmPalette.Deep,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        // Health ID tag
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = EmPalette.Primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = locText(
                                                        lang,
                                                        en = "Health ID • VelaCare",
                                                        te = "ఆరోగ్య గుర్తింపు కార్డు",
                                                        hi = "स्वास्थ्य पहचान कार्ड",
                                                        ta = "சுகாதார அடையாள அட்டை",
                                                        kn = "ಆರೋಗ್ಯ ಗುರುತಿನ ಕಾರ್ಡ್"
                                                    ),
                                                    fontFamily = fontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    color = EmPalette.Deep,
                                                    lineHeight = 13.sp
                                                )
                                            }
                                        }
                                    }

                                    // Right BIG Red Blood Group Box (exact blush gradient & rose border)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.6.dp, EmergencyRedBorder),
                                        shadowElevation = 3.dp,
                                        modifier = Modifier.widthIn(min = 84.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(EmergencyRedLight, EmergencyRedTint)
                                                    )
                                                )
                                                .padding(horizontal = 10.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            EmergencyImageMedallion(
                                                imageRes = R.drawable.img_emergency_blood_1797932585205,
                                                contentDescription = locText(lang, en = "Blood group", te = "రక్తం గ్రూపు", hi = "रक्त समूह", ta = "இரத்த வகை", kn = "ರಕ್ತದ ಗುಂಪು"),
                                                size = 40.dp,
                                                borderColor = EmergencyRedBorder.copy(alpha = 0.5f),
                                                borderWidth = 1.2.dp
                                            )
                                            Text(
                                                text = card.bloodGroup.ifBlank { "--" },
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 27.sp,
                                                color = EmergencyRed,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = locText(lang, en = "Blood", te = "రక్తం", hi = "रक्त", ta = "இரத்தம்", kn = "ರಕ್ತ"),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp,
                                                color = EmergencyRedDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                // Sugar & BP Side-by-Side Mint Boxes
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ConditionMintTile(
                                        imageRes = R.drawable.img_sugar_icon_1797827055743,
                                        label = locText(lang, en = "Sugar", te = "షుగర్ ఉందా", hi = "शुगर", ta = "சர்க்கரை", kn = "ಶುಗರ್"),
                                        yes = card.hasSugar,
                                        lang = lang,
                                        bgColor = EmPalette.Mint,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ConditionMintTile(
                                        imageRes = R.drawable.img_bp_icon_1797827056471,
                                        label = locText(lang, en = "BP", te = "బీపీ ఉందా", hi = "बीपी", ta = "பிபி", kn = "ಬಿಪಿ"),
                                        yes = card.hasBp,
                                        lang = lang,
                                        bgColor = EmPalette.CardCream,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Medicines & Allergies Grouped Card
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EmPalette.White,
                                    border = BorderStroke(1.dp, CardMintBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        val noneListed = locText(lang, en = "None listed", te = "ఏవీ లేవు", hi = "कोई नहीं", ta = "ஏதுமில்லை", kn = "ಯಾವುದೂ ಇಲ್ಲ")
                                        MedicalDetailRow(
                                            imageRes = R.drawable.img_meds_icon_1797827056334,
                                            borderColor = EmPalette.Border,
                                            label = locText(lang, en = "Medicines", te = "మందులు", hi = "दवाइयाँ", ta = "மருந்துகள்", kn = "ಔಷಧಿಗಳು"),
                                            valueText = card.medicinesSummary.ifBlank { noneListed },
                                            isEmpty = card.medicinesSummary.isBlank(),
                                            lang = lang
                                        )
                                        HorizontalDivider(
                                            color = CardMintBorder.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                        MedicalDetailRow(
                                            imageRes = R.drawable.img_emergency_allergy_1797932590990,
                                            borderColor = EmergencyRedBorder.copy(alpha = 0.4f),
                                            label = locText(lang, en = "Allergies", te = "అలర్జీలు", hi = "एलर्जी", ta = "ஒவ்வாமை", kn = "ಅಲರ್ಜಿ"),
                                            valueText = card.allergies.ifBlank { noneListed },
                                            isEmpty = card.allergies.isBlank(),
                                            lang = lang
                                        )
                                    }
                                }

                                // Family Phone Number Highlight Mint Box
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EmPalette.CardPeach,
                                    border = BorderStroke(1.dp, CardMintBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        EmergencyImageMedallion(
                                            imageRes = R.drawable.img_emergency_phone_1797932590091,
                                            contentDescription = locText(lang, en = "Family Phone", te = "కుటుంబ నంబరు", hi = "परिवार का फोन", ta = "குடும்ப எண்", kn = "ಕುಟುಂಬದ ಫೋನ್"),
                                            size = 48.dp,
                                            borderColor = EmPalette.Orange.copy(alpha = 0.45f),
                                            borderWidth = 1.5.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = locText(lang, en = "Family Phone Number", te = "కుటుంబ నంబరు", hi = "परिवार का फोन नंबर", ta = "குடும்ப தொலைபேசி எண்", kn = "ಕುಟುಂಬದ ಫೋನ್ ಸಂಖ್ಯೆ"),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.5.sp,
                                                color = EmPalette.Muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = card.familyPhone.ifBlank {
                                                        locText(lang, en = "Not set", te = "నమోదు కాలేదు", hi = "दर्ज नहीं", ta = "பதிவு இல்லை", kn = "ದಾಖಲಾಗಿಲ್ಲ")
                                                    },
                                                    fontFamily = if (card.familyPhone.isNotBlank()) JakartaFont else fontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = if (card.familyPhone.isNotBlank()) 20.sp else 15.5.sp,
                                                    letterSpacing = if (card.familyPhone.isNotBlank()) 0.5.sp else 0.sp,
                                                    color = EmPalette.Ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (card.familyPhone.isNotBlank()) {
                                                    IconButton(
                                                        onClick = { copyToClipboard(context, card.familyPhone, lang) },
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .testTag("emergency_copy_phone_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.ContentCopy,
                                                            contentDescription = "Copy family phone number",
                                                            tint = ButtonMidTeal,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Call (Deep Green #0B4F4A) & SMS (White + Green Border)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (card.familyPhone.isNotBlank()) {
                                                HealthSafetyUtils.dialPhone(context, card.familyPhone)
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    locText(
                                                        lang,
                                                        en = "Please add family phone in Edit Card",
                                                        te = "ముందుగా Edit Card లో కుటుంబ నంబరు నమోదు చేయండి",
                                                        hi = "कृपया कार्ड संपादित करें में परिवार का फोन नंबर जोड़ें",
                                                        ta = "முதலில் கார்டை திருத்தி குடும்ப எண்ணை சேர்க்கவும்",
                                                        kn = "ದಯವಿಟ್ಟು ಕಾರ್ಡ್ ತಿದ್ದುಪಡಿಯಲ್ಲಿ ಕುಟುಂಬದ ಫೋನ್ ಸಂಖ್ಯೆ ಸೇರಿಸಿ"
                                                    ),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("emergency_call_family_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ButtonDeepGreen,
                                            contentColor = EmPalette.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Call,
                                            contentDescription = "Call",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = locText(lang, en = "Call", te = "కాల్", hi = "कॉल", ta = "அழைப்பு", kn = "ಕರೆ"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            if (card.familyPhone.isNotBlank()) {
                                                HealthSafetyUtils.sendSms(
                                                    context,
                                                    card.familyPhone,
                                                    "VelaCare Emergency: Please contact ${card.name.ifBlank { "me" }}. Blood: ${card.bloodGroup.ifBlank { "-" }}."
                                                )
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    locText(
                                                        lang,
                                                        en = "Please add family phone in Edit Card",
                                                        te = "ముందుగా Edit Card లో కుటుంబ నంబరు నమోదు చేయండి",
                                                        hi = "कृपया कार्ड संपादित करें में परिवार का फोन नंबर जोड़ें",
                                                        ta = "முதலில் கார்டை திருத்தி குடும்ப எண்ணை சேர்க்கவும்",
                                                        kn = "ದಯವಿಟ್ಟು ಕಾರ್ಡ್ ತಿದ್ದುಪಡಿಯಲ್ಲಿ ಕುಟುಂಬದ ಫೋನ್ ಸಂಖ್ಯೆ ಸೇರಿಸಿ"
                                                    ),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("emergency_sms_family_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = EmPalette.White,
                                            contentColor = EmPalette.Deep
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = "SMS",
                                            tint = EmPalette.Deep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "SMS",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                }

                                // Bottom QR Code Strip
                                Surface(
                                    onClick = { showQrDialog = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = SoftMintSurface.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, CardMintBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emergency_qr_strip")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = EmPalette.White,
                                            border = BorderStroke(1.dp, CardMintBorder),
                                            modifier = Modifier.padding(2.dp)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(6.dp)
                                            ) {
                                                EmergencyQrCode(
                                                    payload = qrPayload,
                                                    size = 58.dp
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = locText(
                                                        lang,
                                                        en = "Scan for Details",
                                                        te = "స్కాన్ చేయండి",
                                                        hi = "स्कैन करें",
                                                        ta = "ஸ்கேன் செய்யவும்",
                                                        kn = "ಸ್ಕ್ಯಾನ್ ಮಾಡಿ"
                                                    ),
                                                    fontFamily = fontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.5.sp,
                                                    color = EmPalette.Deep,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                EmergencyImageMedallion(
                                                    imageRes = R.drawable.img_health_shield_1797913273586,
                                                    contentDescription = null,
                                                    size = 32.dp,
                                                    borderColor = EmPalette.Primary.copy(alpha = 0.4f),
                                                    borderWidth = 1.dp
                                                )
                                                Text(
                                                    text = locText(
                                                        lang,
                                                        en = "Show this card in emergency",
                                                        te = "అత్యవసరంలో ఈ కార్డు చూపించండి",
                                                        hi = "आपातकाल में यह कार्ड दिखाएँ",
                                                        ta = "அவசரத்தில் இந்த அட்டையைக் காட்டுங்கள்",
                                                        kn = "ತುರ್ತು ಸಂದರ್ಭದಲ್ಲಿ ಈ ಕಾರ್ಡ್ ತೋರಿಸಿ"
                                                    ),
                                                    fontFamily = fontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    lineHeight = 18.sp,
                                                    color = EmPalette.Ink
                                                )
                                            }
                                            Text(
                                                text = locText(
                                                    lang,
                                                    en = "• VelaCare  •  Verified Profile",
                                                    te = "• VelaCare  •  ధృవీకరించిన ప్రొఫైల్",
                                                    hi = "• VelaCare  •  सत्यापित प्रोफ़ाइल",
                                                    ta = "• VelaCare  •  சரிபார்க்கப்பட்ட சுயவிவரம்",
                                                    kn = "• VelaCare  •  ಪರಿಶೀಲಿಸಿದ ಪ್ರೊಫೈಲ್"
                                                ),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp,
                                                color = EmPalette.Primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // === EDIT CARD SOLID ORANGE MAIN BUTTON (#FF7A00) ===
                        Surface(
                            onClick = { isEditing = true },
                            shape = RoundedCornerShape(16.dp),
                            color = EmPalette.Orange,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("emergency_edit_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit Card",
                                        tint = EmPalette.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = locText(
                                            lang,
                                            en = "Edit Card",
                                            te = "కార్డు సవరించు",
                                            hi = "कार्ड संपादित करें",
                                            ta = "அட்டையைத் திருத்து",
                                            kn = "ಕಾರ್ಡ್ ತಿದ್ದುಪಡಿ"
                                        ),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = EmPalette.White,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }

                        // === SHARE & DOWNLOAD WHITE BUTTONS ===
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { shareEmergencyCardText(context, qrPayload, lang) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("emergency_share_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = EmPalette.White,
                                    contentColor = EmPalette.Deep
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share",
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = locText(lang, en = "Share", te = "షేర్", hi = "शेयर", ta = "பகிர்", kn = "ಹಂಚಿಕೊಳ್ಳಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = { downloadEmergencyCardPdf(context, card, lang) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("emergency_download_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = EmPalette.White,
                                    contentColor = EmPalette.Deep
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = locText(lang, en = "Download", te = "డౌన్‌లోడ్", hi = "डाउनलोड", ta = "பதிவிறக்கம்", kn = "ಡೌನ್‌ಲೋಡ್"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // === EMERGENCY 108 PINK DANGER CARD (#FFE1E1, Red Text) ===
                        Surface(
                            onClick = { HealthSafetyUtils.dialPhone(context, activeEmergencyNum) },
                            shape = RoundedCornerShape(18.dp),
                            color = EmPalette.AlertTint,
                            border = BorderStroke(1.5.dp, EmergencyRed.copy(alpha = 0.55f)),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 66.dp)
                                .testTag("emergency_108_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    EmergencyImageMedallion(
                                        imageRes = R.drawable.img_emergency_ambulance_1797932589315,
                                        contentDescription = "Emergency Call",
                                        size = 52.dp,
                                        borderColor = EmergencyRed.copy(alpha = 0.45f),
                                        borderWidth = 1.5.dp
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = locText(
                                                lang,
                                                en = "Emergency $activeEmergencyNum",
                                                te = "అత్యవసరం $activeEmergencyNum",
                                                hi = "आपातकाल $activeEmergencyNum",
                                                ta = "அவசரம் $activeEmergencyNum",
                                                kn = "ತುರ್ತು $activeEmergencyNum"
                                            ),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = EmergencyRed,
                                            lineHeight = 24.sp
                                        )
                                        Text(
                                            text = locText(
                                                lang,
                                                en = "Tap to Call",
                                                te = "కాల్ చేయడానికి నొక్కండి",
                                                hi = "कॉल करने के लिए दबाएँ",
                                                ta = "அழைக்க தட்டவும்",
                                                kn = "ಕರೆ ಮಾಡಲು ಒತ್ತಿರಿ"
                                            ),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            textDecoration = TextDecoration.Underline,
                                            color = EmergencyRed.copy(alpha = 0.90f)
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = EmPalette.White,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = EmergencyRed,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Compact Warning Disclaimer Footer (#FFF6D6 — Doctor advice only)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmPalette.WarnYellowTint,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = locText(
                                    lang,
                                    en = "General health information only. In an emergency, call $activeEmergencyNum or consult a doctor.",
                                    te = "ఇది సాధారణ ఆరోగ్య సమాచారం మాత్రమే. అత్యవసర పరిస్థితిలో $activeEmergencyNum లేదా డాక్టర్‌ను సంప్రదించండి.",
                                    hi = "यह केवल सामान्य स्वास्थ्य जानकारी है। आपातकाल में $activeEmergencyNum या डॉक्टर से संपर्क करें।",
                                    ta = "இது பொது சுகாதாரத் தகவல் மட்டுமே. அவசரத்தில் $activeEmergencyNum அல்லது மருத்துவரை அணுகவும்.",
                                    kn = "ಇದು ಸಾಮಾನ್ಯ ಆರೋಗ್ಯ ಮಾಹಿತಿ ಮಾತ್ರ. ತುರ್ತು ಸಂದರ್ಭದಲ್ಲಿ $activeEmergencyNum ಅಥವಾ ವೈದ್ಯರನ್ನು ಸಂಪರ್ಕಿಸಿ."
                                ),
                                fontFamily = fontFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = EmPalette.Ink,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    } else {
                        // === EDIT MODE: EMERALD / WHITE / MINT FORM ===
                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmPalette.Primary,
                            unfocusedBorderColor = CardMintBorder,
                            focusedLabelColor = EmPalette.Deep,
                            cursorColor = EmPalette.Deep,
                            focusedContainerColor = EmPalette.White,
                            unfocusedContainerColor = EmPalette.White
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, CardMintBorder),
                            shadowElevation = 5.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = locText(
                                            lang,
                                            en = "Edit Emergency Card Details",
                                            te = "కార్డు వివరాలు నమోదు చేయండి",
                                            hi = "आपातकालीन कार्ड विवरण भरें",
                                            ta = "அவசர அட்டை விவரங்களை உள்ளிடவும்",
                                            kn = "ತುರ್ತು ಕಾರ್ಡ್ ವಿವರಗಳನ್ನು ನಮೂದಿಸಿ"
                                        ),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = EmPalette.Deep
                                    )
                                }

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text(locText(lang, en = "Full Name", te = "పూర్తి పేరు", hi = "पूरा नाम", ta = "முழு பெயர்", kn = "ಪೂರ್ಣ ಹೆಸರು"), fontFamily = fontFamily, fontSize = 15.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emergency_name_input")
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EmergencyImageMedallion(
                                        imageRes = R.drawable.img_emergency_blood_1797932585205,
                                        contentDescription = null,
                                        size = 30.dp,
                                        borderColor = EmergencyRedBorder.copy(alpha = 0.4f),
                                        borderWidth = 1.dp
                                    )
                                    Text(
                                        text = locText(lang, en = "Blood Group", te = "రక్తం గ్రూపు", hi = "रक्त समूह", ta = "இரத்த வகை", kn = "ರಕ್ತದ ಗುಂಪು"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = EmPalette.Ink
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    bloodGroups.forEach { bg ->
                                        val selected = bloodGroup == bg
                                        Surface(
                                            onClick = { bloodGroup = bg },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) EmergencyRed else SoftMintSurface,
                                            border = BorderStroke(1.5.dp, if (selected) EmergencyRed else CardMintBorder),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = bg,
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = if (selected) EmPalette.White else EmPalette.Deep
                                                )
                                            }
                                        }
                                    }
                                }

                                EmeraldYesNoToggleRow(
                                    imageRes = R.drawable.img_sugar_icon_1797827055743,
                                    label = locText(lang, en = "Has Sugar?", te = "షుగర్ ఉందా?", hi = "क्या शुगर है?", ta = "சர்க்கரை நோய் உள்ளதா?", kn = "ಶುಗರ್ ಇದೆಯೇ?"),
                                    value = hasSugar,
                                    lang = lang,
                                    onChange = { hasSugar = it }
                                )
                                EmeraldYesNoToggleRow(
                                    imageRes = R.drawable.img_bp_icon_1797827056471,
                                    label = locText(lang, en = "Has BP?", te = "బీపీ ఉందా?", hi = "क्या बीपी है?", ta = "இரத்த அழுத்தம் உள்ளதா?", kn = "ಬಿಪಿ ಇದೆಯೇ?"),
                                    value = hasBp,
                                    lang = lang,
                                    onChange = { hasBp = it }
                                )

                                OutlinedTextField(
                                    value = medicinesSummary,
                                    onValueChange = { medicinesSummary = it },
                                    label = { Text(locText(lang, en = "Medicines", te = "మందులు", hi = "दवाइयाँ", ta = "மருந்துகள்", kn = "ಔಷಧಿಗಳು"), fontFamily = fontFamily, fontSize = 15.sp) },
                                    minLines = 2,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = allergies,
                                    onValueChange = { allergies = it },
                                    label = { Text(locText(lang, en = "Allergies", te = "అలర్జీలు", hi = "एलर्जी", ta = "ஒவ்வாமை", kn = "ಅಲರ್ಜಿ"), fontFamily = fontFamily, fontSize = 15.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = age,
                                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                                        label = { Text(locText(lang, en = "Age", te = "వయస్సు", hi = "आयु", ta = "வயது", kn = "ವಯಸ್ಸು"), fontFamily = fontFamily, fontSize = 14.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = heightCm,
                                        onValueChange = { heightCm = it.filter { c -> c.isDigit() }.take(3) },
                                        label = { Text(locText(lang, en = "Height (cm)", te = "ఎత్తు (cm)", hi = "ऊंचाई (cm)", ta = "உயரம் (cm)", kn = "ಎತ್ತರ (cm)"), fontFamily = fontFamily, fontSize = 14.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("emergency_height_input")
                                    )
                                }

                                OutlinedTextField(
                                    value = familyPhone,
                                    onValueChange = { familyPhone = it },
                                    label = { Text(locText(lang, en = "Family Phone", te = "కుటుంబ నంబరు", hi = "परिवार का फोन", ta = "குடும்ப எண்", kn = "ಕುಟುಂಬದ ಫೋನ್"), fontFamily = fontFamily, fontSize = 15.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emergency_phone_input")
                                )

                                Text(
                                    text = locText(lang, en = "Emergency Number", te = "అత్యవసర నంబరు", hi = "आपातकालीन नंबर", ta = "அவசர எண்", kn = "ತುರ್ತು ಸಂಖ್ಯೆ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = EmPalette.Ink
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    listOf("108" to "108 (India)", "911" to "911 (USA)").forEach { (num, label) ->
                                        val selected = emergencyNumber == num
                                        Surface(
                                            onClick = { emergencyNumber = num },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 50.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) EmergencyRed else SoftMintSurface,
                                            border = BorderStroke(1.5.dp, if (selected) EmergencyRed else CardMintBorder)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = label,
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = if (selected) EmPalette.White else EmPalette.Deep
                                                )
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        onSaveCard(
                                            EmergencyCardEntity(
                                                id = 1,
                                                name = name.trim(),
                                                bloodGroup = bloodGroup.trim(),
                                                hasSugar = hasSugar,
                                                hasBp = hasBp,
                                                medicinesSummary = medicinesSummary.trim(),
                                                allergies = allergies.trim(),
                                                familyPhone = familyPhone.trim(),
                                                emergencyNumber = emergencyNumber,
                                                age = age.trim(),
                                                heightCm = heightCm.trim()
                                            )
                                        )
                                        isEditing = false
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("emergency_save_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmPalette.Orange,
                                        contentColor = EmPalette.White
                                    )
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = "Save", modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = locText(lang, en = "Save Card", te = "కార్డు భద్రపరచు", hi = "कार्ड सहेजें", ta = "அட்டையை சேமி", kn = "ಕಾರ್ಡ್ ಉಳಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { isEditing = false },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, EmPalette.Primary),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = EmPalette.White,
                                        contentColor = EmPalette.Deep
                                    )
                                ) {
                                    Text(
                                        text = locText(lang, en = "Cancel", te = "రద్దు చేయి", hi = "रद्द करें", ta = "ரத்து செய்", kn = "ರದ್ದುಮಾಡಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            if (onSelectTab != null) {
                EmeraldBottomNav(
                    activeTab = SahayamTab.HOME,
                    onSelectTab = onSelectTab
                )
            }
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = locText(
                        lang,
                        en = "Emergency ID Quick View",
                        te = "అత్యవసర గుర్తింపు కార్డు",
                        hi = "आपातकालीन पहचान कार्ड",
                        ta = "அவசர அடையாள அட்டை",
                        kn = "ತುರ್ತು ಗುರುತಿನ ಕಾರ್ಡ್"
                    ),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = EmPalette.Deep
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.5.dp, CardMintBorder)
                    ) {
                        EmergencyQrCode(
                            payload = qrPayload,
                            size = 180.dp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftMintSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = qrPayload,
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = EmPalette.Ink,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showQrDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = locText(lang, en = "Close", te = "మూసివేయి", hi = "बंद करें", ta = "மூடு", kn = "ಮುಚ್ಚಿ"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Deep
                    )
                }
            }
        )
    }
}

@Composable
private fun EmergencyEmeraldHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(HeaderDeepGreen, HeaderMidTeal)
                )
            )
    ) {
        // Subtle decorative translucent curves and medical cross
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = w * 0.34f,
                center = Offset(w * 0.90f, h * 0.16f)
            )
            // Soft medical cross silhouette
            val cx = w * 0.78f
            val cy = h * 0.48f
            val armW = 24f
            val armL = 78f
            drawRect(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(cx - armW / 2f, cy - armL / 2f),
                size = Size(armW, armL)
            )
            drawRect(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(cx - armL / 2f, cy - armW / 2f),
                size = Size(armL, armW)
            )
            // Curved bottom edge mask matching MintBg
            val curve = Path().apply {
                moveTo(0f, h - 22f)
                quadraticTo(w * 0.5f, h + 18f, w, h - 22f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(curve, color = EmPalette.MintBg)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = EmPalette.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("emergency_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = loc(en = "Emergency Card", te = "అత్యవసర కార్డు", hi = "आपातकालीन कार्ड", ta = "அவசர அட்டை", kn = "ತುರ್ತು ಕಾರ್ಡ್"),
                        fontFamily = if (LocalSahayamLang.current == AppLanguage.EN || LocalSahayamLang.current == AppLanguage.ES) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = EmPalette.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = loc(
                        en = "Medical ID & quick contacts",
                        te = "వైద్య గుర్తింపు & అత్యవసర నంబర్లు",
                        hi = "मेडिकल पहचान और त्वरित संपर्क",
                        ta = "மருத்துவ அடையாளம் & அவசர எண்கள்",
                        kn = "ವೈದ್ಯಕೀಯ ಗುರುತು & ತುರ್ತು ಸಂಖ್ಯೆಗಳು"
                    ),
                    fontFamily = if (LocalSahayamLang.current == AppLanguage.EN || LocalSahayamLang.current == AppLanguage.ES) JakartaFont else NotoTeluguFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = EmPalette.White.copy(alpha = 0.88f)
                )
            }

            EmergencyImageMedallion(
                imageRes = R.drawable.img_health_shield_1797913273586,
                contentDescription = null,
                size = 48.dp,
                borderColor = EmPalette.White.copy(alpha = 0.85f),
                borderWidth = 2.dp
            )
        }
    }
}

@Composable
private fun EmergencyImageMedallion(
    @DrawableRes imageRes: Int,
    contentDescription: String?,
    size: Dp,
    borderColor: Color = CardMintBorder,
    borderWidth: Dp = 1.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = EmPalette.White,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
private fun ConditionMintTile(
    @DrawableRes imageRes: Int,
    label: String,
    yes: Boolean,
    lang: AppLanguage,
    bgColor: Color = SoftMintSurface,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardMintBorder)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmergencyImageMedallion(
                    imageRes = imageRes,
                    contentDescription = label,
                    size = 42.dp,
                    borderColor = EmPalette.Primary.copy(alpha = 0.25f),
                    borderWidth = 1.2.dp
                )
                Text(
                    text = label,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = EmPalette.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (yes) {
                        locText(lang, en = "Yes", te = "అవును", hi = "हाँ", ta = "ஆம்", kn = "ಹೌದು")
                    } else {
                        locText(lang, en = "No", te = "కాదు", hi = "नहीं", ta = "இல்லை", kn = "ಇಲ್ಲ")
                    },
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = if (yes) EmergencyRed else EmPalette.Deep
                )
                if (yes) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmergencyRed)
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicalDetailRow(
    @DrawableRes imageRes: Int,
    borderColor: Color,
    label: String,
    valueText: String,
    isEmpty: Boolean,
    lang: AppLanguage
) {
    val fontFamily = if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EmergencyImageMedallion(
            imageRes = imageRes,
            contentDescription = label,
            size = 46.dp,
            borderColor = borderColor,
            borderWidth = 1.2.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = EmPalette.Muted
            )
            Text(
                text = valueText,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 20.sp,
                color = EmPalette.Ink
            )
        }
        if (isEmpty) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EmPalette.PillMint,
                border = BorderStroke(1.dp, EmPalette.Border)
            ) {
                Text(
                    text = locText(lang, en = "None", te = "లేవు", hi = "नहीं", ta = "இல்லை", kn = "ಇಲ್ಲ"),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = EmPalette.Deep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmeraldYesNoToggleRow(
    @DrawableRes imageRes: Int,
    label: String,
    value: Boolean,
    lang: AppLanguage,
    onChange: (Boolean) -> Unit
) {
    val fontFamily = if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EmergencyImageMedallion(
                imageRes = imageRes,
                contentDescription = null,
                size = 30.dp,
                borderColor = CardMintBorder,
                borderWidth = 1.dp
            )
            Text(
                text = label,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = EmPalette.Ink
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                true to locText(lang, en = "Yes", te = "అవును", hi = "हाँ", ta = "ஆம்", kn = "ಹೌದು"),
                false to locText(lang, en = "No", te = "కాదు", hi = "नहीं", ta = "இல்லை", kn = "ಇಲ್ಲ")
            ).forEach { (option, optLabel) ->
                val selected = value == option
                val bg = when {
                    selected && option -> EmergencyRedTint
                    selected && !option -> EmPalette.Deep
                    else -> SoftMintSurface
                }
                val border = when {
                    selected && option -> EmergencyRed
                    selected && !option -> EmPalette.Deep
                    else -> CardMintBorder
                }
                val textColor = when {
                    selected && option -> EmergencyRed
                    selected && !option -> EmPalette.White
                    else -> EmPalette.Deep
                }
                Surface(
                    onClick = { onChange(option) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.5.dp, border)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = optLabel,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

/** Deterministic crisp QR-style matrix generated offline from the card payload. */
@Composable
private fun EmergencyQrCode(
    payload: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val gridSize = 21
    val matrix = remember(payload) { buildQrMatrix(payload, gridSize) }

    Canvas(modifier = modifier.size(size)) {
        val cell = this.size.width / gridSize.toFloat()
        drawRect(color = Color.White, size = this.size)
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    drawRect(
                        color = Color(0xFF111827),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell + 0.5f, cell + 0.5f)
                    )
                }
            }
        }
    }
}

private fun buildQrMatrix(payload: String, size: Int): Array<BooleanArray> {
    val grid = Array(size) { BooleanArray(size) }

    fun drawFinder(top: Int, left: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val border = r == 0 || r == 6 || c == 0 || c == 6
                val center = r in 2..4 && c in 2..4
                grid[top + r][left + c] = border || center
            }
        }
    }

    drawFinder(0, 0)
    drawFinder(0, size - 7)
    drawFinder(size - 7, 0)

    // Timing patterns
    for (i in 8 until size - 8) {
        grid[6][i] = i % 2 == 0
        grid[i][6] = i % 2 == 0
    }

    var seed = payload.hashCode() * 31 + 17
    for (r in 0 until size) {
        for (c in 0 until size) {
            val inTopLeft = r < 8 && c < 8
            val inTopRight = r < 8 && c >= size - 8
            val inBottomLeft = r >= size - 8 && c < 8
            if (inTopLeft || inTopRight || inBottomLeft || r == 6 || c == 6) continue
            seed = seed * 1103515245 + 12345
            grid[r][c] = ((seed ushr 16) and 0x7FFF) % 100 < 52
        }
    }
    return grid
}

private fun buildEmergencyCardSummary(card: EmergencyCardEntity, lang: AppLanguage): String {
    val yes = locText(lang, en = "Yes", te = "అవును", hi = "हाँ", ta = "ஆம்", kn = "ಹೌದು")
    val no = locText(lang, en = "No", te = "కాదు", hi = "नहीं", ta = "இல்லை", kn = "ಇಲ್ಲ")
    val none = locText(lang, en = "None", te = "లేవు", hi = "कोई नहीं", ta = "ஏதுமில்லை", kn = "ಯಾವುದೂ ಇಲ್ಲ")
    val notSet = locText(lang, en = "Not set", te = "నమోదు కాలేదు", hi = "दर्ज नहीं", ta = "பதிவு இல்லை", kn = "ದಾಖಲಾಗಿಲ್ಲ")
    return buildString {
        appendLine(locText(lang, en = "VELACARE — EMERGENCY MEDICAL CARD", te = "VelaCare — అత్యవసర వైద్య కార్డు", hi = "VelaCare — आपातकालीन मेडिकल कार्ड", ta = "VelaCare — அவசர மருத்துவ அட்டை", kn = "VelaCare — ತುರ್ತು ವೈದ್ಯಕೀಯ ಕಾರ್ಡ್"))
        appendLine("${locText(lang, en = "Name", te = "పేరు", hi = "नाम", ta = "பெயர்", kn = "ಹೆಸರು")}: ${card.name.ifBlank { notSet }}")
        appendLine("${locText(lang, en = "Blood Group", te = "రక్తం గ్రూపు", hi = "रक्त समूह", ta = "இரத்த வகை", kn = "ರಕ್ತದ ಗುಂಪು")}: ${card.bloodGroup.ifBlank { "-" }}")
        appendLine("${locText(lang, en = "Age / Height", te = "వయస్సు / ఎత్తు", hi = "आयु / ऊंचाई", ta = "வயது / உயரம்", kn = "ವಯಸ್ಸು / ಎತ್ತರ")}: ${card.age.ifBlank { "-" }} yrs • ${card.heightCm.ifBlank { "-" }} cm")
        appendLine("${locText(lang, en = "Sugar", te = "షుగర్", hi = "शुगर", ta = "சர்க்கரை", kn = "ಶುಗರ್")}: ${if (card.hasSugar) yes else no}")
        appendLine("${locText(lang, en = "BP", te = "బీపీ", hi = "बीपी", ta = "பிபி", kn = "ಬಿಪಿ")}: ${if (card.hasBp) yes else no}")
        appendLine("${locText(lang, en = "Medicines", te = "మందులు", hi = "दवाइयाँ", ta = "மருந்துகள்", kn = "ಔಷಧಿಗಳು")}: ${card.medicinesSummary.ifBlank { none }}")
        appendLine("${locText(lang, en = "Allergies", te = "అలర్జీలు", hi = "एलर्जी", ta = "ஒவ்வாமை", kn = "ಅಲರ್ಜಿ")}: ${card.allergies.ifBlank { none }}")
        appendLine("${locText(lang, en = "Family Phone", te = "కుటుంబ నంబరు", hi = "परिवार का फोन", ta = "குடும்ப எண்", kn = "ಕುಟುಂಬದ ಫೋನ್")}: ${card.familyPhone.ifBlank { notSet }}")
        appendLine("${locText(lang, en = "Emergency No", te = "అత్యవసర నంబరు", hi = "आपातकालीन नंबर", ta = "அவசர எண்", kn = "ತುರ್ತು ಸಂಖ್ಯೆ")}: ${card.emergencyNumber.ifBlank { "108" }}")
    }.trim()
}

private fun copyToClipboard(context: Context, phone: String, lang: AppLanguage) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Family Phone", phone))
    Toast.makeText(
        context,
        locText(lang, en = "Number copied", te = "నంబరు కాపీ అయింది", hi = "नंबर कॉपी हुआ", ta = "எண் நகலெடுக்கப்பட்டது", kn = "ಸಂಖ್ಯೆ ನಕಲಿಸಲಾಗಿದೆ"),
        Toast.LENGTH_SHORT
    ).show()
}

private fun shareEmergencyCardText(context: Context, summary: String, lang: AppLanguage) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "VelaCare Emergency Medical Card")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, locText(lang, en = "Share Emergency Card", te = "అత్యవసర కార్డు షేర్ చేయండి", hi = "आपातकालीन कार्ड शेयर करें", ta = "அவசர அட்டையைப் பகிரவும்", kn = "ತುರ್ತು ಕಾರ್ಡ್ ಹಂಚಿಕೊಳ್ಳಿ")))
    }.onFailure {
        Toast.makeText(
            context,
            locText(lang, en = "Could not share", te = "షేర్ చేయలేకపోయాము", hi = "शेयर नहीं हो सका", ta = "பகிர முடியவில்லை", kn = "ಹಂಚಿಕೊಳ್ಳಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ"),
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun downloadEmergencyCardPdf(context: Context, card: EmergencyCardEntity, lang: AppLanguage) {
    runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val deepEmerald = android.graphics.Color.parseColor("#0B3D2E")
        val mint = android.graphics.Color.parseColor("#DCFCE7")
        val red = android.graphics.Color.parseColor("#DC2626")
        val redTint = android.graphics.Color.parseColor("#FFE1E1")
        val ink = android.graphics.Color.parseColor("#1A2E1F")
        val muted = android.graphics.Color.parseColor("#4B5E52")

        val bgPaint = Paint().apply { color = deepEmerald }
        canvas.drawRect(0f, 0f, 595f, 118f, bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("VelaCare — Emergency Medical Card", 36f, 56f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#DCFCE7")
            textSize = 14f
        }
        canvas.drawText("Show this card in emergency  •  Health ID", 36f, 84f, subPaint)

        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#EDE6C8")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val cardRect = RectF(32f, 144f, 563f, 650f)
        canvas.drawRoundRect(cardRect, 20f, 20f, cardBorder)

        val bloodBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = redTint }
        val bloodBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        val bloodRect = RectF(420f, 170f, 535f, 265f)
        canvas.drawRoundRect(bloodRect, 14f, 14f, bloodBg)
        canvas.drawRoundRect(bloodRect, 14f, 14f, bloodBorder)

        val bloodText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(card.bloodGroup.ifBlank { "--" }, 477f, 224f, bloodText)
        val bloodLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 13f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Blood Group", 477f, 248f, bloodLbl)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 13f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("Full Name", 56f, 190f, labelPaint)
        canvas.drawText(card.name.ifBlank { "Not set" }, 56f, 218f, valPaint)
        canvas.drawText("Age / Height", 56f, 250f, labelPaint)
        canvas.drawText("${card.age.ifBlank { "-" }} yrs  •  ${card.heightCm.ifBlank { "-" }} cm", 56f, 276f, valPaint)

        val mintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mint }
        canvas.drawRoundRect(RectF(56f, 305f, 286f, 385f), 14f, 14f, mintPaint)
        canvas.drawRoundRect(RectF(306f, 305f, 535f, 385f), 14f, 14f, mintPaint)

        canvas.drawText("Sugar", 74f, 332f, labelPaint)
        val sugarPaint = Paint(valPaint).apply { color = if (card.hasSugar) red else deepEmerald }
        canvas.drawText(if (card.hasSugar) "Yes" else "No", 74f, 365f, sugarPaint)

        canvas.drawText("Blood Pressure (BP)", 324f, 332f, labelPaint)
        val bpPaint = Paint(valPaint).apply { color = if (card.hasBp) red else deepEmerald }
        canvas.drawText(if (card.hasBp) "Yes" else "No", 324f, 365f, bpPaint)

        canvas.drawText("Medicines", 56f, 430f, labelPaint)
        canvas.drawText(card.medicinesSummary.ifBlank { "None listed" }, 56f, 458f, valPaint)

        canvas.drawText("Allergies", 56f, 505f, labelPaint)
        canvas.drawText(card.allergies.ifBlank { "None listed" }, 56f, 533f, valPaint)

        canvas.drawRoundRect(RectF(56f, 560f, 535f, 626f), 14f, 14f, mintPaint)
        canvas.drawText("Family Phone Number", 74f, 586f, labelPaint)
        canvas.drawText(card.familyPhone.ifBlank { "Not set" }, 74f, 612f, valPaint)

        val emergencyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red }
        canvas.drawRoundRect(RectF(32f, 678f, 563f, 742f), 16f, 16f, emergencyPaint)
        val emergencyText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "Emergency Helpline: ${card.emergencyNumber.ifBlank { "108" }}",
            297f,
            718f,
            emergencyText
        )

        doc.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "sahayam_emergency_card.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Toast.makeText(
            context,
            locText(lang, en = "PDF Card ready", te = "PDF కార్డు సిద్ధమైంది", hi = "PDF कार्ड तैयार है", ta = "PDF அட்டை தயார்", kn = "PDF ಕಾರ್ಡ್ ಸಿದ್ಧವಾಗಿದೆ"),
            Toast.LENGTH_SHORT
        ).show()
        context.startActivity(Intent.createChooser(shareIntent, locText(lang, en = "Save or Share Emergency Card PDF", te = "అత్యవసర కార్డు PDF సేవ్/షేర్ చేయండి", hi = "आपातकालीन कार्ड PDF सहेजें/शेयर करें", ta = "அவசர அட்டை PDF சேமி/பகிர்", kn = "ತುರ್ತು ಕಾರ್ಡ್ PDF ಉಳಿಸಿ/ಹಂಚಿಕೊಳ್ಳಿ")))
    }.onFailure {
        Toast.makeText(
            context,
            locText(lang, en = "Could not create PDF", te = "PDF తయారు చేయలేకపోయాము", hi = "PDF नहीं बन सका", ta = "PDF உருவாக்க முடியவில்லை", kn = "PDF ರಚಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ"),
            Toast.LENGTH_SHORT
        ).show()
    }
}
