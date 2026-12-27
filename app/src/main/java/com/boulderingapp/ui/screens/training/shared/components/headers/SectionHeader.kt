package com.boulderingapp.ui.screens.training.shared.components.headers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.ui.screens.training.shared.components.buttons.EditCircleBtn
import com.boulderingapp.ui.screens.training.shared.components.buttons.NotePinButton
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme

// Nagłówek sekcji: tryb podglądu (nazwa + opcjonalna notatka + EditBtn), tryb edycji oraz readOnly (historia)
@Composable
fun SectionHeader(
    title: String,
    onEditClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    note: String? = null,
    isNotePinned: Boolean = false,
    isEditing: Boolean = false,
    readOnly: Boolean = false,
    onTitleChange: (String) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
    onClearNote: () -> Unit = {},
    onPinNoteClick: () -> Unit = {},
    onDeleteSectionClick: () -> Unit = {},
    onDoneEditingClick: () -> Unit = {}
) {
    val colors = BoulderingTheme.colors

    if (!isEditing || readOnly) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = BoulderingTheme.textStyles.sectionTitle,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = if (readOnly) 12.dp else 52.dp)
                )

                if (!readOnly) {
                    EditCircleBtn(
                        onClick = onEditClick,
                        contentDescription = "Edit $title",
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }

            note?.takeIf { it.isNotBlank() }?.let { sectionNote ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 10.dp,
                                end = if (readOnly) 10.dp else 4.dp,
                                top = if (readOnly) 6.dp else 4.dp,
                                bottom = if (readOnly) 6.dp else 4.dp
                            )
                    ) {
                        Text(
                            text = "Note: $sectionNote",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )

                        if (!readOnly) {
                            NotePinButton(
                                isPinned = isNotePinned,
                                onClick = onPinNoteClick
                            )
                        }
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder),
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.innerSurface,
                        border = BorderStroke(1.dp, colors.divider),
                        modifier = Modifier.weight(1f)
                    ) {
                        BasicTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            ),
                            cursorBrush = SolidColor(colors.textPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (title.isEmpty()) {
                                        Text(
                                            text = "Section title...",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.textMuted
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }

                    Surface(
                        onClick = onDeleteSectionClick,
                        shape = RoundedCornerShape(8.dp),
                        color = colors.dangerContainer,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete section",
                                tint = colors.dangerContent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
                    ) {
                        Text(
                            text = "Note:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )

                        BasicTextField(
                            value = note.orEmpty(),
                            onValueChange = onNoteChange,
                            singleLine = false,
                            maxLines = 3,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.textPrimary
                            ),
                            cursorBrush = SolidColor(colors.textPrimary),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (note.isNullOrEmpty()) {
                                        Text(
                                            text = "Add section note...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textMuted
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        NotePinButton(
                            isPinned = isNotePinned,
                            enabled = !note.isNullOrBlank(),
                            onClick = onPinNoteClick
                        )

                        Surface(
                            onClick = onClearNote,
                            shape = RoundedCornerShape(6.dp),
                            color = colors.dangerContainer,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Clear section note",
                                    tint = colors.dangerContent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Editing section",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )

                    Surface(
                        onClick = onDoneEditingClick,
                        shape = RoundedCornerShape(8.dp),
                        color = colors.sendTopBadge,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Done editing section",
                                tint = colors.sendBadgeContent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Preview ---

@Composable
private fun SectionHeaderPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionHeader(
                title = "WARM UP",
                note = "10 min dynamic mobility before climbing",
                isNotePinned = true,
                onEditClick = {}
            )

            SectionHeader(
                title = "BOULDERING SECTION",
                note = "Focus on silent feet",
                isNotePinned = false,
                isEditing = true,
                onEditClick = {}
            )

            SectionHeader(
                title = "HANGBOARD (READ ONLY)",
                note = "Completed all sets cleanly",
                readOnly = true
            )
        }
    }
}

@Preview(showBackground = true, name = "SectionHeader - Dark")
@Composable
private fun SectionHeaderDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        SectionHeaderPreviewContent()
    }
}

@Preview(showBackground = true, name = "SectionHeader - Light")
@Composable
private fun SectionHeaderLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        SectionHeaderPreviewContent()
    }
}
