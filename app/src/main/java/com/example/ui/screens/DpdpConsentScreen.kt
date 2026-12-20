package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderStone
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg

@Composable
fun DpdpConsentScreen(
    onAgree: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("dpdp_consent_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MedGreen.copy(alpha = 0.14f),
                border = BorderStroke(2.dp, MedGreen),
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = "Privacy Security",
                        tint = MedGreenDark,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Text(
                text = "సహాయం / Sahayam",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "గోప్యత అనుమతి / DPDP Privacy Consent",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 29.sp,
                color = MedGreenDark,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(2.dp, BorderStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ConsentBullet(
                        icon = Icons.Rounded.Lock,
                        te = "మీ షుగర్, బీపీ, మందుల వివరాలు అన్నీ మీ ఫోన్ లోనే భద్రంగా ఉంటాయి.",
                        en = "All your Sugar, BP, and Medicine records stay strictly on your phone."
                    )
                    ConsentBullet(
                        icon = Icons.Rounded.PrivacyTip,
                        te = "మీ డేటా మీ అనుమతి లేకుండా ఎవరికీ పంపము. ఇంటర్నెట్ అవసరం లేదు.",
                        en = "We do not share your data without your permission. Works 100% offline."
                    )
                    ConsentBullet(
                        icon = Icons.Rounded.CheckCircle,
                        te = "ఇది డాక్టర్ సలహాకు ప్రత్యామ్నాయం కాదు. అత్యవసరంలో వెంటనే ఆసుపత్రికి వెళ్లండి.",
                        en = "Not a substitute for doctor advice. Go to hospital immediately in emergencies."
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftCreamSurface,
                border = BorderStroke(1.5.dp, BorderStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "సెట్టింగ్స్‌లో ఎప్పుడైనా మీ డేటాను డౌన్‌లోడ్ చేసుకోవచ్చు లేదా పూర్తిగా తుడిచేయవచ్చు.",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You can download or permanently delete all your data anytime in Settings (DPDP / HIPAA).",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onAgree,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp)
                    .testTag("dpdp_agree_button"),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedGreen,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "I Agree",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "నేను అంగీకరిస్తున్నాను",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                    Text(
                        text = "I Agree & Open Sahayam",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsentBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    te: String,
    en: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MedGreenDark,
            modifier = Modifier
                .padding(top = 3.dp)
                .size(26.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = te,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 25.sp,
                color = InkPrimary
            )
            Text(
                text = en,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = InkSecondary
            )
        }
    }
}
