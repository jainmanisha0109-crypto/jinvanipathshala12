package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BhajanTrack
import com.example.data.JinVaniRepository
import com.example.data.PathshalaLesson
import com.example.data.Profile
import com.example.data.QuizQuestion
import com.example.data.SeedData
import com.example.data.SpiritualReel
import com.example.data.Suvichar
import com.example.data.TambolaPrize
import com.example.data.TambolaTerm
import com.example.data.UiState
import com.example.data.UserProgress
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class QuizSessionState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
    val practiceMode: Boolean = false
)

data class TambolaGameState(
    val ticketTerms: List<TambolaTerm> = emptyList(),
    val callPool: List<TambolaTerm> = emptyList(),
    val calledTerms: List<TambolaTerm> = emptyList(),
    val markedTermIds: Set<String> = emptySet(),
    val wonPrizes: Set<TambolaPrize> = emptySet(),
    val autoCalling: Boolean = false,
    val voiceEnabled: Boolean = true,
    val latestWinAnnouncement: String? = null
) {
    val currentCall: TambolaTerm? get() = calledTerms.lastOrNull()
    val calledTermIds: Set<String> get() = calledTerms.map { it.id }.toSet()
}

class JinVaniViewModel(
    private val repository: JinVaniRepository,
    val currentUserId: String,
    val userDisplayName: String
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _userRole = MutableStateFlow("user")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userProfile = MutableStateFlow<Profile?>(null)
    val userProfile: StateFlow<Profile?> = _userProfile.asStateFlow()

    // --- FIRESTORE STREAMS WITH TWO-TIER ERROR UNWRAPPING ---

    val suvicharsState: StateFlow<UiState<List<Suvichar>>> =
        repository.observeSuvichars(currentUserId)
            .asUiState("suvichars")

    val lessonsState: StateFlow<UiState<List<PathshalaLesson>>> =
        repository.observeLessons(currentUserId)
            .asUiState("lessons")

    val bhajansState: StateFlow<UiState<List<BhajanTrack>>> =
        repository.observeBhajans(currentUserId)
            .asUiState("bhajans")

    val reelsState: StateFlow<UiState<List<SpiritualReel>>> =
        repository.observeReels(currentUserId)
            .asUiState("reels")

    val quizBankState: StateFlow<UiState<List<QuizQuestion>>> =
        repository.observeQuizQuestions(currentUserId)
            .asUiState("quizQuestions")

    val tambolaPoolState: StateFlow<UiState<List<TambolaTerm>>> =
        repository.observeTambolaTerms(currentUserId)
            .asUiState("tambolaTerms")

    val likedReelIds: StateFlow<Set<String>> =
        repository.observeReelLikes(currentUserId)
            .catch { error ->
                val fsError = unwrapFirestoreException(error)
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Failed to observe reel likes", fsError ?: error)
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    private val _localProgress = MutableStateFlow(UserProgress(userId = currentUserId))
    val userProgress: StateFlow<UserProgress> = _localProgress.asStateFlow()

    // --- QUIZ & TAMBOLA INTERACTIVE SESSION STATE ---

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private val _tambolaState = MutableStateFlow(TambolaGameState())
    val tambolaState: StateFlow<TambolaGameState> = _tambolaState.asStateFlow()

    private var autoCallJob: Job? = null
    private var progressSaveJob: Job? = null
    private var hasSeededOnce = false

    init {
        viewModelScope.launch {
            val ensured = repository.ensureUserProfile(userDisplayName)
            ensured.onSuccess { profile ->
                _userProfile.value = profile
                _userRole.value = profile.role
                if (profile.role == "admin") {
                    _isAdmin.value = true
                }
            }
            val admin = repository.checkAdminStatus()
            _isAdmin.value = admin
            if (admin) {
                _userRole.value = "admin"
            }
        }

        // Observe live profile document from /profiles/{uid}
        viewModelScope.launch {
            repository.observeProfile(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Failed to observe user profile", fsError ?: error)
                }
                .collect { profile ->
                    if (profile != null) {
                        _userProfile.value = profile
                        _userRole.value = profile.role
                        if (profile.role == "admin") {
                            _isAdmin.value = true
                        }
                    }
                }
        }

        // Observe durable user progress from Firestore
        viewModelScope.launch {
            repository.observeUserProgress(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Failed to observe user progress", fsError ?: error)
                }
                .collect { remote ->
                    _localProgress.value = remote
                }
        }

        // Initialize Quiz & Tambola immediately with seed data, updating if Firestore bank loads
        initDailyQuiz(SeedData.defaultQuizQuestions, practiceMode = false)
        initDailyTambola(SeedData.defaultTambolaTerms)

        viewModelScope.launch {
            quizBankState.collect { state ->
                if (state is UiState.Success && state.data.isNotEmpty() && _quizState.value.currentIndex == 0 && _quizState.value.selectedOption == null) {
                    initDailyQuiz(state.data, practiceMode = false)
                }
            }
        }

        viewModelScope.launch {
            tambolaPoolState.collect { state ->
                if (state is UiState.Success && state.data.size >= 15 && _tambolaState.value.calledTerms.isEmpty()) {
                    initDailyTambola(state.data)
                }
            }
        }
    }

    // --- EFFECTIVE DATA HELPERS (Firestore live data with graceful seed fallback) ---

    fun effectiveSuvichars(state: UiState<List<Suvichar>>): List<Suvichar> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return remote.ifEmpty { SeedData.defaultSuvichars }
    }

    fun effectiveLessons(state: UiState<List<PathshalaLesson>>): List<PathshalaLesson> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return remote.ifEmpty { SeedData.defaultLessons }
    }

    fun effectiveBhajans(state: UiState<List<BhajanTrack>>): List<BhajanTrack> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return remote.ifEmpty { SeedData.defaultBhajans }
    }

    fun effectiveReels(state: UiState<List<SpiritualReel>>): List<SpiritualReel> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return remote.ifEmpty { SeedData.defaultReels }
    }

    fun effectiveQuizBank(state: UiState<List<QuizQuestion>>): List<QuizQuestion> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return remote.ifEmpty { SeedData.defaultQuizQuestions }
    }

    fun effectiveTambolaPool(state: UiState<List<TambolaTerm>>): List<TambolaTerm> {
        val remote = (state as? UiState.Success)?.data.orEmpty()
        return if (remote.size >= 15) remote else SeedData.defaultTambolaTerms
    }

    // --- JAP MALA ACTIONS ---

    /** Returns true if a full 108-bead mala was just completed. */
    fun incrementJapBead(): Boolean {
        val current = _localProgress.value
        val nextRaw = current.japCount + 1L
        val completedMala = nextRaw >= 108L
        val updated = if (completedMala) {
            current.copy(
                japCount = 0L,
                malasCompleted = current.malasCompleted + 1L
            )
        } else {
            current.copy(japCount = nextRaw)
        }
        updateAndSyncProgress(updated)
        if (completedMala) {
            _snackbarEvents.tryEmit("1 Mala Completed! Total: ${updated.malasCompleted} · जय जिनेन्द्र")
        }
        return completedMala
    }

    fun resetJapCount() {
        val updated = _localProgress.value.copy(japCount = 0L)
        updateAndSyncProgress(updated)
        _snackbarEvents.tryEmit("Bead count reset to 0")
    }

    fun selectMantra(mantraId: String) {
        val updated = _localProgress.value.copy(selectedMantraId = mantraId)
        updateAndSyncProgress(updated)
    }

    fun toggleSound() {
        val updated = _localProgress.value.copy(soundEnabled = !_localProgress.value.soundEnabled)
        updateAndSyncProgress(updated)
    }

    fun toggleVibrate() {
        val updated = _localProgress.value.copy(vibrateEnabled = !_localProgress.value.vibrateEnabled)
        updateAndSyncProgress(updated)
    }

    // --- PATHSHALA ACTIONS ---

    fun toggleLessonCompleted(lessonId: String) {
        val current = _localProgress.value
        val updatedIds = if (lessonId in current.completedLessonIds) {
            current.completedLessonIds - lessonId
        } else {
            (current.completedLessonIds + lessonId).distinct().take(200)
        }
        updateAndSyncProgress(current.copy(completedLessonIds = updatedIds))
        val msg = if (lessonId in updatedIds) "Lesson marked as read" else "Removed from read lessons"
        _snackbarEvents.tryEmit(msg)
    }

    // --- REELS ACTIONS ---

    fun toggleReelLike(reelId: String) {
        val currentlyLiked = reelId in likedReelIds.value
        viewModelScope.launch {
            val result = repository.toggleReelLike(reelId, !currentlyLiked)
            result.onFailure {
                _snackbarEvents.tryEmit("Could not sync like: ${it.localizedMessage ?: "Try again"}")
            }
        }
    }

    // --- DAILY QUIZ ACTIONS ---

    fun initDailyQuiz(bank: List<QuizQuestion>, practiceMode: Boolean) {
        if (bank.isEmpty()) return
        val rng = if (practiceMode) Random(System.currentTimeMillis()) else Random(SeedData.daySeed())
        val picked = bank.shuffled(rng).take(5)
        _quizState.value = QuizSessionState(
            questions = picked,
            currentIndex = 0,
            selectedOption = null,
            score = 0,
            finished = false,
            practiceMode = practiceMode
        )
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val current = _quizState.value
        if (current.selectedOption != null || current.finished) return
        val activeQ = current.questions.getOrNull(current.currentIndex) ?: return
        val isCorrect = optionIndex.toLong() == activeQ.correctIndex
        _quizState.value = current.copy(
            selectedOption = optionIndex,
            score = if (isCorrect) current.score + 1 else current.score
        )
    }

    fun advanceQuizQuestion() {
        val current = _quizState.value
        if (current.currentIndex + 1 >= current.questions.size) {
            _quizState.value = current.copy(finished = true)
            if (!current.practiceMode) {
                recordDailyQuizCompletion(current.score)
            }
        } else {
            _quizState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOption = null
            )
        }
    }

    private fun recordDailyQuizCompletion(score: Int) {
        val today = SeedData.todayIsoDate()
        val current = _localProgress.value
        val nextStreak = if (current.lastQuizDate == today) {
            current.quizStreak.coerceAtLeast(1L)
        } else {
            current.quizStreak + 1L
        }
        updateAndSyncProgress(
            current.copy(
                quizStreak = nextStreak,
                lastQuizDate = today,
                lastQuizScore = score.toLong()
            )
        )
    }

    // --- JAIN TAMBOLA ACTIONS ---

    fun initDailyTambola(pool: List<TambolaTerm>) {
        stopAutoCall()
        val effectivePool = if (pool.size >= 15) pool else SeedData.defaultTambolaTerms
        val dailyRng = Random(SeedData.daySeed())
        // Deterministic daily 3x5 ticket so the ticket stays consistent all day
        val ticket = effectivePool.shuffled(dailyRng).take(15)
        // Fresh shuffled call order for the game session
        val callOrder = effectivePool.shuffled(Random(System.currentTimeMillis()))
        _tambolaState.value = TambolaGameState(
            ticketTerms = ticket,
            callPool = callOrder,
            calledTerms = emptyList(),
            markedTermIds = emptySet(),
            wonPrizes = emptySet(),
            autoCalling = false,
            voiceEnabled = _tambolaState.value.voiceEnabled,
            latestWinAnnouncement = null
        )
    }

    fun callNextTambolaTerm(onTermCalled: ((TambolaTerm) -> Unit)? = null) {
        val state = _tambolaState.value
        val nextIndex = state.calledTerms.size
        if (nextIndex >= state.callPool.size) {
            stopAutoCall()
            _snackbarEvents.tryEmit("All Jain concepts have been called!")
            return
        }
        val nextTerm = state.callPool[nextIndex]
        _tambolaState.update { it.copy(calledTerms = it.calledTerms + nextTerm) }
        onTermCalled?.invoke(nextTerm)
    }

    fun toggleTambolaAutoCall(onTermCalled: (TambolaTerm) -> Unit) {
        if (_tambolaState.value.autoCalling) {
            stopAutoCall()
        } else {
            _tambolaState.update { it.copy(autoCalling = true) }
            autoCallJob?.cancel()
            autoCallJob = viewModelScope.launch {
                while (_tambolaState.value.autoCalling) {
                    callNextTambolaTerm(onTermCalled)
                    if (_tambolaState.value.calledTerms.size >= _tambolaState.value.callPool.size) {
                        stopAutoCall()
                        break
                    }
                    delay(4200L)
                }
            }
        }
    }

    fun stopAutoCall() {
        autoCallJob?.cancel()
        autoCallJob = null
        _tambolaState.update { it.copy(autoCalling = false) }
    }

    fun toggleTambolaVoice() {
        _tambolaState.update { it.copy(voiceEnabled = !it.voiceEnabled) }
    }

    fun tapTambolaCell(term: TambolaTerm, onWinAnnounced: (String) -> Unit) {
        val state = _tambolaState.value
        if (term.id in state.markedTermIds) return
        if (term.id !in state.calledTermIds) {
            _snackbarEvents.tryEmit("\"${term.term}\" has not been called yet!")
            return
        }
        val newMarked = state.markedTermIds + term.id
        val ticket = state.ticketTerms
        val newWins = mutableSetOf<TambolaPrize>()
        newWins.addAll(state.wonPrizes)

        val newlyWon = mutableListOf<TambolaPrize>()
        fun checkAndAdd(prize: TambolaPrize, condition: Boolean) {
            if (condition && prize !in state.wonPrizes) {
                newWins.add(prize)
                newlyWon.add(prize)
            }
        }

        checkAndAdd(TambolaPrize.EARLY_5, newMarked.size >= 5)
        if (ticket.size >= 15) {
            val topComplete = (0..4).all { ticket[it].id in newMarked }
            val midComplete = (5..9).all { ticket[it].id in newMarked }
            val botComplete = (10..14).all { ticket[it].id in newMarked }
            checkAndAdd(TambolaPrize.TOP_LINE, topComplete)
            checkAndAdd(TambolaPrize.MIDDLE_LINE, midComplete)
            checkAndAdd(TambolaPrize.BOTTOM_LINE, botComplete)
            checkAndAdd(TambolaPrize.FULL_HOUSE, topComplete && midComplete && botComplete)
        }

        val announcement = if (newlyWon.isNotEmpty()) {
            "Congratulations! Won ${newlyWon.joinToString(" & ") { it.label }}!"
        } else {
            state.latestWinAnnouncement
        }

        _tambolaState.update {
            it.copy(
                markedTermIds = newMarked,
                wonPrizes = newWins,
                latestWinAnnouncement = announcement
            )
        }

        if (newlyWon.isNotEmpty()) {
            val winText = "Congratulations! You achieved ${newlyWon.joinToString(" and ") { it.label }} in Jain Tambola!"
            _snackbarEvents.tryEmit(winText)
            onWinAnnounced(winText)
            val current = _localProgress.value
            updateAndSyncProgress(current.copy(tambolaWins = current.tambolaWins + newlyWon.size))
            if (TambolaPrize.FULL_HOUSE in newlyWon) {
                stopAutoCall()
            }
        }
    }

    // --- ADMIN CRUD ACTIONS ---

    fun adminSaveSuvichar(item: Suvichar) = runAdminMutation("Suvichar saved") {
        repository.saveSuvichar(item)
    }

    fun adminSaveLesson(item: PathshalaLesson) = runAdminMutation("Lesson saved") {
        repository.saveLesson(item)
    }

    fun adminSaveBhajan(item: BhajanTrack) = runAdminMutation("Bhajan saved") {
        repository.saveBhajan(item)
    }

    fun adminSaveReel(item: SpiritualReel) = runAdminMutation("Reel saved") {
        repository.saveReel(item)
    }

    fun adminSaveQuizQuestion(item: QuizQuestion) = runAdminMutation("Quiz question saved") {
        repository.saveQuizQuestion(item)
    }

    fun adminSaveTambolaTerm(item: TambolaTerm) = runAdminMutation("Tambola concept saved") {
        repository.saveTambolaTerm(item)
    }

    fun adminDeleteItem(collection: String, id: String, label: String) = runAdminMutation("$label deleted") {
        repository.deleteDocument(collection, id)
    }

    fun adminSeedDefaultContent() {
        viewModelScope.launch {
            val res = repository.seedAllDefaultsToFirestore()
            res.onSuccess {
                hasSeededOnce = true
                _snackbarEvents.tryEmit("Seeded all sample Jain content to Firestore!")
            }.onFailure { err ->
                _snackbarEvents.tryEmit("Seed failed: ${err.localizedMessage ?: "Check admin permissions"}")
            }
        }
    }

    private fun runAdminMutation(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val result = block()
            result.onSuccess {
                _snackbarEvents.tryEmit(successMsg)
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Admin action failed")
            }
        }
    }

    private fun updateAndSyncProgress(updated: UserProgress) {
        _localProgress.value = updated
        progressSaveJob?.cancel()
        progressSaveJob = viewModelScope.launch {
            delay(250L)
            repository.saveUserProgress(updated).onFailure { err ->
                Log.w(TAG, "Progress sync failed", err)
            }
        }
    }

    private fun <T> Flow<List<T>>.asUiState(label: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreException(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Unable to sync $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    override fun onCleared() {
        super.onCleared()
        stopAutoCall()
    }

    private companion object {
        const val TAG = "JinVaniVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
