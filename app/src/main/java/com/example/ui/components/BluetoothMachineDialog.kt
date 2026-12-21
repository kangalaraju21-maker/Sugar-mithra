package com.example.ui.components

import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.DisclaimerBg
import com.example.ui.theme.DisclaimerBorder
import com.example.ui.theme.DisclaimerInk
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import kotlin.random.Random

@Composable
fun BluetoothMachineDialog(
    isSugarMode: Boolean,
    onDismiss: () -> Unit,
    onSimulatedSugar: (Int) -> Unit = {},
    onSimulatedBp: (Int, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val btAvailable = remember {
        try {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            manager?.adapter != null
        } catch (_: Throwable) {
            false
        }
    }
    val btEnabled = remember {
        try {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            manager?.adapter?.isEnabled == true
        } catch (_: Throwable) {
            false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = "Bluetooth Machine",
                    tint = BpBlue,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "🔵 మెషిన్ కనెక్షన్",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "Bluetooth Machine (Demo Ready)",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftCreamSurface,
                    border = BorderStroke(1.5.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (!btAvailable) "Bluetooth ఈ ఫోన్‌లో అందుబాటులో లేదు"
                            else if (btEnabled) "Bluetooth ఆన్‌లో ఉంది"
                            else "Bluetooth ఆఫ్‌లో ఉంది",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = "No paired medical device detected. Use Demo Mode below to fill a sample reading.",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = InkSecondary
                        )
                    }
                }

                DeviceStatusRow(
                    nameTe = "గ్లూకోమీటర్",
                    nameEn = "Glucometer",
                    connected = false,
                    highlight = isSugarMode
                )
                DeviceStatusRow(
                    nameTe = "బీపీ మెషిన్",
                    nameEn = "BP Machine",
                    connected = false,
                    highlight = !isSugarMode
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DisclaimerBg,
                    border = BorderStroke(1.dp, DisclaimerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = "Safety",
                            tint = DisclaimerInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Machine value వచ్చినా మీరు చూసి Save నొక్కండి / Confirm before save.",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = DisclaimerInk
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSugarMode) {
                        val samples = listOf(118, 134, 152, 168, 184, 210)
                        onSimulatedSugar(samples[Random.nextInt(samples.size)])
                    } else {
                        val samples = listOf(122 to 78, 128 to 82, 136 to 86, 142 to 88, 148 to 92)
                        val pair = samples[Random.nextInt(samples.size)]
                        onSimulatedBp(pair.first, pair.second)
                    }
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BpBlue),
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("bt_simulate_reading_button")
            ) {
                Text(
                    text = "Simulate Reading (Demo)",
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "మూసివేయి / Close",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary
                )
            }
        }
    )
}

@Composable
private fun DeviceStatusRow(
    nameTe: String,
    nameEn: String,
    connected: Boolean,
    highlight: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) BpBlue.copy(alpha = 0.08f) else SurfaceWhite,
        border = BorderStroke(if (highlight) 2.dp else 1.dp, if (highlight) BpBlue else BorderStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = nameTe,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkPrimary
                )
                Text(
                    text = nameEn,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
            }
            Text(
                text = if (connected) "Connected" else "Not Connected",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (connected) MedGreenDark else InkSecondary
            )
        }
    }
}
