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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodItem
import com.example.data.FoodTrafficLight
import com.example.data.IndianFoodCatalog
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.GraphOrange
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg

@Composable
fun FoodScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf<FoodTrafficLight?>(null) }

    val filteredFoods = remember(searchQuery, levelFilter) {
        IndianFoodCatalog.ALL_FOODS.filter { food ->
            food.matches(searchQuery) && (levelFilter == null || food.level == levelFilter)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            SahayamTopBar(
                titleTe = "ఇది తినొచ్చా?",
                titleEn = "Can I Eat This? (Indian Food Guide)",
                accentColor = GraphOrange,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(10.dp)) }

                // Red general info disclaimer
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SugarRedTint,
                        border = BorderStroke(2.dp, EmergencyCrimson)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = EmergencyCrimson,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "ఇది సాధారణ సమాచారం మాత్రమే. మీ డాక్టర్ / డైటీషియన్ సలహా ముఖ్యం.",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    color = SugarRedDark
                                )
                                Text(
                                    text = "General information only. Always follow your doctor / dietitian advice.",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = SugarRed
                                )
                            }
                        }
                    }
                }

                // Search box
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = GraphOrange)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                "భోజనం వెతకండి / Search food",
                                fontFamily = NotoTeluguFont,
                                fontSize = 17.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("food_search_input")
                    )
                }

                // Traffic light filter row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FoodTrafficLight.entries.forEach { light ->
                            val selected = levelFilter == light
                            val (bg, border, ink) = when (light) {
                                FoodTrafficLight.LOW -> Triple(MedGreenTint, MedGreen, MedGreenDark)
                                FoodTrafficLight.MEDIUM -> Triple(CautionAmberTint, CautionAmber, InkPrimary)
                                FoodTrafficLight.HIGH -> Triple(SugarRedTint, SugarRed, SugarRedDark)
                            }
                            Surface(
                                onClick = {
                                    levelFilter = if (selected) null else light
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) bg else SurfaceWhite,
                                border = BorderStroke(if (selected) 2.5.dp else 1.5.dp, if (selected) border else BorderStone)
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${light.emoji} ${light.labelTe}",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = ink
                                    )
                                    Text(
                                        text = light.labelEn,
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredFoods.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.5.dp, BorderStone)
                        ) {
                            Text(
                                text = "భోజనం కనుగొనబడలేదు / No matching food found",
                                fontFamily = NotoTeluguFont,
                                fontSize = 19.sp,
                                color = InkSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredFoods) { food ->
                        FoodItemCard(food = food)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    DisclaimerFooter()
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun FoodItemCard(food: FoodItem) {
    val (bg, border, textColor) = when (food.level) {
        FoodTrafficLight.LOW -> Triple(MedGreenTint, MedGreen, MedGreenDark)
        FoodTrafficLight.MEDIUM -> Triple(CautionAmberTint, CautionAmber, InkPrimary)
        FoodTrafficLight.HIGH -> Triple(SugarRedTint, SugarRed, SugarRedDark)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, border.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = food.emoji,
                    fontSize = 36.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.nameTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 28.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "${food.nameEn} • ${food.servingTe}",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = InkSecondary
                    )
                }
                Surface(
                    color = bg,
                    border = BorderStroke(1.5.dp, border),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${food.level.emoji} ${food.level.labelTe}",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textColor
                        )
                        Text(
                            text = food.level.labelEn,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = textColor
                        )
                    }
                }
            }

            Surface(
                color = bg.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "${food.servingTe}: ${food.carbsGrams}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "💡 ${food.tipTe}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = food.tipEn,
                        fontFamily = JakartaFont,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}
