package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MainTab
import com.example.data.PanchangInfo
import com.example.data.SeedData
import com.example.data.Suvichar
import com.example.ui.components.SacredCard
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.CreamTileBg
import com.example.ui.theme.DeepInk
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.LiveDotMint
import com.example.ui.theme.ModerateGold
import com.example.ui.theme.ModerateGoldBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NeutralTileBg
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronIconTintBg
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.SpiritualAudioHelper
import com.example.util.shareSpiritualText
import kotlinx.coroutines.delay
import java.util.Locale

private data class QuickAccessItem(
    val tab: MainTab,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bgColor: Color,
    val iconTint: Color
)

@Composable
fun HomeScreen(
    suvichars: List<Suvichar>,
    audioHelper: SpiritualAudioHelper,
    onNavigateTab: (MainTab) -> Unit
) {
    val context = LocalContext.current
    val isSpeaking by audioHelper.isSpeaking.collectAsStateWithLifecycle()
    val speakingTag by audioHelper.activeSpeakingTag.collectAsStateWithLifecycle()

    // Live ticking clock for Today's Panchang
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val panchang = remember(nowMillis / 1000L) {
        SeedData.computeTodayPanchang(nowMillis)
    }

    // Rotate daily quote deterministically from suvichar list
    val dailySuvichar = remember(suvichars) {
        val list = suvichars.ifEmpty { SeedData.defaultSuvichars }
        val idx = (SeedData.daySeed() % list.size).toInt().coerceIn(0, list.lastIndex)
        list[idx]
    }

    val quickAccessItems = remember {
        listOf(
            QuickAccessItem(
                tab = MainTab.JAP_MALA,
                title = "Jap Mala",
                subtitle = "Count your mantras",
                icon = Icons.Filled.Repeat,
                bgColor = SaffronIconTintBg,
                iconTint = SaffronPrimary
            ),
            QuickAccessItem(
                tab = MainTab.PATHSHALA,
                title = "Pathshala",
                subtitle = "Explore Jain gyan",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                bgColor = GoldPillBg,
                iconTint = GoldAccent
            ),
            QuickAccessItem(
                tab = MainTab.BHAKTI,
                title = "Bhakti",
                subtitle = "Listen with devotion",
                icon = Icons.Filled.MusicNote,
                bgColor = AuspiciousGreenBg,
                iconTint = AuspiciousGreen
            ),
            QuickAccessItem(
                tab = MainTab.REELS,
                title = "Reels",
                subtitle = "Watch spiritual reels",
                icon = Icons.Filled.Videocam,
                bgColor = SaffronIconTintBg,
                iconTint = SaffronPrimary
            ),
            QuickAccessItem(
                tab = MainTab.QUIZ,
                title = "Daily Quiz",
                subtitle = "5 fresh questions every day",
                icon = Icons.Filled.HelpOutline,
                bgColor = GoldPillBg,
                iconTint = GoldAccent
            ),
            QuickAccessItem(
                tab = MainTab.TAMBOLA,
                title = "Jain Tambola",
                subtitle = "Play daily Jain housie",
                icon = Icons.Filled.ConfirmationNumber,
                bgColor = AuspiciousGreenBg,
                iconTint = AuspiciousGreen
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Daily Suvichar Hero Card
        item {
            DailySuvicharHeroCard(
                suvichar = dailySuvichar,
                isSpeakingQuote = isSpeaking && speakingTag == "daily_suvichar",
                onShare = {
                    val shareBody = "${dailySuvichar.quoteHindi}\n“${dailySuvichar.quoteEnglish}”\n— ${dailySuvichar.author}\n\nShared via Jin Vani Pathshala"
                    shareSpiritualText(context, "Daily Suvichar", shareBody)
                },
                onListenToggle = {
                    if (isSpeaking && speakingTag == "daily_suvichar") {
                        audioHelper.stopSpeaking()
                    } else {
                        val spoken = "${dailySuvichar.quoteHindi}. ${dailySuvichar.quoteEnglish}. ${dailySuvichar.author}"
                        audioHelper.speak(spoken, Locale("hi", "IN"), tag = "daily_suvichar")
                    }
                }
            )
        }

        // 2. Today's Panchang Card
        item {
            PanchangCard(panchang = panchang)
        }

        // 3. Quick Access Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Quick Access",
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = DeepInk
                    )
                    Text(
                        text = "Explore your practice",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedStone
                    )
                }

                quickAccessItems.forEach { item ->
                    QuickAccessCard(
                        item = item,
                        onClick = { onNavigateTab(item.tab) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun DailySuvicharHeroCard(
    suvichar: Suvichar,
    isSpeakingQuote: Boolean,
    onShare: () -> Unit,
    onListenToggle: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "live_dot_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(SaffronLight, SaffronPrimary, SaffronDark)
                )
            )
            .padding(22.dp)
            .testTag("daily_suvichar_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DAILY SUVICHAR",
                        color = PureWhite.copy(alpha = 0.92f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.3.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(LiveDotMint)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroActionPill(
                        icon = Icons.Filled.Share,
                        label = "Share",
                        onClick = onShare,
                        tag = "suvichar_share_button"
                    )
                    HeroActionPill(
                        icon = if (isSpeakingQuote) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        label = if (isSpeakingQuote) "Stop" else "Listen",
                        onClick = onListenToggle,
                        tag = "suvichar_listen_button"
                    )
                }
            }

            Text(
                text = suvichar.quoteHindi,
                fontFamily = NotoSansDevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 34.sp,
                color = PureWhite
            )

            Text(
                text = "“${suvichar.quoteEnglish}”",
                fontFamily = CormorantGaramondFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = PureWhite.copy(alpha = 0.95f)
            )

            Text(
                text = "— ${suvichar.author}",
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun HeroActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        color = PureWhite.copy(alpha = 0.2f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f)),
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PureWhite,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                color = PureWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PanchangCard(panchang: PanchangInfo) {
    SacredCard(modifier = Modifier.testTag("panchang_card")) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SaffronSoftTile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Today's Panchang",
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = DeepInk
                    )
                    Text(
                        text = panchang.formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedStone
                    )
                }
            }

            // Live Clock Row
            Surface(
                color = NeutralTileBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CardBorderWarm)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Live Clock",
                        tint = SaffronPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = panchang.liveClock,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DeepInk
                    )
                }
            }

            // 2x2 Panchang Info Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangTile(
                    label = "SUNRISE",
                    value = panchang.sunrise,
                    subtitle = null,
                    bgColor = SaffronSoftTile,
                    icon = Icons.Filled.WbSunny,
                    iconTint = SaffronPrimary,
                    isDevanagariValue = false,
                    modifier = Modifier.weight(1f)
                )
                PanchangTile(
                    label = "SUNSET",
                    value = panchang.sunset,
                    subtitle = null,
                    bgColor = NeutralTileBg,
                    icon = Icons.Filled.NightsStay,
                    iconTint = MutedStone,
                    isDevanagariValue = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangTile(
                    label = "TITHI",
                    value = panchang.tithiHindi,
                    subtitle = panchang.tithiEnglish,
                    bgColor = CreamTileBg,
                    icon = null,
                    iconTint = GoldAccent,
                    isDevanagariValue = true,
                    modifier = Modifier.weight(1f)
                )
                ChoghadiyaTile(
                    panchang = panchang,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PanchangTile(
    label: String,
    value: String,
    subtitle: String?,
    bgColor: Color,
    icon: ImageVector?,
    iconTint: Color,
    isDevanagariValue: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorderWarm.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                    color = MutedStone
                )
            }
            Text(
                text = value,
                fontFamily = if (isDevanagariValue) NotoSansDevanagariFontFamily else null,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DeepInk
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = GoldAccent,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ChoghadiyaTile(
    panchang: PanchangInfo,
    modifier: Modifier = Modifier
) {
    val badgeBg = if (panchang.auspicious) AuspiciousGreenBg else ModerateGoldBg
    val badgeText = if (panchang.auspicious) AuspiciousGreen else ModerateGold

    Surface(
        color = SaffronSoftTile,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorderWarm.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "CHOGHADIYA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                    color = MutedStone
                )
            }
            Text(
                text = panchang.choghadiyaHindi,
                fontFamily = NotoSansDevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DeepInk
            )
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = panchang.choghadiyaEnglish,
                    color = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    item: QuickAccessItem,
    onClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CardBorderWarm),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("quick_access_${item.tab.route}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(item.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.iconTint,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInk
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedStone
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${item.title}",
                tint = MutedStone,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
