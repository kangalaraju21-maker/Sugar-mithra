package com.example.ui.sahayam

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MpinVerifyResult
import com.example.data.OtpVerifyResult
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class LoginCountry(
    val flag: String,
    val name: String,
    val code: String,
    val minDigits: Int,
    val maxDigits: Int
)

private val LOGIN_COUNTRIES = listOf(
    LoginCountry("🇮🇳", "India", "+91", 10, 10),
    LoginCountry("🇦🇪", "UAE", "+971", 9, 9),
    LoginCountry("🇸🇦", "Saudi Arabia", "+966", 9, 9),
    LoginCountry("🇶🇦", "Qatar", "+974", 8, 8),
    LoginCountry("🇺🇸", "USA", "+1", 10, 10)
)

private enum class VelaAuthStep { MOBILE, OTP, MPIN_LOGIN, SET_MPIN }

/**
 * Screens 2 & 3 — VelaCare Login & OTP Flow (Dark Green #0B3D2E, Cream #FFF8E7, Orange #F97316).
 * Preserves offline localStorage (SahayamUserStore), Demo OTP 1234, EN / తెలుగు toggle,
 * Voice guidance, and returning-user MPIN + Forgot MPIN reset.
 * On OTP verify, transitions directly to Home (default name "Raju" for new numbers).
 */
