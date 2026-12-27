package com.boulderingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.components.AppBottomNavBar
import com.boulderingapp.ui.screens.auth.ForgotPasswordScreen
import com.boulderingapp.ui.screens.auth.LoginScreen
import com.boulderingapp.ui.screens.auth.RegisterScreen
import com.boulderingapp.ui.screens.auth.ResetPasswordScreen
import com.boulderingapp.ui.screens.auth.StartingScreen
import com.boulderingapp.ui.screens.home.HomeScreen
import com.boulderingapp.ui.screens.home.HomeViewModel
import com.boulderingapp.ui.screens.profile.ChangeEmailHost
import com.boulderingapp.ui.screens.profile.ChangePasswordHost
import com.boulderingapp.ui.screens.profile.EditProfileDialog
import com.boulderingapp.ui.screens.profile.ProfileScreen
import com.boulderingapp.ui.screens.profile.ProfileViewModel
import com.boulderingapp.ui.screens.profile.SettingsHost
import com.boulderingapp.ui.screens.profile.rememberChangeEmailState
import com.boulderingapp.ui.screens.profile.rememberChangePasswordState
import com.boulderingapp.ui.screens.profile.rememberSettingsState
import com.boulderingapp.ui.screens.training.current.CurrentTrainingActions
import com.boulderingapp.ui.screens.training.current.CurrentTrainingScreen
import com.boulderingapp.ui.screens.training.current.CurrentTrainingViewModel
import com.boulderingapp.ui.screens.training.current.ExerciseActions
import com.boulderingapp.ui.screens.training.current.FinishActions
import com.boulderingapp.ui.screens.training.current.HangboardActions
import com.boulderingapp.ui.screens.training.current.RouteActions
import com.boulderingapp.ui.screens.training.current.SectionActions
import com.boulderingapp.ui.screens.training.history.HistoryTrainingsScreen
import com.boulderingapp.ui.screens.training.history.HistoryTrainingsViewModel
import com.boulderingapp.ui.screens.training.history.TrainingDetailsScreen
import com.boulderingapp.ui.screens.training.history.TrainingDetailsViewModel
import com.boulderingapp.ui.screens.training.plans.PlanEditorActions
import com.boulderingapp.ui.screens.training.plans.PlanEditorScreen
import com.boulderingapp.ui.screens.training.plans.PlanEditorViewModel
import com.boulderingapp.ui.screens.training.plans.StartWorkoutScreen
import com.boulderingapp.ui.screens.training.plans.TrainingPlansViewModel
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.LocalScreenAnimationsEnabled
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var trainingRepository: TrainingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val settingsState = rememberSettingsState()
            val changePasswordState = rememberChangePasswordState()
            val changeEmailState = rememberChangeEmailState()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val activeSession by remember {
                trainingRepository.getActiveSession()
            }.collectAsState(initial = null)
            val hasActiveTraining = activeSession != null && activeSession?.isFinished == false
            val showBottomBar = currentRoute in Screen.bottomNavRoutes ||
                (currentRoute == Screen.CurrentTraining.route && !hasActiveTraining)
            val isFullScreenOverlayOpen = changePasswordState.isVisible || changeEmailState.isVisible
            val navigateToTab: (String) -> Unit = { targetRoute ->
                if (currentRoute != targetRoute) {
                    navController.navigate(targetRoute) {
                        popUpTo(navController.graph.id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

            BoulderingAppTheme(
                darkTheme = settingsState.isDarkTheme,
                backgroundAnimationFps = settingsState.animationFps
            ) {
                CompositionLocalProvider(
                    LocalScreenAnimationsEnabled provides !isFullScreenOverlayOpen
                ) {
                    Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0),
                    bottomBar = {
                        if (showBottomBar) {
                            AppBottomNavBar(
                                currentRoute = currentRoute,
                                hasActiveTraining = hasActiveTraining,
                                onNavigate = navigateToTab
                            )
                        }
                    }
                ) { innerPadding ->
                    val navModifier = if (showBottomBar) {
                        Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(WindowInsets.navigationBars)
                    } else {
                        Modifier.padding(innerPadding)
                    }

                    NavHost(
                        navController = navController,
                        // TODO: Docelowo ustaw Screen.Starting.route, gdy użytkownik nie jest zalogowany
                        startDestination = Screen.Home.route,
                        modifier = navModifier
                    ) {

                        composable(Screen.Starting.route) {
                            StartingScreen(
                                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                            )
                        }

                        composable(Screen.Login.route) {
                            LoginScreen(
                                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                                onNavigateToStart = { navController.navigate(Screen.Starting.route) },
                                onLoginClick = { email, password ->
                                    // TODO: Tutaj w przyszłości podepniesz FirebaseAuth.signInWithEmailAndPassword(email, password)
                                    // Po przejściu walidacji z LoginScreen na razie przenosimy od razu na profil:
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Starting.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Screen.Register.route) {
                            RegisterScreen(
                                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                                onNavigateToStart = { navController.navigate(Screen.Starting.route) }
                            )
                        }

                        composable(Screen.ForgotPassword.route) {
                            ForgotPasswordScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onSendCodeClick = { email -> },
                                onNavigateToResetPassword = { navController.navigate(Screen.ResetPassword.route) }
                            )
                        }

                        composable(Screen.ResetPassword.route) {
                            ResetPasswordScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onResetPasswordClick = { newPassword ->
                                    // TODO: Zaktualizować hasło w backendzie / FirebaseAuth
                                    changePasswordState.showSuccessBanner()
                                    val poppedToLogin = navController.popBackStack(
                                        route = Screen.Login.route,
                                        inclusive = false
                                    )
                                    if (!poppedToLogin) {
                                        navController.navigate(Screen.Login.route) {
                                            popUpTo(Screen.Starting.route) { inclusive = false }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Screen.Home.route) {
                            val viewModel: HomeViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()

                            HomeScreen(
                                uiState = uiState,
                                onGoToWorkoutClick = { navigateToTab(Screen.CurrentTraining.route) },
                                onMonthChanged = viewModel::onMonthChanged,
                                onDateSelected = viewModel::onDateSelected,
                                onSettingsClick = settingsState::open
                            )
                        }

                        composable(Screen.HistoryTrainings.route) {
                            val viewModel: HistoryTrainingsViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()

                            HistoryTrainingsScreen(
                                uiState = uiState,
                                onFilterSelected = viewModel::onFilterSelected,
                                onSessionClick = { sessionId ->
                                    navController.navigate(Screen.TrainingDetails.createRoute(sessionId))
                                },
                                onSettingsClick = settingsState::open
                            )
                        }

                        composable(
                            route = Screen.TrainingDetails.route,
                            arguments = listOf(
                                navArgument(Screen.TrainingDetails.ARG_SESSION_ID) {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            val viewModel: TrainingDetailsViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()

                            LaunchedEffect(uiState.isDeleted) {
                                if (uiState.isDeleted) {
                                    navController.popBackStack()
                                }
                            }

                            TrainingDetailsScreen(
                                uiState = uiState,
                                onBackClick = { navController.popBackStack() },
                                onOpenMediaViewer = viewModel::onOpenMediaViewer,
                                onDismissMediaViewer = viewModel::onDismissMediaViewer,
                                onRequestEdit = viewModel::onRequestEdit,
                                onDismissEdit = viewModel::onDismissEdit,
                                onConfirmEdit = { sessionId ->
                                    navController.navigate(Screen.EditHistoryTraining.createRoute(sessionId))
                                },
                                onRequestDelete = viewModel::onRequestDelete,
                                onDismissDelete = viewModel::onDismissDelete,
                                onConfirmDelete = viewModel::onConfirmDelete
                            )
                        }

                        composable(
                            route = Screen.EditHistoryTraining.route,
                            arguments = listOf(
                                navArgument(Screen.EditHistoryTraining.ARG_SESSION_ID) {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            val viewModel: CurrentTrainingViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()

                            LaunchedEffect(uiState.isTrainingClosed) {
                                if (uiState.isTrainingClosed) {
                                    navController.popBackStack()
                                }
                            }

                            CurrentTrainingScreen(
                                uiState = uiState,
                                actions = buildCurrentTrainingActions(
                                    viewModel = viewModel,
                                    onCloseClick = { navController.popBackStack() },
                                    onFinishClick = viewModel::onSaveHistoryChanges
                                )
                            )
                        }

                        composable(Screen.Profile.route) {
                            val viewModel: ProfileViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()
                            var showEditProfile by remember { mutableStateOf(false) }

                            ProfileScreen(
                                uiState = uiState,
                                onPeriodSelected = viewModel::onPeriodSelected,
                                onMonthChanged = viewModel::onMonthChanged,
                                onDateSelected = viewModel::onDateSelected,
                                onEditProfileClick = { showEditProfile = true },
                                onSettingsClick = settingsState::open
                            )

                            if (showEditProfile) {
                                EditProfileDialog(
                                    currentName = uiState.username,
                                    avatarUrl = uiState.avatarUrl,
                                    bodyWeightKg = uiState.bodyWeightKg,
                                    onDismiss = { showEditProfile = false },
                                    onAvatarSelected = viewModel::onAvatarSelected,
                                    onResetAvatarClick = viewModel::onAvatarReset,
                                    onNameSaved = viewModel::onUsernameChanged,
                                    onBodyWeightSaved = viewModel::onBodyWeightSaved,
                                    onChangeEmailClick = changeEmailState::open,
                                    onChangePasswordClick = changePasswordState::open
                                )
                            }
                        }

                        composable(Screen.CurrentTraining.route) {
                            if (hasActiveTraining) {
                                val viewModel: CurrentTrainingViewModel = hiltViewModel()
                                val uiState by viewModel.uiState.collectAsState()

                                LaunchedEffect(uiState.isTrainingClosed) {
                                    if (uiState.isTrainingClosed) {
                                        navController.navigate(Screen.HistoryTrainings.route) {
                                            popUpTo(Screen.CurrentTraining.route) { inclusive = true }
                                        }
                                    }
                                }

                                CurrentTrainingScreen(
                                    uiState = uiState,
                                    actions = buildCurrentTrainingActions(
                                        viewModel = viewModel,
                                        onCloseClick = { navigateToTab(Screen.HistoryTrainings.route) },
                                        onFinishClick = viewModel::onOpenFinishDialog
                                    )
                                )
                            } else {
                                val plansViewModel: TrainingPlansViewModel = hiltViewModel()
                                val plansUiState by plansViewModel.uiState.collectAsState()

                                StartWorkoutScreen(
                                    uiState = plansUiState,
                                    onStartEmptyWorkout = plansViewModel::onStartEmptyWorkout,
                                    onStartFromPlan = plansViewModel::onStartFromPlan,
                                    onCreatePlanClick = {
                                        navController.navigate(Screen.PlanEditor.createRoute())
                                    },
                                    onEditPlanClick = { plan ->
                                        navController.navigate(Screen.PlanEditor.createRoute(plan.id))
                                    }
                                )
                            }
                        }

                        composable(
                            route = Screen.PlanEditor.route,
                            arguments = listOf(
                                navArgument(Screen.PlanEditor.ARG_PLAN_ID) {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) {
                            val viewModel: PlanEditorViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()

                            LaunchedEffect(uiState.isFinished) {
                                if (uiState.isFinished) {
                                    navController.popBackStack()
                                }
                            }

                            PlanEditorScreen(
                                uiState = uiState,
                                actions = buildPlanEditorActions(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            )
                        }
                    }
                    }
                }

                SettingsHost(
                    state = settingsState,
                    onChangePasswordClick = changePasswordState::open,
                    onLogout = {
                        navController.navigate(Screen.Starting.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )

                ChangePasswordHost(
                    state = changePasswordState,
                    onPasswordChanged = { oldPassword, newPassword ->
                        // TODO: Zweryfikować oldPassword i zaktualizować hasło w backendzie / FirebaseAuth
                    }
                )

                ChangeEmailHost(
                    state = changeEmailState,
                    onEmailChanged = { newEmail, currentPassword ->
                        // TODO: Zweryfikować currentPassword i zaktualizować email w backendzie / FirebaseAuth
                    }
                )
            }
        }
    }

    private fun buildCurrentTrainingActions(
        viewModel: CurrentTrainingViewModel,
        onCloseClick: () -> Unit,
        onFinishClick: () -> Unit
    ): CurrentTrainingActions = CurrentTrainingActions(
        onCloseClick = onCloseClick,
        onAddSectionClick = viewModel::onOpenAddSectionDialog,
        onSelectSectionPreset = viewModel::onAddSectionPreset,
        onDismissAddSectionDialog = viewModel::onDismissAddSectionDialog,
        onFinishClick = onFinishClick,
        onConfirmPinNote = viewModel::onConfirmPinNote,
        onDismissPinNoteDialog = viewModel::onDismissPinNoteDialog,
        sections = SectionActions(
            onToggleEditing = viewModel::onToggleSectionEditing,
            onTitleChange = viewModel::onSectionTitleChange,
            onNoteChange = viewModel::onSectionNoteChange,
            onClearNote = viewModel::onClearSectionNote,
            onRequestPinNote = viewModel::onRequestPinSectionNote,
            onRequestDelete = viewModel::onRequestDeleteSection,
            onConfirmDelete = viewModel::onConfirmDeleteSection,
            onDismissDelete = viewModel::onDismissDeleteSection
        ),
        exercises = ExerciseActions(
            onToggleEditing = viewModel::onToggleExerciseEditing,
            onNameChange = viewModel::onExerciseNameChange,
            onMetricTypeChange = viewModel::onExerciseMetricTypeChange,
            onUsesBodyWeightChange = viewModel::onExerciseUsesBodyWeightChange,
            onNoteChange = viewModel::onExerciseNoteChange,
            onClearNote = viewModel::onClearExerciseNote,
            onRequestPinNote = viewModel::onRequestPinExerciseNote,
            onAddSeries = viewModel::onAddSeries,
            onSeriesChange = viewModel::onSeriesChange,
            onDeleteSeries = viewModel::onDeleteSeries,
            onDeleteExercise = viewModel::onDeleteExercise,
            onAddExercise = viewModel::onAddExercise
        ),
        hangboard = HangboardActions(
            onToggleEditing = viewModel::onToggleHangboardEditing,
            onNameChange = viewModel::onHangboardNameChange,
            onHandChange = viewModel::onHangboardHandChange,
            onGripTypeChange = viewModel::onHangboardGripTypeChange,
            onToggleFinger = viewModel::onHangboardToggleFinger,
            onEdgeWidthChange = viewModel::onHangboardEdgeWidthChange,
            onSlopeAngleChange = viewModel::onHangboardSlopeAngleChange,
            onMetricTypeChange = viewModel::onHangboardMetricTypeChange,
            onNoteChange = viewModel::onHangboardNoteChange,
            onClearNote = viewModel::onClearHangboardNote,
            onRequestPinNote = viewModel::onRequestPinHangboardNote,
            onAddSeries = viewModel::onAddHangboardSeries,
            onSeriesChange = viewModel::onHangboardSeriesChange,
            onDeleteSeries = viewModel::onDeleteHangboardSeries,
            onDeleteExercise = viewModel::onDeleteHangboardExercise,
            onAddExercise = viewModel::onAddHangboardExercise
        ),
        routes = RouteActions(
            onToggleExpanded = viewModel::onToggleRouteExpanded,
            onGradeClick = viewModel::onOpenGradePicker,
            onGradeSelected = viewModel::onConfirmGrade,
            onDismissGradePicker = viewModel::onDismissGradePicker,
            onSendTypeChange = viewModel::onChangeSendType,
            onAttemptsChange = viewModel::onChangeAttempts,
            onRemoveTag = viewModel::onRemoveTag,
            onAddTagClick = viewModel::onOpenTagPicker,
            onTagsSelected = viewModel::onConfirmTags,
            onDismissTagPicker = viewModel::onDismissTagPicker,
            onNoteChange = viewModel::onRouteNoteChange,
            onClearNote = viewModel::onClearRouteNote,
            onAddMediaClick = viewModel::onOpenAddMediaDialog,
            onMediaAdded = viewModel::onConfirmAddMedia,
            onDismissAddMediaDialog = viewModel::onDismissAddMediaDialog,
            onOpenMediaViewer = viewModel::onOpenMediaViewer,
            onDismissMediaViewer = viewModel::onDismissMediaViewer,
            onRemoveMedia = viewModel::onRemoveMedia,
            onDeleteRoute = viewModel::onDeleteRoute,
            onAddRoute = viewModel::onAddRoute
        ),
        finish = FinishActions(
            onContinue = viewModel::onContinueTraining,
            onRequestDiscard = viewModel::onRequestDiscardTraining,
            onConfirmDiscard = viewModel::onConfirmDiscardTraining,
            onDismissDiscard = viewModel::onDismissDiscardTraining,
            onSaveAndUpdatePlan = viewModel::onSaveTrainingAndUpdatePlan,
            onSaveAndCreateNewPlan = viewModel::onSaveTrainingAndCreateNewPlan,
            onSaveWithoutChangingPlan = viewModel::onSaveTrainingWithoutChangingPlan
        )
    )

    private fun buildPlanEditorActions(
        viewModel: PlanEditorViewModel,
        onBackClick: () -> Unit
    ): PlanEditorActions = PlanEditorActions(
        onBackClick = onBackClick,
        onNameChange = viewModel::onNameChange,
        onToggleDay = viewModel::onToggleDay,
        onAddSectionClick = viewModel::onOpenAddSectionDialog,
        onSelectSectionPreset = viewModel::onAddSectionPreset,
        onDismissAddSectionDialog = viewModel::onDismissAddSectionDialog,
        onSavePlanClick = viewModel::onSavePlan,
        onRequestDeletePlan = viewModel::onRequestDeletePlan,
        onDismissDeletePlan = viewModel::onDismissDeletePlan,
        onConfirmDeletePlan = viewModel::onConfirmDeletePlan,
        sections = SectionActions(
            onToggleEditing = viewModel::onToggleSectionEditing,
            onTitleChange = viewModel::onSectionTitleChange,
            onNoteChange = viewModel::onSectionNoteChange,
            onClearNote = viewModel::onClearSectionNote,
            onRequestDelete = viewModel::onRequestDeleteSection,
            onConfirmDelete = viewModel::onConfirmDeleteSection,
            onDismissDelete = viewModel::onDismissDeleteSection
        ),
        exercises = ExerciseActions(
            onToggleEditing = viewModel::onToggleExerciseEditing,
            onNameChange = viewModel::onExerciseNameChange,
            onMetricTypeChange = viewModel::onExerciseMetricTypeChange,
            onUsesBodyWeightChange = viewModel::onExerciseUsesBodyWeightChange,
            onNoteChange = viewModel::onExerciseNoteChange,
            onClearNote = viewModel::onClearExerciseNote,
            onAddSeries = viewModel::onAddSeries,
            onSeriesChange = viewModel::onSeriesChange,
            onDeleteSeries = viewModel::onDeleteSeries,
            onDeleteExercise = viewModel::onDeleteExercise,
            onAddExercise = viewModel::onAddExercise
        ),
        hangboard = HangboardActions(
            onToggleEditing = viewModel::onToggleHangboardEditing,
            onNameChange = viewModel::onHangboardNameChange,
            onHandChange = viewModel::onHangboardHandChange,
            onGripTypeChange = viewModel::onHangboardGripTypeChange,
            onToggleFinger = viewModel::onHangboardToggleFinger,
            onEdgeWidthChange = viewModel::onHangboardEdgeWidthChange,
            onSlopeAngleChange = viewModel::onHangboardSlopeAngleChange,
            onMetricTypeChange = viewModel::onHangboardMetricTypeChange,
            onNoteChange = viewModel::onHangboardNoteChange,
            onClearNote = viewModel::onClearHangboardNote,
            onAddSeries = viewModel::onAddHangboardSeries,
            onSeriesChange = viewModel::onHangboardSeriesChange,
            onDeleteSeries = viewModel::onDeleteHangboardSeries,
            onDeleteExercise = viewModel::onDeleteHangboardExercise,
            onAddExercise = viewModel::onAddHangboardExercise
        )
    )
}
