package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.firebase.PhoneAuthEvent
import com.example.firebase.buildValidatedE164
import com.example.firebase.signInWithGoogle
import com.example.firebase.startPhoneVerification
import com.example.firebase.verifyPhoneOtpAndSignIn
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SahayamBrandLogo
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MobileAuthScreen(
    language: AppLanguage,
    countryMode: CountryMode,
    userName: String,
    profilePhotoPath: String?,
    onSelectCountryMode: (CountryMode) -> Unit,
    onUpdateUserName: (String) -> Unit,
    onUpdateProfilePhoto: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onContinueOffline: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val openProfilePhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdateProfilePhoto)

    var isSignUpMode by remember { mutableStateOf(true) }
    var nameDraft by remember(userName) { mutableStateOf(userName) }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }

    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var sentToE164 by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(0) }

    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val otpSentStage = verificationId != null

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    val sendOtpAction: (Boolean) -> Unit = { isResend ->
        errorMessage = null
        statusMessage = null
        val trimmedName = nameDraft.trim()
        if (isSignUpMode && trimmedName.isBlank()) {
            errorMessage = "దయచేసి ముందు మీ పేరు నమోదు చేయండి / Please enter your name"
        } else {
            val e164 = buildValidatedE164(countryMode.dialCode, phoneInput)
            if (e164 == null) {
                errorMessage = "సరైన మొబైల్ నంబర్ నమోదు చేయండి (+${countryMode.dialCode})"
            } else {
                if (trimmedName.isNotBlank()) onUpdateUserName(trimmedName)
                isSendingOtp = true
                sentToE164 = e164
                startPhoneVerification(
                    context = context,
                    e164Phone = e164,
                    resendToken = if (isResend) resendToken else null
                ) { event ->
                    isSendingOtp = false
                    when (event) {
                        is PhoneAuthEvent.CodeSent -> {
                            verificationId = event.verificationId
                            resendToken = event.resendToken
                            resendSeconds = 60
                            otpInput = ""
                            statusMessage = "SMS OTP $e164 కు పంపబడింది / OTP sent"
                        }
                        is PhoneAuthEvent.Verified -> {
                            if (trimmedName.isNotBlank()) onUpdateUserName(trimmedName)
                            otpInput = ""
                            onAuthSuccess()
                        }
                        is PhoneAuthEvent.Error -> {
                            errorMessage = event.messageTe
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("mobile_auth_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Curved Teal Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                    .background(Brush.verticalGradient(listOf(PrimaryTeal, TealGradientDark)))
                    .statusBarsPadding()
                    .padding(top = 18.dp, bottom = 46.dp, start = 20.dp, end = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SahayamBrandLogo(size = 64.dp, inverted = true)
                    Text(
                        text = "సహాయం / Sahayam",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = Color.White
                    )
                    Text(
                        text = "మొబైల్ నంబర్‌తో సైన్ అప్ / సైన్ ఇన్",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp,
                        color = Color(0xFFCCFBF1),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Sign Up / Sign In toggle tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmPaperBg, RoundedCornerShape(16.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AuthModeTab(
                                label = "సైన్ అప్\nSign Up",
                                selected = isSignUpMode,
                                testTag = "auth_tab_signup",
                                onClick = {
                                    isSignUpMode = true
                                    errorMessage = null
                                    statusMessage = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                            AuthModeTab(
                                label = "సైన్ ఇన్\nSign In",
                                selected = !isSignUpMode,
                                testTag = "auth_tab_signin",
                                onClick = {
                                    isSignUpMode = false
                                    errorMessage = null
                                    statusMessage = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!otpSentStage) {
                            // Profile Photo + Name on Sign Up
                            if (isSignUpMode) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ProfileAvatar(
                                        photoPath = profilePhotoPath,
                                        size = 78.dp,
                                        contentDescription = "Profile photo — tap to upload",
                                        borderColor = PrimaryTeal,
                                        borderWidth = 2.5.dp,
                                        showCameraBadge = true,
                                        onClick = openProfilePhotoPicker,
                                        modifier = Modifier.testTag("auth_profile_avatar_button")
                                    )
                                    Text(
                                        text = "ఫోటో అప్‌లోడ్ చేయడానికి నొక్కండి (ఐచ్ఛికం)",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 12.5.sp,
                                        color = InkSecondary
                                    )
                                }

                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = {
                                        nameDraft = it.take(40)
                                        errorMessage = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_name_input"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Name",
                                            tint = PrimaryTeal
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = "మీ పేరు / Full Name",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words
                                    ),
                                    textStyle = TextStyle(
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 18.sp,
                                        color = InkPrimary
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryTeal,
                                        unfocusedBorderColor = BorderStone
                                    )
                                )
                            }

                            // Country Dial Code Selector (all 6 global country modes)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "దేశం కోడ్ / Country Code",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = InkSecondary
                                )
                                CountryMode.entries.chunked(3).forEach { rowModes ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowModes.forEach { mode ->
                                            val active = mode == countryMode
                                            val shortFlag = mode.labelPrimary.substringBefore(" ")
                                            Surface(
                                                onClick = { onSelectCountryMode(mode) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("auth_country_${mode.code.lowercase()}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (active) TealTint else WarmPaperBg,
                                                border = BorderStroke(
                                                    width = if (active) 2.dp else 1.dp,
                                                    color = if (active) PrimaryTeal else BorderStone
                                                )
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "$shortFlag +${mode.dialCode}",
                                                        fontFamily = JakartaFont,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (active) TealGradientDark else InkPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Mobile Number input
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { raw ->
                                    phoneInput = raw.filter { it.isDigit() }.take(12)
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_phone_input"),
                                leadingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhoneAndroid,
                                            contentDescription = "Mobile",
                                            tint = PrimaryTeal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "+${countryMode.dialCode}",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = TealGradientDark
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = "మొబైల్ నంబర్ / Mobile Number",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                placeholder = {
                                    Text("9876543210", color = InkSecondary)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                textStyle = TextStyle(
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = InkPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryTeal,
                                    unfocusedBorderColor = BorderStone
                                )
                            )

                            Button(
                                onClick = { sendOtpAction(false) },
                                enabled = !isSendingOtp && !isGoogleLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .testTag("auth_send_otp_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                            ) {
                                if (isSendingOtp) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "OTP పంపుతోంది...",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OTP పంపండి / Send OTP",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.5.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            // 6-digit SMS OTP Entry Stage
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TealTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "OTP పంపబడిన నంబర్:",
                                            fontFamily = NotoTeluguFont,
                                            fontSize = 12.5.sp,
                                            color = InkSecondary
                                        )
                                        Text(
                                            text = sentToE164.orEmpty(),
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = TealGradientDark
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            verificationId = null
                                            otpInput = ""
                                            statusMessage = null
                                            errorMessage = null
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Change number", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("మార్చు", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { raw ->
                                    otpInput = raw.filter { it.isDigit() }.take(6)
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_otp_input"),
                                leadingIcon = {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = "OTP", tint = PrimaryTeal)
                                },
                                label = {
                                    Text(
                                        text = "6 అంకెల SMS OTP",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                placeholder = { Text("123456", color = InkSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                textStyle = TextStyle(
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    letterSpacing = 6.sp,
                                    color = InkPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryTeal,
                                    unfocusedBorderColor = BorderStone
                                )
                            )

                            Button(
                                onClick = {
                                    val vId = verificationId ?: return@Button
                                    if (otpInput.length != 6) {
                                        errorMessage = "6 అంకెల OTP నమోదు చేయండి / Enter 6 digits"
                                        return@Button
                                    }
                                    errorMessage = null
                                    isVerifyingOtp = true
                                    scope.launch {
                                        val res = verifyPhoneOtpAndSignIn(
                                            verificationId = vId,
                                            otpCode = otpInput,
                                            displayName = if (isSignUpMode) nameDraft else null
                                        )
                                        isVerifyingOtp = false
                                        res.onSuccess {
                                            otpInput = ""
                                            onAuthSuccess()
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: "OTP ధృవీకరణ విఫలమైంది"
                                        }
                                    }
                                },
                                enabled = !isVerifyingOtp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .testTag("auth_verify_otp_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                            ) {
                                if (isVerifyingOtp) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OTP ధృవీకరించండి / Verify OTP",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            TextButton(
                                onClick = { sendOtpAction(true) },
                                enabled = resendSeconds == 0 && !isSendingOtp,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("auth_resend_otp_button")
                            ) {
                                Text(
                                    text = if (resendSeconds > 0) {
                                        "మళ్లీ OTP పంపండి (${resendSeconds}s)"
                                    } else {
                                        "మళ్లీ OTP పంపండి / Resend OTP"
                                    },
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    color = if (resendSeconds > 0) InkSecondary else CardTeal
                                )
                            }
                        }

                        // Status or Honest Error Banner
                        if (!statusMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MedGreenTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = statusMessage.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = TealGradientDark,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SugarRedTint,
                                border = BorderStroke(1.dp, EmergencyCrimson),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_error_banner")
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = EmergencyCrimson,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Divider OR Google Sign-In
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderStone)
                            Text(
                                text = "లేదా / OR",
                                fontFamily = NotoTeluguFont,
                                fontSize = 12.5.sp,
                                color = InkSecondary
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderStone)
                        }

                        OutlinedButton(
                            onClick = {
                                if (isGoogleLoading) return@OutlinedButton
                                errorMessage = null
                                isGoogleLoading = true
                                scope.launch {
                                    val res = signInWithGoogle(context)
                                    isGoogleLoading = false
                                    res.onSuccess {
                                        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
                                        if (nameDraft.isBlank() && !user?.displayName.isNullOrBlank()) {
                                            onUpdateUserName(user?.displayName.orEmpty().take(40))
                                        }
                                        onAuthSuccess()
                                    }.onFailure { err ->
                                        if (err !is GetCredentialCancellationException) {
                                            errorMessage = "Google సైన్-ఇన్ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి."
                                        }
                                    }
                                }
                            },
                            enabled = !isGoogleLoading && !isSendingOtp && !isVerifyingOtp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("auth_google_signin_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, PrimaryTeal)
                        ) {
                            if (isGoogleLoading) {
                                CircularProgressIndicator(
                                    color = PrimaryTeal,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Google",
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Google తో కొనసాగండి / Continue with Google",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = PrimaryTeal
                                )
                            }
                        }

                        TextButton(
                            onClick = onContinueOffline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("auth_continue_offline_button")
                        ) {
                            Text(
                                text = "తర్వాత / ఆఫ్‌లైన్ పిన్‌తో కొనసాగండి",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                DisclaimerFooter(language = language)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) PrimaryTeal else Color.Transparent,
        shadowElevation = if (selected) 3.dp else 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
        ) {
            Text(
                text = label,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
                color = if (selected) Color.White else InkSecondary
            )
        }
    }
}
