package com.example.ui.partner

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import com.example.firebase.PartnerPhotoHelper
import com.example.firebase.PhotoPrepareResult
import com.example.utils.AppLanguage
import kotlinx.coroutines.launch

/**
 * Strict VelaCare Partner photo tokens requested:
 * dark green #0B4D2E, cream #FFFDF0, orange #F97316, white #FFFFFF.
 */
private object PhotoCardColors {
    val DarkGreen = Color(0xFF0B4D2E)
    val LightGreenBg = Color(0xFF0B4D2E).copy(alpha = 0.06f)
    val InnerCircleBg = Color(0xFF0B4D2E).copy(alpha = 0.09f)
    val Border = Color(0xFF0B4D2E).copy(alpha = 0.16f)
    val DashedRing = Color(0xFF0B4D2E).copy(alpha = 0.42f)
    val Muted = Color(0xFF0B4D2E).copy(alpha = 0.72f)
    val Orange = Color(0xFFF97316)
    val Cream = Color(0xFFFFFDF0)
    val White = Color(0xFFFFFFFF)
}

/**
 * Reusable circular partner avatar used in Admin Panel and User listings.
 * Renders the square-cropped HTTPS profile photo when available, or a round
 * initial-letter fallback badge when absent/unavailable.
 */
@Composable
fun PartnerAvatarCircle(
    name: String,
    photoUrl: String?,
    size: Dp = 52.dp,
    containerColor: Color = PhotoCardColors.DarkGreen,
    contentColor: Color = PhotoCardColors.White,
    borderColor: Color = PhotoCardColors.Border,
    modifier: Modifier = Modifier
) {
    val cleanName = name.trim()
    val initial = cleanName.firstOrNull()?.uppercaseChar()?.toString() ?: "V"
    val cleanUrl = photoUrl?.trim().orEmpty()
    val fontSize = (size.value * 0.42f).sp

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.size(size)
    ) {
        if (cleanUrl.startsWith("https://")) {
            SubcomposeAsyncImage(
                model = cleanUrl,
                contentDescription = "$cleanName profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PhotoCardColors.LightGreenBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = partnerTextStyle(
                                lang = AppLanguage.EN,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                color = PhotoCardColors.DarkGreen
                            )
                        )
                    }
                },
                error = {
                    InitialAvatarContent(initial, fontSize, contentColor)
                }
            )
        } else {
            InitialAvatarContent(initial, fontSize, contentColor)
        }
    }
}

@Composable
private fun InitialAvatarContent(
    initial: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    contentColor: Color
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = partnerTextStyle(
                lang = AppLanguage.EN,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            ),
            maxLines = 1
        )
    }
}

/**
 * Light-green profile photo upload card placed at the top of the
 * "Personal & Professional Details" section, matching the attached layout:
 * dashed circular avatar with person icon + dark green camera badge,
 * "Add Profile Photo" heading, "Shown to patients after approval",
 * image icon + "JPG, PNG up to 5 MB", and right-side pill outline
 * "Add Photo" / "Change Photo" button with remove X when selected.
 */
