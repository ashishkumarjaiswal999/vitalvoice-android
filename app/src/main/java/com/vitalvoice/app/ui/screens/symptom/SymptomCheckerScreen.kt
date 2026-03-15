package com.vitalvoice.app.ui.screens.symptom

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.vitalvoice.app.ui.theme.SymptomPurple
import com.vitalvoice.app.ui.theme.SymptomPurpleLight
import com.vitalvoice.app.utils.SpeechState
import com.vitalvoice.app.viewmodel.SymptomCheckerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SymptomCheckerScreen(
    navController : NavController,
    viewModel     : SymptomCheckerViewModel = viewModel()
) {
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val messages      by viewModel.messages.collectAsStateWithLifecycle()
    val chatInput     by viewModel.chatInput.collectAsStateWithLifecycle()
    val speechState   by viewModel.speechState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result) {
            viewModel.onSpeechResult((speechState as SpeechState.Result).text)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val focusManager = LocalFocusManager.current
    val isLoading = uiState is GeminiUiState.Loading || uiState is GeminiUiState.Streaming

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Symptom Checker",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                "AI-powered health insights",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        if (messages.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearChat() }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Clear chat",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SymptomPurple
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
            ) {
                LazyColumn(
                    state             = listState,
                    modifier          = Modifier.weight(1f),
                    contentPadding    = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (messages.isEmpty()) {
                        item { WelcomeCard() }
                    }

                    items(messages, key = { it.id }) { message ->
                        AnimatedVisibility(
                            visible = true,
                            enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
                        ) {
                            ChatBubble(
                                message        = message,
                                onSpeakMessage = { viewModel.speakMessage(message.text) }
                            )
                        }
                    }

                    if (uiState is GeminiUiState.Streaming) {
                        item {
                            StreamingBubble(
                                text = (uiState as GeminiUiState.Streaming).partialText
                            )
                        }
                    }

                    if (uiState is GeminiUiState.Error) {
                        item {
                            ErrorBubble(
                                message = (uiState as GeminiUiState.Error).message,
                                onRetry = { viewModel.sendMessage() }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = uiState is GeminiUiState.Success) {
                    Surface(shadowElevation = 4.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            VoiceButton(
                                playbackState = playbackState,
                                onSpeak       = { viewModel.speakLatestResponse() },
                                onPause       = { viewModel.pauseVoice() },
                                onResume      = { viewModel.resumeVoice() },
                                onStop        = { viewModel.stopVoice() },
                                accentColor   = SymptomPurple
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = speechState is SpeechState.Listening ||
                            speechState is SpeechState.PartialResult
                ) {
                    SpeechIndicator(speechState = speechState)
                }

                InputBar(
                    text          = chatInput,
                    onTextChanged = viewModel::onChatInputChanged,
                    onSend        = {
                        focusManager.clearFocus()
                        viewModel.sendMessage()
                    },
                    onMicClick    = {
                        if (micPermission.status.isGranted) {
                            if (speechState is SpeechState.Listening) {
                                viewModel.stopListening()
                            } else {
                                viewModel.startListening()
                            }
                        } else {
                            micPermission.launchPermissionRequest()
                        }
                    },
                    isListening   = speechState is SpeechState.Listening,
                    isBusy        = isLoading
                )
            }
        }

        // ── BIG LOADING OVERLAY ──────────────────────────────────────────
        AnimatedVisibility(
            visible = uiState is GeminiUiState.Loading,
            enter   = fadeIn(),
            exit    = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape  = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier            = Modifier.padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Big spinner
                        CircularProgressIndicator(
                            modifier    = Modifier.size(72.dp),
                            color       = SymptomPurple,
                            strokeWidth = 6.dp
                        )

                        // Vita avatar
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SymptomPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "V",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Text(
                            text  = "Vita is analyzing...",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color      = SymptomPurple
                            )
                        )

                        Text(
                            text      = "Running AI agents + medical knowledge base\nThis may take 15-20 seconds",
                            style     = MaterialTheme.typography.bodySmall.copy(
                                color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        )

                        // Animated dots
                        AnimatedDots()
                    }
                }
            }
        }
    }
}

// ── Animated dots ────────────────────────────────────────────────────────────

@Composable
private fun AnimatedDots() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "dot_$index")
            val scale by infiniteTransition.animateFloat(
                initialValue  = 0.5f,
                targetValue   = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation  = tween(500, delayMillis = index * 160, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_scale_$index"
            )
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(SymptomPurple.copy(alpha = 0.7f))
            )
        }
    }
}

// ── Welcome card ─────────────────────────────────────────────────────────────

