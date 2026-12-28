package com.boulderingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.boulderingapp.domain.repository.AuthRepository
import com.boulderingapp.domain.repository.AuthResult
import com.boulderingapp.ui.screens.auth.ForgotPasswordScreen
import com.boulderingapp.ui.screens.auth.LoginScreen
import com.boulderingapp.ui.screens.auth.RegisterScreen
import com.boulderingapp.ui.screens.auth.ResetPasswordScreen
import com.boulderingapp.ui.screens.auth.StartingScreen
import com.boulderingapp.ui.screens.home.HomeScreen
import com.boulderingapp.ui.screens.home.HomeViewModel
import com.boulderingapp.ui.screens.profile.ChangeEmailState
import com.boulderingapp.ui.screens.profile.ChangePasswordState
import com.boulderingapp.ui.screens.profile.EditProfileDialog
import com.boulderingapp.ui.screens.profile.ProfileScreen
import com.boulderingapp.ui.screens.profile.ProfileViewModel
import com.boulderingapp.ui.screens.profile.SettingsState
import com.boulderingapp.ui.screens.training.current.CurrentTrainingScreen
import com.boulderingapp.ui.screens.training.current.CurrentTrainingViewModel
import com.boulderingapp.ui.screens.training.current.toActions
import com.boulderingapp.ui.screens.training.history.HistoryTrainingsScreen
import com.boulderingapp.ui.screens.training.history.HistoryTrainingsViewModel
import com.boulderingapp.ui.screens.training.history.TrainingDetailsScreen
import com.boulderingapp.ui.screens.training.history.TrainingDetailsViewModel
import com.boulderingapp.ui.screens.training.plans.PlanEditorScreen
import com.boulderingapp.ui.screens.training.plans.PlanEditorViewModel
import com.boulderingapp.ui.screens.training.plans.StartWorkoutScreen
import com.boulderingapp.ui.screens.training.plans.TrainingPlansViewModel
import com.boulderingapp.ui.screens.training.plans.toActions
import kotlinx.coroutines.launch

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String,
    hasActiveTraining: Boolean,
    authRepository: AuthRepository,
    settingsState: SettingsState,
    changePasswordState: ChangePasswordState,
    changeEmailState: ChangeEmailState,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var resetPasswordEmail by remember { mutableStateOf<String?>(null) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Starting.route) {
            StartingScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Login.route) {
            var authError by remember { mutableStateOf<String?>(null) }
            LoginScreen(
                externalError = authError,
                onClearExternalError = { authError = null },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onNavigateToStart = { navController.navigate(Screen.Starting.route) },
                onLoginClick = { email, password ->
                    coroutineScope.launch {
                        when (val result = authRepository.login(email, password)) {
                            is AuthResult.Success -> {
                                authError = null
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Starting.route) { inclusive = true }
                                }
                            }

                            is AuthResult.Error -> authError = result.message
                        }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            var authError by remember { mutableStateOf<String?>(null) }
            RegisterScreen(
                externalError = authError,
                onClearExternalError = { authError = null },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToStart = { navController.navigate(Screen.Starting.route) },
                onRegisterClick = { email, password ->
                    coroutineScope.launch {
                        when (val result = authRepository.register(email, password)) {
                            is AuthResult.Success -> {
                                authError = null
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Starting.route) { inclusive = true }
                                }
                            }

                            is AuthResult.Error -> authError = result.message
                        }
                    }
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() },
                onSendCodeClick = { email ->
                    resetPasswordEmail = email.trim()
                },
                onNavigateToResetPassword = { navController.navigate(Screen.ResetPassword.route) }
            )
        }

        composable(Screen.ResetPassword.route) {
            var authError by remember { mutableStateOf<String?>(null) }
            ResetPasswordScreen(
                externalError = authError,
                onClearExternalError = { authError = null },
                onNavigateBack = { navController.popBackStack() },
                onResetPasswordClick = { newPassword ->
                    val targetEmail = resetPasswordEmail
                    if (targetEmail.isNullOrBlank()) {
                        authError = "Please request a reset code first"
                        return@ResetPasswordScreen
                    }
                    coroutineScope.launch {
                        when (val result = authRepository.resetPassword(targetEmail, newPassword)) {
                            is AuthResult.Success -> {
                                authError = null
                                resetPasswordEmail = null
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

                            is AuthResult.Error -> authError = result.message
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
                onLastWorkoutClick = { sessionId ->
                    navController.navigate(Screen.TrainingDetails.createRoute(sessionId))
                },
                onStartPlanClick = { plan ->
                    viewModel.onStartScheduledPlan(plan)
                    onNavigateToTab(Screen.CurrentTraining.route)
                },
                onOpenStartWorkoutClick = {
                    onNavigateToTab(Screen.CurrentTraining.route)
                },
                onContinueWorkoutClick = {
                    onNavigateToTab(Screen.CurrentTraining.route)
                },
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
                actions = viewModel.toActions(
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
                onBwRangeSelected = viewModel::onBwRangeSelected,
                onBodyWeightLogged = viewModel::onBodyWeightSaved,
                onMonthChanged = viewModel::onMonthChanged,
                onDateSelected = viewModel::onDateSelected,
                onEditProfileClick = { showEditProfile = true },
                onSettingsClick = settingsState::open
            )

            if (showEditProfile) {
                EditProfileDialog(
                    currentName = uiState.username,
                    email = uiState.email,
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

                CurrentTrainingScreen(
                    uiState = uiState,
                    actions = viewModel.toActions(
                        onCloseClick = { onNavigateToTab(Screen.Home.route) },
                        onFinishClick = viewModel::onOpenFinishDialog,
                        onTrainingSaved = { onNavigateToTab(Screen.HistoryTrainings.route) }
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
                    },
                    onSettingsClick = settingsState::open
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
                actions = viewModel.toActions(
                    onBackClick = { navController.popBackStack() }
                )
            )
        }
    }
}
