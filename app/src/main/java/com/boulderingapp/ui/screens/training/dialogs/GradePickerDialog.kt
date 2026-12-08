package com.boulderingapp.ui.screens.training.dialogs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.ui.screens.training.components.GradeCircle
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class GradeJumpGroup(
    val label: String,
    val targetGrade: ClimbGrade,
    val matches: (ClimbGrade) -> Boolean
)

private val gradeJumpGroups = listOf(
    GradeJumpGroup("?", ClimbGrade.UNKNOWN) { it == ClimbGrade.UNKNOWN },
    GradeJumpGroup("4", ClimbGrade.G4A) { it.label.startsWith("4") },
    GradeJumpGroup("5", ClimbGrade.G5A) { it.label.startsWith("5") },
    GradeJumpGroup("6", ClimbGrade.G6A) { it.label.startsWith("6") },
    GradeJumpGroup("7", ClimbGrade.G7A) { it.label.startsWith("7") },
    GradeJumpGroup("8", ClimbGrade.G8A) { it.label.startsWith("8") },
    GradeJumpGroup("9", ClimbGrade.G9A) { it.label.startsWith("9") }
)

@Composable
fun GradePickerDialog(
    initialGrade: ClimbGrade,
    sendType: SendType,
    onDismiss: () -> Unit,
    onConfirm: (ClimbGrade) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GradePickerDialogContent(
            initialGrade = initialGrade,
            sendType = sendType,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun GradePickerDialogContent(
    initialGrade: ClimbGrade,
    sendType: SendType,
    onDismiss: () -> Unit,
    onConfirm: (ClimbGrade) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val grades = ClimbGrade.entries
    val initialIndex = remember(initialGrade) {
        grades.indexOf(initialGrade).coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                initialIndex
            } else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2
                    abs(itemCenter - viewportCenter)
                }?.index ?: initialIndex
            }
        }
    }
    val selectedGrade = grades[centeredIndex.coerceIn(grades.indices)]

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.dialogContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 1. Nagłówek z tytułem i przyciskiem zamknięcia
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select Grade",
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
                        contentDescription = "Close grade picker",
                        tint = colors.dangerContent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Pasek szybkiego skoku (? , 4 , 5 , 6 , 7 , 8 , 9)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                gradeJumpGroups.forEach { group ->
                    val isActiveGroup = group.matches(selectedGrade)
                    Surface(
                        onClick = {
                            val targetIndex = grades.indexOf(group.targetGrade)
                            if (targetIndex >= 0) {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(targetIndex)
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActiveGroup) {
                            colors.primaryButtonContainer
                        } else {
                            colors.innerSurface
                        },
                        border = if (isActiveGroup) null else BorderStroke(1.dp, colors.dialogBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = group.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isActiveGroup) {
                                    colors.primaryButtonContent
                                } else {
                                    colors.textSecondary
                                },
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 3. Pozioma karuzela kółek z wyśrodkowanym snapowaniem + podpowiedź kierunku
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "← Easier",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                    Text(
                        text = "Harder →",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }

                BoxWithConstraints(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val itemSlotWidth = 72.dp
                    val sidePadding = ((maxWidth - itemSlotWidth) / 2f).coerceAtLeast(0.dp)

                    // Ramka wyróżniająca aktualnie wybrane (środkowe) kółko
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(colors.innerSurface.copy(alpha = 0.55f))
                            .border(
                                width = 2.dp,
                                color = colors.textPrimary.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                    )

                    LazyRow(
                        state = listState,
                        flingBehavior = snapFlingBehavior,
                        contentPadding = PaddingValues(horizontal = sidePadding),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(
                            items = grades,
                            key = { _, grade -> grade.name }
                        ) { index, grade ->
                            val distance = abs(index - centeredIndex)
                            val targetScale = when (distance) {
                                0 -> 1.16f
                                1 -> 0.86f
                                else -> 0.72f
                            }
                            val targetAlpha = when (distance) {
                                0 -> 1f
                                1 -> 0.58f
                                else -> 0.28f
                            }
                            val animatedScale by animateFloatAsState(
                                targetValue = targetScale,
                                label = "gradeScale"
                            )
                            val animatedAlpha by animateFloatAsState(
                                targetValue = targetAlpha,
                                label = "gradeAlpha"
                            )

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(itemSlotWidth)
                                    .height(92.dp)
                                    .graphicsLayer {
                                        scaleX = animatedScale
                                        scaleY = animatedScale
                                        alpha = animatedAlpha
                                    }
                            ) {
                                GradeCircle(
                                    grade = grade,
                                    sendType = sendType,
                                    onClick = {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(index)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Przyciski akcji: Cancel + Select <grade>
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
                    onClick = { onConfirm(selectedGrade) },
                    colors = BoulderingButtonDefaults.primaryActionColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(
                        text = "Select ${selectedGrade.label}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// --- Preview ---

@Preview(showBackground = true, name = "GradePicker - Dark")
@Composable
private fun GradePickerDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            GradePickerDialogContent(
                initialGrade = ClimbGrade.G6B,
                sendType = SendType.TOP,
                onDismiss = {},
                onConfirm = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "GradePicker - Light")
@Composable
private fun GradePickerLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        Surface(color = BoulderingTheme.colors.cardContainer) {
            GradePickerDialogContent(
                initialGrade = ClimbGrade.G5C_PLUS,
                sendType = SendType.FLASH,
                onDismiss = {},
                onConfirm = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
