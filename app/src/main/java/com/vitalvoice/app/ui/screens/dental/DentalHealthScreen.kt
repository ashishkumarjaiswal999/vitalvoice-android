package com.vitalvoice.app.ui.screens.dental

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.ui.components.VoiceButton
import com.vitalvoice.app.ui.theme.DentalBlue
import com.vitalvoice.app.ui.theme.DentalBlueLight
import com.vitalvoice.app.utils.rememberCameraHelper
import com.vitalvoice.app.viewmodel.DentalHealthViewModel
import com.vitalvoice.app.viewmodel.dentalSymptoms

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class,
    ExperimentalLayoutApi::class)
@Composable
fun DentalHealthScreen(
    navController : NavController,
    viewModel     : DentalHealthViewModel = viewModel()
) {
    val selectedBitmap  by viewModel.selectedBitmap.collectAsStateWithLifecycle()
    val concernText     by viewModel.concernText.collectAsStateWithLifecycle()
    val selectedSymptom by viewModel.selectedSymptom.collectAsStateWithLifecycle()
    val uiState         by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState   by viewModel.playbackState.collectAsStateWithLifecycle()

    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val cameraHelper     = rememberCameraHelper(
        onImageCaptured = { viewModel.onCameraCapture(it) },
        onGalleryPick   = { viewModel.onGalleryPick(it) }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Dental Health AI",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.SemiBold))
                        Text("AI-powered dental insights",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (uiState !is GeminiUiState.Idle) {
                        IconButton(onClick = { viewModel.reset() }) {
                            Icon(Icons.Default.Refresh, "Reset", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DentalBlue)
            )
        }
    ) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header card
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DentalBlueLight)
            ) {
                Row(modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("🦷", fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("What's bothering you?",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold, color = DentalBlue))
                        Text("Select a symptom, describe your concern, " +
                                "or scan your teeth with the camera.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DentalBlue.copy(alpha = 0.75f)))
                    }
                }
            }

            // Symptom chips
            Text("Common Symptoms",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = DentalBlue))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                dentalSymptoms.forEach { symptom ->
                    FilterChip(
                        selected = selectedSymptom == symptom,
                        onClick  = { viewModel.selectSymptom(symptom) },
                        label    = { Text(symptom, fontSize = 13.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DentalBlue,
                            selectedLabelColor     = Color.White,
                            containerColor         = DentalBlueLight,
                            labelColor             = DentalBlue
                        )
                    )
                }
            }

            // Camera scan option
            Text("Scan Your Teeth (Optional)",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = DentalBlue))

            if (selectedBitmap == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick  = {
                            if (cameraPermission.status.isGranted)
                                cameraHelper.launchCamera()
                            else cameraPermission.launchPermissionRequest()
                        },
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = DentalBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                    Button(
                        onClick  = { cameraHelper.launchGallery() },
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = DentalBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery")
                    }
                }
            } else {
                // Image preview
                Box {
                    Image(
                        bitmap             = selectedBitmap!!.asImageBitmap(),
                        contentDescription = "Teeth scan",
                        modifier           = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale       = ContentScale.Crop
                    )
                    IconButton(
                        onClick  = { viewModel.clearImage() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Close, "Remove",
                            tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Custom concern field
            OutlinedTextField(
                value         = concernText,
                onValueChange = { viewModel.onConcernChanged(it) },
                modifier      = Modifier.fillMaxWidth(),
                label         = { Text("Describe your concern") },
                placeholder   = { Text("e.g. My gum bleeds when I brush…") },
                shape         = RoundedCornerShape(12.dp),
                maxLines      = 3,
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DentalBlue)
            )

            // Analyse button
            Button(
                onClick  = { viewModel.analyse() },
                modifier = Modifier.fillMaxWidth(),
                enabled  = (concernText.isNotBlank() || selectedBitmap != null) &&
                        uiState !is GeminiUiState.Loading,
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = DentalBlue)
            ) {
                if (uiState is GeminiUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Analysing…")
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, null,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Get Dental Advice")
                }
            }

            // Result
            AnimatedVisibility(
                visible = uiState is GeminiUiState.Success || uiState is GeminiUiState.Error,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (uiState) {
                        is GeminiUiState.Success -> {
                            Card(
                                shape     = RoundedCornerShape(16.dp),
                                colors    = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🦷", fontSize = 20.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Vita's Dental Assessment",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold, color = DentalBlue))
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        (uiState as GeminiUiState.Success).response,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 22.sp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center) {
                                VoiceButton(
                                    playbackState = playbackState,
                                    onSpeak  = { viewModel.speakResponse() },
                                    onPause  = { viewModel.pauseVoice() },
                                    onResume = { viewModel.resumeVoice() },
                                    onStop   = { viewModel.stopVoice() },
                                    accentColor = DentalBlue
                                )
                            }
                            Text(
                                "🦷 This is AI guidance only. Visit a licensed dentist for treatment.",
                                style     = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)),
                                textAlign = TextAlign.Center,
                                modifier  = Modifier.fillMaxWidth()
                            )
                        }
                        is GeminiUiState.Error -> {
                            Card(shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Text((uiState as GeminiUiState.Error).message,
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onErrorContainer))
                            }
                        }
                        else -> {}
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}