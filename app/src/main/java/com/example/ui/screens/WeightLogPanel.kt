package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WeightLogEntity
import com.example.ui.components.LargeNumberPad
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
import java.util.Locale

@Composable
fun WeightLogPanel(
    weightLogs: List<WeightLogEntity>,
    heightCm: String,
    onSaveWeight: (Double) -> Unit,
    onDeleteWeight: (Long) -> Unit
) {
    var kgDigits by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val latestWeight = weightLogs.firstOrNull()?.weightKg
    val bmi = remember(latestWeight, heightCm) {
        DateCalcUtils.calculateBmi(latestWeight, heightCm)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Big Display
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weight_value_display"),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(3.dp, CardTeal)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardTealTint,
                    border = BorderStroke(1.5.dp, CardTeal.copy(alpha = 0.35f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_weight_scale_icon_1797933539572),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (kgDigits.isEmpty()) "___" else "$kgDigits",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = CardTeal
                    )
                    Text(
                        text = "బరువు / Weight (kg)",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = InkSecondary
                    )
                }
            }
        }

        // BMI Card — number only, strictly conditional on Emergency Card height
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CardTealTint,
            border = BorderStroke(1.5.dp, CardTeal)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (bmi != null) {
                    Text(
                        text = String.format(Locale.US, "BMI: %.1f", bmi),
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = CardTeal
                    )
                    Text(
                        text = "మీ ఎత్తు Emergency Card లో ఉంది కాబట్టి BMI చూపిస్తున్నాము.",
                        fontFamily = NotoTeluguFont,
                        fontSize = 14.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "మీ ఎత్తు Emergency Card లో ఉంటేనే BMI చూపించండి.",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "BMI is shown only when Height (cm) is saved in Emergency Card.",
                        fontFamily = JakartaFont,
                        fontSize = 13.sp,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (!message.isNullOrBlank()) {
            Text(
                text = message.orEmpty(),
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CardTeal,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        LargeNumberPad(
            accentColor = CardTeal,
            onDigit = { d ->
                if (kgDigits.length < 3) {
                    message = null
                    kgDigits += d
                }
            },
            onBackspace = { if (kgDigits.isNotEmpty()) kgDigits = kgDigits.dropLast(1) },
            onClear = {
                kgDigits = ""
                message = null
            }
        )

        Button(
            onClick = {
                val kg = kgDigits.toDoubleOrNull()
                if (kg == null || kg !in 20.0..250.0) {
                    message = "సరైన బరువు నమోదు చేయండి (20 – 250 kg) / Enter valid kg"
                } else {
                    onSaveWeight(kg)
                    kgDigits = ""
                    message = null
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .testTag("weight_save_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedGreen, contentColor = Color.White)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "బరువు భద్రపరచు / Save Weight",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "చివరి 7 బరువు నమోదులు / Last 7 Weight Entries",
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = InkPrimary
        )

        if (weightLogs.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, BorderStone)
            ) {
                Text(
                    text = "ఇంకా బరువు నమోదులు లేవు / No weight entries yet",
                    fontFamily = NotoTeluguFont,
                    fontSize = 18.sp,
                    color = InkSecondary,
                    modifier = Modifier.padding(18.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            weightLogs.take(7).forEach { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, BorderStone)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${if (entry.weightKg % 1.0 == 0.0) entry.weightKg.toInt() else entry.weightKg} kg",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = CardTeal
                            )
                            Text(
                                text = HealthSafetyUtils.formatDateTime(entry.timestamp),
                                fontFamily = JakartaFont,
                                fontSize = 14.sp,
                                color = InkSecondary
                            )
                        }
                        Surface(
                            onClick = { onDeleteWeight(entry.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = SoftCreamSurface,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("తీసివేయి", fontFamily = NotoTeluguFont, fontSize = 13.sp, color = InkSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
