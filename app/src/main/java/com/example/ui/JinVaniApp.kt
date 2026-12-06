package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AuthManager
import com.example.data.JinVaniRepository
import com.example.data.MainTab
import com.example.data.PathshalaLesson
import com.example.data.UiState
import com.example.ui.components.JinVaniBottomBar
import com.example.ui.components.JinVaniNavigationRail
import com.example.ui.components.JinVaniTopBar
import com.example.ui.screens.AdminAccessDeniedScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BhaktiScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapMalaScreen
import com.example.ui.screens.PathshalaScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TambolaScreen
import com.example.ui.theme.CreamBackground
import com.example.util.SpiritualAudioHelper
import com.example.viewmodel.JinVaniViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class OverlayScreen {
    NONE,
    SETTINGS,
    ADMIN
}

@Composable
fun JinVaniAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by AuthManager.authStateFlow(auth)
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var requestedAdminRoute by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            pendingAdminRoute = requestedAdminRoute,
            onAuthSuccess = { openAdmin ->
                requestedAdminRoute = openAdmin
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedJinVaniShell(
                user = user,
                startAtAdminRoute = requestedAdminRoute,
                onConsumedAdminRoute = { requestedAdminRoute = false },
                onSwitchToAdminSignIn = { requestedAdminRoute = true }
            )
        }
    }
}

