package com.vitalvoice.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vitalvoice.app.api.PlaybackState

/**
 * VoiceButton — reusable speak/pause/stop button used on all module screens.
 *
 * Automatically adapts its appearance based on [playbackState]:
 * - Idle    → "Speak" button with volume icon
 * - Loading → loading spinner
 * - Playing → "Pause" + "Stop" buttons
 * - Paused  → "Resume" + "Stop" buttons
 * - Error   → "Retry" button
 *
 * @param playbackState  Current ElevenLabs playback state
 * @param onSpeak        Called when user taps Speak/Retry
 * @param onPause        Called when user taps Pause
 * @param onResume       Called when user taps Resume
 * @param onStop         Called when user taps Stop
 * @param enabled        Whether the speak button is enabled
 * @param accentColor    Button color (matches each module's theme color)
 */
@Composable
fun VoiceButton(
    playbackState : PlaybackState,
    onSpeak       : () -> Unit,
    onPause       : () -> Unit,
    onResume      : () -> Unit,
    onStop        : () -> Unit,
    enabled       : Boolean = true,
    accentColor   : Color   = MaterialTheme.colorScheme.primary
) {
    when (playbackState) {

        // ── Idle: show Speak button ────────────────────────────────────
        is PlaybackState.Idle -> {
            Button(
                onClick  = onSpeak,
                enabled  = enabled,
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                )
            ) {
                Icon(
                    imageVector        = Icons.Default.VolumeUp,
                    contentDescription = "Speak",
                    modifier           = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Speak Response")
            }
        }

        // ── Loading: show pulsing spinner ──────────────────────────────
        is PlaybackState.Loading -> {
            Button(
                onClick  = {},
                enabled  = false,
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    disabledContainerColor = accentColor.copy(alpha = 0.6f)
                )
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val scale by infiniteTransition.animateFloat(
                    initialValue = 0.85f,
                    targetValue  = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )
                CircularProgressIndicator(
                    modifier  = Modifier
                        .size(18.dp)
                        .scale(scale),
                    color     = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text("Generating voice...", color = Color.White)
            }
        }

        // ── Playing: show Pause + Stop ─────────────────────────────────
        is PlaybackState.Playing -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPause,
                    shape   = RoundedCornerShape(12.dp),
                    colors  = ButtonDefaults.buttonColors(
                        containerColor = accentColor
                    )
                ) {
                    Icon(
                        imageVector        = Icons.Default.Pause,
                        contentDescription = "Pause",
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Pause")
                }
                OutlinedButton(
                    onClick = onStop,
                    shape   = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Stop,
                        contentDescription = "Stop",
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Stop")
                }
            }
        }

        // ── Paused: show Resume + Stop ─────────────────────────────────
        is PlaybackState.Paused -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onResume,
                    shape   = RoundedCornerShape(12.dp),
                    colors  = ButtonDefaults.buttonColors(
                        containerColor = accentColor
                    )
                ) {
                    Icon(
                        imageVector        = Icons.Default.PlayArrow,
                        contentDescription = "Resume",
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Resume")
                }
                OutlinedButton(
                    onClick = onStop,
                    shape   = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Stop,
                        contentDescription = "Stop",
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Stop")
                }
            }
        }

        // ── Error: show Retry button ───────────────────────────────────
        is PlaybackState.Error -> {
            Button(
                onClick = onSpeak,
                shape   = RoundedCornerShape(12.dp),
                colors  = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    imageVector        = Icons.Default.VolumeUp,
                    contentDescription = "Retry",
                    modifier           = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Retry Voice")
            }
        }
    }
}
