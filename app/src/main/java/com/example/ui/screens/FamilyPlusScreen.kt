package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.example.utils.HealthSafetyUtils

private data class RegionalPlanPrice(
    val monthly: String,
    val yearly: String,
    val yearlyMonthlyEquivalent: String,
    val savingsLabel: String
)

private fun priceForCountry(mode: CountryMode): RegionalPlanPrice = when (mode) {
    CountryMode.INDIA -> RegionalPlanPrice(
        monthly = "₹79",
        yearly = "₹599",
        yearlyMonthlyEquivalent = "₹50/నెల",
        savingsLabel = "37% ఆదా"
    )
    CountryMode.USA -> RegionalPlanPrice(
        monthly = "$2.99",
        yearly = "$24.99",
        yearlyMonthlyEquivalent = "$2.08/mo",
        savingsLabel = "Save 30%"
    )
    CountryMode.UK -> RegionalPlanPrice(
        monthly = "£2.49",
        yearly = "£19.99",
        yearlyMonthlyEquivalent = "£1.67/mo",
        savingsLabel = "Save 33%"
    )
    CountryMode.UAE -> RegionalPlanPrice(
        monthly = "AED 9.99",
        yearly = "AED 79",
        yearlyMonthlyEquivalent = "AED 6.58/mo",
        savingsLabel = "Save 34%"
    )
    CountryMode.CANADA -> RegionalPlanPrice(
        monthly = "CA$3.99",
        yearly = "CA$32.99",
        yearlyMonthlyEquivalent = "CA$2.75/mo",
        savingsLabel = "Save 31%"
    )
    CountryMode.AUSTRALIA -> RegionalPlanPrice(
        monthly = "A$4.49",
        yearly = "A$36.99",
        yearlyMonthlyEquivalent = "A$3.08/mo",
        savingsLabel = "Save 31%"
    )
}

private const val PREF_FAMILY_PLUS = "sahayam_family_plus_preview"
private const val KEY_EARLY_ACCESS_SAVED = "early_access_saved"
private const val KEY_EARLY_ACCESS_BILLING = "early_access_billing"
private const val KEY_EARLY_ACCESS_COUNTRY = "early_access_country"

