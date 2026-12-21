package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import kotlinx.coroutines.delay

@Composable
fun PinLockScreen(
    stage: PinStage,
    errorMessage: String?,
    lockoutSecondsRemaining: Int = 0,
    language: AppLanguage = AppLanguage.TE,
    userName: String = "",
    onNameChange: (String) -> Unit = {},
    onPinComplete: (String) -> Unit,
    onClearError: () -> Unit
) {
    var digits by remember(stage) { mutableStateOf("") }
    var nameDraft by remember(userName) { mutableStateOf(userName) }
    var editingName by remember { mutableStateOf(userName.isBlank()) }
    var localNameError by remember { mutableStateOf<String?>(null) }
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
            .background(WarmPaperBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.sahayam_icon_fg),
                    contentDescription = "సహాయం / Sahayam",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(2.dp, SugarRed, RoundedCornerShape(20.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "సహాయం",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = SugarRed
                )
                Text(
                    text = "Sahayam • Offline Health",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Name entry or personalized greeting on Login / PIN page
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
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Name",
                                tint = SugarRed,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "మీ పేరు / Your Name",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        },
                        placeholder = {
                            Text(
                                text = "ఉదా: లక్ష్మి / e.g. Lakshmi",
                                fontFamily = NotoTeluguFont,
                                fontSize = 16.sp
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = InkPrimary
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SugarRed,
                            unfocusedBorderColor = BorderStone,
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                } else if (nameDraft.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftCreamSurface,
                        border = BorderStroke(1.5.dp, BorderStone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_greeting")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MedGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "నమస్కారం, ${nameDraft.trim()}",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Welcome back",
                                        fontFamily = JakartaFont,
                                        fontSize = 12.sp,
                                        color = InkSecondary
                                    )
                                }
                            }
                            if (stage == PinStage.UNLOCK) {
                                Surface(
                                    onClick = { editingName = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, BorderStone),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("login_edit_name_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit Name",
                                            tint = InkPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "మార్చు",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "  $headingTe",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = headingEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("pin_dots_row")
                ) {
                    repeat(4) { index ->
                        val filled = index < digits.length
                        val dotColor by animateColorAsState(
                            targetValue = if (filled) SugarRed else SurfaceWhite,
                            label = "pinDot"
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    width = 3.dp,
                                    color = if (filled) SugarRed else BorderStone,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val displayedError = localNameError ?: errorMessage
                if (isLockedOut) {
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
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "  3 తప్పు ప్రయత్నాలు! $lockoutSecondsRemaining సెకన్లు ఆగండి\n  Locked — wait ${lockoutSecondsRemaining}s",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = CautionAmber,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (!displayedError.isNullOrBlank()) {
                    Surface(
                        color = SugarRedTint,
                        border = BorderStroke(1.5.dp, EmergencyCrimson),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayedError,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EmergencyCrimson,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.alpha(if (isLockedOut) 0.45f else 1f)) {
                    LargeNumberPad(
                        accentColor = SugarRed,
                        keyHeight = 64.dp,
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

                DisclaimerFooter(language = language)
            }
        }
    }
}
