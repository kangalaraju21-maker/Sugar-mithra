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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SahayamBrandLogo
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.CountryMode

@Composable
fun CountrySelectScreen(
    selectedCountry: CountryMode,
    onSelectCountry: (CountryMode) -> Unit,
    onContinue: () -> Unit
) {
    val countryDisplay = listOf(
        Triple(CountryMode.INDIA, "🇮🇳", "ఇండియా / India"),
        Triple(CountryMode.USA, "🇺🇸", "అమెరికా / USA"),
        Triple(CountryMode.UK, "🇬🇧", "యూకే / UK"),
        Triple(CountryMode.UAE, "🇦🇪", "UAE / గల్ఫ్"),
        Triple(CountryMode.CANADA, "🇨🇦", "కెనడా / Canada"),
        Triple(CountryMode.AUSTRALIA, "🇦🇺", "ఆస్ట్రేలియా / Australia")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("country_select_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
        ) {
            // Curved Teal Gradient Header matching LanguageSelectScreen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(Brush.verticalGradient(listOf(PrimaryTeal, TealGradientDark)))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SahayamBrandLogo(size = 62.dp, inverted = true)
                    Column {
                        Text(
                            text = "మీ దేశం ఎంచుకోండి",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Select Your Country",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardTealTint,
                    border = BorderStroke(1.dp, CardTeal.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Country settings",
                            tint = CardTeal,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "మీ దేశం ప్రకారం ఎమర్జెన్సీ నంబర్ (108/911/999/998/000), WhatsApp కోడ్ & బరువు యూనిట్ ఆటోమేటిక్‌గా సెట్ అవుతాయి.",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = TealGradientDark
                        )
                    }
                }

                countryDisplay.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (mode, flag, displayLabel) ->
                            val selected = mode == selectedCountry
                            Surface(
                                onClick = { onSelectCountry(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 134.dp)
                                    .testTag("signup_country_card_${mode.code.lowercase()}"),
                                shape = RoundedCornerShape(24.dp),
                                color = if (selected) TealTint else SurfaceWhite,
                                border = BorderStroke(
                                    width = if (selected) 3.dp else 1.5.dp,
                                    color = if (selected) PrimaryTeal else BorderStone
                                ),
                                shadowElevation = if (selected) 7.dp else 2.dp
                            ) {
                                Box(modifier = Modifier.padding(12.dp)) {
                                    if (selected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = PrimaryTeal,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .align(Alignment.TopEnd)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = flag, fontSize = 34.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = displayLabel,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = if (selected) TealGradientDark else InkPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${mode.emergencyNumber} • +${mode.dialCode} • ${if (mode.defaultWeightLbs) "lbs" else "kg"}",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = if (selected) PrimaryTeal else InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "🎙️ ${mode.voiceLanguageLabel}",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp,
                                            color = if (selected) TealGradientDark else InkSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "తర్వాత సెట్టింగ్స్‌లో ఎప్పుడైనా మార్చుకోవచ్చు • You can change this anytime in Settings.",
                    fontFamily = NotoTeluguFont,
                    fontSize = 13.sp,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 74.dp)
                        .testTag("country_continue_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "కొనసాగించండి / Continue →",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }
            }
        }
    }
}
