package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FoodItem
import com.example.data.FoodTrafficLight
import com.example.data.IndianFoodCatalog
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont

// Badge dot & tiny pill tints strictly for the small right-side indicator only
private val BadgeLowBg = EmPalette.PillMint
private val BadgeLowDot = EmPalette.Primary
private val BadgeLowInk = EmPalette.Deep

private val BadgeMedBg = EmPalette.WarnYellowTint
private val BadgeMedDot = EmPalette.Deep
private val BadgeMedInk = EmPalette.Deep

private val BadgeHighBg = EmPalette.AlertTint
private val BadgeHighDot = EmPalette.AlertRed
private val BadgeHighInk = EmPalette.AlertRed

private val SoftHeaderWave = EmPalette.Primary

@Composable
fun FoodScreen(
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf<FoodTrafficLight?>(null) }

    val filteredFoods = remember(searchQuery, levelFilter) {
        IndianFoodCatalog.ALL_FOODS.filter { food ->
            food.matches(searchQuery) && (levelFilter == null || food.level == levelFilter)
        }
    }

    val shareGuide: () -> Unit = {
        val shareText = buildString {
            appendLine("సహాయం - ఇది తినొచ్చా? (Indian Food Guide)")
            appendLine("• తక్కువ కార్బ్స్ (Low): సాంబార్, పప్పు, పెరుగు, గుడ్డు, జామ, బెండకాయ")
            appendLine("• మధ్యమం (Medium): బ్రౌన్ రైస్, చపాతీ, ఇడ్లీ, దోస, ఉప్మా")
            appendLine("• ఎక్కువ (High): అన్నం, బిర్యానీ, అరటిపండు, మామిడి, స్వీట్")
            append("ఇది సాధారణ సమాచారం మాత్రమే.")
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "Share Food Guide"))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("food_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 114.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Deep Emerald Curved Header (#0B4F4A) + Overlapping Light Mint Info Box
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
                                color = SoftHeaderWave.copy(alpha = 0.5f),
                                radius = h * 0.95f,
                                center = Offset(w * 0.92f, h * 0.1f)
                            )
                            val wavePath = Path().apply {
                                moveTo(0f, h * 0.72f)
                                quadraticTo(w * 0.4f, h * 0.48f, w * 0.78f, h * 0.78f)
                                quadraticTo(w * 0.92f, h * 0.88f, w, h * 0.68f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wavePath, color = EmPalette.Primary.copy(alpha = 0.35f))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("food_back_button")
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

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "ఇది తినొచ్చా?",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 23.sp,
                                        color = EmPalette.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.RestaurantMenu,
                                        contentDescription = null,
                                        tint = EmPalette.Mint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Can I Eat This? (Indian Food Guide)",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = EmPalette.Mint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                onClick = shareGuide,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share Food Guide",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Light Mint Info Box replacing the old red warning box
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.CardCream,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 112.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(EmPalette.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Info",
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ఇది సాధారణ సమాచారం మాత్రమే.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = "మీ డాక్టర్ / డైటీషియన్ సలహా ముఖ్యం.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = EmPalette.Deep
                                )
                                Text(
                                    text = "General information only. Always follow your doctor / dietitian advice.",
                                    fontFamily = JakartaFont,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Muted,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // 2. Clean Search Bar + Filter Reset Circle Button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = EmPalette.Muted
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "భోజనం వెతకండి / Search food",
                                fontFamily = NotoTeluguFont,
                                fontSize = 15.sp,
                                color = EmPalette.Muted
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = NotoTeluguFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmPalette.Ink
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmPalette.Primary,
                            unfocusedBorderColor = EmPalette.Border,
                            focusedContainerColor = EmPalette.White,
                            unfocusedContainerColor = EmPalette.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("food_search_input")
                    )

                    Surface(
                        onClick = {
                            searchQuery = ""
                            levelFilter = null
                        },
                        shape = CircleShape,
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Reset filters",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // 3. Filter Chips Row: Anni | Takkuva | Madhyamam | Ekkuva (Selected = Deep Green #0B4F4A)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoodFilterChip(
                        labelTe = "అన్నీ",
                        labelEn = "All",
                        selected = levelFilter == null,
                        dotColor = null,
                        showGridIcon = true,
                        onClick = { levelFilter = null },
                        testTag = "food_filter_all"
                    )
                    FoodFilterChip(
                        labelTe = "తక్కువ",
                        labelEn = "Low",
                        selected = levelFilter == FoodTrafficLight.LOW,
                        dotColor = BadgeLowDot,
                        showGridIcon = false,
                        onClick = { levelFilter = FoodTrafficLight.LOW },
                        testTag = "food_filter_low"
                    )
                    FoodFilterChip(
                        labelTe = "మధ్యమం",
                        labelEn = "Medium",
                        selected = levelFilter == FoodTrafficLight.MEDIUM,
                        dotColor = BadgeMedDot,
                        showGridIcon = false,
                        onClick = { levelFilter = FoodTrafficLight.MEDIUM },
                        testTag = "food_filter_medium"
                    )
                    FoodFilterChip(
                        labelTe = "ఎక్కువ",
                        labelEn = "High",
                        selected = levelFilter == FoodTrafficLight.HIGH,
                        dotColor = BadgeHighDot,
                        showGridIcon = false,
                        onClick = { levelFilter = FoodTrafficLight.HIGH },
                        testTag = "food_filter_high"
                    )
                }
            }

            // 4. White Rounded 20px Food Cards
            if (filteredFoods.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "భోజనం కనుగొనబడలేదు / No matching food found",
                            fontFamily = NotoTeluguFont,
                            fontSize = 17.sp,
                            color = EmPalette.Muted,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(
                    items = filteredFoods,
                    key = { "${it.nameEn}_${it.nameTe}" }
                ) { food ->
                    FoodItemCard(
                        food = food,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // Persistent Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.HOME,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun FoodFilterChip(
    labelTe: String,
    labelEn: String,
    selected: Boolean,
    dotColor: Color?,
    showGridIcon: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) EmPalette.Deep else EmPalette.White,
        border = BorderStroke(1.dp, if (selected) EmPalette.Deep else EmPalette.Border),
        shadowElevation = if (selected) 2.dp else 1.dp,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (showGridIcon) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = null,
                    tint = if (selected) EmPalette.White else EmPalette.Primary,
                    modifier = Modifier.size(16.dp)
                )
            } else if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(if (selected) EmPalette.White else dotColor)
                )
            }
            Text(
                text = "$labelTe $labelEn",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = if (selected) EmPalette.White else EmPalette.Ink,
                maxLines = 1
            )
        }
    }
}

