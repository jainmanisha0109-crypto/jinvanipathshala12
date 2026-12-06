package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SpiritualReel
import com.example.ui.components.SacredCard
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepInk
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.SpiritualAudioHelper
import com.example.util.shareSpiritualText
import java.util.Locale

private val reelPalettes = listOf(
    listOf(Color(0xFFC8500A), Color(0xFF8C2D05), Color(0xFF421503)),
    listOf(Color(0xFFB56C10), Color(0xFF7D4508), Color(0xFF3A1E04)),
    listOf(Color(0xFF9C3E18), Color(0xFF692210), Color(0xFF2D0E08)),
    listOf(Color(0xFF7A5612), Color(0xFF4C350A), Color(0xFF241905)),
    listOf(Color(0xFFA84C1C), Color(0xFF6E2E14), Color(0xFF301309))
)

@Composable
fun ReelsScreen(
    reels: List<SpiritualReel>,
    likedReelIds: Set<String>,
    audioHelper: SpiritualAudioHelper,
    onToggleLike: (String) -> Unit
) {
    val context = LocalContext.current
    val isSpeaking by audioHelper.isSpeaking.collectAsStateWithLifecycle()
    val speakingTag by audioHelper.activeSpeakingTag.collectAsStateWithLifecycle()

    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            SacredCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SaffronSoftTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "No spiritual reels yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Text(
                        text = "Admin can publish short spiritual reels from the Admin Dashboard.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedStone,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("reels_vertical_pager")
    ) { pageIndex ->
        val reel = reels[pageIndex]
        val liked = reel.id in likedReelIds
        val totalLikes = reel.baseLikes + if (liked) 1L else 0L
        val palette = reelPalettes[(reel.themeIndex.toInt().coerceAtLeast(0)) % reelPalettes.size]
        val isSpeakingThis = isSpeaking && speakingTag == "reel_${reel.id}"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(palette))
        ) {
            // Optional real VideoView if admin provided a video URL
            if (reel.videoUrl.isNotBlank() && pagerState.currentPage == pageIndex) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse(reel.videoUrl))
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                start()
                            }
                            setOnErrorListener { _, _, _ -> true }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x44000000), Color(0x88000000), Color(0xCC1E0C04))
                            )
                        )
                )
            } else {
                // Serene Sacred Mandala Halo Canvas Artwork
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.34f)
                    val baseRadius = size.minDimension * 0.38f
                    for (i in 1..4) {
                        drawCircle(
                            color = PureWhite.copy(alpha = 0.08f / i * 2f),
                            radius = baseRadius * (0.45f + i * 0.25f),
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x45FFD180), Color.Transparent),
                            center = center,
                            radius = baseRadius * 1.1f
                        ),
                        radius = baseRadius * 1.1f,
                        center = center
                    )
                }
            }

            // Top category & counter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PureWhite.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.26f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFFD88A),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = reel.category.uppercase(),
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Surface(
                    color = Color(0x55000000),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${pageIndex + 1} / ${reels.size}",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Center Featured Devanagari Verse
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 78.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = reel.quoteHindi,
                    fontFamily = NotoSansDevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    lineHeight = 38.sp,
                    color = Color(0xFFFFF3D6)
                )
                Text(
                    text = reel.title,
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = PureWhite
                )
            }

            // Right Action Column (Like, Listen, Share)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                ReelActionButton(
                    icon = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = totalLikes.toString(),
                    iconTint = if (liked) Color(0xFFFF6B6B) else PureWhite,
                    onClick = { onToggleLike(reel.id) },
                    tag = "reel_like_${reel.id}"
                )
                ReelActionButton(
                    icon = if (isSpeakingThis) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    label = if (isSpeakingThis) "Stop" else "Listen",
                    iconTint = if (isSpeakingThis) Color(0xFFFFD88A) else PureWhite,
                    onClick = {
                        if (isSpeakingThis) {
                            audioHelper.stopSpeaking()
                        } else {
                            audioHelper.speak(
                                "${reel.quoteHindi}. ${reel.caption}",
                                Locale("hi", "IN"),
                                tag = "reel_${reel.id}"
                            )
                        }
                    },
                    tag = "reel_listen_${reel.id}"
                )
                ReelActionButton(
                    icon = Icons.Filled.Share,
                    label = "Share",
                    iconTint = PureWhite,
                    onClick = {
                        shareSpiritualText(
                            context,
                            reel.title,
                            "${reel.quoteHindi}\n\n${reel.title}\n${reel.caption}\n— ${reel.author}\n\nShared from Jin Vani Pathshala"
                        )
                    },
                    tag = "reel_share_${reel.id}"
                )
            }

            // Bottom Caption + Swipe Cue
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 82.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.92f),
                    lineHeight = 21.sp
                )
                Text(
                    text = "— ${reel.author}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFFD88A)
                )
                if (pageIndex < reels.lastIndex) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowUp,
                            contentDescription = null,
                            tint = PureWhite.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Swipe up for next reflection",
                            color = PureWhite.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelActionButton(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            color = Color(0x45000000),
            shape = CircleShape,
            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .testTag(tag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
        Text(
            text = label,
            color = PureWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