@Composable
private fun WelcomeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = SymptomPurpleLight)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text  = "👋 Hello! I'm Vita",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color      = SymptomPurple
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "Describe your symptoms and I'll help you understand what might be going on.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SymptomPurple.copy(alpha = 0.8f)
                )
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text  = "You can type or tap the 🎤 mic button to speak.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SymptomPurple.copy(alpha = 0.7f)
                )
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text  = "Try saying:",
                style = MaterialTheme.typography.labelMedium.copy(
                    color      = SymptomPurple,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(8.dp))
            listOf(
                "I have a headache and fever since yesterday",
                "My throat is sore and I feel tired",
                "I have chest pain when I breathe deeply"
            ).forEach { prompt ->
                Row(
                    modifier          = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SymptomPurple.copy(alpha = 0.5f))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = "\"$prompt\"",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SymptomPurple.copy(alpha = 0.75f)
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text  = "⚕️ For emergencies, please call your local emergency number immediately.",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SymptomPurple.copy(alpha = 0.6f)
                )
            )
        }
    }
}

// ── Chat bubble ───────────────────────────────────────────────────────────────

@Composable
private fun ChatBubble(
    message       : ChatMessage,
    onSpeakMessage: () -> Unit
) {
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val timeString = timeFormat.format(Date(message.timestamp))

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SymptomPurple),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "V",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color      = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier            = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
        ) {
            Card(
                shape  = RoundedCornerShape(
                    topStart    = if (message.isFromUser) 16.dp else 4.dp,
                    topEnd      = if (message.isFromUser) 4.dp  else 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd   = 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (message.isFromUser) SymptomPurple
                    else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Text(
                    text     = message.text,
                    modifier = Modifier.padding(12.dp),
                    style    = MaterialTheme.typography.bodyMedium.copy(
                        color      = if (message.isFromUser) Color.White
                        else MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp
                    )
                )
            }

            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier              = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
            ) {
                Text(
                    text  = timeString,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                )
                if (!message.isFromUser) {
                    IconButton(
                        onClick  = onSpeakMessage,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Mic,
                            contentDescription = "Speak this response",
                            tint               = SymptomPurple.copy(alpha = 0.6f),
                            modifier           = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ── Streaming bubble ──────────────────────────────────────────────────────────

@Composable
private fun StreamingBubble(text: String) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(SymptomPurple),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "V",
                style = MaterialTheme.typography.labelMedium.copy(
                    color      = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(Modifier.width(8.dp))

        Card(
            modifier  = Modifier.widthIn(max = 300.dp),
            shape     = RoundedCornerShape(
                topStart = 4.dp, topEnd = 16.dp,
                bottomStart = 16.dp, bottomEnd = 16.dp
            ),
            colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (text.isNotBlank()) {
                    Text(
                        text  = text,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp)
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { index ->
                        val infiniteTransition = rememberInfiniteTransition(label = "dot_$index")
                        val scale by infiniteTransition.animateFloat(
                            initialValue  = 0.5f,
                            targetValue   = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation  = tween(400, delayMillis = index * 130, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "dot_scale_$index"
                        )
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(SymptomPurple.copy(alpha = 0.6f))
                        )
                        if (index < 2) Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

// ── Error bubble ──────────────────────────────────────────────────────────────

@Composable
private fun ErrorBubble(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text     = message,
                modifier = Modifier.weight(1f),
                style    = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            )
        }
    }
}

// ── Speech indicator ──────────────────────────────────────────────────────────

@Composable
private fun SpeechIndicator(speechState: SpeechState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color    = SymptomPurple.copy(alpha = 0.08f)
    ) {
        AnimatedContent(
            targetState    = speechState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label          = "speech_indicator"
        ) { state ->
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
                val alpha by infiniteTransition.animateFloat(
                    initialValue  = 0.5f,
                    targetValue   = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation  = tween(700),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "mic_alpha"
                )
                Icon(
                    imageVector        = Icons.Default.Mic,
                    contentDescription = null,
                    tint               = SymptomPurple.copy(alpha = alpha),
                    modifier           = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text  = when (state) {
                        is SpeechState.Listening     -> "Listening... speak your symptoms"
                        is SpeechState.PartialResult -> "\"${state.text}\""
                        else                         -> ""
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = SymptomPurple)
                )
            }
        }
    }
}

// ── Input bar ─────────────────────────────────────────────────────────────────

@Composable
private fun InputBar(
    text          : String,
    onTextChanged : (String) -> Unit,
    onSend        : () -> Unit,
    onMicClick    : () -> Unit,
    isListening   : Boolean,
    isBusy        : Boolean
) {
    Surface(
        shadowElevation = 8.dp,
        color           = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value         = text,
                onValueChange = onTextChanged,
                modifier      = Modifier.weight(1f),
                placeholder   = {
                    Text(
                        "Describe your symptoms...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    )
                },
                shape           = RoundedCornerShape(24.dp),
                maxLines        = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction      = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                colors          = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = SymptomPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                enabled = !isBusy
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isListening) SymptomPurple
                        else SymptomPurple.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onMicClick) {
                    Icon(
                        imageVector        = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Start voice input",
                        tint               = if (isListening) Color.White else SymptomPurple,
                        modifier           = Modifier.size(22.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (text.isNotBlank() && !isBusy) SymptomPurple
                        else SymptomPurple.copy(alpha = 0.2f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onSend,
                    enabled = text.isNotBlank() && !isBusy
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(20.dp),
                            color       = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint               = Color.White,
                            modifier           = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}