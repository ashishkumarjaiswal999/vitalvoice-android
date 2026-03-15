package com.vitalvoice.app.ui.screens.medicine

import android.Manifest
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.vitalvoice.app.data.Medicine
import com.vitalvoice.app.data.getScheduleDisplay
import com.vitalvoice.app.data.medicineCardColors
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.ui.components.VoiceButton
import com.vitalvoice.app.ui.theme.MedicineTeal
import com.vitalvoice.app.ui.theme.MedicineTealLight
import com.vitalvoice.app.viewmodel.MedicineFormState
import com.vitalvoice.app.viewmodel.MedicineReminderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MedicineReminderScreen(
    navController : NavController,
    viewModel     : MedicineReminderViewModel = viewModel()
) {
    val medicines        by viewModel.medicines.collectAsStateWithLifecycle()
    val showAddDialog    by viewModel.showAddDialog.collectAsStateWithLifecycle()
    val aiInfoState      by viewModel.aiInfoState.collectAsStateWithLifecycle()
    val selectedMedicine by viewModel.selectedMedicine.collectAsStateWithLifecycle()
    val snackbarMessage  by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val playbackState    by viewModel.playbackState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()

    // ── Notification permission (Android 13+) ─────────────────────────────
    val notifPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
    } else null

    // ── Show snackbar on messages ──────────────────────────────────────────
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            scope.launch { snackbarHostState.showSnackbar(it) }
            viewModel.clearSnackbar()
        }
    }

    // ── AI info bottom sheet ───────────────────────────────────────────────
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAiSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Medicine Reminder",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color      = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            "${medicines.count { it.isActive }} active reminders",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MedicineTeal
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (notifPermission?.status?.isGranted == false) {
                        notifPermission.launchPermissionRequest()
                    }
                    viewModel.showAddMedicineDialog()
                },
                containerColor = MedicineTeal,
                contentColor   = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add medicine")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        if (medicines.isEmpty()) {
            EmptyMedicineState(
                modifier   = Modifier.padding(paddingValues),
                onAddClick = { viewModel.showAddMedicineDialog() }
            )
        } else {
            LazyColumn(
                modifier            = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(medicines, key = { it.id }) { medicine ->
                    AnimatedVisibility(
                        visible = true,
                        enter   = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
                    ) {
                        MedicineCard(
                            medicine       = medicine,
                            onToggleActive = { viewModel.toggleMedicineActive(medicine) },
                            onDelete       = { viewModel.deleteMedicine(medicine) },
                            onInfoClick    = {
                                viewModel.fetchAiInfo(medicine)
                                showAiSheet = true
                            }
                        )
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // ── Add Medicine Dialog ────────────────────────────────────────────────
    if (showAddDialog) {
        AddMedicineDialog(
            formState = viewModel.formState.collectAsStateWithLifecycle().value,
            viewModel = viewModel,
            onDismiss = { viewModel.hideAddMedicineDialog() },
            onConfirm = { viewModel.addMedicine() }
        )
    }

    // ── AI Info Bottom Sheet ───────────────────────────────────────────────
    if (showAiSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showAiSheet = false
                viewModel.stopVoice()
            },
            sheetState = bottomSheetState
        ) {
            AiInfoSheet(
                medicine      = selectedMedicine,
                aiInfoState   = aiInfoState,
                playbackState = playbackState,
                onSpeak       = {
                    val text = (aiInfoState as? GeminiUiState.Success)?.response ?: return@AiInfoSheet
                    viewModel.speakMedicineInfo(text)
                },
                onPause  = { viewModel.pauseVoice() },
                onResume = { viewModel.resumeVoice() },
                onStop   = { viewModel.stopVoice() }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Medicine Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MedicineCard(
    medicine       : Medicine,
    onToggleActive : () -> Unit,
    onDelete       : () -> Unit,
    onInfoClick    : () -> Unit
) {
    val cardBgColor = Color(medicineCardColors[medicine.colorIndex % medicineCardColors.size])

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MedicineTeal.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.Medication,
                    contentDescription = null,
                    tint               = MedicineTeal,
                    modifier           = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text     = medicine.name,
                    style    = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color      = MedicineTeal
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (medicine.dosage.isNotBlank()) {
                    Text(
                        text  = medicine.dosage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MedicineTeal.copy(alpha = 0.7f)
                        )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier           = Modifier.size(12.dp),
                        tint               = MedicineTeal.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text  = medicine.getScheduleDisplay(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MedicineTeal.copy(alpha = 0.7f)
                        )
                    )
                }
                if (medicine.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text     = medicine.notes,
                        style    = MaterialTheme.typography.labelSmall.copy(
                            color = MedicineTeal.copy(alpha = 0.55f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked         = medicine.isActive,
                    onCheckedChange = { onToggleActive() },
                    colors          = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MedicineTeal
                    ),
                    modifier = Modifier.size(width = 44.dp, height = 24.dp)
                )
                Row {
                    IconButton(
                        onClick  = onInfoClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "AI Info",
                            tint               = MedicineTeal.copy(alpha = 0.7f),
                            modifier           = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick  = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint               = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier           = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Add Medicine Dialog
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMedicineDialog(
    formState : MedicineFormState,
    viewModel : MedicineReminderViewModel,
    onDismiss : () -> Unit,
    onConfirm : () -> Unit
) {
    val timePickerState = rememberTimePickerState(is24Hour = false)
    var showTimePicker  by remember { mutableStateOf(false) }
    var freqExpanded    by remember { mutableStateOf(false) }

    val frequencies = listOf(
        "Once daily", "Twice daily", "3 times a day",
        "Every 4 hours", "Every 6 hours", "As needed"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Add Medicine Reminder",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color      = MedicineTeal
                )
            )
        },
        text = {
            Column(
                modifier            = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value         = formState.name,
                    onValueChange = { viewModel.updateForm { copy(name = it) } },
                    label         = { Text("Medicine name *") },
                    placeholder   = { Text("e.g. Paracetamol 500mg") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )

                OutlinedTextField(
                    value         = formState.dosage,
                    onValueChange = { viewModel.updateForm { copy(dosage = it) } },
                    label         = { Text("Dosage") },
                    placeholder   = { Text("e.g. 1 tablet, 5ml") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )

                ExposedDropdownMenuBox(
                    expanded         = freqExpanded,
                    onExpandedChange = { freqExpanded = !freqExpanded }
                ) {
                    OutlinedTextField(
                        value         = formState.frequency,
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Frequency") },
                        trailingIcon  = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = freqExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded         = freqExpanded,
                        onDismissRequest = { freqExpanded = false }
                    ) {
                        frequencies.forEach { freq ->
                            DropdownMenuItem(
                                text    = { Text(freq) },
                                onClick = {
                                    viewModel.updateForm { copy(frequency = freq) }
                                    freqExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    "Reminder Times *",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color      = MedicineTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                if (formState.selectedTimes.isNotEmpty()) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        formState.selectedTimes.forEach { time ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MedicineTealLight)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text  = time,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MedicineTeal
                                        )
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick  = {
                                            viewModel.updateForm {
                                                copy(selectedTimes = selectedTimes - time)
                                            }
                                        },
                                        modifier = Modifier.size(16.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove time",
                                            tint               = MedicineTeal,
                                            modifier           = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = { showTimePicker = true },
                    colors  = ButtonDefaults.textButtonColors(contentColor = MedicineTeal)
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier           = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("+ Add reminder time")
                }

                OutlinedTextField(
                    value         = formState.notes,
                    onValueChange = { viewModel.updateForm { copy(notes = it) } },
                    label         = { Text("Notes (optional)") },
                    placeholder   = { Text("e.g. Take after meals") },
                    modifier      = Modifier.fillMaxWidth(),
                    maxLines      = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors  = ButtonDefaults.buttonColors(containerColor = MedicineTeal)
            ) {
                Text("Add Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title  = { Text("Select Reminder Time") },
            text   = { TimePicker(state = timePickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        val h    = timePickerState.hour
                        val m    = timePickerState.minute
                        val time = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
                        if (!formState.selectedTimes.contains(time)) {
                            viewModel.updateForm { copy(selectedTimes = selectedTimes + time) }
                        }
                        showTimePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicineTeal)
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// AI Info Bottom Sheet
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AiInfoSheet(
    medicine      : Medicine?,
    aiInfoState   : GeminiUiState,
    playbackState : com.vitalvoice.app.api.PlaybackState,
    onSpeak       : () -> Unit,
    onPause       : () -> Unit,
    onResume      : () -> Unit,
    onStop        : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        medicine?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Medication,
                    contentDescription = null,
                    tint               = MedicineTeal,
                    modifier           = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text  = it.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color      = MedicineTeal
                        )
                    )
                    if (it.dosage.isNotBlank()) {
                        Text(
                            text  = it.dosage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MedicineTeal.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        when (aiInfoState) {
            is GeminiUiState.Loading -> {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(32.dp)
                ) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(24.dp),
                        color       = MedicineTeal,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Fetching medicine information...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            is GeminiUiState.Success -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MedicineTealLight
                ) {
                    Text(
                        text     = aiInfoState.response,
                        modifier = Modifier.padding(16.dp),
                        style    = MaterialTheme.typography.bodyMedium.copy(
                            color      = MedicineTeal,
                            lineHeight = androidx.compose.ui.unit.TextUnit(
                                22f, androidx.compose.ui.unit.TextUnitType.Sp
                            )
                        )
                    )
                }
                Spacer(Modifier.height(16.dp))
                VoiceButton(
                    playbackState = playbackState,
                    onSpeak       = onSpeak,
                    onPause       = onPause,
                    onResume      = onResume,
                    onStop        = onStop,
                    accentColor   = MedicineTeal
                )
            }
            is GeminiUiState.Error -> {
                Text(
                    text  = aiInfoState.message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.error
                    )
                )
            }
            else -> {}
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty State
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyMedicineState(
    modifier   : Modifier = Modifier,
    onAddClick : () -> Unit
) {
    Column(
        modifier            = modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MedicineTealLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Medication,
                contentDescription = null,
                modifier           = Modifier.size(52.dp),
                tint               = MedicineTeal
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text  = "No medicines yet",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color      = MedicineTeal
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text  = "Add your medicines and never miss a dose again.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onAddClick,
            colors  = ButtonDefaults.buttonColors(containerColor = MedicineTeal),
            shape   = RoundedCornerShape(12.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier           = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Add First Medicine")
        }
    }
}