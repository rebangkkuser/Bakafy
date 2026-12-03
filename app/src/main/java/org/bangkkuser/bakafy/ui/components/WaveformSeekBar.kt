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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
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
        val centerY = size.height / 2f
        val progressX = size.width * progress
        val amplitude = size.height * 0.3f
        val strokeWidth = 3.dp.toPx()
        val wave = Path().apply {
            for (sample in 0..WAVE_SAMPLES) {
                val x = size.width * sample / WAVE_SAMPLES
                val phase = sample.toFloat() / WAVE_SAMPLES * WAVE_CYCLES * TWO_PI
                val y = centerY + sin(phase) * amplitude
                if (sample == 0) {
                    moveTo(x, y)
                } else {
                    lineTo(x, y)
                }
            }
        }
        val waveStyle = Stroke(width = strokeWidth, cap = StrokeCap.Round)

        drawPath(wave, inactiveColor, style = waveStyle)
        clipRect(right = progressX) {
            drawPath(wave, activeColor, style = waveStyle)
        }
    }
}

private const val WAVE_SAMPLES = 128
private const val WAVE_CYCLES = 4f
private const val TWO_PI = 6.2831855f
