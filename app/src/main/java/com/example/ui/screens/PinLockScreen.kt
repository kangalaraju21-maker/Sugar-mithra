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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PinStage
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.theme.BorderStone
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import kotlinx.coroutines.delay

@Composable
fun PinLockScreen(
    stage: PinStage,
    errorMessage: String?,
    onPinComplete: (String) -> Unit,
    onClearError: () -> Unit
) {
    var digits by remember(stage) { mutableStateOf("") }

    LaunchedEffect(digits) {
        if (digits.length == 4) {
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
        PinStage.CREATE_NEW -> "Set a 4-digit PIN (100% Offline)"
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.sahayam_icon_fg),
                    contentDescription = "సహాయం / Sahayam",
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, SugarRed, RoundedCornerShape(22.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "సహాయం",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = SugarRed
                )
                Text(
                    text = "Sahayam • Offline Health",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "  $headingTe",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = headingEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4 big PIN dots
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

                Spacer(modifier = Modifier.height(14.dp))

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = SugarRedTint,
                        border = BorderStroke(1.5.dp, EmergencyCrimson),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmergencyCrimson,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LargeNumberPad(
                    accentColor = SugarRed,
                    keyHeight = 68.dp,
                    onDigit = { d ->
                        if (digits.length < 4) {
                            onClearError()
                            digits += d
                        }
                    },
                    onBackspace = {
                        if (digits.isNotEmpty()) digits = digits.dropLast(1)
                    },
                    onClear = {
                        digits = ""
                        onClearError()
                    }
                )

                DisclaimerFooter()
            }
        }
    }
}
