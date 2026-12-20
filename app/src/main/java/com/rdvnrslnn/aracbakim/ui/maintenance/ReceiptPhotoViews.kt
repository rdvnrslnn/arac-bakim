package com.rdvnrslnn.aracbakim.ui.maintenance

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Bakım formundaki "Fiş / fatura fotoğrafı" bölümü. */
@Composable
fun ReceiptPhotoSection(
    photoFile: String?,
    busy: Boolean,
    error: String?,
    load: suspend (String, Int) -> Bitmap?,
    newCameraUri: () -> Uri,
    onPicked: (Uri) -> Unit,
    onRemove: () -> Unit,
    onError: (String) -> Unit,
) {
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var fullScreen by remember { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) cameraUri?.let(onPicked)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(onPicked)
    }
    val takePhoto = {
        val uri = newCameraUri()
        cameraUri = uri
        try {
            camera.launch(uri)
        } catch (e: ActivityNotFoundException) {
            onError("Telefonda kamera uygulaması bulunamadı. Galeriden seçebilirsin.")
        }
    }
    val pickFromGallery = {
        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Fiş / fatura fotoğrafı (isteğe bağlı)", style = MaterialTheme.typography.titleMedium)
        when {
            busy -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            photoFile != null -> {
                val image = rememberPhoto(photoFile, 800, load)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { fullScreen = true },
                ) {
                    image?.let {
                        Image(it, contentDescription = "Fiş fotoğrafı, büyütmek için dokun", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = takePhoto) { Text("Yeniden çek") }
                    TextButton(onClick = pickFromGallery) { Text("Galeriden değiştir") }
                    TextButton(onClick = onRemove) { Text("Kaldır") }
                }
            }
            else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = takePhoto, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Fotoğraf çek", modifier = Modifier.padding(start = 8.dp))
                }
                OutlinedButton(onClick = pickFromGallery, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Galeriden seç", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }

    if (fullScreen && photoFile != null) {
        PhotoViewer(photoFile, load, onClose = { fullScreen = false })
    }
}

@Composable
private fun rememberPhoto(name: String, maxSide: Int, load: suspend (String, Int) -> Bitmap?): ImageBitmap? {
    val state by produceState<ImageBitmap?>(null, name) { value = load(name, maxSide)?.asImageBitmap() }
    return state
}

/** Fotoğrafı tam ekran gösterir. */
@Composable
private fun PhotoViewer(name: String, load: suspend (String, Int) -> Bitmap?, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            rememberPhoto(name, 2000, load)?.let {
                Image(it, contentDescription = "Fiş fotoğrafı", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Kapat", tint = Color.White)
            }
        }
    }
}
