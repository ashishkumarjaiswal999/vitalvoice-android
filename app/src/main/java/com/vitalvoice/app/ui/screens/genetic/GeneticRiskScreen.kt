package com.vitalvoice.app.ui.screens.genetic

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.vitalvoice.app.ui.theme.GeneticCyan
import com.vitalvoice.app.ui.theme.GeneticCyanLight
import com.vitalvoice.app.viewmodel.GeneticRiskViewModel
import com.vitalvoice.app.viewmodel.geneticRiskTopics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GeneticRiskScreen(
    navController : NavController,
    viewModel     : GeneticRiskViewModel = viewModel()
) {
    val queryText     by viewModel.queryText.collectAsStateWithLifecycle()
    val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val history       by viewModel.history.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Genetic Risk Explainer",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.SemiBold))
                        Text("Understand your genetic health factors",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GeneticCyan)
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
            // Intro card
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GeneticCyanLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🧬", fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Know Your Genes",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold, color = GeneticCyan))
                        Text("Learn what genetic conditions run in families " +
                                "and what you can do about them.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = GeneticCyan.copy(alpha = 0.75f)))
                    }
                }
            }

            // Topic chips
            Text("Common Genetic Topics",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = GeneticCyan))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                geneticRiskTopics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick  = { viewModel.selectTopic(topic) },
                        label    = { Text(topic, fontSize = 12.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GeneticCyan,
                            selectedLabelColor     = Color.White,
                            containerColor         = GeneticCyanLight,
                            labelColor             = GeneticCyan
                        )
                    )
                }
            }

            // Custom query
            Text("Ask about any genetic condition",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = GeneticCyan))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value         = queryText,
                    onValueChange = { viewModel.onQueryChanged(it) },
                    modifier      = Modifier.weight(1f),
                    placeholder   = { Text("e.g. My father had Huntington's disease…") },
                    shape         = RoundedCornerShape(12.dp),
                    maxLines      = 3,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GeneticCyan)
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (queryText.isNotBlank() && uiState !is GeminiUiState.Loading)
                                GeneticCyan else GeneticCyan.copy(alpha = 0.25f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { viewModel.explainRisk() },
                        enabled = queryText.isNotBlank() && uiState !is GeminiUiState.Loading
                    ) {
                        if (uiState is GeminiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, "Explain",
                                tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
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
                                shape  = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🧬", fontSize = 20.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Vita's Explanation",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = GeneticCyan))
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
                                    accentColor = GeneticCyan
                                )
                            }
                            Text(
                                "🧑‍⚕️ Consult a certified genetic counsellor for personalised advice.",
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

            // History
            if (history.size > 1) {
                Text("Previous Queries",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold, color = GeneticCyan))
                
                // Group messages into question/answer pairs
                history.chunked(2).forEach { pair ->
                    val question = pair.getOrNull(0)?.text ?: ""
                    val answer   = pair.getOrNull(1)?.text ?: ""
                    
                    if (question.isNotBlank()) {
                        var expanded by remember { mutableStateOf(false) }
                        Card(
                            modifier  = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                            shape     = RoundedCornerShape(12.dp),
                            colors    = CardDefaults.cardColors(containerColor = GeneticCyanLight)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(question,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GeneticCyan, fontWeight = FontWeight.SemiBold),
                                    maxLines = if (expanded) Int.MAX_VALUE else 1)
                                if (expanded && answer.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(answer,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            lineHeight = 20.sp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
