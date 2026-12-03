package org.bangkkuser.bakafy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun WaveformSeekBar(
    positionMs: Long,
    durationMs: Long,
    contentDescription: String,
    onPositionChange: (Long) -> Unit,
    onPositionChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bars = remember { List(BAR_COUNT) { index -> waveformHeight(index) } }
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .pointerInput(durationMs) {
                detectTapGestures { point ->
                    if (durationMs > 0L) {
                        val fraction = (point.x / size.width).coerceIn(0f, 1f)
                        onPositionChange((durationMs * fraction).roundToLong())
                        onPositionChangeFinished()
                    }
                }
            }
            .pointerInput(durationMs) {
                detectDragGestures(
                    onDragStart = { point ->
                        if (durationMs > 0L) {
                            val fraction = (point.x / size.width).coerceIn(0f, 1f)
                            onPositionChange((durationMs * fraction).roundToLong())
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        if (durationMs > 0L) {
                            val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                            onPositionChange((durationMs * fraction).roundToLong())
                        }
                    },
                    onDragEnd = onPositionChangeFinished,
                    onDragCancel = onPositionChangeFinished,
                )
            }
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Slider
                progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                setProgress { target ->
                    if (durationMs <= 0L) {
                        false
                    } else {
                        onPositionChange(
                            (durationMs * target.coerceIn(0f, 1f)).roundToLong(),
                        )
                        onPositionChangeFinished()
                        true
                    }
                }
            },
    ) {
        val gap = 2.dp.toPx()
        val barWidth = (size.width - gap * (bars.size - 1)) / bars.size
        val centerY = size.height / 2f
        val progressX = size.width * progress

        bars.forEachIndexed { index, heightFraction ->
            val barHeight = size.height * heightFraction
            val left = index * (barWidth + gap)
            val top = centerY - barHeight / 2f
            val color = if (left + barWidth / 2f <= progressX) activeColor else inactiveColor
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

private fun waveformHeight(index: Int): Float {
    val position = index.toFloat()
    val shape = abs(
        sin(position * 0.62f) * 0.56f +
            sin(position * 1.31f) * 0.29f +
            sin(position * 2.37f) * 0.15f,
    )
    return 0.18f + shape * 0.72f
}

private const val BAR_COUNT = 48
