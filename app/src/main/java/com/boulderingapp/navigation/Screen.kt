package com.boulderingapp.navigation

sealed class Screen(val route: String) {
    data object Starting : Screen("starting_screen")
    data object Login : Screen("login_screen")
    data object Register : Screen("register_screen")
    data object ForgotPassword : Screen("forgot_password_screen")
    data object ResetPassword : Screen("reset_password_screen")

    data object Home : Screen("home_screen")
    data object CurrentTraining : Screen("current_training_screen")
    data object HistoryTrainings : Screen("history_trainings_screen")
    data object Profile : Screen("profile_screen")

    companion object {
        val bottomNavRoutes = setOf(
            HistoryTrainings.route,
            CurrentTraining.route,
            Home.route,
            Profile.route
        )
    }
}
