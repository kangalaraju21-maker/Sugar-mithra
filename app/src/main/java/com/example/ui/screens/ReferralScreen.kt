package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ReferralRecord
import com.example.data.ReferralStore
import com.example.ui.sahayam.BilingualLabel
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.EmeraldCard
import com.example.ui.sahayam.EmeraldCreamInfoCard
import com.example.ui.sahayam.EmeraldMintInfoCard
import com.example.ui.sahayam.EmeraldPeachInfoCard
import com.example.ui.sahayam.EmeraldStatusPill
import com.example.ui.sahayam.EmeraldWarningCard
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings

private val ReferralGold = Color(0xFFD4AF37)

/**
 * Sahayam Referral & Rewards Page.
 * Warm Cream (#FAF6E3), Deep Green (#14532D), Orange (#FF7A00) main buttons,
 * Mint/Cream/Peach rotating info tiles, offline-first ReferralStore persistence.
 */
@Composable
fun ReferralScreen(
    userName: String,
    userMobile: String,
    onOpenUpgrade: (() -> Unit)? = null,
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val s = LocalSahayamStrings.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    val store = remember(context) { ReferralStore(context) }

    var state by remember(userName, userMobile) {
        mutableStateOf(store.loadState(userName, userMobile))
    }
    var friendCodeInput by remember { mutableStateOf("") }
    var codeFeedback by remember { mutableStateOf<String?>(null) }
    var codeIsError by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val shareMessage = remember(state.myCode, userName, s.appName, s.refMyCodeTitle) {
        "${s.appName} - ${s.refHeroTitle}\n${s.refMyCodeTitle}: ${state.myCode}"
    }

    fun launchShare(channel: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            if (channel == "WhatsApp") {
                setPackage("com.whatsapp")
            }
        }
        val openedDirect = runCatching {
            context.startActivity(intent)
        }.isSuccess
        if (!openedDirect) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareMessage)
            }
            runCatching {
                context.startActivity(Intent.createChooser(fallback, s.refShareButton))
            }
        }
        state = store.recordShare(channel, userName, userMobile)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("referral_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Green Header + Overlapping Gift Banner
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
                                    .testTag("referral_back_button")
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
                                    text = s.refTitle,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = EmPalette.White
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, ReferralGold),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_referral_gift_icon_1797933518467),
                                    contentDescription = s.refTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                        }
                    }

                    // Overlapping Reward Banner Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmPalette.Deep,
                        border = BorderStroke(1.5.dp, ReferralGold.copy(alpha = 0.65f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 112.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1A6B3A))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, ReferralGold),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_referral_gift_icon_1797933518467),
                                    contentDescription = s.refHeroTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = s.refHeroTitle,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = EmPalette.White
                                )
                                Text(
                                    text = "${s.refCoinsValue}  •  +${ReferralStore.POINTS_PER_SHARE} / +${ReferralStore.POINTS_FOR_APPLY} 🪙",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = EmPalette.CardCream
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.CardCream
                            ) {
                                Text(
                                    text = s.refHeroBadge,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Three Rotating Small Stat Cards (Mint | Cream | Peach)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EmeraldMintInfoCard(modifier = Modifier.weight(1f)) {
                        StatMiniContent(
                            value = "${state.shareCount}",
                            label = s.refShares
                        )
                    }
                    EmeraldCreamInfoCard(modifier = Modifier.weight(1f)) {
                        StatMiniContent(
                            value = "${state.records.size}",
                            label = s.refActivity
                        )
                    }
                    EmeraldPeachInfoCard(modifier = Modifier.weight(1f)) {
                        StatMiniContent(
                            value = "${state.availableCoins}",
                            label = "${s.refPoints}\n${ReferralStore.formatRupeesFromPaise(state.availableValuePaise)}"
                        )
                    }
                }
            }

            if (onOpenUpgrade != null) {
                item {
                    OutlinedButton(
                        onClick = onOpenUpgrade,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .heightIn(min = 52.dp)
                            .testTag("referral_use_on_upgrade_button")
                    ) {
                        Text(
                            text = "${s.refUseOnUpgradeBtn} (${ReferralStore.formatRupeesFromPaise(state.availableValuePaise)})",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EmPalette.Deep,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3. My Referral Code Card (Big White Card)
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = s.refMyCodeTitle,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = EmPalette.Deep,
                            textAlign = TextAlign.Center
                        )

                        // Dashed Cream Code Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .background(EmPalette.CardCream, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRoundRect(
                                    color = EmPalette.Deep.copy(alpha = 0.42f),
                                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                    )
                                )
                            }
                            Text(
                                text = state.myCode,
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                letterSpacing = 2.sp,
                                color = EmPalette.Ink,
                                modifier = Modifier.testTag("referral_code_text")
                            )
                        }

                        // Primary Share Button (Orange #FF7A00, 56dp height, 16dp radius)
                        Button(
                            onClick = { launchShare("Share") },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("referral_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.refShareButton,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = EmPalette.White
                            )
                        }

                        // Secondary Buttons Side-by-Side (White, Deep Green Border & Text)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(state.myCode))
                                    Toast.makeText(
                                        context,
                                        "${s.refCopiedToast}: ${state.myCode}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("referral_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.copy,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.Deep
                                )
                            }

                            OutlinedButton(
                                onClick = { launchShare("WhatsApp") },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                                border = BorderStroke(1.5.dp, EmPalette.Deep),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("referral_whatsapp_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GroupAdd,
                                    contentDescription = null,
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WhatsApp",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.Deep
                                )
                            }
                        }
                    }
                }
            }

            // 4. How It Works (3 Steps)
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = s.refHowItWorks,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmPalette.Deep
                        )
                        ReferralStepRow(
                            stepNo = "1",
                            icon = Icons.Rounded.Share,
                            bgColor = EmPalette.IconYellow,
                            text = s.refStep1
                        )
                        ReferralStepRow(
                            stepNo = "2",
                            icon = Icons.Rounded.GroupAdd,
                            bgColor = EmPalette.Mint,
                            text = s.refStep2
                        )
                        ReferralStepRow(
                            stepNo = "3",
                            icon = Icons.Rounded.Star,
                            bgColor = EmPalette.CardPeach,
                            text = s.refStep3
                        )
                    }
                }
            }

            // 5. Enter Friend's Referral Code Card
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.refHaveCode,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = EmPalette.Deep
                            )
                            if (state.appliedCode != null) {
                                EmeraldStatusPill(label = s.refAppliedBadge)
                            }
                        }

                        if (state.appliedCode != null) {
                            EmeraldMintInfoCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${s.refAppliedMsg}: ${state.appliedCode}",
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = EmPalette.Deep
                                        )
                                        Text(
                                            text = "+${ReferralStore.POINTS_FOR_APPLY} 🪙 (${ReferralStore.formatRupeesFromPaise(ReferralStore.coinsToPaise(ReferralStore.POINTS_FOR_APPLY))})",
                                            fontFamily = JakartaFont,
                                            fontSize = 12.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = friendCodeInput,
                                onValueChange = {
                                    friendCodeInput = it.uppercase().take(14)
                                    codeFeedback = null
                                },
                                label = {
                                    Text(
                                        text = s.refInputLabel,
                                        fontFamily = fontFamily
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmPalette.Deep,
                                    unfocusedBorderColor = EmPalette.Border,
                                    focusedContainerColor = EmPalette.MintBg,
                                    unfocusedContainerColor = EmPalette.MintBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("referral_friend_code_input")
                            )

                            codeFeedback?.let { msg ->
                                Text(
                                    text = msg,
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (codeIsError) EmPalette.AlertRed else EmPalette.Deep
                                )
                            }

                            val applyReady = friendCodeInput.trim().length >= 4
                            Button(
                                onClick = {
                                    val result = store.applyFriendCode(friendCodeInput, userName, userMobile)
                                    result.onSuccess { updated ->
                                        state = updated
                                        friendCodeInput = ""
                                        codeIsError = false
                                        codeFeedback = "${s.refSuccessMsg} (+${ReferralStore.POINTS_FOR_APPLY})"
                                    }.onFailure { err ->
                                        codeIsError = true
                                        codeFeedback = when (err.message) {
                                            "already_applied" -> s.refErrAlready
                                            "self_code" -> s.refErrSelf
                                            else -> s.refErrInvalid
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = if (applyReady) null else BorderStroke(1.2.dp, EmPalette.Deep.copy(alpha = 0.25f)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmPalette.Orange,
                                    contentColor = EmPalette.White,
                                    disabledContainerColor = EmPalette.Mint,
                                    disabledContentColor = EmPalette.Deep
                                ),
                                enabled = applyReady,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("referral_apply_button")
                            ) {
                                Text(
                                    text = s.refApplyButton,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // 6. Activity History Card
            item {
                EmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.refActivity,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = EmPalette.Deep
                            )
                            EmeraldStatusPill(label = "${state.records.size}")
                        }

                        if (state.records.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EmPalette.MintBg, RoundedCornerShape(16.dp))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = s.refEmptyTitle,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = s.refEmptySub,
                                    fontFamily = fontFamily,
                                    fontSize = 12.5.sp,
                                    color = EmPalette.Muted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            state.records.forEachIndexed { idx, record ->
                                ReferralRecordRow(record)
                                if (idx != state.records.lastIndex) {
                                    HorizontalDivider(color = EmPalette.Border)
                                }
                            }
                        }
                    }
                }
            }

            // 7. Offline Note
            item {
                EmeraldWarningCard(
                    text = s.refOfflineNote,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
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
private fun StatMiniContent(value: String, label: String) {
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = JakartaFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = EmPalette.Ink
        )
        Text(
            text = label,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = EmPalette.Deep,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ReferralStepRow(
    stepNo: String,
    icon: ImageVector,
    bgColor: Color,
    text: String
) {
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmPalette.Deep,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = "$stepNo. $text",
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = EmPalette.Ink,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ReferralRecordRow(record: ReferralRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                color = if (record.channel == "Applied Code") EmPalette.Mint else EmPalette.IconYellow,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (record.channel == "Applied Code") Icons.Rounded.CheckCircle else Icons.Rounded.Share,
                        contentDescription = null,
                        tint = EmPalette.Deep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = record.label,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = EmPalette.Ink
                )
                Text(
                    text = "${record.channel} • ${record.dateLabel}",
                    fontFamily = JakartaFont,
                    fontSize = 11.5.sp,
                    color = EmPalette.Muted
                )
            }
        }
        val isSpend = record.points < 0
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isSpend) EmPalette.CardPeach else EmPalette.Mint
        ) {
            Text(
                text = if (isSpend) "${record.points} 🪙" else "+${record.points} 🪙",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = EmPalette.Deep,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
