package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MedicineEntity
import com.example.data.Phase3DemoData
import com.example.ui.theme.BorderStone
import com.example.ui.theme.BpBlue
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SurfaceWhite
import com.example.utils.HealthSafetyUtils
import java.net.URLEncoder

@Composable
fun PharmacyRefillDialog(
    medicine: MedicineEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pharmacies = Phase3DemoData.demoPharmacies

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalPharmacy,
                    contentDescription = "Refill Pharmacy",
                    tint = MedGreenDark,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "రీఫిల్ ఆర్డర్ / Order Refill",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "${medicine.name} (${medicine.tabletsLeft} left)",
                        fontFamily = JakartaFont,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CautionAmberTint,
                    border = BorderStroke(1.dp, CautionAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ఇది demo pharmacy list మాత్రమే. ఆర్డర్ మీరే నిర్ధారించి కాల్ లేదా WhatsApp పంపండి.",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CautionAmber,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                pharmacies.forEach { ph ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftCreamSurface,
                        border = BorderStroke(1.5.dp, BorderStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${ph.nameTe} / ${ph.nameEn}",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "${ph.distanceLabel} • ${ph.openHours}",
                                fontFamily = JakartaFont,
                                fontSize = 12.sp,
                                color = InkSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { HealthSafetyUtils.dialPhone(context, ph.phone) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("pharmacy_call_${ph.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BpBlue)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = {
                                        val msg = "Refill Request (Sahayam): Please confirm availability for ${medicine.name} ${medicine.dose}. Currently ${medicine.tabletsLeft} tablets left."
                                        try {
                                            val encoded = URLEncoder.encode(msg, "UTF-8")
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${ph.phone}?text=$encoded"))
                                            )
                                        } catch (_: Throwable) {
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("pharmacy_whatsapp_${ph.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = "WhatsApp", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("మూసివేయి / Close", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold)
            }
        }
    )
}
