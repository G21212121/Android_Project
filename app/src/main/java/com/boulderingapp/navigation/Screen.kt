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
    data object TrainingDetails : Screen("training_details_screen/{sessionId}") {
        const val ARG_SESSION_ID = "sessionId"
        fun createRoute(sessionId: String): String = "training_details_screen/$sessionId"
    }
    data object EditHistoryTraining : Screen("edit_history_training_screen/{sessionId}") {
        const val ARG_SESSION_ID = "sessionId"
        fun createRoute(sessionId: String): String = "edit_history_training_screen/$sessionId"
    }
    data object PlanEditor : Screen("plan_editor_screen?planId={planId}") {
        const val ARG_PLAN_ID = "planId"
        fun createRoute(planId: String? = null): String =
            if (planId.isNullOrBlank()) "plan_editor_screen"
            else "plan_editor_screen?planId=$planId"
    }
    data object Profile : Screen("profile_screen")

    companion object {
        val bottomNavRoutes = setOf(
            HistoryTrainings.route,
            Home.route,
            Profile.route
        )
    }
}