@Composable
private fun AuthenticatedJinVaniShell(
    user: FirebaseUser,
    startAtAdminRoute: Boolean,
    onConsumedAdminRoute: () -> Unit,
    onSwitchToAdminSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val audioHelper = remember(context) { SpiritualAudioHelper(context) }

    DisposableEffect(audioHelper) {
        onDispose { audioHelper.release() }
    }

    val viewModel: JinVaniViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = JinVaniRepository(db)
                JinVaniViewModel(
                    repository = repo,
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: "Jain Seeker"
                )
            }
        }
    )

    val suvicharsState by viewModel.suvicharsState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val bhajansState by viewModel.bhajansState.collectAsStateWithLifecycle()
    val reelsState by viewModel.reelsState.collectAsStateWithLifecycle()
    val quizBankState by viewModel.quizBankState.collectAsStateWithLifecycle()
    val tambolaPoolState by viewModel.tambolaPoolState.collectAsStateWithLifecycle()
    val progress by viewModel.userProgress.collectAsStateWithLifecycle()
    val likedReelIds by viewModel.likedReelIds.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val tambolaState by viewModel.tambolaState.collectAsStateWithLifecycle()

    val effectiveSuvichars = viewModel.effectiveSuvichars(suvicharsState)
    val effectiveLessons = viewModel.effectiveLessons(lessonsState)
    val effectiveBhajans = viewModel.effectiveBhajans(bhajansState)
    val effectiveReels = viewModel.effectiveReels(reelsState)
    val effectiveQuizBank = viewModel.effectiveQuizBank(quizBankState)
    val effectiveTambolaPool = viewModel.effectiveTambolaPool(tambolaPoolState)

    val cloudSuvichars = (suvicharsState as? UiState.Success)?.data.orEmpty()
    val cloudLessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val cloudBhajans = (bhajansState as? UiState.Success)?.data.orEmpty()
    val cloudReels = (reelsState as? UiState.Success)?.data.orEmpty()
    val cloudQuiz = (quizBankState as? UiState.Success)?.data.orEmpty()
    val cloudTambola = (tambolaPoolState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var overlayScreen by remember {
        mutableStateOf(if (startAtAdminRoute) OverlayScreen.ADMIN else OverlayScreen.NONE)
    }
    var selectedLesson by remember { mutableStateOf<PathshalaLesson?>(null) }

    LaunchedEffect(startAtAdminRoute) {
        if (startAtAdminRoute) {
            overlayScreen = OverlayScreen.ADMIN
            onConsumedAdminRoute()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            containerColor = CreamBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                JinVaniTopBar(
                    onBrandClick = {
                        overlayScreen = OverlayScreen.NONE
                        selectedLesson = null
                        activeTab = MainTab.HOME
                    },
                    onSettingsClick = {
                        overlayScreen = if (overlayScreen == OverlayScreen.SETTINGS) {
                            OverlayScreen.NONE
                        } else {
                            OverlayScreen.SETTINGS
                        }
                    }
                )
            },
            bottomBar = {
                if (!isExpanded && overlayScreen == OverlayScreen.NONE) {
                    JinVaniBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { tab ->
                            selectedLesson = null
                            activeTab = tab
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && overlayScreen == OverlayScreen.NONE) {
                    JinVaniNavigationRail(
                        activeTab = activeTab,
                        onSelectTab = { tab ->
                            selectedLesson = null
                            activeTab = tab
                        },
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                    ) {
                        when (overlayScreen) {
                            OverlayScreen.SETTINGS -> {
                                SettingsScreen(
                                    displayName = user.displayName ?: "Jain Seeker",
                                    email = user.email ?: "",
                                    userRole = userRole,
                                    isAdmin = isAdmin,
                                    progress = progress,
                                    onBack = { overlayScreen = OverlayScreen.NONE },
                                    onToggleSound = viewModel::toggleSound,
                                    onToggleVibrate = viewModel::toggleVibrate,
                                    onOpenAdminDashboard = { overlayScreen = OverlayScreen.ADMIN },
                                    onSignOut = {
                                        viewModel.stopAutoCall()
                                        audioHelper.stopSpeaking()
                                        AuthManager.signOut(credentialManager, scope)
                                    }
                                )
                            }

                            OverlayScreen.ADMIN -> {
                                if (isAdmin) {
                                    AdminDashboardScreen(
                                        suvichars = cloudSuvichars,
                                        lessons = cloudLessons,
                                        bhajans = cloudBhajans,
                                        reels = cloudReels,
                                        quizQuestions = cloudQuiz,
                                        tambolaTerms = cloudTambola,
                                        onBack = { overlayScreen = OverlayScreen.SETTINGS },
                                        onSeedAll = viewModel::adminSeedDefaultContent,
                                        onSaveSuvichar = viewModel::adminSaveSuvichar,
                                        onSaveLesson = viewModel::adminSaveLesson,
                                        onSaveBhajan = viewModel::adminSaveBhajan,
                                        onSaveReel = viewModel::adminSaveReel,
                                        onSaveQuiz = viewModel::adminSaveQuizQuestion,
                                        onSaveTambola = viewModel::adminSaveTambolaTerm,
                                        onDelete = viewModel::adminDeleteItem
                                    )
                                } else {
                                    AdminAccessDeniedScreen(
                                        signedInEmail = user.email ?: "",
                                        userRole = userRole,
                                        onBack = { overlayScreen = OverlayScreen.NONE },
                                        onSwitchAccount = {
                                            viewModel.stopAutoCall()
                                            audioHelper.stopSpeaking()
                                            onSwitchToAdminSignIn()
                                            AuthManager.signOut(credentialManager, scope)
                                        }
                                    )
                                }
                            }

                            OverlayScreen.NONE -> {
                                Crossfade(
                                    targetState = activeTab,
                                    animationSpec = tween(220),
                                    label = "tab_transition"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.HOME -> HomeScreen(
                                            suvichars = effectiveSuvichars,
                                            audioHelper = audioHelper,
                                            onNavigateTab = { target ->
                                                selectedLesson = null
                                                activeTab = target
                                            }
                                        )

                                        MainTab.JAP_MALA -> JapMalaScreen(
                                            progress = progress,
                                            audioHelper = audioHelper,
                                            onBeadTapped = viewModel::incrementJapBead,
                                            onSelectMantra = viewModel::selectMantra,
                                            onToggleSound = viewModel::toggleSound,
                                            onToggleVibrate = viewModel::toggleVibrate,
                                            onResetCount = viewModel::resetJapCount
                                        )

                                        MainTab.PATHSHALA -> PathshalaScreen(
                                            lessons = effectiveLessons,
                                            completedLessonIds = progress.completedLessonIds,
                                            selectedLesson = selectedLesson,
                                            audioHelper = audioHelper,
                                            onOpenLesson = { selectedLesson = it },
                                            onCloseLesson = { selectedLesson = null },
                                            onToggleLessonCompleted = viewModel::toggleLessonCompleted
                                        )

                                        MainTab.BHAKTI -> BhaktiScreen(
                                            bhajans = effectiveBhajans,
                                            audioHelper = audioHelper
                                        )

                                        MainTab.REELS -> ReelsScreen(
                                            reels = effectiveReels,
                                            likedReelIds = likedReelIds,
                                            audioHelper = audioHelper,
                                            onToggleLike = viewModel::toggleReelLike
                                        )

                                        MainTab.QUIZ -> QuizScreen(
                                            quizState = quizState,
                                            streakCount = progress.quizStreak,
                                            onSelectOption = viewModel::selectQuizAnswer,
                                            onNextQuestion = viewModel::advanceQuizQuestion,
                                            onStartPracticeRound = {
                                                viewModel.initDailyQuiz(effectiveQuizBank, practiceMode = true)
                                            },
                                            onRestartDailyQuiz = {
                                                viewModel.initDailyQuiz(effectiveQuizBank, practiceMode = false)
                                            }
                                        )

                                        MainTab.TAMBOLA -> TambolaScreen(
                                            state = tambolaState,
                                            audioHelper = audioHelper,
                                            onNextCall = viewModel::callNextTambolaTerm,
                                            onToggleAuto = viewModel::toggleTambolaAutoCall,
                                            onToggleVoice = viewModel::toggleTambolaVoice,
                                            onTapCell = viewModel::tapTambolaCell,
                                            onNewGame = { viewModel.initDailyTambola(effectiveTambolaPool) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