@Composable
fun SahayamLoginScreen(
    profilePhotoPath: String? = null,
    onUpdateProfilePhoto: (String) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onLoginSuccess: (SahayamUserProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userStore = remember(context) { SahayamUserStore(context) }
    val activeLang = LocalSahayamLang.current
    val s = LocalSahayamStrings.current
    val speakActive = rememberLocalizedSpeaker(activeLang)
    val isTelugu = activeLang == AppLanguage.TE
    val textFont = if (isTelugu) NotoTeluguFont else JakartaFont

    val rememberedUser = remember(userStore) { userStore.getLastRegisteredUser() }
    val rememberedHasMpin = remember(rememberedUser) {
        rememberedUser != null && userStore.hasMpin(rememberedUser.fullNumber)
    }

    // Exact requested flow: always open Login (MOBILE) first after Splash
    var step by remember { mutableStateOf(VelaAuthStep.MOBILE) }
    var selectedCountry by remember { mutableStateOf(LOGIN_COUNTRIES.first()) }
    var countryMenuOpen by remember { mutableStateOf(false) }
    var mobileInput by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }

    // OTP state (starts at 00:28 per spec)
    val otpDigits = remember { mutableStateListOf("", "", "", "") }
    val otpFocus = remember { List(4) { FocusRequester() } }
    var otpError by remember { mutableStateOf<String?>(null) }
    var otpLockSeconds by remember { mutableIntStateOf(userStore.otpLockRemainingSeconds()) }
    var resendSeconds by remember { mutableIntStateOf(28) }
    val shake = remember { Animatable(0f) }

    // Preserved optional MPIN login & forgot MPIN reset
    val mpinDigits = remember { mutableStateListOf("", "", "", "") }
    val mpinFocus = remember { List(4) { FocusRequester() } }
    var mpinError by remember { mutableStateOf<String?>(null) }
    var mpinLockSeconds by remember { mutableIntStateOf(userStore.mpinLockRemainingSeconds()) }
    var pendingProfile by remember { mutableStateOf<SahayamUserProfile?>(null) }
    var isResettingMpin by remember { mutableStateOf(false) }
    var newMpinInput by remember { mutableStateOf("") }
    var confirmMpinInput by remember { mutableStateOf("") }
    var setMpinError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(step, resendSeconds) {
        if (step == VelaAuthStep.OTP && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    LaunchedEffect(step, otpLockSeconds) {
        if (step == VelaAuthStep.OTP && otpLockSeconds > 0) {
            delay(1000L)
            otpLockSeconds = userStore.otpLockRemainingSeconds()
            if (otpLockSeconds == 0) otpError = null
        }
    }

    LaunchedEffect(step, mpinLockSeconds) {
        if (step == VelaAuthStep.MPIN_LOGIN && mpinLockSeconds > 0) {
            delay(1000L)
            mpinLockSeconds = userStore.mpinLockRemainingSeconds()
            if (mpinLockSeconds == 0) mpinError = null
        }
    }

    LaunchedEffect(step) {
        when (step) {
            VelaAuthStep.OTP -> {
                otpLockSeconds = userStore.otpLockRemainingSeconds()
                delay(150L)
                runCatching { otpFocus[0].requestFocus() }
            }
            VelaAuthStep.MPIN_LOGIN -> {
                mpinLockSeconds = userStore.mpinLockRemainingSeconds()
                delay(150L)
                runCatching { mpinFocus[0].requestFocus() }
            }
            else -> Unit
        }
    }

    val fullNumber = "${selectedCountry.code}$mobileInput"
    val maskedPhone = SahayamUserStore.maskPhone(selectedCountry.code, mobileInput, fullNumber)

    val triggerShake: () -> Unit = {
        scope.launch {
            shake.snapTo(0f)
            listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f).forEach { target ->
                shake.animateTo(target, tween(45))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.Deep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .imePadding()
            .testTag("sahayam_login_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: optional Back button (OTP / MPIN) + EN / తెలుగు pill top right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step != VelaAuthStep.MOBILE) {
                    Surface(
                        onClick = {
                            for (i in 0..3) {
                                otpDigits[i] = ""
                                mpinDigits[i] = ""
                            }
                            otpError = null
                            mpinError = null
                            isResettingMpin = false
                            step = VelaAuthStep.MOBILE
                        },
                        shape = CircleShape,
                        color = EmPalette.MintBg.copy(alpha = 0.22f),
                        border = BorderStroke(1.5.dp, EmPalette.MintBg.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("login_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = s.back,
                                tint = EmPalette.MintBg,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                // EN / తెలుగు pill toggle
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmPalette.MintBg.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, EmPalette.MintBg.copy(alpha = 0.50f)),
                    modifier = Modifier.testTag("login_lang_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val enSelected = !isTelugu
                        Box(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (enSelected) EmPalette.MintBg else EmPalette.Deep.copy(alpha = 0f))
                                .clickable { onSelectLanguage(AppLanguage.EN) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "EN",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (enSelected) EmPalette.Deep else EmPalette.MintBg
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (!enSelected) EmPalette.MintBg else EmPalette.Deep.copy(alpha = 0f))
                                .clickable { onSelectLanguage(AppLanguage.TE) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "తెలుగు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (!enSelected) EmPalette.Deep else EmPalette.MintBg
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (step == VelaAuthStep.MOBILE) 24.dp else 14.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "velacare_auth_step"
            ) { activeStep ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (activeStep) {
                        // SCREEN 2 — LOGIN
                        VelaAuthStep.MOBILE -> {
                            VelaCareLogo(size = 92.dp)
                            Spacer(modifier = Modifier.height(14.dp))
                            VelaCareWordmark(fontSize = 32.sp, onDark = true)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SUGAR BP REMINDER",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                letterSpacing = 2.2.sp,
                                color = EmPalette.Mint
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            Text(
                                text = if (isTelugu) {
                                    if (rememberedUser != null) "మళ్ళీ స్వాగతం" else "స్వాగతం"
                                } else {
                                    if (rememberedUser != null) "Welcome Back" else "Welcome to VelaCare"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = EmPalette.MintBg,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isTelugu) "మీ ఆరోగ్యం • రోజూ జాగ్రత్త" else "Your Health • Daily Care",
                                fontFamily = textFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = EmPalette.Mint,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isTelugu) "మొబైల్ నంబర్" else "Mobile Number",
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.MintBg
                                )
                                Surface(
                                    onClick = {
                                        val msg = if (isTelugu) {
                                            "మీ మొబైల్ నంబర్ నమోదు చేసి Send OTP బటన్ నొక్కండి."
                                        } else {
                                            "Enter your mobile number and tap Send OTP."
                                        }
                                        speakActive(msg, "Enter your mobile number and tap Send OTP.", 1)
                                    },
                                    shape = CircleShape,
                                    color = EmPalette.MintBg.copy(alpha = 0.22f),
                                    border = BorderStroke(1.2.dp, EmPalette.MintBg.copy(alpha = 0.42f)),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Voice help",
                                            tint = EmPalette.MintBg,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Cream rounded box with +91 prefix and Mobile Number input
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = EmPalette.MintBg,
                                border = BorderStroke(
                                    width = if (mobileError != null) 2.5.dp else 2.dp,
                                    color = if (mobileError != null) EmPalette.Orange else EmPalette.Mint
                                ),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 62.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        Row(
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { countryMenuOpen = true }
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = selectedCountry.code,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = EmPalette.Deep
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = "Country code",
                                                tint = EmPalette.Deep,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = countryMenuOpen,
                                            onDismissRequest = { countryMenuOpen = false },
                                            modifier = Modifier.background(EmPalette.MintBg)
                                        ) {
                                            LOGIN_COUNTRIES.forEach { country ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "${country.flag}  ${country.name} (${country.code})",
                                                            fontFamily = JakartaFont,
                                                            fontWeight = if (country == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 15.sp,
                                                            color = EmPalette.Ink
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedCountry = country
                                                        mobileInput = mobileInput.take(country.maxDigits)
                                                        mobileError = null
                                                        countryMenuOpen = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(30.dp)
                                            .background(EmPalette.Deep.copy(alpha = 0.36f))
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (mobileInput.isEmpty()) {
                                            Text(
                                                text = "9876543210",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 19.sp,
                                                letterSpacing = 1.sp,
                                                color = EmPalette.Ink.copy(alpha = 0.45f)
                                            )
                                        }
                                        BasicTextField(
                                            value = mobileInput,
                                            onValueChange = { raw ->
                                                mobileInput = raw.filter { it.isDigit() }.take(selectedCountry.maxDigits)
                                                mobileError = null
                                            },
                                            singleLine = true,
                                            cursorBrush = SolidColor(EmPalette.Orange),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = TextStyle(
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                letterSpacing = 1.2.sp,
                                                color = EmPalette.Ink
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("login_mobile_input")
                                        )
                                    }
                                }
                            }

                            if (mobileError != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.Orange.copy(alpha = 0.34f),
                                    border = BorderStroke(1.dp, EmPalette.Orange),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = mobileError.orEmpty(),
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = EmPalette.MintBg,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // Full-width Orange Send OTP button
                            Button(
                                onClick = {
                                    if (mobileInput.length !in selectedCountry.minDigits..selectedCountry.maxDigits) {
                                        mobileError = if (isTelugu) {
                                            "దయచేసి సరైన ${selectedCountry.maxDigits} అంకెల నంబర్ ఇవ్వండి"
                                        } else {
                                            "Please enter a valid ${selectedCountry.maxDigits}-digit mobile number"
                                        }
                                    } else {
                                        mobileError = null
                                        for (i in 0..3) otpDigits[i] = ""
                                        otpError = null
                                        otpLockSeconds = userStore.otpLockRemainingSeconds()
                                        isResettingMpin = false
                                        resendSeconds = 28
                                        step = VelaAuthStep.OTP
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("login_send_otp_button")
                            ) {
                                Text(
                                    text = if (isTelugu) "OTP పంపండి" else "Send OTP",
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }

                            if (rememberedHasMpin && rememberedUser != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(
                                    onClick = {
                                        for (i in 0..3) mpinDigits[i] = ""
                                        mpinError = null
                                        mpinLockSeconds = userStore.mpinLockRemainingSeconds()
                                        step = VelaAuthStep.MPIN_LOGIN
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("login_switch_to_mpin_button")
                                ) {
                                    Text(
                                        text = s.mpinUseMpinButton,
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = EmPalette.Mint
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(26.dp))

                            Text(
                                text = if (isTelugu) {
                                    "కొనసాగడం ద్వారా మీరు నిబంధనలు & గోప్యతా విధానానికి అంగీకరిస్తున్నారు."
                                } else {
                                    "By continuing, you agree to our Terms and Privacy Policy."
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = EmPalette.MintBg.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }

                        // SCREEN 3 — OTP
                        VelaAuthStep.OTP -> {
                            VelaCareLogo(size = 68.dp)
                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = if (isResettingMpin) {
                                    s.mpinResetOtpTitle
                                } else if (isTelugu) {
                                    "OTP ధృవీకరించండి"
                                } else {
                                    "Verify OTP"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = EmPalette.MintBg,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isTelugu) {
                                    "మొబైల్ నంబర్ $maskedPhone కు పంపిన 4 అంకెల కోడ్ నమోదు చేయండి"
                                } else {
                                    "Enter 4-digit code sent to $maskedPhone"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = EmPalette.MintBg.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Crisp high-contrast Demo OTP pill
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.Mint,
                                border = BorderStroke(1.dp, EmPalette.MintBg.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (isTelugu) "డెమో OTP: 1234" else "Demo OTP: 1234",
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // 4 Big Cream OTP Boxes
                            Row(
                                modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                for (i in 0..3) {
                                    val filled = otpDigits[i].isNotEmpty()
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = EmPalette.MintBg,
                                        border = BorderStroke(
                                            width = if (filled) 2.5.dp else 2.dp,
                                            color = if (filled) EmPalette.Orange else EmPalette.Mint
                                        ),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(66.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            BasicTextField(
                                                value = otpDigits[i],
                                                onValueChange = { raw ->
                                                    if (otpLockSeconds > 0) return@BasicTextField
                                                    val digits = raw.filter { it.isDigit() }
                                                    otpError = null
                                                    when {
                                                        digits.length > 1 -> {
                                                            val p = digits.take(4)
                                                            for (idx in 0..3) otpDigits[idx] = p.getOrNull(idx)?.toString().orEmpty()
                                                            runCatching { otpFocus[p.length.coerceAtMost(3)].requestFocus() }
                                                        }
                                                        digits.isEmpty() -> otpDigits[i] = ""
                                                        else -> {
                                                            otpDigits[i] = digits.last().toString()
                                                            if (i < 3) runCatching { otpFocus[i + 1].requestFocus() }
                                                        }
                                                    }
                                                },
                                                enabled = otpLockSeconds == 0,
                                                singleLine = true,
                                                cursorBrush = SolidColor(EmPalette.Orange),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                textStyle = TextStyle(
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 28.sp,
                                                    color = EmPalette.Ink,
                                                    textAlign = TextAlign.Center
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(otpFocus[i])
                                                    .onPreviewKeyEvent { e ->
                                                        if (e.type == KeyEventType.KeyDown &&
                                                            e.key == Key.Backspace &&
                                                            otpDigits[i].isEmpty() &&
                                                            i > 0
                                                        ) {
                                                            otpDigits[i - 1] = ""
                                                            runCatching { otpFocus[i - 1].requestFocus() }
                                                            true
                                                        } else false
                                                    }
                                                    .testTag("login_otp_box_$i")
                                            )
                                        }
                                    }
                                }
                            }

                            if (otpLockSeconds > 0 || otpError != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                val alertText = if (otpLockSeconds > 0) {
                                    "${s.mpinOtpLockedMsg} ${otpLockSeconds}s"
                                } else otpError.orEmpty()
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmPalette.Orange.copy(alpha = 0.34f),
                                    border = BorderStroke(1.dp, EmPalette.Orange),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = alertText,
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EmPalette.MintBg,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // Full-width Orange Verify & Continue Button
                            Button(
                                onClick = {
                                    when (val otpRes = userStore.verifyResetOtp(otpDigits.joinToString(""))) {
                                        is OtpVerifyResult.WrongOtp -> {
                                            for (i in 0..3) otpDigits[i] = ""
                                            runCatching { otpFocus[0].requestFocus() }
                                            otpError = "${s.loginWrongOtp} (${otpRes.remainingAttempts} ${s.mpinAttemptsLeft})"
                                            triggerShake()
                                        }
                                        is OtpVerifyResult.LockedOut -> {
                                            for (i in 0..3) otpDigits[i] = ""
                                            otpLockSeconds = otpRes.remainingSeconds
                                            triggerShake()
                                        }
                                        OtpVerifyResult.Success -> {
                                            val existing = userStore.findExistingUserByPhone(fullNumber)
                                            if (isResettingMpin) {
                                                pendingProfile = pendingProfile ?: existing
                                                newMpinInput = ""
                                                confirmMpinInput = ""
                                                setMpinError = null
                                                step = VelaAuthStep.SET_MPIN
                                            } else {
                                                // Go directly to Home (exact flow: Splash -> Login -> OTP -> Home)
                                                val langName = if (isTelugu) "Telugu" else "English"
                                                val profile = (existing ?: SahayamUserProfile(
                                                    name = "Raju",
                                                    age = "52",
                                                    role = "Patient",
                                                    language = langName,
                                                    healthIssue = "Sugar + BP",
                                                    countryCode = selectedCountry.code,
                                                    countryName = selectedCountry.name,
                                                    mobile = mobileInput,
                                                    fullNumber = fullNumber,
                                                    loginTime = System.currentTimeMillis()
                                                )).copy(
                                                    language = langName,
                                                    loginTime = System.currentTimeMillis()
                                                )
                                                userStore.saveUser(profile)
                                                onLoginSuccess(profile)
                                            }
                                        }
                                    }
                                },
                                enabled = otpLockSeconds == 0,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White,
                                    disabledContainerColor = EmPalette.MintBg.copy(alpha = 0.25f),
                                    disabledContentColor = EmPalette.MintBg.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("login_verify_button")
                            ) {
                                Text(
                                    text = if (isTelugu) "ధృవీకరించి కొనసాగండి" else "Verify & Continue",
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            if (resendSeconds > 0) {
                                Text(
                                    text = if (isTelugu) {
                                        "OTP మళ్ళీ పంపడానికి 00:${resendSeconds.toString().padStart(2, '0')}"
                                    } else {
                                        "Resend OTP in 00:${resendSeconds.toString().padStart(2, '0')}"
                                    },
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = EmPalette.MintBg
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        for (i in 0..3) otpDigits[i] = ""
                                        resendSeconds = 28
                                        otpError = null
                                        runCatching { otpFocus[0].requestFocus() }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (isTelugu) "OTP మళ్ళీ పంపండి" else "Resend OTP",
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = EmPalette.Orange
                                    )
                                }
                            }
                        }

                        // Preserved Returning-User MPIN Login
                        VelaAuthStep.MPIN_LOGIN -> {
                            val targetUser = rememberedUser
                            if (targetUser == null) {
                                step = VelaAuthStep.MOBILE
                            } else {
                                VelaCareLogo(size = 68.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = s.mpinTitle,
                                    fontFamily = textFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.MintBg
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = EmPalette.MintBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ProfileAvatar(
                                            photoPath = profilePhotoPath,
                                            size = 48.dp,
                                            borderColor = EmPalette.Deep,
                                            borderWidth = 2.dp,
                                            showCameraBadge = false,
                                            contentDescription = targetUser.name
                                        )
                                        Column {
                                            Text(
                                                text = targetUser.name,
                                                fontFamily = textFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = EmPalette.Deep
                                            )
                                            Text(
                                                text = SahayamUserStore.maskPhone(targetUser.countryCode, targetUser.mobile, targetUser.fullNumber),
                                                fontFamily = JakartaFont,
                                                fontSize = 13.sp,
                                                color = EmPalette.Muted
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(22.dp))
                                Row(
                                    modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    for (i in 0..3) {
                                        val filled = mpinDigits[i].isNotEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = EmPalette.MintBg,
                                            border = BorderStroke(if (filled) 2.5.dp else 1.5.dp, if (filled) EmPalette.Orange else EmPalette.Border),
                                            modifier = Modifier.size(62.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                BasicTextField(
                                                    value = mpinDigits[i],
                                                    onValueChange = { raw ->
                                                        if (mpinLockSeconds > 0) return@BasicTextField
                                                        val digits = raw.filter { it.isDigit() }
                                                        mpinError = null
                                                        when {
                                                            digits.length > 1 -> {
                                                                val p = digits.take(4)
                                                                for (idx in 0..3) mpinDigits[idx] = p.getOrNull(idx)?.toString().orEmpty()
                                                                runCatching { mpinFocus[p.length.coerceAtMost(3)].requestFocus() }
                                                            }
                                                            digits.isEmpty() -> mpinDigits[i] = ""
                                                            else -> {
                                                                mpinDigits[i] = digits.last().toString()
                                                                if (i < 3) runCatching { mpinFocus[i + 1].requestFocus() }
                                                            }
                                                        }
                                                    },
                                                    enabled = mpinLockSeconds == 0,
                                                    singleLine = true,
                                                    visualTransformation = PasswordVisualTransformation('●'),
                                                    cursorBrush = SolidColor(EmPalette.Orange),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                    textStyle = TextStyle(
                                                        fontFamily = JakartaFont,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 26.sp,
                                                        color = EmPalette.Ink,
                                                        textAlign = TextAlign.Center
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .focusRequester(mpinFocus[i])
                                                        .testTag("login_mpin_box_$i")
                                                )
                                            }
                                        }
                                    }
                                }
                                if (mpinLockSeconds > 0 || mpinError != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (mpinLockSeconds > 0) "${s.mpinLockedMsg} ${mpinLockSeconds}s" else mpinError.orEmpty(),
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EmPalette.MintBg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.Orange.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                            .padding(10.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        selectedCountry = LOGIN_COUNTRIES.find { it.code == targetUser.countryCode } ?: LOGIN_COUNTRIES.first()
                                        mobileInput = targetUser.mobile
                                        for (i in 0..3) { mpinDigits[i] = ""; otpDigits[i] = "" }
                                        mpinError = null
                                        otpError = null
                                        resendSeconds = 28
                                        pendingProfile = targetUser
                                        isResettingMpin = true
                                        step = VelaAuthStep.OTP
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("login_forgot_mpin_button")
                                ) {
                                    Text(s.mpinForgotButton, fontFamily = textFont, fontWeight = FontWeight.Bold, color = EmPalette.Mint)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val pin = mpinDigits.joinToString("")
                                        if (pin.length != 4) {
                                            mpinError = s.mpinErrFourDigits
                                            triggerShake()
                                        } else {
                                            when (val res = userStore.verifyMpin(targetUser.fullNumber, pin)) {
                                                is MpinVerifyResult.Success -> {
                                                    val refreshed = res.profile.copy(loginTime = System.currentTimeMillis())
                                                    userStore.saveUser(refreshed)
                                                    onLoginSuccess(refreshed)
                                                }
                                                is MpinVerifyResult.WrongPin -> {
                                                    for (i in 0..3) mpinDigits[i] = ""
                                                    mpinError = "${s.mpinWrongPrefix} (${res.remainingAttempts} ${s.mpinAttemptsLeft})"
                                                    triggerShake()
                                                }
                                                is MpinVerifyResult.LockedOut -> {
                                                    for (i in 0..3) mpinDigits[i] = ""
                                                    mpinLockSeconds = res.remainingSeconds
                                                    triggerShake()
                                                }
                                                MpinVerifyResult.NotConfigured -> step = VelaAuthStep.MOBILE
                                            }
                                        }
                                    },
                                    enabled = mpinLockSeconds == 0,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("login_mpin_unlock_button")
                                ) {
                                    Text(s.mpinUnlockButton, fontFamily = textFont, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                }
                            }
                        }

                        // Preserved Forgot MPIN Reset Step
                        VelaAuthStep.SET_MPIN -> {
                            val target = pendingProfile
                            VelaCareLogo(size = 64.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = s.mpinResetTitle,
                                fontFamily = textFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                color = EmPalette.MintBg
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = s.mpinResetSub,
                                fontFamily = textFont,
                                fontSize = 14.sp,
                                color = EmPalette.MintBg.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            OutlinedTextField(
                                value = newMpinInput,
                                onValueChange = { newMpinInput = it.filter { c -> c.isDigit() }.take(4); setMpinError = null },
                                label = { Text(s.mpinNewLabel, color = EmPalette.Deep) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = EmPalette.MintBg,
                                    unfocusedContainerColor = EmPalette.MintBg,
                                    focusedBorderColor = EmPalette.Orange,
                                    unfocusedBorderColor = EmPalette.Border
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("login_set_mpin_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmMpinInput,
                                onValueChange = { confirmMpinInput = it.filter { c -> c.isDigit() }.take(4); setMpinError = null },
                                label = { Text(s.mpinConfirmLabel, color = EmPalette.Deep) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = EmPalette.MintBg,
                                    unfocusedContainerColor = EmPalette.MintBg,
                                    focusedBorderColor = EmPalette.Orange,
                                    unfocusedBorderColor = EmPalette.Border
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("login_confirm_mpin_input")
                            )
                            if (setMpinError != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = setMpinError.orEmpty(),
                                    color = EmPalette.MintBg,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth().background(EmPalette.Orange.copy(alpha = 0.25f), RoundedCornerShape(12.dp)).padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    when {
                                        newMpinInput.length != 4 -> setMpinError = s.mpinErrFourDigits
                                        newMpinInput != confirmMpinInput -> setMpinError = s.mpinErrMismatch
                                        target != null -> {
                                            userStore.setMpin(target.fullNumber, newMpinInput)
                                            val refreshed = target.copy(loginTime = System.currentTimeMillis())
                                            userStore.saveUser(refreshed)
                                            isResettingMpin = false
                                            Toast.makeText(context, s.mpinResetSuccessToast, Toast.LENGTH_SHORT).show()
                                            onLoginSuccess(refreshed)
                                        }
                                        else -> step = VelaAuthStep.MOBILE
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange, contentColor = EmPalette.White),
                                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("login_save_mpin_button")
                            ) {
                                Text(s.mpinResetSaveButton, fontFamily = textFont, fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    isResettingMpin = false
                                    step = VelaAuthStep.MOBILE
                                },
                                border = BorderStroke(1.dp, EmPalette.MintBg.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(s.mpinBackButton, color = EmPalette.MintBg, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
