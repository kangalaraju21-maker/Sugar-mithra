package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.sahayam.EmPalette
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.locText

private val SupportWhatsAppGreen = Color(0xFF16A34A)

/**
 * Official VelaCare customer support contact actions for booking, payment, and app issues.
 */
object VelaCareSupport {
    const val PHONE_DISPLAY = "+91 94419 00505"
    const val PHONE_DIAL = "+919441900505"
    const val WHATSAPP_DIGITS = "919441900505"
    const val EMAIL = "knrtechgroup@gmail.com"

    fun callSupport(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE_DIAL"))
        runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(context, "Phone dialer unavailable: $PHONE_DISPLAY", Toast.LENGTH_SHORT).show()
        }
    }

    fun whatsappSupport(context: Context, issueTopic: String = "Booking / Payment") {
        val message = "Hello VelaCare Support,\nI need help with: $issueTopic\nPlease assist me."
        val uri = Uri.parse("https://wa.me/$WHATSAPP_DIGITS?text=${Uri.encode(message)}")
        val viewIntent = Intent(Intent.ACTION_VIEW, uri)
        runCatching { context.startActivity(viewIntent) }.onFailure {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "$message\nWhatsApp: $PHONE_DISPLAY")
            }
            runCatching { context.startActivity(Intent.createChooser(shareIntent, "Contact VelaCare Support")) }
                .onFailure {
                    Toast.makeText(context, "WhatsApp unavailable: $PHONE_DISPLAY", Toast.LENGTH_SHORT).show()
                }
        }
    }

    fun emailSupport(context: Context, issueTopic: String = "Booking / Payment Issue") {
        val subject = "VelaCare Support: $issueTopic"
        val body = "Hello VelaCare Support Team,\n\nI am facing an issue with: $issueTopic\n\nDetails:\n"
        val mailUri = Uri.parse(
            "mailto:$EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
        )
        val mailIntent = Intent(Intent.ACTION_SENDTO, mailUri)
        runCatching { context.startActivity(mailIntent) }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Email VelaCare Support")) }
                .onFailure {
                    Toast.makeText(context, "Email app unavailable: $EMAIL", Toast.LENGTH_SHORT).show()
                }
        }
    }
}

@Composable
fun VelaCareSupportCard(
    language: AppLanguage,
    issueTopic: String = "Booking / Payment Issue",
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmPalette.CardCream,
        border = BorderStroke(1.2.dp, EmPalette.Border),
        shadowElevation = if (compact) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("velacare_support_card")
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 11.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.Mint,
                    modifier = Modifier.size(if (compact) 34.dp else 40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = "VelaCare Support",
                        tint = EmPalette.Deep,
                        modifier = Modifier.padding(if (compact) 7.dp else 8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locText(
                            language,
                            en = "Booking & Payment Support",
                            te = "బుకింగ్ & పేమెంట్ సహాయం",
                            hi = "बुकिंग और पेमेंट सहायता",
                            ta = "முன்பதிவு & கட்டண உதவி",
                            kn = "ಬುಕಿಂಗ್ & ಪಾವತಿ ಸಹಾಯ"
                        ),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 13.sp else 14.5.sp,
                        color = EmPalette.Deep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = locText(
                            language,
                            en = "Need help with booking, slot or payment? Contact us:",
                            te = "బుకింగ్ లేదా పేమెంట్ సమస్య ఉంటే మమ్మల్ని సంప్రదించండి:",
                            hi = "बुकिंग या पेमेंट में समस्या हो तो हमसे संपर्क करें:",
                            ta = "முன்பதிவு அல்லது கட்டண உதவிக்கு தொடர்பு கொள்ளவும்:",
                            kn = "ಬುಕಿಂಗ್ ಅಥವಾ ಪಾವತಿ ಸಹಾಯಕ್ಕೆ ನಮ್ಮನ್ನು ಸಂಪರ್ಕಿಸಿ:"
                        ),
                        fontFamily = fontFamily,
                        fontSize = if (compact) 11.sp else 12.sp,
                        color = EmPalette.Muted
                    )
                }
            }

            // Visible contact details strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmPalette.White, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "📞 ${VelaCareSupport.PHONE_DISPLAY}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = EmPalette.Deep
                )
                Text(
                    text = "✉️ ${VelaCareSupport.EMAIL}",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = EmPalette.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action row: Call + WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { VelaCareSupport.callSupport(context) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmPalette.Primary,
                        contentColor = EmPalette.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("support_call_button")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = locText(language, "Call", "కాల్", "कॉल", "அழை", "ಕರೆ"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { VelaCareSupport.whatsappSupport(context, issueTopic) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SupportWhatsAppGreen,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("support_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }

            // Email button
            OutlinedButton(
                onClick = { VelaCareSupport.emailSupport(context, issueTopic) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, EmPalette.Deep.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = EmPalette.White,
                    contentColor = EmPalette.Deep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("support_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = locText(
                        language,
                        en = "Email Support (${VelaCareSupport.EMAIL})",
                        te = "ఈమెయిల్ చేయండి (${VelaCareSupport.EMAIL})",
                        hi = "ईमेल करें (${VelaCareSupport.EMAIL})",
                        ta = "மின்னஞ்சல் (${VelaCareSupport.EMAIL})",
                        kn = "ಇಮೇಲ್ (${VelaCareSupport.EMAIL})"
                    ),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
