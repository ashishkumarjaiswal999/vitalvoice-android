package com.vitalvoice.app.ui.screens.fitfuel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import com.vitalvoice.app.ui.theme.FitFuelGreen
import com.vitalvoice.app.ui.theme.FitFuelGreenLight
import com.vitalvoice.app.viewmodel.FitFuelViewModel
import com.vitalvoice.app.viewmodel.FitGoal
import com.vitalvoice.app.viewmodel.FitnessLevel
import com.vitalvoice.app.viewmodel.fitFuelTopics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitFuelScreen(
    navController : NavController,
    viewModel     : FitFuelViewModel = viewModel()
) {
    val selectedGoal  by viewModel.selectedGoal.collectAsStateWithLifecycle()
    val fitnessLevel  by viewModel.fitnessLevel.collectAsStateWithLifecycle()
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
                        Text("FitFuel AI",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White, fontWeight = FontWeight.Bold))
                        Text("Personalised fitness & nutrition",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitFuelGreen)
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // ── Profile card ───────────────────────────────────────────
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FitFuelGreenLight)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏋️", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Text("Your Profile",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold, color = FitFuelGreen))
                    }

                    // Fitness goal selector
                    Text("Goal",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = FitFuelGreen, fontWeight = FontWeight.SemiBold))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FitGoal.entries.forEach { goal ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedGoal == goal) FitFuelGreen
                                        else FitFuelGreen.copy(alpha = 0.12f)
                                    )
                                    .clickable { viewModel.selectGoal(goal) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                Text(goal.emoji, fontSize = 18.sp)
                                Text(
                                    goal.label.split(" ").first(), // "Lose", "Build", etc.
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (selectedGoal == goal) Color.White
                                        else FitFuelGreen,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize   = 9.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Fitness level selector
                    Text("Level",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = FitFuelGreen, fontWeight = FontWeight.SemiBold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FitnessLevel.entries.forEach { level ->
                            FilterChip(
                                selected = fitnessLevel == level,
                                onClick  = { viewModel.selectLevel(level) },
                                label    = { Text(level.label) },
                                modifier = Modifier.weight(1f),
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitFuelGreen,
                                    selectedLabelColor     = Color.White,
                                    containerColor         = FitFuelGreenLight,
                                    labelColor             = FitFuelGreen
                                )
                            )
                        }
                    }
                }
            }

            // ── Topic grid ─────────────────────────────────────────────
            Text("Quick Plans",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = FitFuelGreen))

            LazyVerticalGrid(
                columns         = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement   = Arrangement.spacedBy(10.dp),
                contentPadding  = PaddingValues(0.dp),
                modifier        = Modifier.height(360.dp)
            ) {
                items(fitFuelTopics) { (emoji, title, query) ->
                    FitFuelTopicCard(
                        emoji       = emoji,
                        title       = title,
                        isSelected  = selectedTopic == query,
                        onClick     = { viewModel.selectTopic(query) }
                    )
                }
            }

            // ── Custom query ───────────────────────────────────────────
            Text("Or ask anything",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold, color = FitFuelGreen))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value         = queryText,
                    onValueChange = { viewModel.onQueryChanged(it) },
                    modifier      = Modifier.weight(1f),
                    placeholder   = { Text("e.g. I eat mostly rice and dal. Am I getting enough protein?") },
                    shape         = RoundedCornerShape(12.dp),
                    maxLines      = 3,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FitFuelGreen)
                )
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (queryText.isNotBlank() && uiState !is GeminiUiState.Loading)
                                FitFuelGreen else FitFuelGreen.copy(alpha = 0.25f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { viewModel.getAdvice() },
                        enabled = queryText.isNotBlank() && uiState !is GeminiUiState.Loading
                    ) {
                        if (uiState is GeminiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White, strokeWidth = 2.dp)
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
                                shape     = RoundedCornerShape(16.dp),
                                colors    = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🏋️", fontSize = 20.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Vita's FitFuel Plan",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = FitFuelGreen))
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        (uiState as GeminiUiState.Success).response,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 22.sp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                VoiceButton(
                                    playbackState = playbackState,
                                    onSpeak  = { viewModel.speakResponse() },
                                    onPause  = { viewModel.pauseVoice() },
                                    onResume = { viewModel.resumeVoice() },
                                    onStop   = { viewModel.stopVoice() },
                                    accentColor = FitFuelGreen
                                )
                            }
                            Text(
                                "🏃 Always consult a certified trainer or dietitian for a personalised plan.",
                                style     = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)),
                                textAlign = TextAlign.Center,
                                modifier  = Modifier.fillMaxWidth()
                            )
                        }
                        is GeminiUiState.Error -> {
                            Card(
                                shape  = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Text(
                                    (uiState as GeminiUiState.Error).message,
                                    modifier = Modifier.padding(14.dp),
                                    style    = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onErrorContainer))
                            }
                        }
                        else -> {}
                    }
                }
            }

            // ── History ────────────────────────────────────────────────
            if (history.isNotEmpty()) {
                Text("Recent Plans",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold, color = FitFuelGreen))

                history.forEach { message ->
                    var expanded by remember { mutableStateOf(false) }
                    Card(
                        modifier  = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                        shape     = RoundedCornerShape(12.dp),
                        colors    = CardDefaults.cardColors(containerColor = FitFuelGreenLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(message.text,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = FitFuelGreen, fontWeight = FontWeight.SemiBold),
                                maxLines = if (expanded) Int.MAX_VALUE else 1)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FitFuelTopicCard(
    emoji      : String,
    title      : String,
    isSelected : Boolean,
    onClick    : () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (isSelected) FitFuelGreen else FitFuelGreenLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier            = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.height(6.dp))
            Text(title,
                style     = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color      = if (isSelected) Color.White else FitFuelGreen),
                textAlign = TextAlign.Center)
        }
    }
}
