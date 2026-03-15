package com.vitalvoice.app.ui.screens.mentalhealth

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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.vitalvoice.app.data.MentalHealthEntry
import com.vitalvoice.app.data.MoodLevel
import com.vitalvoice.app.data.emotionTags
import com.vitalvoice.app.models.ChatMessage
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.ui.components.VoiceButton
import com.vitalvoice.app.ui.theme.MentalPink
import com.vitalvoice.app.ui.theme.MentalPinkLight
import com.vitalvoice.app.utils.SpeechState
import com.vitalvoice.app.viewmodel.MentalHealthTab
import com.vitalvoice.app.viewmodel.MentalHealthViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MentalHealthScreen(
    navController : NavController,
    viewModel     : MentalHealthViewModel = viewModel()
) {
    val currentTab        by viewModel.currentTab.collectAsStateWithLifecycle()
    val uiState           by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState     by viewModel.playbackState.collectAsStateWithLifecycle()
    val speechState       by viewModel.speechState.collectAsStateWithLifecycle()
    val checkInSubmitted  by viewModel.checkInSubmitted.collectAsStateWithLifecycle()

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result) {
            viewModel.onSpeechResult((speechState as SpeechState.Result).text)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Mental Health",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color      = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            "Daily check-in with Vita",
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
                    if (checkInSubmitted) {
                        IconButton(onClick = { viewModel.resetCheckIn() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "New check-in",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MentalPink
                )
            )
        },
        bottomBar = {
            TabBar(
                currentTab    = currentTab,
                onTabSelected = { viewModel.switchTab(it) }
            )
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            },
            modifier = Modifier.padding(paddingValues),
            label    = "tab_content"
        ) { tab ->
            when (tab) {
                MentalHealthTab.CHECK_IN -> CheckInTab(viewModel = viewModel)
                MentalHealthTab.CHAT     -> ChatTab(
                    viewModel     = viewModel,
                    micPermission = micPermission,
                    uiState       = uiState,
                    playbackState = playbackState,
                    speechState   = speechState
                )
                MentalHealthTab.HISTORY  -> HistoryTab(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TabBar(
    currentTab    : MentalHealthTab,
    onTabSelected : (MentalHealthTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = currentTab == MentalHealthTab.CHECK_IN,
            onClick  = { onTabSelected(MentalHealthTab.CHECK_IN) },
            icon     = { Text("😊", fontSize = 20.sp) },
            label    = { Text("Check-in") },
            colors   = NavigationBarItemDefaults.colors(
                indicatorColor    = MentalPinkLight,
                selectedIconColor = MentalPink,
                selectedTextColor = MentalPink
            )
        )
        NavigationBarItem(
            selected = currentTab == MentalHealthTab.CHAT,
            onClick  = { onTabSelected(MentalHealthTab.CHAT) },
            icon     = {
                Icon(
                    Icons.Default.AutoFixHigh,
                    contentDescription = null,
                    modifier           = Modifier.size(20.dp)
                )
            },
            label  = { Text("Talk to Vita") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor    = MentalPinkLight,
                selectedIconColor = MentalPink,
                selectedTextColor = MentalPink
            )
        )
        NavigationBarItem(
            selected = currentTab == MentalHealthTab.HISTORY,
            onClick  = { onTabSelected(MentalHealthTab.HISTORY) },
            icon     = {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    modifier           = Modifier.size(20.dp)
                )
            },
            label  = { Text("History") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor    = MentalPinkLight,
                selectedIconColor = MentalPink,
                selectedTextColor = MentalPink
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckInTab(viewModel: MentalHealthViewModel) {
    val selectedMood     by viewModel.selectedMood.collectAsStateWithLifecycle()
    val selectedEmotions by viewModel.selectedEmotions.collectAsStateWithLifecycle()
    val journalText      by viewModel.journalText.collectAsStateWithLifecycle()
    val uiState          by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text  = "How are you feeling today?",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color      = MentalPink
            )
        )
        Text(
            text  = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        )

        Card(
            shape  = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MentalPinkLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Select your mood",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = MentalPink
                    )
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MoodLevel.entries.forEach { mood ->
                        MoodButton(
                            mood       = mood,
                            isSelected = selectedMood == mood,
                            onClick    = { viewModel.selectMood(mood) }
                        )
                    }
                }
            }
        }

        Card(
            shape  = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "How are you feeling? (select all that apply)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = MentalPink
                    )
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp)
                ) {
                    emotionTags.forEach { emotion ->
                        val isSelected = emotion in selectedEmotions
                        FilterChip(
                            selected = isSelected,
                            onClick  = { viewModel.toggleEmotion(emotion) },
                            label    = { Text(emotion, fontSize = 13.sp) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MentalPink,
                                selectedLabelColor     = Color.White,
                                containerColor         = MaterialTheme.colorScheme.surface,
                                labelColor             = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value         = journalText,
            onValueChange = { viewModel.onJournalChanged(it) },
            modifier      = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder   = {
                Text(
                    "What's on your mind today? (optional)",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            },
            shape  = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MentalPink
            )
        )

        Button(
            onClick  = { viewModel.submitCheckIn() },
            modifier = Modifier.fillMaxWidth(),
            enabled  = uiState !is GeminiUiState.Loading &&
                    uiState !is GeminiUiState.Streaming,
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = MentalPink)
        ) {
            if (uiState is GeminiUiState.Loading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    color       = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text("Talking to Vita...")
            } else {
                Text(
                    "Check In with Vita  ${selectedMood?.emoji ?: ""}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MoodButton(
    mood       : MoodLevel,
    isSelected : Boolean,
    onClick    : () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Color(mood.colorHex)
                    else Color(mood.colorHex).copy(alpha = 0.25f)
                )
                .then(
                    if (isSelected) Modifier.border(2.dp, MentalPink, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(mood.emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text  = mood.label,
            style = MaterialTheme.typography.labelSmall.copy(
                color      = if (isSelected) MentalPink
                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize   = 9.sp
            )
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun ChatTab(
    viewModel     : MentalHealthViewModel,
    micPermission : com.google.accompanist.permissions.PermissionState,
    uiState       : GeminiUiState,
    playbackState : com.vitalvoice.app.api.PlaybackState,
    speechState   : SpeechState
) {
    val messages  by viewModel.messages.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        LazyColumn(
            state               = listState,
            modifier            = Modifier.weight(1f),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item { VitaWelcomeCard() }
            }

            items(messages, key = { it.id }) { message ->
                MentalHealthChatBubble(
                    message = message,
                    onSpeak = { viewModel.speakMessage(message.text) }
                )
            }

            if (uiState is GeminiUiState.Streaming) {
                item {
                    MentalHealthStreamingBubble(
                        text = (uiState as GeminiUiState.Streaming).partialText
                    )
                }
            }
            if (uiState is GeminiUiState.Loading) {
                item { VitaTypingIndicator() }
            }
        }

        AnimatedVisibility(visible = uiState is GeminiUiState.Success) {
            Surface(shadowElevation = 2.dp) {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    VoiceButton(
                        playbackState = playbackState,
                        onSpeak       = { viewModel.speakLatestResponse() },
                        onPause       = { viewModel.pauseVoice() },
                        onResume      = { viewModel.resumeVoice() },
                        onStop        = { viewModel.stopVoice() },
                        accentColor   = MentalPink
                    )
                }
            }
        }

        AnimatedVisibility(visible = speechState is SpeechState.Listening) {
            Surface(color = MentalPink.copy(alpha = 0.08f)) {
                Row(
                    modifier          = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val infiniteTransition =
                        rememberInfiniteTransition(label = "mic_pulse")
                    val alpha by infiniteTransition.animateFloat(
                        initialValue  = 0.5f,
                        targetValue   = 1.0f,
                        animationSpec = infiniteRepeatable(
                            tween(700), RepeatMode.Reverse
                        ),
                        label = "alpha"
                    )
                    Icon(
                        Icons.Default.Mic, null,
                        tint     = MentalPink.copy(alpha = alpha),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Listening... share how you feel",
                        style = MaterialTheme.typography.bodySmall.copy(color = MentalPink)
                    )
                }
            }
        }

        Surface(shadowElevation = 8.dp) {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value         = chatInput,
                    onValueChange = { viewModel.onChatInputChanged(it) },
                    modifier      = Modifier.weight(1f),
                    placeholder   = {
                        Text(
                            "Talk to Vita...",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    },
                    shape    = RoundedCornerShape(24.dp),
                    maxLines = 3,
                    colors   = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MentalPink
                    )
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (speechState is SpeechState.Listening) MentalPink
                            else MentalPink.copy(alpha = 0.12f)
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
                        contentDescription = "Voice input",
                        tint     = if (speechState is SpeechState.Listening)
                            Color.White else MentalPink,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (chatInput.isNotBlank()) MentalPink
                            else MentalPink.copy(alpha = 0.2f)
                        )
                        .clickable(enabled = chatInput.isNotBlank()) {
                            viewModel.sendMessage()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState is GeminiUiState.Loading ||
                        uiState is GeminiUiState.Streaming) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(20.dp),
                            color       = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint     = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VitaWelcomeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = MentalPinkLight)
    ) {
        Column(
            modifier            = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("💜", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "I'm Vita, your mental wellness companion.",
                style     = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color      = MentalPink
                ),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "This is a safe space. Share how you're feeling — " +
                        "I'm here to listen and support you.",
                style     = MaterialTheme.typography.bodySmall.copy(
                    color = MentalPink.copy(alpha = 0.75f)
                ),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Complete the Check-in tab first, or start chatting directly.",
                style     = MaterialTheme.typography.labelSmall.copy(
                    color = MentalPink.copy(alpha = 0.55f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MentalHealthChatBubble(
    message : ChatMessage,
    onSpeak : () -> Unit
) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser)
            Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MentalPink),
                contentAlignment = Alignment.Center
            ) {
                Text("💜", fontSize = 16.sp)
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier            = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (message.isFromUser)
                Alignment.End else Alignment.Start
        ) {
            Card(
                shape  = RoundedCornerShape(
                    topStart    = if (message.isFromUser) 16.dp else 4.dp,
                    topEnd      = if (message.isFromUser) 4.dp else 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd   = 16.dp
                ),
                colors    = CardDefaults.cardColors(
                    containerColor = if (message.isFromUser) MentalPink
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

            if (!message.isFromUser) {
                IconButton(
                    onClick  = onSpeak,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Mic, "Speak",
                        tint     = MentalPink.copy(alpha = 0.5f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MentalHealthStreamingBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MentalPink),
            contentAlignment = Alignment.Center
        ) {
            Text("💜", fontSize = 16.sp)
        }
        Spacer(Modifier.width(8.dp))
        Card(
            modifier = Modifier.widthIn(max = 300.dp),
            shape    = RoundedCornerShape(
                topStart = 4.dp, topEnd = 16.dp,
                bottomStart = 16.dp, bottomEnd = 16.dp
            ),
            colors   = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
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
                        val transition = rememberInfiniteTransition(label = "dot_$index")
                        val scale by transition.animateFloat(
                            initialValue  = 0.5f,
                            targetValue   = 1f,
                            animationSpec = infiniteRepeatable(
                                tween(400, delayMillis = index * 130),
                                RepeatMode.Reverse
                            ),
                            label = "scale_$index"
                        )
                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MentalPink.copy(alpha = 0.6f))
                        )
                        if (index < 2) Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VitaTypingIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier          = Modifier.padding(start = 4.dp)
    ) {
        CircularProgressIndicator(
            modifier    = Modifier.size(16.dp),
            color       = MentalPink,
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "Vita is listening...",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun HistoryTab(viewModel: MentalHealthViewModel) {
    val entries by viewModel.messages.collectAsStateWithLifecycle()

    if (entries.isEmpty()) {
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("📅", fontSize = 52.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "No check-ins yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color      = MentalPink
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Your daily check-ins will appear here.",
                style     = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                ),
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier            = Modifier.fillMaxSize()
        ) {
            item {
                Text(
                    "Past Interaction",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color      = MentalPink
                    )
                )
            }
            items(entries, key = { it.id }) { entry ->
                MentalHealthChatBubble(
                    message = entry,
                    onSpeak = { viewModel.speakMessage(entry.text) }
                )
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(entry: MentalHealthEntry) {
    val mood        = MoodLevel.fromScore(entry.moodScore)
    val displayDate = try {
        val sdf  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = sdf.parse(entry.date)
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date!!)
    } catch (e: Exception) { entry.date }

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = Color(mood.colorHex).copy(alpha = 0.2f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(mood.emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            mood.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color      = MentalPink
                            )
                        )
                        Text(
                            displayDate,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
                if (entry.emotions.isNotBlank()) {
                    Text(
                        text     = entry.emotions.split(",").take(2).joinToString(", "),
                        style    = MaterialTheme.typography.labelSmall.copy(
                            color = MentalPink.copy(alpha = 0.7f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 120.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    if (entry.journalNote.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "📝 ${entry.journalNote}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        )
                    }
                    if (entry.aiResponse.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MentalPinkLight
                        ) {
                            Text(
                                "💜 ${entry.aiResponse.take(200)}${if (entry.aiResponse.length > 200) "…" else ""}",
                                modifier = Modifier.padding(10.dp),
                                style    = MaterialTheme.typography.bodySmall.copy(
                                    color = MentalPink
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
