package com.boulderingapp.ui.screens.training.current

import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.TrainingSummary

data class GradePickerTarget(
    val sectionId: String,
    val routeId: String,
    val currentGrade: ClimbGrade,
    val sendType: SendType
)

data class TagPickerTarget(
    val sectionId: String,
    val routeId: String,
    val currentTags: List<BoulderTag>
)

data class AddMediaTarget(
    val sectionId: String,
    val routeId: String,
    val photoCount: Int,
    val videoCount: Int
)

data class MediaViewerTarget(
    val items: List<TrainingMedia>,
    val initialIndex: Int = 0
)

sealed interface PinNoteTarget {
    val isCurrentlyPinned: Boolean

    data class ExerciseNote(
        val sectionId: String,
        val exerciseId: String,
        val exerciseName: String,
        override val isCurrentlyPinned: Boolean
    ) : PinNoteTarget

    data class HangboardNote(
        val sectionId: String,
        val exerciseId: String,
        val exerciseName: String,
        override val isCurrentlyPinned: Boolean
    ) : PinNoteTarget

    data class SectionNote(
        val sectionId: String,
        val sectionTitle: String,
        override val isCurrentlyPinned: Boolean
    ) : PinNoteTarget
}

data class DeleteSectionTarget(
    val sectionId: String,
    val sectionTitle: String
)

data class CurrentTrainingUiState(
    val session: TrainingSession? = null,
    val elapsedSeconds: Long = 0L,
    val expandedRouteId: String? = null,
    val editingExerciseId: String? = null,
    val editingHangboardId: String? = null,
    val editingSectionId: String? = null,
    val isAddSectionDialogOpen: Boolean = false,
    val gradePickerTarget: GradePickerTarget? = null,
    val tagPickerTarget: TagPickerTarget? = null,
    val addMediaTarget: AddMediaTarget? = null,
    val mediaViewerTarget: MediaViewerTarget? = null,
    val pinNoteTarget: PinNoteTarget? = null,
    val deleteSectionTarget: DeleteSectionTarget? = null,
    val finishSummary: TrainingSummary? = null,
    val isDiscardConfirmOpen: Boolean = false,
    val isHistoryEditMode: Boolean = false,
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
