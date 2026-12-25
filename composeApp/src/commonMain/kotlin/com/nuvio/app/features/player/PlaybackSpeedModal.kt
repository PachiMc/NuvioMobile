package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.Slider
import com.nuvio.app.core.ui.nuvio
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_player_speed
import nuvio.composeapp.generated.resources.compose_player_speed_custom
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

@Composable
internal fun PlaybackSpeedModal(
    visible: Boolean,
    currentSpeed: Float,
    onPresetSelected: (Float) -> Unit,
    onCustomSpeedChanged: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlayerOverlayScaffold(
        visible = visible,
        onDismiss = onDismiss,
        modifier = modifier,
        contentPadding = PaddingValues(start = 44.dp, end = 44.dp, top = 28.dp, bottom = 64.dp),
    ) {
        val speed = clampPlaybackSpeed(currentSpeed)
        var displayedSpeed by remember { mutableStateOf(speed) }
        var dragging by remember { mutableStateOf(false) }
        LaunchedEffect(speed, visible) {
            if (!dragging) displayedSpeed = speed
        }
        val customSpeedLabel = stringResource(Res.string.compose_player_speed_custom)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val railWidth = minOf(maxWidth, 444.dp)
            Column(
                modifier = Modifier
                    .width(railWidth)
                    .heightIn(max = maxHeight)
                    .align(Alignment.BottomStart)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(Res.string.compose_player_speed),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                PlaybackSpeedPresetGrid(
                    selectedSpeed = displayedSpeed,
                    onPresetSelected = onPresetSelected,
                )
                CustomSpeedSection(
                    label = customSpeedLabel,
                    speed = displayedSpeed,
                    onSpeedChanged = { speedValue ->
                        val snappedSpeed = snapPlaybackSpeed(speedValue)
                        dragging = true
                        displayedSpeed = snappedSpeed
                        onCustomSpeedChanged(snappedSpeed)
                    },
                    onSpeedChangeFinished = { dragging = false },
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaybackSpeedPresetGrid(
    selectedSpeed: Float,
    onPresetSelected: (Float) -> Unit,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlaybackSpeedPresets.forEach { option ->
            val label = formatPlaybackSpeedLabel(option)
            PlaybackSpeedChip(
                label = label,
                isSelected = abs(selectedSpeed - option) < 0.001f,
                onClick = { onPresetSelected(option) },
            )
        }
    }
}

@Composable
private fun PlaybackSpeedChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val contentColor = if (isSelected) tokens.colors.onAccent else Color.White
    Row(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) tokens.colors.accent else Color.White.copy(alpha = 0.08f))
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag("playbackSpeedOption_$label")
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

@Composable
private fun CustomSpeedSection(
    label: String,
    speed: Float,
    onSpeedChanged: (Float) -> Unit,
    onSpeedChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.12f)),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.74f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = formatPlaybackSpeedLabel(speed),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("playbackSpeedCustomValue"),
            )
        }
        Slider(
            value = speed,
            onValueChange = onSpeedChanged,
            valueRange = MinPlaybackSpeed..MaxPlaybackSpeed,
            steps = PlaybackSpeedSliderSteps,
            onValueChangeFinished = onSpeedChangeFinished,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("playbackSpeedSlider")
                .semantics { contentDescription = label },
        )
    }
}
