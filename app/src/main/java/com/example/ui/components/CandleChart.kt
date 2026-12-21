package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CandleYellow
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.BadgeLevel
import kotlin.math.abs

data class CandlePoint(
    val label: String,
    val low: Float,
    val high: Float,
    val bodyLow: Float,
    val bodyHigh: Float,
    val valueText: String,
    val level: BadgeLevel
)

@Composable
fun CandleColorLegend(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("candle_color_legend"),
        shape = RoundedCornerShape(14.dp),
        color = WarmPaperBg,
        border = BorderStroke(1.5.dp, BorderStone)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(
                fillColor = MedGreen,
                borderColor = MedGreenDark,
                bgTint = MedGreenTint,
                textTe = "ఆకుపచ్చ మంచిది",
                textEn = "Good"
            )
            LegendItem(
                fillColor = CandleYellow,
                borderColor = CautionAmber,
                bgTint = CautionAmberTint,
                textTe = "పసుపు జాగ్రత్త",
                textEn = "Watch"
            )
            LegendItem(
                fillColor = EmergencyCrimson,
                borderColor = SugarRedDark,
                bgTint = SugarRedTint,
                textTe = "ఎరుపు ప్రమాదం",
                textEn = "Danger"
            )
        }
    }
}

@Composable
private fun LegendItem(
    fillColor: Color,
    borderColor: Color,
    bgTint: Color,
    textTe: String,
    textEn: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgTint)
            .border(1.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(fillColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column {
            Text(
                text = textTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                color = InkPrimary
            )
            Text(
                text = textEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = InkSecondary
            )
        }
    }
}

@Composable
fun CandleStickChart(
    candles: List<CandlePoint>,
    minY: Float,
    maxY: Float,
    thresholdLines: List<Pair<Float, Color>> = emptyList(),
    testTag: String = "candle_stick_chart",
    modifier: Modifier = Modifier
) {
    val span = (maxY - minY).coerceAtLeast(1f)
    val slotWidthDp = 56.dp
    val needsScroll = candles.size > 6
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WarmPaperBg)
            .border(1.5.dp, BorderStone, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp)
            .testTag(testTag)
    ) {
        val rowModifier = if (needsScroll) {
            Modifier.horizontalScroll(scrollState)
        } else {
            Modifier.fillMaxWidth()
        }

        Row(
            modifier = rowModifier,
            horizontalArrangement = if (needsScroll) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly
        ) {
            if (!needsScroll) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CandleCanvasBody(
                        candles = candles,
                        minY = minY,
                        span = span,
                        thresholdLines = thresholdLines,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            } else {
                CandleCanvasBody(
                    candles = candles,
                    minY = minY,
                    span = span,
                    thresholdLines = thresholdLines,
                    modifier = Modifier
                        .width(slotWidthDp * candles.size)
                        .height(190.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Value & Date labels aligned directly beneath each candle
        Row(
            modifier = if (needsScroll) Modifier.horizontalScroll(scrollState) else Modifier.fillMaxWidth(),
            horizontalArrangement = if (needsScroll) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly
        ) {
            candles.forEach { candle ->
                val textColor = when (candle.level) {
                    BadgeLevel.OK -> MedGreenDark
                    BadgeLevel.CAUTION -> CautionAmber
                    BadgeLevel.DANGER -> SugarRedDark
                }
                Column(
                    modifier = if (needsScroll) Modifier.width(slotWidthDp) else Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = candle.valueText,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = candle.label,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CandleCanvasBody(
    candles: List<CandlePoint>,
    minY: Float,
    span: Float,
    thresholdLines: List<Pair<Float, Color>>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val topPad = 14f
        val bottomPad = 14f
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

        fun yFor(v: Float): Float {
            val clamped = v.coerceIn(minY, minY + span)
            return topPad + chartH - ((clamped - minY) / span) * chartH
        }

        // Subtle horizontal guide lines
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        for (step in 0..3) {
            val frac = step / 3f
            val y = topPad + chartH * frac
            drawLine(
                color = BorderStone.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f
            )
        }

        // Safety threshold dashed lines
        thresholdLines.forEach { (value, color) ->
            if (value >= minY && value <= minY + span) {
                val y = yFor(value)
                drawLine(
                    color = color.copy(alpha = 0.65f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2.5f,
                    pathEffect = dash
                )
            }
        }

        if (candles.isEmpty()) return@Canvas

        val slotW = size.width / candles.size.toFloat()
        val bodyW = (slotW * 0.52f).coerceIn(18f, 52f)
        val minBodyH = 18f

        candles.forEachIndexed { idx, c ->
            val cx = slotW * idx + slotW / 2f
            val (fillColor, strokeColor) = when (c.level) {
                BadgeLevel.OK -> MedGreen to MedGreenDark
                BadgeLevel.CAUTION -> CandleYellow to CautionAmber
                BadgeLevel.DANGER -> EmergencyCrimson to SugarRedDark
            }

            // Vertical wick (High -> Low)
            val yHigh = yFor(c.high)
            val yLow = yFor(c.low)
            drawLine(
                color = strokeColor,
                start = Offset(cx, yHigh),
                end = Offset(cx, yLow),
                strokeWidth = 4.5f
            )

            // Horizontal wick caps for candlestick clarity
            val capHalf = bodyW * 0.28f
            if (abs(yLow - yHigh) > 4f) {
                drawLine(strokeColor, Offset(cx - capHalf, yHigh), Offset(cx + capHalf, yHigh), strokeWidth = 3f)
                drawLine(strokeColor, Offset(cx - capHalf, yLow), Offset(cx + capHalf, yLow), strokeWidth = 3f)
            }

            // Rounded candle body
            var yBodyTop = yFor(c.bodyHigh)
            var yBodyBot = yFor(c.bodyLow)
            if (yBodyBot - yBodyTop < minBodyH) {
                val mid = (yBodyTop + yBodyBot) / 2f
                yBodyTop = (mid - minBodyH / 2f).coerceAtLeast(topPad)
                yBodyBot = (yBodyTop + minBodyH).coerceAtMost(size.height - bottomPad)
            }

            val topLeft = Offset(cx - bodyW / 2f, yBodyTop)
            val bodySize = Size(bodyW, (yBodyBot - yBodyTop).coerceAtLeast(minBodyH))
            drawRoundRect(
                color = fillColor,
                topLeft = topLeft,
                size = bodySize,
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = topLeft,
                size = bodySize,
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3f)
            )
        }
    }
}
