package com.vitalvoice.app.ui.screens.report

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.vitalvoice.app.ui.theme.ReportOrange
import com.vitalvoice.app.ui.theme.ReportOrangeLight
import com.vitalvoice.app.utils.rememberCameraHelper
import com.vitalvoice.app.viewmodel.ReportExplainerViewModel
import com.vitalvoice.app.viewmodel.ReportInputMode
import com.vitalvoice.app.viewmodel.ReportAnalysis

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ReportExplainerScreen(
    navController : NavController,
    viewModel     : ReportExplainerViewModel = viewModel()
) {
    val inputMode      by viewModel.inputMode.collectAsStateWithLifecycle()
    val selectedBitmap by viewModel.selectedBitmap.collectAsStateWithLifecycle()
    val reportText     by viewModel.reportText.collectAsStateWithLifecycle()
    val followUpQ      by viewModel.followUpQuestion.collectAsStateWithLifecycle()
    val uiState        by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState  by viewModel.playbackState.collectAsStateWithLifecycle()
    val history        by viewModel.analysisHistory.collectAsStateWithLifecycle()

    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    val cameraHelper = rememberCameraHelper(
        onImageCaptured = { viewModel.onCameraCapture(it) },
        onGalleryPick   = { viewModel.onImageUriSelected(it) }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Report Explainer",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color      = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            "AI-powered plain English explanations",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (inputMode != ReportInputMode.CHOOSE) viewModel.resetToChoose()
                        else navController.popBackStack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ReportOrange
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedContent(
                targetState    = inputMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label          = "mode_content"
            ) { mode ->
                when (mode) {

                    ReportInputMode.CHOOSE -> {
                        ModeChooser(
                            onImageMode = { viewModel.selectMode(ReportInputMode.IMAGE) },
                            onTextMode  = { viewModel.selectMode(ReportInputMode.TEXT) }
                        )
                    }

                    ReportInputMode.IMAGE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                            if (selectedBitmap == null) {
                                ImageSourceCard(
                                    onCamera = {
                                        if (cameraPermission.status.isGranted) {
                                            cameraHelper.launchCamera()
                                        } else {
                                            cameraPermission.launchPermissionRequest()
                                        }
                                    },
                                    onGallery = { cameraHelper.launchGallery() }
                                )
                            }

                            selectedBitmap?.let { bmp ->
                                ImagePreviewCard(
                                    bitmap  = bmp,
                                    onClear = { viewModel.clearImage() }
                                )
                            }

                            AnimatedVisibility(visible = selectedBitmap != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value         = followUpQ,
                                        onValueChange = { viewModel.onFollowUpQuestionChanged(it) },
                                        modifier      = Modifier.fillMaxWidth(),
                                        label         = { Text("Specific question (optional)") },
                                        placeholder   = {
                                            Text("e.g. What does the blood sugar value mean?")
                                        },
                                        shape  = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ReportOrange
                                        )
                                    )

                                    Button(
                                        onClick  = { viewModel.analyzeImageReport() },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled  = uiState !is GeminiUiState.Loading,
                                        shape    = RoundedCornerShape(12.dp),
                                        colors   = ButtonDefaults.buttonColors(
                                            containerColor = ReportOrange
                                        )
                                    ) {
                                        if (uiState is GeminiUiState.Loading) {
                                            CircularProgressIndicator(
                                                modifier    = Modifier.size(18.dp),
                                                color       = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Analysing report...")
                                        } else {
                                            Icon(
                                                Icons.Default.Search,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Explain This Report")
                                        }
                                    }
                                }
                            }

                            ResultSection(
                                uiState       = uiState,
                                playbackState = playbackState,
                                onSpeak       = { viewModel.speakResponse() },
                                onPause       = { viewModel.pauseVoice() },
                                onResume      = { viewModel.resumeVoice() },
                                onStop        = { viewModel.stopVoice() }
                            )
                        }
                    }

                    ReportInputMode.TEXT -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                            Card(
                                shape  = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = ReportOrangeLight
                                )
                            ) {
                                Row(
                                    modifier          = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📋", fontSize = 20.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        "Paste or type your lab results, diagnosis, or prescription below.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = ReportOrange
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value         = reportText,
                                onValueChange = { viewModel.onReportTextChanged(it) },
                                modifier      = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                label         = { Text("Paste report text here") },
                                placeholder   = {
                                    Text(
                                        "e.g.\nHemoglobin: 9.2 g/dL (Low)\nBlood Glucose: 126 mg/dL\nCreatinine: 1.8 mg/dL (High)\n..."
                                    )
                                },
                                shape  = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ReportOrange
                                )
                            )

                            Button(
                                onClick  = { viewModel.analyzeTextReport() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled  = reportText.isNotBlank() &&
                                        uiState !is GeminiUiState.Loading,
                                shape    = RoundedCornerShape(12.dp),
                                colors   = ButtonDefaults.buttonColors(
                                    containerColor = ReportOrange
                                )
                            ) {
                                if (uiState is GeminiUiState.Loading) {
                                    CircularProgressIndicator(
                                        modifier    = Modifier.size(18.dp),
                                        color       = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Explaining report...")
                                } else {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Explain in Plain English")
                                }
                            }

                            ResultSection(
                                uiState       = uiState,
                                playbackState = playbackState,
                                onSpeak       = { viewModel.speakResponse() },
                                onPause       = { viewModel.pauseVoice() },
                                onResume      = { viewModel.resumeVoice() },
                                onStop        = { viewModel.stopVoice() }
                            )
                        }
                    }
                }
            }

            if (history.isNotEmpty() && inputMode != ReportInputMode.CHOOSE) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Previous Analyses",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = ReportOrange
                    )
                )
                history.forEach { analysis ->
                    HistoryCard(analysis = analysis)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Mode chooser
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ModeChooser(
    onImageMode : () -> Unit,
    onTextMode  : () -> Unit
) {
    Column(
        modifier            = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ReportOrangeLight),
            contentAlignment = Alignment.Center
        ) {
            Text("🔬", fontSize = 40.sp)
        }

        Text(
            text      = "How would you like to explain your report?",
            style     = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color      = ReportOrange
            ),
            textAlign = TextAlign.Center
        )

        Text(
            text      = "Vita will explain medical jargon, highlight important values, and suggest questions for your doctor.",
            style     = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
            ),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        ModeCard(
            emoji       = "📷",
            title       = "Scan Report",
            description = "Take a photo or pick from gallery.\nGreat for printed lab reports and prescriptions.",
            onClick     = onImageMode
        )

        ModeCard(
            emoji       = "📝",
            title       = "Paste Report Text",
            description = "Copy-paste text from a digital report.\nIdeal for online health portal results.",
            onClick     = onTextMode
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "🔒 Your report data is processed securely and never stored.",
            style     = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ModeCard(
    emoji       : String,
    title       : String,
    description : String,
    onClick     : () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier          = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ReportOrangeLight),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 28.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color      = ReportOrange
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                )
            }
            Text("›", fontSize = 22.sp, color = ReportOrange.copy(alpha = 0.5f))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Image source picker card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ImageSourceCard(
    onCamera  : () -> Unit,
    onGallery : () -> Unit
) {
    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReportOrangeLight)
    ) {
        Column(
            modifier            = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("📷", fontSize = 36.sp)
            Text(
                "Add your medical report image",
                style     = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color      = ReportOrange
                ),
                textAlign = TextAlign.Center
            )
            Text(
                "Supports printed lab reports, prescriptions, and medical certificates.",
                style     = MaterialTheme.typography.bodySmall.copy(
                    color = ReportOrange.copy(alpha = 0.7f)
                ),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick  = onCamera,
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = ReportOrange),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
                Button(
                    onClick  = onGallery,
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = ReportOrange),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Image preview
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ImagePreviewCard(
    bitmap  : android.graphics.Bitmap,
    onClear : () -> Unit
) {
    Card(
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            Image(
                bitmap             = bitmap.asImageBitmap(),
                contentDescription = "Selected report",
                modifier           = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale       = ContentScale.Crop
            )
            IconButton(
                onClick  = onClear,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    Icons.Default.Close, "Clear image",
                    tint     = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Result section
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ResultSection(
    uiState       : GeminiUiState,
    playbackState : com.vitalvoice.app.api.PlaybackState,
    onSpeak       : () -> Unit,
    onPause       : () -> Unit,
    onResume      : () -> Unit,
    onStop        : () -> Unit
) {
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
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ReportOrangeLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🔬", fontSize = 16.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Vita's Explanation",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color      = ReportOrange
                                    )
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text  = uiState.response,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 22.sp,
                                    color      = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        VoiceButton(
                            playbackState = playbackState,
                            onSpeak       = onSpeak,
                            onPause       = onPause,
                            onResume      = onResume,
                            onStop        = onStop,
                            accentColor   = ReportOrange
                        )
                    }

                    Text(
                        "⚕️ This is an AI explanation for educational purposes only. " +
                                "Always consult your doctor for medical advice.",
                        style     = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                is GeminiUiState.Error -> {
                    Card(
                        shape  = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text     = uiState.message,
                            modifier = Modifier.padding(14.dp),
                            style    = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        )
                    }
                }

                else -> {}
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// History card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HistoryCard(
    analysis: ReportAnalysis
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = ReportOrangeLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Description, null,
                        tint     = ReportOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        analysis.type,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color      = ReportOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Text(
                    if (expanded) "▲" else "▼",
                    color = ReportOrange.copy(alpha = 0.5f)
                )
            }
            Text(
                analysis.question,
                style    = MaterialTheme.typography.bodySmall.copy(
                    color = ReportOrange.copy(alpha = 0.7f)
                ),
                maxLines = if (expanded) Int.MAX_VALUE else 1
            )
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            analysis.answer,
                            modifier = Modifier.padding(12.dp),
                            style    = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
