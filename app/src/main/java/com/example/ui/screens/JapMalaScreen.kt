package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SeedData
import com.example.data.UserProgress
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepInk
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NeutralTileBg
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronDeep
import com.example.ui.theme.SaffronGlowInner
import com.example.ui.theme.SaffronGlowOuter
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.util.SpiritualAudioHelper
import java.util.Locale

@Composable
fun JapMalaScreen(
    progress: UserProgress,
    audioHelper: SpiritualAudioHelper,
    onBeadTapped: () -> Boolean,
    onSelectMantra: (String) -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibrate: () -> Unit,
    onResetCount: () -> Unit
) {
    val activeMantra = remember(progress.selectedMantraId) {
        SeedData.mantras.firstOrNull { it.id == progress.selectedMantraId } ?: SeedData.mantras.first()
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val beadScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bead_scale"
    )
    val progressSweep by animateFloatAsState(
        targetValue = (progress.japCount.toFloat() / 108f).coerceIn(0f, 1f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bead_arc"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Segmented Mantra Selector (matching Screenshot 4!)
        Surface(
            color = NeutralTileBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorderWarm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SeedData.mantras.forEach { mantra ->
                    val selected = mantra.id == activeMantra.id
                    Surface(
                        color = if (selected) PureWhite else Color.Transparent,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = if (selected) 3.dp else 0.dp,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectMantra(mantra.id) }
                            .testTag("mantra_tab_${mantra.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = mantra.title,
                                color = if (selected) GoldAccent else MutedStone,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Active Mantra Devanagari Pill with Sparkle & Speaker (matching Screenshots 1 & 4!)
        Surface(
            color = GoldPillBg,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, CardBorderWarm),
            modifier = Modifier.testTag("active_mantra_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = activeMantra.primaryDevanagari,
                    fontFamily = NotoSansDevanagariFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = GoldAccent
                )
                IconButton(
                    onClick = {
                        audioHelper.speak(
                            text = activeMantra.spokenText,
                            locale = Locale("hi", "IN"),
                            tag = "mantra_voice"
                        )
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("mantra_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to mantra",
                        tint = SaffronPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 3. Giant 3D Saffron-Orange Bead with Concentric Glow Rings (matching Screenshot 1!)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(296.dp)
                .scale(beadScale)
        ) {
            // Outer glow rings + progress ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f
                drawCircle(
                    color = SaffronGlowOuter,
                    radius = outerR,
                    center = center
                )
                drawCircle(
                    color = SaffronGlowInner.copy(alpha = 0.22f),
                    radius = outerR * 0.90f,
                    center = center
                )
                drawArc(
                    color = SaffronPrimary.copy(alpha = 0.85f),
                    startAngle = -90f,
                    sweepAngle = progressSweep,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                    topLeft = Offset(outerR * 0.08f, outerR * 0.08f),
                    size = androidx.compose.ui.geometry.Size(outerR * 1.84f, outerR * 1.84f)
                )
            }

            // 3D Tactile Bead Sphere
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .shadow(elevation = 16.dp, shape = CircleShape, ambientColor = SaffronPrimary, spotColor = SaffronDeep)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF69E56),
                                SaffronLight,
                                SaffronPrimary,
                                SaffronDark,
                                SaffronDeep
                            ),
                            center = Offset(220f, 180f),
                            radius = 520f
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = PureWhite.copy(alpha = 0.35f)),
                        onClick = {
                            val completedMala = onBeadTapped()
                            if (progress.soundEnabled) {
                                audioHelper.playBeadTick(completedMala)
                            }
                            if (progress.vibrateEnabled) {
                                audioHelper.vibrateBead(completedMala)
                            }
                        }
                    )
                    .testTag("jap_mala_bead"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = progress.japCount.toString(),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 78.sp,
                        color = PureWhite,
                        lineHeight = 82.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "OF 108",
                        color = PureWhite.copy(alpha = 0.86f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.2.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Malas Completed White Pill (matching Screenshot 1!)
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, CardBorderWarm),
            shadowElevation = 4.dp,
            modifier = Modifier.testTag("malas_completed_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Malas completed:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MutedStone
                )
                Text(
                    text = progress.malasCompleted.toString(),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = SaffronDeep
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 5. Sound, Vibrate, Reset Pill Buttons Row (matching Screenshot 1!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MalaTogglePillButton(
                label = "Sound",
                icon = if (progress.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                active = progress.soundEnabled,
                onClick = onToggleSound,
                tag = "jap_sound_toggle",
                modifier = Modifier.weight(1f)
            )
            MalaTogglePillButton(
                label = "Vibrate",
                icon = Icons.Filled.Vibration,
                active = progress.vibrateEnabled,
                onClick = onToggleVibrate,
                tag = "jap_vibrate_toggle",
                modifier = Modifier.weight(1f)
            )
            MalaTogglePillButton(
                label = "Reset",
                icon = Icons.Filled.Refresh,
                active = false,
                onClick = onResetCount,
                tag = "jap_reset_button",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 6. Helper Text
        Text(
            text = "Tap the bead to count each recitation. Complete 108 counts to finish one mala.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedStone,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = activeMantra.meaning,
            style = MaterialTheme.typography.bodySmall,
            color = GoldAccent,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun MalaTogglePillButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (active) SaffronPrimary else PureWhite,
        shape = RoundedCornerShape(18.dp),
        border = if (active) null else BorderStroke(1.dp, CardBorderWarm),
        shadowElevation = if (active) 5.dp else 1.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 13.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) PureWhite else DeepInk,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (active) PureWhite else DeepInk,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }
}