@Composable
fun PartnerProfilePhotoCard(
    localPhotoUri: Uri?,
    existingPhotoUrl: String,
    photoError: String?,
    lang: AppLanguage,
    onLocalPhotoSelected: (Uri?) -> Unit,
    onClearExistingPhoto: () -> Unit,
    onPhotoError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSourceDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val hasPhoto = localPhotoUri != null || existingPhotoUrl.startsWith("https://")

    val tooLargeMsg = pt(
        lang = lang,
        en = "Photo must be less than 5 MB",
        te = "ఫోటో 5 MB కంటే తక్కువ ఉండాలి",
        hi = "फोटो 5 MB से कम होनी चाहिए",
        ta = "புகைப்படம் 5 MB-க்கும் குறைவாக இருக்க வேண்டும்",
        kn = "ಫೋಟೋ 5 MB ಗಿಂತ ಕಡಿಮೆ ಇರಬೇಕು",
        es = "La foto debe pesar menos de 5 MB"
    )
    val invalidMsg = pt(
        lang = lang,
        en = "Unable to read this photo. Please try JPG or PNG.",
        te = "ఈ ఫోటోను చదవలేకపోయాము. దయచేసి JPG లేదా PNG ప్రయత్నించండి.",
        hi = "यह फोटो पढ़ी नहीं जा सकी। कृपया JPG या PNG चुनें।",
        ta = "இந்தப் புகைப்படத்தைப் படிக்க முடியவில்லை. JPG அல்லது PNG முயற்சிக்கவும்.",
        kn = "ಈ ಫೋಟೋವನ್ನು ಓದಲಾಗಲಿಲ್ಲ. JPG ಅಥವಾ PNG ಪ್ರಯತ್ನಿಸಿ.",
        es = "No se pudo leer la foto. Usa JPG o PNG."
    )
    val cameraPermissionDeniedMsg = pt(
        lang = lang,
        en = "Camera permission is required to take a photo.",
        te = "ఫోటో తీయడానికి కెమెరా అనుమతి అవసరం.",
        hi = "फोटो लेने के लिए कैमरा अनुमति आवश्यक है।",
        ta = "புகைப்படம் எடுக்க கேமரா அனுமதி தேவை.",
        kn = "ಫೋಟೋ ತೆಗೆಯಲು ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.",
        es = "Se requiere permiso de cámara para tomar una foto."
    )

    fun processPickedUri(rawUri: Uri) {
        isProcessing = true
        onPhotoError(null)
        scope.launch {
            when (val res = PartnerPhotoHelper.validateAndSquareCrop(context, rawUri)) {
                is PhotoPrepareResult.Success -> {
                    onLocalPhotoSelected(res.croppedUri)
                    onPhotoError(null)
                }
                PhotoPrepareResult.TooLarge -> {
                    onPhotoError(tooLargeMsg)
                }
                PhotoPrepareResult.InvalidImage -> {
                    onPhotoError(invalidMsg)
                }
            }
            isProcessing = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            processPickedUri(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingCameraUri
        pendingCameraUri = null
        if (success && captured != null) {
            processPickedUri(captured)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onPhotoError(cameraPermissionDeniedMsg)
        }
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = PartnerPhotoHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGallery() {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PhotoCardColors.LightGreenBg,
            border = BorderStroke(1.dp, PhotoCardColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Round profile photo circle with outer dashed ring + inner tinted circle + camera badge + X
                Box(modifier = Modifier.size(78.dp)) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(PhotoCardColors.White.copy(alpha = 0.85f))
                            .clickable(enabled = !isProcessing) { showSourceDialog = true }
                            .testTag("partner_photo_avatar_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Inner circle / preview
                        Box(
                            modifier = Modifier
                                .size(if (hasPhoto) 68.dp else 62.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasPhoto) PhotoCardColors.White else PhotoCardColors.InnerCircleBg
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    color = PhotoCardColors.DarkGreen,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else if (localPhotoUri != null) {
                                SubcomposeAsyncImage(
                                    model = localPhotoUri,
                                    contentDescription = pt(
                                        lang,
                                        "Selected profile photo",
                                        "ఎంచుకున్న ప్రొఫైల్ ఫోటో",
                                        "चयनित प्रोफ़ाइल फ़ोटो",
                                        "தேர்ந்தெடுத்த புகைப்படம்",
                                        "ಆಯ್ಕೆ ಮಾಡಿದ ಫೋಟೋ",
                                        "Foto seleccionada"
                                    ),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else if (existingPhotoUrl.startsWith("https://")) {
                                SubcomposeAsyncImage(
                                    model = existingPhotoUrl,
                                    contentDescription = pt(
                                        lang,
                                        "Profile photo",
                                        "ప్రొఫైల్ ఫోటో",
                                        "प्रोफ़ाइल फ़ोटो",
                                        "சுயவிவரப் படம்",
                                        "ಪ್ರೊಫೈಲ್ ಫೋಟೋ",
                                        "Foto de perfil"
                                    ),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = PhotoCardColors.DarkGreen.copy(alpha = 0.65f),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        // Outer dashed ring (solid dark green once photo is picked)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 1.5.dp.toPx()
                            drawCircle(
                                color = if (hasPhoto) PhotoCardColors.DarkGreen else PhotoCardColors.DashedRing,
                                radius = (size.minDimension - strokePx) / 2f,
                                style = Stroke(
                                    width = strokePx,
                                    pathEffect = if (hasPhoto) null else PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                                )
                            )
                        }
                    }

                    // Small dark green camera icon badge circle at bottom-right
                    Surface(
                        shape = CircleShape,
                        color = PhotoCardColors.DarkGreen,
                        border = BorderStroke(2.dp, PhotoCardColors.White),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = (-1).dp, y = (-1).dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                tint = PhotoCardColors.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Top-right small X remove option when a photo is selected
                    if (hasPhoto && !isProcessing) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-6).dp)
                                .minimumInteractiveComponentSize()
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PhotoCardColors.Orange)
                                .clickable {
                                    onLocalPhotoSelected(null)
                                    onClearExistingPhoto()
                                    onPhotoError(null)
                                }
                                .testTag("partner_remove_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = pt(lang, "Remove photo", "ఫోటో తొలగించు", "फोटो हटाएं", "படத்தை நீக்கு", "ಫೋಟೋ ತೆಗೆಯಿರಿ", "Quitar foto"),
                                tint = PhotoCardColors.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Middle text stack + small image icon beside "JPG, PNG up to 5 MB"
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = pt(
                            lang = lang,
                            en = "Add Profile Photo",
                            te = "ప్రొఫైల్ ఫోటో జోడించండి",
                            hi = "प्रोफ़ाइल फ़ोटो जोड़ें",
                            ta = "சுயவிவரப் படம் சேர்க்கவும்",
                            kn = "ಪ್ರೊಫೈಲ್ ಫೋಟೋ ಸೇರಿಸಿ",
                            es = "Añadir foto de perfil"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PhotoCardColors.DarkGreen,
                            lineHeight = 19.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pt(
                            lang = lang,
                            en = "Shown to patients after approval",
                            te = "ఆమోదం తర్వాత రోగులకు కనిపిస్తుంది",
                            hi = "स्वीकृति के बाद मरीजों को दिखेगी",
                            ta = "ஒப்புதலுக்குப் பிறகு நோயாளிகளுக்குக் காட்டப்படும்",
                            kn = "ಅನುಮೋದನೆಯ ನಂತರ ರೋಗಿಗಳಿಗೆ ಕಾಣಿಸುತ್ತದೆ",
                            es = "Visible para pacientes tras aprobar"
                        ),
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = PhotoCardColors.Muted,
                            lineHeight = 15.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = PhotoCardColors.Muted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = pt(
                                lang = lang,
                                en = "JPG, PNG up to 5 MB",
                                te = "JPG, PNG గరిష్టంగా 5 MB",
                                hi = "JPG, PNG अधिकतम 5 MB",
                                ta = "JPG, PNG அதிகபட்சம் 5 MB",
                                kn = "JPG, PNG ಗರಿಷ್ಠ 5 MB",
                                es = "JPG, PNG hasta 5 MB"
                            ),
                            style = partnerTextStyle(
                                lang = lang,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = PhotoCardColors.Muted,
                                lineHeight = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right-side pill outline button ("Add Photo" / "Change Photo")
                OutlinedButton(
                    onClick = { showSourceDialog = true },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.2.dp, PhotoCardColors.DarkGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PhotoCardColors.White,
                        contentColor = PhotoCardColors.DarkGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("partner_add_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = PhotoCardColors.DarkGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (hasPhoto) {
                            pt(lang, "Change Photo", "ఫోటో మార్చండి", "फोटो बदलें", "படத்தை மாற்று", "ಫೋಟೋ ಬದಲಿಸಿ", "Cambiar")
                        } else {
                            pt(lang, "Add Photo", "ఫోటో జోడించు", "फोटो जोड़ें", "படம் சேர்", "ಫೋಟೋ ಸೇರಿಸಿ", "Añadir")
                        },
                        style = partnerTextStyle(
                            lang = lang,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PhotoCardColors.DarkGreen,
                            lineHeight = 14.sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (!photoError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PhotoCardColors.Orange.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, PhotoCardColors.Orange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = photoError,
                    style = partnerTextStyle(
                        lang = lang,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PhotoCardColors.DarkGreen
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            containerColor = PhotoCardColors.White,
            title = {
                Text(
                    text = pt(
                        lang = lang,
                        en = "Choose Profile Photo",
                        te = "ప్రొఫైల్ ఫోటో ఎంచుకోండి",
                        hi = "प्रोफ़ाइल फ़ोटो चुनें",
                        ta = "சுயவிவரப் படத்தைத் தேர்ந்தெடுக்கவும்",
                        kn = "ಪ್ರೊಫೈಲ್ ಫೋಟೋ ಆಯ್ಕೆಮಾಡಿ",
                        es = "Elegir foto de perfil"
                    ),
                    style = partnerTextStyle(lang, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PhotoCardColors.DarkGreen)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = {
                            showSourceDialog = false
                            launchCamera()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = PhotoCardColors.Cream,
                        border = BorderStroke(1.dp, PhotoCardColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("partner_photo_option_camera")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = PhotoCardColors.DarkGreen
                            )
                            Text(
                                text = pt(
                                    lang = lang,
                                    en = "Take Photo with Camera",
                                    te = "కెమెరాతో ఫోటో తీయండి",
                                    hi = "कैमरे से फोटो लें",
                                    ta = "கேமராவில் புகைப்படம் எடுக்கவும்",
                                    kn = "ಕ್ಯಾಮೆರಾದಿಂದ ಫೋಟೋ ತೆಗೆಯಿರಿ",
                                    es = "Tomar foto con la cámara"
                                ),
                                style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PhotoCardColors.DarkGreen)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            showSourceDialog = false
                            launchGallery()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = PhotoCardColors.Cream,
                        border = BorderStroke(1.dp, PhotoCardColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("partner_photo_option_gallery")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = PhotoCardColors.Orange
                            )
                            Text(
                                text = pt(
                                    lang = lang,
                                    en = "Select from Gallery",
                                    te = "గ్యాలరీ నుండి ఎంచుకోండి",
                                    hi = "गैलरी से चुनें",
                                    ta = "கேலரியில் இருந்து தேர்ந்தெடுக்கவும்",
                                    kn = "ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ",
                                    es = "Seleccionar de la galería"
                                ),
                                style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PhotoCardColors.DarkGreen)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showSourceDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = pt(lang, "Cancel", "రద్దు", "रद्द करें", "ரத்து செய்", "ರದ್ದುಮಾಡಿ", "Cancelar"),
                        style = partnerTextStyle(lang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PhotoCardColors.DarkGreen)
                    )
                }
            }
        )
    }
}
