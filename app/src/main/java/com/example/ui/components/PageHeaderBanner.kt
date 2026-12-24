package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.sahayam.EmPalette

/**
 * Renders a crisp photorealistic banner image blended smoothly into VelaCare dark green.
 * - Full-bleed 16:9 banners: use default (`isSquareArt = false`). Set `gentleScrim = true`
 *   for banners that already include a smooth dark-emerald fade on the left.
 * - 1:1 square subject art: set `isSquareArt = true` so the subject stays sharp and
 *   uncropped inside a right-anchored area with a seamless left-edge fade.
 */
@Composable
fun HeaderBannerBackground(
    @DrawableRes bannerRes: Int,
    modifier: Modifier = Modifier,
    cornerShape: Shape = RectangleShape,
    contentAlignment: Alignment = Alignment.TopStart,
    baseColor: Color = EmPalette.Deep,
    isSquareArt: Boolean = false,
    gentleScrim: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(cornerShape)
            .background(baseColor),
        contentAlignment = contentAlignment
    ) {
        if (isSquareArt) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.50f)
                        .align(Alignment.CenterEnd)
                ) {
                    Image(
                        painter = painterResource(id = bannerRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        alpha = 0.88f,
                        modifier = Modifier.matchParentSize()
                    )
                    // Smooth fade across the left edge of the right-anchored art into baseColor
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.00f to baseColor.copy(alpha = 1.00f),
                                    0.18f to baseColor.copy(alpha = 0.88f),
                                    0.44f to baseColor.copy(alpha = 0.36f),
                                    0.72f to baseColor.copy(alpha = 0.12f),
                                    1.00f to baseColor.copy(alpha = 0.08f)
                                )
                            )
                    )
                }
            }
        } else {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.matchParentSize()
            )
            val scrimBrush = if (gentleScrim) {
                Brush.horizontalGradient(
                    0.00f to baseColor.copy(alpha = 0.94f),
                    0.38f to baseColor.copy(alpha = 0.88f),
                    0.55f to baseColor.copy(alpha = 0.44f),
                    0.75f to baseColor.copy(alpha = 0.12f),
                    1.00f to baseColor.copy(alpha = 0.04f)
                )
            } else {
                // Stronger emerald scrim hiding any vertical split seam on earlier wide banners
                Brush.horizontalGradient(
                    0.00f to baseColor.copy(alpha = 1.00f),
                    0.48f to baseColor.copy(alpha = 0.99f),
                    0.58f to baseColor.copy(alpha = 0.92f),
                    0.70f to baseColor.copy(alpha = 0.68f),
                    0.84f to baseColor.copy(alpha = 0.36f),
                    1.00f to baseColor.copy(alpha = 0.16f)
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(scrimBrush)
            )
        }
        // Subtle vertical bottom vignette for depth against overlapping cards
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to baseColor.copy(alpha = if (gentleScrim || isSquareArt) 0.16f else 0.20f),
                        0.55f to Color.Transparent,
                        1.00f to baseColor.copy(alpha = if (gentleScrim || isSquareArt) 0.26f else 0.34f)
                    )
                )
        )
        content()
    }
}

/**
 * Circular high-resolution real image icon badge used inside page header cards.
 */
@Composable
fun PageHeaderIconBadge(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    borderColor: Color = EmPalette.Mint.copy(alpha = 0.85f),
    borderWidth: Dp = 1.5.dp,
    containerColor: Color = EmPalette.White,
    shadowElevation: Dp = 3.dp
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = shadowElevation,
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}
