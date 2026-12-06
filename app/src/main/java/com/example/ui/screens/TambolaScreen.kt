package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TambolaPrize
import com.example.data.TambolaTerm
import com.example.ui.components.SacredCard
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepInk
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.SpiritualAudioHelper
import com.example.viewmodel.TambolaGameState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TambolaScreen(
    state: TambolaGameState,
    audioHelper: SpiritualAudioHelper,
    onNextCall: ((TambolaTerm) -> Unit) -> Unit,
    onToggleAuto: ((TambolaTerm) -> Unit) -> Unit,
    onToggleVoice: () -> Unit,
    onTapCell: (TambolaTerm, (String) -> Unit) -> Unit,
    onNewGame: () -> Unit
) {
    val speakCall: (TambolaTerm) -> Unit = { term ->
        if (state.voiceEnabled) {
            audioHelper.speak(
                text = "${term.term}. ${term.meaning}",
                locale = Locale.US,
                tag = "tambola_call"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Title & Subtitle (matching Screenshot 3!)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ConfirmationNumber,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Jain Tambola",
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    color = DeepInk
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Daily rotating ticket — match Jain concepts to win!",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedStone,
                textAlign = TextAlign.Center
            )
        }

        // 2. Prize Chips Row (matching Screenshot 3!)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TambolaPrize.entries.forEach { prize ->
                val won = prize in state.wonPrizes
                val chipBg by animateColorAsState(
                    targetValue = if (won) AuspiciousGreenBg else PureWhite,
                    label = "prize_bg_${prize.name}"
                )
                val chipBorder by animateColorAsState(
                    targetValue = if (won) AuspiciousGreen else CardBorderWarm,
                    label = "prize_border_${prize.name}"
                )
                Surface(
                    color = chipBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, chipBorder),
                    modifier = Modifier.testTag("tambola_prize_${prize.name}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        if (won) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Won ${prize.label}",
                                tint = AuspiciousGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = prize.label,
                            color = if (won) AuspiciousGreen else MutedStone,
                            fontWeight = if (won) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 3. Big Orange Call Card (matching Screenshot 3!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 148.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(listOf(SaffronLight, SaffronPrimary, SaffronDark))
                )
                .padding(horizontal = 20.dp, vertical = 22.dp)
                .testTag("tambola_call_card"),
            contentAlignment = Alignment.Center
        ) {
            val activeCall = state.currentCall
            if (activeCall == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = PureWhite.copy(alpha = 0.72f),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "Press \"Next Call\" to begin",
                        color = PureWhite.copy(alpha = 0.94f),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CALL ${state.calledTerms.size} OF ${state.callPool.size}",
                            color = PureWhite.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Text(
                        text = activeCall.term,
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                    if (activeCall.termHindi.isNotBlank()) {
                        Text(
                            text = activeCall.termHindi,
                            fontFamily = NotoSansDevanagariFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }
                    Text(
                        text = activeCall.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 4. Controls Row: Next Call | Auto | Sound Toggle (matching Screenshot 3!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SaffronPrimary,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onNextCall(speakCall) }
                    .testTag("tambola_next_call_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Next Call",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Surface(
                color = if (state.autoCalling) SaffronDark else GoldPillBg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorderWarm),
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleAuto(speakCall) }
                    .testTag("tambola_auto_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = if (state.autoCalling) "Stop" else "Auto",
                        color = if (state.autoCalling) PureWhite else GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorderWarm),
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggleVoice)
                    .testTag("tambola_sound_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (state.voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (state.voiceEnabled) "Mute calls" else "Unmute calls",
                        tint = if (state.voiceEnabled) SaffronPrimary else MutedStone,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Winning pattern announcement banner
        if (state.latestWinAnnouncement != null) {
            Surface(
                color = AuspiciousGreenBg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AuspiciousGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = AuspiciousGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = state.latestWinAnnouncement,
                        color = AuspiciousGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Your Daily Ticket 3x5 Grid Card (matching Screenshot 3!)
        SacredCard(modifier = Modifier.testTag("tambola_ticket_card")) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Your Daily Ticket",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 17.sp,
                            color = DeepInk
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${state.markedTermIds.size}/15",
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        if (state.calledTerms.isNotEmpty()) {
                            IconButton(
                                onClick = onNewGame,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("tambola_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Restart Tambola game",
                                    tint = MutedStone,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 3 rows x 5 columns grid
                val rows = state.ticketTerms.chunked(5)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEachIndexed { rowIdx, rowTerms ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowTerms.forEachIndexed { colIdx, term ->
                                val isMarked = term.id in state.markedTermIds
                                val isCalled = term.id in state.calledTermIds

                                val cellBg by animateColorAsState(
                                    targetValue = when {
                                        isMarked -> SaffronPrimary
                                        isCalled -> GoldPillBg
                                        else -> SaffronSoftTile.copy(alpha = 0.65f)
                                    },
                                    label = "cell_bg_${rowIdx}_$colIdx"
                                )
                                val cellBorder by animateColorAsState(
                                    targetValue = when {
                                        isMarked -> SaffronDark
                                        isCalled -> SaffronPrimary.copy(alpha = 0.65f)
                                        else -> CardBorderWarm
                                    },
                                    label = "cell_border_${rowIdx}_$colIdx"
                                )

                                Surface(
                                    color = cellBg,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, cellBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onTapCell(term) { winSpeech ->
                                                if (state.voiceEnabled) {
                                                    audioHelper.speak(winSpeech, Locale.US, tag = "tambola_win")
                                                }
                                            }
                                        }
                                        .testTag("tambola_cell_${term.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = term.term,
                                            color = if (isMarked) PureWhite else DeepInk,
                                            fontWeight = if (isMarked) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}
