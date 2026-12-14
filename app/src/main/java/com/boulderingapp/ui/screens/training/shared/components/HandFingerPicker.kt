package com.boulderingapp.ui.screens.training.shared.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlin.math.hypot

// Znormalizowana geometria pojedynczego palca na zarysie dłoni (dla prawej dłoni; dla lewej odbijana lustrzanie w osi X)
private data class FingerSegment(
    val finger: HangboardFinger,
    val baseX: Float,
    val baseY: Float,
    val tipX: Float,
    val tipY: Float,
    val radiusRatio: Float
)

private val HAND_FINGER_SEGMENTS = listOf(
    FingerSegment(HangboardFinger.THUMB, baseX = 0.30f, baseY = 0.72f, tipX = 0.12f, tipY = 0.49f, radiusRatio = 0.068f),
    FingerSegment(HangboardFinger.INDEX, baseX = 0.35f, baseY = 0.51f, tipX = 0.32f, tipY = 0.15f, radiusRatio = 0.058f),
    FingerSegment(HangboardFinger.MIDDLE, baseX = 0.49f, baseY = 0.48f, tipX = 0.49f, tipY = 0.09f, radiusRatio = 0.060f),
    FingerSegment(HangboardFinger.RING, baseX = 0.63f, baseY = 0.50f, tipX = 0.65f, tipY = 0.15f, radiusRatio = 0.058f),
    FingerSegment(HangboardFinger.PINKY, baseX = 0.75f, baseY = 0.56f, tipX = 0.81f, tipY = 0.28f, radiusRatio = 0.052f)
)

