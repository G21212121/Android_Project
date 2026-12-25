package com.boulderingapp.ui.screens.training.shared.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.BoulderTagCategory
import com.boulderingapp.domain.model.PredefinedBoulderTag
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun TagPickerDialog(
    initialTags: List<BoulderTag>,
    onDismiss: () -> Unit,
    onConfirm: (List<BoulderTag>) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        TagPickerDialogContent(
            initialTags = initialTags,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun TagPickerDialogContent(
    initialTags: List<BoulderTag>,
    onDismiss: () -> Unit,
    onConfirm: (List<BoulderTag>) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    var selectedTags by remember(initialTags) { mutableStateOf(initialTags) }
    var customTagInput by remember { mutableStateOf("") }

    fun toggleTag(tag: BoulderTag) {
        val exists = selectedTags.any { it.matches(tag) }
        selectedTags = if (exists) {
            selectedTags.filterNot { it.matches(tag) }
        } else {
            selectedTags + tag
        }
    }

    fun submitCustomTag() {
        val parsed = BoulderTag.fromInput(customTagInput) ?: return
        if (selectedTags.none { it.matches(parsed) }) {
            selectedTags = selectedTags + parsed
        }
        customTagInput = ""
    }

    val customSelectedTags = selectedTags.filterIsInstance<BoulderTag.Custom>()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 1. Nagłówek + przycisk X w prawym górnym rogu
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select Tags",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close tag picker",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Pole dodania własnego tagu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.innerSurface,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.weight(1f)
                ) {
                    BasicTextField(
                        value = customTagInput,
                        onValueChange = { customTagInput = it.take(28) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.textPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitCustomTag() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (customTagInput.isEmpty()) {
                                    Text(
                                        text = "Add custom tag...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                val canAddCustom = customTagInput.trim().isNotEmpty()
                Surface(
                    onClick = { submitCustomTag() },
                    enabled = canAddCustom,
                    shape = RoundedCornerShape(10.dp),
                    color = if (canAddCustom) {
                        colors.primaryButtonContainer
                    } else {
                        colors.secondaryButtonDisabledContainer
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add custom tag",
                            tint = if (canAddCustom) {
                                colors.primaryButtonContent
                            } else {
                                colors.disabledIcon
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 3. Przewijalne grupy tagów z modelu domenowego (+ ewentualne własne)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (customSelectedTags.isNotEmpty()) {
                    TagCategoryBlock(
                        title = BoulderTagCategory.CUSTOM.label,
                        tags = customSelectedTags,
                        selectedTags = selectedTags,
                        onToggleTag = ::toggleTag
                    )
                }

                BoulderTagCategory.predefinedOrder.forEach { category ->
                    val categoryTags = remember(category) {
                        PredefinedBoulderTag.byCategory(category).map { it.toBoulderTag() }
                    }
                    TagCategoryBlock(
                        title = category.label,
                        tags = categoryTags,
                        selectedTags = selectedTags,
                        onToggleTag = ::toggleTag
                    )
                }
            }

            // 4. Przyciski akcji: Cancel + Save
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onDismiss,
                    colors = BoulderingButtonDefaults.surfaceActionColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Button(
                    onClick = { onConfirm(selectedTags) },
                    colors = BoulderingButtonDefaults.primaryActionColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(
                        text = "Save (${selectedTags.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagCategoryBlock(
    title: String,
    tags: List<BoulderTag>,
    selectedTags: List<BoulderTag>,
    onToggleTag: (BoulderTag) -> Unit
) {
    val colors = BoulderingTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tags.forEach { tag ->
                val isSelected = selectedTags.any { it.matches(tag) }
                Surface(
                    onClick = { onToggleTag(tag) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) colors.primaryButtonContainer else colors.innerSurface,
                    border = if (isSelected) null else BorderStroke(1.dp, colors.dialogBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = colors.primaryButtonContent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = tag.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colors.primaryButtonContent else colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, name = "TagPicker - Dark")
@Composable
private fun TagPickerDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            TagPickerDialogContent(
                initialTags = listOf(
                    PredefinedBoulderTag.PROJECT.toBoulderTag(),
                    PredefinedBoulderTag.OVERHANG.toBoulderTag(),
                    PredefinedBoulderTag.ANGLE_30_45.toBoulderTag(),
                    PredefinedBoulderTag.POWERFUL.toBoulderTag(),
                    PredefinedBoulderTag.CRIMPS.toBoulderTag(),
                    BoulderTag.Custom("heel hook")
                ),
                onDismiss = {},
                onConfirm = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "TagPicker - Light")
@Composable
private fun TagPickerLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            TagPickerDialogContent(
                initialTags = listOf(
                    PredefinedBoulderTag.SLAB.toBoulderTag(),
                    PredefinedBoulderTag.TECHNICAL.toBoulderTag(),
                    PredefinedBoulderTag.VOLUMES.toBoulderTag()
                ),
                onDismiss = {},
                onConfirm = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
