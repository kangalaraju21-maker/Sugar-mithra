package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SymptomCatalog
import com.example.data.SymptomCheckEntity
import com.example.data.SymptomResultLevel
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.locText
import com.example.utils.pickLangPair
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SoftHeaderWave = EmPalette.Primary
private val TrackMint = EmPalette.PillMint

@Composable
fun SymptomCheckerScreen(
    language: AppLanguage,
    history: List<SymptomCheckEntity>,
    onSaveCheck: (level: SymptomResultLevel, yesSummary: String, triggerDangerAlert: Boolean) -> Unit,
    onFindHospital: () -> Unit,
    onBack: () -> Unit,
    emergencyNumber: String = "108",
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val questions = SymptomCatalog.QUESTIONS
    val answers = remember { mutableStateMapOf<String, Boolean>() }
    var currentIndex by remember { mutableIntStateOf(0) }
    var finishedResult by remember { mutableStateOf<SymptomResultLevel?>(null) }
    val speak = rememberLocalizedSpeaker(language)
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont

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
            .background(EmPalette.MintBg)
            .testTag("symptom_checker_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Deep Emerald Curved Header (#0B4F4A)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(EmPalette.Deep)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            color = SoftHeaderWave.copy(alpha = 0.55f),
                            radius = h * 0.9f,
                            center = Offset(w * 0.94f, h * 0.08f)
                        )
                        val wavePath = Path().apply {
                            moveTo(0f, h * 0.72f)
                            quadraticTo(w * 0.42f, h * 0.52f, w * 0.8f, h * 0.82f)
                            quadraticTo(w * 0.92f, h * 0.9f, w, h * 0.72f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(wavePath, color = EmPalette.Primary.copy(alpha = 0.35f))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = EmPalette.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("symptom_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = EmPalette.Deep,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = locText(language, "I Feel Sick", "నాకు బాగోలేదు", "मेरी तबीयत ठीक नहीं", "எனக்கு உடல்நிலை சரியில்லை", "ನನಗೆ ಹುಷಾರಿಲ್ಲ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                color = EmPalette.White
                            )
                            Text(
                                text = locText(language, "Offline Symptom Checker", "ఆఫ్‌లైన్ లక్షణాల చెకర్", "ऑफ़लाइन लक्षण जांच", "ஆஃப்லைன் அறிகுறி பரிசோதனை", "ಆಫ್‌ಲೈನ್ ರೋಗಲಕ್ಷಣ ತಪಾಸಣೆ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                color = EmPalette.Mint
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Surface(
                            shape = CircleShape,
                            color = EmPalette.White,
                            border = BorderStroke(1.5.dp, EmPalette.Mint),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_symptom_check_icon_1797933518201),
                                contentDescription = locText(language, "Symptom Checker", "లక్షణాల చెకర్", "लक्षण जांच", "அறிகுறி பரிசோதனை", "ರೋಗಲಕ್ಷಣ ತಪಾಸಣೆ"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                    }
                }
            }

            // 2. Small Mint Offline Info Pill
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.dp, EmPalette.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = locText(language, "100% Offline • No AI or Diagnosis", "100% ఆఫ్‌లైన్ • వ్యాధి నిర్ధారణ కాదు", "100% ऑफ़लाइन • रोग निदान नहीं", "100% ஆஃப்லைன் • நோயறிதல் அல்ல", "100% ಆಫ್‌ಲೈನ್ • ರೋಗನಿರ್ಣಯ ಅಲ್ಲ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = EmPalette.Deep
                            )
                        }
                    }
                }
            }

            val result = finishedResult
            if (result == null) {
                val q = questions[currentIndex]
                val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()

                // 3. Green Progress Bar ("ప్రశ్న 1 / 10")
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = locText(
                                    language,
                                    en = "Question ${currentIndex + 1} / ${questions.size}",
                                    te = "ప్రశ్న ${currentIndex + 1} / ${questions.size}",
                                    hi = "प्रश्न ${currentIndex + 1} / ${questions.size}",
                                    ta = "கேள்வி ${currentIndex + 1} / ${questions.size}",
                                    kn = "ಪ್ರಶ್ನೆ ${currentIndex + 1} / ${questions.size}"
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = EmPalette.Primary
                            )
                            Text(
                                text = "${((currentIndex + 1) * 100) / questions.size}%",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = EmPalette.Muted
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = EmPalette.Primary,
                            trackColor = TrackMint
                        )
                    }
                }

                // 4. White Rounded Question Card (Soft shadow, NO red border, light circle + Telugu big + English small + Mint Voice pill)
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("symptom_question_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmPalette.IconYellow,
                                border = BorderStroke(1.5.dp, EmPalette.Border),
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(94.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_symptom_check_icon_1797933518201),
                                    contentDescription = q.en,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = pickLangPair(language, q.en, q.te),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp,
                                lineHeight = 33.sp,
                                color = EmPalette.Ink,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Cream Voice Pill Button (NO blue!)
                            Surface(
                                onClick = { speak(pickLangPair(language, q.en, q.te), q.en, 1) },
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.CardCream,
                                border = BorderStroke(1.2.dp, EmPalette.Border),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("symptom_speak_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Read question",
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = locText(language, "Listen", "వినండి", "सुनें", "கேளுங்கள்", "ಕೇಳಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Deep
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Avunu (White + Red Border) & Kadhu (Deep Green #0B4F4A)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Avunu / Yes — White button with Red border
                        Surface(
                            onClick = { answerCurrent(true) },
                            shape = RoundedCornerShape(20.dp),
                            color = EmPalette.White,
                            border = BorderStroke(2.dp, EmPalette.AlertRed),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 98.dp)
                                .testTag("symptom_yes_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = "Yes",
                                    tint = EmPalette.AlertRed,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = locText(language, "Yes", "అవును", "हाँ", "ஆம்", "ಹೌದು"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.AlertRed
                                )
                            }
                        }

                        // Kadhu / No — Deep Green (#0B4F4A)
                        Surface(
                            onClick = { answerCurrent(false) },
                            shape = RoundedCornerShape(20.dp),
                            color = EmPalette.Deep,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 98.dp)
                                .testTag("symptom_no_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(EmPalette.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "No",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = locText(language, "No", "కాదు", "नहीं", "இல்லை", "ಇಲ್ಲ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = EmPalette.White
                                )
                            }
                        }
                    }
                }

                if (currentIndex > 0) {
                    item {
                        OutlinedButton(
                            onClick = { currentIndex -= 1 },
                            border = BorderStroke(1.2.dp, EmPalette.Border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = EmPalette.Deep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = locText(language, "Previous Question", "ముందు ప్రశ్న", "पिछला प्रश्न", "முந்தைய கேள்வி", "ಹಿಂದಿನ ಪ್ರಶ್ನೆ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = EmPalette.Deep
                            )
                        }
                    }
                }
            } else {
                // Result Summary Card
                item {
                    val isUrgent = result == SymptomResultLevel.RED
                    val badgeColor = if (isUrgent) EmPalette.AlertRed else EmPalette.Primary
                    val cardTint = if (isUrgent) EmPalette.AlertTint else EmPalette.Mint

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardTint,
                        border = BorderStroke(1.8.dp, badgeColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("symptom_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isUrgent) "🚨" else if (result == SymptomResultLevel.YELLOW) "⚠️" else "✅",
                                fontSize = 46.sp
                            )
                            Text(
                                text = result.localizedTitle(language),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                lineHeight = 30.sp,
                                color = badgeColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = locText(language, "Result saved offline", "ఫలితం సేవ్ అయింది", "परिणाम सेव हो गया", "முடிவு சேமிக்கப்பட்டது", "ಫಲಿತಾಂಶ ಉಳಿಸಲಾಗಿದೆ"),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = onFindHospital,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .heightIn(min = 56.dp)
                            .testTag("symptom_find_hospital_button")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hospital_building_1797913271419),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(28.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = locText(language, "Nearest Hospital", "దగ్గరి ఆసుపత్రి చూపించు", "नज़दीकी अस्पताल देखें", "அருகிலுள்ள மருத்துவமனை", "ಹತ್ತಿರದ ಆಸ್ಪತ್ರೆ"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EmPalette.White
                        )
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { resetCheck() },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, EmPalette.Primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .heightIn(min = 52.dp)
                            .testTag("symptom_restart_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = EmPalette.Primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = locText(language, "Check Again", "మళ్లీ చెక్ చేయండి", "फिर से जांचें", "மீண்டும் சரிபார்க்கவும்", "ಮತ್ತೆ ಪರೀಕ್ಷಿಸಿ"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = EmPalette.Deep
                        )
                    }
                }
            }

            // 6. Emergency Card ("Atyavasara sahayam kavala? Call 108")
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmPalette.AlertTint,
                    border = BorderStroke(1.2.dp, EmPalette.AlertRed.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmPalette.White,
                                border = BorderStroke(1.dp, EmPalette.AlertRed.copy(alpha = 0.35f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_emergency_ambulance_1797932589315),
                                    contentDescription = "Emergency",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                            Column {
                                Text(
                                    text = locText(language, "Need emergency help?", "అత్యవసర సహాయం కావాలా?", "आपातकालीन मदद चाहिए?", "அவசர உதவி தேவையா?", "ತುರ್ತು ಸಹಾಯ ಬೇಕೇ?"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = EmPalette.AlertRed
                                )
                                Text(
                                    text = locText(language, "Call $emergencyNumber", "$emergencyNumber కి కాల్ చేయండి", "$emergencyNumber पर कॉल करें", "$emergencyNumber அழைக்கவும்", "$emergencyNumber ಗೆ ಕರೆ ಮಾಡಿ"),
                                    fontFamily = fontFamily,
                                    fontSize = 12.sp,
                                    color = EmPalette.AlertRed.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyNumber"))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("symptom_call_108_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Call $emergencyNumber",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmPalette.White
                            )
                        }
                    }
                }
            }

            // Recent offline checks (clean white cards)
            if (history.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = locText(language, "Recent Checks", "గత చెక్‌లు", "हाल की जांचें", "சமீபத்திய சோதனைகள்", "ಇತ್ತೀಚಿನ ತಪಾಸಣೆಗಳು"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EmPalette.Deep
                        )
                        history.take(5).forEach { entry ->
                            val lvl = SymptomResultLevel.fromCode(entry.resultLevel)
                            val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            val isRed = lvl == SymptomResultLevel.RED
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.White,
                                border = BorderStroke(1.dp, if (isRed) EmPalette.AlertRed.copy(alpha = 0.4f) else EmPalette.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = lvl.localizedTitle(language),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isRed) EmPalette.AlertRed else EmPalette.Deep
                                    )
                                    Text(
                                        text = "${fmt.format(Date(entry.timestamp))} • ${entry.yesSummary}",
                                        fontFamily = JakartaFont,
                                        fontSize = 12.sp,
                                        color = EmPalette.Muted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Small neutral disclaimer chip
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = locText(
                                    language,
                                    en = "Not a substitute for doctor advice",
                                    te = "ఇది డాక్టర్ సలహాకు ప్రత్యామ్నాయం కాదు",
                                    hi = "यह डॉक्टर की सलाह का विकल्प नहीं है",
                                    ta = "இது மருத்துவர் ஆலோசனைக்கு மாற்று அல்ல",
                                    kn = "ಇದು ವೈದ್ಯರ ಸಲಹೆಗೆ ಪರ್ಯಾಯವಲ್ಲ"
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }
            }
        }

        // Persistent Emerald Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.HOME,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
