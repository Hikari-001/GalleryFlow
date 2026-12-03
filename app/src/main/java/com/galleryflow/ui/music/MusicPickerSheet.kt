package com.galleryflow.ui.music

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.data.model.MusicTrack
import com.galleryflow.ui.theme.*

/**
 * Music picker — shows local audio tracks and playback controls.
 * Volumes are kept low (10-25%) for ambient background listening.
 */
@Composable
fun MusicPickerSheet(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(modifier = modifier.padding(8.dp)) {
        // ── Now Playing ──
        if (uiState.currentTrack != null) {
            Surface(
                color = WarmGold.copy(alpha = 0.1f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Now Playing", color = WarmGold, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text(
                            uiState.currentTrack!!.title,
                            color = TextPrimary, fontSize = 14.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            uiState.currentTrack!!.artist,
                            color = TextTertiary, fontSize = 12.sp
                        )
                    }
                    Row {
                        IconButton(onClick = viewModel::togglePlayPause, modifier = Modifier.size(36.dp)) {
                            Icon(
                                if (uiState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = WarmGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = viewModel::stop, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Stop, "Stop", tint = TextTertiary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Volume slider (0-25% only)
            Text("Volume", color = TextTertiary, fontSize = 10.sp, letterSpacing = 2.sp)
            Slider(
                value = uiState.volume,
                onValueChange = viewModel::setVolume,
                valueRange = 0f..0.25f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = WarmGold,
                    activeTrackColor = WarmGold,
                    inactiveTrackColor = TextTertiary.copy(alpha = 0.2f)
                )
            )
            Text(
                "${(uiState.volume * 100).toInt()}%",
                color = TextTertiary, fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── Track list ──
        Text("Local Music", color = TextTertiary, fontSize = 10.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally).size(20.dp),
                color = WarmGold, strokeWidth = 2.dp
            )
        } else if (uiState.tracks.isEmpty()) {
            Text(
                "No music files found on this device",
                color = TextTertiary, fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(uiState.tracks) { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.playTrack(track) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.MusicNote, null,
                            tint = if (uiState.currentTrack?.uri == track.uri) WarmGold else TextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                track.title, color = TextPrimary, fontSize = 13.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                track.artist, color = TextTertiary, fontSize = 11.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            formatDuration(track.durationMs),
                            color = TextTertiary, fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val seconds = ms / 1000
    val min = seconds / 60
    val sec = seconds % 60
    return "%d:%02d".format(min, sec)
}
