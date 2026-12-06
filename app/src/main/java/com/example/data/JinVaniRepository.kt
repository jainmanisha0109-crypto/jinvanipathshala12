package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class JinVaniRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    // --- PROFILES TABLE (ROLE-BASED ACCESS) & USER PROFILE ---

    suspend fun ensureUserProfile(displayName: String): Result<Profile> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("User not signed in"))
        val uid = user.uid
        val safeName = displayName.trim().ifBlank { "Jain Seeker" }.take(100)
        val safeEmail = (user.email ?: "").trim().take(200)
        val assignedRole = if (AuthManager.isBootstrappedAdmin(user)) "admin" else "user"

        val profilePath = "profiles/$uid"
        val userPath = "users/$uid"
        return try {
            // 1. Ensure /profiles/{uid} with immutable role assigned on first signup
            val profileRef = db.collection("profiles").document(uid)
            val profileSnap = profileRef.get().await()
            val resolvedProfile = if (!profileSnap.exists()) {
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to assignedRole,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Profile(
                    id = uid,
                    userId = uid,
                    email = safeEmail,
                    displayName = safeName,
                    role = assignedRole
                )
            } else {
                profileRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                profileSnap.toObject(
                    Profile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: Profile(
                    id = uid,
                    userId = uid,
                    email = safeEmail,
                    displayName = safeName,
                    role = assignedRole
                )
            }

            // 2. Keep /users/{uid} synced for user subcollections
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(resolvedProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$profilePath / $userPath")
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<Profile?> = flow {
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            Profile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun checkAdminStatus(): Boolean {
        val user = auth.currentUser ?: return false
        if (AuthManager.isBootstrappedAdmin(user)) return true
        val profilePath = "profiles/${user.uid}"
        val adminPath = "admins/${user.uid}"
        return try {
            val profileSnap = db.collection("profiles").document(user.uid).get().await()
            if (profileSnap.exists() && profileSnap.getString("role") == "admin") {
                return true
            }
            val adminSnap = db.collection("admins").document(user.uid).get().await()
            adminSnap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "$profilePath / $adminPath")
            false
        }
    }

    // --- USER PROGRESS (JAP MALA, QUIZ STREAK, LESSONS READ, TAMBOLA WINS) ---

    fun observeUserProgress(userId: String): Flow<UserProgress> = flow {
        val path = "users/$userId/progress/main"
        emitAll(
            db.collection("users").document(userId)
                .collection("progress").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProgress::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: UserProgress(userId = userId)
                    } else {
                        UserProgress(userId = userId)
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun saveUserProgress(progress: UserProgress): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        val path = "users/$uid/progress/main"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("progress").document("main")
            val safeJapCount = progress.japCount.coerceIn(0L, 108L)
            val safeMalas = progress.malasCompleted.coerceIn(0L, 1_000_000L)
            val safeMantra = progress.selectedMantraId.trim().ifBlank { "navkar" }.take(64)
            val safeStreak = progress.quizStreak.coerceIn(0L, 100_000L)
            val safeDate = progress.lastQuizDate.take(20)
            val safeScore = progress.lastQuizScore.coerceIn(0L, 20L)
            val safeLessons = progress.completedLessonIds.distinct().take(200)
            val safeTambola = progress.tambolaWins.coerceIn(0L, 100_000L)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "japCount" to safeJapCount,
                        "malasCompleted" to safeMalas,
                        "selectedMantraId" to safeMantra,
                        "soundEnabled" to progress.soundEnabled,
                        "vibrateEnabled" to progress.vibrateEnabled,
                        "quizStreak" to safeStreak,
                        "lastQuizDate" to safeDate,
                        "lastQuizScore" to safeScore,
                        "completedLessonIds" to safeLessons,
                        "tambolaWins" to safeTambola,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "japCount" to safeJapCount,
                        "malasCompleted" to safeMalas,
                        "selectedMantraId" to safeMantra,
                        "soundEnabled" to progress.soundEnabled,
                        "vibrateEnabled" to progress.vibrateEnabled,
                        "quizStreak" to safeStreak,
                        "lastQuizDate" to safeDate,
                        "lastQuizScore" to safeScore,
                        "completedLessonIds" to safeLessons,
                        "tambolaWins" to safeTambola,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- REEL LIKES ---

    fun observeReelLikes(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/reelLikes"
        emitAll(
            db.collection("users").document(userId).collection("reelLikes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ReelLike::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.liked }.map { it.reelId }.toSet()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun toggleReelLike(reelId: String, liked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not signed in"))
        val sanitizedReelId = reelId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        if (sanitizedReelId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid reel ID"))
        }
        val path = "users/$uid/reelLikes/$sanitizedReelId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("reelLikes").document(sanitizedReelId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "reelId" to sanitizedReelId,
                        "liked" to liked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "liked" to liked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- PUBLISHED SPIRITUAL CONTENT OBSERVERS (ALL ALIGNED WITH published == true RULE) ---

    fun observeSuvichars(userId: String): Flow<List<Suvichar>> =
        observePublishedCollection("suvichars", Suvichar::class.java, userId)

    fun observeLessons(userId: String): Flow<List<PathshalaLesson>> =
        observePublishedCollection("lessons", PathshalaLesson::class.java, userId)

    fun observeBhajans(userId: String): Flow<List<BhajanTrack>> =
        observePublishedCollection("bhajans", BhajanTrack::class.java, userId)

    fun observeReels(userId: String): Flow<List<SpiritualReel>> =
        observePublishedCollection("reels", SpiritualReel::class.java, userId)

    fun observeQuizQuestions(userId: String): Flow<List<QuizQuestion>> =
        observePublishedCollection("quizQuestions", QuizQuestion::class.java, userId)

    fun observeTambolaTerms(userId: String): Flow<List<TambolaTerm>> =
        observePublishedCollection("tambolaTerms", TambolaTerm::class.java, userId)

    private fun <T : Any> observePublishedCollection(
        collectionName: String,
        clazz: Class<T>,
        userId: String
    ): Flow<List<T>> = flow {
        emitAll(
            db.collection(collectionName)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, collectionName, userId)
                    throw error
                }
        )
    }

    // --- ADMIN CRUD OPERATIONS ---

    suspend fun saveSuvichar(item: Suvichar): Result<Unit> {
        val collection = "suvichars"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val hindi = item.quoteHindi.trim().take(500)
            val english = item.quoteEnglish.trim().take(500)
            val author = item.author.trim().take(120)
            require(hindi.isNotEmpty() && english.isNotEmpty() && author.isNotEmpty()) {
                "Hindi quote, English quote, and Author are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "quoteHindi" to hindi,
                        "quoteEnglish" to english,
                        "author" to author,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "quoteHindi" to hindi,
                        "quoteEnglish" to english,
                        "author" to author,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveLesson(item: PathshalaLesson): Result<Unit> {
        val collection = "lessons"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val title = item.title.trim().take(150)
            val titleHindi = item.titleHindi.trim().take(150)
            val validCategories = setOf("Tattva", "Tirthankaras", "Vrat", "Granth", "Stories", "Glossary")
            val category = if (item.category in validCategories) item.category else "Tattva"
            val summary = item.summary.trim().take(400)
            val content = item.content.trim().take(8000)
            val takeaway = item.keyTakeaway.trim().take(500)
            val readMin = item.readMinutes.coerceIn(1L, 120L)
            require(title.isNotEmpty() && summary.isNotEmpty() && content.isNotEmpty()) {
                "Title, summary, and lesson content are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "title" to title,
                        "titleHindi" to titleHindi,
                        "category" to category,
                        "summary" to summary,
                        "content" to content,
                        "keyTakeaway" to takeaway,
                        "readMinutes" to readMin,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title,
                        "titleHindi" to titleHindi,
                        "category" to category,
                        "summary" to summary,
                        "content" to content,
                        "keyTakeaway" to takeaway,
                        "readMinutes" to readMin,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveBhajan(item: BhajanTrack): Result<Unit> {
        val collection = "bhajans"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val title = item.title.trim().take(150)
            val titleHindi = item.titleHindi.trim().take(150)
            val artist = item.artist.trim().ifBlank { "Traditional" }.take(120)
            val duration = item.durationSeconds.coerceIn(1L, 7200L)
            val lyrics = item.lyrics.trim().take(6000)
            val audioUrl = item.audioUrl.trim().take(1000)
            require(title.isNotEmpty() && lyrics.isNotEmpty()) {
                "Bhajan title and lyrics/recitation text are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "title" to title,
                        "titleHindi" to titleHindi,
                        "artist" to artist,
                        "durationSeconds" to duration,
                        "lyrics" to lyrics,
                        "audioUrl" to audioUrl,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title,
                        "titleHindi" to titleHindi,
                        "artist" to artist,
                        "durationSeconds" to duration,
                        "lyrics" to lyrics,
                        "audioUrl" to audioUrl,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveReel(item: SpiritualReel): Result<Unit> {
        val collection = "reels"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val title = item.title.trim().take(150)
            val quoteHindi = item.quoteHindi.trim().take(500)
            val caption = item.caption.trim().take(600)
            val author = item.author.trim().ifBlank { "Jin Vani" }.take(120)
            val category = item.category.trim().ifBlank { "Inspiration" }.take(60)
            val themeIdx = item.themeIndex.coerceIn(0L, 10L)
            val videoUrl = item.videoUrl.trim().take(1000)
            val likes = item.baseLikes.coerceIn(0L, 10_000_000L)
            require(title.isNotEmpty() && quoteHindi.isNotEmpty() && caption.isNotEmpty()) {
                "Title, Hindi verse, and caption are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "title" to title,
                        "quoteHindi" to quoteHindi,
                        "caption" to caption,
                        "author" to author,
                        "category" to category,
                        "themeIndex" to themeIdx,
                        "videoUrl" to videoUrl,
                        "baseLikes" to likes,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title,
                        "quoteHindi" to quoteHindi,
                        "caption" to caption,
                        "author" to author,
                        "category" to category,
                        "themeIndex" to themeIdx,
                        "videoUrl" to videoUrl,
                        "baseLikes" to likes,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizQuestion(item: QuizQuestion): Result<Unit> {
        val collection = "quizQuestions"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val q = item.question.trim().take(400)
            val qHi = item.questionHindi.trim().take(400)
            val opts = item.options.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
            val correctIdx = item.correctIndex.coerceIn(0L, (opts.size - 1).coerceAtLeast(0).toLong())
            val explanation = item.explanation.trim().take(600)
            val category = item.category.trim().ifBlank { "Tattva" }.take(60)
            require(q.isNotEmpty() && opts.size >= 2 && explanation.isNotEmpty()) {
                "Question, at least 2 options, and an explanation are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "question" to q,
                        "questionHindi" to qHi,
                        "options" to opts,
                        "correctIndex" to correctIdx,
                        "explanation" to explanation,
                        "category" to category,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "question" to q,
                        "questionHindi" to qHi,
                        "options" to opts,
                        "correctIndex" to correctIdx,
                        "explanation" to explanation,
                        "category" to category,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveTambolaTerm(item: TambolaTerm): Result<Unit> {
        val collection = "tambolaTerms"
        val isCreate = item.id.isBlank()
        val docRef = if (isCreate) db.collection(collection).document() else db.collection(collection).document(item.id)
        return try {
            requireUserId()
            val term = item.term.trim().take(80)
            val termHindi = item.termHindi.trim().take(80)
            val meaning = item.meaning.trim().take(300)
            require(term.isNotEmpty() && meaning.isNotEmpty()) {
                "Term and meaning are required."
            }
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "term" to term,
                        "termHindi" to termHindi,
                        "meaning" to meaning,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "term" to term,
                        "termHindi" to termHindi,
                        "meaning" to meaning,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(collection: String, documentId: String): Result<Unit> {
        val path = "$collection/$documentId"
        return try {
            requireUserId()
            require(documentId.isNotBlank()) { "Document ID cannot be blank" }
            db.collection(collection).document(documentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedAllDefaultsToFirestore(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            SeedData.defaultSuvichars.forEach { s ->
                val ref = db.collection("suvichars").document(s.id)
                batch.set(
                    ref,
                    mapOf(
                        "quoteHindi" to s.quoteHindi,
                        "quoteEnglish" to s.quoteEnglish,
                        "author" to s.author,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultLessons.forEach { l ->
                val ref = db.collection("lessons").document(l.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to l.title,
                        "titleHindi" to l.titleHindi,
                        "category" to l.category,
                        "summary" to l.summary,
                        "content" to l.content,
                        "keyTakeaway" to l.keyTakeaway,
                        "readMinutes" to l.readMinutes,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultBhajans.forEach { b ->
                val ref = db.collection("bhajans").document(b.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to b.title,
                        "titleHindi" to b.titleHindi,
                        "artist" to b.artist,
                        "durationSeconds" to b.durationSeconds,
                        "lyrics" to b.lyrics,
                        "audioUrl" to b.audioUrl,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultReels.forEach { r ->
                val ref = db.collection("reels").document(r.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to r.title,
                        "quoteHindi" to r.quoteHindi,
                        "caption" to r.caption,
                        "author" to r.author,
                        "category" to r.category,
                        "themeIndex" to r.themeIndex,
                        "videoUrl" to r.videoUrl,
                        "baseLikes" to r.baseLikes,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultQuizQuestions.forEach { q ->
                val ref = db.collection("quizQuestions").document(q.id)
                batch.set(
                    ref,
                    mapOf(
                        "question" to q.question,
                        "questionHindi" to q.questionHindi,
                        "options" to q.options,
                        "correctIndex" to q.correctIndex,
                        "explanation" to q.explanation,
                        "category" to q.category,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            SeedData.defaultTambolaTerms.forEach { t ->
                val ref = db.collection("tambolaTerms").document(t.id)
                batch.set(
                    ref,
                    mapOf(
                        "term" to t.term,
                        "termHindi" to t.termHindi,
                        "meaning" to t.meaning,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_batch")
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
