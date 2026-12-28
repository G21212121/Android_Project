package com.boulderingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.boulderingapp.domain.repository.AuthRepository
import com.boulderingapp.domain.repository.ProfileRepository
import com.boulderingapp.domain.repository.TrainingRepository
import com.boulderingapp.navigation.AppNavGraph
import com.boulderingapp.navigation.Screen
import com.boulderingapp.ui.components.AppBottomNavBar
import com.boulderingapp.ui.screens.profile.ChangeEmailHost
import com.boulderingapp.ui.screens.profile.ChangePasswordHost
import com.boulderingapp.ui.screens.profile.SettingsHost
import com.boulderingapp.ui.screens.profile.rememberChangeEmailState
import com.boulderingapp.ui.screens.profile.rememberChangePasswordState
import com.boulderingapp.ui.screens.profile.rememberSettingsState
import com.boulderingapp.ui.theme.BackgroundAnimationFps
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import com.boulderingapp.ui.theme.LocalScreenAnimationsEnabled
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var trainingRepository: TrainingRepository

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var profileRepository: ProfileRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val coroutineScope = rememberCoroutineScope()
            val settingsState = rememberSettingsState()
            val changePasswordState = rememberChangePasswordState()
            val changeEmailState = rememberChangeEmailState()
            var startDestination by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                authRepository.ensureInitialized()
                val initialUserId = authRepository.observeActiveUserId().first()
                startDestination = if (initialUserId != null) {
                    Screen.Home.route
                } else {
                    Screen.Starting.route
                }
            }

            val activeUserId by remember {
                authRepository.observeActiveUserId()
            }.collectAsState(initial = null)
            val userProfile by remember {
                profileRepository.getUserProfile()
            }.collectAsState(initial = null)

            LaunchedEffect(activeUserId, userProfile?.isDarkTheme, userProfile?.animationFps) {
                val profile = userProfile
                if (activeUserId != null && profile != null) {
                    settingsState.applyPersisted(
                        isDarkTheme = profile.isDarkTheme,
                        animationFps = BackgroundAnimationFps.fromFps(profile.animationFps)
                    )
                }
            }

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
                val resolvedStartDestination = startDestination
                if (resolvedStartDestination == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BoulderingTheme.colors.wave.background)
                    )
                } else {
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

                            AppNavGraph(
                                navController = navController,
                                startDestination = resolvedStartDestination,
                                hasActiveTraining = hasActiveTraining,
                                authRepository = authRepository,
                                settingsState = settingsState,
                                changePasswordState = changePasswordState,
                                changeEmailState = changeEmailState,
                                onNavigateToTab = navigateToTab,
                                modifier = navModifier
                            )
                        }

                        SettingsHost(
                            state = settingsState,
                            onChangePasswordClick = changePasswordState::open,
                            onDarkThemeChanged = { isDark ->
                                coroutineScope.launch {
                                    profileRepository.updateDarkTheme(isDark)
                                }
                            },
                            onAnimationFpsChanged = { fps ->
                                coroutineScope.launch {
                                    profileRepository.updateAnimationFps(fps.fps)
                                }
                            },
                            onLogout = {
                                coroutineScope.launch {
                                    authRepository.logout()
                                    navController.navigate(Screen.Starting.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        )

                        ChangePasswordHost(
                            state = changePasswordState,
                            onPasswordSubmit = authRepository::changePassword
                        )

                        ChangeEmailHost(
                            state = changeEmailState,
                            onEmailSubmit = authRepository::changeEmail
                        )
                    }
                }
            }
        }
    }
}
