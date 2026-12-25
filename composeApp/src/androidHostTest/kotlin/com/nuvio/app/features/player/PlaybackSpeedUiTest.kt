package com.nuvio.app.features.player

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.NuvioTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w640dp-h360dp-land")
class PlaybackSpeedUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val speed = mutableStateOf(1f)
    private val selectedPresets = mutableListOf<Float>()
    private val customSpeeds = mutableListOf<Float>()

    private fun showModal() {
        compose.setContent {
            NuvioTheme {
                PlaybackSpeedModal(
                    visible = true,
                    currentSpeed = speed.value,
                    onPresetSelected = { selectedPresets += it },
                    onCustomSpeedChanged = { customSpeeds += it },
                    onDismiss = {},
                )
            }
        }
    }

    @Test
    fun modalListsSpeedsAboveTwoXAndAppliesPreset() {
        showModal()
        compose.onNodeWithText("Playback speed").assertIsDisplayed()
        compose.onNodeWithTag("playbackSpeedOption_2.5x").assertIsDisplayed()
        compose.onNodeWithTag("playbackSpeedOption_3x").assertIsDisplayed()
        compose.onNodeWithTag("playbackSpeedOption_4x").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(listOf(4f), selectedPresets) }
        compose.onNodeWithTag("playbackSpeedOption_1x").assertIsSelected()
    }

    @Test
    fun customSpeedSliderUpdatesLiveLabelAndCallback() {
        speed.value = 2f
        showModal()
        compose.onNodeWithTag("playbackSpeedCustomValue", useUnmergedTree = true).assertTextEquals("2x")
        compose.onNodeWithTag("playbackSpeedSlider").performSemanticsAction(SemanticsActions.SetProgress) { it(2.8f) }
        compose.runOnIdle {
            assertEquals(listOf(2.8f), customSpeeds)
            assertEquals("2.8x", formatPlaybackSpeedLabel(customSpeeds.last()))
        }
        compose.onNodeWithTag("playbackSpeedCustomValue", useUnmergedTree = true).assertTextEquals("2.8x")
        compose.onNodeWithTag("playbackSpeedOption_4x").assertIsDisplayed()
    }

    @Test
    fun speedPillTapCyclesAndLongPressOpensSpeedModal() {
        var taps = 0
        var longPresses = 0
        compose.setContent {
            NuvioTheme {
                Box(Modifier.size(640.dp, 360.dp)) {
                    PlayerControlsShell(
                        title = "Title",
                        streamTitle = "Source",
                        providerName = "Provider",
                        seasonNumber = null,
                        episodeNumber = null,
                        episodeTitle = null,
                        playbackSnapshot = PlayerPlaybackSnapshot(
                            isLoading = false,
                            isPlaying = true,
                            positionMs = 60_000L,
                            durationMs = 600_000L,
                            playbackSpeed = 2.5f,
                        ),
                        displayedPositionMs = 60_000L,
                        metrics = PlayerLayoutMetrics.fromWidth(640.dp),
                        resizeMode = PlayerResizeMode.Fit,
                        isLocked = false,
                        useLegacyLayout = true,
                        onLockToggle = {},
                        onBack = {},
                        onTogglePlayback = {},
                        onSeekBack = {},
                        onSeekForward = {},
                        onResizeModeClick = {},
                        onSpeedClick = { taps += 1 },
                        onSpeedLongClick = { longPresses += 1 },
                        onSubtitleClick = {},
                        onAudioClick = {},
                        onScrubChange = {},
                        onScrubFinished = {},
                        horizontalSafePadding = 0.dp,
                    )
                }
            }
        }

        compose.onNodeWithText("2.5x").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, taps) }
        compose.onNodeWithText("2.5x").performTouchInput { longClick() }
        compose.runOnIdle {
            assertEquals(1, taps)
            assertEquals(1, longPresses)
        }
    }
}