@Composable
fun FamilyPlusScreen(
    countryMode: CountryMode,
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PREF_FAMILY_PLUS, Context.MODE_PRIVATE)
    }

    var previewCountry by remember(countryMode) { mutableStateOf(countryMode) }
    var isYearly by remember {
        mutableStateOf(prefs.getString(KEY_EARLY_ACCESS_BILLING, "yearly") != "monthly")
    }
    var earlyAccessSaved by remember {
        mutableStateOf(prefs.getBoolean(KEY_EARLY_ACCESS_SAVED, false))
    }

    val price = remember(previewCountry) { priceForCountry(previewCountry) }

    val freeFeatures = listOf(
        "షుగర్, బీపీ, బరువు & నడక ట్రాకింగ్" to "Daily Sugar, BP, Weight & Walk logs",
        "మందుల అలారమ్ & నీళ్ల రిమైండర్" to "Offline medicine alarms & water tracker",
        "108 / 911 / 999 ఎమర్జెన్సీ కాల్" to "One-tap local emergency dial",
        "ఆసుపత్రి, స్టోర్ & ల్యాబ్ మ్యాప్" to "Live Google Maps nearby search",
        "ఒక కుటుంబ షేర్ కోడ్" to "Basic single-parent family code"
    )

    val plusFeatures = listOf(
        "మల్టిపుల్ పేరెంట్స్ Live Sync" to "Track Amma & Nanna from one phone abroad",
        "తక్షణ మిస్డ్-డోస్ & డేంజర్ అలర్ట్లు" to "Priority alerts to family members",
        "అన్‌లిమిటెడ్ క్లౌడ్ బ్యాకప్ & హిస్టరీ" to "Automatic cross-device family backup",
        "నెలవారీ PDF డాక్టర్ రిపోర్ట్" to "Clinic-ready summary for doctor visits",
        "యాడ్స్ లేని ఫ్యామిలీ డ్యాష్‌బోర్డ్" to "Clean, distraction-free experience"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("family_plus_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            SahayamTopBar(
                titleTe = "Family Plus (ప్రివ్యూ)",
                titleEn = "Upgrade Plan Preview • Coming Soon",
                accentColor = PrimaryTeal,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Gradient Banner
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(TealGradientDark, PrimaryTeal)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CautionAmberTint,
                                border = BorderStroke(1.dp, CautionAmber)
                            ) {
                                Text(
                                    text = "PREVIEW • త్వరలో Google Play లో",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CautionAmber,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = "Family Plus",
                                    tint = Color(0xFFFCD34D),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "Sahayam Family Plus",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 23.sp,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = "తల్లిదండ్రుల ఆరోగ్యం గురించి మనశ్శాంతి — మీరు ఇండియాలో ఉన్నా లేదా విదేశాల్లో (USA, UK, UAE, Canada, Australia) ఉన్నా ఒకే చోట కుటుంబ సంరక్షణ.",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                lineHeight = 21.sp,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }
                    }
                }

                // Country Currency Preview Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "దేశం ప్రకారం ధర ప్రివ్యూ / Price by Country",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = InkPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CountryMode.entries.forEach { mode ->
                            val selected = previewCountry == mode
                            Surface(
                                onClick = { previewCountry = mode },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) PrimaryTeal else SurfaceWhite,
                                border = BorderStroke(1.5.dp, if (selected) PrimaryTeal else BorderStone),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("family_plus_country_${mode.code.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = mode.labelPrimary,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (selected) Color.White else InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Billing Toggle: Monthly vs Yearly
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, PrimaryTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { isYearly = false },
                                shape = RoundedCornerShape(14.dp),
                                color = if (!isYearly) TealTint else SoftCreamSurface,
                                border = BorderStroke(
                                    width = if (!isYearly) 2.dp else 1.dp,
                                    color = if (!isYearly) PrimaryTeal else BorderStone
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("family_plus_monthly_tab")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(
                                        text = "నెలవారీ / Monthly",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (!isYearly) TealGradientDark else InkPrimary
                                    )
                                }
                            }

                            Surface(
                                onClick = { isYearly = true },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isYearly) TealTint else SoftCreamSurface,
                                border = BorderStroke(
                                    width = if (isYearly) 2.dp else 1.dp,
                                    color = if (isYearly) PrimaryTeal else BorderStone
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("family_plus_yearly_tab")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(
                                        text = "వార్షిక / Yearly",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isYearly) TealGradientDark else InkPrimary
                                    )
                                    Text(
                                        text = price.savingsLabel,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = MedGreenDark
                                    )
                                }
                            }
                        }

                        // Highlighted Price Display
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isYearly) "${price.yearly} / సంవత్సరం" else "${price.monthly} / నెల",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                                color = TealGradientDark,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isYearly) {
                                    "కేవలం ${price.yearlyMonthlyEquivalent} (${previewCountry.labelPrimary})"
                                } else {
                                    "ఎప్పుడైనా క్యాన్సిల్ చేసుకోవచ్చు • Google Play"
                                },
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Text(
                            text = "గమనిక: ఇది ప్లాన్ ప్రివ్యూ మాత్రమే — ప్రస్తుతం ఎటువంటి డబ్బు వసూలు చేయబడదు.",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = CautionAmber,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Family Plus Features Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MedGreenTint,
                    border = BorderStroke(1.5.dp, MedGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Family Plus లో లభించే ప్రత్యేకతలు",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.5.sp,
                            color = MedGreenDark
                        )
                        plusFeatures.forEach { (te, en) ->
                            PlanFeatureRow(titleTe = te, subtitleEn = en, tint = MedGreenDark)
                        }
                    }
                }

                // Free Forever Features Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Free ప్లాన్ (ఎప్పటికీ ఉచితం)",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkPrimary
                        )
                        freeFeatures.forEach { (te, en) ->
                            PlanFeatureRow(titleTe = te, subtitleEn = en, tint = PrimaryTeal)
                        }
                    }
                }

                // Working Early Access Interest Action (No fake payment!)
                if (earlyAccessSaved) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = TealTint,
                        border = BorderStroke(1.5.dp, PrimaryTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_plus_interest_confirmed")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Interest Saved",
                                tint = PrimaryTeal,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "మీ ఆసక్తి నమోదైంది!",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = TealGradientDark
                                )
                                Text(
                                    text = "Google Play Billing ప్రారంభమైన వెంటనే ఈ ప్లాన్ అందుబాటులోకి వస్తుంది.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        prefs.edit()
                            .putBoolean(KEY_EARLY_ACCESS_SAVED, true)
                            .putString(KEY_EARLY_ACCESS_BILLING, if (isYearly) "yearly" else "monthly")
                            .putString(KEY_EARLY_ACCESS_COUNTRY, previewCountry.code)
                            .apply()
                        earlyAccessSaved = true
                        Toast.makeText(
                            context,
                            "ధన్యవాదాలు! Family Plus ప్రారంభమైనప్పుడు తెలియజేస్తాము.",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("family_plus_notify_button")
                ) {
                    Icon(
                        imageVector = if (earlyAccessSaved) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (earlyAccessSaved) {
                            "అర్లీ యాక్సెస్ సేవ్ అయింది ✓"
                        } else {
                            "ప్రారంభమైనప్పుడు తెలియజేయండి"
                        },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        val billingLabel = if (isYearly) "${price.yearly}/year" else "${price.monthly}/month"
                        val msg = "Sahayam Family Plus (Preview - ${previewCountry.labelPrimary}): $billingLabel.\nఅమ్మ & నాన్న ఆరోగ్యాన్ని దూరం నుండి లైవ్‌లో చూసుకోవడానికి త్వరలో వస్తోంది! Track sugar, BP, medicines & danger alerts for parents."
                        HealthSafetyUtils.sendWhatsAppAlert(context, "", msg)
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, CardTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("family_plus_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share plan info",
                        tint = CardTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "కుటుంబ సభ్యులకు షేర్ చేయండి / Share",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CardTeal
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                DisclaimerFooter(language = language)
            }
        }
    }
}

@Composable
private fun PlanFeatureRow(
    titleTe: String,
    subtitleEn: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = InkPrimary
            )
            Text(
                text = subtitleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = InkSecondary
            )
        }
    }
}
