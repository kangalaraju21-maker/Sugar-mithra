package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MedicineCatalog
import com.example.data.MedicineCategory
import com.example.data.MedicineOption
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.BpBlueDark
import com.example.ui.theme.BpBlueTint
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InsulinPurple
import com.example.ui.theme.InsulinPurpleDark
import com.example.ui.theme.InsulinPurpleTint
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedDark
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg

data class CategoryColors(
    val primary: Color,
    val dark: Color,
    val tint: Color
)

fun categoryColors(category: MedicineCategory): CategoryColors = when (category) {
    MedicineCategory.SUGAR -> CategoryColors(SugarRed, SugarRedDark, SugarRedTint)
    MedicineCategory.BP -> CategoryColors(BpBlue, BpBlueDark, BpBlueTint)
    MedicineCategory.INSULIN -> CategoryColors(InsulinPurple, InsulinPurpleDark, InsulinPurpleTint)
}

@Composable
fun MedicineSafetyBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("medicine_safety_banner"),
        shape = RoundedCornerShape(16.dp),
        color = SugarRedTint,
        border = BorderStroke(2.dp, EmergencyCrimson)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = "హెచ్చరిక / Safety",
                tint = EmergencyCrimson,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "డాక్టర్ రాసిన మందు మాత్రమే ఎంచుకోండి. మీ అంతట మీరు మందు మొదలుపెట్టకండి, ఆపకండి.",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    color = SugarRedDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Select only doctor-prescribed medicine. Do not start or stop on your own.",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    color = SugarRed
                )
            }
        }
    }
}

@Composable
fun MedicineCategoryTabs(
    selected: MedicineCategory,
    onSelect: (MedicineCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MedicineCategory.entries.forEach { category ->
            val colors = categoryColors(category)
            val isSelected = selected == category
            Surface(
                onClick = { onSelect(category) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 72.dp)
                    .testTag("medicine_tab_${category.code.lowercase()}"),
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) colors.primary else SurfaceWhite,
                border = BorderStroke(
                    width = if (isSelected) 3.dp else 2.dp,
                    color = if (isSelected) colors.dark else colors.primary.copy(alpha = 0.45f)
                ),
                shadowElevation = if (isSelected) 4.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = category.labelTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 21.sp,
                        color = if (isSelected) Color.White else colors.dark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = category.labelEn,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        color = if (isSelected) Color.White.copy(alpha = 0.94f) else InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun SearchableMedicineDropdownDialog(
    category: MedicineCategory,
    selectedOption: MedicineOption?,
    onSelect: (MedicineOption) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = categoryColors(category)
    var searchQuery by remember { mutableStateOf("") }
    val allOptions = remember(category) { MedicineCatalog.listFor(category) }
    val filteredOptions = remember(allOptions, searchQuery) {
        allOptions.filter { it.matches(searchQuery) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 28.dp)
                .testTag("medicine_search_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = WarmPaperBg,
            border = BorderStroke(3.dp, colors.primary),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = category.labelTe,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = colors.dark
                        )
                        Text(
                            text = "Tap a medicine from the list",
                            fontFamily = JakartaFont,
                            fontSize = 14.sp,
                            color = InkSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("medicine_picker_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "మూసివేయి / Close",
                            tint = InkPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Prominent search box on top of dropdown
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medicine_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "వెతకండి / Search",
                            tint = colors.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    tint = InkSecondary
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = "మందు పేరు వెతకండి / Search medicine",
                            fontFamily = NotoTeluguFont,
                            fontSize = 16.sp,
                            color = InkSecondary
                        )
                    }
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filteredOptions.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "మందు కనుగొనబడలేదు / No match found",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(filteredOptions) { option ->
                            val isSelected = selectedOption?.displayKey == option.displayKey
                            Surface(
                                onClick = {
                                    onSelect(option)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) colors.tint else SurfaceWhite,
                                border = BorderStroke(
                                    width = if (isSelected) 2.5.dp else 1.5.dp,
                                    color = if (isSelected) colors.primary else BorderStone
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.teluguName,
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            lineHeight = 28.sp,
                                            color = if (option.isOther) colors.dark else InkPrimary
                                        )
                                        Text(
                                            text = if (option.brands.isNotBlank()) {
                                                "${option.englishName} (${option.brands})"
                                            } else {
                                                option.englishName
                                            },
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.5.sp,
                                            lineHeight = 19.sp,
                                            color = InkSecondary
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = colors.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoseDropdownDialog(
    selectedDose: String,
    accentColor: Color,
    accentDark: Color,
    accentTint: Color,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("medicine_dose_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = WarmPaperBg,
            border = BorderStroke(2.5.dp, accentColor)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "మోతాదు / Dose",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = accentDark
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkPrimary)
                    }
                }
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MedicineCatalog.TABLET_DOSES) { dose ->
                        val isSelected = dose == selectedDose
                        Surface(
                            onClick = {
                                onSelect(dose)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) accentTint else SurfaceWhite,
                            border = BorderStroke(2.dp, if (isSelected) accentColor else BorderStone)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dose,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = if (isSelected) accentDark else InkPrimary
                                )
                                if (isSelected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = accentColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PickerDropdownButton(
    labelTe: String,
    labelEn: String,
    valueTe: String,
    valueSub: String,
    accentColor: Color,
    accentTint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$labelTe / $labelEn",
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InkPrimary
        )
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 74.dp)
                .testTag(testTag),
            shape = RoundedCornerShape(16.dp),
            color = if (valueTe.isBlank()) SoftCreamSurface else accentTint,
            border = BorderStroke(2.5.dp, accentColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = valueTe.ifBlank { "ఎంచుకోండి / Tap to select" },
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        color = if (valueTe.isBlank()) InkSecondary else InkPrimary
                    )
                    if (valueSub.isNotBlank()) {
                        Text(
                            text = valueSub,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InkSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "ఎంచుకోండి / Select",
                        tint = accentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
