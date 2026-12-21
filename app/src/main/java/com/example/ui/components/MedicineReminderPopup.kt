package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.MedicineEntity
import com.example.data.PhotoStorage
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.EmergencyDarkRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.MedicineReminderUtils

@Composable
fun MedicineReminderPopup(
    medicine: MedicineEntity,
    userName: String,
    isMissed: Boolean,
    minutesOverdue: Int = 0,
    familyPhone: String = "",
    autoSpeak: Boolean = true,
    onTaken: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val speakTe = rememberLocalizedSpeaker(AppLanguage.TE)
    val message = remember(userName, medicine.id, medicine.name, medicine.timeLabel, medicine.category, isMissed) {
        MedicineReminderUtils.buildReminderAnnouncement(
            userName = userName,
            medicine = medicine,
            isMissedFollowUp = isMissed
        )
    }

    LaunchedEffect(medicine.id, isMissed, autoSpeak) {
        if (autoSpeak) {
            speakTe(message.spokenTe, message.spokenEn, 1)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "reminderPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconPulse"
    )

    val photoBitmap = remember(medicine.photoPath) {
        PhotoStorage.loadBitmap(medicine.photoPath)
    }

    val headerColors = if (isMissed) {
        listOf(EmergencyCrimson, EmergencyDarkRed)
    } else {
        listOf(PrimaryTeal, TealGradientDark)
    }
    val accentBg = if (isMissed) SugarRedTint else TealTint
    val accentBorder = if (isMissed) EmergencyCrimson else PrimaryTeal
    val accentText = if (isMissed) EmergencyDarkRed else TealGradientDark

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .testTag("medicine_reminder_popup"),
            shape = RoundedCornerShape(28.dp),
            color = SurfaceWhite,
            shadowElevation = 18.dp,
            border = BorderStroke(2.5.dp, accentBorder.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Hero Gradient Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(headerColors))
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .scale(pulseScale)
                                .background(Color.White.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMissed) Icons.Rounded.Warning else Icons.Rounded.NotificationsActive,
                                contentDescription = message.titleTe,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Text(
                            text = message.titleTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = message.titleEn,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Medicine Strip Photo / 3D Artwork Row
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = accentBg,
                        border = BorderStroke(1.5.dp, accentBorder.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (photoBitmap != null) {
                                Image(
                                    bitmap = photoBitmap.asImageBitmap(),
                                    contentDescription = medicine.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.img_meds_icon_1797827056334),
                                    contentDescription = medicine.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = medicine.name,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    lineHeight = 24.sp,
                                    color = InkPrimary
                                )
                                val detailText = buildString {
                                    if (medicine.dose.isNotBlank()) append(medicine.dose).append(" • ")
                                    append("⏰ ").append(message.displayTimeTe)
                                }
                                Text(
                                    text = detailText,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = accentText
                                )
                            }
                        }
                    }

                    // Overdue Badge
                    if (isMissed && minutesOverdue >= 1) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CautionAmberTint,
                            border = BorderStroke(1.5.dp, CautionAmber)
                        ) {
                            Text(
                                text = "⏰ ${MedicineReminderUtils.formatOverdueLabelTe(minutesOverdue)}",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Personalized Telugu Reminder Sentence
                    Text(
                        text = message.bodyTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = message.bodyEn,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )

                    // Speak Again Button
                    OutlinedButton(
                        onClick = { speakTe(message.spokenTe, message.spokenEn, 1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("reminder_speak_again_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, accentBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "మళ్లీ వినండి / Speak Again",
                            tint = accentText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "మళ్లీ వినండి / Speak Again",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = accentText
                        )
                    }

                    // Primary Big Green Taken Button
                    Button(
                        onClick = onTaken,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("reminder_taken_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "వేసుకున్నాను",
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "వేసుకున్నాను / Taken",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    // Snooze 10 Min Button (will pop up again!)
                    OutlinedButton(
                        onClick = onSnooze,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("reminder_snooze_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, PrimaryTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "10 నిమిషాల్లో గుర్తుచేయండి",
                            tint = MedGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "10 నిమిషాల్లో మళ్లీ గుర్తుచేయండి / Snooze",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MedGreenDark
                        )
                    }

                    // Missed-dose 1-tap Family Alert via WhatsApp or SMS
                    if (isMissed) {
                        val alertName = userName.trim().ifBlank { "కుటుంబ సభ్యుడు" }
                        val alertMsg = buildString {
                            append("⚠️ సహాయం అలర్ట్: $alertName గారు ")
                            append("${message.displayTimeTe} కు వేసుకోవాల్సిన ")
                            append("${medicine.name} ")
                            if (medicine.dose.isNotBlank()) append("(${medicine.dose}) ")
                            append("టాబ్లెట్ ఇంకా వేసుకోలేదు. దయచేసి ఫోన్ చేసి గుర్తు చేయండి.")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    HealthSafetyUtils.sendWhatsAppAlert(context, familyPhone, alertMsg)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_alert_family_whatsapp_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MedGreenDark,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = "WhatsApp Alert", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("WhatsApp అలర్ట్", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    HealthSafetyUtils.sendSms(context, familyPhone, alertMsg)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("reminder_alert_family_sms_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, EmergencyCrimson)
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = "SMS Alert", tint = EmergencyDarkRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("SMS అలర్ట్", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = EmergencyDarkRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
