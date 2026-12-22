package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.VelaCareLogo
import com.example.ui.sahayam.VelaCareWordmark
import com.example.ui.theme.JakartaFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Screen 1 — VelaCare App Open (Splash)
 * Full Dark Green (#0B3D2E), big centered VelaCare logo, VelaCare wordmark
 * with last 'e' in orange (#F97316), SUGAR BP REMINDER subtitle,
 * Your Health • Daily Care tagline, orange loading bar at bottom,
 * auto-advances to Login after 2 seconds.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.78f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(16f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f)
            )
        }
        launch {
            barProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
            )
        }
        delay(180L)
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            textOffsetY.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        delay(1820L)
        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.Deep)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .testTag("splash_screen")
    ) {
        val compact = maxHeight < 560.dp
        val logoSize = if (compact) 112.dp else 138.dp
        val wordmarkSize = if (compact) 36.sp else 44.sp

        // Subtle soft ambient concentric rings behind the logo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val r = size.minDimension * 0.34f
            drawCircle(
                color = EmPalette.Mint.copy(alpha = 0.14f),
                radius = r * 1.38f,
                center = center,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawCircle(
                color = EmPalette.MintBg.copy(alpha = 0.18f),
                radius = r * 1.00f,
                center = center,
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Centered Logo & Wordmark
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                ) {
                    VelaCareLogo(size = logoSize)
                }

                Spacer(modifier = Modifier.height(if (compact) 20.dp else 28.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .offset(y = textOffsetY.value.dp)
                ) {
                    VelaCareWordmark(
                        fontSize = wordmarkSize,
                        onDark = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "SUGAR BP REMINDER",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 13.5.sp,
                        letterSpacing = 2.6.sp,
                        color = EmPalette.Mint,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Your Health • Daily Care",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 14.5.sp else 16.sp,
                        letterSpacing = 0.4.sp,
                        color = EmPalette.MintBg,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Orange Loading Bar at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 260.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(EmPalette.MintBg.copy(alpha = 0.34f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(barProgress.value.coerceIn(0.06f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(EmPalette.Orange)
                    )
                }
            }
        }
    }
}
