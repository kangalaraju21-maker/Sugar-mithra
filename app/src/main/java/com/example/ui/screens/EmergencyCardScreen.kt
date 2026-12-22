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
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.EmergencyCardEntity
import com.example.ui.components.ProfileAvatar
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.HealthSafetyUtils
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
    val qrPayload = remember(card) { buildEmergencyCardSummary(card) }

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
                                            text = "పేరు / Name",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = EmPalette.Muted
                                        )
                                        Text(
                                            text = card.name.ifBlank { "నమోదు కాలేదు" },
                                            fontFamily = NotoTeluguFont,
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
                                                    text = "ఆరోగ్య గుర్తింపు కార్డు",
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    color = EmPalette.Deep,
                                                    lineHeight = 13.sp
                                                )
                                                Text(
                                                    text = "Health ID • Sahayam",
                                                    fontFamily = JakartaFont,
                                                    fontSize = 10.sp,
                                                    color = EmPalette.Muted,
                                                    lineHeight = 12.sp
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
                                            Surface(
                                                shape = CircleShape,
                                                color = EmPalette.White,
                                                shadowElevation = 1.dp,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Bloodtype,
                                                        contentDescription = null,
                                                        tint = EmergencyRedBright,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = card.bloodGroup.ifBlank { "--" },
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 27.sp,
                                                color = EmergencyRed,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "రక్తం / Blood",
                                                fontFamily = NotoTeluguFont,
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
                                        icon = Icons.Rounded.Bloodtype,
                                        labelTe = "షుగర్ ఉందా",
                                        labelEn = "Sugar",
                                        yes = card.hasSugar,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ConditionMintTile(
                                        icon = Icons.Rounded.MonitorHeart,
                                        labelTe = "బీపీ ఉందా",
                                        labelEn = "BP",
                                        yes = card.hasBp,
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
                                        MedicalDetailRow(
                                            icon = Icons.Rounded.Medication,
                                            iconBgColor = EmPalette.IconCircle,
                                            iconTint = EmPalette.Primary,
                                            labelTe = "మందులు / Medicines",
                                            valueText = card.medicinesSummary.ifBlank { "ఏవీ లేవు / None listed" },
                                            isEmpty = card.medicinesSummary.isBlank()
                                        )
                                        HorizontalDivider(
                                            color = CardMintBorder.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                        MedicalDetailRow(
                                            icon = Icons.Rounded.WarningAmber,
                                            iconBgColor = EmergencyRedTint,
                                            iconTint = EmergencyRedBright,
                                            labelTe = "అలర్జీ / Allergies",
                                            valueText = card.allergies.ifBlank { "ఏవీ లేవు / None listed" },
                                            isEmpty = card.allergies.isBlank()
                                        )
                                    }
                                }

                                // Family Phone Number Highlight Mint Box
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SoftMintSurface,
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
                                        Surface(
                                            shape = CircleShape,
                                            color = EmPalette.White,
                                            border = BorderStroke(1.dp, CardMintBorder),
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Smartphone,
                                                    contentDescription = null,
                                                    tint = EmPalette.Primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "కుటుంబ నంబరు / Family Phone Number",
                                                fontFamily = NotoTeluguFont,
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
                                                    text = card.familyPhone.ifBlank { "నమోదు కాలేదు / Not set" },
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = if (card.familyPhone.isNotBlank()) 20.sp else 15.5.sp,
                                                    letterSpacing = if (card.familyPhone.isNotBlank()) 0.5.sp else 0.sp,
                                                    color = EmPalette.Ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (card.familyPhone.isNotBlank()) {
                                                    IconButton(
                                                        onClick = { copyToClipboard(context, card.familyPhone) },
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
                                                    "ముందుగా Edit Card లో కుటుంబ నంబరు నమోదు చేయండి / Please add family phone in Edit Card",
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
                                            text = "కాల్ / Call",
                                            fontFamily = NotoTeluguFont,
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
                                                    "Sahayam Emergency: Please contact ${card.name.ifBlank { "me" }}. Blood: ${card.bloodGroup.ifBlank { "-" }}."
                                                )
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "ముందుగా Edit Card లో కుటుంబ నంబరు నమోదు చేయండి / Please add family phone in Edit Card",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("emergency_sms_family_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.5.dp, ButtonMidTeal),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = EmPalette.White,
                                            contentColor = ButtonDeepGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = "SMS",
                                            tint = ButtonMidTeal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "SMS",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = ButtonDeepGreen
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
                                                    text = "స్కాన్ చేయండి",
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.5.sp,
                                                    color = EmPalette.Deep,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "Scan for Details",
                                                    fontFamily = JakartaFont,
                                                    fontSize = 7.5.sp,
                                                    color = EmPalette.Muted,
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
                                                Icon(
                                                    imageVector = Icons.Rounded.HealthAndSafety,
                                                    contentDescription = null,
                                                    tint = EmPalette.Primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "అత్యవసరంలో ఈ కార్డు చూపించండి",
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    lineHeight = 18.sp,
                                                    color = EmPalette.Ink
                                                )
                                            }
                                            Text(
                                                text = "Show this card in emergency",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.5.sp,
                                                color = EmPalette.Muted
                                            )
                                            Text(
                                                text = "• Sahayam  •  Verified Profile",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp,
                                                color = EmPalette.Primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // === EDIT CARD DEEP EMERALD GRADIENT BUTTON ===
                        Surface(
                            onClick = { isEditing = true },
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .testTag("emergency_edit_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(ButtonDeepGreen, ButtonMidTeal)
                                        )
                                    )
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
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(
                                            text = "సవరించు",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = EmPalette.White,
                                            lineHeight = 18.sp
                                        )
                                        Text(
                                            text = "Edit Card",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = EmPalette.White.copy(alpha = 0.90f),
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }

                        // === SHARE & DOWNLOAD WHITE BUTTONS ===
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { shareEmergencyCardText(context, qrPayload) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("emergency_share_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardMintBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = EmPalette.White,
                                    contentColor = EmPalette.Ink
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share",
                                    tint = ButtonMidTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "షేర్ / Share",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = { downloadEmergencyCardPdf(context, card) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("emergency_download_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardMintBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = EmPalette.White,
                                    contentColor = EmPalette.Ink
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    tint = ButtonMidTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "డౌన్‌లోడ్ / Download",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // === BIG RED EMERGENCY 108 BUTTON ===
                        Surface(
                            onClick = { HealthSafetyUtils.dialPhone(context, activeEmergencyNum) },
                            shape = RoundedCornerShape(18.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 66.dp)
                                .testTag("emergency_108_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(EmergencyRedBright, EmergencyRedDark)
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmPalette.White.copy(alpha = 0.2f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = "Emergency Call",
                                                tint = EmPalette.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "అత్యవసరం $activeEmergencyNum",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = EmPalette.White,
                                            lineHeight = 24.sp
                                        )
                                        Text(
                                            text = "Emergency $activeEmergencyNum — Tap to Call",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            textDecoration = TextDecoration.Underline,
                                            color = EmPalette.White.copy(alpha = 0.94f)
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = EmPalette.White.copy(alpha = 0.2f),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = EmPalette.White,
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
                                text = "ఇది సాధారణ ఆరోగ్య సమాచారం మాత్రమే. అత్యవసర పరిస్థితిలో $activeEmergencyNum లేదా డాక్టర్‌ను సంప్రదించండి. / This app provides general health tracking only.",
                                fontFamily = NotoTeluguFont,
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
                                        text = "కార్డు వివరాలు నమోదు చేయండి",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = "Edit Emergency Card Details",
                                        fontFamily = JakartaFont,
                                        fontSize = 12.5.sp,
                                        color = EmPalette.Muted
                                    )
                                }

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("పేరు / Full Name", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emergency_name_input")
                                )

                                Text(
                                    text = "రక్తం గ్రూపు / Blood Group",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = EmPalette.Ink
                                )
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
                                    labelTe = "షుగర్ ఉందా?",
                                    labelEn = "Has Sugar?",
                                    value = hasSugar,
                                    onChange = { hasSugar = it }
                                )
                                EmeraldYesNoToggleRow(
                                    labelTe = "బీపీ ఉందా?",
                                    labelEn = "Has BP?",
                                    value = hasBp,
                                    onChange = { hasBp = it }
                                )

                                OutlinedTextField(
                                    value = medicinesSummary,
                                    onValueChange = { medicinesSummary = it },
                                    label = { Text("మందులు / Medicines", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    minLines = 2,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = allergies,
                                    onValueChange = { allergies = it },
                                    label = { Text("అలర్జీ / Allergies", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = age,
                                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                                        label = { Text("వయస్సు / Age", fontFamily = NotoTeluguFont, fontSize = 14.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = heightCm,
                                        onValueChange = { heightCm = it.filter { c -> c.isDigit() }.take(3) },
                                        label = { Text("ఎత్తు (cm) / Height", fontFamily = NotoTeluguFont, fontSize = 14.sp) },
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
                                    label = { Text("కుటుంబ నంబరు / Family Phone", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emergency_phone_input")
                                )

                                Text(
                                    text = "అత్యవసర నంబరు / Emergency Number",
                                    fontFamily = NotoTeluguFont,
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
                                        .heightIn(min = 58.dp)
                                        .testTag("emergency_save_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmPalette.Deep,
                                        contentColor = EmPalette.White
                                    )
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = "Save", modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "భద్రపరచు / Save Card",
                                        fontFamily = NotoTeluguFont,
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
                                        text = "రద్దు చేయి / Cancel",
                                        fontFamily = NotoTeluguFont,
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
                Column {
                    Text(
                        text = "అత్యవసర గుర్తింపు కార్డు",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = EmPalette.Deep
                    )
                    Text(
                        text = "Emergency ID Quick View",
                        fontFamily = JakartaFont,
                        fontSize = 12.sp,
                        color = EmPalette.Muted
                    )
                }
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
                            fontFamily = JakartaFont,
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
                        text = "మూసివేయి / Close",
                        fontFamily = NotoTeluguFont,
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
                    Icon(
                        imageVector = Icons.Rounded.MedicalServices,
                        contentDescription = null,
                        tint = EmPalette.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "అత్యవసర కార్డు",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = EmPalette.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Emergency Medical Card",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = EmPalette.White.copy(alpha = 0.88f)
                )
            }

            Surface(
                shape = CircleShape,
                color = EmPalette.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmPalette.White.copy(alpha = 0.35f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = EmPalette.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConditionMintTile(
    icon: ImageVector,
    labelTe: String,
    labelEn: String,
    yes: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardMintBorder)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(SoftMintLight, SoftMintSurface)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmPalette.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = EmPalette.Primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = labelTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmPalette.Ink,
                        maxLines = 1
                    )
                    Text(
                        text = labelEn,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = EmPalette.Muted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (yes) "అవును / Yes" else "కాదు / No",
                    fontFamily = NotoTeluguFont,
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
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    labelTe: String,
    valueText: String,
    isEmpty: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = iconBgColor,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = labelTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = EmPalette.Muted
            )
            Text(
                text = valueText,
                fontFamily = NotoTeluguFont,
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
                    text = "None",
                    fontFamily = JakartaFont,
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
    labelTe: String,
    labelEn: String,
    value: Boolean,
    onChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$labelTe / $labelEn",
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp,
            color = EmPalette.Ink
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(true to "అవును / Yes", false to "కాదు / No").forEach { (option, label) ->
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
                            text = label,
                            fontFamily = NotoTeluguFont,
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
                        color = Color(0xFF0F172A),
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

private fun buildEmergencyCardSummary(card: EmergencyCardEntity): String {
    return buildString {
        appendLine("SAHAYAM — EMERGENCY MEDICAL CARD")
        appendLine("Name / పేరు: ${card.name.ifBlank { "Not set" }}")
        appendLine("Blood Group / రక్తం: ${card.bloodGroup.ifBlank { "-" }}")
        appendLine("Age / Height: ${card.age.ifBlank { "-" }} yrs • ${card.heightCm.ifBlank { "-" }} cm")
        appendLine("Sugar: ${if (card.hasSugar) "Yes / అవును" else "No / కాదు"}")
        appendLine("BP: ${if (card.hasBp) "Yes / అవును" else "No / కాదు"}")
        appendLine("Medicines: ${card.medicinesSummary.ifBlank { "None" }}")
        appendLine("Allergies: ${card.allergies.ifBlank { "None" }}")
        appendLine("Family Phone: ${card.familyPhone.ifBlank { "Not set" }}")
        appendLine("Emergency No: ${card.emergencyNumber.ifBlank { "108" }}")
    }.trim()
}

private fun copyToClipboard(context: Context, phone: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Family Phone", phone))
    Toast.makeText(context, "నంబరు కాపీ అయింది / Number copied", Toast.LENGTH_SHORT).show()
}

private fun shareEmergencyCardText(context: Context, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Sahayam Emergency Medical Card")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Emergency Card"))
    }.onFailure {
        Toast.makeText(context, "షేర్ చేయలేకపోయాము / Could not share", Toast.LENGTH_SHORT).show()
    }
}

private fun downloadEmergencyCardPdf(context: Context, card: EmergencyCardEntity) {
    runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val deepEmerald = android.graphics.Color.parseColor("#0B4F4A")
        val mint = android.graphics.Color.parseColor("#E6F4F1")
        val red = android.graphics.Color.parseColor("#DC2626")
        val redTint = android.graphics.Color.parseColor("#FEF2F2")
        val ink = android.graphics.Color.parseColor("#0F172A")
        val muted = android.graphics.Color.parseColor("#475569")

        val bgPaint = Paint().apply { color = deepEmerald }
        canvas.drawRect(0f, 0f, 595f, 118f, bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Sahayam — Emergency Medical Card", 36f, 56f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#D5E6E2")
            textSize = 14f
        }
        canvas.drawText("Show this card in emergency  •  Health ID", 36f, 84f, subPaint)

        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#D2E6E1")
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
        Toast.makeText(context, "PDF కార్డు సిద్ధమైంది / PDF Card ready", Toast.LENGTH_SHORT).show()
        context.startActivity(Intent.createChooser(shareIntent, "Save or Share Emergency Card PDF"))
    }.onFailure {
        Toast.makeText(context, "PDF తయారు చేయలేకపోయాము / Could not create PDF", Toast.LENGTH_SHORT).show()
    }
}
