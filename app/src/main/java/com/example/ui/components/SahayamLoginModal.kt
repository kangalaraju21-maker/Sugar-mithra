package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.firebase.PhoneAuthEvent
import com.example.firebase.buildValidatedE164
import com.example.firebase.mapPhoneAuthError
import com.example.firebase.savePhoneUserToFirestore
import com.example.firebase.startPhoneVerification
import com.example.firebase.verifyPhoneOtpAndSignIn
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Strictly enforced single color palette for SahayamLoginModal
private val ModalPrimary = Color(0xFF0B3D2E)     // VelaCare Dark Green
private val ModalLightGreen = Color(0xFFCCFBF1)  // Light Green Background
private val ModalWhite = Color(0xFFFFFFFF)       // White
private val ModalInk = Color(0xFF0F172A)         // Dark Slate Text
private val ModalMuted = Color(0xFF475569)       // Neutral Slate Subtitle
private val ModalBorder = Color(0xFFE2E8F0)      // Border Grey

private data class ModalCountry(
    val flag: String,
    val name: String,
    val code: String,
    val minDigits: Int,
    val maxDigits: Int
)

private val MODAL_COUNTRIES = listOf(
    ModalCountry("🇮🇳", "India", "+91", 10, 10),
    ModalCountry("🇦🇪", "UAE", "+971", 9, 9),
    ModalCountry("🇸🇦", "Saudi Arabia", "+966", 9, 9),
    ModalCountry("🇶🇦", "Qatar", "+974", 8, 8),
    ModalCountry("🇰🇼", "Kuwait", "+965", 8, 8),
    ModalCountry("🇴🇲", "Oman", "+968", 8, 8),
    ModalCountry("🇺🇸", "USA", "+1", 10, 10),
    ModalCountry("🇬🇧", "UK", "+44", 10, 10),
    ModalCountry("🇨🇦", "Canada", "+1", 10, 10),
    ModalCountry("🇦🇺", "Australia", "+61", 9, 9),
    ModalCountry("🇸🇬", "Singapore", "+65", 8, 8),
    ModalCountry("🇲🇾", "Malaysia", "+60", 9, 10)
)

private val ROLE_OPTIONS = listOf(
    "Patient" to "రోగి / Patient",
    "Family Member" to "కుటుంబ సభ్యుడు / Family",
    "ASHA Worker" to "ASHA Worker"
)

private val LANGUAGE_OPTIONS = listOf(
    "English", "Telugu", "Hindi", "Tamil", "Kannada", "Urdu", "Arabic", "Spanish"
)

private val HEALTH_ISSUE_OPTIONS = listOf("Sugar", "BP", "Sugar + BP", "None")

private enum class LoginModalStep { MOBILE, OTP, PROFILE }

