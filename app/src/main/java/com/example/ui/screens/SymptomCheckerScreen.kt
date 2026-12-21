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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SymptomCatalog
import com.example.data.SymptomCheckEntity
import com.example.data.SymptomResultLevel
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SymptomCheckerScreen(
    language: AppLanguage,
    history: List<SymptomCheckEntity>,
    onSaveCheck: (level: SymptomResultLevel, yesSummary: String, triggerDangerAlert: Boolean) -> Unit,
    onFindHospital: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val questions = SymptomCatalog.QUESTIONS
    val answers = remember { mutableStateMapOf<String, Boolean>() }
    var currentIndex by remember { mutableIntStateOf(0) }
    var finishedResult by remember { mutableStateOf<SymptomResultLevel?>(null) }
    val speak = rememberLocalizedSpeaker(language)

    fun resetCheck() {
        answers.clear()
        currentIndex = 0
        finishedResult = null
    }

    fun answerCurrent(isYes: Boolean) {
        val question = questions[currentIndex]
        answers[question.id] = isYes
        if (isYes && question.immediateRed) {
            val summary = SymptomCatalog.summaryOfYesAnswers(answers)
            finishedResult = SymptomResultLevel.RED
            onSaveCheck(SymptomResultLevel.RED, summary, true)
            return
        }
        if (currentIndex + 1 < questions.size) {
            currentIndex += 1
        } else {
            val result = SymptomCatalog.evaluate(answers)
            val summary = SymptomCatalog.summaryOfYesAnswers(answers)
            finishedResult = result
            onSaveCheck(result, summary, result == SymptomResultLevel.RED)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .testTag("symptom_checker_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            SahayamTopBar(
                titleTe = "నాకు బాగోలేదు",
                titleEn = "I Feel Sick — Offline Checker",
                accentColor = SugarRed,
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftCreamSurface,
                    border = BorderStroke(1.5.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "100% Offline • వ్యాధి నిర్ధారణ కాదు / No AI or Disease Diagnosis",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                val result = finishedResult
                if (result == null) {
                    val q = questions[currentIndex]
                    val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ప్రశ్న ${currentIndex + 1} / ${questions.size}  •  Question ${currentIndex + 1} of ${questions.size}",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkSecondary
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = SugarRed,
                            trackColor = BorderStone
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.5.dp, if (q.immediateRed) SugarRed else BpBlue),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("symptom_question_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = q.emoji, fontSize = 54.sp)
                            Text(
                                text = q.primaryText(language),
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                lineHeight = 36.sp,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = q.secondaryText(language),
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 19.sp,
                                lineHeight = 25.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = { speak(q.primaryText(language), q.en, 1) },
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .testTag("symptom_speak_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, BpBlue)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Read question", tint = BpBlue)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🔊 వినండి / Voice",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = BpBlue
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { answerCurrent(true) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 90.dp)
                                .testTag("symptom_yes_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SugarRed,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(2.5.dp, SugarRedDark)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(30.dp))
                                Text(
                                    text = SymptomCatalog.yesButtonPrimary(language),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                                Text(
                                    text = "Yes",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Button(
                            onClick = { answerCurrent(false) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 90.dp)
                                .testTag("symptom_no_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedGreen,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(2.5.dp, MedGreenDark)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(30.dp))
                                Text(
                                    text = SymptomCatalog.noButtonPrimary(language),
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                                Text(
                                    text = "No",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = { currentIndex -= 1 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "⬅️ ముందు ప్రశ్న / Previous Question",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = InkPrimary
                            )
                        }
                    }
                } else {
                    val (cardBg, cardBorder, textColor, badgeEmoji) = when (result) {
                        SymptomResultLevel.RED -> QuadStyle(SugarRedTint, EmergencyCrimson, SugarRedDark, "🚨")
                        SymptomResultLevel.YELLOW -> QuadStyle(CautionAmberTint, CautionAmber, Color(0xFF92400E), "🟡")
                        SymptomResultLevel.GREEN -> QuadStyle(MedGreenTint, MedGreen, MedGreenDark, "🟢")
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardBg,
                        border = BorderStroke(3.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("symptom_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = badgeEmoji, fontSize = 48.sp)
                            Text(
                                text = result.localizedTitle(language),
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 34.sp,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = result.secondaryTitle(language),
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "ఫలితం సేవ్ అయింది / Result saved offline",
                                fontFamily = NotoTeluguFont,
                                fontSize = 14.sp,
                                color = InkSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onFindHospital,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 66.dp)
                            .testTag("symptom_find_hospital_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0F766E),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "🏥 దగ్గరి ఆసుపత్రి చూపించు / Nearest Hospital",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { resetCheck() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("symptom_restart_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, BpBlue)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = BpBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "మళ్లీ చెక్ చేయండి / Check Again",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = BpBlue
                        )
                    }
                }

                // Recent offline symptom check history
                if (history.isNotEmpty()) {
                    Text(
                        text = "గత చెక్‌లు / Recent Checks",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkPrimary
                    )
                    history.take(5).forEach { entry ->
                        val lvl = SymptomResultLevel.fromCode(entry.resultLevel)
                        val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                        val (bg, fg, emoji) = when (lvl) {
                            SymptomResultLevel.RED -> Triple(SugarRedTint, SugarRedDark, "🚨")
                            SymptomResultLevel.YELLOW -> Triple(CautionAmberTint, Color(0xFF92400E), "🟡")
                            SymptomResultLevel.GREEN -> Triple(MedGreenTint, MedGreenDark, "🟢")
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, fg.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "$emoji ${lvl.titleTe}",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = fg
                                )
                                Text(
                                    text = "${fmt.format(Date(entry.timestamp))} • ${entry.yesSummary}",
                                    fontFamily = JakartaFont,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(72.dp))
                DisclaimerFooter(language = language)
            }
        }
    }
}

private data class QuadStyle(
    val bg: Color,
    val border: Color,
    val text: Color,
    val emoji: String
)
