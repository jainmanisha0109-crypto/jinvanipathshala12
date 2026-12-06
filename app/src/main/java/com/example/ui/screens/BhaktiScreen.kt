package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BhajanTrack
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredHeaderPill
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.CreamTileBg
import com.example.ui.theme.DeepInk
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NeutralTileBg
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.SpiritualAudioHelper
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun BhaktiScreen(
    bhajans: List<BhajanTrack>,
    audioHelper: SpiritualAudioHelper
) {
    val context = LocalContext.current
    var uploadedOnlyFilter by remember { mutableStateOf(false) }

    val displayedTracks = remember(bhajans, uploadedOnlyFilter) {
        if (uploadedOnlyFilter) bhajans.filter { it.audioUrl.isNotBlank() } else bhajans
    }

    var activeIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var progressFraction by remember { mutableFloatStateOf(0f) }
    var showLyrics by remember { mutableStateOf(true) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val safeIndex = if (displayedTracks.isEmpty()) 0 else activeIndex.coerceIn(0, displayedTracks.lastIndex)
    val currentTrack = displayedTracks.getOrNull(safeIndex)

    fun stopAllPlayback() {
        isPlaying = false
        audioHelper.stopSpeaking()
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun startTrack(track: BhajanTrack) {
        stopAllPlayback()
        progressFraction = 0f
        if (track.audioUrl.isNotBlank()) {
            try {
                val mp = MediaPlayer().apply {
                    if (track.audioUrl.startsWith("content://")) {
                        setDataSource(context, Uri.parse(track.audioUrl))
                    } else {
                        setDataSource(track.audioUrl)
                    }
                    setOnPreparedListener {
                        start()
                        isPlaying = true
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        progressFraction = 1f
                    }
                    setOnErrorListener { _, _, _ ->
                        // Fallback gracefully to devotional TTS recitation if remote stream is unavailable
                        isPlaying = true
                        audioHelper.speak(track.lyrics, Locale("hi", "IN"), tag = "bhajan_${track.id}")
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                isPlaying = true
                audioHelper.speak(track.lyrics, Locale("hi", "IN"), tag = "bhajan_${track.id}")
            }
        } else {
            isPlaying = true
            audioHelper.speak(track.lyrics, Locale("hi", "IN"), tag = "bhajan_${track.id}")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAllPlayback()
        }
    }

    // Live progress ticker while playing
    LaunchedEffect(isPlaying, currentTrack?.id) {
        while (isPlaying && currentTrack != null) {
            val mp = mediaPlayer
            if (mp != null) {
                try {
                    if (mp.isPlaying && mp.duration > 0) {
                        progressFraction = (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
                    }
                } catch (_: Exception) {
                }
            } else {
                val step = 1f / currentTrack.durationSeconds.coerceAtLeast(15L).toFloat()
                progressFraction = (progressFraction + step).coerceAtMost(1f)
                if (progressFraction >= 1f) {
                    isPlaying = false
                }
            }
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SacredHeaderPill(
                title = "Bhakti & Bhajan",
                subtitle = "Immerse in sacred Jain devotional recitations",
                icon = Icons.Filled.MusicNote
            )
        }

        // Filter row (All Recitations vs Uploaded Audio)
        item {
            Surface(
                color = NeutralTileBg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorderWarm),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BhaktiFilterTab(
                        label = "All Bhajans (${bhajans.size})",
                        selected = !uploadedOnlyFilter,
                        onClick = { uploadedOnlyFilter = false },
                        tag = "bhakti_filter_all",
                        modifier = Modifier.weight(1f)
                    )
                    BhaktiFilterTab(
                        label = "Audio Uploads (${bhajans.count { it.audioUrl.isNotBlank() }})",
                        selected = uploadedOnlyFilter,
                        onClick = {
                            stopAllPlayback()
                            uploadedOnlyFilter = true
                        },
                        tag = "bhakti_filter_audio",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (displayedTracks.isEmpty()) {
            // Exact Screenshot 2 Empty State Card
            item {
                SacredCard(modifier = Modifier.testTag("bhakti_empty_state")) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(SaffronSoftTile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = SaffronLight,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "No bhajans added yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 18.sp,
                            color = DeepInk
                        )
                        Text(
                            text = "Admin can upload audio tracks from the Admin Dashboard",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedStone,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (currentTrack != null) {
            // Custom Devotional Player Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(listOf(SaffronLight, SaffronPrimary, SaffronDark))
                        )
                        .padding(20.dp)
                        .testTag("bhakti_player_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(PureWhite.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentTrack.title,
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (currentTrack.titleHindi.isNotBlank()) {
                                    Text(
                                        text = currentTrack.titleHindi,
                                        fontFamily = NotoSansDevanagariFontFamily,
                                        fontSize = 14.sp,
                                        color = PureWhite.copy(alpha = 0.92f)
                                    )
                                }
                                Text(
                                    text = currentTrack.artist,
                                    fontSize = 12.sp,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // Seek Bar
                        Column {
                            Slider(
                                value = progressFraction,
                                onValueChange = { fraction ->
                                    progressFraction = fraction
                                    mediaPlayer?.let { mp ->
                                        try {
                                            if (mp.duration > 0) {
                                                mp.seekTo((fraction * mp.duration).toInt())
                                            }
                                        } catch (_: Exception) {
                                        }
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = PureWhite,
                                    activeTrackColor = PureWhite,
                                    inactiveTrackColor = PureWhite.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.testTag("bhakti_seek_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val elapsedSec = (progressFraction * currentTrack.durationSeconds).toLong()
                                Text(
                                    text = formatSeconds(elapsedSec),
                                    color = PureWhite.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = formatSeconds(currentTrack.durationSeconds),
                                    color = PureWhite.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Transport Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    activeIndex = if (safeIndex > 0) safeIndex - 1 else displayedTracks.lastIndex
                                    startTrack(displayedTracks[activeIndex])
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("bhakti_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipPrevious,
                                    contentDescription = "Previous bhajan",
                                    tint = PureWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Surface(
                                color = PureWhite,
                                shape = CircleShape,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isPlaying) {
                                            stopAllPlayback()
                                        } else {
                                            startTrack(currentTrack)
                                        }
                                    }
                                    .testTag("bhakti_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            IconButton(
                                onClick = {
                                    activeIndex = (safeIndex + 1) % displayedTracks.size
                                    startTrack(displayedTracks[activeIndex])
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("bhakti_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = "Next bhajan",
                                    tint = PureWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Sacred Verses / Lyrics Card
            item {
                SacredCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sacred Verses · पाठ",
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = DeepInk
                            )
                            Text(
                                text = if (showLyrics) "Hide" else "Show",
                                color = SaffronPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showLyrics = !showLyrics }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (showLyrics) {
                            Surface(
                                color = CreamTileBg,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentTrack.lyrics,
                                    fontFamily = NotoSansDevanagariFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 25.sp,
                                    color = DeepInk,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tracklist
            itemsIndexed(displayedTracks, key = { _, t -> t.id }) { idx, track ->
                val selected = idx == safeIndex
                Surface(
                    color = if (selected) SaffronSoftTile else PureWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (selected) SaffronPrimary else CardBorderWarm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            activeIndex = idx
                            startTrack(track)
                        }
                        .testTag("bhajan_track_${track.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) SaffronPrimary else NeutralTileBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected && isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = if (selected) PureWhite else GoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (track.titleHindi.isNotBlank()) "${track.titleHindi} · ${track.artist}" else track.artist,
                                fontFamily = NotoSansDevanagariFontFamily,
                                fontSize = 12.sp,
                                color = MutedStone,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = formatSeconds(track.durationSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SaffronPrimary else MutedStone
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BhaktiFilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) PureWhite else androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
        ) {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SaffronPrimary else MutedStone,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

private fun formatSeconds(totalSec: Long): String {
    val safe = totalSec.coerceAtLeast(0L)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.ENGLISH, "%d:%02d", mins, secs)
}
