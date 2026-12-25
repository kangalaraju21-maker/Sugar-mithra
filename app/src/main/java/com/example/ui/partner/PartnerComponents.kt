package com.example.ui.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.firebase.PartnerStatus
import com.example.firebase.signInWithGoogle
import com.example.ui.sahayam.EmPalette
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.launch

/**
 * Reactively observes FirebaseAuth so the Admin Panel button appears immediately
 * when the verified admin email signs in and stays completely hidden for all other users.
 */
@Composable
fun rememberIsVerifiedAdmin(): Boolean {
    var isAdmin by remember {
        mutableStateOf(com.example.firebase.isCurrentUserVerifiedAdmin())
    }
    DisposableEffect(Unit) {
        val auth = runCatching { Firebase.auth }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener {
            isAdmin = com.example.firebase.isCurrentUserVerifiedAdmin()
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }
    return isAdmin
}

/**
 * Multi-weight system font stack matching SahayamTypography across all 6 languages
 * (EN, TE, HI, TA, KN, ES) with genuine Regular/Medium/SemiBold/Bold weights.
 */
fun partnerFont(lang: AppLanguage): FontFamily =
    if (lang == AppLanguage.EN || lang == AppLanguage.ES) JakartaFont else NotoTeluguFont

/**
 * Crystal-clear text style matching Type.kt (CrispPlatformStyle + generous Indic line height)
 * so Telugu, Hindi, Tamil, Kannada, Spanish, and English glyphs never clip or blur.
 */
fun partnerTextStyle(
    lang: AppLanguage,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = EmPalette.Ink,
    lineHeight: TextUnit = fontSize * 1.38f,
    letterSpacing: TextUnit = 0.1.sp,
    textAlign: TextAlign = TextAlign.Unspecified
): TextStyle = TextStyle(
    fontFamily = partnerFont(lang),
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    color = color,
    textAlign = textAlign,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

@Composable
fun PartnerTopHeader(
    title: String,
    subtitle: String,
    lang: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backTag: String = "partner_back_button"
) {
    Surface(
        color = EmPalette.Deep,
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(backTag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = pt(
                            lang,
                            en = "Back",
                            te = "వెనక్కి",
                            hi = "वापस",
                            ta = "பின்னால்",
                            kn = "ಹಿಂದಕ್ಕೆ",
                            es = "Atrás"
                        ),
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.White,
                        lineHeight = 25.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmPalette.MintBg,
                        lineHeight = 18.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PartnerStatusBadge(
    status: PartnerStatus,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val bgColor = when (status) {
        PartnerStatus.APPROVED -> EmPalette.Mint
        PartnerStatus.PENDING -> EmPalette.CardPeach
        PartnerStatus.REJECTED -> EmPalette.CardCream
        PartnerStatus.DISABLED -> EmPalette.MintBg
    }
    val borderColor = when (status) {
        PartnerStatus.APPROVED -> EmPalette.Deep.copy(alpha = 0.35f)
        PartnerStatus.PENDING -> EmPalette.Orange.copy(alpha = 0.55f)
        PartnerStatus.REJECTED -> EmPalette.Orange
        PartnerStatus.DISABLED -> EmPalette.Border
    }
    val textColor = when (status) {
        PartnerStatus.APPROVED -> EmPalette.Deep
        PartnerStatus.PENDING -> EmPalette.Ink
        PartnerStatus.REJECTED -> EmPalette.Orange
        PartnerStatus.DISABLED -> EmPalette.Muted
    }
    val label = when (status) {
        PartnerStatus.APPROVED -> pt(lang, "Approved", "ఆమోదించబడింది", "स्वीकृत", "அனுமதிக்கப்பட்டது", "ಅನುಮೋದಿಸಲಾಗಿದೆ", "Aprobado")
        PartnerStatus.PENDING -> pt(lang, "Pending", "పెండింగ్", "लंबित", "நிலுவையில்", "ಬಾಕಿ", "Pendiente")
        PartnerStatus.REJECTED -> pt(lang, "Rejected", "తిరస్కరించబడింది", "अस्वीकृत", "நிராகரிக்கப்பட்டது", "ತಿರಸ್ಕರಿಸಲಾಗಿದೆ", "Rechazado")
        PartnerStatus.DISABLED -> pt(lang, "Disabled", "డిసేబుల్ చేయబడింది", "निष्क्रिय", "முடக்கப்பட்டது", "ನಿಷ್ಕ್ರಿಯ", "Desactivado")
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = partnerTextStyle(
                lang = lang,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                lineHeight = 15.sp
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PartnerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    testTag: String = ""
) {
    val darkGreen = Color(0xFF0B4D2E)
    val orange = Color(0xFFF97316)
    val border = darkGreen.copy(alpha = 0.16f)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            style = partnerTextStyle(
                lang = lang,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = darkGreen,
                lineHeight = 18.sp
            )
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = partnerTextStyle(
                lang = lang,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = darkGreen,
                lineHeight = 20.sp
            ),
            placeholder = if (placeholder.isNotBlank()) {
                {
                    Text(
                        text = placeholder,
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 13.5.sp,
                            color = darkGreen.copy(alpha = 0.45f),
                            lineHeight = 19.sp
                        )
                    )
                }
            } else null,
            trailingIcon = if (trailingIcon != null) {
                {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = darkGreen.copy(alpha = 0.55f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else null,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = darkGreen,
                unfocusedBorderColor = border,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = darkGreen,
                unfocusedTextColor = darkGreen,
                cursorColor = orange
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        )
    }
}

@Composable
fun PartnerYesNoToggle(
    label: String,
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "partner_toggle"
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = partnerTextStyle(
                lang = lang,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = EmPalette.Deep,
                lineHeight = 19.sp
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(true to partnerYesNo(lang, true), false to partnerYesNo(lang, false)).forEach { (option, text) ->
                val selected = value == option
                Surface(
                    onClick = { onValueChange(option) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) EmPalette.Deep else EmPalette.White,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) EmPalette.Deep else EmPalette.Border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_${if (option) "yes" else "no"}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = text,
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) EmPalette.White else EmPalette.Deep,
                                lineHeight = 19.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerCountryDropdown(
    selectedCountry: CountryMode,
    onSelectCountry: (CountryMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = pt(
                lang,
                en = "Country *",
                te = "దేశం *",
                hi = "देश *",
                ta = "நாடு *",
                kn = "ದೇಶ *",
                es = "País *"
            ),
            style = partnerTextStyle(
                lang = lang,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = EmPalette.Deep,
                lineHeight = 19.sp
            )
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmPalette.White,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = true }
                    .testTag("partner_country_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = partnerCountryName(selectedCountry, lang),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmPalette.Deep,
                                lineHeight = 20.sp
                            )
                        )
                        Text(
                            text = "${selectedCountry.emergencyNumber} • +${selectedCountry.dialCode}",
                            style = partnerTextStyle(
                                lang = AppLanguage.EN,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = EmPalette.Muted,
                                lineHeight = 16.sp
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = null,
                        tint = EmPalette.Deep
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(EmPalette.White)
            ) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = partnerCountryName(mode, lang),
                                    style = partnerTextStyle(
                                        lang = lang,
                                        fontSize = 14.sp,
                                        fontWeight = if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                        color = if (mode == selectedCountry) EmPalette.Orange else EmPalette.Deep,
                                        lineHeight = 20.sp
                                    )
                                )
                                Text(
                                    text = "${mode.emergencyNumber} • +${mode.dialCode}",
                                    style = partnerTextStyle(
                                        lang = AppLanguage.EN,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Muted,
                                        lineHeight = 15.sp
                                    )
                                )
                            }
                        },
                        onClick = {
                            onSelectCountry(mode)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PartnerGoogleSignInCard(
    lang: AppLanguage,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = EmPalette.Mint,
                border = BorderStroke(1.5.dp, EmPalette.Deep.copy(alpha = 0.25f)),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = pt(
                    lang,
                    en = "Sign in to Continue as Partner",
                    te = "పార్ట్‌నర్‌గా కొనసాగడానికి సైన్ ఇన్ చేయండి",
                    hi = "पार्टनर के रूप में आगे बढ़ने के लिए साइन इन करें",
                    ta = "கூட்டாளராகத் தொடர உள்நுழையவும்",
                    kn = "ಪಾಲುದಾರರಾಗಿ ಮುಂದುವರಿಯಲು ಸೈನ್ ಇನ್ ಮಾಡಿ",
                    es = "Inicia sesión para continuar como socio"
                ),
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmPalette.Deep,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center
                )
            )
            Text(
                text = pt(
                    lang,
                    en = "Register your clinic, medical store, or diagnostic lab safely in VelaCare Cloud. You can edit your prices and timings anytime.",
                    te = "మీ క్లినిక్, మెడికల్ స్టోర్ లేదా డయాగ్నస్టిక్ ల్యాబ్‌ను సురక్షితంగా నమోదు చేసుకోండి. మీ ధరలు మరియు సమయాలను ఎప్పుడైనా మార్చుకోవచ్చు.",
                    hi = "अपने क्लिनिक, मेडिकल स्टोर या डायग्नोस्टिक लैब को सुरक्षित रूप से पंजीकृत करें। आप कभी भी शुल्क और समय बदल सकते हैं।",
                    ta = "உங்கள் மருத்துவமனை, மருந்தகம் அல்லது பரிசோதனை மையத்தை பாதுகாப்பாக பதிவு செய்யுங்கள். கட்டணம் மற்றும் நேரத்தை எப்போதும் மாற்றலாம்.",
                    kn = "ನಿಮ್ಮ ಕ್ಲಿನಿಕ್, ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ ಅಥವಾ ಲ್ಯಾಬ್ ಅನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ನೋಂದಾಯಿಸಿ. ಬೆಲೆ ಮತ್ತು ಸಮಯವನ್ನು ಯಾವಾಗ ಬೇಕಾದರೂ ಬದಲಿಸಬಹುದು.",
                    es = "Registra tu clínica, farmacia o laboratorio de forma segura. Puedes editar precios y horarios en cualquier momento."
                ),
                style = partnerTextStyle(
                    lang = lang,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = EmPalette.Ink,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Orange,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }

            Button(
                onClick = {
                    if (isLoading) return@Button
                    errorMsg = null
                    isLoading = true
                    scope.launch {
                        val result = signInWithGoogle(context)
                        isLoading = false
                        result.onSuccess {
                            onSignedIn()
                        }.onFailure { err ->
                            if (err !is GetCredentialCancellationException) {
                                errorMsg = pt(
                                    lang,
                                    en = "Sign-in failed. Please try again.",
                                    te = "సైన్ ఇన్ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి.",
                                    hi = "साइन इन विफल रहा। कृपया पुनः प्रयास करें।",
                                    ta = "உள்நுழைவு தோல்வியடைந்தது. மீண்டும் முயற்சிக்கவும்.",
                                    kn = "ಸೈನ್ ಇನ್ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
                                    es = "Error al iniciar sesión. Inténtalo de nuevo."
                                )
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmPalette.Deep,
                    contentColor = EmPalette.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("partner_google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = EmPalette.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pt(lang, "Connecting...", "కనెక్ట్ అవుతోంది...", "कनेक्ट हो रहा है...", "இணைகிறது...", "ಸಂಪರ್ಕಿಸಲಾಗುತ್ತಿದೆ...", "Conectando..."),
                        style = partnerTextStyle(lang, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EmPalette.White)
                    )
                } else {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pt(
                            lang,
                            en = "Continue with Google",
                            te = "Google తో కొనసాగండి",
                            hi = "Google से जारी रखें",
                            ta = "Google மூலம் தொடரவும்",
                            kn = "Google ಮೂಲಕ ಮುಂದುವರಿಯಿರಿ",
                            es = "Continuar con Google"
                        ),
                        style = partnerTextStyle(lang, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EmPalette.White)
                    )
                }
            }
        }
    }
}
