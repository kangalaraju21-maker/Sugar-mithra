package com.example.ui.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.firebase.PartnerColors
import com.example.firebase.PartnerStatus
import com.example.firebase.signInWithGoogle
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import kotlinx.coroutines.launch

/**
 * Bilingual EN/TE text selector for Partner & Admin UI.
 */
fun pt(lang: AppLanguage, en: String, te: String): String =
    if (lang == AppLanguage.TE) te else en

fun partnerFont(lang: AppLanguage): FontFamily =
    if (lang == AppLanguage.TE) NotoTeluguFont else JakartaFont

@Composable
fun PartnerTopHeader(
    title: String,
    subtitle: String,
    lang: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backTag: String = "partner_back_button"
) {
    Surface(
        color = PartnerColors.DarkGreen,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PartnerColors.White,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(backTag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = pt(lang, "Back", "వెనక్కి"),
                        tint = PartnerColors.DarkGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.5.sp,
                    color = PartnerColors.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = PartnerColors.Cream.copy(alpha = 0.90f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PartnerStatusBadge(
    status: PartnerStatus,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val bgColor = when (status) {
        PartnerStatus.APPROVED -> PartnerColors.DarkGreen
        PartnerStatus.PENDING -> PartnerColors.Orange
        PartnerStatus.REJECTED -> PartnerColors.Cream
        PartnerStatus.DISABLED -> PartnerColors.Cream
    }
    val borderColor = when (status) {
        PartnerStatus.APPROVED -> PartnerColors.DarkGreen
        PartnerStatus.PENDING -> PartnerColors.Orange
        PartnerStatus.REJECTED -> PartnerColors.Orange
        PartnerStatus.DISABLED -> PartnerColors.DarkGreen.copy(alpha = 0.45f)
    }
    val textColor = when (status) {
        PartnerStatus.APPROVED -> PartnerColors.White
        PartnerStatus.PENDING -> PartnerColors.White
        PartnerStatus.REJECTED -> PartnerColors.Orange
        PartnerStatus.DISABLED -> PartnerColors.DarkGreen
    }
    val label = when (status) {
        PartnerStatus.APPROVED -> pt(lang, "Approved", "ఆమోదించబడింది")
        PartnerStatus.PENDING -> pt(lang, "Pending", "పెండింగ్")
        PartnerStatus.REJECTED -> pt(lang, "Rejected", "తిరస్కరించబడింది")
        PartnerStatus.DISABLED -> pt(lang, "Disabled", "డిసేబుల్ చేయబడింది")
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontFamily = partnerFont(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PartnerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontFamily = partnerFont(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = PartnerColors.DarkGreen
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = if (placeholder.isNotBlank()) {
                {
                    Text(
                        text = placeholder,
                        fontFamily = partnerFont(lang),
                        fontSize = 13.5.sp,
                        color = PartnerColors.DarkGreen.copy(alpha = 0.45f)
                    )
                }
            } else null,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PartnerColors.DarkGreen,
                unfocusedBorderColor = PartnerColors.DarkGreen.copy(alpha = 0.30f),
                focusedContainerColor = PartnerColors.White,
                unfocusedContainerColor = PartnerColors.White,
                focusedTextColor = PartnerColors.DarkGreen,
                unfocusedTextColor = PartnerColors.DarkGreen,
                cursorColor = PartnerColors.Orange
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        )
    }
}

@Composable
fun PartnerYesNoToggle(
    label: String,
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "partner_toggle"
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontFamily = partnerFont(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = PartnerColors.DarkGreen
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(true to pt(lang, "Yes", "అవును"), false to pt(lang, "No", "కాదు")).forEach { (option, text) ->
                val selected = value == option
                Surface(
                    onClick = { onValueChange(option) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) PartnerColors.DarkGreen else PartnerColors.White,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) PartnerColors.DarkGreen else PartnerColors.DarkGreen.copy(alpha = 0.30f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_${if (option) "yes" else "no"}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = text,
                            fontFamily = partnerFont(lang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) PartnerColors.White else PartnerColors.DarkGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerCountryDropdown(
    selectedCountry: CountryMode,
    onSelectCountry: (CountryMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = pt(lang, "Country *", "దేశం *"),
            fontFamily = partnerFont(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = PartnerColors.DarkGreen
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PartnerColors.White,
                border = BorderStroke(1.dp, PartnerColors.DarkGreen.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = true }
                    .testTag("partner_country_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedCountry.labelPrimary,
                            fontFamily = partnerFont(lang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = PartnerColors.DarkGreen
                        )
                        Text(
                            text = selectedCountry.labelSecondary,
                            fontFamily = JakartaFont,
                            fontSize = 11.5.sp,
                            color = PartnerColors.DarkGreen.copy(alpha = 0.65f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = null,
                        tint = PartnerColors.DarkGreen
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(PartnerColors.White)
            ) {
                CountryMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = mode.labelPrimary,
                                    fontFamily = JakartaFont,
                                    fontWeight = if (mode == selectedCountry) FontWeight.Bold else FontWeight.Medium,
                                    color = if (mode == selectedCountry) PartnerColors.Orange else PartnerColors.DarkGreen
                                )
                                Text(
                                    text = mode.labelSecondary,
                                    fontFamily = JakartaFont,
                                    fontSize = 11.sp,
                                    color = PartnerColors.DarkGreen.copy(alpha = 0.65f)
                                )
                            }
                        },
                        onClick = {
                            onSelectCountry(mode)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PartnerGoogleSignInCard(
    lang: AppLanguage,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PartnerColors.White,
        border = BorderStroke(1.5.dp, PartnerColors.DarkGreen.copy(alpha = 0.20f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = PartnerColors.Cream,
                border = BorderStroke(1.5.dp, PartnerColors.DarkGreen),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = PartnerColors.DarkGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = pt(
                    lang,
                    "Sign in to Continue as Partner",
                    "పార్ట్‌నర్‌గా కొనసాగడానికి సైన్ ఇన్ చేయండి"
                ),
                fontFamily = partnerFont(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = PartnerColors.DarkGreen
            )
            Text(
                text = pt(
                    lang,
                    "Register your clinic, medical store, or diagnostic lab safely in VelaCare Cloud. You can edit your prices and timings anytime.",
                    "మీ క్లినిక్, మెడికల్ స్టోర్ లేదా డయాగ్నస్టిక్ ల్యాబ్‌ను సురక్షితంగా నమోదు చేసుకోండి. మీ ధరలు మరియు సమయాలను ఎప్పుడైనా మార్చుకోవచ్చు."
                ),
                fontFamily = partnerFont(lang),
                fontSize = 13.5.sp,
                color = PartnerColors.DarkGreen.copy(alpha = 0.80f),
                lineHeight = 19.sp
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    fontFamily = partnerFont(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PartnerColors.Orange
                )
            }

            Button(
                onClick = {
                    if (isLoading) return@Button
                    errorMsg = null
                    isLoading = true
                    scope.launch {
                        val result = signInWithGoogle(context)
                        isLoading = false
                        result.onSuccess {
                            onSignedIn()
                        }.onFailure { err ->
                            if (err !is GetCredentialCancellationException) {
                                errorMsg = pt(
                                    lang,
                                    "Sign-in failed. Please try again.",
                                    "సైన్ ఇన్ విఫలమైంది. దయచేసి మళ్లీ ప్రయత్నించండి."
                                )
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PartnerColors.DarkGreen,
                    contentColor = PartnerColors.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("partner_google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PartnerColors.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pt(lang, "Connecting...", "కనెక్ట్ అవుతోంది..."),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                } else {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pt(lang, "Sign in with Google", "Google తో సైన్ ఇన్ చేయండి"),
                        fontFamily = partnerFont(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
