package com.vitalvoice.app.ui.screens.child

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.ui.components.VoiceButton
import com.vitalvoice.app.ui.theme.ChildOrange
import com.vitalvoice.app.ui.theme.ChildOrangeLight
import com.vitalvoice.app.viewmodel.ChildHealthViewModel
import com.vitalvoice.app.viewmodel.childHealthTopics
import com.vitalvoice.app.viewmodel.formatChildAge

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChildHealthScreen(
    navController : NavController,
    viewModel     : ChildHealthViewModel = viewModel()
) {
    val childName     by viewModel.childName.collectAsStateWithLifecycle()
    val ageMonths     by viewModel.childAgeMonths.collectAsStateWithLifecycle()
    val queryText     by viewModel.queryText.collectAsStateWithLifecycle()
    val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Child Health Tracker",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.SemiBold))
                        Text("Paediatric AI guidance",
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
                        IconButton(onClick = { viewModel.resetQuery() }) {
                            Icon(Icons.Default.Refresh, "Reset", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChildOrange)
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
            // ── Child profile card ─────────────────────────────────────
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ChildOrangeLight)
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👶", fontSize = 28.sp)
                        Spacer(Modifier.width(10.dp))
                        Text("Child Profile",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold, color = ChildOrange))
                    }

                    OutlinedTextField(
                        value         = childName,
                        onValueChange = { viewModel.onChildNameChanged(it) },
                        label         = { Text("Child's name (optional)") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        shape         = RoundedCornerShape(12.dp),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChildOrange)
                    )

                    // Age slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Age", style = MaterialTheme.typography.labelMedium.copy(
                                color = ChildOrange, fontWeight = FontWeight.SemiBold))
                            Text(
                                formatChildAge(ageMonths),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = ChildOrange, fontWeight = FontWeight.Bold)
                            )
                        }
                        Slider(
                            value         = ageMonths.toFloat(),
                            onValueChange = { viewModel.onAgeChanged(it.toInt()) },
                            valueRange    = 0f..216f,
                            steps         = 215,
                            colors        = SliderDefaults.colors(
                                thumbColor       = ChildOrange,
                                activeTrackColor = ChildOrange
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Newborn", style = MaterialTheme.typography.labelSmall.copy(
                                color = ChildOrange.copy(alpha = 0.6f)))
                            Text("18 years", style = MaterialTheme.typography.labelSmall.copy(
                                color = ChildOrange.copy(alpha = 0.6f)))
                        }
                    }
                }
            }

            // ── Quick topic chips ──────────────────────────────────────
            Text("Quick Topics",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = ChildOrange))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                childHealthTopics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick  = { viewModel.selectQuickTopic(topic) },
                        label    = { Text(topic, fontSize = 13.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChildOrange,
                            selectedLabelColor     = Color.White
                        )
                    )
                }
            }

            // ── Custom question ────────────────────────────────────────
            Text("Or ask a custom question",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = ChildOrange))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value         = queryText,
                    onValueChange = { viewModel.onQueryChanged(it) },
                    modifier      = Modifier.weight(1f),
                    placeholder   = { Text("e.g. My baby has a rash on the arm…") },
                    shape         = RoundedCornerShape(12.dp),
                    maxLines      = 3,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChildOrange)
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (queryText.isNotBlank()) ChildOrange
                            else ChildOrange.copy(alpha = 0.25f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick  = { viewModel.askQuestion() },
                        enabled  = queryText.isNotBlank() &&
                                uiState !is GeminiUiState.Loading
                    ) {
                        if (uiState is GeminiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier    = Modifier.size(20.dp),
                                color       = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, "Ask",
                                tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // ── Response ───────────────────────────────────────────────
            AnimatedVisibility(
                visible = uiState is GeminiUiState.Success || uiState is GeminiUiState.Error,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (uiState) {
                        is GeminiUiState.Success -> {
                            Card(
                                shape  = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("👨‍⚕️", fontSize = 20.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Vita's Advice",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ChildOrange))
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
                                    onSpeak   = { viewModel.speakResponse() },
                                    onPause   = { viewModel.pauseVoice() },
                                    onResume  = { viewModel.resumeVoice() },
                                    onStop    = { viewModel.stopVoice() },
                                    accentColor = ChildOrange
                                )
                            }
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
                    Text(
                        "⚕️ Always consult a paediatrician for medical decisions.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}