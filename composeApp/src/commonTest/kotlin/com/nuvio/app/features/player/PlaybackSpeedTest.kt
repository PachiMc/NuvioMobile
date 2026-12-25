package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals

class PlaybackSpeedTest {
    @Test
    fun cycleIncludesSpeedsAboveTwoX() {
        assertEquals(2.5f, nextPlaybackSpeed(2f))
        assertEquals(3f, nextPlaybackSpeed(2.5f))
        assertEquals(4f, nextPlaybackSpeed(3f))
        assertEquals(1f, nextPlaybackSpeed(4f))
    }

    @Test
    fun cycleAdvancesFromCustomSpeedToNextPreset() {
        assertEquals(2.5f, nextPlaybackSpeed(2.3f))
        assertEquals(4f, nextPlaybackSpeed(3.7f))
        assertEquals(1f, nextPlaybackSpeed(0.5f))
    }

    @Test
    fun clampsPlaybackSpeedToSupportedRange() {
        assertEquals(0.25f, clampPlaybackSpeed(0.1f))
        assertEquals(4f, clampPlaybackSpeed(8f))
        assertEquals(2.35f, clampPlaybackSpeed(2.35f))
        assertEquals(1f, clampPlaybackSpeed(Float.NaN))
    }

    @Test
    fun customSpeedSnapsToSliderStepAndStaysInRange() {
        assertEquals(2.35f, snapPlaybackSpeed(2.35f))
        assertEquals(2.35f, snapPlaybackSpeed(2.34f))
        assertEquals(2.35f, snapPlaybackSpeed(2.36f))
        assertEquals(0.25f, snapPlaybackSpeed(0.1f))
        assertEquals(4f, snapPlaybackSpeed(6f))
        assertEquals(1f, snapPlaybackSpeed(Float.NaN))
    }

    @Test
    fun sliderAndPresetsCoverTheSameRange() {
        assertEquals(0.25f, MinPlaybackSpeed)
        assertEquals(4f, MaxPlaybackSpeed)
        assertEquals(0.05f, PlaybackSpeedSliderStep)
        assertEquals(74, PlaybackSpeedSliderSteps)
        assertEquals(listOf(2.5f, 3f, 4f), PlaybackSpeedPresets.takeLast(3))
        assertEquals(PlaybackSpeedCycle.sorted(), PlaybackSpeedCycle)
    }

    @Test
    fun speedLabelFormatsWholeAndFractionalSpeeds() {
        assertEquals("0.25x", formatPlaybackSpeedLabel(0.25f))
        assertEquals("1x", formatPlaybackSpeedLabel(1f))
        assertEquals("1.05x", formatPlaybackSpeedLabel(1.05f))
        assertEquals("1.1x", formatPlaybackSpeedLabel(1.1f))
        assertEquals("2.5x", formatPlaybackSpeedLabel(2.5f))
        assertEquals("4x", formatPlaybackSpeedLabel(4f))
    }
}
