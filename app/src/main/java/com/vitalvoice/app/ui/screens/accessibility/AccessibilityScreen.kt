package com.vitalvoice.app.ui.screens.accessibility

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.vitalvoice.app.ui.theme.AccessibilityGray
import com.vitalvoice.app.ui.theme.AccessibilityGrayLight
import com.vitalvoice.app.utils.SpeechState
import com.vitalvoice.app.viewmodel.AccessibilityViewModel
import com.vitalvoice.app.viewmodel.accessibilityPresets

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AccessibilityScreen(
    navController : NavController,
    viewModel     : AccessibilityViewModel = viewModel()
) {
    val queryText     by viewModel.queryText.collectAsStateWithLifecycle()
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val speechState   by viewModel.speechState.collectAsStateWithLifecycle()
    val largeText     by viewModel.largeText.collectAsStateWithLifecycle()
    val highContrast  by viewModel.highContrast.collectAsStateWithLifecycle()
    val autoSpeak     by viewModel.autoSpeak.collectAsStateWithLifecycle()

    val micPermission  = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    var showSettings   by remember { mutableStateOf(false) }
    val sheetState     = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Dynamic sizing based on largeText setting
    val titleSize  = if (largeText) 24.sp else 18.sp
    val bodySize   = if (largeText) 20.sp else 15.sp
    val labelSize  = if (largeText) 17.sp else 13.sp
    val buttonSize = if (largeText) 58.dp  else 48.dp

    // High contrast colours
    val bg      = if (highContrast) Color.Black else MaterialTheme.colorScheme.background
    val onBg    = if (highContrast) Color.White  else MaterialTheme.colorScheme.onBackground
    val accent  = if (highContrast) Color.Yellow else AccessibilityGray

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result)
            viewModel.onSpeechResult((speechState as SpeechState.Result).text)
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = {
                    Text("Accessibility Mode",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = if (largeText) 20.sp else 16.sp))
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
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (highContrast) Color.DarkGray else AccessibilityGray)
            )
        }
    ) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(pv)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Big mic button (primary interaction) ───────────────────
            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isListening = speechState is SpeechState.Listening

                // Pulsing ring when listening
                val pulse = rememberInfiniteTransition(label = "mic_pulse")
                val scale by pulse.animateFloat(
                    1f, 1.2f,
                    infiniteRepeatable(tween(800), RepeatMode.Reverse),
                    label = "scale"
                )

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .then(
                            if (isListening)
                                Modifier.scale(scale)
                            else Modifier
                        )
                        .clip(CircleShape)
                        .background(
                            if (isListening) accent
                            else accent.copy(alpha = 0.15f)
                        )
                        .clickable {
                            if (micPermission.status.isGranted) {
                                if (isListening) viewModel.stopListening()
                                else viewModel.startListening()
                            } else micPermission.launchPermissionRequest()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop" else "Speak",
                        tint     = if (isListening) Color.White else accent,
                        modifier = Modifier.size(52.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    if (isListening) "Listening… speak slowly"
                    else "Tap to speak your question",
                    style     = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = bodySize, color = onBg, fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Center
                )
            }

            // ── Partial speech result ──────────────────────────────────
            AnimatedVisibility(visible = speechState is SpeechState.PartialResult) {
                Card(
                    shape  = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AccessibilityGrayLight)
                ) {
                    Text(
                        (speechState as? SpeechState.PartialResult)?.text ?: "",
                        modifier = Modifier.padding(12.dp),
                        style    = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = bodySize, color = AccessibilityGray)
                    )
                }
            }

            // ── Or type ────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.height(1.dp).weight(1f)
                    .background(onBg.copy(alpha = 0.15f)))
                Text("  or type below  ",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = labelSize, color = onBg.copy(alpha = 0.5f)))
                Box(modifier = Modifier.height(1.dp).weight(1f)
                    .background(onBg.copy(alpha = 0.15f)))
            }

            OutlinedTextField(
                value         = queryText,
                onValueChange = { viewModel.onQueryChanged(it) },
                modifier      = Modifier.fillMaxWidth(),
                placeholder   = {
                    Text("Type your health question here…",
                        fontSize = bodySize, color = onBg.copy(alpha = 0.4f))
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = bodySize, color = onBg),
                shape  = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = accent,
                    unfocusedBorderColor = onBg.copy(alpha = 0.3f),
                    cursorColor          = accent
                ),
                maxLines = 4
            )

            // ── Ask button ─────────────────────────────────────────────
            Button(
                onClick  = { viewModel.askQuestion() },
                modifier = Modifier.fillMaxWidth().height(buttonSize),
                enabled  = queryText.isNotBlank() && uiState !is GeminiUiState.Loading,
                shape    = RoundedCornerShape(16.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = if (highContrast) Color.White else AccessibilityGray)
            ) {
                if (uiState is GeminiUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color    = if (highContrast) Color.Black else Color.White,
                        strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Vita is thinking…",
                        fontSize = labelSize,
                        color    = if (highContrast) Color.Black else Color.White)
                } else {
                    Text("Ask Vita",
                        fontSize   = labelSize,
                        fontWeight = FontWeight.Bold,
                        color      = if (highContrast) Color.Black else Color.White)
                }
            }

            // ── Response ───────────────────────────────────────────────
            AnimatedVisibility(
                visible = uiState is GeminiUiState.Success || uiState is GeminiUiState.Error,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
            ) {
                when (uiState) {
                    is GeminiUiState.Success -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Card(
                                shape  = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (highContrast) Color.DarkGray
                                    else MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("💬", fontSize = 22.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Vita says:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontSize   = labelSize,
                                                fontWeight = FontWeight.Bold,
                                                color      = if (highContrast) Color.White
                                                else AccessibilityGray))
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        (uiState as GeminiUiState.Success).response,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize   = bodySize,
                                            lineHeight = (bodySize.value * 1.6f).sp,
                                            color      = if (highContrast) Color.White
                                            else MaterialTheme.colorScheme.onSurface)
                                    )
                                }
                            }

                            // Big speak again button
                            Button(
                                onClick  = { viewModel.speakResponse() },
                                modifier = Modifier.fillMaxWidth().height(buttonSize),
                                shape    = RoundedCornerShape(16.dp),
                                colors   = ButtonDefaults.buttonColors(
                                    containerColor = if (highContrast) Color.Yellow
                                    else AccessibilityGray.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read aloud",
                                    tint     = if (highContrast) Color.Black else AccessibilityGray,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Read Aloud Again",
                                    fontSize   = labelSize,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = if (highContrast) Color.Black else AccessibilityGray)
                            }
                        }
                    }
                    is GeminiUiState.Error -> {
                        Card(shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Text(
                                (uiState as GeminiUiState.Error).message,
                                modifier = Modifier.padding(16.dp),
                                style    = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = bodySize,
                                    color    = MaterialTheme.colorScheme.onErrorContainer))
                        }
                    }
                    else -> {}
                }
            }

            // ── Preset question buttons ────────────────────────────────
            Text("Common Questions",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize   = labelSize,
                    fontWeight = FontWeight.SemiBold,
                    color      = onBg))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                accessibilityPresets.forEach { preset ->
                    Button(
                        onClick  = {
                            viewModel.onQueryChanged(preset)
                            viewModel.askQuestion()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = if (highContrast) Color.DarkGray
                            else AccessibilityGrayLight)
                    ) {
                        Text(
                            preset,
                            style     = MaterialTheme.typography.bodyMedium.copy(
                                fontSize   = labelSize,
                                color      = if (highContrast) Color.White else AccessibilityGray,
                                fontWeight = FontWeight.Medium),
                            textAlign = TextAlign.Start,
                            modifier  = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // ── Settings sheet ─────────────────────────────────────────────────────
    if (showSettings) {
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState       = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Accessibility Settings",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold, color = AccessibilityGray))

                SettingsRow(
                    label    = "Large Text",
                    subLabel = "Bigger font across the screen",
                    checked  = largeText,
                    onToggle = { viewModel.toggleLargeText() }
                )
                SettingsRow(
                    label    = "High Contrast",
                    subLabel = "Black background, white text",
                    checked  = highContrast,
                    onToggle = { viewModel.toggleHighContrast() }
                )
                SettingsRow(
                    label    = "Auto Speak",
                    subLabel = "Read Vita's response aloud automatically",
                    checked  = autoSpeak,
                    onToggle = { viewModel.toggleAutoSpeak() }
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(
    label    : String,
    subLabel : String,
    checked  : Boolean,
    onToggle : () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            Text(subLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)))
        }
        Switch(
            checked         = checked,
            onCheckedChange = { onToggle() },
            colors          = SwitchDefaults.colors(
                checkedThumbColor  = Color.White,
                checkedTrackColor  = AccessibilityGray
            )
        )
    }
}