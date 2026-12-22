package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.SahayamEmLogo
import com.example.ui.theme.BrandDisplayFont
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val lang = LocalSahayamLang.current
    val s = LocalSahayamStrings.current

    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(18f) }

    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val ringPulse by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_pulse"
    )
    val dotPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_phase"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 260f)
            )
        }
        delay(180L)
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            textOffsetY.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        delay(1220L)
        onFinished()
    }

    val titleFont = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    val subtitleFont = if (lang == AppLanguage.EN) BrandDisplayFont else NotoTeluguFont

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmPalette.Deep,
                        Color(0xFF0F3F22),
                        EmPalette.Deep
                    )
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .testTag("splash_screen")
    ) {
        val compactHeight = maxHeight < 560.dp
        val logoOuterSize = if (compactHeight) 112.dp else 148.dp
        val badgeSize = if (compactHeight) 40.dp else 50.dp
        val titleSize = if (compactHeight) 32.sp else 40.sp

        // Decorative responsive concentric brand rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.42f)
            val baseRadius = size.minDimension * 0.34f * ringPulse
            drawCircle(
                color = EmPalette.Mint.copy(alpha = 0.09f),
                radius = baseRadius * 1.45f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = EmPalette.CardCream.copy(alpha = 0.12f),
                radius = baseRadius * 1.05f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = EmPalette.Orange.copy(alpha = 0.14f),
                radius = baseRadius * 0.72f,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f, fill = true))

            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmPalette.MintBg,
                        border = BorderStroke(4.dp, EmPalette.CardCream),
                        shadowElevation = 14.dp,
                        modifier = Modifier.size(logoOuterSize)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_health_shield_1797913273586),
                            contentDescription = s.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = EmPalette.White,
                        border = BorderStroke(2.dp, EmPalette.Orange),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .offset(x = 4.dp, y = 4.dp)
                            .size(badgeSize)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SahayamEmLogo(size = badgeSize - 8.dp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (compactHeight) 18.dp else 28.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .offset(y = textOffsetY.value.dp)
                ) {
                    Text(
                        text = s.appName,
                        fontFamily = titleFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = titleSize,
                        lineHeight = titleSize * 1.25f,
                        color = EmPalette.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = s.appSubtitle,
                        fontFamily = subtitleFont,
                        fontWeight = if (lang == AppLanguage.EN) FontWeight.Normal else FontWeight.Medium,
                        fontSize = if (compactHeight) 16.sp else 19.sp,
                        lineHeight = if (compactHeight) 23.sp else 27.sp,
                        color = EmPalette.CardCream,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(if (compactHeight) 18.dp else 28.dp))

                    // Subtle animated Orange & Cream loading dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0..2) {
                            val active = ((dotPhase.toInt()) % 3) == i
                            Box(
                                modifier = Modifier
                                    .width(if (active) 22.dp else 8.dp)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (active) EmPalette.Orange else EmPalette.Mint.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EmPalette.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, EmPalette.CardCream.copy(alpha = 0.28f)),
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = s.loginOfflineTrust,
                    fontFamily = if (lang == AppLanguage.EN) BrandDisplayFont else NotoTeluguFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = EmPalette.CardCream,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}
