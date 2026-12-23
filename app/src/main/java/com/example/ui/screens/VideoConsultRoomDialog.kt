package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.sahayam.EmPalette
import com.example.ui.theme.JakartaFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.locText

data class VideoConsultRoomData(
    val doctorName: String,
    val doctorPhone: String,
    val dateLabel: String,
    val timeSlot: String,
    val symptoms: String,
    val roomUrl: String
)

private fun isValidHttpsVideoUrl(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length > 12
}

fun shareVideoRoomOnWhatsApp(
    context: Context,
    room: VideoConsultRoomData,
    language: AppLanguage
) {
    val safeUrl = room.roomUrl.trim()
    val msg = buildString {
        append("నమస్తే ${room.doctorName} గారు 🙏\n")
        append("VelaCare Video Consultation Details:\n")
        append("📅 Date: ${room.dateLabel}\n")
        append("⏰ Time: ${room.timeSlot}\n")
        if (room.symptoms.isNotBlank()) {
            append("🩺 Problem: ${room.symptoms}\n")
        }
        append("\n🎥 Video Call Link:\n$safeUrl")
    }
    val digits = room.doctorPhone.filter { it.isDigit() }
    val waNumber = when {
        digits.length == 10 -> "91$digits"
        digits.length >= 11 -> digits
        else -> ""
    }
    val waIntent = if (waNumber.isNotBlank()) {
        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber?text=${Uri.encode(msg)}"))
    } else {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
    }
    runCatching {
        context.startActivity(
            if (waNumber.isNotBlank()) waIntent else Intent.createChooser(waIntent, "Share Video Link")
        )
    }.onFailure {
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
        runCatching {
            context.startActivity(Intent.createChooser(fallback, "Share Video Link"))
        }.onFailure {
            Toast.makeText(
                context,
                locText(language, "Unable to open share app", "షేర్ యాప్ ఓపెన్ కాలేదు", "शेयर ऐप नहीं खुला", "பகிர்வு செயலி திறக்கவில்லை", "ಶೇರ್ ಆಪ್ ತೆರೆಯಲಿಲ್ಲ"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

fun openVideoRoomUrl(
    context: Context,
    rawUrl: String,
    language: AppLanguage
) {
    val cleanUrl = rawUrl.trim()
    if (!isValidHttpsVideoUrl(cleanUrl)) {
        Toast.makeText(
            context,
            locText(
                language,
                en = "Please enter a valid https:// video link",
                te = "సరైన https:// వీడియో లింక్ ఇవ్వండి",
                hi = "सही https:// वीडियो लिंक दर्ज करें",
                ta = "சரியான https:// வீடியோ இணைப்பை உள்ளிடவும்",
                kn = "ಸರಿಯಾದ https:// ವೀಡಿಯೊ ಲಿಂಕ್ ನೀಡಿ"
            ),
            Toast.LENGTH_SHORT
        ).show()
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)))
    }.onFailure {
        Toast.makeText(
            context,
            locText(
                language,
                en = "No browser app found to open the video room",
                te = "వీడియో రూమ్ ఓపెన్ చేయడానికి బ్రౌజర్ యాప్ లేదు",
                hi = "वीडियो रूम खोलने के लिए ब्राउज़र ऐप नहीं मिला",
                ta = "வீடியோ அறையைத் திறக்க உலாவி இல்லை",
                kn = "ವೀಡಿಯೊ ರೂಮ್ ತೆರೆಯಲು ಬ್ರೌಸರ್ ಆಪ್ ಇಲ್ಲ"
            ),
            Toast.LENGTH_SHORT
        ).show()
    }
}

/**
 * In-app Video Consultancy Setup & Waiting Room Dialog.
 * Checks real Camera & Mic permissions, manages unique Jitsi / custom Google Meet / Zoom links,
 * lets user copy or share the link via WhatsApp to the doctor, and joins the live call.
 */
@Composable
fun VideoConsultRoomDialog(
    room: VideoConsultRoomData,
    language: AppLanguage,
    fontFamily: FontFamily,
    onSaveRoomUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMic by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var roomUrlText by remember(room.roomUrl) { mutableStateOf(room.roomUrl) }
    var isEditingLink by remember { mutableStateOf(false) }

    val mediaPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCamera = result[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasMic = result[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = EmPalette.MintBg,
            border = BorderStroke(1.5.dp, EmPalette.Primary.copy(alpha = 0.25f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("video_consult_room_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(EmPalette.Deep, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = locText(
                                    language,
                                    en = "Video Consultancy Room",
                                    te = "వీడియో కన్సల్టేషన్ రూమ్",
                                    hi = "वीडियो परामर्श रूम",
                                    ta = "வீடியோ ஆலோசனை அறை",
                                    kn = "ವೀಡಿಯೊ ಸಮಾಲೋಚನೆ ಕೊಠಡಿ"
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = "${room.doctorName} • ${room.timeSlot}",
                                fontFamily = fontFamily,
                                fontSize = 12.sp,
                                color = EmPalette.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = EmPalette.Deep
                        )
                    }
                }

                // Device Ready Check Card (Camera & Mic permissions)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = locText(
                                language,
                                en = "Pre-Call Device Check",
                                te = "కాల్ ముందు కెమెరా & మైక్ చెక్",
                                hi = "कॉल से पहले कैमरा व माइक जांच",
                                ta = "அழைப்பு முன் கேமரா & மைக் சரிபார்ப்பு",
                                kn = "ಕರೆ ಮುನ್ನ ಕ್ಯಾಮೆರಾ & ಮೈಕ್ ಪರಿಶೀಲನೆ"
                            ),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmPalette.Deep
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeviceCheckChip(
                                icon = Icons.Rounded.Videocam,
                                label = locText(language, "Camera", "కెమెరా", "कैमरा", "கேமரா", "ಕ್ಯಾಮೆರಾ"),
                                ready = hasCamera,
                                fontFamily = fontFamily,
                                modifier = Modifier.weight(1f)
                            )
                            DeviceCheckChip(
                                icon = Icons.Rounded.Mic,
                                label = locText(language, "Mic", "మైక్", "माइक", "மைக்", "ಮೈಕ್"),
                                ready = hasMic,
                                fontFamily = fontFamily,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (!hasCamera || !hasMic) {
                            OutlinedButton(
                                onClick = {
                                    mediaPermLauncher.launch(
                                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmPalette.Orange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("video_allow_permissions_button")
                            ) {
                                Text(
                                    text = locText(
                                        language,
                                        en = "Allow Camera & Microphone",
                                        te = "కెమెరా & మైక్ అనుమతి ఇవ్వండి",
                                        hi = "कैमरा और माइक अनुमति दें",
                                        ta = "கேமரா & மைக் அனுமதி அளிக்கவும்",
                                        kn = "ಕ್ಯಾಮೆರಾ & ಮೈಕ್ ಅನುಮತಿ ನೀಡಿ"
                                    ),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Orange
                                )
                            }
                        }
                    }
                }

                // Video Room Link Card (Auto Jitsi link or Custom Google Meet / Zoom link)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = locText(
                                    language,
                                    en = "🔗 Video Meeting Link",
                                    te = "🔗 వీడియో మీటింగ్ లింక్",
                                    hi = "🔗 वीडियो मीटिंग लिंक",
                                    ta = "🔗 வீடியோ மீட்டிங் இணைப்பு",
                                    kn = "🔗 ವೀಡಿಯೊ ಮೀಟಿಂಗ್ ಲಿಂಕ್"
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmPalette.Deep
                            )
                            IconButton(
                                onClick = { isEditingLink = !isEditingLink },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit video link",
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        if (isEditingLink) {
                            OutlinedTextField(
                                value = roomUrlText,
                                onValueChange = { roomUrlText = it },
                                placeholder = { Text("https://meet.google.com/...", fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmPalette.Primary,
                                    unfocusedBorderColor = EmPalette.Border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("video_room_url_input")
                            )
                            Button(
                                onClick = {
                                    val clean = roomUrlText.trim()
                                    if (isValidHttpsVideoUrl(clean)) {
                                        onSaveRoomUrl(clean)
                                        isEditingLink = false
                                        Toast.makeText(
                                            context,
                                            locText(language, "Video link saved", "వీడియో లింక్ సేవ్ అయింది", "वीडियो लिंक सेव हुआ", "இணைப்பு சேமிக்கப்பட்டது", "ಲಿಂಕ್ ಉಳಿಸಲಾಗಿದೆ"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            locText(language, "Enter a valid https:// link", "సరైన https:// లింక్ ఇవ్వండి", "सही https:// लिंक दर्ज करें", "சரியான https:// இணைப்பை இடவும்", "ಸರಿಯಾದ https:// ಲಿಂಕ್ ನೀಡಿ"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Deep),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = locText(language, "Save Link", "లింక్ సేవ్", "लिंक सेव करें", "சேமி", "ಉಳಿಸಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmPalette.MintBg,
                                border = BorderStroke(1.dp, EmPalette.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = roomUrlText,
                                    fontFamily = JakartaFont,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Deep,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Text(
                                text = locText(
                                    language,
                                    en = "Share this link with your doctor on WhatsApp, or tap edit to paste a Google Meet / Zoom link.",
                                    te = "ఈ లింక్‌ను డాక్టర్‌కు WhatsApp ద్వారా పంపండి లేదా మీ Google Meet / Zoom లింక్ పేస్ట్ చేయండి.",
                                    hi = "यह लिंक डॉक्टर को WhatsApp पर भेजें या Google Meet / Zoom लिंक पेस्ट करें।",
                                    ta = "இந்த இணைப்பை WhatsApp இல் பகிரவும் அல்லது Google Meet இணைப்பை ஒட்டவும்.",
                                    kn = "ಈ ಲಿಂಕ್ ಅನ್ನು WhatsApp ನಲ್ಲಿ ಹಂಚಿಕೊಳ್ಳಿ ಅಥವಾ Google Meet ಲಿಂಕ್ ಅಂಟಿಸಿ."
                                ),
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                color = EmPalette.Muted,
                                lineHeight = 15.sp
                            )
                        }

                        // Copy + WhatsApp Share buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cb?.setPrimaryClip(ClipData.newPlainText("VelaCare Video Link", roomUrlText.trim()))
                                    Toast.makeText(
                                        context,
                                        locText(language, "Link copied!", "లింక్ కాపీ అయింది!", "लिंक कॉपी हुआ!", "இணைப்பு நகலெடுக்கப்பட்டது!", "ಲಿಂಕ್ ಕಾಪಿ ಆಗಿದೆ!"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmPalette.Deep),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("video_copy_link_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = locText(language, "Copy Link", "కాపీ", "कॉपी", "நகல்", "ಕಾಪಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = EmPalette.Deep,
                                    maxLines = 1
                                )
                            }
                            Button(
                                onClick = {
                                    shareVideoRoomOnWhatsApp(
                                        context = context,
                                        room = room.copy(roomUrl = roomUrlText.trim()),
                                        language = language
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 48.dp)
                                    .testTag("video_share_whatsapp_button")
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = locText(language, "Send to Doctor", "WhatsApp లింక్", "WhatsApp भेजें", "WhatsApp பகிர்", "WhatsApp ಕಳುಹಿಸಿ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Primary Join Video Call Button
                Button(
                    onClick = {
                        onSaveRoomUrl(roomUrlText.trim())
                        openVideoRoomUrl(context, roomUrlText, language)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Orange,
                        contentColor = EmPalette.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("video_join_live_call_button")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(21.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = locText(
                            language,
                            en = "Join Video Call Now",
                            te = "ఇప్పుడే వీడియో కాల్‌లో చేరండి",
                            hi = "अभी वीडियो कॉल जॉइन करें",
                            ta = "இப்போது வீடியோ அழைப்பில் சேரவும்",
                            kn = "ಈಗಲೇ ವೀಡಿಯೊ ಕರೆಯಲ್ಲಿ ಸೇರಿ"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }

                if (room.doctorPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = { HealthSafetyUtils.dialPhone(context, room.doctorPhone) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmPalette.Deep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = EmPalette.Deep, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = locText(
                                language,
                                en = "Backup: Voice Call Doctor",
                                te = "బ్యాకప్: డాక్టర్‌కు ఫోన్ కాల్",
                                hi = "बैकअप: डॉक्टर को फ़ोन कॉल",
                                ta = "மாற்று: மருத்துவருக்கு அழை",
                                kn = "ಬ್ಯಾಕಪ್: ವೈದ್ಯರಿಗೆ ಕರೆ"
                            ),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = EmPalette.Deep
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCheckChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    ready: Boolean,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (ready) EmPalette.Mint else EmPalette.CardCream,
        border = BorderStroke(1.dp, if (ready) EmPalette.Primary.copy(alpha = 0.35f) else EmPalette.Orange.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ready) EmPalette.Primary else EmPalette.Orange,
                modifier = Modifier.size(16.dp)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmPalette.Deep,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (ready) "$label OK" else "$label Off",
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = EmPalette.Deep,
                maxLines = 1
            )
        }
    }
}
