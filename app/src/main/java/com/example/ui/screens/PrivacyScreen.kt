package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.AppStrings

@Composable
fun PrivacyScreen(
    language: AppLanguage,
    onBuildBackupJson: () -> String,
    onVerifyPin: (String) -> Boolean,
    onDeleteAllData: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = AppStrings.of(language)
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    val downloadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onNotify("మీ డేటా డౌన్‌లోడ్ అయింది / Data downloaded")
            } catch (_: Throwable) {
                onNotify("డౌన్‌లోడ్ విఫలమైంది / Download failed")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .navigationBarsPadding()
            .testTag("privacy_screen")
    ) {
        SahayamTopBar(
            titleTe = "HIPAA / DPDP గోప్యత",
            titleEn = "Privacy & Your Data",
            accentColor = CardTeal,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardTealTint,
                border = BorderStroke(2.dp, CardTeal),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceWhite,
                            border = BorderStroke(1.5.dp, CardTeal.copy(alpha = 0.35f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_health_shield_1797913273586),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "మీ డేటా భద్రత / Your Privacy",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = InkPrimary
                        )
                    }
                    Text(
                        text = strings.privacyNoticePrimary,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 27.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = strings.privacyNoticeSecondary,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = InkSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, BorderStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "• No cloud server / No internet permission",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "• Protected locally by your 4-digit PIN",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "• You control export and permanent deletion anytime",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = InkPrimary
                    )
                }
            }

            Button(
                onClick = { downloadLauncher.launch("sahayam_my_data.json") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("privacy_download_data_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "డేటా డౌన్‌లోడ్ / Download My Data",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }

            Button(
                onClick = {
                    pinInput = ""
                    pinError = null
                    showDeleteDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("privacy_delete_all_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SugarRed)
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "డేటా తుడిచేయి / Delete All Data",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(70.dp))
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            DisclaimerFooter(language = language)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "అన్ని వివరాలు తుడిచేయాలా?",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = SugarRed
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Confirm by entering your 4-digit PIN. This permanently deletes all local Sugar, BP, Weight, Medicine, Walk, and Booking data.",
                        fontFamily = JakartaFont,
                        fontSize = 14.sp,
                        color = InkPrimary
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it.filter(Char::isDigit) },
                        label = { Text("4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_confirm_pin_input")
                    )
                    if (!pinError.isNullOrBlank()) {
                        Surface(color = SugarRedTint, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = pinError.orEmpty(),
                                color = EmergencyCrimson,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onVerifyPin(pinInput)) {
                            showDeleteDialog = false
                            onDeleteAllData()
                        } else {
                            pinError = "తప్పు పిన్ / Wrong PIN"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SugarRed),
                    modifier = Modifier.testTag("delete_confirm_yes_button")
                ) {
                    Text("తుడిచేయి / Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("రద్దు / Cancel")
                }
            }
        )
    }
}
