package com.boulderingapp.ui.screens.training

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingSession

data class GradePickerTarget(
    val sectionId: String,
    val routeId: String,
    val currentGrade: ClimbGrade,
    val sendType: SendType
)

data class CurrentTrainingUiState(
    val session: TrainingSession? = null,
    val elapsedSeconds: Long = 0L,
    val expandedRouteId: String? = null,
    val gradePickerTarget: GradePickerTarget? = null,
    val isLoading: Boolean = true,
    val isTrainingClosed: Boolean = false // true po kliknięciu FINISH lub X
) {
    // Formatuje sekundy na "1 : 08 : 59" dokładnie jak na makiecie
    val formattedTime: String
        get() {
            val hours = elapsedSeconds / 3600
            val minutes = (elapsedSeconds % 3600) / 60
            val seconds = elapsedSeconds % 60
            return "%d : %02d : %02d".format(hours, minutes, seconds)
        }
}
