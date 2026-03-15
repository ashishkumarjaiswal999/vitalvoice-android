package com.vitalvoice.app.ui.screens.emergency

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.vitalvoice.app.ui.theme.EmergencyRed
import com.vitalvoice.app.ui.theme.EmergencyRedLight
import com.vitalvoice.app.utils.SpeechState
import com.vitalvoice.app.viewmodel.EmergencyViewModel
import com.vitalvoice.app.viewmodel.emergencyScenarios

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun EmergencyScreen(
    navController : NavController,
    viewModel     : EmergencyViewModel = viewModel()
) {
    val emergencyText by viewModel.emergencyText.collectAsStateWithLifecycle()
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val speechState   by viewModel.speechState.collectAsStateWithLifecycle()

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result)
            viewModel.onSpeechResult((speechState as SpeechState.Result).text)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Emergency First Aid",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.Bold))
                        Text("Instant step-by-step guidance",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState !is GeminiUiState.Idle) viewModel.reset()
                        else navController.popBackStack()
                    }) {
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmergencyRed)
            )
        }
    ) { pv ->
        AnimatedContent(
            targetState  = uiState is GeminiUiState.Idle,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier     = Modifier.padding(pv),
            label        = "emergency_content"
        ) { isIdle ->
            if (isIdle) {
                // ── Home view: scenario grid + custom input ─────────────
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Emergency header card
                    Card(
                        shape  = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Pulsing alert icon
                            val pulse = rememberInfiniteTransition(label = "pulse")
                            val scale by pulse.animateFloat(
                                1f, 1.15f,
                                infiniteRepeatable(tween(700), RepeatMode.Reverse),
                                label = "scale"
                            )
                            Text("🚨", fontSize = 28.sp, modifier = Modifier.scale(scale))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("CALL 112 / 911 FOR LIFE-THREATENING EMERGENCIES",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmergencyRed))
                                Text("Use Vita for guidance while help is on the way.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = EmergencyRed.copy(alpha = 0.75f)))
                            }
                        }
                    }

                    Text("Select Emergency Type",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold, color = EmergencyRed))

                    // 2-column scenario grid
                    LazyVerticalGrid(
                        columns         = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement   = Arrangement.spacedBy(10.dp),
                        contentPadding  = PaddingValues(0.dp),
                        modifier        = Modifier.height(360.dp)  // Fixed height inside scroll
                    ) {
                        items(emergencyScenarios) { (emoji, title, desc) ->
                            EmergencyScenarioCard(
                                emoji = emoji,
                                title = title,
                                onClick = {
                                    viewModel.onEmergencyTextChanged(desc)
                                    viewModel.getGuidance()
                                }
                            )
                        }
                    }

                    Text("Or describe the emergency",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold, color = EmergencyRed))

                    // Custom input
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value         = emergencyText,
                            onValueChange = { viewModel.onEmergencyTextChanged(it) },
                            modifier      = Modifier.weight(1f),
                            placeholder   = { Text("Describe the emergency…") },
                            shape         = RoundedCornerShape(12.dp),
                            maxLines      = 3,
                            colors        = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmergencyRed)
                        )

                        // Mic button
                        Box(
                            modifier = Modifier.size(50.dp).clip(CircleShape)
                                .background(
                                    if (speechState is SpeechState.Listening) EmergencyRed
                                    else EmergencyRed.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = {
                                if (micPermission.status.isGranted) {
                                    if (speechState is SpeechState.Listening)
                                        viewModel.stopListening()
                                    else viewModel.startListening()
                                } else micPermission.launchPermissionRequest()
                            }) {
                                Icon(
                                    if (speechState is SpeechState.Listening)
                                        Icons.Default.MicOff else Icons.Default.Mic,
                                    "Voice input",
                                    tint = if (speechState is SpeechState.Listening)
                                        Color.White else EmergencyRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Go button
                        Box(
                            modifier = Modifier.size(50.dp).clip(CircleShape)
                                .background(
                                    if (emergencyText.isNotBlank()) EmergencyRed
                                    else EmergencyRed.copy(alpha = 0.25f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { viewModel.getGuidance() },
                                enabled = emergencyText.isNotBlank()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, "Get guidance",
                                    tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

            } else {
                // ── Guidance view ──────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                ) {
                    // Sticky emergency banner
                    Surface(color = EmergencyRed) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🚨", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "CALL 112 / 911 FOR LIFE-THREATENING EMERGENCIES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color      = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Loading / streaming / result
                        when (uiState) {
                            is GeminiUiState.Loading -> {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = EmergencyRed)
                                        Spacer(Modifier.height(12.dp))
                                        Text("Getting first aid steps…",
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            is GeminiUiState.Streaming -> {
                                GuidanceCard(
                                    text       = (uiState as GeminiUiState.Streaming).partialText,
                                    isStreaming = true
                                )
                            }

                            is GeminiUiState.Success -> {
                                GuidanceCard(
                                    text       = (uiState as GeminiUiState.Success).response,
                                    isStreaming = false
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    VoiceButton(
                                        playbackState = playbackState,
                                        onSpeak   = { viewModel.speakResponse() },
                                        onPause   = { viewModel.pauseVoice() },
                                        onResume  = { viewModel.resumeVoice() },
                                        onStop    = { viewModel.stopVoice() },
                                        accentColor = EmergencyRed
                                    )
                                }
                            }

                            is GeminiUiState.Error -> {
                                Card(
                                    shape  = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer)
                                ) {
                                    Text(
                                        (uiState as GeminiUiState.Error).message,
                                        modifier = Modifier.padding(16.dp),
                                        style    = MaterialTheme.typography.bodyMedium.copy(
                                            color      = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }

                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyScenarioCard(
    emoji   : String,
    title   : String,
    onClick : () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(containerColor = EmergencyRedLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier            = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(title,
                style     = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color      = EmergencyRed),
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun GuidanceCard(text: String, isStreaming: Boolean) {
    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🩺", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text("First Aid Steps",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold, color = EmergencyRed))
                if (isStreaming) {
                    Spacer(Modifier.width(8.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = EmergencyRed, strokeWidth = 2.dp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(text,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp))
        }
    }
}