package com.example.ui.sahayam

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MpinVerifyResult
import com.example.data.OtpVerifyResult
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.locText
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

private enum class SahayamLoginStep { MPIN_LOGIN, MOBILE, OTP, PROFILE, SET_MPIN }

/**
 * Screen 1 — Corporate Premium Sahayam Login Gate (Offline-first).
 * Strict Emerald Green palette (#0B4F4A, #0F766E, #E6F4F1, #FFFFFF).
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
    val openPhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdateProfilePhoto)

    val rememberedUser = remember(userStore) { userStore.getLastRegisteredUser() }
    val rememberedHasMpin = remember(rememberedUser) {
        rememberedUser != null && userStore.hasMpin(rememberedUser.fullNumber)
    }

    var step by remember {
        mutableStateOf(if (rememberedHasMpin) SahayamLoginStep.MPIN_LOGIN else SahayamLoginStep.MOBILE)
    }
    var selectedCountry by remember { mutableStateOf(LOGIN_COUNTRIES.first()) }
    var countryMenuOpen by remember { mutableStateOf(false) }
    var mobileInput by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }

    // MPIN Login state
    val mpinDigits = remember { mutableStateListOf("", "", "", "") }
    val mpinFocus = remember { List(4) { FocusRequester() } }
    var mpinError by remember { mutableStateOf<String?>(null) }
    var mpinLockSeconds by remember { mutableIntStateOf(userStore.mpinLockRemainingSeconds()) }

    // Optional Set / Reset MPIN state (after registration, OTP login, or Forgot MPIN)
    var pendingProfile by remember { mutableStateOf<SahayamUserProfile?>(null) }
    var isResettingMpin by remember { mutableStateOf(false) }
    var newMpinInput by remember { mutableStateOf("") }
    var confirmMpinInput by remember { mutableStateOf("") }
    var setMpinError by remember { mutableStateOf<String?>(null) }

    // Step 2: 4-box OTP
    val otpDigits = remember { mutableStateListOf("", "", "", "") }
    val otpFocus = remember { List(4) { FocusRequester() } }
    var otpError by remember { mutableStateOf<String?>(null) }
    var otpLockSeconds by remember { mutableIntStateOf(userStore.otpLockRemainingSeconds()) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    val shake = remember { Animatable(0f) }

    // Step 3: First-time profile
    var nameInput by remember { mutableStateOf("") }
    var ageInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Patient") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var profileError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(rememberedUser, rememberedHasMpin) {
        if (rememberedHasMpin && rememberedUser != null) {
            val mapped = when (rememberedUser.language.lowercase()) {
                "telugu" -> AppLanguage.TE
                "hindi" -> AppLanguage.HI
                "tamil" -> AppLanguage.TA
                "kannada" -> AppLanguage.KN
                "spanish" -> AppLanguage.ES
                else -> AppLanguage.EN
            }
            onSelectLanguage(mapped)
        }
    }

    LaunchedEffect(step, resendSeconds) {
        if (step == SahayamLoginStep.OTP && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    LaunchedEffect(step, mpinLockSeconds) {
        if (step == SahayamLoginStep.MPIN_LOGIN && mpinLockSeconds > 0) {
            delay(1000L)
            mpinLockSeconds = userStore.mpinLockRemainingSeconds()
            if (mpinLockSeconds == 0) mpinError = null
        }
    }

    LaunchedEffect(step, otpLockSeconds) {
        if (step == SahayamLoginStep.OTP && otpLockSeconds > 0) {
            delay(1000L)
            otpLockSeconds = userStore.otpLockRemainingSeconds()
            if (otpLockSeconds == 0) otpError = null
        }
    }

    LaunchedEffect(step) {
        when (step) {
            SahayamLoginStep.OTP -> {
                otpLockSeconds = userStore.otpLockRemainingSeconds()
                delay(150L)
                runCatching { otpFocus[0].requestFocus() }
            }
            SahayamLoginStep.MPIN_LOGIN -> {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.Deep)
            .statusBarsPadding()
            .testTag("sahayam_login_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Corporate Deep Emerald Hero Top
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = EmPalette.Mint,
                border = BorderStroke(3.dp, EmPalette.White),
                shadowElevation = 6.dp,
                modifier = Modifier.size(78.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_health_shield_1797913273586),
                    contentDescription = "Sahayam Health Shield",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.loginWelcomeTitle,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                color = EmPalette.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = s.loginSubtitle,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = EmPalette.Mint,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            // Step pill bar
            if (step != SahayamLoginStep.MPIN_LOGIN) {
                val stepIdx = when (step) {
                    SahayamLoginStep.MOBILE -> 0
                    SahayamLoginStep.OTP -> 1
                    SahayamLoginStep.PROFILE -> 2
                    SahayamLoginStep.SET_MPIN -> 3
                    SahayamLoginStep.MPIN_LOGIN -> 0
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0..3) {
                        Box(
                            modifier = Modifier
                                .width(if (i == stepIdx) 28.dp else 10.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (i <= stepIdx) EmPalette.Mint else EmPalette.White.copy(alpha = 0.25f))
                        )
                    }
                }
            }
        }

        // Crisp White Elevated Sheet Card
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = EmPalette.White,
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "login_step"
                ) { activeStep ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (activeStep) {
                            SahayamLoginStep.MPIN_LOGIN -> {
                                val targetUser = rememberedUser
                                if (targetUser == null) {
                                    step = SahayamLoginStep.MOBILE
                                } else {
                                    val userMasked = SahayamUserStore.maskPhone(
                                        targetUser.countryCode,
                                        targetUser.mobile,
                                        targetUser.fullNumber
                                    )

                                    Text(
                                        text = s.mpinTitle,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 21.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = EmPalette.Mint,
                                        border = BorderStroke(1.dp, EmPalette.Border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ProfileAvatar(
                                                photoPath = profilePhotoPath,
                                                size = 52.dp,
                                                borderColor = EmPalette.Deep,
                                                borderWidth = 2.dp,
                                                showCameraBadge = false,
                                                contentDescription = targetUser.name
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = targetUser.name,
                                                    fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp,
                                                    color = EmPalette.Deep
                                                )
                                                Text(
                                                    text = userMasked,
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.5.sp,
                                                    color = EmPalette.Muted
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = s.mpinEnterPrompt,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.5.sp,
                                        color = EmPalette.Ink
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        for (i in 0..3) {
                                            val filled = mpinDigits[i].isNotEmpty()
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (filled) EmPalette.Mint else EmPalette.MintBg,
                                                border = BorderStroke(
                                                    width = 2.dp,
                                                    color = if (filled) EmPalette.Deep else EmPalette.Border
                                                ),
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
                                                        cursorBrush = SolidColor(EmPalette.Deep),
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                        textStyle = TextStyle(
                                                            fontFamily = JakartaFont,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 26.sp,
                                                            color = EmPalette.Deep,
                                                            textAlign = TextAlign.Center
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .focusRequester(mpinFocus[i])
                                                            .onPreviewKeyEvent { e ->
                                                                if (e.type == KeyEventType.KeyDown &&
                                                                    e.key == Key.Backspace &&
                                                                    mpinDigits[i].isEmpty() &&
                                                                    i > 0
                                                                ) {
                                                                    mpinDigits[i - 1] = ""
                                                                    runCatching { mpinFocus[i - 1].requestFocus() }
                                                                    true
                                                                } else false
                                                            }
                                                            .testTag("login_mpin_box_$i")
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (mpinLockSeconds > 0 || mpinError != null) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        val alertText = if (mpinLockSeconds > 0) {
                                            "${s.mpinLockedMsg} ${mpinLockSeconds}s"
                                        } else mpinError.orEmpty()
                                        Text(
                                            text = alertText,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = EmPalette.AlertRed,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(EmPalette.AlertTint, RoundedCornerShape(12.dp))
                                                .padding(10.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    TextButton(
                                        onClick = {
                                            selectedCountry = LOGIN_COUNTRIES.find { it.code == targetUser.countryCode }
                                                ?: LOGIN_COUNTRIES.first()
                                            mobileInput = targetUser.mobile
                                            for (i in 0..3) {
                                                mpinDigits[i] = ""
                                                otpDigits[i] = ""
                                            }
                                            mpinError = null
                                            otpError = null
                                            otpLockSeconds = userStore.otpLockRemainingSeconds()
                                            resendSeconds = 30
                                            pendingProfile = targetUser
                                            isResettingMpin = true
                                            step = SahayamLoginStep.OTP
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("login_forgot_mpin_button")
                                    ) {
                                        Text(
                                            text = s.mpinForgotButton,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = EmPalette.Deep
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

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
                                                        runCatching { mpinFocus[0].requestFocus() }
                                                        mpinError = "${s.mpinWrongPrefix} (${res.remainingAttempts} ${s.mpinAttemptsLeft})"
                                                        triggerShake()
                                                    }
                                                    is MpinVerifyResult.LockedOut -> {
                                                        for (i in 0..3) mpinDigits[i] = ""
                                                        mpinLockSeconds = res.remainingSeconds
                                                        triggerShake()
                                                    }
                                                    MpinVerifyResult.NotConfigured -> {
                                                        step = SahayamLoginStep.MOBILE
                                                    }
                                                }
                                            }
                                        },
                                        enabled = mpinLockSeconds == 0,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmPalette.Orange,
                                            contentColor = EmPalette.White,
                                            disabledContainerColor = EmPalette.Mint,
                                            disabledContentColor = EmPalette.Deep
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .testTag("login_mpin_unlock_button")
                                    ) {
                                        Text(
                                            text = s.mpinUnlockButton,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    androidx.compose.material3.OutlinedButton(
                                        onClick = {
                                            for (i in 0..3) mpinDigits[i] = ""
                                            mpinError = null
                                            isResettingMpin = false
                                            step = SahayamLoginStep.MOBILE
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("login_switch_to_otp_button")
                                    ) {
                                        Text(
                                            text = s.mpinUseOtpButton,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                }
                            }

                            SahayamLoginStep.MOBILE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.loginEnterMobile,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = {
                                            speakActive(
                                                locText(
                                                    activeLang,
                                                    en = "Please enter your mobile number and tap Send OTP.",
                                                    te = "దయచేసి మీ మొబైల్ నంబర్ ఎంటర్ చేసి ఓటీపీ పంపండి బటన్ నొక్కండి.",
                                                    hi = "कृपया अपना मोबाइल नंबर दर्ज करें और OTP भेजें दबाएं।",
                                                    ta = "உங்கள் மொபைல் எண்ணை உள்ளிட்டு OTP அனுப்பு என்பதைத் தட்டவும்.",
                                                    kn = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ OTP ಕಳುಹಿಸಿ ಒತ್ತಿ."
                                                ),
                                                "Please enter your mobile number and tap Send OTP.",
                                                1
                                            )
                                        },
                                        shape = CircleShape,
                                        color = EmPalette.IconYellow,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Speak",
                                                tint = EmPalette.Deep,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        Surface(
                                            onClick = { countryMenuOpen = true },
                                            shape = RoundedCornerShape(16.dp),
                                            color = EmPalette.Mint,
                                            border = BorderStroke(1.2.dp, EmPalette.Border),
                                            modifier = Modifier
                                                .height(60.dp)
                                                .testTag("login_country_picker")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(selectedCountry.flag, fontSize = 22.sp)
                                                Text(
                                                    text = selectedCountry.code,
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = EmPalette.Deep
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "Country",
                                                    tint = EmPalette.Deep
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = countryMenuOpen,
                                            onDismissRequest = { countryMenuOpen = false },
                                            modifier = Modifier.background(EmPalette.White)
                                        ) {
                                            LOGIN_COUNTRIES.forEach { country ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "${country.flag}  ${country.name}  (${country.code})",
                                                            fontFamily = JakartaFont,
                                                            fontWeight = if (country == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 16.sp,
                                                            color = if (country == selectedCountry) EmPalette.Primary else EmPalette.Ink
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

                                    OutlinedTextField(
                                        value = mobileInput,
                                        onValueChange = { raw ->
                                            mobileInput = raw.filter { it.isDigit() }.take(selectedCountry.maxDigits)
                                            mobileError = null
                                        },
                                        placeholder = {
                                            Text(
                                                text = "9876543210",
                                                fontSize = 19.sp,
                                                color = EmPalette.Muted.copy(alpha = 0.6f)
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        textStyle = TextStyle(
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 21.sp,
                                            letterSpacing = 1.sp,
                                            color = EmPalette.Ink
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmPalette.Primary,
                                            unfocusedBorderColor = EmPalette.Border,
                                            focusedContainerColor = EmPalette.White,
                                            unfocusedContainerColor = EmPalette.MintBg
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(60.dp)
                                            .testTag("login_mobile_input")
                                    )
                                }

                                if (mobileError != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = mobileError.orEmpty(),
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = EmPalette.AlertRed,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.AlertTint, RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Button(
                                    onClick = {
                                        if (mobileInput.length !in selectedCountry.minDigits..selectedCountry.maxDigits) {
                                            mobileError = "${selectedCountry.name}: ${selectedCountry.maxDigits} digits"
                                        } else {
                                            mobileError = null
                                            for (i in 0..3) otpDigits[i] = ""
                                            otpError = null
                                            otpLockSeconds = userStore.otpLockRemainingSeconds()
                                            isResettingMpin = false
                                            resendSeconds = 30
                                            step = SahayamLoginStep.OTP
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("login_send_otp_button")
                                ) {
                                    Text(
                                        text = s.loginSendOtp,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = EmPalette.White
                                    )
                                }

                                if (rememberedHasMpin && rememberedUser != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    androidx.compose.material3.OutlinedButton(
                                        onClick = {
                                            for (i in 0..3) mpinDigits[i] = ""
                                            mpinError = null
                                            mpinLockSeconds = userStore.mpinLockRemainingSeconds()
                                            step = SahayamLoginStep.MPIN_LOGIN
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("login_switch_to_mpin_button")
                                    ) {
                                        Text(
                                            text = s.mpinUseMpinButton,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmPalette.MintBg,
                                    border = BorderStroke(1.dp, EmPalette.Border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = EmPalette.Primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = s.loginOfflineTrust,
                                            fontFamily = NotoTeluguFont,
                                            fontSize = 13.5.sp,
                                            color = EmPalette.Muted,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }

                            SahayamLoginStep.OTP -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            for (i in 0..3) otpDigits[i] = ""
                                            otpError = null
                                            if (isResettingMpin && rememberedHasMpin) {
                                                isResettingMpin = false
                                                step = SahayamLoginStep.MPIN_LOGIN
                                            } else {
                                                isResettingMpin = false
                                                step = SahayamLoginStep.MOBILE
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back",
                                            tint = EmPalette.Ink
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = if (isResettingMpin) s.mpinResetOtpTitle else s.loginEnterOtp,
                                            fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = maskedPhone,
                                            fontFamily = JakartaFont,
                                            fontSize = 13.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmPalette.Mint,
                                    border = BorderStroke(1.dp, EmPalette.Border)
                                ) {
                                    Text(
                                        text = s.loginDemoOtpHint,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Row(
                                    modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    for (i in 0..3) {
                                        val filled = otpDigits[i].isNotEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (filled) EmPalette.Mint else EmPalette.MintBg,
                                            border = BorderStroke(
                                                width = 2.dp,
                                                color = if (filled) EmPalette.Primary else EmPalette.Border
                                            ),
                                            modifier = Modifier.size(62.dp)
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
                                                    cursorBrush = SolidColor(EmPalette.Primary),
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
                                    Spacer(modifier = Modifier.height(14.dp))
                                    val alertText = if (otpLockSeconds > 0) {
                                        "${s.mpinOtpLockedMsg} ${otpLockSeconds}s"
                                    } else otpError.orEmpty()
                                    Text(
                                        text = alertText,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = EmPalette.AlertRed,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.AlertTint, RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                if (resendSeconds > 0) {
                                    Text(
                                        text = "${s.loginResendIn} 00:${resendSeconds.toString().padStart(2, '0')}",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 15.sp,
                                        color = EmPalette.Muted
                                    )
                                } else {
                                    TextButton(
                                        onClick = {
                                            for (i in 0..3) otpDigits[i] = ""
                                            resendSeconds = 30
                                            otpError = null
                                            runCatching { otpFocus[0].requestFocus() }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = s.loginResendOtp,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = EmPalette.Primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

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
                                                    val resetTarget = pendingProfile ?: existing
                                                    if (resetTarget != null) {
                                                        pendingProfile = resetTarget
                                                        newMpinInput = ""
                                                        confirmMpinInput = ""
                                                        setMpinError = null
                                                        step = SahayamLoginStep.SET_MPIN
                                                    } else {
                                                        isResettingMpin = false
                                                        step = SahayamLoginStep.PROFILE
                                                    }
                                                } else if (existing != null) {
                                                    val refreshed = existing.copy(loginTime = System.currentTimeMillis())
                                                    userStore.saveUser(refreshed)
                                                    if (userStore.hasMpin(refreshed.fullNumber)) {
                                                        onLoginSuccess(refreshed)
                                                    } else {
                                                        pendingProfile = refreshed
                                                        newMpinInput = ""
                                                        confirmMpinInput = ""
                                                        setMpinError = null
                                                        step = SahayamLoginStep.SET_MPIN
                                                    }
                                                } else {
                                                    step = SahayamLoginStep.PROFILE
                                                }
                                            }
                                        }
                                    },
                                    enabled = otpLockSeconds == 0,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmPalette.Orange,
                                        contentColor = EmPalette.White,
                                        disabledContainerColor = EmPalette.Mint,
                                        disabledContentColor = EmPalette.Deep
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("login_verify_button")
                                ) {
                                    Text(
                                        text = if (isResettingMpin) s.mpinResetOtpVerifyBtn else s.loginVerifyLogin,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }
                            }

                            SahayamLoginStep.PROFILE -> {
                                Text(
                                    text = s.loginSetupTitle,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                ProfileAvatar(
                                    photoPath = profilePhotoPath,
                                    size = 80.dp,
                                    borderColor = EmPalette.Primary,
                                    borderWidth = 2.5.dp,
                                    showCameraBadge = true,
                                    contentDescription = "Profile photo",
                                    onClick = openPhotoPicker,
                                    modifier = Modifier.testTag("login_profile_photo_button")
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = s.loginAddPhoto,
                                    fontFamily = NotoTeluguFont,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Muted
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it.take(40); profileError = null },
                                    label = { Text(s.loginFullName, fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    textStyle = TextStyle(fontFamily = NotoTeluguFont, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = EmPalette.Ink),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmPalette.Primary,
                                        unfocusedBorderColor = EmPalette.Border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .testTag("login_name_input")
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = ageInput,
                                    onValueChange = { ageInput = it.filter { c -> c.isDigit() }.take(3); profileError = null },
                                    label = { Text(s.loginAge, fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = TextStyle(fontFamily = JakartaFont, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = EmPalette.Ink),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmPalette.Primary,
                                        unfocusedBorderColor = EmPalette.Border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .testTag("login_age_input")
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = s.loginRoleTitle,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = EmPalette.Ink,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Patient" to s.loginRolePatient,
                                        "Family" to s.loginRoleFamily,
                                        "ASHA" to s.loginRoleAsha
                                    ).forEach { (key, label) ->
                                        val active = selectedRole == key
                                        Surface(
                                            onClick = { selectedRole = key },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                                            border = BorderStroke(1.5.dp, if (active) EmPalette.Primary else EmPalette.Border),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 50.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                                                Text(
                                                    text = label,
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = if (active) EmPalette.White else EmPalette.Ink
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = s.loginLangTitle,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = EmPalette.Ink,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple("English", "English", AppLanguage.EN),
                                        Triple("Telugu", "తెలుగు", AppLanguage.TE),
                                        Triple("Hindi", "हिन्दी", AppLanguage.HI)
                                    ).forEach { (key, label, appLang) ->
                                        val active = selectedLanguage == key
                                        Surface(
                                            onClick = {
                                                selectedLanguage = key
                                                onSelectLanguage(appLang)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                                            border = BorderStroke(1.5.dp, if (active) EmPalette.Primary else EmPalette.Border),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (active) {
                                                    Icon(Icons.Rounded.CheckCircle, null, tint = EmPalette.White, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text(
                                                    text = label,
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.5.sp,
                                                    color = if (active) EmPalette.White else EmPalette.Ink
                                                )
                                            }
                                        }
                                    }
                                }

                                if (profileError != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = profileError.orEmpty(),
                                        fontFamily = NotoTeluguFont,
                                        color = EmPalette.AlertRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.AlertTint, RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Button(
                                    onClick = {
                                        val clean = nameInput.trim()
                                        val ageVal = ageInput.toIntOrNull()
                                        when {
                                            clean.isBlank() -> profileError = s.loginFullName
                                            ageVal == null || ageVal !in 1..120 -> profileError = "${s.loginAge} (1-120)"
                                            else -> {
                                                val profile = SahayamUserProfile(
                                                    name = clean,
                                                    age = ageInput,
                                                    role = selectedRole,
                                                    language = selectedLanguage,
                                                    healthIssue = "Sugar + BP",
                                                    countryCode = selectedCountry.code,
                                                    countryName = selectedCountry.name,
                                                    mobile = mobileInput,
                                                    fullNumber = fullNumber,
                                                    loginTime = System.currentTimeMillis()
                                                )
                                                userStore.saveUser(profile)
                                                pendingProfile = profile
                                                newMpinInput = ""
                                                confirmMpinInput = ""
                                                setMpinError = null
                                                step = SahayamLoginStep.SET_MPIN
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("login_save_continue_button")
                                ) {
                                    Text(
                                        text = s.loginSaveGoHome,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = EmPalette.White
                                    )
                                }
                            }

                            SahayamLoginStep.SET_MPIN -> {
                                val target = pendingProfile
                                Text(
                                    text = if (isResettingMpin) s.mpinResetTitle else s.mpinSetupTitle,
                                    fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isResettingMpin) s.mpinResetSub else s.mpinSetupSub,
                                    fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                    fontSize = 14.sp,
                                    color = EmPalette.Muted,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(18.dp))

                                OutlinedTextField(
                                    value = newMpinInput,
                                    onValueChange = {
                                        newMpinInput = it.filter { c -> c.isDigit() }.take(4)
                                        setMpinError = null
                                    },
                                    label = { Text(s.mpinNewLabel, fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    textStyle = TextStyle(
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        letterSpacing = 6.sp,
                                        color = EmPalette.Deep
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmPalette.Deep,
                                        unfocusedBorderColor = EmPalette.Border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .testTag("login_set_mpin_input")
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = confirmMpinInput,
                                    onValueChange = {
                                        confirmMpinInput = it.filter { c -> c.isDigit() }.take(4)
                                        setMpinError = null
                                    },
                                    label = { Text(s.mpinConfirmLabel, fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    textStyle = TextStyle(
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        letterSpacing = 6.sp,
                                        color = EmPalette.Deep
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmPalette.Deep,
                                        unfocusedBorderColor = EmPalette.Border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .testTag("login_confirm_mpin_input")
                                )

                                if (setMpinError != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = setMpinError.orEmpty(),
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        color = EmPalette.AlertRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(EmPalette.AlertTint, RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))
                                Button(
                                    onClick = {
                                        when {
                                            newMpinInput.length != 4 -> setMpinError = s.mpinErrFourDigits
                                            newMpinInput != confirmMpinInput -> setMpinError = s.mpinErrMismatch
                                            target != null -> {
                                                userStore.setMpin(target.fullNumber, newMpinInput)
                                                val refreshed = target.copy(loginTime = System.currentTimeMillis())
                                                userStore.saveUser(refreshed)
                                                val toastText = if (isResettingMpin) s.mpinResetSuccessToast else s.mpinSavedToast
                                                isResettingMpin = false
                                                android.widget.Toast.makeText(context, toastText, android.widget.Toast.LENGTH_SHORT).show()
                                                onLoginSuccess(refreshed)
                                            }
                                            else -> {
                                                isResettingMpin = false
                                                step = SahayamLoginStep.MOBILE
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("login_save_mpin_button")
                                ) {
                                    Text(
                                        text = if (isResettingMpin) s.mpinResetSaveButton else s.mpinSaveButton,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.5.sp,
                                        color = EmPalette.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(
                                    onClick = {
                                        if (isResettingMpin) {
                                            isResettingMpin = false
                                            newMpinInput = ""
                                            confirmMpinInput = ""
                                            setMpinError = null
                                            step = if (rememberedHasMpin) SahayamLoginStep.MPIN_LOGIN else SahayamLoginStep.MOBILE
                                        } else if (target != null) {
                                            onLoginSuccess(target)
                                        } else {
                                            step = SahayamLoginStep.MOBILE
                                        }
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("login_skip_mpin_button")
                                ) {
                                    Text(
                                        text = if (isResettingMpin) s.mpinBackButton else s.mpinSkipButton,
                                        fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
