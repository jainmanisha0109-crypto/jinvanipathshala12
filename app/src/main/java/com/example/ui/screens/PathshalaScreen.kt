package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PathshalaLesson
import com.example.data.SeedData
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredHeaderPill
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.CreamTileBg
import com.example.ui.theme.DeepInk
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.SpiritualAudioHelper
import com.example.util.shareSpiritualText
import java.util.Locale

@Composable
fun PathshalaScreen(
    lessons: List<PathshalaLesson>,
    completedLessonIds: List<String>,
    selectedLesson: PathshalaLesson?,
    audioHelper: SpiritualAudioHelper,
    onOpenLesson: (PathshalaLesson) -> Unit,
    onCloseLesson: () -> Unit,
    onToggleLessonCompleted: (String) -> Unit
) {
    if (selectedLesson != null) {
        LessonDetailScreen(
            lesson = selectedLesson,
            completed = selectedLesson.id in completedLessonIds,
            audioHelper = audioHelper,
            onBack = onCloseLesson,
            onToggleCompleted = { onToggleLessonCompleted(selectedLesson.id) }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredLessons = remember(lessons, searchQuery, selectedCategory) {
        lessons.filter { lesson ->
            val matchesCat = selectedCategory == "All" || lesson.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                lesson.title.lowercase().contains(q) ||
                lesson.titleHindi.lowercase().contains(q) ||
                lesson.summary.lowercase().contains(q) ||
                lesson.category.lowercase().contains(q)
            matchesCat && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SacredHeaderPill(
                title = "Pathshala · पाठशाला",
                subtitle = "Explore Jain philosophy, vows, scriptures & sacred stories",
                icon = Icons.AutoMirrored.Filled.MenuBook
            )
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search Tattva, Tirthankaras, Vrat, stories...",
                        color = MutedStone
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search lessons",
                        tint = SaffronPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear search",
                                tint = MutedStone
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = CardBorderWarm,
                    focusedTextColor = DeepInk,
                    unfocusedTextColor = DeepInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pathshala_search_input")
            )
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeedData.pathshalaCategories.forEach { category ->
                    val selected = category == selectedCategory
                    Surface(
                        color = if (selected) SaffronPrimary else PureWhite,
                        shape = RoundedCornerShape(50),
                        border = if (selected) null else BorderStroke(1.dp, CardBorderWarm),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = category }
                            .testTag("pathshala_cat_$category")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = category,
                                color = if (selected) PureWhite else DeepInk,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item {
                SacredCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No matching lessons found",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepInk
                        )
                        Text(
                            text = "Try another keyword or choose a different category.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedStone
                        )
                    }
                }
            }
        } else {
            items(filteredLessons, key = { it.id }) { lesson ->
                val isRead = lesson.id in completedLessonIds
                LessonCard(
                    lesson = lesson,
                    isRead = isRead,
                    onClick = { onOpenLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: PathshalaLesson,
    isRead: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, CardBorderWarm),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GoldPillBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = lesson.category,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isRead) {
                        Surface(
                            color = AuspiciousGreenBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Read",
                                    tint = AuspiciousGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Read",
                                    color = AuspiciousGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MutedStone,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${lesson.readMinutes} min",
                            fontSize = 12.sp,
                            color = MutedStone
                        )
                    }
                }
            }

            if (lesson.titleHindi.isNotBlank()) {
                Text(
                    text = lesson.titleHindi,
                    fontFamily = NotoSansDevanagariFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GoldAccent
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.title,
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lesson.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedStone,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open lesson",
                    tint = SaffronPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun LessonDetailScreen(
    lesson: PathshalaLesson,
    completed: Boolean,
    audioHelper: SpiritualAudioHelper,
    onBack: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isSpeaking by audioHelper.isSpeaking.collectAsStateWithLifecycle()
    val speakingTag by audioHelper.activeSpeakingTag.collectAsStateWithLifecycle()
    val isSpeakingThis = isSpeaking && speakingTag == "lesson_${lesson.id}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CardBorderWarm),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onBack)
                    .testTag("lesson_back_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Pathshala",
                        tint = DeepInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Back",
                        fontWeight = FontWeight.Bold,
                        color = DeepInk,
                        fontSize = 14.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (isSpeakingThis) SaffronPrimary else SaffronSoftTile,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            if (isSpeakingThis) {
                                audioHelper.stopSpeaking()
                            } else {
                                audioHelper.speak(
                                    text = "${lesson.title}. ${lesson.content}",
                                    locale = Locale.US,
                                    tag = "lesson_${lesson.id}"
                                )
                            }
                        }
                        .testTag("lesson_listen_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeakingThis) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen to lesson",
                            tint = if (isSpeakingThis) PureWhite else SaffronPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isSpeakingThis) "Stop" else "Listen",
                            color = if (isSpeakingThis) PureWhite else SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                IconButton(
                    onClick = {
                        shareSpiritualText(
                            context,
                            lesson.title,
                            "${lesson.title}\n${lesson.titleHindi}\n\n${lesson.summary}\n\nKey Takeaway: ${lesson.keyTakeaway}\n— Jin Vani Pathshala"
                        )
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PureWhite)
                        .testTag("lesson_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share lesson",
                        tint = DeepInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        SacredCard {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = GoldPillBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${lesson.category} · ${lesson.readMinutes} min read",
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = lesson.title,
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    color = DeepInk
                )

                if (lesson.titleHindi.isNotBlank()) {
                    Text(
                        text = lesson.titleHindi,
                        fontFamily = NotoSansDevanagariFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = GoldAccent
                    )
                }

                Text(
                    text = lesson.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DeepInk,
                    lineHeight = 26.sp
                )

                if (lesson.keyTakeaway.isNotBlank()) {
                    Surface(
                        color = CreamTileBg,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CardBorderWarm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "KEY REFLECTION",
                                    color = GoldAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = lesson.keyTakeaway,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (completed) {
                    OutlinedButton(
                        onClick = onToggleCompleted,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AuspiciousGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lesson_complete_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = AuspiciousGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Completed · Tap to Unmark",
                            color = AuspiciousGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onToggleCompleted,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lesson_complete_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mark Lesson as Read",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