@DrawableRes
private fun foodPhotoRes(food: FoodItem): Int? {
    return when (food.nameEn) {
        "Rice (White)" -> R.drawable.img_food_white_rice_1797908382417
        "Brown Rice" -> R.drawable.img_food_brown_rice_1797908380139
        "Idli" -> R.drawable.img_food_idli_1797908381998
        "Dosa" -> R.drawable.img_food_dosa_1797908382852
        "Banana", "Apple" -> R.drawable.img_food_banana_1797908382745
        else -> null
    }
}

@Composable
private fun FoodItemCard(
    food: FoodItem,
    modifier: Modifier = Modifier
) {
    val (badgeBg, badgeDot, badgeInk) = when (food.level) {
        FoodTrafficLight.LOW -> Triple(BadgeLowBg, BadgeLowDot, BadgeLowInk)
        FoodTrafficLight.MEDIUM -> Triple(BadgeMedBg, BadgeMedDot, BadgeMedInk)
        FoodTrafficLight.HIGH -> Triple(BadgeHighBg, BadgeHighDot, BadgeHighInk)
    }
    val photoRes = remember(food.nameEn) { foodPhotoRes(food) }

    // Pure White 20px rounded card — colored badge ONLY on the top-right corner
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmPalette.White,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Large round food photo (no Material icon)
            if (photoRes != null) {
                Surface(
                    shape = CircleShape,
                    color = EmPalette.MintBg,
                    border = BorderStroke(1.5.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(82.dp)
                ) {
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = food.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = EmPalette.IconYellow,
                    border = BorderStroke(1.5.dp, EmPalette.Border),
                    modifier = Modifier.size(82.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = food.emoji,
                            fontSize = 42.sp
                        )
                    }
                }
            }

            // Right side content column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Title row + small status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Text(
                            text = food.nameTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = EmPalette.Deep
                        )
                        Text(
                            text = "${food.nameEn} • ${food.servingTe}",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = EmPalette.Muted,
                            maxLines = 2
                        )
                    }

                    // Small traffic-light badge pill ONLY (no full card tint!)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeDot.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(badgeDot)
                                )
                                Text(
                                    text = food.level.labelTe,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = badgeInk
                                )
                            }
                            Text(
                                text = food.level.labelEn,
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                color = badgeInk
                            )
                        }
                    }
                }

                // Carbs small pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border)
                ) {
                    Text(
                        text = "${food.servingTe}: ${food.carbsGrams}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = EmPalette.Ink,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Light Mint tip box (Telugu + English)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmPalette.Mint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = EmPalette.Primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = food.tipTe,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = EmPalette.Deep
                            )
                            Text(
                                text = food.tipEn,
                                fontFamily = JakartaFont,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = EmPalette.Muted
                            )
                        }
                    }
                }
            }
        }
    }
}
