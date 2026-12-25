package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.VelaCareSupportCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.MpinVerifyResult
import com.example.data.OtpVerifyResult
import com.example.data.SahayamFamilyMember
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.firebase.PhoneAuthEvent
import com.example.firebase.mapPhoneAuthError
import com.example.firebase.startPhoneVerification
import com.example.firebase.verifyPhoneOtpAndSignIn
import com.google.firebase.auth.PhoneAuthProvider
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

private val PROFILE_LANGUAGES = listOf("English", "Telugu", "Hindi", "Tamil", "Kannada")

/**
 * Screen 6 — Corporate Premium Profile & Family Hub.
 * Photo picker, Name/Age/Mobile/Blood Group/Weight/Height, Language switcher, Family Members, Settings, Help, Logout.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SahayamProfileScreen(
    user: SahayamUserProfile,
    profilePhotoPath: String?,
    familyMembers: List<SahayamFamilyMember>,
    onUpdatePhoto: (String) -> Unit,
    onUpdateUser: (SahayamUserProfile) -> Unit,
    onSaveFamilyMembers: (List<SahayamFamilyMember>) -> Unit,
    onOpenEmergencyCard: () -> Unit,
    onOpenFamilyShare: () -> Unit,
    onOpenUpgrade: () -> Unit = {},
    onOpenReferral: () -> Unit = {},
    onOpenPartner: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalSahayamStrings.current
    val userStore = remember(context) { SahayamUserStore(context) }
    val openPhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdatePhoto)

    var showEditHealth by remember { mutableStateOf(false) }
    var showAddFamily by remember { mutableStateOf(false) }
    var showMpinDialog by remember { mutableStateOf(false) }
    var hasMpin by remember(user.fullNumber) { mutableStateOf(userStore.hasMpin(user.fullNumber)) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("sahayam_profile_screen"),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // Compact Profile Banner Hero Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmPalette.Deep,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderBannerBackground(
                bannerRes = R.drawable.img_elder_avatar_1797827054360,
                isSquareArt = true,
                cornerShape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatar(
                        photoPath = profilePhotoPath,
                        size = 64.dp,
                        borderColor = EmPalette.Mint,
                        borderWidth = 2.dp,
                        showCameraBadge = true,
                        contentDescription = user.name,
                        onClick = openPhotoPicker,
                        modifier = Modifier.testTag("profile_photo_button")
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = s.profileTitle,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = EmPalette.Mint
                        )
                        Text(
                            text = user.name,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.White,
                            maxLines = 1
                        )
                        Text(
                            text = "${user.fullNumber}  •  ${user.role}",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = EmPalette.Mint,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, EmPalette.Mint.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${s.profileAgePrefix} ${user.age} ${s.yearsShort}",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = EmPalette.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Vitals Summary: Blood Group | Weight | Height
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.profileHealthMetrics, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                    TextButton(onClick = { showEditHealth = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.Edit, null, tint = EmPalette.Primary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.edit, color = EmPalette.Primary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricBox(
                        label = s.profileBlood,
                        value = user.bloodGroup,
                        modifier = Modifier.weight(1f),
                        bgColor = EmPalette.AlertTint,
                        valueColor = EmPalette.AlertRed,
                        imageRes = R.drawable.img_emergency_blood_1797932585205
                    )
                    MetricBox(
                        label = s.profileWeight,
                        value = "${user.weightKg} kg",
                        modifier = Modifier.weight(1f),
                        bgColor = EmPalette.Mint,
                        valueColor = EmPalette.Ink,
                        imageRes = R.drawable.img_weight_scale_icon_1797933539572
                    )
                    MetricBox(
                        label = s.profileHeight,
                        value = "${user.heightCm} cm",
                        modifier = Modifier.weight(1f),
                        bgColor = EmPalette.CardPeach,
                        valueColor = EmPalette.Ink,
                        imageRes = R.drawable.img_elder_avatar_1797827054360
                    )
                }
            }
        }

        // Language Switcher: English (Default), Telugu, Hindi, Tamil, Kannada
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.profileAppLanguage, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PROFILE_LANGUAGES.forEach { lang ->
                        val active = user.language.equals(lang, ignoreCase = true)
                        Surface(
                            onClick = {
                                onUpdateUser(user.copy(language = lang))
                                Toast.makeText(context, "${s.profileLangChanged}: $lang", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text(
                                    text = when (lang) {
                                        "Telugu" -> "తెలుగు"
                                        "Hindi" -> "हिन्दी"
                                        "Tamil" -> "தமிழ்"
                                        "Kannada" -> "ಕನ್ನಡ"
                                        else -> "English"
                                    },
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (active) EmPalette.White else EmPalette.Deep
                                )
                            }
                        }
                    }
                }
            }
        }

        // Family Members Section
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.profileFamilyContacts, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = EmPalette.Deep)
                    Surface(
                        onClick = { showAddFamily = true },
                        shape = RoundedCornerShape(10.dp),
                        color = EmPalette.Mint,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = EmPalette.Deep, modifier = Modifier.size(18.dp))
                            Text(s.add, color = EmPalette.Deep, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                }

                if (familyMembers.isEmpty()) {
                    Text(
                        text = s.profileFamilyEmpty,
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = EmPalette.Muted
                    )
                } else {
                    familyMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmPalette.MintBg, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = EmPalette.Ink)
                                Text("${member.relation} • ${member.phone}", fontFamily = NotoTeluguFont, fontSize = 12.5.sp, color = EmPalette.Muted)
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        val clean = member.phone.filter { it.isDigit() || it == '+' }
                                        if (clean.isNotBlank()) {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Call, "Call", tint = EmPalette.Primary)
                                }
                                IconButton(
                                    onClick = {
                                        onSaveFamilyMembers(familyMembers.filterNot { it.id == member.id })
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = EmPalette.Muted)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Partner Self Registration CTA
        val profileLang = com.example.utils.LocalSahayamLang.current
        Surface(
            onClick = onOpenPartner,
            shape = RoundedCornerShape(14.dp),
            color = EmPalette.Deep,
            border = BorderStroke(1.5.dp, EmPalette.Orange),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("profile_partner_join_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = com.example.ui.partner.partnerCtaTitle(profileLang),
                        style = com.example.ui.partner.partnerTextStyle(
                            lang = profileLang,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmPalette.White,
                            lineHeight = 20.sp
                        )
                    )
                    Text(
                        text = com.example.ui.partner.partnerCtaSubtitle(profileLang),
                        style = com.example.ui.partner.partnerTextStyle(
                            lang = profileLang,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmPalette.MintBg,
                            lineHeight = 16.sp
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = EmPalette.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Admin Panel CTA — strictly visible ONLY to the verified admin email
        if (com.example.ui.partner.rememberIsVerifiedAdmin()) {
            Surface(
                onClick = onOpenAdminPanel,
                shape = RoundedCornerShape(14.dp),
                color = EmPalette.Orange,
                border = BorderStroke(1.5.dp, EmPalette.Deep),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("profile_admin_panel_button")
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = EmPalette.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = com.example.ui.partner.pt(
                                    profileLang,
                                    en = "Admin Panel",
                                    te = "అడ్మిన్ ప్యానెల్",
                                    hi = "एडमिन पैनल",
                                    ta = "நிர்வாகப் பலகம்",
                                    kn = "ಆಡ್ಮಿನ್ ಪ್ಯಾನೆಲ್",
                                    es = "Panel Admin"
                                ),
                                style = com.example.ui.partner.partnerTextStyle(
                                    lang = profileLang,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmPalette.White,
                                    lineHeight = 20.sp
                                )
                            )
                            Text(
                                text = com.example.ui.partner.pt(
                                    profileLang,
                                    en = "Manage users, partners, bookings & reports",
                                    te = "యూజర్లు, పార్ట్‌నర్లు, బుకింగ్స్ & రిపోర్ట్స్",
                                    hi = "यूज़र, पार्टनर, बुकिंग और रिपोर्ट प्रबंधित करें",
                                    ta = "பயனர்கள், கூட்டாளர்கள் & புகார்களை நிர்வகிக்கவும்",
                                    kn = "ಬಳಕೆದಾರರು, ಪಾಲುದಾರರು & ವರದಿಗಳನ್ನು ನಿರ್ವಹಿಸಿ",
                                    es = "Gestionar usuarios, socios, reservas y reportes"
                                ),
                                style = com.example.ui.partner.partnerTextStyle(
                                    lang = profileLang,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = EmPalette.White.copy(alpha = 0.92f),
                                    lineHeight = 16.sp
                                )
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = EmPalette.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Profile Action Rows (Pure Single-Language + Emoji Icons)
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileRow(Icons.Rounded.Badge, s.profileEmergencyCard, onOpenEmergencyCard, imageRes = R.drawable.img_health_shield_1797913273586)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.Groups, s.profileFamilyCode, onOpenFamilyShare, imageRes = R.drawable.img_family_group_icon_1797933515877)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.CardGiftcard, s.profileReferral, onOpenReferral, imageRes = R.drawable.img_referral_gift_icon_1797933518467)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.WorkspacePremium, s.profileUpgrade, onOpenUpgrade, imageRes = R.drawable.img_premium_crown_icon_1797933539328)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(
                    icon = Icons.Rounded.Lock,
                    label = "${s.mpinProfileRow} (${if (hasMpin) s.mpinStatusOn else s.mpinStatusOff})",
                    onClick = { showMpinDialog = true },
                    imageRes = R.drawable.img_lock_pin_icon_1797933539198
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.Rounded.Settings, s.profileSettings, onOpenSettings, imageRes = R.drawable.img_settings_gear_icon_1797933543238)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.AutoMirrored.Rounded.HelpOutline, s.profileHelp, { showHelpDialog = true }, imageRes = R.drawable.img_help_support_icon_1797933568228)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                ProfileRow(Icons.AutoMirrored.Rounded.Logout, s.profileLogout, { showLogoutConfirm = true }, isDanger = true)
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
    }

    if (showEditHealth) {
        EditHealthDialog(
            user = user,
            onDismiss = { showEditHealth = false },
            onSave = { name, age, bg, wt, ht ->
                onUpdateUser(user.copy(name = name, age = age, bloodGroup = bg, weightKg = wt, heightCm = ht))
                showEditHealth = false
            }
        )
    }

    if (showAddFamily) {
        AddFamilyDialog(
            onDismiss = { showAddFamily = false },
            onAdd = { name, relation, phone ->
                onSaveFamilyMembers(
                    familyMembers + SahayamFamilyMember(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        relation = relation,
                        phone = phone
                    )
                )
                showAddFamily = false
            }
        )
    }

    if (showMpinDialog) {
        ManageMpinDialog(
            hasMpin = hasMpin,
            userPhone = user.fullNumber,
            maskedPhone = SahayamUserStore.maskPhone(user.countryCode, user.mobile, user.fullNumber),
            userStore = userStore,
            onDismiss = { showMpinDialog = false },
            onUpdated = { enabled ->
                hasMpin = enabled
                showMpinDialog = false
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = EmPalette.White,
            title = { Text(s.profileHelp, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, color = EmPalette.Deep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.profileHelpBody,
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = EmPalette.Ink,
                        lineHeight = 20.sp
                    )
                    VelaCareSupportCard(
                        language = com.example.utils.LocalSahayamLang.current,
                        issueTopic = "App / Booking / Payment Support",
                        compact = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertTint, contentColor = EmPalette.AlertRed)
                ) {
                    Text(s.profileCall108, fontWeight = FontWeight.Bold, color = EmPalette.AlertRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text(s.ok, color = EmPalette.Muted) }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = EmPalette.White,
            title = { Text(s.profileLogoutConfirmTitle, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, color = EmPalette.Deep) },
            text = {
                Text(
                    text = s.profileLogoutConfirmBody,
                    fontFamily = NotoTeluguFont,
                    fontSize = 15.sp,
                    color = EmPalette.Ink
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed)
                ) {
                    Text(s.profileLogout, color = EmPalette.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutConfirm = false }) {
                    Text(s.cancel, color = EmPalette.Ink)
                }
            }
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    bgColor: androidx.compose.ui.graphics.Color = EmPalette.Mint,
    valueColor: androidx.compose.ui.graphics.Color = EmPalette.Ink,
    @DrawableRes imageRes: Int? = null
) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (imageRes != null) {
            Surface(
                shape = CircleShape,
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.size(28.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
        }
        Text(value, fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = valueColor)
        Text(label, fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = EmPalette.Deep)
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isDanger: Boolean = false,
    @DrawableRes imageRes: Int? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isDanger) EmPalette.AlertTint else EmPalette.IconYellow,
                border = if (imageRes != null) BorderStroke(1.dp, EmPalette.Border) else null,
                modifier = Modifier.size(34.dp)
            ) {
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = if (isDanger) EmPalette.AlertRed else EmPalette.Deep, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = label,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = if (isDanger) EmPalette.AlertRed else EmPalette.Ink
            )
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = EmPalette.Muted, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun EditHealthDialog(
    user: SahayamUserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, age: String, bg: String, wt: String, ht: String) -> Unit
) {
    val s = LocalSahayamStrings.current
    var name by remember { mutableStateOf(user.name) }
    var age by remember { mutableStateOf(user.age) }
    var bg by remember { mutableStateOf(user.bloodGroup) }
    var wt by remember { mutableStateOf(user.weightKg) }
    var ht by remember { mutableStateOf(user.heightCm) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = EmPalette.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.profileEditTitle, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmPalette.Deep)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(s.profileNameLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text(s.loginAge) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bg,
                        onValueChange = { bg = it.take(5) },
                        label = { Text(s.profileBlood) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = wt,
                        onValueChange = { wt = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("${s.profileWeight} (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ht,
                        onValueChange = { ht = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("${s.profileHeight} (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(s.cancel, color = EmPalette.Muted) }
                    Button(
                        onClick = {
                            onSave(
                                name.trim().ifBlank { user.name },
                                age.ifBlank { user.age },
                                bg.trim().ifBlank { "O+" },
                                wt.ifBlank { "68" },
                                ht.ifBlank { "165" }
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                    ) { Text(s.save, color = EmPalette.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AddFamilyDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    val s = LocalSahayamStrings.current
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Son") }
    var phone by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = EmPalette.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.profileAddFamilyTitle, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmPalette.Deep)
                OutlinedTextField(value = name, onValueChange = { name = it.take(30) }, label = { Text(s.profileNameLabel) }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = relation, onValueChange = { relation = it.take(24) }, label = { Text(s.profileRelationLabel) }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(14) }, label = { Text(s.profilePhoneLabel) }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(s.cancel, color = EmPalette.Muted) }
                    Button(
                        onClick = { if (name.isNotBlank() && phone.length >= 8) onAdd(name.trim(), relation.trim(), phone.trim()) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                    ) { Text(s.add, color = EmPalette.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ManageMpinDialog(
    hasMpin: Boolean,
    userPhone: String,
    maskedPhone: String,
    userStore: SahayamUserStore,
    onDismiss: () -> Unit,
    onUpdated: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isTelugu = LocalSahayamLang.current == AppLanguage.TE
    val s = LocalSahayamStrings.current
    var mode by remember { mutableStateOf("MANAGE") } // "MANAGE", "FORGOT_OTP", "RESET_PIN"
    var currentPin by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    var otpLockSeconds by remember { mutableIntStateOf(userStore.otpLockRemainingSeconds()) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mode, otpLockSeconds) {
        if (mode == "FORGOT_OTP" && otpLockSeconds > 0) {
            delay(1000L)
            otpLockSeconds = userStore.otpLockRemainingSeconds()
            if (otpLockSeconds == 0) errorMsg = null
        }
    }

    LaunchedEffect(mode, resendSeconds) {
        if (mode == "FORGOT_OTP" && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    val sendResetSms: (Boolean) -> Unit = { isResend ->
        isSendingOtp = true
        errorMsg = null
        startPhoneVerification(
            context = context,
            e164Phone = userPhone,
            resendToken = if (isResend) resendToken else null
        ) { event ->
            when (event) {
                is PhoneAuthEvent.CodeSent -> {
                    isSendingOtp = false
                    verificationId = event.verificationId
                    resendToken = event.resendToken
                    otpInput = ""
                    resendSeconds = 30
                    mode = "FORGOT_OTP"
                }
                is PhoneAuthEvent.Verified -> {
                    isSendingOtp = false
                    isVerifyingOtp = false
                    userStore.recordOtpVerificationSuccess()
                    otpInput = ""
                    newPin = ""
                    confirmPin = ""
                    errorMsg = null
                    mode = "RESET_PIN"
                }
                is PhoneAuthEvent.Error -> {
                    isSendingOtp = false
                    isVerifyingOtp = false
                    verificationId = ""
                    resendToken = null
                    errorMsg = event.localized(isTelugu)
                    mode = "FORGOT_OTP"
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = EmPalette.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (mode) {
                    "FORGOT_OTP" -> {
                        Text(
                            text = s.mpinResetOtpTitle,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.Deep
                        )
                        Text(
                            text = maskedPhone,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = EmPalette.Muted
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.Mint,
                            border = BorderStroke(1.dp, EmPalette.Border)
                        ) {
                            Text(
                                text = s.loginDemoOtpHint,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = EmPalette.Deep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = {
                                if (otpLockSeconds == 0 && !isVerifyingOtp) {
                                    otpInput = it.filter { c -> c.isDigit() }.take(6)
                                    errorMsg = null
                                }
                            },
                            enabled = otpLockSeconds == 0 && !isVerifyingOtp,
                            label = { Text(s.mpinOtpLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmPalette.Deep,
                                unfocusedBorderColor = EmPalette.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_mpin_otp_input")
                        )
                        if (otpLockSeconds > 0 || errorMsg != null) {
                            Text(
                                text = if (otpLockSeconds > 0) "${s.mpinOtpLockedMsg} ${otpLockSeconds}s" else errorMsg.orEmpty(),
                                color = EmPalette.AlertRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        Button(
                            onClick = {
                                if (otpInput.length != 6) {
                                    errorMsg = if (isTelugu) "6 అంకెల OTP నమోదు చేయండి" else "Enter the 6-digit OTP"
                                } else {
                                    isVerifyingOtp = true
                                    errorMsg = null
                                    scope.launch {
                                        val res = verifyPhoneOtpAndSignIn(verificationId, otpInput)
                                        isVerifyingOtp = false
                                        res.onSuccess {
                                            userStore.recordOtpVerificationSuccess()
                                            otpInput = ""
                                            newPin = ""
                                            confirmPin = ""
                                            errorMsg = null
                                            mode = "RESET_PIN"
                                        }.onFailure { err ->
                                            otpInput = ""
                                            val rate = userStore.recordOtpVerificationFailure()
                                            if (rate is OtpVerifyResult.LockedOut) {
                                                otpLockSeconds = rate.remainingSeconds
                                            }
                                            errorMsg = mapPhoneAuthError(err).localized(isTelugu)
                                        }
                                    }
                                }
                            },
                            enabled = otpLockSeconds == 0 && !isVerifyingOtp && !isSendingOtp,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmPalette.Orange,
                                contentColor = EmPalette.White,
                                disabledContainerColor = EmPalette.Mint,
                                disabledContentColor = EmPalette.Deep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("profile_mpin_otp_verify_button")
                        ) {
                            if (isVerifyingOtp || isSendingOtp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = EmPalette.White
                                )
                            } else {
                                Text(
                                    text = s.mpinResetOtpVerifyBtn,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                        if (resendSeconds > 0) {
                            Text(
                                text = if (isTelugu) "మళ్ళీ పంపడానికి 00:${resendSeconds.toString().padStart(2, '0')}" else "Resend in 00:${resendSeconds.toString().padStart(2, '0')}",
                                fontSize = 13.sp,
                                color = EmPalette.Muted,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            TextButton(
                                onClick = { sendResetSms(true) },
                                enabled = !isSendingOtp && !isVerifyingOtp,
                                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = if (isTelugu) "OTP మళ్ళీ పంపండి" else "Resend OTP",
                                    color = EmPalette.Orange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                errorMsg = null
                                otpInput = ""
                                mode = "MANAGE"
                            },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = s.mpinBackButton,
                                color = EmPalette.Deep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    "RESET_PIN" -> {
                        Text(
                            text = s.mpinResetTitle,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.Deep
                        )
                        Text(
                            text = s.mpinResetSub,
                            fontFamily = NotoTeluguFont,
                            fontSize = 13.sp,
                            color = EmPalette.Muted
                        )
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = {
                                newPin = it.filter { c -> c.isDigit() }.take(4)
                                errorMsg = null
                            },
                            label = { Text(s.mpinNewLabel) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmPalette.Deep,
                                unfocusedBorderColor = EmPalette.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_mpin_reset_new_input")
                        )
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = {
                                confirmPin = it.filter { c -> c.isDigit() }.take(4)
                                errorMsg = null
                            },
                            label = { Text(s.mpinConfirmLabel) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmPalette.Deep,
                                unfocusedBorderColor = EmPalette.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_mpin_reset_confirm_input")
                        )
                        errorMsg?.let { msg ->
                            Text(
                                text = msg,
                                color = EmPalette.AlertRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text(s.cancel, color = EmPalette.Muted)
                            }
                            Button(
                                onClick = {
                                    when {
                                        newPin.length != 4 -> errorMsg = s.mpinErrFourDigits
                                        newPin != confirmPin -> errorMsg = s.mpinErrMismatch
                                        else -> {
                                            userStore.setMpin(userPhone, newPin)
                                            Toast.makeText(context, s.mpinResetSuccessToast, Toast.LENGTH_SHORT).show()
                                            onUpdated(true)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("profile_mpin_reset_save_button")
                            ) {
                                Text(s.save, color = EmPalette.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = if (hasMpin) s.mpinUpdateButton else s.mpinSetupTitle,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.Deep
                        )
                        Text(
                            text = s.mpinSetupSub,
                            fontFamily = NotoTeluguFont,
                            fontSize = 13.sp,
                            color = EmPalette.Muted
                        )

                        if (hasMpin) {
                            OutlinedTextField(
                                value = currentPin,
                                onValueChange = {
                                    currentPin = it.filter { c -> c.isDigit() }.take(4)
                                    errorMsg = null
                                },
                                label = { Text(s.mpinCurrentLabel) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmPalette.Deep,
                                    unfocusedBorderColor = EmPalette.Border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_mpin_current_input")
                            )
                            TextButton(
                                onClick = { sendResetSms(false) },
                                enabled = !isSendingOtp,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_mpin_forgot_button")
                            ) {
                                Text(
                                    text = s.mpinForgotButton,
                                    color = EmPalette.Deep,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }

                        OutlinedTextField(
                            value = newPin,
                            onValueChange = {
                                newPin = it.filter { c -> c.isDigit() }.take(4)
                                errorMsg = null
                            },
                            label = { Text(s.mpinNewLabel) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmPalette.Deep,
                                unfocusedBorderColor = EmPalette.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_mpin_new_input")
                        )
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = {
                                confirmPin = it.filter { c -> c.isDigit() }.take(4)
                                errorMsg = null
                            },
                            label = { Text(s.mpinConfirmLabel) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmPalette.Deep,
                                unfocusedBorderColor = EmPalette.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_mpin_confirm_input")
                        )

                        errorMsg?.let { msg ->
                            Text(
                                text = msg,
                                color = EmPalette.AlertRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text(s.cancel, color = EmPalette.Muted)
                            }
                            Button(
                                onClick = {
                                    if (hasMpin) {
                                        when (val verify = userStore.verifyMpin(userPhone, currentPin)) {
                                            is MpinVerifyResult.WrongPin -> {
                                                errorMsg = "${s.mpinErrWrongCurrent} (${verify.remainingAttempts} ${s.mpinAttemptsLeft})"
                                                return@Button
                                            }
                                            is MpinVerifyResult.LockedOut -> {
                                                errorMsg = "${s.mpinLockedMsg} ${verify.remainingSeconds}s"
                                                return@Button
                                            }
                                            else -> Unit
                                        }
                                    }
                                    when {
                                        newPin.length != 4 -> errorMsg = s.mpinErrFourDigits
                                        newPin != confirmPin -> errorMsg = s.mpinErrMismatch
                                        else -> {
                                            userStore.setMpin(userPhone, newPin)
                                            Toast.makeText(context, s.mpinSavedToast, Toast.LENGTH_SHORT).show()
                                            onUpdated(true)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("profile_mpin_save_button")
                            ) {
                                Text(s.save, color = EmPalette.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (hasMpin) {
                            TextButton(
                                onClick = {
                                    when (val verify = userStore.verifyMpin(userPhone, currentPin)) {
                                        is MpinVerifyResult.Success -> {
                                            userStore.removeMpin(userPhone)
                                            Toast.makeText(context, s.mpinRemovedToast, Toast.LENGTH_SHORT).show()
                                            onUpdated(false)
                                        }
                                        is MpinVerifyResult.WrongPin -> {
                                            errorMsg = "${s.mpinErrWrongCurrent} (${verify.remainingAttempts} ${s.mpinAttemptsLeft})"
                                        }
                                        is MpinVerifyResult.LockedOut -> {
                                            errorMsg = "${s.mpinLockedMsg} ${verify.remainingSeconds}s"
                                        }
                                        MpinVerifyResult.NotConfigured -> onUpdated(false)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_mpin_remove_button")
                            ) {
                                Text(s.mpinRemoveButton, color = EmPalette.AlertRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
