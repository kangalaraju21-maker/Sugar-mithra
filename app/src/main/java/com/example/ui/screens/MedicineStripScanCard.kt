package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.MedicineCategory
import com.example.data.MedicineOption
import com.example.data.PhotoStorage
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberTint
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.utils.StripOcrHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MedicineStripScanCard(
    onMedicineMatched: (category: MedicineCategory, option: MedicineOption, savedPhotoPath: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var statusTextTe by remember { mutableStateOf<String?>(null) }
    var statusTextEn by remember { mutableStateOf<String?>(null) }
    var isMatchFound by remember { mutableStateOf(false) }

    val scanTempFile = remember {
        File(File(context.cacheDir, "scans").apply { mkdirs() }, "strip_scan.jpg")
    }
    val scanTempUri = remember(scanTempFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", scanTempFile)
    }

    fun processBitmap(bitmap: Bitmap, savedPath: String?) {
        previewBitmap = bitmap
        scanning = true
        statusTextTe = "ఫోటో చదువుతున్నాము..."
        statusTextEn = "Reading medicine strip offline..."
        isMatchFound = false
        scope.launch {
            val (_, match) = StripOcrHelper.scanStripAndMatch(bitmap)
            scanning = false
            if (match != null) {
                isMatchFound = true
                statusTextTe = "గుర్తించబడింది: ${match.option.teluguName}"
                statusTextEn = "Matched: ${match.option.englishName} (${match.matchedTerm}) — Confirm before saving!"
                onMedicineMatched(match.category, match.option, savedPath)
            } else {
                isMatchFound = false
                statusTextTe = "గుర్తించలేదు, list లో ఎంచుకోండి"
                statusTextEn = "Not found, select from list"
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching { BitmapFactory.decodeFile(scanTempFile.absolutePath) }.getOrNull()
                }
                val savedPath = PhotoStorage.saveMedicinePhoto(context, scanTempUri)
                if (bmp != null) {
                    processBitmap(bmp, savedPath)
                } else {
                    statusTextTe = "ఫోటో తెరవలేకపోయాము"
                    statusTextEn = "Could not load photo. Try gallery."
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(scanTempUri) }
        } else {
            statusTextTe = "కెమెరా అనుమతి లేదు. గ్యాలరీ ఫోటో ఎంచుకోండి."
            statusTextEn = "Camera permission denied. You can upload a photo instead."
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = PhotoStorage.saveMedicinePhoto(context, uri)
                val bmp = withContext(Dispatchers.IO) {
                    savedPath?.let { PhotoStorage.loadBitmap(it) }
                }
                if (bmp != null) {
                    processBitmap(bmp, savedPath)
                } else {
                    statusTextTe = "ఫోటో సేవ్ కాలేదు"
                    statusTextEn = "Could not read photo"
                }
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicine_strip_scan_card"),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.dp, CardTeal)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val hasCam = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCam) {
                        runCatching { cameraLauncher.launch(scanTempUri) }
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("scan_strip_camera_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardTeal, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "📷 Tablet Strip Scan చేయండి",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "Scan Strip with Camera (Offline OCR)",
                        fontFamily = JakartaFont,
                        fontSize = 13.sp
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("scan_strip_gallery_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, CardTeal)
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CardTeal, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "గ్యాలరీ ఫోటో స్కాన్ / Upload Strip Photo",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = CardTeal
                )
            }

            // Mandatory confirmation safety note
            Surface(
                color = CautionAmberTint,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CautionAmber),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ఫోటో చూసి మీరు confirm చేయండి / Please confirm after scan",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp)
                )
            }

            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap!!.asImageBitmap(),
                    contentDescription = "Strip preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.dp, BorderStone, RoundedCornerShape(14.dp))
                )
            }

            if (scanning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardTeal)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = statusTextTe.orEmpty(),
                        fontFamily = NotoTeluguFont,
                        fontSize = 17.sp,
                        color = CardTeal
                    )
                }
            } else if (!statusTextTe.isNullOrBlank()) {
                Surface(
                    color = if (isMatchFound) MedGreenTint else SugarRedTint,
                    border = BorderStroke(1.5.dp, if (isMatchFound) MedGreen else SugarRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statusTextTe.orEmpty(),
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (isMatchFound) MedGreenDark else SugarRed,
                            textAlign = TextAlign.Center
                        )
                        if (!statusTextEn.isNullOrBlank()) {
                            Text(
                                text = statusTextEn.orEmpty(),
                                fontFamily = JakartaFont,
                                fontSize = 13.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
