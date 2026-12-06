package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.BhajanTrack
import com.example.data.PathshalaLesson
import com.example.data.QuizQuestion
import com.example.data.SeedData
import com.example.data.SpiritualReel
import com.example.data.Suvichar
import com.example.data.TambolaTerm
import com.example.ui.components.SacredCard
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepInk
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary

private enum class AdminSection(val label: String) {
    SUVICHAR("Suvichar"),
    PATHSHALA("Pathshala"),
    BHAJANS("Bhajans"),
    REELS("Reels"),
    QUIZ("Quiz"),
    TAMBOLA("Tambola")
}

@Composable
fun AdminDashboardScreen(
    suvichars: List<Suvichar>,
    lessons: List<PathshalaLesson>,
    bhajans: List<BhajanTrack>,
    reels: List<SpiritualReel>,
    quizQuestions: List<QuizQuestion>,
    tambolaTerms: List<TambolaTerm>,
    onBack: () -> Unit,
    onSeedAll: () -> Unit,
    onSaveSuvichar: (Suvichar) -> Unit,
    onSaveLesson: (PathshalaLesson) -> Unit,
    onSaveBhajan: (BhajanTrack) -> Unit,
    onSaveReel: (SpiritualReel) -> Unit,
    onSaveQuiz: (QuizQuestion) -> Unit,
    onSaveTambola: (TambolaTerm) -> Unit,
    onDelete: (collection: String, id: String, label: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var activeSection by remember { mutableStateOf(AdminSection.SUVICHAR) }
    var editingSuvichar by remember { mutableStateOf<Suvichar?>(null) }
    var editingLesson by remember { mutableStateOf<PathshalaLesson?>(null) }
    var editingBhajan by remember { mutableStateOf<BhajanTrack?>(null) }
    var editingReel by remember { mutableStateOf<SpiritualReel?>(null) }
    var editingQuiz by remember { mutableStateOf<QuizQuestion?>(null) }
    var editingTambola by remember { mutableStateOf<TambolaTerm?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header + Seed button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CardBorderWarm),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onBack)
                        .testTag("admin_back_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DeepInk, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = "Admin Dashboard",
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = DeepInk
                )
            }

            OutlinedButton(
                onClick = onSeedAll,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SaffronPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("admin_seed_button")
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Seed Cloud", color = SaffronPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Section Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminSection.entries.forEach { section ->
                val selected = section == activeSection
                Surface(
                    color = if (selected) SaffronPrimary else PureWhite,
                    shape = RoundedCornerShape(50),
                    border = if (selected) null else BorderStroke(1.dp, CardBorderWarm),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { activeSection = section }
                        .testTag("admin_tab_${section.name}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = section.label,
                            color = if (selected) PureWhite else DeepInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Add New Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Button(
                onClick = {
                    when (activeSection) {
                        AdminSection.SUVICHAR -> editingSuvichar = Suvichar()
                        AdminSection.PATHSHALA -> editingLesson = PathshalaLesson(category = "Tattva", readMinutes = 3L)
                        AdminSection.BHAJANS -> editingBhajan = BhajanTrack(durationSeconds = 120L)
                        AdminSection.REELS -> editingReel = SpiritualReel(category = "Ahimsa", baseLikes = 108L)
                        AdminSection.QUIZ -> editingQuiz = QuizQuestion(options = listOf("", "", "", ""), category = "Tattva")
                        AdminSection.TAMBOLA -> editingTambola = TambolaTerm()
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_new_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New ${activeSection.label}", fontWeight = FontWeight.Bold)
            }
        }

        // List of Cloud Documents
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeSection) {
                AdminSection.SUVICHAR -> {
                    if (suvichars.isEmpty()) item { AdminEmptyCard("No cloud Suvichars yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(suvichars, key = { it.id }) { item ->
                        AdminItemRow(
                            title = item.quoteHindi,
                            subtitle = "${item.quoteEnglish} — ${item.author}",
                            onEdit = { editingSuvichar = item },
                            onDelete = { onDelete("suvichars", item.id, "Suvichar") }
                        )
                    }
                }
                AdminSection.PATHSHALA -> {
                    if (lessons.isEmpty()) item { AdminEmptyCard("No cloud Pathshala lessons yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(lessons, key = { it.id }) { item ->
                        AdminItemRow(
                            title = item.title,
                            subtitle = "${item.category} · ${item.titleHindi}",
                            onEdit = { editingLesson = item },
                            onDelete = { onDelete("lessons", item.id, "Lesson") }
                        )
                    }
                }
                AdminSection.BHAJANS -> {
                    if (bhajans.isEmpty()) item { AdminEmptyCard("No cloud Bhajans yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(bhajans, key = { it.id }) { item ->
                        AdminItemRow(
                            title = item.title,
                            subtitle = "${item.artist} · ${if (item.audioUrl.isNotBlank()) "Audio attached" else "Recitation"}",
                            onEdit = { editingBhajan = item },
                            onDelete = { onDelete("bhajans", item.id, "Bhajan") }
                        )
                    }
                }
                AdminSection.REELS -> {
                    if (reels.isEmpty()) item { AdminEmptyCard("No cloud Reels yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(reels, key = { it.id }) { item ->
                        AdminItemRow(
                            title = item.title,
                            subtitle = "${item.category} · ${item.quoteHindi}",
                            onEdit = { editingReel = item },
                            onDelete = { onDelete("reels", item.id, "Reel") }
                        )
                    }
                }
                AdminSection.QUIZ -> {
                    if (quizQuestions.isEmpty()) item { AdminEmptyCard("No cloud Quiz questions yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(quizQuestions, key = { it.id }) { item ->
                        AdminItemRow(
                            title = item.question,
                            subtitle = "${item.category} · ${item.options.size} options",
                            onEdit = { editingQuiz = item },
                            onDelete = { onDelete("quizQuestions", item.id, "Quiz question") }
                        )
                    }
                }
                AdminSection.TAMBOLA -> {
                    if (tambolaTerms.isEmpty()) item { AdminEmptyCard("No cloud Tambola terms yet. Tap 'Seed Cloud' or 'Add New'.") }
                    items(tambolaTerms, key = { it.id }) { item ->
                        AdminItemRow(
                            title = "${item.term} (${item.termHindi})",
                            subtitle = item.meaning,
                            onEdit = { editingTambola = item },
                            onDelete = { onDelete("tambolaTerms", item.id, "Tambola term") }
                        )
                    }
                }
            }
        }
    }

    // --- EDITOR DIALOGS ---

    editingSuvichar?.let { current ->
        SuvicharEditDialog(
            initial = current,
            onDismiss = { editingSuvichar = null },
            onSave = {
                onSaveSuvichar(it)
                editingSuvichar = null
            }
        )
    }

    editingLesson?.let { current ->
        LessonEditDialog(
            initial = current,
            onDismiss = { editingLesson = null },
            onSave = {
                onSaveLesson(it)
                editingLesson = null
            }
        )
    }

    editingBhajan?.let { current ->
        BhajanEditDialog(
            initial = current,
            onDismiss = { editingBhajan = null },
            onSave = {
                onSaveBhajan(it)
                editingBhajan = null
            }
        )
    }

    editingReel?.let { current ->
        ReelEditDialog(
            initial = current,
            onDismiss = { editingReel = null },
            onSave = {
                onSaveReel(it)
                editingReel = null
            }
        )
    }

    editingQuiz?.let { current ->
        QuizEditDialog(
            initial = current,
            onDismiss = { editingQuiz = null },
            onSave = {
                onSaveQuiz(it)
                editingQuiz = null
            }
        )
    }

    editingTambola?.let { current ->
        TambolaEditDialog(
            initial = current,
            onDismiss = { editingTambola = null },
            onSave = {
                onSaveTambola(it)
                editingTambola = null
            }
        )
    }
}

@Composable
private fun AdminEmptyCard(message: String) {
    SacredCard {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedStone,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedStone,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = SaffronPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorCrimson, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SuvicharEditDialog(
    initial: Suvichar,
    onDismiss: () -> Unit,
    onSave: (Suvichar) -> Unit
) {
    var hindi by remember { mutableStateOf(initial.quoteHindi) }
    var english by remember { mutableStateOf(initial.quoteEnglish) }
    var author by remember { mutableStateOf(initial.author) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Suvichar" else "Edit Suvichar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = hindi, onValueChange = { hindi = it }, label = { Text("Hindi / Sanskrit Quote") })
                OutlinedTextField(value = english, onValueChange = { english = it }, label = { Text("English Translation") })
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author / Scripture") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(initial.copy(quoteHindi = hindi, quoteEnglish = english, author = author)) },
                enabled = hindi.isNotBlank() && english.isNotBlank() && author.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LessonEditDialog(
    initial: PathshalaLesson,
    onDismiss: () -> Unit,
    onSave: (PathshalaLesson) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var titleHindi by remember { mutableStateOf(initial.titleHindi) }
    var category by remember { mutableStateOf(initial.category.ifBlank { "Tattva" }) }
    var summary by remember { mutableStateOf(initial.summary) }
    var content by remember { mutableStateOf(initial.content) }
    var takeaway by remember { mutableStateOf(initial.keyTakeaway) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Pathshala Lesson" else "Edit Lesson") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("English Title") })
                OutlinedTextField(value = titleHindi, onValueChange = { titleHindi = it }, label = { Text("Hindi Title") })
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SeedData.pathshalaCategories.filter { it != "All" }.forEach { cat ->
                        Surface(
                            color = if (category == cat) SaffronPrimary else GoldPillBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
                                color = if (category == cat) PureWhite else GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") })
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Lesson Content") }, minLines = 3)
                OutlinedTextField(value = takeaway, onValueChange = { takeaway = it }, label = { Text("Key Reflection") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            titleHindi = titleHindi,
                            category = category,
                            summary = summary,
                            content = content,
                            keyTakeaway = takeaway
                        )
                    )
                },
                enabled = title.isNotBlank() && summary.isNotBlank() && content.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun BhajanEditDialog(
    initial: BhajanTrack,
    onDismiss: () -> Unit,
    onSave: (BhajanTrack) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial.title) }
    var titleHindi by remember { mutableStateOf(initial.titleHindi) }
    var artist by remember { mutableStateOf(initial.artist) }
    var lyrics by remember { mutableStateOf(initial.lyrics) }
    var audioUrl by remember { mutableStateOf(initial.audioUrl) }

    // Zero-permission Storage Access Framework picker for local audio files
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            audioUrl = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Bhajan Track" else "Edit Bhajan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = titleHindi, onValueChange = { titleHindi = it }, label = { Text("Hindi Title") })
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist / Tradition") })
                OutlinedTextField(value = lyrics, onValueChange = { lyrics = it }, label = { Text("Lyrics / Stotra Text") }, minLines = 3)
                OutlinedTextField(value = audioUrl, onValueChange = { audioUrl = it }, label = { Text("Audio URL (optional)") })
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Device Audio File")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            titleHindi = titleHindi,
                            artist = artist.ifBlank { "Traditional" },
                            lyrics = lyrics,
                            audioUrl = audioUrl
                        )
                    )
                },
                enabled = title.isNotBlank() && lyrics.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ReelEditDialog(
    initial: SpiritualReel,
    onDismiss: () -> Unit,
    onSave: (SpiritualReel) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var quoteHindi by remember { mutableStateOf(initial.quoteHindi) }
    var caption by remember { mutableStateOf(initial.caption) }
    var author by remember { mutableStateOf(initial.author) }
    var category by remember { mutableStateOf(initial.category) }
    var videoUrl by remember { mutableStateOf(initial.videoUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Spiritual Reel" else "Edit Reel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reel Title") })
                OutlinedTextField(value = quoteHindi, onValueChange = { quoteHindi = it }, label = { Text("Hindi / Sanskrit Verse") })
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Reflection Caption") }, minLines = 2)
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author / Speaker") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Video URL (optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            quoteHindi = quoteHindi,
                            caption = caption,
                            author = author.ifBlank { "Jin Vani" },
                            category = category.ifBlank { "Inspiration" },
                            videoUrl = videoUrl
                        )
                    )
                },
                enabled = title.isNotBlank() && quoteHindi.isNotBlank() && caption.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun QuizEditDialog(
    initial: QuizQuestion,
    onDismiss: () -> Unit,
    onSave: (QuizQuestion) -> Unit
) {
    var question by remember { mutableStateOf(initial.question) }
    var questionHindi by remember { mutableStateOf(initial.questionHindi) }
    var optA by remember { mutableStateOf(initial.options.getOrElse(0) { "" }) }
    var optB by remember { mutableStateOf(initial.options.getOrElse(1) { "" }) }
    var optC by remember { mutableStateOf(initial.options.getOrElse(2) { "" }) }
    var optD by remember { mutableStateOf(initial.options.getOrElse(3) { "" }) }
    var correctIdx by remember { mutableStateOf(initial.correctIndex.toString()) }
    var explanation by remember { mutableStateOf(initial.explanation) }
    var category by remember { mutableStateOf(initial.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Quiz Question" else "Edit Quiz Question") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question (English)") })
                OutlinedTextField(value = questionHindi, onValueChange = { questionHindi = it }, label = { Text("Question (Hindi)") })
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option 0 (A)") })
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option 1 (B)") })
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option 2 (C)") })
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option 3 (D)") })
                OutlinedTextField(value = correctIdx, onValueChange = { correctIdx = it.filter { c -> c.isDigit() } }, label = { Text("Correct Index (0-3)") })
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = listOf(optA, optB, optC, optD).filter { it.isNotBlank() }
                    val cIdx = (correctIdx.toLongOrNull() ?: 0L).coerceIn(0L, (opts.size - 1).coerceAtLeast(0).toLong())
                    onSave(
                        initial.copy(
                            question = question,
                            questionHindi = questionHindi,
                            options = opts,
                            correctIndex = cIdx,
                            explanation = explanation,
                            category = category.ifBlank { "Tattva" }
                        )
                    )
                },
                enabled = question.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && explanation.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TambolaEditDialog(
    initial: TambolaTerm,
    onDismiss: () -> Unit,
    onSave: (TambolaTerm) -> Unit
) {
    var term by remember { mutableStateOf(initial.term) }
    var termHindi by remember { mutableStateOf(initial.termHindi) }
    var meaning by remember { mutableStateOf(initial.meaning) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Tambola Term" else "Edit Tambola Term") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Jain Concept Term") })
                OutlinedTextField(value = termHindi, onValueChange = { termHindi = it }, label = { Text("Hindi Script") })
                OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Short Meaning") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(initial.copy(term = term, termHindi = termHindi, meaning = meaning)) },
                enabled = term.isNotBlank() && meaning.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
