package com.nuvio.app.features.player

import kotlin.math.roundToInt

internal const val MinPlaybackSpeed = 0.25f
internal const val MaxPlaybackSpeed = 4f
internal const val PlaybackSpeedSliderStep = 0.05f

internal val PlaybackSpeedCycle = listOf(1f, 1.25f, 1.5f, 2f, 2.5f, 3f, 4f)

internal val PlaybackSpeedPresets = listOf(
    0.25f,
    0.5f,
    0.75f,
    1f,
    1.25f,
    1.5f,
    1.75f,
    2f,
    2.5f,
    3f,
    4f,
)

internal val PlaybackSpeedSliderSteps =
    ((MaxPlaybackSpeed - MinPlaybackSpeed) / PlaybackSpeedSliderStep).roundToInt() - 1

internal fun clampPlaybackSpeed(speed: Float): Float =
    if (speed.isNaN()) 1f else speed.coerceIn(MinPlaybackSpeed, MaxPlaybackSpeed)

internal fun snapPlaybackSpeed(speed: Float): Float {
    if (speed.isNaN()) return 1f
    val clamped = speed.coerceIn(MinPlaybackSpeed, MaxPlaybackSpeed)
    val hundredths = (clamped * 100f).roundToInt()
    val snappedHundredths = ((hundredths + 2) / 5) * 5
    return (snappedHundredths / 100f).coerceIn(MinPlaybackSpeed, MaxPlaybackSpeed)
}

internal fun nextPlaybackSpeed(current: Float): Float {
    val normalized = clampPlaybackSpeed(current)
    return PlaybackSpeedCycle.firstOrNull { it > normalized + 0.01f } ?: PlaybackSpeedCycle.first()
}
