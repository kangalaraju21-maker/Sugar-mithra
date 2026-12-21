package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmergencyCardEntity
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.EmergencyDialButton
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.HealthSafetyUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmergencyCardScreen(
    card: EmergencyCardEntity,
    onSaveCard: (EmergencyCardEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var isEditing by remember { mutableStateOf(false) }

    var name by remember(card, isEditing) { mutableStateOf(card.name) }
    var bloodGroup by remember(card, isEditing) { mutableStateOf(card.bloodGroup) }
    var hasSugar by remember(card, isEditing) { mutableStateOf(card.hasSugar) }
    var hasBp by remember(card, isEditing) { mutableStateOf(card.hasBp) }
    var medicinesSummary by remember(card, isEditing) { mutableStateOf(card.medicinesSummary) }
    var allergies by remember(card, isEditing) { mutableStateOf(card.allergies) }
    var familyPhone by remember(card, isEditing) { mutableStateOf(card.familyPhone) }
    var emergencyNumber by remember(card, isEditing) { mutableStateOf(card.emergencyNumber.ifBlank { "108" }) }
    var age by remember(card, isEditing) { mutableStateOf(card.age) }
    var heightCm by remember(card, isEditing) { mutableStateOf(card.heightCm) }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")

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
                titleTe = "అత్యవసర కార్డు",
                titleEn = "Emergency Medical Card",
                accentColor = CardTeal,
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
                if (!isEditing) {
                    // View Mode Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emergency_card_view"),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(3.dp, CardTeal),
                        shadowElevation = 4.dp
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "పేరు / Name",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = card.name.ifBlank { "నమోదు కాలేదు / Not set" },
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = InkPrimary
                                    )
                                }
                                Surface(
                                    color = SugarRedTint,
                                    border = BorderStroke(2.dp, SugarRed),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = card.bloodGroup.ifBlank { "--" },
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 28.sp,
                                            color = SugarRed
                                        )
                                        Text(
                                            text = "రక్తం / Blood",
                                            fontFamily = NotoTeluguFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = SugarRed
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ConditionPill(
                                    labelTe = "షుగర్ ఉందా",
                                    labelEn = "Sugar",
                                    yes = card.hasSugar,
                                    modifier = Modifier.weight(1f)
                                )
                                ConditionPill(
                                    labelTe = "బీపీ ఉందా",
                                    labelEn = "BP",
                                    yes = card.hasBp,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            CardFieldRow(
                                labelTe = "మందులు",
                                labelEn = "Medicines",
                                value = card.medicinesSummary.ifBlank { "ఏవీ లేవు / None listed" }
                            )
                            CardFieldRow(
                                labelTe = "అలర్జీ",
                                labelEn = "Allergies",
                                value = card.allergies.ifBlank { "ఏవీ లేవు / None listed" }
                            )
                            CardFieldRow(
                                labelTe = "వయస్సు / ఎత్తు",
                                labelEn = "Age / Height (cm)",
                                value = "${card.age.ifBlank { "-" }} yrs  •  ${card.heightCm.ifBlank { "-" }} cm"
                            )
                            CardFieldRow(
                                labelTe = "కుటుంబ నంబరు",
                                labelEn = "Family Phone Number",
                                value = card.familyPhone.ifBlank { "నమోదు కాలేదు / Not set" }
                            )

                            if (card.familyPhone.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { HealthSafetyUtils.dialPhone(context, card.familyPhone) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 60.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = "కాల్", modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("కాల్ / Call", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    }
                                    Button(
                                        onClick = {
                                            HealthSafetyUtils.sendSms(
                                                context,
                                                card.familyPhone,
                                                "Sahayam: Please contact ${card.name.ifBlank { "me" }}."
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 60.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
                                    ) {
                                        Icon(Icons.Rounded.Sms, contentDescription = "SMS", modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("SMS", fontFamily = JakartaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { isEditing = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .testTag("emergency_edit_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "సవరించు", modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "సవరించు / Edit Card",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }

                    EmergencyDialButton(emergencyNumber = card.emergencyNumber.ifBlank { "108" })
                } else {
                    // Edit Mode Form
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(2.5.dp, CardTeal)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "కార్డు వివరాలు నమోదు చేయండి / Edit Details",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = CardTeal
                            )

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("పేరు / Full Name", fontFamily = NotoTeluguFont, fontSize = 17.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("emergency_name_input")
                            )

                            Text(
                                text = "రక్తం గ్రూపు / Blood Group",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                bloodGroups.forEach { bg ->
                                    val selected = bloodGroup == bg
                                    Surface(
                                        onClick = { bloodGroup = bg },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SugarRed else SoftCreamSurface,
                                        border = BorderStroke(2.dp, if (selected) SugarRed else BorderStone),
                                        modifier = Modifier.heightIn(min = 50.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = bg,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = if (selected) Color.White else InkPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            YesNoToggleRow(
                                labelTe = "షుగర్ ఉందా?",
                                labelEn = "Has Sugar?",
                                value = hasSugar,
                                onChange = { hasSugar = it }
                            )
                            YesNoToggleRow(
                                labelTe = "బీపీ ఉందా?",
                                labelEn = "Has BP?",
                                value = hasBp,
                                onChange = { hasBp = it }
                            )

                            OutlinedTextField(
                                value = medicinesSummary,
                                onValueChange = { medicinesSummary = it },
                                label = { Text("మందులు / Medicines", fontFamily = NotoTeluguFont, fontSize = 17.sp) },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = allergies,
                                onValueChange = { allergies = it },
                                label = { Text("అలర్జీ / Allergies", fontFamily = NotoTeluguFont, fontSize = 17.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                                    label = { Text("వయస్సు / Age", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = heightCm,
                                    onValueChange = { heightCm = it.filter { c -> c.isDigit() }.take(3) },
                                    label = { Text("ఎత్తు (cm) / Height", fontFamily = NotoTeluguFont, fontSize = 15.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("emergency_height_input")
                                )
                            }

                            OutlinedTextField(
                                value = familyPhone,
                                onValueChange = { familyPhone = it },
                                label = { Text("కుటుంబ నంబరు / Family Phone", fontFamily = NotoTeluguFont, fontSize = 17.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("emergency_phone_input")
                            )

                            Text(
                                text = "అత్యవసర నంబరు / Country Emergency Number",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = InkPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("108" to "108 (India)", "911" to "911 (USA)").forEach { (num, label) ->
                                    val selected = emergencyNumber == num
                                    Surface(
                                        onClick = { emergencyNumber = num },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 54.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) SugarRed else SoftCreamSurface,
                                        border = BorderStroke(2.dp, if (selected) SugarRed else BorderStone)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                text = label,
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = if (selected) Color.White else InkPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onSaveCard(
                                        EmergencyCardEntity(
                                            id = 1,
                                            name = name.trim(),
                                            bloodGroup = bloodGroup.trim(),
                                            hasSugar = hasSugar,
                                            hasBp = hasBp,
                                            medicinesSummary = medicinesSummary.trim(),
                                            allergies = allergies.trim(),
                                            familyPhone = familyPhone.trim(),
                                            emergencyNumber = emergencyNumber,
                                            age = age.trim(),
                                            heightCm = heightCm.trim()
                                        )
                                    )
                                    isEditing = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp)
                                    .testTag("emergency_save_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = "భద్రపరచు", modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "భద్రపరచు / Save Card",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "రద్దు చేయి / Cancel",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                DisclaimerFooter()
            }
        }
    }
}

@Composable
private fun ConditionPill(labelTe: String, labelEn: String, yes: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = if (yes) SugarRedTint else CardTealTint,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (yes) SugarRed.copy(alpha = 0.5f) else CardTeal.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = labelTe,
                fontFamily = NotoTeluguFont,
                fontSize = 15.sp,
                color = InkSecondary
            )
            Text(
                text = if (yes) "అవును / Yes" else "కాదు / No",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = if (yes) SugarRed else CardTeal
            )
            Text(
                text = labelEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun CardFieldRow(labelTe: String, labelEn: String, value: String) {
    Column {
        Text(
            text = "$labelTe / $labelEn",
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = InkSecondary
        )
        Text(
            text = value,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            lineHeight = 27.sp,
            color = InkPrimary
        )
    }
}

@Composable
private fun YesNoToggleRow(labelTe: String, labelEn: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$labelTe / $labelEn",
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InkPrimary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(true to "అవును / Yes", false to "కాదు / No").forEach { (option, label) ->
                val selected = value == option
                Surface(
                    onClick = { onChange(option) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) CardTeal else SoftCreamSurface,
                    border = BorderStroke(2.dp, if (selected) CardTeal else BorderStone)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = label,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (selected) Color.White else InkPrimary
                        )
                    }
                }
            }
        }
    }
}
