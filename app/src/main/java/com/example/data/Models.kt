package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Profile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val japCount: Long = 0L,
    val malasCompleted: Long = 0L,
    val selectedMantraId: String = "navkar",
    val soundEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val quizStreak: Long = 0L,
    val lastQuizDate: String = "",
    val lastQuizScore: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    val tambolaWins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReelLike(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reelId: String = "",
    val liked: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Suvichar(
    @DocumentId val id: String = "",
    val quoteHindi: String = "",
    val quoteEnglish: String = "",
    val author: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PathshalaLesson(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHindi: String = "",
    val category: String = "Tattva",
    val summary: String = "",
    val content: String = "",
    val keyTakeaway: String = "",
    val readMinutes: Long = 3L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BhajanTrack(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHindi: String = "",
    val artist: String = "",
    val durationSeconds: Long = 180L,
    val lyrics: String = "",
    val audioUrl: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpiritualReel(
    @DocumentId val id: String = "",
    val title: String = "",
    val quoteHindi: String = "",
    val caption: String = "",
    val author: String = "",
    val category: String = "",
    val themeIndex: Long = 0L,
    val videoUrl: String = "",
    val baseLikes: Long = 108L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val question: String = "",
    val questionHindi: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val category: String = "Tattva",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TambolaTerm(
    @DocumentId val id: String = "",
    val term: String = "",
    val termHindi: String = "",
    val meaning: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MantraOption(
    val id: String,
    val title: String,
    val primaryDevanagari: String,
    val spokenText: String,
    val meaning: String
)

data class PanchangInfo(
    val formattedDate: String,
    val liveClock: String,
    val sunrise: String,
    val sunset: String,
    val tithiHindi: String,
    val tithiEnglish: String,
    val choghadiyaHindi: String,
    val choghadiyaEnglish: String,
    val auspicious: Boolean
)

enum class TambolaPrize(val label: String) {
    EARLY_5("Early 5"),
    TOP_LINE("Top Line"),
    MIDDLE_LINE("Middle Line"),
    BOTTOM_LINE("Bottom Line"),
    FULL_HOUSE("Full House")
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    JAP_MALA("jap_mala", "Jap Mala"),
    PATHSHALA("pathshala", "Pathshala"),
    BHAKTI("bhakti", "Bhakti"),
    REELS("reels", "Reels"),
    QUIZ("quiz", "Quiz"),
    TAMBOLA("tambola", "Tambola")
}