// Interaktywny zarys dłoni – kliknięcie bezpośrednio na palec zaznacza / odznacza go
@Composable
fun HandFingerPicker(
    selectedFingers: Set<HangboardFinger>,
    hand: HangboardHand,
    onToggleFinger: (HangboardFinger) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors
    val mirrorForLeft = hand == HangboardHand.LEFT
    val currentOnToggle by rememberUpdatedState(onToggleFinger)
    val currentMirror by rememberUpdatedState(mirrorForLeft)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.tagChipContainer,
        border = BorderStroke(1.dp, colors.dialogBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(196.dp)
                    .height(166.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(Unit) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                val slopPx = 14.dp.toPx()

                                val hitFinger = HAND_FINGER_SEGMENTS
                                    .map { seg ->
                                        val start = Offset(
                                            x = mirrorX(seg.baseX, currentMirror) * w,
                                            y = seg.baseY * h
                                        )
                                        val end = Offset(
                                            x = mirrorX(seg.tipX, currentMirror) * w,
                                            y = seg.tipY * h
                                        )
                                        val dist = distancePointToSegment(tapOffset, start, end)
                                        val maxHitDist = seg.radiusRatio * w + slopPx
                                        Triple(seg.finger, dist, maxHitDist)
                                    }
                                    .filter { (_, dist, maxHitDist) -> dist <= maxHitDist }
                                    .minByOrNull { (_, dist, _) -> dist }
                                    ?.first

                                if (hitFinger != null) {
                                    currentOnToggle(hitFinger)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val outlineExtra = 3.dp.toPx()
                    val palmLeftNorm = 0.27f
                    val palmRightNorm = 0.81f
                    val palmLeftPx = if (mirrorForLeft) (1f - palmRightNorm) * w else palmLeftNorm * w
                    val palmWidthPx = (palmRightNorm - palmLeftNorm) * w
                    val palmTopPx = 0.49f * h
                    val palmHeightPx = 0.43f * h
                    val palmCorner = CornerRadius(24.dp.toPx(), 24.dp.toPx())

                    val unselectedFill = colors.innerSurface
                    val selectedFill = colors.sendTopBadge
                    val borderColor = colors.dialogBorder
                    val activeBorderColor = colors.textPrimary.copy(alpha = 0.65f)
                    val tipHighlightColor = colors.sendBadgeContent.copy(alpha = 0.30f)

                    // 1. Zewnętrzny obrys wszystkich 5 palców
                    HAND_FINGER_SEGMENTS.forEach { seg ->
                        val isSelected = seg.finger in selectedFingers
                        val start = Offset(mirrorX(seg.baseX, mirrorForLeft) * w, seg.baseY * h)
                        val end = Offset(mirrorX(seg.tipX, mirrorForLeft) * w, seg.tipY * h)
                        val diameter = seg.radiusRatio * 2f * w
                        drawLine(
                            color = if (isSelected) activeBorderColor else borderColor,
                            start = start,
                            end = end,
                            strokeWidth = diameter + outlineExtra,
                            cap = StrokeCap.Round
                        )
                    }

                    // 2. Śródręcze (dłoń): wypełnienie + delikatny obrys
                    drawRoundRect(
                        color = unselectedFill,
                        topLeft = Offset(palmLeftPx, palmTopPx),
                        size = Size(palmWidthPx, palmHeightPx),
                        cornerRadius = palmCorner
                    )
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(palmLeftPx, palmTopPx),
                        size = Size(palmWidthPx, palmHeightPx),
                        cornerRadius = palmCorner,
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // 3. Wypełnienie nieaktywnych palców
                    HAND_FINGER_SEGMENTS.forEach { seg ->
                        if (seg.finger !in selectedFingers) {
                            val start = Offset(mirrorX(seg.baseX, mirrorForLeft) * w, seg.baseY * h)
                            val end = Offset(mirrorX(seg.tipX, mirrorForLeft) * w, seg.tipY * h)
                            val diameter = seg.radiusRatio * 2f * w
                            drawLine(
                                color = unselectedFill,
                                start = start,
                                end = end,
                                strokeWidth = diameter,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // 4. Wypełnienie wybranych palców (wyraźny zielony + zaznaczona opuszka palca)
                    HAND_FINGER_SEGMENTS.forEach { seg ->
                        if (seg.finger in selectedFingers) {
                            val start = Offset(mirrorX(seg.baseX, mirrorForLeft) * w, seg.baseY * h)
                            val end = Offset(mirrorX(seg.tipX, mirrorForLeft) * w, seg.tipY * h)
                            val radius = seg.radiusRatio * w
                            drawLine(
                                color = selectedFill,
                                start = start,
                                end = end,
                                strokeWidth = radius * 2f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = tipHighlightColor,
                                radius = radius * 0.55f,
                                center = end
                            )
                        }
                    }
                }
            }

            Text(
                text = "Tap fingers to select",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
    }
}

private fun mirrorX(x: Float, mirror: Boolean): Float = if (mirror) 1f - x else x

private fun distancePointToSegment(p: Offset, a: Offset, b: Offset): Float {
    val abX = b.x - a.x
    val abY = b.y - a.y
    val lenSq = abX * abX + abY * abY
    if (lenSq == 0f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * abX + (p.y - a.y) * abY) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * abX
    val projY = a.y + t * abY
    return hypot(p.x - projX, p.y - projY)
}

// --- Preview ---

@Composable
private fun HandFingerPickerPreviewContent() {
    Surface(color = BoulderingTheme.colors.cardContainer) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            HandFingerPicker(
                selectedFingers = HangboardFinger.DEFAULT_FOUR,
                hand = HangboardHand.RIGHT,
                onToggleFinger = {},
                modifier = Modifier.weight(1f)
            )
            HandFingerPicker(
                selectedFingers = setOf(HangboardFinger.MIDDLE, HangboardFinger.RING),
                hand = HangboardHand.LEFT,
                onToggleFinger = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true, name = "HandFingerPicker - Dark")
@Composable
private fun HandFingerPickerDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        HandFingerPickerPreviewContent()
    }
}

@Preview(showBackground = true, name = "HandFingerPicker - Light")
@Composable
private fun HandFingerPickerLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        HandFingerPickerPreviewContent()
    }
}
