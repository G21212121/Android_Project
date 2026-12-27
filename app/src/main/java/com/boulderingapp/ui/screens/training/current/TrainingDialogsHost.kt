package com.boulderingapp.ui.screens.training.current

import androidx.compose.runtime.Composable
import com.boulderingapp.ui.screens.training.shared.dialogs.AddMediaDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.AddSectionDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.FinishTrainingDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.GradePickerDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.MediaViewerDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.TagPickerDialog
import com.boulderingapp.ui.screens.training.shared.dialogs.TrainingConfirmDialog

// Centralny host wszystkich dialogów ekranu CurrentTrainingScreen
@Composable
fun TrainingDialogsHost(
    uiState: CurrentTrainingUiState,
    actions: CurrentTrainingActions
) {
    if (uiState.isAddSectionDialogOpen) {
        AddSectionDialog(
            onDismiss = actions.onDismissAddSectionDialog,
            onSelectPreset = actions.onSelectSectionPreset
        )
    }

    uiState.gradePickerTarget?.let { target ->
        GradePickerDialog(
            initialGrade = target.currentGrade,
            sendType = target.sendType,
            onDismiss = actions.routes.onDismissGradePicker,
            onConfirm = actions.routes.onGradeSelected
        )
    }

    uiState.tagPickerTarget?.let { target ->
        TagPickerDialog(
            initialTags = target.currentTags,
            onDismiss = actions.routes.onDismissTagPicker,
            onConfirm = actions.routes.onTagsSelected
        )
    }

    uiState.addMediaTarget?.let { target ->
        AddMediaDialog(
            photoCount = target.photoCount,
            videoCount = target.videoCount,
            onDismiss = actions.routes.onDismissAddMediaDialog,
            onMediaAdded = actions.routes.onMediaAdded
        )
    }

    uiState.mediaViewerTarget?.let { target ->
        MediaViewerDialog(
            mediaItems = target.items,
            initialIndex = target.initialIndex,
            onDismiss = actions.routes.onDismissMediaViewer
        )
    }

    uiState.pinNoteTarget?.let { target ->
        val isPinning = !target.isCurrentlyPinned
        val dialogMessage = when (target) {
            is PinNoteTarget.ExerciseNote -> if (isPinning) {
                "Do you want to pin this note to \"${target.exerciseName}\" in this plan?"
            } else {
                "Do you want to unpin this note from \"${target.exerciseName}\" in this plan?"
            }

            is PinNoteTarget.HangboardNote -> if (isPinning) {
                "Do you want to pin this note to \"${target.exerciseName}\" in this plan?"
            } else {
                "Do you want to unpin this note from \"${target.exerciseName}\" in this plan?"
            }

            is PinNoteTarget.SectionNote -> if (isPinning) {
                "Do you want to pin this note to section \"${target.sectionTitle}\" in this plan?"
            } else {
                "Do you want to unpin this note from section \"${target.sectionTitle}\" in this plan?"
            }
        }

        TrainingConfirmDialog(
            title = if (isPinning) "Pin note" else "Unpin note",
            message = dialogMessage,
            confirmText = "Yes",
            dismissText = "No",
            onDismiss = actions.onDismissPinNoteDialog,
            onConfirm = actions.onConfirmPinNote
        )
    }

    uiState.deleteSectionTarget?.let { target ->
        TrainingConfirmDialog(
            title = "Delete section",
            message = "Are you sure you want to delete section \"${target.sectionTitle}\" and all its contents?",
            confirmText = "Delete",
            dismissText = "Cancel",
            isDestructive = true,
            onDismiss = actions.sections.onDismissDelete,
            onConfirm = actions.sections.onConfirmDelete
        )
    }

    if (uiState.isDiscardConfirmOpen) {
        TrainingConfirmDialog(
            title = "Discard training",
            message = "Are you sure you want to discard this training? All logged data will be lost.",
            confirmText = "Discard",
            dismissText = "Cancel",
            isDestructive = true,
            onDismiss = actions.finish.onDismissDiscard,
            onConfirm = actions.finish.onConfirmDiscard
        )
    } else {
        uiState.finishSummary?.let { summary ->
            FinishTrainingDialog(
                summary = summary,
                onContinue = actions.finish.onContinue,
                onRequestDiscard = actions.finish.onRequestDiscard,
                onSaveAndUpdatePlan = actions.finish.onSaveAndUpdatePlan,
                onSaveAndCreateNewPlan = actions.finish.onSaveAndCreateNewPlan,
                onSaveWithoutChangingPlan = actions.finish.onSaveWithoutChangingPlan
            )
        }
    }
}
