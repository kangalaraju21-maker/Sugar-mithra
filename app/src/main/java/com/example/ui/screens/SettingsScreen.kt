package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
import com.example.ui.components.VelaCareSupportCard
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.sahayam.EmPalette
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
import com.example.utils.locText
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
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    var showNewUserDialog by remember { mutableStateOf(false) }
    val openProfilePhotoPicker = rememberProfilePhotoPicker(
        onPhotoSaved = onUpdateProfilePhoto,
        onFailed = { onNotify(locText(language, "Could not save photo", "ఫోటో సేవ్ కాలేదు", "फ़ोटो सेव नहीं हो सकी", "புகைப்படம் சேமிக்க முடியவில்லை", "ಫೋಟೋ ಉಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ")) }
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
                onNotify(locText(language, "Backup exported", "బ్యాకప్ భద్రపరచబడింది", "बैकअप सहेजा गया", "காப்புப்பிரதி சேமிக்கப்பட்டது", "ಬ್ಯಾಕಪ್ ಉಳಿಸಲಾಗಿದೆ"))
            } catch (_: Throwable) {
                onNotify(locText(language, "Export failed", "బ్యాకప్ విఫలమైంది", "बैकअप विफल रहा", "காப்புப்பிரதி தோல்வி", "ಬ್ಯಾಕಪ್ ವಿಫಲವಾಗಿದೆ"))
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
                onNotify(locText(language, "Restore failed", "రిస్టోర్ విఫలమైంది", "पुनर्स्थापना विफल", "மீட்டமைப்பு தோல்வி", "ಮರುಸ್ಥಾಪನೆ ವಿಫಲ"))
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
        HeaderBannerBackground(
            bannerRes = R.drawable.img_settings_gear_icon_1797933543238,
            isSquareArt = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = EmPalette.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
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
                PageHeaderIconBadge(
                    iconRes = R.drawable.img_settings_gear_icon_1797933543238,
                    contentDescription = null,
                    size = 42.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.settingsTitle,
                        fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = EmPalette.White,
                        maxLines = 1
                    )
                    Text(
                        text = locText(
                            language,
                            en = "Country, Language, PIN & Backup",
                            te = "దేశం, భాష, PIN & బ్యాకప్",
                            hi = "देश, भाषा, PIN और बैकअप",
                            ta = "நாடு, மொழி, PIN & காப்புப்பிரதி",
                            kn = "ದೇಶ, ಭಾಷೆ, PIN & ಬ್ಯಾಕಪ್"
                        ),
                        fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = EmPalette.Mint,
                        maxLines = 1
                    )
                }
            }
        }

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
                                    text = locText(language, "Profile Photo", "ప్రొఫైల్ ఫోటో", "प्रोफ़ाइल फ़ोटो", "சுயவிவரப் படம்", "ಪ್ರೊಫೈಲ್ ಫೋಟೋ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (userName.isNotBlank()) userName else locText(language, "Upload your photo offline", "మీ ఫోటోను ఇక్కడ అప్‌లోడ్ చేసుకోండి", "अपनी फ़ोटो ऑफ़लाइन अपलोड करें", "உங்கள் படத்தைப் பதிவேற்றவும்", "ನಿಮ್ಮ ಫೋಟೋವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ"),
                                    fontFamily = fontFamily,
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
                                        locText(language, "Upload Photo", "ఫోటో ఎంచుకోండి", "फ़ोटो अपलोड करें", "படம் பதிவேற்று", "ಫೋಟೋ ಅಪ್‌ಲೋಡ್")
                                    } else {
                                        locText(language, "Change Photo", "ఫోటో మార్చు", "फ़ोटो बदलें", "படம் மாற்று", "ಫೋಟೋ ಬದಲಾಯಿಸಿ")
                                    },
                                    fontFamily = fontFamily,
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
                                    onNotify(locText(language, "Signed out from cloud", "క్లౌడ్ నుండి సైన్ అవుట్ అయింది", "क्लाउड से साइन आउट हो गए", "கிளவுடில் இருந்து வெளியேறினீர்கள்", "ಕ್ಲೌಡ್‌ನಿಂದ ಸೈನ್ ಔಟ್ ಆಗಿದೆ"))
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
                                text = locText(language, "Cloud Sign Out", "క్లౌడ్ సైన్ అవుట్", "क्लाउड साइन आउट", "கிளவுட் வெளியேறு", "ಕ್ಲೌಡ್ ಸೈನ್ ಔಟ್"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = SugarRed
                            )
                        }
                    }
                } else {
                    CloudSignInCard(
                        onSignedIn = {
                            onNotify(locText(language, "Cloud connected!", "లైవ్ క్లౌడ్ కనెక్ట్ అయింది!", "क्लाउड जुड़ गया!", "கிளவுட் இணைக்கப்பட்டது!", "ಕ್ಲೌಡ್ ಸಂಪರ್ಕಗೊಂಡಿದೆ!"))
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
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, PrimaryTeal),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_premium_crown_icon_1797933539328),
                                contentDescription = "Family Plus",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = locText(language, "VelaCare Family Plus", "VelaCare ఫ్యామిలీ ప్లస్", "VelaCare फैमिली प्लस", "VelaCare ஃபேமிலி பிளஸ்", "VelaCare ಫ್ಯಾಮಿಲಿ ಪ್ಲಸ್"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = TealGradientDark
                            )
                            Text(
                                text = locText(language, "Multiple parents Live Sync, PDF Reports & Alerts", "మల్టిపుల్ పేరెంట్స్ Live Sync, PDF రిపోర్ట్ & అలర్ట్లు", "लाइव सिंक, PDF रिपोर्ट और अलर्ट", "நேரடி ஒத்திசைவு, PDF அறிக்கை", "ಲೈವ್ ಸಿಂಕ್, PDF ವರದಿಗಳು") + " • ${countryMode.labelSecondary}",
                                fontFamily = fontFamily,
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
                                text = locText(language, "Country Mode", "దేశం మోడ్", "देश मोड", "நாடு முறை", "ದೇಶದ ಮೋಡ್"),
                                fontFamily = fontFamily,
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
                                                Text(
                                                    text = "🎙️ ${mode.voiceLanguageLabel}",
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 10.5.sp,
                                                    color = if (active) BpBlueDark else InkSecondary,
                                                    maxLines = 1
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
                            text = locText(
                                language,
                                en = "Emergency & WhatsApp (+${countryMode.dialCode}) adjust automatically.",
                                te = "ఎమర్జెన్సీ & WhatsApp (+${countryMode.dialCode}) ఆటోమేటిక్‌గా పనిచేస్తాయి.",
                                hi = "इमरजेंसी और WhatsApp (+${countryMode.dialCode}) अपने आप बदलते हैं।",
                                ta = "அவசரம் & WhatsApp (+${countryMode.dialCode}) தானாக அமைக்கப்படும்.",
                                kn = "ತುರ್ತು ಮತ್ತು WhatsApp (+${countryMode.dialCode}) ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಹೊಂದಾಣಿಕೆಯಾಗುತ್ತದೆ."
                            ),
                            fontFamily = fontFamily,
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
                                text = locText(language, "Weight:", "బరువు:", "वज़न:", "எடை:", "ತೂಕ:"),
                                fontFamily = fontFamily,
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
                                text = locText(language, "Language", "భాష", "भाषा", "மொழி", "ಭಾಷೆ"),
                                fontFamily = fontFamily,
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
                            text = locText(language, "Backup & Restore (JSON)", "డేటా బ్యాకప్ & రిస్టోర్ (JSON)", "डेटा बैकअप और पुनर्स्थापना", "காப்புப்பிரதி மற்றும் மீட்டமைப்பு", "ಡೇಟಾ ಬ್ಯಾಕಪ್ ಮತ್ತು ಮರುಸ್ಥಾಪನೆ"),
                            fontFamily = fontFamily,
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
                        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(34.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_lock_pin_icon_1797933539198),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = locText(language, "Change 4-Digit PIN", "పిన్ మార్చండి", "4-अंकों का पिन बदलें", "பின்னை மாற்றவும்", "ಪಿನ್ ಬದಲಾಯಿಸಿ"),
                            fontFamily = fontFamily,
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
                        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(34.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_health_shield_1797913273586),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = locText(language, "Privacy & Data Protection", "గోప్యత & డేటా భద్రత", "गोपनीयता और डेटा सुरक्षा", "தனியுரிமை & தரவு பாதுகாப்பு", "ಗೌಪ್ಯತೆ ಮತ್ತು ಡೇಟಾ ಸುರಕ್ಷತೆ"),
                            fontFamily = fontFamily,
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
                            text = locText(language, "Switch Role (Patient / ASHA)", "రోగి / ASHA మోడ్ మార్చండి", "मोड बदलें", "பயன்முறை மாற்று", "ಮೋಡ್ ಬದಲಾಯಿಸಿ"),
                            fontFamily = fontFamily,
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
                            text = locText(language, "New User Sign Up", "కొత్త యూజర్ సైన్-అప్", "नया उपयोगकर्ता साइन अप", "புதிய பயனர் பதிவு", "ಹೊಸ ಬಳಕೆದಾರರ ಸೈನ್ ಅಪ್"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryTeal
                        )
                    }
                }
            }

            item {
                VelaCareSupportCard(
                    language = language,
                    issueTopic = "App / Booking / Payment Support"
                )
            }

            item {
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
                    text = locText(language, "New User Sign Up?", "కొత్త యూజర్ సైన్-అప్?", "नया साइन अप?", "புதிய பயனர் பதிவா?", "ಹೊಸ ಬಳಕೆದಾರರ ಸೈನ್ ಅಪ್?"),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = locText(
                        language,
                        en = "Start fresh signup with language, country, photo, name and PIN? Your saved health records stay safe.",
                        te = "భాష, దేశం, ప్రొఫైల్ ఫోటో, పేరు మరియు కొత్త పిన్‌తో కొత్త సైన్-అప్ ప్రారంభించాలా? మీ పాత ఆరోగ్య రికార్డులు తొలగించబడవు.",
                        hi = "क्या भाषा, देश, फ़ोटो, नाम और नए पिन के साथ नया साइन अप शुरू करें? आपके पुराने रिकॉर्ड सुरक्षित रहेंगे।",
                        ta = "மொழி, நாடு, படம், பெயர் மற்றும் புதிய பின்னுடன் தொடங்கவா? பழைய பதிவுகள் பாதுகாப்பாக இருக்கும்.",
                        kn = "ಭಾಷೆ, ದೇಶ, ಫೋಟೋ, ಹೆಸರು ಮತ್ತು ಹೊಸ ಪಿನ್‌ನೊಂದಿಗೆ ಪ್ರಾರಂಭಿಸಬೇಕೇ? ನಿಮ್ಮ ಹಳೆಯ ದಾಖಲೆಗಳು ಸುರಕ್ಷಿತವಾಗಿರುತ್ತವೆ."
                    ),
                    fontFamily = fontFamily,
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
                        text = locText(language, "Start", "ప్రారంభించు", "शुरू करें", "தொடங்கு", "ಪ್ರಾರಂಭಿಸಿ"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewUserDialog = false }) {
                    Text(
                        text = locText(language, "Cancel", "రద్దు", "रद्द करें", "ரத்து", "ರದ್ದು"),
                        fontFamily = fontFamily,
                        color = InkSecondary
                    )
                }
            }
        )
    }
}
