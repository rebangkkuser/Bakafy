package org.bangkkuser.bakafy.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToLong

@Composable
fun WaveformSeekBar(
    positionMs: Long,
    durationMs: Long,
    contentDescription: String,
    isPlaying: Boolean = true,
    isSeeking: Boolean = false,
    onPositionChange: (Long) -> Unit,
    onPositionChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetProgress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "waveformProgress",
    )
    val progress = if (isSeeking) targetProgress else animatedProgress
    val transparentSliderColors = SliderDefaults.colors(
        thumbColor = Color.Transparent,
        activeTrackColor = Color.Transparent,
        inactiveTrackColor = Color.Transparent,
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
        disabledThumbColor = Color.Transparent,
        disabledActiveTrackColor = Color.Transparent,
        disabledInactiveTrackColor = Color.Transparent,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        LinearWavyProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(32.dp)
                .clearAndSetSemantics {},
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
            amplitude = { 0.7f },
            wavelength = 24.dp,
            waveSpeed = if (isPlaying && durationMs > 0L) 24.dp else 0.dp,
        )
        Slider(
            value = progress,
            onValueChange = { value ->
                if (durationMs > 0L) {
                    onPositionChange((durationMs * value).roundToLong())
                }
            },
            onValueChangeFinished = onPositionChangeFinished,
            enabled = durationMs > 0L,
            colors = transparentSliderColors,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { this.contentDescription = contentDescription },
        )
    }
}
