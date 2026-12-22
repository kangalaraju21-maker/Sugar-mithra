package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PhotoStorage
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.TealTint
import kotlinx.coroutines.launch

/**
 * Reusable zero-permission Android Photo Picker launcher (Google Play compliant).
 * Copies and properly rotates the chosen photo into app-private storage.
 */
@Composable
fun rememberProfilePhotoPicker(
    onPhotoSaved: (String) -> Unit,
    onFailed: () -> Unit = {}
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = PhotoStorage.saveProfilePhoto(context, uri)
                if (path != null) {
                    onPhotoSaved(path)
                } else {
                    onFailed()
                }
            }
        }
    }
    return {
        runCatching {
            launcher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }.onFailure {
            onFailed()
        }
    }
}

@Composable
fun ProfileAvatar(
    photoPath: String?,
    size: Dp,
    contentDescription: String = "Profile photo",
    borderColor: Color = Color.White,
    borderWidth: Dp = 3.dp,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoPath) { PhotoStorage.loadBitmap(photoPath) }
    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(clickableMod),
        contentAlignment = Alignment.BottomEnd
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = 6.dp,
            color = TealTint,
            modifier = Modifier.fillMaxSize()
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_elder_avatar_1797827054360),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        if (showCameraBadge) {
            Surface(
                shape = CircleShape,
                color = PrimaryTeal,
                border = BorderStroke(2.dp, Color.White),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .offset(x = 2.dp, y = 2.dp)
                    .size(24.dp)
            ) {
                Box(
                    modifier = Modifier.background(PrimaryTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Change profile photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
