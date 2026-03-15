package com.vitalvoice.app.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * CameraHelper — Compose-friendly wrappers for camera capture and gallery pick.
 *
 * Used by:
 *  - Medical Report Explainer (scan reports/documents)
 *  - Dental Health AI (scan teeth)
 *
 * Usage:
 *   val cameraHelper = rememberCameraHelper(
 *       onImageCaptured = { bitmap -> viewModel.onCameraCapture(bitmap) },
 *       onGalleryPick   = { uri   -> viewModel.onImageUriSelected(uri) }
 *   )
 *   Button(onClick = { cameraHelper.launchCamera() }) { Text("Camera") }
 *   Button(onClick = { cameraHelper.launchGallery() }) { Text("Gallery") }
 */
class CameraHelper(
    val launchCamera  : () -> Unit,
    val launchGallery : () -> Unit
)

@Composable
fun rememberCameraHelper(
    onImageCaptured : (Bitmap) -> Unit,
    onGalleryPick   : (Uri) -> Unit
): CameraHelper {
    val context = LocalContext.current

    // ── Camera launcher (returns Bitmap thumbnail) ─────────────────────
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let { onImageCaptured(it) }
    }

    // ── Gallery launcher ───────────────────────────────────────────────
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onGalleryPick(it) }
    }

    return remember {
        CameraHelper(
            launchCamera  = { cameraLauncher.launch(null) },
            launchGallery = { galleryLauncher.launch("image/*") }
        )
    }
}