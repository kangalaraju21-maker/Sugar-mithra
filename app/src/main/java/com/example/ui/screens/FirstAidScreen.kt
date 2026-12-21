package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FirstAidCatalog
import com.example.data.FirstAidGuide
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.EmergencyDarkRed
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
import com.example.utils.HealthSafetyUtils

@Composable
fun FirstAidScreen(
    emergencyNumber: String,
    language: AppLanguage,
    onBack: () -> Unit
) {
    val guides = remember(emergencyNumber) { FirstAidCatalog.guidesForEmergencyNumber(emergencyNumber) }
    var selectedGuide by remember { mutableStateOf<FirstAidGuide?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val speak = rememberLocalizedSpeaker(language)

    BackHandler {
        if (selectedGuide != null) {
            selectedGuide = null
            stepIndex = 0
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("first_aid_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            val active = selectedGuide
            SahayamTopBar(
                titleTe = active?.titleTe ?: "ప్రథమ చికిత్స",
                titleEn = active?.titleEn ?: "First Aid Guides (Offline)",
                accentColor = EmergencyCrimson,
                onBack = {
                    if (active != null) {
                        selectedGuide = null
                        stepIndex = 0
                    } else {
                        onBack()
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Emergency call first banner always visible
                Surface(
                    onClick = { HealthSafetyUtils.dialPhone(context, emergencyNumber) },
                    shape = RoundedCornerShape(16.dp),
                    color = SugarRedTint,
                    border = BorderStroke(2.dp, EmergencyCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("first_aid_call_emergency_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Call $emergencyNumber",
                            tint = EmergencyDarkRed,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ముందు $emergencyNumber కి కాల్ చేయండి / Call $emergencyNumber first",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmergencyDarkRed
                        )
                    }
                }

                if (active == null) {
                    // 8 big emoji cards in 2-column grid
                    guides.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { guide ->
                                Surface(
                                    onClick = {
                                        selectedGuide = guide
                                        stepIndex = 0
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 128.dp)
                                        .testTag("first_aid_card_${guide.id}"),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(2.dp, BorderStone),
                                    shadowElevation = 3.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = guide.emoji, fontSize = 40.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = guide.titleTe,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            lineHeight = 24.sp,
                                            color = InkPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = guide.titleEn,
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = InkSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    val step = active.steps[stepIndex]
                    val progress = (stepIndex + 1).toFloat() / active.steps.size.toFloat()

                    Text(
                        text = "${active.emoji} స్టెప్ ${stepIndex + 1} / ${active.steps.size}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = SugarRed
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = EmergencyCrimson,
                        trackColor = BorderStone
                    )

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.5.dp, if (stepIndex == 0) EmergencyCrimson else BpBlue),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("first_aid_step_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = active.emoji, fontSize = 52.sp)
                            Text(
                                text = step.stepTe,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 35.sp,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = step.stepEn,
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = { speak(step.stepTe, step.stepEn, 1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 66.dp)
                            .testTag("first_aid_voice_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BpBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Voice", modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🔊 వినండి / Voice",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (stepIndex > 0) stepIndex -= 1 },
                            enabled = stepIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                                .testTag("first_aid_prev_button"),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.dp, BorderStone)
                        ) {
                            Text(
                                text = "⬅️ వెనుకకు\nPrev",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(
                            onClick = {
                                if (stepIndex + 1 < active.steps.size) {
                                    stepIndex += 1
                                } else {
                                    selectedGuide = null
                                    stepIndex = 0
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                                .testTag("first_aid_next_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (stepIndex + 1 < active.steps.size) "తర్వాత ➡️\nNext" else "పూర్తయింది ✓\nDone",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(72.dp))
                DisclaimerFooter(language = language)
            }
        }
    }
}