/**
 * Centered Mobile OTP Login Modal backed by real Firebase Phone Auth.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SahayamLoginModal(
    onDismiss: () -> Unit,
    onLoginSuccess: (SahayamUserProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userStore = remember(context) { SahayamUserStore(context) }
    val speakTelugu = rememberLocalizedSpeaker(AppLanguage.TE)

    var step by remember { mutableStateOf(LoginModalStep.MOBILE) }
    var selectedCountry by remember { mutableStateOf(MODAL_COUNTRIES.first()) }
    var countryDropdownOpen by remember { mutableStateOf(false) }
    var countrySearch by remember { mutableStateOf("") }
    var mobileInput by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }

    // Step 2: 6-box real Firebase Phone Auth OTP state
    val otpDigits = remember { mutableStateListOf("", "", "", "", "", "") }
    val otpFocus = remember { List(6) { FocusRequester() } }
    var verificationId by remember { mutableStateOf("") }
    var forceResendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var verifiedUid by remember { mutableStateOf("") }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var otpError by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    val shakeOffset = remember { Animatable(0f) }

    // Step 3: Profile state
    var fullName by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Patient") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedHealthIssue by remember { mutableStateOf("None") }
    var profileError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(step, resendSeconds) {
        if (step == LoginModalStep.OTP && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    LaunchedEffect(step) {
        if (step == LoginModalStep.OTP) {
            delay(120L)
            runCatching { otpFocus[0].requestFocus() }
        }
    }

    val fullNumber = "${selectedCountry.code}$mobileInput"
    val maskedNumber = if (mobileInput.length >= 4) {
        "${selectedCountry.code} ${"X".repeat(mobileInput.length - 4)}${mobileInput.takeLast(4)}"
    } else {
        "${selectedCountry.code} $mobileInput"
    }

    val triggerShake: () -> Unit = {
        scope.launch {
            shakeOffset.snapTo(0f)
            val offsets = listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 45))
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ModalInk.copy(alpha = 0.58f))
                .clickable(onClick = onDismiss)
                .testTag("sahayam_login_modal_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ModalWhite,
                border = BorderStroke(1.dp, ModalBorder),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 400.dp)
                    .clickable(enabled = false) {}
                    .testTag("sahayam_login_modal")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Clean solid single-color top accent strip (no gradient)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(ModalPrimary)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top action bar: optional Back arrow + 3-step progress pills + Close X
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (step == LoginModalStep.OTP) {
                                IconButton(
                                    onClick = {
                                        otpError = null
                                        step = LoginModalStep.MOBILE
                                    },
                                    modifier = Modifier.testTag("login_modal_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = ModalInk,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.size(48.dp))
                            }

                            // Slim 3-step indicator
                            val currentIdx = when (step) {
                                LoginModalStep.MOBILE -> 0
                                LoginModalStep.OTP -> 1
                                LoginModalStep.PROFILE -> 2
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (s in 0..2) {
                                    Box(
                                        modifier = Modifier
                                            .width(if (s == currentIdx) 24.dp else 8.dp)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(if (s <= currentIdx) ModalPrimary else ModalBorder)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("login_modal_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = ModalInk,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                    when (step) {
                        LoginModalStep.MOBILE -> {
                            // Top center green circle logo with white heart + plus icon
                            SahayamHeartPlusLogo(size = 64.dp)

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "సహాయం కి స్వాగతం",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = ModalInk,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Welcome to Sahayam",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = ModalMuted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "మీ మొబైల్ నంబర్ ఇవ్వండి",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = ModalInk
                                )
                                Surface(
                                    onClick = {
                                        speakTelugu(
                                            "మీ మొబైల్ నంబర్ ఎంటర్ చేయండి",
                                            "Please enter your mobile number",
                                            1
                                        )
                                    },
                                    shape = CircleShape,
                                    color = ModalLightGreen,
                                    border = BorderStroke(1.dp, ModalBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("login_modal_speak_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "వినండి / Speak prompt",
                                            tint = ModalPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "వినండి",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = ModalPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Country code selector + Mobile number input row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box {
                                    Surface(
                                        onClick = { countryDropdownOpen = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = ModalLightGreen,
                                        border = BorderStroke(1.dp, ModalBorder),
                                        modifier = Modifier
                                            .height(56.dp)
                                            .testTag("login_modal_country_selector")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(text = selectedCountry.flag, fontSize = 20.sp)
                                            Text(
                                                text = selectedCountry.code,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = ModalInk
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = "Select country",
                                                tint = ModalInk,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = countryDropdownOpen,
                                        onDismissRequest = {
                                            countryDropdownOpen = false
                                            countrySearch = ""
                                        },
                                        modifier = Modifier
                                            .width(260.dp)
                                            .background(ModalWhite)
                                    ) {
                                        OutlinedTextField(
                                            value = countrySearch,
                                            onValueChange = { countrySearch = it },
                                            placeholder = { Text("Search country / code", fontSize = 13.sp) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Search,
                                                    contentDescription = null,
                                                    tint = ModalPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = ModalPrimary,
                                                unfocusedBorderColor = ModalBorder
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                        HorizontalDivider(color = ModalBorder)
                                        val filtered = remember(countrySearch) {
                                            val q = countrySearch.trim().lowercase()
                                            if (q.isEmpty()) MODAL_COUNTRIES
                                            else MODAL_COUNTRIES.filter {
                                                it.name.lowercase().contains(q) || it.code.contains(q)
                                            }
                                        }
                                        filtered.forEach { country ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "${country.flag}  ${country.name}  ${country.code}",
                                                        fontFamily = JakartaFont,
                                                        fontWeight = if (country == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 15.sp,
                                                        color = if (country == selectedCountry) ModalPrimary else ModalInk
                                                    )
                                                },
                                                onClick = {
                                                    selectedCountry = country
                                                    mobileInput = mobileInput.take(country.maxDigits)
                                                    mobileError = null
                                                    countryDropdownOpen = false
                                                    countrySearch = ""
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
                                            text = if (selectedCountry.minDigits == selectedCountry.maxDigits) {
                                                "${selectedCountry.minDigits} అంకెలు"
                                            } else {
                                                "${selectedCountry.minDigits}-${selectedCountry.maxDigits} అంకెలు"
                                            },
                                            fontSize = 16.sp,
                                            color = ModalMuted
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = TextStyle(
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = ModalInk
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ModalPrimary,
                                        unfocusedBorderColor = ModalBorder,
                                        cursorColor = ModalPrimary,
                                        focusedContainerColor = ModalWhite,
                                        unfocusedContainerColor = ModalWhite
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .testTag("login_modal_mobile_input")
                                )
                            }

                            if (!mobileError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = mobileError.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = ModalInk,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ModalLightGreen, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    val validE164 = buildValidatedE164(selectedCountry.code, mobileInput)
                                    if (validE164 == null) {
                                        mobileError = "Please enter a valid mobile number / సరైన మొబైల్ నంబర్ ఇవ్వండి."
                                    } else {
                                        mobileError = null
                                        isSendingOtp = true
                                        startPhoneVerification(context, validE164) { event ->
                                            when (event) {
                                                is PhoneAuthEvent.CodeSent -> {
                                                    isSendingOtp = false
                                                    verificationId = event.verificationId
                                                    forceResendToken = event.resendToken
                                                    for (idx in 0..5) otpDigits[idx] = ""
                                                    otpError = null
                                                    resendSeconds = 30
                                                    step = LoginModalStep.OTP
                                                }
                                                is PhoneAuthEvent.Verified -> {
                                                    isSendingOtp = false
                                                    verifiedUid = event.uid
                                                    scope.launch {
                                                        val existing = userStore.findExistingUserByPhone(validE164)
                                                        savePhoneUserToFirestore(context, event.uid, validE164, existing?.name)
                                                        if (existing != null) {
                                                            val updated = existing.copy(uid = event.uid, loginTime = System.currentTimeMillis())
                                                            userStore.saveUser(updated)
                                                            onLoginSuccess(updated)
                                                        } else {
                                                            step = LoginModalStep.PROFILE
                                                        }
                                                    }
                                                }
                                                is PhoneAuthEvent.Error -> {
                                                    isSendingOtp = false
                                                    verificationId = ""
                                                    forceResendToken = null
                                                    mobileError = event.messageEn
                                                }
                                            }
                                        }
                                    }
                                },
                                enabled = !isSendingOtp,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ModalPrimary,
                                    contentColor = ModalWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("login_modal_send_otp_button")
                            ) {
                                if (isSendingOtp) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ModalWhite)
                                } else {
                                    Text(
                                        text = "OTP పంపించండి / Send OTP",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }
                            }
                        }

                        LoginModalStep.OTP -> {
                            Text(
                                text = "OTP ఇవ్వండి",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = ModalInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "OTP sent to $maskedNumber",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = ModalMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enter 6-digit SMS OTP / 6 అంకెల SMS OTP నమోదు చేయండి",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = ModalMuted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // 6 responsive OTP boxes with shake animation, auto-advance, backspace & paste
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                    .testTag("login_modal_otp_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0..5) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (otpDigits[i].isNotEmpty()) ModalLightGreen else ModalWhite,
                                        border = BorderStroke(
                                            width = 2.dp,
                                            color = if (otpDigits[i].isNotEmpty()) ModalPrimary else ModalBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp, max = 58.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            BasicTextField(
                                                value = otpDigits[i],
                                                onValueChange = { raw ->
                                                    val digits = raw.filter { it.isDigit() }
                                                    otpError = null
                                                    when {
                                                        digits.length > 1 -> {
                                                            val pasted = digits.take(6)
                                                            for (idx in 0..5) {
                                                                otpDigits[idx] = pasted.getOrNull(idx)?.toString().orEmpty()
                                                            }
                                                            val focusIdx = pasted.length.coerceAtMost(5)
                                                            runCatching { otpFocus[focusIdx].requestFocus() }
                                                        }
                                                        digits.isEmpty() -> otpDigits[i] = ""
                                                        else -> {
                                                            otpDigits[i] = digits.last().toString()
                                                            if (i < 5) runCatching { otpFocus[i + 1].requestFocus() }
                                                        }
                                                    }
                                                },
                                                singleLine = true,
                                                cursorBrush = SolidColor(ModalPrimary),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                textStyle = TextStyle(
                                                    fontFamily = JakartaFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 21.sp,
                                                    color = ModalInk,
                                                    textAlign = TextAlign.Center
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(otpFocus[i])
                                                    .onPreviewKeyEvent { keyEvent ->
                                                        if (keyEvent.type == KeyEventType.KeyDown &&
                                                            keyEvent.key == Key.Backspace &&
                                                            otpDigits[i].isEmpty() &&
                                                            i > 0
                                                        ) {
                                                            otpDigits[i - 1] = ""
                                                            runCatching { otpFocus[i - 1].requestFocus() }
                                                            true
                                                        } else false
                                                    }
                                                    .testTag("login_modal_otp_box_$i")
                                            )
                                        }
                                    }
                                }
                            }

                            if (!otpError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = otpError.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = ModalInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ModalLightGreen, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (resendSeconds > 0) {
                                val secText = resendSeconds.toString().padStart(2, '0')
                                Text(
                                    text = "మళ్ళీ OTP పంపించండి 00:$secText",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = ModalMuted
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        val validE164 = buildValidatedE164(selectedCountry.code, mobileInput) ?: return@TextButton
                                        isSendingOtp = true
                                        otpError = null
                                        startPhoneVerification(context, validE164, forceResendToken) { event ->
                                            isSendingOtp = false
                                            when (event) {
                                                is PhoneAuthEvent.CodeSent -> {
                                                    verificationId = event.verificationId
                                                    forceResendToken = event.resendToken
                                                    for (idx in 0..5) otpDigits[idx] = ""
                                                    resendSeconds = 30
                                                    runCatching { otpFocus[0].requestFocus() }
                                                }
                                                is PhoneAuthEvent.Verified -> {
                                                    verifiedUid = event.uid
                                                    scope.launch {
                                                        val existing = userStore.findExistingUserByPhone(validE164)
                                                        savePhoneUserToFirestore(context, event.uid, validE164, existing?.name)
                                                        if (existing != null) {
                                                            val updated = existing.copy(uid = event.uid, loginTime = System.currentTimeMillis())
                                                            userStore.saveUser(updated)
                                                            onLoginSuccess(updated)
                                                        } else {
                                                            step = LoginModalStep.PROFILE
                                                        }
                                                    }
                                                }
                                                is PhoneAuthEvent.Error -> {
                                                    verificationId = ""
                                                    forceResendToken = null
                                                    otpError = event.messageEn
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isSendingOtp && !isVerifyingOtp,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("login_modal_resend_otp")
                                ) {
                                    Text(
                                        text = "మళ్ళీ OTP పంపించండి / Resend OTP",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = ModalPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val entered = otpDigits.joinToString("")
                                    if (entered.length != 6) {
                                        otpError = "6 అంకెల OTP నమోదు చేయండి / Enter 6-digit OTP"
                                        triggerShake()
                                    } else {
                                        isVerifyingOtp = true
                                        otpError = null
                                        scope.launch {
                                            val res = verifyPhoneOtpAndSignIn(verificationId, entered)
                                            res.onSuccess { uid ->
                                                verifiedUid = uid
                                                val existing = userStore.findExistingUserByPhone(fullNumber)
                                                savePhoneUserToFirestore(context, uid, fullNumber, existing?.name)
                                                isVerifyingOtp = false
                                                if (existing != null) {
                                                    val updated = existing.copy(uid = uid, loginTime = System.currentTimeMillis())
                                                    userStore.saveUser(updated)
                                                    onLoginSuccess(updated)
                                                } else {
                                                    step = LoginModalStep.PROFILE
                                                }
                                            }.onFailure { err ->
                                                isVerifyingOtp = false
                                                otpError = mapPhoneAuthError(err).messageEn
                                                triggerShake()
                                            }
                                        }
                                    }
                                },
                                enabled = !isVerifyingOtp,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ModalPrimary,
                                    contentColor = ModalWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("login_modal_verify_button")
                            ) {
                                if (isVerifyingOtp) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ModalWhite)
                                } else {
                                    Text(
                                        text = "Verify & Login / లాగిన్ అవ్వండి",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }
                            }
                        }

                        LoginModalStep.PROFILE -> {
                            Text(
                                text = "మీ వివరాలు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = ModalInk
                            )
                            Text(
                                text = "Your Profile Details",
                                fontFamily = JakartaFont,
                                fontSize = 14.sp,
                                color = ModalMuted
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = {
                                    fullName = it.take(40)
                                    profileError = null
                                },
                                label = {
                                    Text(
                                        text = "పూర్తి పేరు / Full Name",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                textStyle = TextStyle(
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = ModalInk
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ModalPrimary,
                                    unfocusedBorderColor = ModalBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("login_modal_name_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { raw ->
                                    ageText = raw.filter { it.isDigit() }.take(3)
                                    profileError = null
                                },
                                label = {
                                    Text(
                                        text = "వయసు / Age",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ModalInk
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ModalPrimary,
                                    unfocusedBorderColor = ModalBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("login_modal_age_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "మీరు ఎవరు? / Who are you?",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = ModalInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ROLE_OPTIONS.forEach { (key, label) ->
                                    val active = selectedRole == key
                                    Surface(
                                        onClick = { selectedRole = key },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) ModalLightGreen else ModalWhite,
                                        border = BorderStroke(
                                            width = if (active) 2.dp else 1.dp,
                                            color = if (active) ModalPrimary else ModalBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("login_modal_role_${key.lowercase().replace(" ", "_")}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 16.sp,
                                                color = if (active) ModalPrimary else ModalInk
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "భాష / Language",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = ModalInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LANGUAGE_OPTIONS.forEach { lang ->
                                    val active = selectedLanguage == lang
                                    ModalSelectableChip(
                                        text = lang,
                                        selected = active,
                                        onClick = { selectedLanguage = lang }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "ఆరోగ్య సమస్య / Health Issue",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = ModalInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HEALTH_ISSUE_OPTIONS.forEach { issue ->
                                    val active = selectedHealthIssue == issue
                                    ModalSelectableChip(
                                        text = issue,
                                        selected = active,
                                        onClick = { selectedHealthIssue = issue }
                                    )
                                }
                            }

                            if (!profileError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = profileError.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = ModalInk,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ModalLightGreen, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    val cleanName = fullName.trim()
                                    val ageInt = ageText.toIntOrNull()
                                    when {
                                        cleanName.isBlank() ->
                                            profileError = "దయచేసి పూర్తి పేరు ఇవ్వండి / Enter your full name"
                                        ageInt == null || ageInt !in 1..120 ->
                                            profileError = "సరైన వయసు ఇవ్వండి (1-120) / Enter valid age"
                                        else -> {
                                            val profile = SahayamUserProfile(
                                                uid = verifiedUid,
                                                name = cleanName,
                                                age = ageText,
                                                role = selectedRole,
                                                language = selectedLanguage,
                                                healthIssue = selectedHealthIssue,
                                                countryCode = selectedCountry.code,
                                                countryName = selectedCountry.name,
                                                mobile = mobileInput,
                                                fullNumber = fullNumber,
                                                loginTime = System.currentTimeMillis()
                                            )
                                            userStore.saveUser(profile)
                                            if (verifiedUid.isNotBlank()) {
                                                scope.launch {
                                                    savePhoneUserToFirestore(context, verifiedUid, fullNumber, cleanName)
                                                }
                                            }
                                            onLoginSuccess(profile)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ModalPrimary,
                                    contentColor = ModalWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("login_modal_continue_button")
                            ) {
                                Text(
                                    text = "Continue / ముందుకు వెళ్ళండి",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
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

@Composable
private fun ModalSelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ModalPrimary else ModalWhite,
        border = BorderStroke(1.5.dp, if (selected) ModalPrimary else ModalBorder),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = if (selected) ModalWhite else ModalInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Green circle logo with crisp white heart + plus icon (single color system, no gradient). */
@Composable
private fun SahayamHeartPlusLogo(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(ModalPrimary),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            val heartPath = Path().apply {
                moveTo(w * 0.50f, h * 0.88f)
                cubicTo(w * 0.14f, h * 0.64f, w * 0.04f, h * 0.40f, w * 0.18f, h * 0.22f)
                cubicTo(w * 0.30f, h * 0.08f, w * 0.46f, h * 0.14f, w * 0.50f, h * 0.28f)
                cubicTo(w * 0.54f, h * 0.14f, w * 0.70f, h * 0.08f, w * 0.82f, h * 0.22f)
                cubicTo(w * 0.96f, h * 0.40f, w * 0.86f, h * 0.64f, w * 0.50f, h * 0.88f)
                close()
            }
            drawPath(path = heartPath, color = Color.White)

            // Crisp emerald medical plus centered inside the white heart
            val strokeW = w * 0.12f
            val cx = w * 0.50f
            val cy = h * 0.48f
            val arm = w * 0.17f
            drawLine(
                color = ModalPrimary,
                start = Offset(cx, cy - arm),
                end = Offset(cx, cy + arm),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = ModalPrimary,
                start = Offset(cx - arm, cy),
                end = Offset(cx + arm, cy),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}
