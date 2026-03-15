package com.vitalvoice.app.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vitalvoice.app.models.ModuleItem
import com.vitalvoice.app.ui.theme.VitalBlue
import com.vitalvoice.app.ui.theme.VitalBlueDark
import com.vitalvoice.app.utils.AppLanguage
import com.vitalvoice.app.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController : NavController,
    viewModel     : DashboardViewModel = viewModel()
) {
    val searchQuery       by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredModules   by viewModel.filteredModules.collectAsStateWithLifecycle()
    val currentLanguage   by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val showLanguagePicker by viewModel.showLanguagePicker.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "VitalVoice",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color      = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "Your AI Health Companion",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                    }
                },
                actions = {
                    // Language selector button
                    Surface(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { viewModel.toggleLanguagePicker() },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier          = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text  = currentLanguage.flag,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text  = currentLanguage.code.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VitalBlue
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ── Gradient header with search ────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(VitalBlue, VitalBlueDark)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column {
                    // Language banner
                    if (currentLanguage.code != "en") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier          = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(currentLanguage.flag, fontSize = 18.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text  = "AI responding in ${currentLanguage.displayName} (${currentLanguage.nativeName})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value         = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier      = Modifier.fillMaxWidth(),
                        placeholder   = {
                            Text(
                                "Search modules…",
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        },
                        leadingIcon   = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f)
                            )
                        },
                        shape  = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Color.White.copy(alpha = 0.6f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            cursorColor          = Color.White,
                            focusedTextColor     = Color.White,
                            unfocusedTextColor   = Color.White
                        ),
                        singleLine = true
                    )
                }
            }

            // ── Module grid ────────────────────────────────────────────
            if (filteredModules.isEmpty()) {
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No modules found for \"$searchQuery\"",
                            style     = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns               = GridCells.Fixed(2),
                    contentPadding        = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement   = Arrangement.spacedBy(12.dp),
                    modifier              = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filteredModules) { index, module ->
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            kotlinx.coroutines.delay(index * 60L)
                            visible = true
                        }
                        AnimatedVisibility(
                            visible = visible,
                            enter   = fadeIn(tween(300)) +
                                    slideInVertically(tween(300)) { it / 4 }
                        ) {
                            ModuleCard(
                                module  = module,
                                onClick = { navController.navigate(module.route) }
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Language picker bottom sheet ───────────────────────────────────────
    if (showLanguagePicker) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.toggleLanguagePicker() },
            sheetState       = sheetState
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text     = "🌐 Select Language",
                    style    = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )

                Text(
                    text     = "AI will respond in your selected language across all modules",
                    style    = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                )

                LazyColumn {
                    items(viewModel.supportedLanguages) { language ->
                        LanguageRow(
                            language    = language,
                            isSelected  = language.code == viewModel.currentLanguage.value.code,
                            onClick     = { viewModel.onLanguageSelected(language) }
                        )
                    }
                }
            }
        }
    }
}

// ── Language row ──────────────────────────────────────────────────────────────

@Composable
private fun LanguageRow(
    language   : AppLanguage,
    isSelected : Boolean,
    onClick    : () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (isSelected) VitalBlue.copy(alpha = 0.1f) else Color.Transparent
    ) {
        Row(
            modifier          = Modifier
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(language.flag, fontSize = 24.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = language.displayName,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color      = if (isSelected) VitalBlue else MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text  = language.nativeName,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
            }
            if (isSelected) {
                Text("✓", color = VitalBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

// ── Module card ───────────────────────────────────────────────────────────────

@Composable
private fun ModuleCard(
    module  : ModuleItem,
    onClick : () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = module.cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(module.iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = module.icon,
                        contentDescription = null,
                        tint               = module.iconColor,
                        modifier           = Modifier.size(24.dp)
                    )
                }

                module.tag?.let { tag ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = module.iconColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text     = tag,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style    = MaterialTheme.typography.labelSmall.copy(
                                color      = module.iconColor,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 9.sp
                            )
                        )
                    }
                }
            }

            Text(
                text     = module.title,
                style    = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color      = module.iconColor
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text     = module.description,
                style    = MaterialTheme.typography.bodySmall.copy(
                    color = module.iconColor.copy(alpha = 0.7f)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
