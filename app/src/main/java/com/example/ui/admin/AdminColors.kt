package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.BookingStatus
import com.example.firebase.PartnerStatus
import com.example.firebase.PartnerType
import com.example.ui.theme.JakartaFont

/**
 * Strict Admin Panel color tokens per specification:
 * Dark green #0B4D2E, Cream #FFFDF0, Orange #F97316, White #FFFFFF.
 * [RejectRed] is reserved exclusively for the Reject button outline and label.
 */
object AdminPalette {
    val DarkGreen = Color(0xFF0B4D2E)
    val Cream = Color(0xFFFFFDF0)
    val Orange = Color(0xFFF97316)
    val White = Color(0xFFFFFFFF)
    val RejectRed = Color(0xFFDC2626)

    // Alpha derivatives strictly from the 4 palette colors
    val DarkGreenMuted = DarkGreen.copy(alpha = 0.72f)
    val DarkGreenSoft = DarkGreen.copy(alpha = 0.08f)
    val DarkGreenTint = DarkGreen.copy(alpha = 0.13f)
    val Border = DarkGreen.copy(alpha = 0.14f)
    val OrangeSoft = Orange.copy(alpha = 0.12f)
    val OrangeBorder = Orange.copy(alpha = 0.35f)
    val WhiteMuted = White.copy(alpha = 0.80f)
    val WhiteSoft = White.copy(alpha = 0.14f)
    val RejectSoft = RejectRed.copy(alpha = 0.08f)
}

fun adminTextStyle(
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = AdminPalette.DarkGreen,
    lineHeight: TextUnit = fontSize * 1.32f,
    letterSpacing: TextUnit = 0.sp,
    textAlign: TextAlign = TextAlign.Unspecified
): TextStyle = TextStyle(
    fontFamily = JakartaFont,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    color = color,
    textAlign = textAlign,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

@Composable
fun AdminPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier
    ) {
        Text(
            text = text,
            style = adminTextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                letterSpacing = 0.2.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PartnerTypeBadge(partnerType: PartnerType, modifier: Modifier = Modifier) {
    val label = when (partnerType) {
        PartnerType.DOCTOR -> "Doctor"
        PartnerType.MEDICAL_STORE -> "Medical Store"
        PartnerType.DIAGNOSTIC_CENTER -> "Diagnostic Center"
    }
    val (bg, fg, border) = when (partnerType) {
        PartnerType.DOCTOR -> Triple(AdminPalette.DarkGreenSoft, AdminPalette.DarkGreen, AdminPalette.Border)
        PartnerType.MEDICAL_STORE -> Triple(AdminPalette.OrangeSoft, AdminPalette.Orange, AdminPalette.OrangeBorder)
        PartnerType.DIAGNOSTIC_CENTER -> Triple(AdminPalette.DarkGreenTint, AdminPalette.DarkGreen, AdminPalette.Border)
    }
    AdminPillBadge(text = label, containerColor = bg, contentColor = fg, borderColor = border, modifier = modifier)
}

@Composable
fun PartnerStatusBadge(status: PartnerStatus, modifier: Modifier = Modifier) {
    val (bg, fg, border) = when (status) {
        PartnerStatus.APPROVED -> Triple(AdminPalette.DarkGreen, AdminPalette.White, null)
        PartnerStatus.PENDING -> Triple(AdminPalette.OrangeSoft, AdminPalette.Orange, AdminPalette.OrangeBorder)
        PartnerStatus.REJECTED -> Triple(AdminPalette.RejectSoft, AdminPalette.RejectRed, AdminPalette.RejectRed.copy(alpha = 0.4f))
        PartnerStatus.DISABLED -> Triple(AdminPalette.DarkGreenSoft, AdminPalette.DarkGreenMuted, AdminPalette.Border)
    }
    AdminPillBadge(text = status.rawValue, containerColor = bg, contentColor = fg, borderColor = border, modifier = modifier)
}

@Composable
fun BookingStatusBadge(status: BookingStatus, modifier: Modifier = Modifier) {
    val (bg, fg, border) = when (status) {
        BookingStatus.COMPLETED -> Triple(AdminPalette.DarkGreen, AdminPalette.White, null)
        BookingStatus.CONFIRMED -> Triple(AdminPalette.DarkGreenTint, AdminPalette.DarkGreen, AdminPalette.Border)
        BookingStatus.PENDING -> Triple(AdminPalette.OrangeSoft, AdminPalette.Orange, AdminPalette.OrangeBorder)
        BookingStatus.CANCELLED -> Triple(AdminPalette.RejectSoft, AdminPalette.RejectRed, AdminPalette.RejectRed.copy(alpha = 0.35f))
    }
    AdminPillBadge(text = status.rawValue, containerColor = bg, contentColor = fg, borderColor = border, modifier = modifier)
}
