package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.CardTeal
import com.example.ui.theme.GraphOrange
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.firebase.CloudConnectedBadge
import com.example.firebase.CloudSignInCard
import com.example.firebase.signOutGoogle
import com.example.ui.theme.SugarRed
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    language: AppLanguage,
    countryMode: CountryMode,
    useWeightLbs: Boolean,
    userName: String = "",
    profilePhotoPath: String? = null,
    onUpdateProfilePhoto: (String) -> Unit = {},
    onRemoveProfilePhoto: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectCountryMode: (CountryMode) -> Unit,
    onSelectWeightLbs: (Boolean) -> Unit,
    onChangePin: () -> Unit,
    onStartNewUserSignup: () -> Unit = {},
    onSwitchRole: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenFamilyPlus: () -> Unit = {},
    onBuildBackupJson: () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onNotify: (String) -> Unit,
    onSignedOut: () -> Unit = {},
    cloudUserEmail: String? = null,
    isCloudSignedIn: Boolean = false,
    cloudClinicCount: Int = 0,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = AppStrings.of(language)
    var showNewUserDialog by remember { mutableStateOf(false) }
    val openProfilePhotoPicker = rememberProfilePhotoPicker(
        onPhotoSaved = onUpdateProfilePhoto,
        onFailed = { onNotify("ఫోటో సేవ్ కాలేదు / Could not save photo") }
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onNotify("బ్యాకప్ భద్రపరచబడింది / Backup exported")
            } catch (_: Throwable) {
                onNotify("బ్యాకప్ విఫలమైంది / Export failed")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!text.isNullOrBlank()) {
                    onRestoreBackupJson(text)
                }
            } catch (_: Throwable) {
                onNotify("రిస్టోర్ విఫలమైంది / Restore failed")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .navigationBarsPadding()
            .testTag("settings_screen")
    ) {
        SahayamTopBar(
            titleTe = strings.settingsTitle,
            titleEn = "Country, Language, PIN & Backup",
            accentColor = CardTeal,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Profile Photo Upload Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, CardTeal.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_profile_photo_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ProfileAvatar(
                                photoPath = profilePhotoPath,
                                size = 76.dp,
                                contentDescription = "Profile photo",
                                borderColor = CardTeal,
                                borderWidth = 2.5.dp,
                                showCameraBadge = true,
                                onClick = openProfilePhotoPicker
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ప్రొఫైల్ ఫోటో / Profile Photo",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (userName.isNotBlank()) userName else "మీ ఫోటోను ఇక్కడ అప్‌లోడ్ చేసుకోండి (100% ఆఫ్‌లైన్)",
                                    fontFamily = NotoTeluguFont,
                                    fontSize = 13.5.sp,
                                    color = InkSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = openProfilePhotoPicker,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_upload_photo_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (profilePhotoPath.isNullOrBlank()) {
                                        "ఫోటో ఎంచుకోండి / Upload"
                                    } else {
                                        "ఫోటో మార్చు / Change"
                                    },
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }

                            if (!profilePhotoPath.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = onRemoveProfilePhoto,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_remove_photo_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, SugarRed)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Remove profile photo",
                                        tint = SugarRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Firebase Cloud Account (Google Sign-In / Sign-Out)
                if (isCloudSignedIn) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CloudConnectedBadge(
                            userEmail = cloudUserEmail,
                            syncedCount = cloudClinicCount
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    signOutGoogle(context)
                                    onNotify("క్లౌడ్ నుండి సైన్ అవుట్ అయింది / Signed out")
                                    onSignedOut()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_sign_out_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, SugarRed)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Logout,
                                contentDescription = "Sign Out",
                                tint = SugarRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "క్లౌడ్ సైన్ అవుట్ / Sign Out",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = SugarRed
                            )
                        }
                    }
                } else {
                    CloudSignInCard(
                        onSignedIn = {
                            onNotify("లైవ్ క్లౌడ్ కనెక్ట్ అయింది! / Cloud connected")
                        }
                    )
                }
            }

            item {
                // Family Plus Preview Card
                Surface(
                    onClick = onOpenFamilyPlus,
                    shape = RoundedCornerShape(18.dp),
                    color = TealTint,
                    border = BorderStroke(2.dp, PrimaryTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_family_plus_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Family Plus",
                            tint = TealGradientDark,
                            modifier = Modifier.size(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sahayam Family Plus (ప్రివ్యూ)",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = TealGradientDark
                            )
                            Text(
                                text = "మల్టిపుల్ పేరెంట్స్ Live Sync, PDF రిపోర్ట్ & అలర్ట్లు • ${countryMode.labelPrimary}",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            item {
                // Country Mode (India vs USA)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = BpBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "దేశం మోడ్ / Country Mode",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = InkPrimary
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CountryMode.entries.chunked(2).forEach { rowModes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowModes.forEach { mode ->
                                        val active = countryMode == mode
                                        Surface(
                                            onClick = { onSelectCountryMode(mode) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 64.dp)
                                                .testTag("country_mode_${mode.code.lowercase()}"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (active) BpBlueTint else SoftCreamSurface,
                                            border = BorderStroke(
                                                if (active) 2.5.dp else 1.5.dp,
                                                if (active) BpBlue else BorderStone
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = mode.labelPrimary,
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.5.sp,
                                                    color = if (active) BpBlueDark else InkPrimary
                                                )
                                                Text(
                                                    text = mode.labelSecondary,
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp,
                                                    color = InkSecondary
                                                )
                                            }
                                        }
                                    }
                                    if (rowModes.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Text(
                            text = "ఎమర్జెన్సీ & WhatsApp (+${countryMode.dialCode}) ఆటోమేటిక్‌గా పనిచేస్తాయి. వేరే దేశపు నంబర్ అయితే + కోడ్‌తో ఇవ్వండి.",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = InkSecondary
                        )

                        // Weight Unit toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "బరువు / Weight:",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = InkPrimary
                            )
                            OutlinedButton(
                                onClick = { onSelectWeightLbs(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("weight_unit_kg"),
                                border = BorderStroke(if (!useWeightLbs) 2.dp else 1.dp, if (!useWeightLbs) MedGreen else BorderStone),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (!useWeightLbs) MedGreenTint else SurfaceWhite
                                )
                            ) {
                                Text("kg", fontWeight = FontWeight.Bold, color = InkPrimary)
                            }
                            OutlinedButton(
                                onClick = { onSelectWeightLbs(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("weight_unit_lbs"),
                                border = BorderStroke(if (useWeightLbs) 2.dp else 1.dp, if (useWeightLbs) MedGreen else BorderStone),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (useWeightLbs) MedGreenTint else SurfaceWhite
                                )
                            ) {
                                Text("lbs", fontWeight = FontWeight.Bold, color = InkPrimary)
                            }
                        }
                    }
                }
            }

            item {
                // Language Picker (6 languages)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = GraphOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "భాష / Language",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = InkPrimary
                            )
                        }
                        AppLanguage.entries.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { lang ->
                                    val active = language == lang
                                    Surface(
                                        onClick = { onSelectLanguage(lang) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("settings_lang_${lang.code.lowercase()}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) MedGreen else SoftCreamSurface,
                                        border = BorderStroke(1.5.dp, if (active) MedGreenDark else BorderStone)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                            Text(
                                                text = lang.chipLabel,
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = if (active) Color.White else InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Backup & Recovery
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "డేటా బ్యాకప్ / Backup & Restore (JSON)",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { exportLauncher.launch("sahayam_backup.json") },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .testTag("settings_export_json_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Button(
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .testTag("settings_import_json_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            item {
                // Change PIN, Privacy, Switch Role
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onChangePin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("settings_change_pin_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GraphOrange)
                    ) {
                        Icon(Icons.Rounded.LockReset, contentDescription = null, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "పిన్ మార్చండి / Change 4-Digit PIN",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onOpenPrivacy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("settings_privacy_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "HIPAA / DPDP గోప్యత & Data",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onSwitchRole,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .testTag("settings_switch_role_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, BpBlue)
                    ) {
                        Icon(Icons.Rounded.SwitchAccount, contentDescription = null, tint = BpBlueDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "రోగి / ASHA మోడ్ మార్చండి (Switch Role)",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = BpBlueDark
                        )
                    }

                    OutlinedButton(
                        onClick = { showNewUserDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .testTag("settings_new_user_signup_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, PrimaryTeal)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "కొత్త యూజర్ సైన్-అప్ / New User Sign Up",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryTeal
                        )
                    }
                }
                Spacer(modifier = Modifier.height(118.dp))
            }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            DisclaimerFooter(language = language)
        }
    }

    if (showNewUserDialog) {
        AlertDialog(
            onDismissRequest = { showNewUserDialog = false },
            title = {
                Text(
                    text = "కొత్త యూజర్ సైన్-అప్?",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "భాష, దేశం, ప్రొఫైల్ ఫోటో, పేరు మరియు కొత్త 4-అంకెల పిన్‌తో కొత్త సైన్-అప్ ప్రారంభించాలా? (మీ పాత ఆరోగ్య రికార్డులు తొలగించబడవు.)",
                    fontFamily = NotoTeluguFont,
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNewUserDialog = false
                        onStartNewUserSignup()
                    },
                    modifier = Modifier.testTag("settings_confirm_new_user_signup_button")
                ) {
                    Text(
                        text = "ప్రారంభించు / Start",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewUserDialog = false }) {
                    Text(
                        text = "రద్దు / Cancel",
                        fontFamily = NotoTeluguFont,
                        color = InkSecondary
                    )
                }
            }
        )
    }
}
