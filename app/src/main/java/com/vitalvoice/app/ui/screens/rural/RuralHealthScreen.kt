package com.vitalvoice.app.ui.screens.rural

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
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
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import com.vitalvoice.app.models.ChatMessage
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.ui.components.VoiceButton
import com.vitalvoice.app.ui.theme.RuralBrown
import com.vitalvoice.app.ui.theme.RuralBrownLight
import com.vitalvoice.app.utils.SpeechState
import com.vitalvoice.app.viewmodel.RuralHealthViewModel
import com.vitalvoice.app.viewmodel.ruralHealthQuickTopics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class,
    ExperimentalLayoutApi::class)
@Composable
fun RuralHealthScreen(
    navController : NavController,
    viewModel     : RuralHealthViewModel = viewModel()
) {
    val messages      by viewModel.messages.collectAsStateWithLifecycle()
    val inputText     by viewModel.inputText.collectAsStateWithLifecycle()
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val speechState   by viewModel.speechState.collectAsStateWithLifecycle()

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val listState     = rememberLazyListState()

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result)
            viewModel.onSpeechResult((speechState as SpeechState.Result).text)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Rural Health Assistant",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.SemiBold))
                        Text("Field decision support for health workers",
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
                    IconButton(onClick = { viewModel.startNewSession() }) {
                        Icon(Icons.Default.Add, "New session", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RuralBrown)
            )
        }
    ) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
                .imePadding()
        ) {
            // ── Chat messages ──────────────────────────────────────────
            LazyColumn(
                state           = listState,
                modifier        = Modifier.weight(1f),
                contentPadding  = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Welcome + quick topics when empty
                if (messages.isEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            RuralWelcomeCard()
                            Text("Quick Reference",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold, color = RuralBrown))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement   = Arrangement.spacedBy(8.dp)
                            ) {
                                ruralHealthQuickTopics.forEach { topic ->
                                    SuggestionChip(
                                        onClick = {
                                            viewModel.onInputChanged(topic.query)
                                            viewModel.sendMessage()
                                        },
                                        label   = { Text(topic.title, fontSize = 12.sp) },
                                        colors  = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = RuralBrownLight,
                                            labelColor     = RuralBrown
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { message ->
                    RuralChatBubble(
                        message  = message,
                        onSpeak  = { viewModel.speakMessage(message.text) }
                    )
                }

                if (uiState is GeminiUiState.Streaming) {
                    item {
                        RuralStreamingBubble(
                            (uiState as GeminiUiState.Streaming).partialText
                        )
                    }
                }
                if (uiState is GeminiUiState.Loading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 4.dp)) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = RuralBrown, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Vita is consulting guidelines…",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)))
                        }
                    }
                }
            }

            // ── Voice bar ──────────────────────────────────────────────
            AnimatedVisibility(visible = uiState is GeminiUiState.Success) {
                Surface(shadowElevation = 2.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center) {
                        VoiceButton(
                            playbackState = playbackState,
                            onSpeak   = { viewModel.speakResponse() },
                            onPause   = { viewModel.pauseVoice() },
                            onResume  = { viewModel.resumeVoice() },
                            onStop    = { viewModel.stopVoice() },
                            accentColor = RuralBrown
                        )
                    }
                }
            }

            // ── Listening indicator ────────────────────────────────────
            AnimatedVisibility(visible = speechState is SpeechState.Listening) {
                Surface(color = RuralBrown.copy(alpha = 0.08f)) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        val pulse = rememberInfiniteTransition(label = "mic")
                        val alpha by pulse.animateFloat(
                            0.5f, 1f,
                            infiniteRepeatable(tween(700), RepeatMode.Reverse),
                            label = "alpha"
                        )
                        Icon(Icons.Default.Mic, null,
                            tint = RuralBrown.copy(alpha = alpha),
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Listening…",
                            style = MaterialTheme.typography.bodySmall.copy(color = RuralBrown))
                    }
                }
            }

            // ── Input bar ──────────────────────────────────────────────
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value         = inputText,
                        onValueChange = { viewModel.onInputChanged(it) },
                        modifier      = Modifier.weight(1f),
                        placeholder   = { Text("Ask a clinical question…") },
                        shape         = RoundedCornerShape(24.dp),
                        maxLines      = 3,
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RuralBrown)
                    )
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(
                                if (speechState is SpeechState.Listening) RuralBrown
                                else RuralBrown.copy(alpha = 0.12f)
                            )
                            .clickable {
                                if (micPermission.status.isGranted) {
                                    if (speechState is SpeechState.Listening)
                                        viewModel.stopListening()
                                    else viewModel.startListening()
                                } else micPermission.launchPermissionRequest()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (speechState is SpeechState.Listening)
                                Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mic",
                            tint = if (speechState is SpeechState.Listening) Color.White else RuralBrown,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && uiState !is GeminiUiState.Loading) RuralBrown
                                else RuralBrown.copy(alpha = 0.2f)
                            )
                            .clickable(enabled = inputText.isNotBlank() && uiState !is GeminiUiState.Loading) {
                                viewModel.sendMessage()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState is GeminiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuralWelcomeCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RuralBrownLight)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("👨‍⚕️ Rural Health Worker Assistant",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = RuralBrown))
            Spacer(Modifier.height(8.dp))
            Text("I'm here to provide quick clinical guidelines and health education support in the field.",
                style = MaterialTheme.typography.bodySmall.copy(color = RuralBrown))
        }
    }
}

@Composable
private fun RuralChatBubble(message: ChatMessage, onSpeak: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(RuralBrown),
                contentAlignment = Alignment.Center) {
                Text("V", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(8.dp))
        }
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp, topEnd = 16.dp,
                bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) RuralBrown else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(message.text, style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (message.isFromUser) Color.White else MaterialTheme.colorScheme.onSurface
                ))
                if (!message.isFromUser) {
                    Spacer(Modifier.height(4.dp))
                    IconButton(onClick = onSpeak, modifier = Modifier.size(24.dp).align(Alignment.End)) {
                        Icon(Icons.Default.Mic, null, tint = RuralBrown.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RuralStreamingBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(RuralBrown),
            contentAlignment = Alignment.Center) {
            Text("V", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(8.dp))
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(text, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
