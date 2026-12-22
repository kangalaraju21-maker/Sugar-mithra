package com.example.ui.sahayam

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.loc

// Locked VelaCare Color Theme (EXACT user spec — no bright teal/blue)
object EmPalette {
    val Deep = Color(0xFF0B3D2E)           // Dark Green
    val Primary = Color(0xFF0B3D2E)        // Dark Green
    val ButtonDeep = Color(0xFFF97316)     // Orange Button
    val Orange = Color(0xFFF97316)         // Orange Button
    val MintBg = Color(0xFFFFF8E7)         // Cream Background (ALL cream screens)
    val White = Color(0xFFFFFFFF)          // Crisp white cards & bottom nav
    val Mint = Color(0xFFDCFCE7)           // Light Green (Sugar card & mint highlights)
    val CardCream = Color(0xFFFEF3C7)      // Soft Light Yellow (BP card & active tint)
    val CardPeach = Color(0xFFFFEDD5)      // Soft warm orange-cream accent
    val PillMint = Color(0xFFDCFCE7)       // Light Green pill
    val IconCircle = Color(0xFFFEF3C7)     // Soft warm yellow icon circle
    val IconYellow = Color(0xFFFEF3C7)     // Soft warm yellow
    val Ink = Color(0xFF1A2E1F)            // Dark Text
    val Muted = Color(0xFF4B5E52)          // Soft muted dark-green text
    val Border = Color(0xFFE8DFC8)         // Soft warm cream border
    // Danger / Emergency ONLY: Blood & Call 108
    val AlertRed = Color(0xFFDC2626)
    val AlertTint = Color(0xFFFFE1E1)
    // Disclaimer / Note
    val WarnYellowTint = Color(0xFFFEF3C7)

    val HeaderGradient: Brush
        get() = Brush.linearGradient(colors = listOf(Deep, Deep))
}

enum class SahayamTab {
    HOME, MEDICINE, ADD, REPORTS, PROFILE
}

/**
 * Pure single-language heading helper (no mixed Telugu + English!).
 * Automatically renders ONLY `en` when English is active and ONLY `te` when Telugu is active.
 */
@Composable
fun BilingualLabel(
    te: String,
    en: String,
    teSize: TextUnit = 18.sp,
    enSize: TextUnit = 12.5.sp,
    teColor: Color = EmPalette.Deep,
    enColor: Color = EmPalette.Muted,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    textAlign: TextAlign = TextAlign.Start,
    modifier: Modifier = Modifier
) {
    val lang = LocalSahayamLang.current
    val primaryText = when (lang) {
        AppLanguage.TE -> te
        else -> en
    }
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(
            text = primaryText,
            fontFamily = if (lang == AppLanguage.TE) NotoTeluguFont else JakartaFont,
            fontWeight = FontWeight.Bold,
            fontSize = teSize,
            lineHeight = teSize * 1.25f,
            color = teColor,
            textAlign = textAlign,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Pedda Main Card — White #FFFFFF, radius 24dp, soft shadow, border #EDE6C8 */
@Composable
fun EmeraldCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = EmPalette.White,
    borderColor: Color = EmPalette.Border,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 5.dp,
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

/** Chinna Info Card — Mint #D9F2DF */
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

/** Chinna Info Card — Cream #FFF8D6 */
@Composable
fun EmeraldCreamInfoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    EmeraldCard(
        modifier = modifier,
        backgroundColor = EmPalette.CardCream,
        borderColor = EmPalette.Border,
        borderWidth = 1.dp,
        cornerRadius = cornerRadius,
        elevation = 0.dp,
        onClick = onClick,
        content = content
    )
}

/** Chinna Info Card — Peach #FFE8D1 */
@Composable
fun EmeraldPeachInfoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    EmeraldCard(
        modifier = modifier,
        backgroundColor = EmPalette.CardPeach,
        borderColor = EmPalette.Border,
        borderWidth = 1.dp,
        cornerRadius = cornerRadius,
        elevation = 0.dp,
        onClick = onClick,
        content = content
    )
}

