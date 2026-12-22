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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.firebase.PhoneAuthErrorText
import com.example.firebase.PhoneAuthEvent
import com.example.firebase.buildValidatedE164
import com.example.firebase.getFirebaseProjectId
import com.example.firebase.mapPhoneAuthError
import com.example.firebase.savePhoneUserToFirestore
import com.example.firebase.startPhoneVerification
import com.example.firebase.verifyPhoneOtpAndSignIn
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.google.firebase.auth.PhoneAuthProvider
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
 * Screens 2 & 3 — VelaCare Login & Real Firebase Phone Auth OTP Flow
 * (Dark Green #0B3D2E, Cream #FFF8E7, Light Green #DCFCE7, Orange #F97316).
 * Uses +91 10-digit Indian mobile numbers, real 6-digit SMS OTP, automatic SMS verification,
 * 30-second resend timer, EN / తెలుగు toggle, and persists uid & mobile in Firestore users/{uid}.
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

    var step by remember { mutableStateOf(VelaAuthStep.MOBILE) }
    val selectedCountry = LOGIN_COUNTRIES.first() // Locked to India +91
    var mobileInput by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<PhoneAuthErrorText?>(null) }
    var isSendingOtp by remember { mutableStateOf(false) }

    // Real Firebase Phone Auth 6-digit OTP state (30-second resend timer)
    val otpDigits = remember { mutableStateListOf("", "", "", "", "", "") }
    val otpFocus = remember { List(6) { FocusRequester() } }
    var verificationId by remember { mutableStateOf("") }
    var forceResendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var otpError by remember { mutableStateOf<PhoneAuthErrorText?>(null) }
    var otpLockSeconds by remember { mutableIntStateOf(userStore.otpLockRemainingSeconds()) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    val firebaseProjectId = remember { getFirebaseProjectId() }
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

    val completePhoneSignIn: (String, String?) -> Unit = { verifiedUid, verifiedPhone ->
        scope.launch {
            val e164 = verifiedPhone?.takeIf { it.isNotBlank() } ?: fullNumber
            val existing = userStore.findExistingUserByPhone(e164)
            val langName = if (isTelugu) "Telugu" else "English"
            val profile = (existing ?: SahayamUserProfile(
                name = "Raju",
                age = "52",
                role = "Patient",
                language = langName,
                healthIssue = "Sugar + BP",
                countryCode = "+91",
                countryName = "India",
                mobile = mobileInput.ifBlank { e164.removePrefix("+91") },
                fullNumber = e164,
                loginTime = System.currentTimeMillis(),
                uid = verifiedUid
            )).copy(
                language = langName,
                fullNumber = e164,
                uid = verifiedUid,
                loginTime = System.currentTimeMillis()
            )
            savePhoneUserToFirestore(
                context = context,
                uid = verifiedUid,
                phoneNumber = e164,
                displayName = profile.name
            )
            userStore.recordOtpVerificationSuccess()
            userStore.saveUser(profile)
            isVerifyingOtp = false
            isSendingOtp = false
            if (isResettingMpin) {
                pendingProfile = pendingProfile?.copy(uid = verifiedUid, fullNumber = e164) ?: profile
                newMpinInput = ""
                confirmMpinInput = ""
                setMpinError = null
                step = VelaAuthStep.SET_MPIN
            } else {
                onLoginSuccess(profile)
            }
        }
    }

    val dispatchPhoneOtp: (Boolean, String, String, Boolean) -> Unit = { isResend, e164Phone, digitsOnly, forMpinReset ->
        isSendingOtp = true
        mobileError = null
        otpError = null
        val normalizedE164 = buildValidatedE164("+91", digitsOnly) ?: e164Phone.filter { it.isDigit() || it == '+' }
        startPhoneVerification(
            context = context,
            e164Phone = normalizedE164,
            resendToken = if (isResend) forceResendToken else null
        ) { event ->
            when (event) {
                is PhoneAuthEvent.CodeSent -> {
                    isSendingOtp = false
                    verificationId = event.verificationId
                    forceResendToken = event.resendToken
                    for (i in 0..5) otpDigits[i] = ""
                    otpError = null
                    otpLockSeconds = userStore.otpLockRemainingSeconds()
                    mobileInput = digitsOnly
                    isResettingMpin = forMpinReset
                    resendSeconds = 30
                    step = VelaAuthStep.OTP
                }
                is PhoneAuthEvent.Verified -> {
                    isVerifyingOtp = true
                    completePhoneSignIn(event.uid, event.phoneNumber)
                }
                is PhoneAuthEvent.Error -> {
                    isSendingOtp = false
                    isVerifyingOtp = false
                    // Reset verification state after a failed send attempt so retries start fresh
                    verificationId = ""
                    forceResendToken = null
                    val errText = PhoneAuthErrorText(event.messageEn, event.messageTe)
                    if (step == VelaAuthStep.OTP) {
                        otpError = errText
                        triggerShake()
                    } else {
                        mobileError = errText
                    }
                }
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
                            for (i in 0..5) otpDigits[i] = ""
                            for (i in 0..3) mpinDigits[i] = ""
                            otpError = null
                            mpinError = null
                            isSendingOtp = false
                            isVerifyingOtp = false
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
                            VelaCareLogo(size = 76.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            VelaCareWordmark(fontSize = 27.sp, onDark = true)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "SUGAR BP REMINDER",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 2.sp,
                                color = EmPalette.Mint
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = if (isTelugu) {
                                    if (rememberedUser != null) "మళ్ళీ స్వాగతం 🙏" else "స్వాగతం 🙏"
                                } else {
                                    if (rememberedUser != null) "Welcome Back 🙏" else "Welcome to VelaCare 🙏"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = EmPalette.MintBg,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isTelugu) "మీ ఆరోగ్యం 💚 • రోజూ జాగ్రత్త" else "Your Health 💚 • Daily Care",
                                fontFamily = textFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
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
                                    text = if (isTelugu) "📱 మొబైల్ నంబర్" else "📱 Mobile Number",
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
                                shape = RoundedCornerShape(14.dp),
                                color = EmPalette.MintBg,
                                border = BorderStroke(
                                    width = if (mobileError != null) 2.dp else 1.5.dp,
                                    color = if (mobileError != null) EmPalette.Orange else EmPalette.Mint
                                ),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "🇮🇳",
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "+91",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = EmPalette.Deep
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(26.dp)
                                            .background(EmPalette.Deep.copy(alpha = 0.36f))
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (mobileInput.isEmpty()) {
                                            Text(
                                                text = "9876543210",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 16.5.sp,
                                                letterSpacing = 1.sp,
                                                color = EmPalette.Ink.copy(alpha = 0.45f)
                                            )
                                        }
                                        BasicTextField(
                                            value = mobileInput,
                                            onValueChange = { raw ->
                                                val digits = raw.filter { it.isDigit() }
                                                mobileInput = if (digits.length == 12 && digits.startsWith("91")) {
                                                    digits.drop(2)
                                                } else {
                                                    digits.take(10)
                                                }
                                                mobileError = null
                                            },
                                            enabled = !isSendingOtp,
                                            singleLine = true,
                                            cursorBrush = SolidColor(EmPalette.Orange),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = TextStyle(
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                letterSpacing = 1.1.sp,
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
                                        text = mobileError!!.localized(isTelugu),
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
                                    val validE164 = buildValidatedE164("+91", mobileInput)
                                    if (validE164 == null) {
                                        mobileError = PhoneAuthErrorText(
                                            messageEn = "Please enter a valid 10-digit Indian mobile number.",
                                            messageTe = "దయచేసి సరైన 10 అంకెల భారత మొబైల్ నంబర్ నమోదు చేయండి."
                                        )
                                    } else {
                                        dispatchPhoneOtp(false, validE164, mobileInput, false)
                                    }
                                },
                                enabled = !isSendingOtp,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White,
                                    disabledContainerColor = EmPalette.Orange.copy(alpha = 0.6f),
                                    disabledContentColor = EmPalette.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("login_send_otp_button")
                            ) {
                                if (isSendingOtp) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = EmPalette.White
                                        )
                                        Text(
                                            text = if (isTelugu) "OTP పంపుతున్నాము..." else "Sending OTP...",
                                            fontFamily = textFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isTelugu) "📩 OTP పంపండి" else "📩 Send OTP",
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }

                            if (firebaseProjectId.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Project ID: $firebaseProjectId",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.5.sp,
                                    color = EmPalette.MintBg.copy(alpha = 0.62f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_firebase_project_id")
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

                        // SCREEN 3 — REAL 6-DIGIT SMS OTP
                        VelaAuthStep.OTP -> {
                            VelaCareLogo(size = 58.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (isResettingMpin) {
                                    s.mpinResetOtpTitle
                                } else if (isTelugu) {
                                    "🔐 OTP ధృవీకరించండి"
                                } else {
                                    "🔐 Verify OTP"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = EmPalette.MintBg,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isTelugu) {
                                    "మొబైల్ నంబర్ $maskedPhone కు పంపిన 6 అంకెల SMS కోడ్ నమోదు చేయండి"
                                } else {
                                    "Enter 6-digit SMS code sent to $maskedPhone"
                                },
                                fontFamily = textFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = EmPalette.MintBg.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            // 6 Responsive Cream OTP Boxes (fits narrow & wide phones cleanly)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset { IntOffset(shake.value.roundToInt(), 0) },
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0..5) {
                                    val filled = otpDigits[i].isNotEmpty()
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmPalette.MintBg,
                                        border = BorderStroke(
                                            width = if (filled) 2.dp else 1.5.dp,
                                            color = if (filled) EmPalette.Orange else EmPalette.Mint
                                        ),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp, max = 52.dp)
                                            .aspectRatio(0.92f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            BasicTextField(
                                                value = otpDigits[i],
                                                onValueChange = { raw ->
                                                    if (otpLockSeconds > 0 || isVerifyingOtp) return@BasicTextField
                                                    val digits = raw.filter { it.isDigit() }
                                                    otpError = null
                                                    when {
                                                        digits.length > 1 -> {
                                                            val p = digits.take(6)
                                                            for (idx in 0..5) otpDigits[idx] = p.getOrNull(idx)?.toString().orEmpty()
                                                            runCatching { otpFocus[p.length.coerceAtMost(5)].requestFocus() }
                                                        }
                                                        digits.isEmpty() -> otpDigits[i] = ""
                                                        else -> {
                                                            otpDigits[i] = digits.last().toString()
                                                            if (i < 5) runCatching { otpFocus[i + 1].requestFocus() }
                                                        }
                                                    }
                                                },
                                                enabled = otpLockSeconds == 0 && !isVerifyingOtp,
                                                singleLine = true,
                                                cursorBrush = SolidColor(EmPalette.Orange),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                textStyle = TextStyle(
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 19.sp,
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
                                } else otpError!!.localized(isTelugu)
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

                            Spacer(modifier = Modifier.height(20.dp))

                            // Full-width Orange Verify & Continue Button
                            Button(
                                onClick = {
                                    val code = otpDigits.joinToString("")
                                    if (code.length != 6) {
                                        otpError = PhoneAuthErrorText(
                                            messageEn = "Please enter the complete 6-digit OTP.",
                                            messageTe = "దయచేసి 6 అంకెల OTP ను పూర్తిగా నమోదు చేయండి."
                                        )
                                        triggerShake()
                                    } else {
                                        isVerifyingOtp = true
                                        otpError = null
                                        scope.launch {
                                            val verifyRes = verifyPhoneOtpAndSignIn(
                                                verificationId = verificationId,
                                                otpCode = code,
                                                displayName = pendingProfile?.name ?: userStore.findExistingUserByPhone(fullNumber)?.name ?: "Raju"
                                            )
                                            verifyRes.onSuccess { uid ->
                                                completePhoneSignIn(uid, fullNumber)
                                            }.onFailure { err ->
                                                isVerifyingOtp = false
                                                for (i in 0..5) otpDigits[i] = ""
                                                runCatching { otpFocus[0].requestFocus() }
                                                val mapped = mapPhoneAuthError(err)
                                                when (val rate = userStore.recordOtpVerificationFailure()) {
                                                    is OtpVerifyResult.LockedOut -> {
                                                        otpLockSeconds = rate.remainingSeconds
                                                        otpError = mapped
                                                    }
                                                    is OtpVerifyResult.WrongOtp -> {
                                                        otpError = mapped
                                                    }
                                                    OtpVerifyResult.Success -> Unit
                                                }
                                                triggerShake()
                                            }
                                        }
                                    }
                                },
                                enabled = otpLockSeconds == 0 && !isVerifyingOtp,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White,
                                    disabledContainerColor = EmPalette.MintBg.copy(alpha = 0.25f),
                                    disabledContentColor = EmPalette.MintBg.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("login_verify_button")
                            ) {
                                if (isVerifyingOtp) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = EmPalette.White
                                        )
                                        Text(
                                            text = if (isTelugu) "ధృవీకరిస్తున్నాము..." else "Verifying...",
                                            fontFamily = textFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isTelugu) "✅ ధృవీకరించి కొనసాగండి" else "✅ Verify & Continue",
                                        fontFamily = textFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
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
                                        val validE164 = buildValidatedE164("+91", mobileInput)
                                        if (validE164 != null && !isSendingOtp) {
                                            dispatchPhoneOtp(true, validE164, mobileInput, isResettingMpin)
                                        }
                                    },
                                    enabled = !isSendingOtp && !isVerifyingOtp,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (isSendingOtp) {
                                            if (isTelugu) "మళ్ళీ పంపుతున్నాము..." else "Resending..."
                                        } else {
                                            if (isTelugu) "OTP మళ్ళీ పంపండి" else "Resend OTP"
                                        },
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
                                        val cleanDigits = targetUser.mobile.filter { it.isDigit() }.takeLast(10)
                                        val e164 = buildValidatedE164("+91", cleanDigits) ?: targetUser.fullNumber
                                        for (i in 0..3) mpinDigits[i] = ""
                                        for (i in 0..5) otpDigits[i] = ""
                                        mpinError = null
                                        otpError = null
                                        pendingProfile = targetUser
                                        dispatchPhoneOtp(false, e164, cleanDigits, true)
                                    },
                                    enabled = !isSendingOtp,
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
