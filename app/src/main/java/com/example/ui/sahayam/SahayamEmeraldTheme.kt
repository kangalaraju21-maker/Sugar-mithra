package com.example.ui.sahayam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont

// Strict single-family Emerald Green Corporate Premium Palette (EXACT user spec)
object EmPalette {
    val Deep = Color(0xFF0B4F4A)           // --header start / --text-green
    val Primary = Color(0xFF0F766E)        // --header end / --button-green
    val ButtonDeep = Color(0xFF0B5C4D)     // --button-deep
    val Mint = Color(0xFFD2EFE7)           // --card-mint (boosted clearly above white)
    val MintBg = Color(0xFFEEF7F3)         // --bg
    val PillMint = Color(0xFFBCE6D9)       // --pill-mint
    val IconCircle = Color(0xFFC6EAE0)     // --icon-circle
    val White = Color(0xFFFFFFFF)          // --card-white
    val Ink = Color(0xFF0F172A)            // --text
    val Muted = Color(0xFF64748B)          // --grey
    val Border = Color(0xFF9FD7C6)         // --border-mint
    // Danger Card: Blood & Call 108 only
    val AlertRed = Color(0xFFDC2626)       // --red
    val AlertTint = Color(0xFFFFF0F0)      // --card-red-light
    // Warning Card: Doctor advice disclaimer only
    val WarnYellowTint = Color(0xFFFFF6D6) // --card-yellow-light

    val HeaderGradient: Brush
        get() = Brush.linearGradient(colors = listOf(Deep, Primary))
}

enum class SahayamTab {
    HOME, MEDICINE, ADD, REPORTS, PROFILE
}

/** Telugu big bold on top, smaller English underneath. */
@Composable
fun BilingualLabel(
    te: String,
    en: String,
    teSize: TextUnit = 18.sp,
    enSize: TextUnit = 12.5.sp,
    teColor: Color = EmPalette.Ink,
    enColor: Color = EmPalette.Muted,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    textAlign: TextAlign = TextAlign.Start,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(
            text = te,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = teSize,
            lineHeight = teSize * 1.25f,
            color = teColor,
            textAlign = textAlign,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = en,
            fontFamily = JakartaFont,
            fontWeight = FontWeight.Medium,
            fontSize = enSize,
            lineHeight = enSize * 1.25f,
            color = enColor,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Card Type 1: Pedda Main Card — White #FFFFFF, radius 24dp, shadow 8dp, border 1dp #E6F4F1 */
@Composable
fun EmeraldCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = EmPalette.White,
    borderColor: Color = EmPalette.Mint,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(cornerRadius),
            color = backgroundColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation,
            modifier = modifier
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = backgroundColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation,
            modifier = modifier
        ) {
            Column(content = content)
        }
    }
}

/** Card Type 2: Chinna Info Card — Mint #E6F4F1, radius 18dp, border 1dp #CDE8DD */
@Composable
fun EmeraldMintInfoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    EmeraldCard(
        modifier = modifier,
        backgroundColor = EmPalette.Mint,
        borderColor = EmPalette.Border,
        borderWidth = 1.dp,
        cornerRadius = cornerRadius,
        elevation = 0.dp,
        onClick = onClick,
        content = content
    )
}