/** Icon Circle — #FFF3C4 or #D9F2DF circle with Deep Green #14532D icon */
@Composable
fun EmeraldIconCircle(
    icon: ImageVector,
    contentDescription: String? = null,
    circleSize: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    bgColor: Color = EmPalette.IconYellow,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = modifier.size(circleSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = EmPalette.Deep,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** Warning / Disclaimer Card — Cream #FFF8D6 */
@Composable
fun EmeraldWarningCard(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmPalette.WarnYellowTint,
        border = BorderStroke(1.dp, EmPalette.Border),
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

/** Pill / Badge — Mint #D9EFEF / Cream #FFF8D6, Deep Green #14532D text */
@Composable
fun EmeraldStatusPill(
    label: String,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isWarning) EmPalette.AlertTint else EmPalette.Mint,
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

/**
 * Official VelaCare Logo:
 * Cream rounded square (#FFF8E7), dark green (#0B3D2E) bold V letter,
 * orange (#F97316) heartbeat line inside V, small orange droplet,
 * and light green (#DCFCE7) leaf at bottom left of V.
 */
@Composable
fun VelaCareLogo(
    size: Dp = 44.dp,
    showBorder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.24f
    Surface(
        shape = RoundedCornerShape(corner),
        color = EmPalette.MintBg,
        border = if (showBorder) BorderStroke(1.2.dp, EmPalette.Border) else null,
        shadowElevation = if (size >= 72.dp) 10.dp else 2.dp,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.10f)) {
            val w = this.size.width
            val h = this.size.height

            // 1. Light green leaf at bottom left of V
            val leaf = Path().apply {
                moveTo(w * 0.34f, h * 0.85f)
                cubicTo(w * 0.10f, h * 0.84f, w * 0.04f, h * 0.67f, w * 0.10f, h * 0.56f)
                cubicTo(w * 0.23f, h * 0.59f, w * 0.35f, h * 0.70f, w * 0.34f, h * 0.85f)
                close()
            }
            drawPath(leaf, color = Color(0xFFDCFCE7))
            drawPath(
                leaf,
                color = EmPalette.Deep.copy(alpha = 0.35f),
                style = Stroke(width = (w * 0.022f).coerceAtLeast(1f))
            )
            // Tiny leaf vein
            drawLine(
                color = EmPalette.Deep.copy(alpha = 0.45f),
                start = Offset(w * 0.32f, h * 0.83f),
                end = Offset(w * 0.16f, h * 0.64f),
                strokeWidth = (w * 0.020f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )

            // 2. Bold Dark Green "V"
            val vPath = Path().apply {
                moveTo(w * 0.16f, h * 0.16f)
                lineTo(w * 0.34f, h * 0.16f)
                lineTo(w * 0.50f, h * 0.64f)
                lineTo(w * 0.66f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.16f)
                lineTo(w * 0.58f, h * 0.86f)
                lineTo(w * 0.42f, h * 0.86f)
                close()
            }
            drawPath(vPath, color = EmPalette.Deep)

            // 3. Small orange droplet inside/beside upper-right of V
            val drop = Path().apply {
                moveTo(w * 0.80f, h * 0.22f)
                cubicTo(w * 0.80f, h * 0.22f, w * 0.90f, h * 0.34f, w * 0.90f, h * 0.40f)
                cubicTo(w * 0.90f, h * 0.46f, w * 0.855f, h * 0.50f, w * 0.80f, h * 0.50f)
                cubicTo(w * 0.745f, h * 0.50f, w * 0.70f, h * 0.46f, w * 0.70f, h * 0.40f)
                cubicTo(w * 0.70f, h * 0.34f, w * 0.80f, h * 0.22f, w * 0.80f, h * 0.22f)
                close()
            }
            drawPath(drop, color = EmPalette.Orange)

            // 4. Cream backing stroke + Orange heartbeat ECG line inside V
            val ecg = Path().apply {
                moveTo(w * 0.08f, h * 0.56f)
                lineTo(w * 0.31f, h * 0.56f)
                lineTo(w * 0.38f, h * 0.43f)
                lineTo(w * 0.46f, h * 0.69f)
                lineTo(w * 0.54f, h * 0.34f)
                lineTo(w * 0.61f, h * 0.62f)
                lineTo(w * 0.67f, h * 0.56f)
                lineTo(w * 0.90f, h * 0.56f)
            }
            drawPath(
                path = ecg,
                color = EmPalette.MintBg,
                style = Stroke(width = (w * 0.105f).coerceAtLeast(3f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = ecg,
                color = EmPalette.Orange,
                style = Stroke(width = (w * 0.056f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/** VelaCare wordmark with the last 'e' highlighted in Orange (#F97316). */
@Composable
fun VelaCareWordmark(
    fontSize: TextUnit = 36.sp,
    onDark: Boolean = true,
    modifier: Modifier = Modifier
) {
    val mainColor = if (onDark) EmPalette.MintBg else EmPalette.Deep
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "VelaCar",
            fontFamily = JakartaFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = (-0.5).sp,
            color = mainColor
        )
        Text(
            text = "e",
            fontFamily = JakartaFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = (-0.5).sp,
            color = EmPalette.Orange
        )
    }
}

/** Backward-compatible alias delegating to the official VelaCareLogo. */
@Composable
fun SahayamEmLogo(
    size: Dp = 44.dp,
    inverted: Boolean = false,
    modifier: Modifier = Modifier
) {
    VelaCareLogo(size = size, showBorder = !inverted, modifier = modifier)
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
                    text = loc(
                        en = "No readings yet",
                        te = "ఇంకా రీడింగ్స్ లేవు",
                        hi = "अभी कोई रीडिंग नहीं है",
                        ta = "இன்னும் அளவீடுகள் இல்லை",
                        kn = "ಇನ್ನೂ ಯಾವುದೇ ರೀಡಿಂಗ್‌ಗಳಿಲ್ಲ"
                    ),
                    fontFamily = if (LocalSahayamLang.current == AppLanguage.EN) JakartaFont else NotoTeluguFont,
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
                pts1.forEachIndexed { idx, p ->
                    val isLast = idx == pts1.lastIndex
                    drawCircle(EmPalette.White, radius = if (isLast) 12f else 9.5f, center = p)
                    drawCircle(if (isLast) EmPalette.Orange else EmPalette.Deep, radius = if (isLast) 7.5f else 6f, center = p)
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
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Mint Bottom Bar (#DCFCE7) extending seamlessly under system gesture/nav bar
        Surface(
            color = EmPalette.Mint,
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, EmPalette.Deep.copy(alpha = 0.14f)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("emerald_bottom_nav")
        ) {
            val s = LocalSahayamStrings.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .heightIn(min = 78.dp)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    icon = Icons.Rounded.Home,
                    imageRes = R.drawable.img_home_nav_icon_1797933564020,
                    label = s.navHome,
                    selected = activeTab == SahayamTab.HOME,
                    testTag = "nav_home",
                    onClick = { onSelectTab(SahayamTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    icon = Icons.Rounded.Medication,
                    imageRes = R.drawable.img_meds_icon_1797827056334,
                    label = s.navMeds,
                    selected = activeTab == SahayamTab.MEDICINE,
                    testTag = "nav_medicine",
                    onClick = { onSelectTab(SahayamTab.MEDICINE) },
                    modifier = Modifier.weight(1f)
                )

                // Spacer reserving space for the elevated center + Add button
                Spacer(modifier = Modifier.width(68.dp))

                BottomNavItem(
                    icon = Icons.Rounded.Assessment,
                    imageRes = R.drawable.img_graph_icon_1797827056585,
                    label = s.navReports,
                    selected = activeTab == SahayamTab.REPORTS,
                    testTag = "nav_reports",
                    onClick = { onSelectTab(SahayamTab.REPORTS) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    icon = Icons.Rounded.Person,
                    imageRes = R.drawable.img_elder_avatar_1797827054360,
                    label = s.navProfile,
                    selected = activeTab == SahayamTab.PROFILE,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(SahayamTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
            }
        }

        val s = LocalSahayamStrings.current
        // Elevated Center BIG + Add Button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .offset(y = (-22).dp)
        ) {
            Surface(
                onClick = { onSelectTab(SahayamTab.ADD) },
                shape = CircleShape,
                color = EmPalette.Orange,
                border = BorderStroke(4.dp, EmPalette.White),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(64.dp)
                    .testTag("nav_add_center_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = s.navAdd,
                        tint = EmPalette.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = s.navAdd,
                fontFamily = if (LocalSahayamLang.current == AppLanguage.EN) JakartaFont else NotoTeluguFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.2.sp,
                color = EmPalette.Deep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = androidx.compose.ui.text.TextStyle(
                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = true)
                )
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int? = null
) {
    val labelColor = if (selected) EmPalette.Ink else EmPalette.Deep
    val isEnglish = LocalSahayamLang.current == AppLanguage.EN
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
            .testTag(testTag)
    ) {
        if (imageRes != null) {
            Surface(
                shape = CircleShape,
                color = if (selected) EmPalette.CardCream else EmPalette.MintBg,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) EmPalette.Orange else EmPalette.Border
                ),
                shadowElevation = if (selected) 3.dp else 0.dp,
                modifier = Modifier.size(32.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .alpha(if (selected) 1f else 0.85f)
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) EmPalette.CardCream else Color.Transparent)
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) EmPalette.Orange else EmPalette.Deep,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = if (isEnglish) JakartaFont else NotoTeluguFont,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = androidx.compose.ui.text.TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = true)
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 20.dp else 0.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) EmPalette.Orange else Color.Transparent)
        )
    }
}
