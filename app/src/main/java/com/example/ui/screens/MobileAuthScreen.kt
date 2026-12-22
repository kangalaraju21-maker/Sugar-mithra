package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.firebase.PhoneAuthEvent
import com.example.firebase.buildValidatedE164
import com.example.firebase.signInWithGoogle
import com.example.firebase.startPhoneVerification
import com.example.firebase.verifyPhoneOtpAndSignIn
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SahayamBrandLogo
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.BorderStone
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
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val HeroDeepTop = Color(0xFF0B5A53)
private val HeroMidEmerald = Color(0xFF0F766E)
private val HeroMintText = Color(0xFFCCFBF1)
private val TrackSoftGrey = Color(0xFFF1F5F9)
private val SheetHandleGrey = Color(0xFFCBD5E1)

@Composable
fun MobileAuthScreen(
    language: AppLanguage,
    countryMode: CountryMode,
    userName: String,
    profilePhotoPath: String?,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onSelectCountryMode: (CountryMode) -> Unit,
    onUpdateUserName: (String) -> Unit,
    onUpdateProfilePhoto: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onContinueOffline: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val openProfilePhotoPicker = rememberProfilePhotoPicker(onPhotoSaved = onUpdateProfilePhoto)
    val isTe = language == AppLanguage.TE

    var isSignUpMode by remember { mutableStateOf(true) }
    var nameDraft by remember(userName) { mutableStateOf(userName) }
    var phoneInput by remember { mutableStateOf("") }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var languageMenuExpanded by remember { mutableStateOf(false) }

    // 6-box SMS OTP input state
    val otpDigits = remember { mutableStateListOf("", "", "", "", "", "") }
    val otpFocus = remember { List(6) { FocusRequester() } }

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
    val otpCombined = otpDigits.joinToString("")

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    LaunchedEffect(otpSentStage) {
        if (otpSentStage) {
            delay(180L)
            runCatching { otpFocus[0].requestFocus() }
        }
    }

    val sendOtpAction: (Boolean) -> Unit = { isResend ->
        errorMessage = null
        statusMessage = null
        val trimmedName = nameDraft.trim()
        if (isSignUpMode && trimmedName.isBlank()) {
            errorMessage = if (isTe) "దయచేసి ముందు మీ పేరు నమోదు చేయండి" else "Please enter your name first"
        } else {
            val e164 = buildValidatedE164(countryMode.dialCode, phoneInput)
            if (e164 == null) {
                errorMessage = if (isTe) "సరైన మొబైల్ నంబర్ ఇవ్వండి (+${countryMode.dialCode})" else "Enter a valid mobile number (+${countryMode.dialCode})"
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
                            for (i in 0..5) otpDigits[i] = ""
                            statusMessage = if (isTe) "SMS OTP $e164 కు పంపబడింది" else "SMS OTP sent to $e164"
                        }
                        is PhoneAuthEvent.Verified -> {
                            if (trimmedName.isNotBlank()) onUpdateUserName(trimmedName)
                            for (i in 0..5) otpDigits[i] = ""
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

    val shortFlag = countryMode.labelPrimary.substringBefore(" ")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(HeroDeepTop, HeroMidEmerald, SurfaceWhite)
                )
            )
            .testTag("mobile_auth_screen")
    ) {
        // Subtle ambient rings in the emerald hero canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.88f, size.height * 0.14f)
            )
            drawCircle(
                color = HeroMintText.copy(alpha = 0.07f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.08f, size.height * 0.56f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Calm, minimal top brand row + editorial hero illustration
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SahayamBrandLogo(size = 38.dp, inverted = true)
                        Column {
                            Text(
                                text = if (isTe) "సహాయం" else "Sahayam",
                                fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                lineHeight = 20.sp
                            )
                            Text(
                                text = "SUGAR & BP CARE",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = HeroMintText
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { languageMenuExpanded = true },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("auth_language_dropdown_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Language",
                                    tint = HeroMintText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = language.chipLabel,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Choose language",
                                    tint = HeroMintText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false },
                            modifier = Modifier
                                .width(176.dp)
                                .background(Color.White)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val active = lang == language
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lang.chipLabel,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 15.sp,
                                            color = if (active) PrimaryTeal else InkPrimary
                                        )
                                    },
                                    trailingIcon = if (active) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = PrimaryTeal,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        onSelectLanguage(lang)
                                        languageMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Framed square crop hides outer flat margins and highlights the warm smiling couple
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = HeroDeepTop,
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.28f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(156.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_login_hero_1797900650449),
                        contentDescription = "Sahayam elderly health care illustration",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isTe) "మీ ఆరోగ్యానికి\nమనస్ఫూర్తిగా సహాయం" else "Welcome to\nSahayam Health",
                    fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 31.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        isTe && isSignUpMode -> "కొత్త ఖాతా తెరిచి సులభంగా ప్రారంభించండి"
                        isTe -> "మీ ఖాతాలోకి సురక్షితంగా ప్రవేశించండి"
                        isSignUpMode -> "Create an account to care for your health"
                        else -> "Sign in securely to your health records"
                    },
                    fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = HeroMintText,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Crisp elevated bottom-sheet card (modern, spacious, elderly-friendly)
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = SurfaceWhite,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Subtle handle indicator
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(SheetHandleGrey)
                    )

                    // Sleek single-line segmented pill tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(TrackSoftGrey, RoundedCornerShape(16.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AuthSegmentedTab(
                            label = if (isTe) "సైన్ అప్" else "Sign Up",
                            selected = isSignUpMode,
                            testTag = "auth_tab_signup",
                            onClick = {
                                isSignUpMode = true
                                errorMessage = null
                                statusMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AuthSegmentedTab(
                            label = if (isTe) "సైన్ ఇన్" else "Sign In",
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

                    // Smooth transition between Phone stage and 6-box OTP stage
                    AnimatedContent(
                        targetState = otpSentStage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "auth_stage"
                    ) { isOtpStage ->
                        if (!isOtpStage) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Compact horizontal Avatar + Name row for Sign Up
                                AnimatedVisibility(visible = isSignUpMode) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ProfileAvatar(
                                            photoPath = profilePhotoPath,
                                            size = 62.dp,
                                            contentDescription = "Profile photo — tap to upload",
                                            borderColor = PrimaryTeal,
                                            borderWidth = 2.dp,
                                            showCameraBadge = true,
                                            onClick = openProfilePhotoPicker,
                                            modifier = Modifier.testTag("auth_profile_avatar_button")
                                        )
                                        OutlinedTextField(
                                            value = nameDraft,
                                            onValueChange = {
                                                nameDraft = it.take(40)
                                                errorMessage = null
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("auth_name_input"),
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = "Name",
                                                    tint = PrimaryTeal,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = if (isTe) "మీ పేరు" else "Full Name",
                                                    fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                )
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Words
                                            ),
                                            textStyle = TextStyle(
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 17.sp,
                                                color = InkPrimary
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = PrimaryTeal,
                                                unfocusedBorderColor = BorderStone,
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = TrackSoftGrey.copy(alpha = 0.55f)
                                            )
                                        )
                                    }
                                }

                                // Unified Country Dropdown + Mobile Number Row
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isTe) "మొబైల్ నంబర్" else "Mobile Number",
                                        fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box {
                                            Surface(
                                                onClick = { countryMenuExpanded = true },
                                                shape = RoundedCornerShape(16.dp),
                                                color = TealTint,
                                                border = BorderStroke(1.2.dp, PrimaryTeal.copy(alpha = 0.35f)),
                                                modifier = Modifier
                                                    .height(58.dp)
                                                    .testTag("auth_country_dropdown_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(text = shortFlag, fontSize = 20.sp)
                                                    Text(
                                                        text = "+${countryMode.dialCode}",
                                                        fontFamily = JakartaFont,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.5.sp,
                                                        color = TealGradientDark
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ArrowDropDown,
                                                        contentDescription = "Select country",
                                                        tint = TealGradientDark,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = countryMenuExpanded,
                                                onDismissRequest = { countryMenuExpanded = false },
                                                modifier = Modifier
                                                    .width(240.dp)
                                                    .background(Color.White)
                                            ) {
                                                CountryMode.entries.forEach { mode ->
                                                    val active = mode == countryMode
                                                    DropdownMenuItem(
                                                        text = {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = mode.labelPrimary,
                                                                    fontFamily = NotoTeluguFont,
                                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                                    fontSize = 15.sp,
                                                                    color = if (active) PrimaryTeal else InkPrimary
                                                                )
                                                                Text(
                                                                    text = "+${mode.dialCode}",
                                                                    fontFamily = JakartaFont,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 14.sp,
                                                                    color = if (active) PrimaryTeal else InkSecondary
                                                                )
                                                            }
                                                        },
                                                        trailingIcon = if (active) {
                                                            {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = PrimaryTeal,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                        } else null,
                                                        onClick = {
                                                            onSelectCountryMode(mode)
                                                            countryMenuExpanded = false
                                                        },
                                                        modifier = Modifier.testTag("auth_country_${mode.code.lowercase()}")
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = phoneInput,
                                            onValueChange = { raw ->
                                                phoneInput = raw.filter { it.isDigit() }.take(12)
                                                errorMessage = null
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(58.dp)
                                                .testTag("auth_phone_input"),
                                            placeholder = {
                                                Text(
                                                    text = "98765 43210",
                                                    fontFamily = JakartaFont,
                                                    fontSize = 18.sp,
                                                    color = InkSecondary.copy(alpha = 0.65f)
                                                )
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            textStyle = TextStyle(
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                letterSpacing = 1.sp,
                                                color = InkPrimary
                                            ),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = PrimaryTeal,
                                                unfocusedBorderColor = BorderStone,
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = TrackSoftGrey.copy(alpha = 0.55f)
                                            )
                                        )
                                    }
                                }

                                // Confident primary CTA
                                Button(
                                    onClick = { sendOtpAction(false) },
                                    enabled = !isSendingOtp && !isGoogleLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .testTag("auth_send_otp_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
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
                                            text = if (isTe) "OTP పంపుతోంది..." else "Sending OTP...",
                                            fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text(
                                            text = if (isTe) "OTP పంపండి" else "Send OTP",
                                            fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            // Crisp 6-box SMS OTP verification stage
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = TealTint,
                                    border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isTe) "SMS OTP పంపబడింది" else "SMS OTP sent to",
                                                fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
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
                                                for (i in 0..5) otpDigits[i] = ""
                                                statusMessage = null
                                                errorMessage = null
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Change number",
                                                tint = PrimaryTeal,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isTe) "మార్చు" else "Edit",
                                                fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryTeal
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_otp_input"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (i in 0..5) {
                                        val filled = otpDigits[i].isNotEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (filled) TealTint else TrackSoftGrey.copy(alpha = 0.7f),
                                            border = BorderStroke(
                                                width = if (filled) 2.dp else 1.2.dp,
                                                color = if (filled) PrimaryTeal else BorderStone
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(56.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                BasicTextField(
                                                    value = otpDigits[i],
                                                    onValueChange = { raw ->
                                                        val digits = raw.filter { it.isDigit() }
                                                        errorMessage = null
                                                        when {
                                                            digits.length > 1 -> {
                                                                val pasted = digits.take(6)
                                                                for (idx in 0..5) {
                                                                    otpDigits[idx] = pasted.getOrNull(idx)?.toString().orEmpty()
                                                                }
                                                                val focusIdx = pasted.length.coerceAtMost(5)
                                                                runCatching { otpFocus[focusIdx].requestFocus() }
                                                            }
                                                            digits.isEmpty() -> {
                                                                otpDigits[i] = ""
                                                            }
                                                            else -> {
                                                                otpDigits[i] = digits.last().toString()
                                                                if (i < 5) runCatching { otpFocus[i + 1].requestFocus() }
                                                            }
                                                        }
                                                    },
                                                    singleLine = true,
                                                    cursorBrush = SolidColor(PrimaryTeal),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                    textStyle = TextStyle(
                                                        fontFamily = JakartaFont,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 22.sp,
                                                        color = InkPrimary,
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
                                                            } else {
                                                                false
                                                            }
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        val vId = verificationId ?: return@Button
                                        if (otpCombined.length != 6) {
                                            errorMessage = if (isTe) "6 అంకెల OTP నమోదు చేయండి" else "Please enter the 6-digit OTP"
                                            return@Button
                                        }
                                        errorMessage = null
                                        isVerifyingOtp = true
                                        scope.launch {
                                            val res = verifyPhoneOtpAndSignIn(
                                                verificationId = vId,
                                                otpCode = otpCombined,
                                                displayName = if (isSignUpMode) nameDraft else null
                                            )
                                            isVerifyingOtp = false
                                            res.onSuccess {
                                                for (i in 0..5) otpDigits[i] = ""
                                                onAuthSuccess()
                                            }.onFailure { err ->
                                                errorMessage = err.message ?: if (isTe) "OTP ధృవీకరణ విఫలమైంది" else "OTP verification failed"
                                            }
                                        }
                                    },
                                    enabled = !isVerifyingOtp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .testTag("auth_verify_otp_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                                ) {
                                    if (isVerifyingOtp) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isTe) "OTP ధృవీకరించండి" else "Verify OTP",
                                            fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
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
                                        text = when {
                                            isTe && resendSeconds > 0 -> "మళ్లీ OTP పంపండి (${resendSeconds}s)"
                                            isTe -> "మళ్లీ OTP పంపండి"
                                            resendSeconds > 0 -> "Resend OTP in ${resendSeconds}s"
                                            else -> "Resend OTP"
                                        },
                                        fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = if (resendSeconds > 0) InkSecondary else PrimaryTeal
                                    )
                                }
                            }
                        }
                    }

                    // Feedback banners
                    AnimatedVisibility(visible = !statusMessage.isNullOrBlank()) {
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SugarRedTint,
                            border = BorderStroke(1.dp, EmergencyCrimson.copy(alpha = 0.6f)),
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Clean divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = BorderStone)
                        Text(
                            text = if (isTe) "లేదా" else "OR",
                            fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = InkSecondary
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = BorderStone)
                    }

                    // Refined secondary Google Sign-In pill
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
                                        errorMessage = if (isTe) "Google సైన్-ఇన్ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి." else "Google sign-in failed. Please try again."
                                    }
                                }
                            }
                        },
                        enabled = !isGoogleLoading && !isSendingOtp && !isVerifyingOtp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("auth_google_signin_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, BorderStone)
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
                                text = if (isTe) "Google తో కొనసాగండి" else "Continue with Google",
                                fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = InkPrimary
                            )
                        }
                    }

                    // Quiet offline link
                    TextButton(
                        onClick = onContinueOffline,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("auth_continue_offline_button")
                    ) {
                        Text(
                            text = if (isTe) "ఆఫ్‌లైన్ పిన్‌తో కొనసాగండి" else "Continue with Offline PIN",
                            fontFamily = if (isTe) NotoTeluguFont else JakartaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = PrimaryTeal
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = PrimaryTeal,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Minimalist trust badges row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrustPill(Icons.Rounded.Lock, if (isTe) "సురక్షితం" else "Private & Safe")
                        TrustPill(Icons.Rounded.WifiOff, if (isTe) "ఆఫ్‌లైన్ రెడీ" else "Works Offline")
                        TrustPill(Icons.Rounded.CheckCircle, if (isTe) "పెద్దలకు సులభం" else "Elder Friendly")
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthSegmentedTab(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) SurfaceWhite else Color.Transparent,
        shadowElevation = if (selected) 3.dp else 0.dp,
        border = if (selected) BorderStroke(1.dp, BorderStone.copy(alpha = 0.7f)) else null
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontFamily = NotoTeluguFont,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (selected) TealGradientDark else InkSecondary
            )
        }
    }
}

@Composable
private fun TrustPill(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryTeal.copy(alpha = 0.8f),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = InkSecondary
        )
    }
}
