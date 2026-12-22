package com.example.ui.sahayam

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val LOGIN_DEMO_OTP = "1234"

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

private enum class SahayamLoginStep { MOBILE, OTP, PROFILE }

/**
 * Screen 1 — Corporate Premium Sahayam Login Gate (Offline-first).
 * Strict Emerald Green palette (#0B4F4A, #0F766E, #E6F4F1, #FFFFFF).
 */
@Composable
fun SahayamLoginScreen(
    profilePhotoPath: String? = null,
    onUpdateProfilePhoto: (String) -> Unit = {},
    onLoginSuccess: (SahayamUserProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userStore = remember(context) { SahayamUserStore(context) }
    val speakTe = rememberLocalizedSpeaker(AppLanguage.TE)
    val openPhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdateProfilePhoto)

    var step by remember { mutableStateOf(SahayamLoginStep.MOBILE) }
    var selectedCountry by remember { mutableStateOf(LOGIN_COUNTRIES.first()) }
    var countryMenuOpen by remember { mutableStateOf(false) }
    var mobileInput by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }

    // Step 2: 4-box OTP
    val otpDigits = remember { mutableStateListOf("", "", "", "") }
    val otpFocus = remember { List(4) { FocusRequester() } }
    var otpError by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    val shake = remember { Animatable(0f) }

    // Step 3: First-time profile
    var nameInput by remember { mutableStateOf("") }
    var ageInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Patient") }
    var selectedLanguage by remember { mutableStateOf("Telugu") }
    var profileError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(step, resendSeconds) {
        if (step == SahayamLoginStep.OTP && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    LaunchedEffect(step) {
        if (step == SahayamLoginStep.OTP) {
            delay(150L)
            runCatching { otpFocus[0].requestFocus() }
        }
    }

    val fullNumber = "${selectedCountry.code}$mobileInput"
    val maskedPhone = if (mobileInput.length >= 4) {
        "${selectedCountry.code} ${"X".repeat(mobileInput.length - 4)}${mobileInput.takeLast(4)}"
    } else fullNumber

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
            SahayamEmLogo(size = 70.dp, inverted = true)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "సహాయం కి స్వాగతం",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = EmPalette.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sahayam ki Swagatam • Sugar & BP Care",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = EmPalette.Mint,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            // 3-step pill bar
            val stepIdx = when (step) {
                SahayamLoginStep.MOBILE -> 0
                SahayamLoginStep.OTP -> 1
                SahayamLoginStep.PROFILE -> 2
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0..2) {
                    Box(
                        modifier = Modifier
                            .width(if (i == stepIdx) 32.dp else 10.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (i <= stepIdx) EmPalette.Mint else EmPalette.White.copy(alpha = 0.25f))
                    )
                }
            }
        }

        // Crisp White Elevated Sheet Card
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = EmPalette.White,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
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
                            SahayamLoginStep.MOBILE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BilingualLabel(
                                        te = "మీ మొబైల్ నంబర్ ఇవ్వండి",
                                        en = "Enter your mobile number",
                                        teSize = 21.sp,
                                        enSize = 13.5.sp
                                    )
                                    Surface(
                                        onClick = {
                                            speakTe(
                                                "దయచేసి మీ మొబైల్ నంబర్ ఎంటర్ చేసి ఓటీపీ పంపండి బటన్ నొక్కండి.",
                                                "Please enter your mobile number and tap Send OTP.",
                                                1
                                            )
                                        },
                                        shape = CircleShape,
                                        color = EmPalette.Mint,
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
                                            mobileError = "${selectedCountry.name} కు ${selectedCountry.maxDigits} అంకెల నంబర్ ఇవ్వండి / Enter ${selectedCountry.maxDigits} digits"
                                        } else {
                                            mobileError = null
                                            for (i in 0..3) otpDigits[i] = ""
                                            otpError = null
                                            resendSeconds = 30
                                            step = SahayamLoginStep.OTP
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .testTag("login_send_otp_button")
                                ) {
                                    BilingualLabel(
                                        te = "OTP పంపించండి",
                                        en = "Send OTP",
                                        teSize = 19.sp,
                                        enSize = 12.sp,
                                        teColor = EmPalette.White,
                                        enColor = EmPalette.Mint,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    )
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
                                            text = "మీ డేటా 100% ఈ ఫోన్‌లోనే సురక్షితంగా సేవ్ అవుతుంది.\nSaved offline safely on your phone.",
                                            fontFamily = NotoTeluguFont,
                                            fontSize = 13.sp,
                                            color = EmPalette.Muted,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }

                            SahayamLoginStep.OTP -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { step = SahayamLoginStep.MOBILE }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back",
                                            tint = EmPalette.Ink
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    BilingualLabel(
                                        te = "OTP నమోదు చేయండి",
                                        en = "Sent to $maskedPhone",
                                        teSize = 21.sp,
                                        enSize = 13.5.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmPalette.Mint,
                                    border = BorderStroke(1.dp, EmPalette.Border)
                                ) {
                                    Text(
                                        text = "Demo OTP: $LOGIN_DEMO_OTP (Offline Preview / SMS కాదు)",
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

                                if (otpError != null) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = otpError.orEmpty(),
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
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
                                        text = "మళ్ళీ OTP పంపండి 00:${resendSeconds.toString().padStart(2, '0')}",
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
                                            text = "మళ్ళీ OTP పంపండి / Resend OTP",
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
                                        if (otpDigits.joinToString("") != LOGIN_DEMO_OTP) {
                                            otpError = "OTP తప్పు, మళ్ళీ try చేయండి"
                                            triggerShake()
                                        } else {
                                            val existing = userStore.findExistingUserByPhone(fullNumber)
                                            if (existing != null) {
                                                val refreshed = existing.copy(loginTime = System.currentTimeMillis())
                                                userStore.saveUser(refreshed)
                                                onLoginSuccess(refreshed)
                                            } else {
                                                step = SahayamLoginStep.PROFILE
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .testTag("login_verify_button")
                                ) {
                                    BilingualLabel(
                                        te = "నిర్ధారించండి & లాగిన్",
                                        en = "Verify & Login",
                                        teSize = 19.sp,
                                        enSize = 12.sp,
                                        teColor = EmPalette.White,
                                        enColor = EmPalette.Mint,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    )
                                }
                            }

                            SahayamLoginStep.PROFILE -> {
                                BilingualLabel(
                                    te = "మీ వివరాలు ఇవ్వండి",
                                    en = "Quick one-time setup",
                                    teSize = 22.sp,
                                    enSize = 13.5.sp,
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
                                    text = "ఫోటో ఎంచుకోండి / Add Photo (Optional)",
                                    fontFamily = NotoTeluguFont,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Muted
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it.take(40); profileError = null },
                                    label = { Text("మీ పేరు / Full Name", fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold) },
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
                                    label = { Text("వయసు / Age", fontFamily = NotoTeluguFont, fontWeight = FontWeight.SemiBold) },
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
                                    text = "మీరు ఎవరు? / Role",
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
                                    listOf("Patient" to "రోగి", "Family" to "కుటుంబం", "ASHA" to "ASHA").forEach { (key, teLabel) ->
                                        val active = selectedRole == key
                                        Surface(
                                            onClick = { selectedRole = key },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                                            border = BorderStroke(1.5.dp, if (active) EmPalette.Primary else EmPalette.Border),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 54.dp)
                                        ) {
                                            BilingualLabel(
                                                te = teLabel,
                                                en = key,
                                                teSize = 14.5.sp,
                                                enSize = 11.sp,
                                                teColor = if (active) EmPalette.White else EmPalette.Ink,
                                                enColor = if (active) EmPalette.Mint else EmPalette.Muted,
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "భాష / Language",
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
                                    listOf("Telugu" to "తెలుగు", "English" to "English", "Hindi" to "हिन्दी").forEach { (key, label) ->
                                        val active = selectedLanguage == key
                                        Surface(
                                            onClick = { selectedLanguage = key },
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
                                            clean.isBlank() -> profileError = "మీ పేరు నమోదు చేయండి / Enter your name"
                                            ageVal == null || ageVal !in 1..120 -> profileError = "సరైన వయసు ఇవ్వండి (1-120)"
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
                                                onLoginSuccess(profile)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .testTag("login_save_continue_button")
                                ) {
                                    BilingualLabel(
                                        te = "సేవ్ చేసి హోమ్‌కి వెళ్లండి",
                                        en = "Save & Go Home",
                                        teSize = 18.sp,
                                        enSize = 12.sp,
                                        teColor = EmPalette.White,
                                        enColor = EmPalette.Mint,
                                        horizontalAlignment = Alignment.CenterHorizontally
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
