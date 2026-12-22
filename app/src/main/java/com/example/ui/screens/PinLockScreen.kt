package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PinStage
import com.example.firebase.CloudConnectedBadge
import com.example.firebase.CloudSignInCard
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SahayamBrandLogo
import com.example.ui.components.rememberProfilePhotoPicker
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.delay

@Composable
fun PinLockScreen(
    stage: PinStage,
    errorMessage: String?,
    lockoutSecondsRemaining: Int = 0,
    language: AppLanguage = AppLanguage.EN,
    countryMode: CountryMode = CountryMode.INDIA,
    userName: String = "",
    profilePhotoPath: String? = null,
    onNameChange: (String) -> Unit = {},
    onUpdateProfilePhoto: (String) -> Unit = {},
    onChangeCountry: () -> Unit = {},
    onStartNewUserSignup: () -> Unit = {},
    onPinComplete: (String) -> Unit,
    onClearError: () -> Unit
) {
    val openProfilePhotoPicker = rememberProfilePhotoPicker(
        onPhotoSaved = onUpdateProfilePhoto
    )
    var digits by remember(stage) { mutableStateOf("") }
    var nameDraft by remember(userName) { mutableStateOf(userName) }
    var editingName by remember { mutableStateOf(userName.isBlank()) }
    var localNameError by remember { mutableStateOf<String?>(null) }
    var showNewUserDialog by remember { mutableStateOf(false) }
    var cloudUserEmail by remember {
        mutableStateOf(runCatching { Firebase.auth.currentUser?.email }.getOrNull())
    }
    var isCloudSignedIn by remember {
        mutableStateOf(runCatching { Firebase.auth.currentUser != null }.getOrDefault(false))
    }
    val isLockedOut = lockoutSecondsRemaining > 0

    val showNameInput = stage == PinStage.CREATE_NEW || editingName || userName.isBlank()

    LaunchedEffect(digits, isLockedOut) {
        if (digits.length == 4 && !isLockedOut) {
            val trimmed = nameDraft.trim()
            if (stage == PinStage.CREATE_NEW && trimmed.isBlank()) {
                localNameError = "దయచేసి ముందు మీ పేరు నమోదు చేయండి / Please enter your name first"
                digits = ""
                return@LaunchedEffect
            }
            if (trimmed.isNotBlank()) {
                onNameChange(trimmed)
                editingName = false
            }
            localNameError = null
            delay(140)
            val entered = digits
            digits = ""
            onPinComplete(entered)
        }
    }

    val headingTe = when (stage) {
        PinStage.CREATE_NEW -> "4 అంకెల పిన్ సెట్ చేయండి"
        PinStage.CONFIRM_NEW -> "పిన్ మళ్లీ నమోదు చేయండి"
        else -> "పిన్ నమోదు చేయండి"
    }
    val headingEn = when (stage) {
        PinStage.CREATE_NEW -> "Enter your name & set a 4-digit PIN"
        PinStage.CONFIRM_NEW -> "Confirm your 4-digit PIN"
        else -> "Enter your 4-digit PIN to unlock"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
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
            // 1. Curved Deep Teal Hero Header with warm elder portrait
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(PrimaryTeal, Color(0xFF0C615A), TealGradientDark)
                        )
                    )
                    .statusBarsPadding()
                    .padding(top = 18.dp, bottom = 52.dp, start = 20.dp, end = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft ambient radial glow behind avatar
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .offset(y = (-24).dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        ProfileAvatar(
                            photoPath = profilePhotoPath,
                            size = 96.dp,
                            contentDescription = "సహాయం / Sahayam — tap to upload photo",
                            borderColor = Color.White,
                            borderWidth = 3.5.dp,
                            showCameraBadge = stage == PinStage.CREATE_NEW,
                            onClick = openProfilePhotoPicker,
                            modifier = Modifier.testTag("pin_profile_avatar_button")
                        )
                        SahayamBrandLogo(
                            size = 38.dp,
                            inverted = false,
                            modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                        )
                    }

                    if (stage == PinStage.CREATE_NEW) {
                        Text(
                            text = "ఫోటో అప్‌లోడ్ చేయడానికి పై చిత్రంపై నొక్కండి",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = Color(0xFFCCFBF1)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "సహాయం",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Sahayam • Offline Health",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp,
                        color = Color(0xFFCCFBF1)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "🔒 100% ఆఫ్‌లైన్ • మీ ఫోన్‌లోనే భద్రం",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 2. Overlapping White Card (Name + PIN Header + Large Glowing Dots)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-34).dp)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Name entry or personalized greeting
                        if (showNameInput && stage != PinStage.CONFIRM_NEW) {
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = {
                                    nameDraft = it.take(40)
                                    localNameError = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_name_input"),
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(TealTint, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Name",
                                            tint = PrimaryTeal,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = "మీ పేరు / Your Name",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = "ఉదా: లక్ష్మి / e.g. Lakshmi",
                                        fontFamily = NotoTeluguFont,
                                        fontSize = 17.sp,
                                        color = InkSecondary
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = InkPrimary
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words
                                ),
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryTeal,
                                    unfocusedBorderColor = PrimaryTeal.copy(alpha = 0.35f),
                                    focusedLabelColor = PrimaryTeal,
                                    focusedContainerColor = TealTint.copy(alpha = 0.32f),
                                    unfocusedContainerColor = WarmPaperBg
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (stage == PinStage.CREATE_NEW) {
                                Surface(
                                    onClick = onChangeCountry,
                                    shape = RoundedCornerShape(16.dp),
                                    color = TealTint.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("signup_pin_country_chip")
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
                                                text = "దేశం: ${countryMode.labelPrimary}",
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.5.sp,
                                                color = TealGradientDark
                                            )
                                            Text(
                                                text = countryMode.labelSecondary,
                                                fontFamily = JakartaFont,
                                                fontSize = 12.sp,
                                                color = InkSecondary
                                            )
                                        }
                                        Text(
                                            text = "మార్చు",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = PrimaryTeal
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        } else if (nameDraft.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = TealTint,
                                border = BorderStroke(1.5.dp, PrimaryTeal.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_name_greeting")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(PrimaryTeal, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "నమస్కారం, ${nameDraft.trim()}",
                                                fontFamily = NotoTeluguFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = TealGradientDark
                                            )
                                            Text(
                                                text = "Welcome back",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                    if (stage == PinStage.UNLOCK) {
                                        Surface(
                                            onClick = { editingName = true },
                                            shape = RoundedCornerShape(14.dp),
                                            color = SurfaceWhite,
                                            border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("login_edit_name_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit Name",
                                                    tint = PrimaryTeal,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "మార్చు",
                                                    fontFamily = NotoTeluguFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = PrimaryTeal
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                        }

                        // Lock heading
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TealTint,
                                border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.25f)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_lock_pin_icon_1797933539198),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = headingTe,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = headingEn,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.5.sp,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Large Glowing PIN Dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("pin_dots_row")
                        ) {
                            repeat(4) { index ->
                                val filled = index < digits.length
                                val dotColor by animateColorAsState(
                                    targetValue = if (filled) PrimaryTeal else WarmPaperBg,
                                    label = "pinDot"
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = if (filled) TealGradientDark else PrimaryTeal.copy(alpha = 0.35f),
                                    label = "pinBorder"
                                )
                                val dotSize by animateDpAsState(
                                    targetValue = if (filled) 40.dp else 36.dp,
                                    label = "pinSize"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(dotSize)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                            .border(width = 3.dp, color = borderColor, shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (filled) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Lockout or Error Banner
                        val displayedError = localNameError ?: errorMessage
                        if (isLockedOut) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                color = CautionAmberTint,
                                border = BorderStroke(2.dp, CautionAmber),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pin_lockout_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Lockout timer",
                                        tint = CautionAmber,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "3 తప్పు ప్రయత్నాలు! $lockoutSecondsRemaining సెకన్లు ఆగండి\nLocked — wait ${lockoutSecondsRemaining}s",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        lineHeight = 23.sp,
                                        color = CautionAmber,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else if (!displayedError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                color = SugarRedTint,
                                border = BorderStroke(1.5.dp, EmergencyCrimson),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = displayedError,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    lineHeight = 23.sp,
                                    color = EmergencyCrimson,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Large Tactile Teal Keypad Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(14.dp)
                            .alpha(if (isLockedOut) 0.45f else 1f)
                    ) {
                        LargeNumberPad(
                            accentColor = PrimaryTeal,
                            keyHeight = 68.dp,
                            onDigit = { d ->
                                if (!isLockedOut && digits.length < 4) {
                                    onClearError()
                                    localNameError = null
                                    digits += d
                                }
                            },
                            onBackspace = {
                                if (!isLockedOut && digits.isNotEmpty()) digits = digits.dropLast(1)
                            },
                            onClear = {
                                if (!isLockedOut) {
                                    digits = ""
                                    localNameError = null
                                    onClearError()
                                }
                            }
                        )
                    }
                }

                // Optional Cloud Account Sign-In during New User Signup
                if (stage == PinStage.CREATE_NEW) {
                    if (isCloudSignedIn) {
                        CloudConnectedBadge(
                            userEmail = cloudUserEmail,
                            syncedCount = 0
                        )
                    } else {
                        CloudSignInCard(
                            titleTe = "Google తో సైన్ అప్ (ఐచ్ఛికం)",
                            subtitleTe = "క్లౌడ్ బ్యాకప్, లైవ్ హాస్పిటల్స్ & కుటుంబ సింక్ కోసం Google తో సైన్ ఇన్ చేయండి.",
                            onSignedIn = {
                                val user = runCatching { Firebase.auth.currentUser }.getOrNull()
                                isCloudSignedIn = user != null
                                cloudUserEmail = user?.email
                                if (nameDraft.isBlank() && !user?.displayName.isNullOrBlank()) {
                                    val gName = user?.displayName.orEmpty().take(40)
                                    nameDraft = gName
                                    onNameChange(gName)
                                }
                            }
                        )
                    }
                } else if (stage == PinStage.UNLOCK) {
                    OutlinedButton(
                        onClick = { showNewUserDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("pin_new_user_signup_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, PrimaryTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = "New User Sign Up",
                            tint = PrimaryTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "కొత్త యూజర్ సైన్-అప్ / New User Sign Up",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryTeal
                        )
                    }
                }

                DisclaimerFooter(language = language)
                Spacer(modifier = Modifier.height(16.dp))
            }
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
                    modifier = Modifier.testTag("confirm_new_user_signup_button")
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
