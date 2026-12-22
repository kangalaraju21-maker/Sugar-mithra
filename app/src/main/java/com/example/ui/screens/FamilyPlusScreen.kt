package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ReferralStore
import com.example.ui.components.DisclaimerFooter
import com.example.ui.sahayam.BilingualLabel
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.EmeraldCard
import com.example.ui.sahayam.EmeraldCreamInfoCard
import com.example.ui.sahayam.EmeraldMintInfoCard
import com.example.ui.sahayam.EmeraldWarningCard
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import kotlin.math.roundToInt

private val UpgradeGold = Color(0xFFD4AF37)

private data class RegionalPlanPrice(
    val monthly: String,
    val yearly: String,
    val yearlyOriginal: String,
    val yearlyMonthlyEquivalent: String,
    val savingsLabel: String
)

private fun priceForCountry(mode: CountryMode, lang: AppLanguage): RegionalPlanPrice = when (mode) {
    CountryMode.INDIA -> RegionalPlanPrice(
        monthly = "₹199",
        yearly = "₹599",
        yearlyOriginal = "₹2,388",
        yearlyMonthlyEquivalent = when (lang) {
            AppLanguage.TE -> "₹50/నెల"
            AppLanguage.HI -> "₹50/माह"
            AppLanguage.TA -> "₹50/மாதம்"
            AppLanguage.KN -> "₹50/ತಿಂಗಳು"
            else -> "₹50/mo"
        },
        savingsLabel = when (lang) {
            AppLanguage.TE -> "75% ఆదా"
            AppLanguage.HI -> "75% बचत"
            AppLanguage.TA -> "75% சேமிப்பு"
            AppLanguage.KN -> "75% ಉಳಿತಾಯ"
            else -> "Save 75%"
        }
    )
    CountryMode.USA -> RegionalPlanPrice(
        monthly = "$2.99",
        yearly = "$24.99",
        yearlyOriginal = "$35.88",
        yearlyMonthlyEquivalent = "$2.08/mo",
        savingsLabel = "Save 30%"
    )
    CountryMode.UK -> RegionalPlanPrice(
        monthly = "£2.49",
        yearly = "£19.99",
        yearlyOriginal = "£29.88",
        yearlyMonthlyEquivalent = "£1.67/mo",
        savingsLabel = "Save 33%"
    )
    CountryMode.UAE -> RegionalPlanPrice(
        monthly = "AED 9.99",
        yearly = "AED 79",
        yearlyOriginal = "AED 119.88",
        yearlyMonthlyEquivalent = "AED 6.58/mo",
        savingsLabel = "Save 34%"
    )
    CountryMode.CANADA -> RegionalPlanPrice(
        monthly = "CA$3.99",
        yearly = "CA$32.99",
        yearlyOriginal = "CA$47.88",
        yearlyMonthlyEquivalent = "CA$2.75/mo",
        savingsLabel = "Save 31%"
    )
    CountryMode.AUSTRALIA -> RegionalPlanPrice(
        monthly = "A$4.49",
        yearly = "A$36.99",
        yearlyOriginal = "A$53.88",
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
    userName: String = "",
    userMobile: String = "",
    onOpenReferral: (() -> Unit)? = null,
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val s = LocalSahayamStrings.current
    val activeLang = LocalSahayamLang.current
    val fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    val prefs = remember(context) {
        context.getSharedPreferences(PREF_FAMILY_PLUS, Context.MODE_PRIVATE)
    }
    val referralStore = remember(context) { ReferralStore(context) }

    var previewCountry by remember(countryMode) { mutableStateOf(countryMode) }
    var isYearly by remember {
        mutableStateOf(prefs.getString(KEY_EARLY_ACCESS_BILLING, "yearly") != "monthly")
    }
    var earlyAccessSaved by remember {
        mutableStateOf(prefs.getBoolean(KEY_EARLY_ACCESS_SAVED, false))
    }

    var referralState by remember(userName, userMobile) {
        mutableStateOf(referralStore.loadState(userName, userMobile))
    }
    val isIndia = previewCountry == CountryMode.INDIA
    val totalEligibleCoins = referralState.earnedCoins
    val planPaise = if (isYearly) 59900 else 19900
    val maxCoinsForPlan = minOf(totalEligibleCoins, planPaise / ReferralStore.COIN_PAISE_VALUE)

    var useCoins by remember {
        mutableStateOf(referralState.reservedUpgradeCoins > 0)
    }
    var selectedCoins by remember(totalEligibleCoins) {
        mutableIntStateOf(
            if (referralState.reservedUpgradeCoins > 0) {
                referralState.reservedUpgradeCoins
            } else {
                totalEligibleCoins
            }
        )
    }

    val effectiveCoins = if (isIndia && useCoins) {
        selectedCoins.coerceIn(0, maxCoinsForPlan)
    } else 0
    val discountPaise = ReferralStore.coinsToPaise(effectiveCoins)
    val finalPaise = (planPaise - discountPaise).coerceAtLeast(0)
    val planFormatted = ReferralStore.formatRupeesFromPaise(planPaise)
    val discountFormatted = ReferralStore.formatRupeesFromPaise(discountPaise)
    val finalFormatted = ReferralStore.formatRupeesFromPaise(finalPaise)

    val price = remember(previewCountry, activeLang) { priceForCountry(previewCountry, activeLang) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("family_plus_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                bottom = if (onSelectTab != null) 114.dp else 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Green Header + Overlapping Premium Hero Card
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(EmPalette.Deep)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = h * 0.78f,
                                center = Offset(w * 0.92f, h * 0.14f)
                            )
                            val wave = Path().apply {
                                moveTo(0f, h * 0.76f)
                                quadraticTo(w * 0.45f, h * 0.56f, w * 0.80f, h * 0.80f)
                                quadraticTo(w * 0.93f, h * 0.88f, w, h * 0.72f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wave, color = Color.White.copy(alpha = 0.06f))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("family_plus_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = s.back,
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.upgTitle,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = EmPalette.White
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, UpgradeGold),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_premium_crown_icon_1797933539328),
                                    contentDescription = s.upgTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                        }
                    }

                    // Overlapping Deep Green Hero Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmPalette.Deep,
                        border = BorderStroke(1.5.dp, UpgradeGold.copy(alpha = 0.65f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 110.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1A6B3A))
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = EmPalette.White,
                                        border = BorderStroke(1.5.dp, UpgradeGold),
                                        modifier = Modifier.size(50.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_premium_crown_icon_1797933539328),
                                            contentDescription = "Family Plus",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Text(
                                        text = s.upgHeroName,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = EmPalette.White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmPalette.CardCream
                                ) {
                                    Text(
                                        text = s.upgHeroBadge,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = s.upgHeroBody,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = EmPalette.Mint
                            )
                        }
                    }
                }
            }

            // 2. Country Currency Preview Chips
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.upgPriceByCountry,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmPalette.Deep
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
                                color = if (selected) EmPalette.Deep else EmPalette.White,
                                border = BorderStroke(1.2.dp, if (selected) EmPalette.Deep else EmPalette.Border),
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
                                        color = if (selected) EmPalette.White else EmPalette.Deep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Monthly (₹199) vs Yearly (₹599) Plan Cards
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = s.upgChoosePlan,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.Deep
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Monthly Card
                            Surface(
                                onClick = { isYearly = false },
                                shape = RoundedCornerShape(18.dp),
                                color = if (!isYearly) EmPalette.CardCream else EmPalette.MintBg,
                                border = BorderStroke(
                                    width = if (!isYearly) 2.dp else 1.dp,
                                    color = if (!isYearly) EmPalette.Deep else EmPalette.Border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 112.dp)
                                    .testTag("family_plus_monthly_tab")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                                ) {
                                    Text(
                                        text = s.upgMonthly,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Deep
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = price.monthly,
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp,
                                        color = EmPalette.Ink
                                    )
                                    Text(
                                        text = s.upgPerMonth,
                                        fontFamily = fontFamily,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Muted
                                    )
                                }
                            }

                            // Yearly Card (Best Value)
                            Surface(
                                onClick = { isYearly = true },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isYearly) EmPalette.Mint else EmPalette.MintBg,
                                border = BorderStroke(
                                    width = if (isYearly) 2.dp else 1.dp,
                                    color = if (isYearly) EmPalette.Deep else EmPalette.Border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 112.dp)
                                    .testTag("family_plus_yearly_tab")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EmPalette.Orange
                                    ) {
                                        Text(
                                            text = price.savingsLabel,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            color = EmPalette.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = s.upgYearly,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EmPalette.Deep
                                    )
                                    Text(
                                        text = price.yearly,
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp,
                                        color = EmPalette.Ink
                                    )
                                    Text(
                                        text = price.yearlyMonthlyEquivalent,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                            }
                        }

                        // Highlighted Selected Price Summary Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isYearly) EmPalette.CardPeach else EmPalette.CardCream,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(vertical = 14.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (isIndia && effectiveCoins > 0) {
                                Text(
                                    text = "${planFormatted}/- ${if (isYearly) s.upgPerYear else s.upgPerMonth}",
                                    fontFamily = fontFamily,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.Muted,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Text(
                                    text = "$finalFormatted/- ${if (isYearly) s.upgPerYear else s.upgPerMonth}",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 27.sp,
                                    color = EmPalette.Ink,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmPalette.Mint
                                ) {
                                    Text(
                                        text = "-$discountFormatted ($effectiveCoins 🪙)",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = EmPalette.Deep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                if (isYearly) {
                                    Text(
                                        text = "${price.yearlyOriginal} ${s.upgPerYear}",
                                        fontFamily = fontFamily,
                                        fontSize = 13.sp,
                                        color = EmPalette.Muted,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                                Text(
                                    text = if (isYearly) "${price.yearly}/- ${s.upgPerYear}" else "${price.monthly}/- ${s.upgPerMonth}",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    color = EmPalette.Ink,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                text = if (isYearly) {
                                    "${price.yearlyMonthlyEquivalent} • ${s.upgBestValue} (${previewCountry.labelPrimary})"
                                } else {
                                    s.upgCancelAnytime
                                },
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = EmPalette.Deep,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 3b. Referral Coins Discount Card (1 coin = ₹0.50)
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .testTag("family_plus_coins_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.refCoinDiscountTitle,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = EmPalette.Deep,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.CardCream,
                                border = BorderStroke(1.dp, EmPalette.Border)
                            ) {
                                Text(
                                    text = s.refCoinsValue,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (!isIndia) {
                            Text(
                                text = s.refIndiaOnlyNote,
                                fontFamily = fontFamily,
                                fontSize = 13.5.sp,
                                color = EmPalette.Muted
                            )
                        } else if (totalEligibleCoins == 0) {
                            EmeraldCreamInfoCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${s.refAvailableCoins}: 0 🪙",
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = s.refCoinsValue,
                                            fontFamily = fontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmPalette.Muted
                                        )
                                    }
                                    if (onOpenReferral != null) {
                                        OutlinedButton(
                                            onClick = onOpenReferral,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.5.dp, EmPalette.Deep),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("family_plus_earn_coins_button")
                                        ) {
                                            Text(
                                                text = s.refEarnCoinsBtn,
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = EmPalette.Deep
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${s.refAvailableCoins}: $totalEligibleCoins 🪙",
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Ink
                                    )
                                    Text(
                                        text = "= ${ReferralStore.formatRupeesFromPaise(ReferralStore.coinsToPaise(totalEligibleCoins))}",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = EmPalette.Deep
                                    )
                                }
                                Switch(
                                    checked = useCoins,
                                    onCheckedChange = { checked ->
                                        useCoins = checked
                                        if (checked && selectedCoins == 0) {
                                            selectedCoins = maxCoinsForPlan
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = EmPalette.White,
                                        checkedTrackColor = EmPalette.Deep,
                                        uncheckedThumbColor = EmPalette.Deep,
                                        uncheckedTrackColor = EmPalette.MintBg
                                    ),
                                    modifier = Modifier.testTag("family_plus_use_coins_switch")
                                )
                            }

                            if (useCoins) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${s.refApplyCoinsLabel}: $effectiveCoins 🪙",
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = EmPalette.Deep
                                        )
                                        Surface(
                                            onClick = { selectedCoins = maxCoinsForPlan },
                                            shape = RoundedCornerShape(999.dp),
                                            color = EmPalette.Deep,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("family_plus_max_coins_chip")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = s.refMaxCoins,
                                                    fontFamily = fontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = EmPalette.White
                                                )
                                            }
                                        }
                                    }

                                    if (maxCoinsForPlan > 0) {
                                        Slider(
                                            value = effectiveCoins.toFloat(),
                                            onValueChange = { v ->
                                                selectedCoins = v.roundToInt().coerceIn(0, maxCoinsForPlan)
                                            },
                                            valueRange = 0f..maxCoinsForPlan.toFloat(),
                                            colors = SliderDefaults.colors(
                                                thumbColor = EmPalette.Deep,
                                                activeTrackColor = EmPalette.Deep,
                                                inactiveTrackColor = EmPalette.Mint
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("family_plus_coins_slider")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                selectedCoins = (effectiveCoins - 10).coerceAtLeast(0)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.2.dp, EmPalette.Deep),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text("-10 🪙", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                selectedCoins = (effectiveCoins + 10).coerceAtMost(maxCoinsForPlan)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.2.dp, EmPalette.Deep),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text("+10 🪙", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                                        }
                                    }

                                    // Exact Price Breakdown Box
                                    EmeraldMintInfoCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(s.refPlanPriceLabel, fontFamily = fontFamily, fontSize = 13.5.sp, color = EmPalette.Ink)
                                                Text(planFormatted, fontFamily = JakartaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = EmPalette.Ink)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("${s.refCoinDiscountLabel} (-$effectiveCoins 🪙)", fontFamily = fontFamily, fontSize = 13.5.sp, color = EmPalette.Deep)
                                                Text("-$discountFormatted", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmPalette.Deep)
                                            }
                                            HorizontalDivider(color = EmPalette.Border)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(s.refFinalPriceLabel, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = EmPalette.Deep)
                                                Text(finalFormatted, fontFamily = JakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = EmPalette.Ink)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Honest Preview Disclaimer Card
            item {
                EmeraldWarningCard(
                    text = s.upgPreviewNote,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            // 5. Family Plus Features Card (Mint #D9F2DF)
            item {
                EmeraldMintInfoCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Text(
                            text = s.upgPlusFeaturesTitle,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmPalette.Deep
                        )
                        s.upgPlusFeatures.forEach { feat ->
                            PlanFeatureRow(text = feat)
                        }
                    }
                }
            }

            // 6. Free Forever Features Card (White #FFFFFF)
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Text(
                            text = s.upgFreeFeaturesTitle,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmPalette.Deep
                        )
                        s.upgFreeFeatures.forEach { feat ->
                            PlanFeatureRow(text = feat)
                        }
                    }
                }
            }

            // 7. Early Access Confirmation & Main Orange Action Button
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (earlyAccessSaved) {
                        EmeraldMintInfoCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_plus_interest_confirmed")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Interest Saved",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.upgSavedTitle,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = if (referralState.reservedUpgradeCoins > 0) {
                                                val savedVal = ReferralStore.formatRupeesFromPaise(
                                                    ReferralStore.coinsToPaise(referralState.reservedUpgradeCoins)
                                                )
                                                "${referralState.reservedUpgradeCoins} 🪙 ($savedVal) ${s.refReservedMsg}"
                                            } else s.upgSavedSub,
                                            fontFamily = fontFamily,
                                            fontSize = 12.5.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                }
                                if (referralState.reservedUpgradeCoins > 0) {
                                    TextButton(
                                        onClick = {
                                            referralState = referralStore.releaseUpgradeCoins(userName, userMobile)
                                            useCoins = false
                                        },
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .heightIn(min = 48.dp)
                                            .testTag("family_plus_release_coins_button")
                                    ) {
                                        Text(
                                            text = s.refReleaseCoinsBtn,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = EmPalette.AlertRed
                                        )
                                    }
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
                            referralState = if (isIndia && effectiveCoins > 0) {
                                referralStore.reserveCoinsForUpgrade(
                                    desiredCoins = effectiveCoins,
                                    planPaise = planPaise,
                                    recordLabel = "${s.refSavedCoinRecord} (${if (isYearly) s.upgYearly else s.upgMonthly})",
                                    userName = userName,
                                    userMobile = userMobile
                                )
                            } else {
                                referralStore.releaseUpgradeCoins(userName, userMobile)
                            }
                            earlyAccessSaved = true
                            Toast.makeText(
                                context,
                                s.upgToastSaved,
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmPalette.Orange,
                            contentColor = EmPalette.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("family_plus_notify_button")
                    ) {
                        Icon(
                            imageVector = if (earlyAccessSaved) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val displayPrice = if (isIndia && effectiveCoins > 0) {
                            finalFormatted
                        } else if (isYearly) {
                            price.yearly
                        } else {
                            price.monthly
                        }
                        Text(
                            text = if (earlyAccessSaved && (!isIndia || effectiveCoins == referralState.reservedUpgradeCoins)) {
                                "${s.upgNotifySaved} • $displayPrice"
                            } else {
                                "${s.upgNotifyMe} • $displayPrice"
                            },
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val billingLabel = if (isYearly) "${price.yearly} ${s.upgPerYear}" else "${price.monthly} ${s.upgPerMonth}"
                            val msg = "${s.upgHeroName} (${previewCountry.labelPrimary}): $billingLabel\n${s.upgHeroBody}"
                            HealthSafetyUtils.sendWhatsAppAlert(context, "", msg)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("family_plus_share_button")
                    ) {
                        Text(
                            text = s.upgSharePlan,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = EmPalette.Deep
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = if (onSelectTab == null) Modifier.navigationBarsPadding() else Modifier) {
                        DisclaimerFooter(language = activeLang)
                    }
                }
            }
        }

        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.PROFILE,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun PlanFeatureRow(
    text: String
) {
    val activeLang = LocalSahayamLang.current
    val fontFamily = if (activeLang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = EmPalette.IconYellow,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmPalette.Deep,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            color = EmPalette.Ink,
            modifier = Modifier.weight(1f)
        )
    }
}