/** Card Type 4: Icon Circle — #E0F2EC circle with #0F766E icon */
@Composable
fun EmeraldIconCircle(
    icon: ImageVector,
    contentDescription: String? = null,
    circleSize: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = EmPalette.IconCircle,
        modifier = modifier.size(circleSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = EmPalette.Primary,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** Card Type 6: Warning Card — Light Yellow #FFF6D6 (Doctor advice disclaimer only) */
@Composable
fun EmeraldWarningCard(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.WarnYellowTint,
        border = BorderStroke(1.dp, EmPalette.Border.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = EmPalette.Ink,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

/** Card Type 3: Pill / Badge — Mint #D9EFE6, radius 999dp, text #0B4F4A */
@Composable
fun EmeraldStatusPill(
    label: String,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isWarning) EmPalette.AlertTint else EmPalette.PillMint,
        border = BorderStroke(1.dp, if (isWarning) EmPalette.AlertRed.copy(alpha = 0.45f) else EmPalette.Border),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontFamily = JakartaFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (isWarning) EmPalette.AlertRed else EmPalette.Deep,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Crisp emerald circle logo with white heart + medical plus icon. */
@Composable
fun SahayamEmLogo(
    size: Dp = 44.dp,
    inverted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = if (inverted) EmPalette.White else EmPalette.Primary
    val heartColor = if (inverted) EmPalette.Primary else EmPalette.White
    val plusColor = if (inverted) EmPalette.White else EmPalette.Primary
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height
            val heart = Path().apply {
                moveTo(w * 0.50f, h * 0.88f)
                cubicTo(w * 0.14f, h * 0.64f, w * 0.04f, h * 0.40f, w * 0.18f, h * 0.22f)
                cubicTo(w * 0.30f, h * 0.08f, w * 0.46f, h * 0.14f, w * 0.50f, h * 0.28f)
                cubicTo(w * 0.54f, h * 0.14f, w * 0.70f, h * 0.08f, w * 0.82f, h * 0.22f)
                cubicTo(w * 0.96f, h * 0.40f, w * 0.86f, h * 0.64f, w * 0.50f, h * 0.88f)
                close()
            }
            drawPath(heart, color = heartColor)
            val cx = w * 0.50f
            val cy = h * 0.48f
            val arm = w * 0.17f
            val sw = w * 0.12f
            drawLine(plusColor, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(plusColor, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

/** Smooth Emerald Canvas Line Chart supporting 1 or 2 series (e.g. Sugar, or BP Systolic + Diastolic). */
@Composable
fun EmeraldTrendChart(
    primaryValues: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    secondaryValues: List<Float>? = null,
    height: Dp = 150.dp
) {
    val hasData = primaryValues.isNotEmpty()
    Column(modifier = modifier) {
        if (!hasData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ఇంకా రీడింగ్స్ లేవు / No readings yet",
                    fontFamily = NotoTeluguFont,
                    fontSize = 14.sp,
                    color = EmPalette.Muted
                )
            }
            return@Column
        }

        val allValues = buildList {
            addAll(primaryValues)
            if (secondaryValues != null) addAll(secondaryValues)
        }
        val minVal = (allValues.minOrNull() ?: 60f) - 10f
        val maxVal = (allValues.maxOrNull() ?: 160f) + 10f
        val range = (maxVal - minVal).coerceAtLeast(10f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                val w = size.width
                val h = size.height

                // Horizontal faint grid lines
                for (g in 0..3) {
                    val y = h * (g / 3f)
                    drawLine(
                        color = EmPalette.Border.copy(alpha = 0.75f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.5f
                    )
                }

                fun mapPoints(vals: List<Float>): List<Offset> {
                    if (vals.size == 1) {
                        val y = h - ((vals[0] - minVal) / range) * h
                        return listOf(Offset(w / 2f, y))
                    }
                    return vals.mapIndexed { idx, v ->
                        val x = (idx.toFloat() / (vals.size - 1).coerceAtLeast(1)) * w
                        val y = h - ((v - minVal) / range) * h
                        Offset(x, y)
                    }
                }

                val pts1 = mapPoints(primaryValues)
                if (pts1.size > 1) {
                    val linePath = Path().apply {
                        moveTo(pts1.first().x, pts1.first().y)
                        for (i in 1 until pts1.size) {
                            val prev = pts1[i - 1]
                            val curr = pts1[i]
                            val cx = (prev.x + curr.x) / 2f
                            cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(pts1.last().x, h)
                        lineTo(pts1.first().x, h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                EmPalette.Primary.copy(alpha = 0.24f),
                                EmPalette.Mint.copy(alpha = 0.02f)
                            )
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = EmPalette.Primary,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                pts1.forEach { p ->
                    drawCircle(EmPalette.White, radius = 10f, center = p)
                    drawCircle(EmPalette.Deep, radius = 6.5f, center = p)
                }

                if (!secondaryValues.isNullOrEmpty()) {
                    val pts2 = mapPoints(secondaryValues)
                    if (pts2.size > 1) {
                        val line2 = Path().apply {
                            moveTo(pts2.first().x, pts2.first().y)
                            for (i in 1 until pts2.size) {
                                val prev = pts2[i - 1]
                                val curr = pts2[i]
                                val cx = (prev.x + curr.x) / 2f
                                cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                            }
                        }
                        drawPath(
                            path = line2,
                            color = EmPalette.Deep.copy(alpha = 0.55f),
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    pts2.forEach { p ->
                        drawCircle(EmPalette.White, radius = 8f, center = p)
                        drawCircle(EmPalette.Primary.copy(alpha = 0.7f), radius = 5f, center = p)
                    }
                }
            }
        }

        if (labels.isNotEmpty()) {
            val step = (labels.size / 6).coerceAtLeast(1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.filterIndexed { idx, _ ->
                    idx == 0 || idx == labels.lastIndex || idx % step == 0
                }.take(7).forEach { lbl ->
                    Text(
                        text = lbl,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = EmPalette.Muted
                    )
                }
            }
        }
    }
}

/** Persistent Bottom Navigation Bar: Home | Medicine | BIG + Add | Reports | Profile */
@Composable
fun EmeraldBottomNav(
    activeTab: SahayamTab,
    onSelectTab: (SahayamTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // White Bottom Bar
        Surface(
            color = EmPalette.White,
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, EmPalette.Border),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .testTag("emerald_bottom_nav")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    icon = Icons.Rounded.Home,
                    labelTe = "హోమ్",
                    labelEn = "Home",
                    selected = activeTab == SahayamTab.HOME,
                    testTag = "nav_home",
                    onClick = { onSelectTab(SahayamTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    icon = Icons.Rounded.Medication,
                    labelTe = "మందులు",
                    labelEn = "Meds",
                    selected = activeTab == SahayamTab.MEDICINE,
                    testTag = "nav_medicine",
                    onClick = { onSelectTab(SahayamTab.MEDICINE) },
                    modifier = Modifier.weight(1f)
                )

                // Spacer reserving space for the elevated center + Add button
                Spacer(modifier = Modifier.width(68.dp))

                BottomNavItem(
                    icon = Icons.Rounded.Assessment,
                    labelTe = "రిపోర్ట్స్",
                    labelEn = "Reports",
                    selected = activeTab == SahayamTab.REPORTS,
                    testTag = "nav_reports",
                    onClick = { onSelectTab(SahayamTab.REPORTS) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    icon = Icons.Rounded.Person,
                    labelTe = "ప్రొఫైల్",
                    labelEn = "Profile",
                    selected = activeTab == SahayamTab.PROFILE,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(SahayamTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Elevated Center BIG + Add Button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-22).dp)
        ) {
            Surface(
                onClick = { onSelectTab(SahayamTab.ADD) },
                shape = CircleShape,
                color = if (activeTab == SahayamTab.ADD) EmPalette.Deep else EmPalette.Primary,
                border = BorderStroke(4.dp, EmPalette.White),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(64.dp)
                    .testTag("nav_add_center_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Reading",
                        tint = EmPalette.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Add",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (activeTab == SahayamTab.ADD) EmPalette.Deep else EmPalette.Primary
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    labelTe: String,
    labelEn: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) EmPalette.Primary else EmPalette.Muted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) EmPalette.Mint else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelEn,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = labelTe,
            fontFamily = NotoTeluguFont,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            color = tint,
            maxLines = 1
        )
    }
}
