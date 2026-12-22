package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppScreen
import com.example.data.SahayamUserProfile
import com.example.data.SahayamUserStore
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.data.WaterReminderStore
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.EmergencyDialButton
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SahayamLoginModal
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.components.rememberProfilePhotoPicker
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.GraphPurple
import com.example.ui.theme.GraphPurpleTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealGradientDark
import com.example.ui.theme.TealTint
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    emergencyNumber: String,
    dueTests: List<TestReminderEntity>,
    lowRefillCount: Int = 0,
    userName: String = "",
    profilePhotoPath: String? = null,
    language: AppLanguage = AppLanguage.TE,
    isOnline: Boolean = false,
    pendingSyncCount: Int = 0,
    lastSyncMillis: Long = 0L,
    latestSugarText: String = "--",
    latestBpText: String = "--/--",
    medsTakenToday: Int = 0,
    medsTotalCount: Int = 0,
    onSyncNow: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onOpenLanguageSelect: () -> Unit = {},
    onUpdateProfilePhoto: (String) -> Unit = {},
    onSahayamUserLoggedIn: (SahayamUserProfile) -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onLock: () -> Unit
) {
    val context = LocalContext.current
    val strings = AppStrings.of(language)
    val openProfilePhotoPicker = rememberProfilePhotoPicker(
        onPhotoSaved = onUpdateProfilePhoto
    )
    val userStore = remember(context) { SahayamUserStore(context) }
    var sahayamUser by remember { mutableStateOf(userStore.loadCurrentUser()) }
    var showLoginModal by remember { mutableStateOf(false) }
    var showAvatarMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Curved Teal Gradient Header with warm elder avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.verticalGradient(listOf(PrimaryTeal, TealGradientDark)))
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 54.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    ProfileAvatar(
                        photoPath = profilePhotoPath,
                        size = 66.dp,
                        contentDescription = "Sahayam Profile — tap to change photo",
                        showCameraBadge = true,
                        onClick = openProfilePhotoPicker,
                        modifier = Modifier.testTag("home_profile_avatar_button")
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (userName.isNotBlank()) "నమస్కారం, $userName" else "నమస్కారం 🙏",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.White
                        )
                        Text(
                            text = if (userName.isNotBlank()) "Hello $userName • Sahayam" else "Sahayam • 100% Offline",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onOpenLanguageSelect,
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_language_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Language",
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = onLock,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_lock_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Lock App",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                    // Header Login / లాగిన్ button OR Logged-in User Avatar + Dropdown Menu
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        val activeUser = sahayamUser
                    if (activeUser == null) {
                        Surface(
                            onClick = { showLoginModal = true },
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Color(0xFF0F766E)),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("header_login_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Login,
                                    contentDescription = "Login",
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Login / లాగిన్",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F766E)
                                )
                            }
                        }
                    } else {
                        Box {
                            Surface(
                                onClick = { showAvatarMenu = true },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, Color(0xFFCCFBF1)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("header_user_avatar_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ProfileAvatar(
                                        photoPath = profilePhotoPath,
                                        size = 34.dp,
                                        borderColor = Color(0xFF0F766E),
                                        borderWidth = 1.5.dp,
                                        contentDescription = activeUser.name
                                    )
                                    Text(
                                        text = activeUser.name,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = Color(0xFF0F172A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showAvatarMenu,
                                onDismissRequest = { showAvatarMenu = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = Color(0xFF0F766E))
                                    },
                                    text = {
                                        Text(
                                            text = "నా Profile",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                    },
                                    onClick = {
                                        showAvatarMenu = false
                                        onNavigate(AppScreen.Settings)
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Assessment, contentDescription = null, tint = Color(0xFF0F766E))
                                    },
                                    text = {
                                        Text(
                                            text = "నా Reports",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                    },
                                    onClick = {
                                        showAvatarMenu = false
                                        onNavigate(AppScreen.Graph)
                                    }
                                )
                                HorizontalDivider(color = Color(0xFFE2E8F0))
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Logout, contentDescription = null, tint = Color(0xFF0F172A))
                                    },
                                    text = {
                                        Text(
                                            text = "Logout",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                    },
                                    onClick = {
                                        showAvatarMenu = false
                                        userStore.clearCurrentUser()
                                        sahayamUser = null
                                        Toast.makeText(context, "లాగౌట్ అయ్యారు / Logged out", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                        }
                    }
                }
            }

            // 2. Overlapping Today Health White Card (26dp radius, rich elevation)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-36).dp)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_today_health_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ఈరోజు ఆరోగ్యం",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Today's Health Summary",
                                    fontFamily = JakartaFont,
                                    fontSize = 14.sp,
                                    color = InkSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = { onNavigate(AppScreen.Family) },
                                shape = RoundedCornerShape(14.dp),
                                color = TealTint,
                                border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_offline_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "🔒", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "ఆఫ్‌లైన్ భద్రం",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TealGradientDark
                                        )
                                        Text(
                                            text = "Saved on Phone",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                onClick = { onNavigate(AppScreen.SugarLog) },
                                shape = RoundedCornerShape(18.dp),
                                color = SugarRedTint,
                                border = BorderStroke(1.dp, SugarRed.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("షుగర్ / Sugar", fontFamily = NotoTeluguFont, fontSize = 15.5.sp, color = SugarRed, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(latestSugarText, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = InkPrimary)
                                    Text("mg/dL", fontFamily = JakartaFont, fontSize = 13.sp, color = InkSecondary)
                                }
                            }
                            Surface(
                                onClick = { onNavigate(AppScreen.BpLog) },
                                shape = RoundedCornerShape(18.dp),
                                color = BpBlueTint,
                                border = BorderStroke(1.dp, BpBlue.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("బీపీ / BP", fontFamily = NotoTeluguFont, fontSize = 15.5.sp, color = BpBlue, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(latestBpText, fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = InkPrimary)
                                    Text("mmHg", fontFamily = JakartaFont, fontSize = 13.sp, color = InkSecondary)
                                }
                            }
                        }

                        val medProgress = if (medsTotalCount > 0) medsTakenToday.toFloat() / medsTotalCount.toFloat() else 0f
                        Surface(
                            onClick = { onNavigate(AppScreen.Medicines) },
                            shape = RoundedCornerShape(18.dp),
                            color = MedGreenTint,
                            border = BorderStroke(1.dp, MedGreen.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💊 మందులు / Medicines",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MedGreenDark
                                    )
                                    Text(
                                        text = "$medsTakenToday/$medsTotalCount taken",
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MedGreenDark
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { medProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MedGreen,
                                    trackColor = Color.White
                                )
                            }
                        }

                        // Daily Health Score & Telugu Voice Water Reminder
                        val homeContext = LocalContext.current
                        val speakWater = rememberLocalizedSpeaker(AppLanguage.TE)
                        var waterGlasses by remember { mutableIntStateOf(WaterReminderStore.getTodayGlasses(homeContext)) }
                        val waterGoal = WaterReminderStore.DAILY_GOAL
                        val waterProgress = (waterGlasses.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)
                        val careItemsDone = (if (latestSugarText != "--") 1 else 0) +
                            (if (latestBpText != "--/--") 1 else 0) +
                            (if (medsTotalCount > 0 && medsTakenToday >= medsTotalCount) 1 else 0) +
                            (if (waterGlasses >= 4) 1 else 0)
                        val careBg = when {
                            careItemsDone >= 3 -> MedGreenTint
                            careItemsDone >= 1 -> CautionAmberTint
                            else -> BpBlueTint
                        }
                        val careSummaryTe = when {
                            careItemsDone >= 3 -> "🟢 ఈరోజు ఆరోగ్య స్థితి: చాలా బాగుంది ($careItemsDone/4)"
                            careItemsDone >= 1 -> "🟡 ఈరోజు పనులు: $careItemsDone/4 పూర్తయ్యాయి"
                            else -> "🔵 ఈరోజు ఆరోగ్య నమోదు మొదలుపెట్టండి"
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BpBlueTint,
                            border = BorderStroke(1.dp, BpBlue.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_water_reminder_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = careBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = careSummaryTe,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💧 నీళ్లు / Water",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = BpBlue
                                    )
                                    Text(
                                        text = "$waterGlasses/$waterGoal గ్లాసులు",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = BpBlue
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { waterProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = BpBlue,
                                    trackColor = Color.White
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            waterGlasses = WaterReminderStore.setTodayGlasses(homeContext, waterGlasses - 1)
                                        },
                                        enabled = waterGlasses > 0,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, BpBlue.copy(alpha = 0.5f)),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Remove Glass", tint = BpBlue, modifier = Modifier.size(18.dp))
                                    }
                                    Button(
                                        onClick = {
                                            val updated = WaterReminderStore.setTodayGlasses(homeContext, waterGlasses + 1)
                                            waterGlasses = updated
                                            val cleanName = userName.trim()
                                            val greet = if (cleanName.isNotEmpty()) "$cleanName గారు, " else ""
                                            val speechTe = if (updated >= waterGoal) {
                                                "చాలా బాగుంది! ${greet}ఈరోజు మీరు $waterGoal గ్లాసుల నీళ్లు పూర్తి చేశారు."
                                            } else {
                                                "చాలా మంచిది ${greet}ఈరోజు $updated గ్లాసుల నీళ్లు త్రాగారు."
                                            }
                                            speakWater(speechTe, "Great! You drank $updated glasses of water today.", 1)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("home_add_water_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add Glass", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+1 గ్లాసు", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cleanName = userName.trim()
                                            val greet = if (cleanName.isNotEmpty()) "$cleanName గారు, " else ""
                                            speakWater(
                                                "${greet}ఒక గ్లాసు మంచి నీళ్లు త్రాగండి. ఆరోగ్యానికి చాలా మంచిది.",
                                                "Please drink a glass of clean water.",
                                                1
                                            )
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("home_remind_water_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.5.dp, PrimaryTeal)
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Water Voice Reminder", tint = TealGradientDark, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Alerts (low refill & due lab tests)
                if (lowRefillCount > 0) {
                    AlertBannerRow(
                        emoji = "💊",
                        title = "${strings.refillSoonAlert} ($lowRefillCount)",
                        sub = "5 or fewer tablets left • Tap to Refill",
                        testTag = "home_refill_alert",
                        onClick = { onNavigate(AppScreen.Medicines) }
                    )
                }
                if (dueTests.isNotEmpty()) {
                    val names = dueTests.joinToString(", ") { TestType.fromCode(it.testType).titleTe }
                    AlertBannerRow(
                        emoji = "🧪",
                        title = "${strings.testDueAlert}: $names",
                        sub = "Test due within 7 days • Tap to open Tests",
                        testTag = "home_due_tests_alert",
                        onClick = { onNavigate(AppScreen.Tests) }
                    )
                }

                // 4. Primary 2x2 Grid with BIG 84dp Custom 3D Artwork
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GridFeatureCard(
                            drawableRes = R.drawable.img_sugar_icon_1797827055743,
                            titleTe = "షుగర్ నమోదు",
                            titleEn = "Sugar Log",
                            accent = SugarRed,
                            tint = SugarRedTint,
                            testTag = "home_sugar_button",
                            onClick = { onNavigate(AppScreen.SugarLog) },
                            modifier = Modifier.weight(1f)
                        )
                        GridFeatureCard(
                            drawableRes = R.drawable.img_bp_icon_1797827056471,
                            titleTe = "బీపీ నమోదు",
                            titleEn = "BP Log",
                            accent = BpBlue,
                            tint = BpBlueTint,
                            testTag = "home_bp_button",
                            onClick = { onNavigate(AppScreen.BpLog) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GridFeatureCard(
                            drawableRes = R.drawable.img_meds_icon_1797827056334,
                            titleTe = "నా మందులు",
                            titleEn = "Medicines",
                            accent = MedGreen,
                            tint = MedGreenTint,
                            testTag = "home_medicines_button",
                            onClick = { onNavigate(AppScreen.Medicines) },
                            modifier = Modifier.weight(1f)
                        )
                        GridFeatureCard(
                            drawableRes = R.drawable.img_graph_icon_1797827056585,
                            titleTe = "నా గ్రాఫ్",
                            titleEn = "Graph & PDF",
                            accent = GraphPurple,
                            tint = GraphPurpleTint,
                            testTag = "home_graph_button",
                            onClick = { onNavigate(AppScreen.Graph) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. Emergency Services Horizontal Row
                Text(
                    text = "అత్యవసర సేవలు / Emergency Services",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = InkPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickServiceCard(
                        emoji = "🤒",
                        titleTe = "నాకు బాగోలేదు",
                        titleEn = "Symptoms",
                        bgColor = SugarRedTint,
                        borderColor = SugarRed.copy(alpha = 0.45f),
                        testTag = "home_symptom_checker_button",
                        onClick = { onNavigate(AppScreen.SymptomChecker) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceCard(
                        emoji = "⛑️",
                        titleTe = "ప్రథమ చికిత్స",
                        titleEn = "First Aid",
                        bgColor = CautionAmberTint,
                        borderColor = CautionAmber.copy(alpha = 0.45f),
                        testTag = "home_first_aid_button",
                        onClick = { onNavigate(AppScreen.FirstAid) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickServiceCard(
                        emoji = "🏥",
                        titleTe = "ఆసుపత్రి & స్టోర్",
                        titleEn = "Hospital & Store",
                        bgColor = TealTint,
                        borderColor = PrimaryTeal.copy(alpha = 0.45f),
                        testTag = "home_clinics_button",
                        onClick = { onNavigate(AppScreen.NearestClinics) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 6. Daily Care Clean List
                Text(
                    text = "రోజువారీ సంరక్షణ / Daily Care",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = InkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderStone),
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        DailyCareListRow("🆘", "అత్యవసర కార్డు", "Emergency Card", "home_emergency_card_chip") {
                            onNavigate(AppScreen.EmergencyCard)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = BorderStone.copy(alpha = 0.65f))
                        DailyCareListRow("👨‍👩‍👧", "కుటుంబం (Live Sync)", "Family Live Sync & Code Share", "home_family_button") {
                            onNavigate(AppScreen.Family)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = BorderStone.copy(alpha = 0.65f))
                        DailyCareListRow("👨‍⚕️", "డాక్టర్ బుకింగ్", "Telemedicine & Appointments", "home_telemedicine_button") {
                            onNavigate(AppScreen.Telemedicine)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = BorderStone.copy(alpha = 0.65f))
                        DailyCareListRow("🍚", "ఇది తినొచ్చా", "Food Guide (40+ Foods)", "home_food_button") {
                            onNavigate(AppScreen.Food)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = BorderStone.copy(alpha = 0.65f))
                        DailyCareListRow("🧪", "టెస్టులు", "HbA1c, Lipid, Kidney Tests", "home_tests_button") {
                            onNavigate(AppScreen.Tests)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = BorderStone.copy(alpha = 0.65f))
                        DailyCareListRow("🚶", "నడక", "Walking Tracker", "home_walking_button") {
                            onNavigate(AppScreen.Walking)
                        }
                    }
                }

                // 7. Big Red Bottom Emergency Button + Disclaimer
                EmergencyDialButton(emergencyNumber = emergencyNumber)
                DisclaimerFooter(language = language)

                // Breathing room for taller floating Bottom Nav
                Spacer(modifier = Modifier.height(118.dp))
            }
        }
    }

    if (showLoginModal) {
        SahayamLoginModal(
            onDismiss = { showLoginModal = false },
            onLoginSuccess = { profile ->
                showLoginModal = false
                sahayamUser = profile
                Toast.makeText(
                    context,
                    "లాగిన్ అయ్యారు, స్వాగతం ${profile.name} గారు",
                    Toast.LENGTH_LONG
                ).show()
                onSahayamUserLoggedIn(profile)
            }
        )
    }
}

@Composable
private fun GridFeatureCard(
    drawableRes: Int,
    titleTe: String,
    titleEn: String,
    accent: Color,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 178.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(26.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.28f)),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = tint,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.22f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(84.dp)
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                )
            }
            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 27.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = titleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = accent,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickServiceCard(
    emoji: String,
    titleTe: String,
    titleEn: String,
    bgColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 128.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 38.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 19.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = titleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DailyCareListRow(
    emoji: String,
    titleTe: String,
    titleEn: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 78.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(TealTint, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTe,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    color = InkPrimary
                )
                Text(
                    text = titleEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = PrimaryTeal,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun AlertBannerRow(
    emoji: String,
    title: String,
    sub: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = CautionAmberTint,
        border = BorderStroke(1.5.dp, CautionAmber)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary
                )
                Text(
                    text = sub,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = CautionAmber
            )
        }
    }
}
