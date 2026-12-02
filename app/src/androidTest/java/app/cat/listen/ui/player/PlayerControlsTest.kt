package app.cat.listen.ui.player

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.player.PlayerUiState
import app.cat.listen.testing.deviceMotionScale
import app.cat.listen.ui.theme.ListenBiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerControlsTest {
    @get:Rule
    val compose = createComposeRule(effectContext = deviceMotionScale())

    @Test
    fun dragKeepsLocalProgressThroughPlaybackUpdatesAndSeeksOnceOnRelease() {
        val player = mutableStateOf(samplePlayer)
        val seeks = mutableListOf<Float>()
        showPlayer(player, onSeek = { seeks.add(it) })
        val slider = compose.onNodeWithContentDescription("播放进度").performScrollTo()

        slider.performTouchInput {
            down(lerp(centerLeft, center, 0.3f))
            moveTo(center)
        }
        compose.runOnIdle {
            assertTrue(seeks.isEmpty())
            player.value = player.value.copy(positionMs = 15_000L)
        }
        compose.onNodeWithText("0:15 / 1:40").assertDoesNotExist()
        slider.performTouchInput { up() }

        compose.runOnIdle {
            assertEquals(1, seeks.size)
            assertTrue(seeks.single() in 0.35f..0.65f)
        }
    }

    @Test
    fun controlsCanBeReachedOnShortScreenWithLargeText() {
        var toggleCount = 0
        var seekCount = 0
        showPlayer(
            player = mutableStateOf(samplePlayer.copy(isPlaying = true)),
            onTogglePlayback = { toggleCount++ },
            onSeek = { seekCount++ },
            fontScale = 2f
        )

        compose.onNodeWithContentDescription("返回").assertIsDisplayed()
        compose.onNodeWithContentDescription("暂停").scrollAndTap()
        compose.onNodeWithContentDescription("播放进度").scrollAndTap()
        compose.onNodeWithContentDescription("回退 30 秒").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("快进 30 秒").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("目录").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("1x 倍速").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("书签").performScrollTo().assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(1, toggleCount)
            assertEquals(1, seekCount)
        }
    }

    @Test
    fun sheetsSendSpeedSegmentAndBookmarkActions() {
        var speed: Float? = null
        var bookOnly: Boolean? = null
        var segment: Int? = null
        var bookmark: PlaybackBookmark? = null
        showPlayer(
            player = mutableStateOf(samplePlayer),
            onSeek = {},
            onSpeedChanged = { speed = it },
            onSpeedScopeChanged = { bookOnly = it },
            onSelectSegment = { segment = it },
            onOpenBookmark = { bookmark = it }
        )

        compose.onNodeWithText("1x 倍速").scrollAndTap()
        compose.onNodeWithContentDescription("播放速度")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(1.5f) }
        compose.onNodeWithContentDescription("仅用于本书").performClick()
        pressBack()

        compose.onNodeWithText("目录").scrollAndTap()
        compose.onNodeWithText("P2").assertIsSelected()
        compose.onNodeWithText("P3").performScrollTo().performClick()

        compose.onNodeWithText("书签").scrollAndTap()
        compose.onNodeWithText(sampleBookmark.note).performClick()

        compose.runOnIdle {
            assertEquals(1.5f, speed)
            assertEquals(true, bookOnly)
            assertEquals(2, segment)
            assertEquals(sampleBookmark, bookmark)
        }
    }

    private fun SemanticsNodeInteraction.scrollAndTap() {
        performScrollTo().assertIsDisplayed().performTouchInput { click() }
    }

    private fun showPlayer(
        player: State<PlayerUiState>,
        onSeek: (Float) -> Unit,
        onTogglePlayback: () -> Unit = {},
        fontScale: Float = 1f,
        onSpeedChanged: (Float) -> Unit = {},
        onSpeedScopeChanged: (Boolean) -> Unit = {},
        onSelectSegment: (Int) -> Unit = {},
        onOpenBookmark: (PlaybackBookmark) -> Unit = {}
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ListenBiTheme(dynamicColor = false) {
                    PlayerContent(
                        state = PlayerScreenUiState(
                            playerState = player.value,
                            segmentCount = 3,
                            bookmarks = listOf(sampleBookmark)
                        ),
                        innerPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
                        onBack = {},
                        onSeek = onSeek,
                        onSkipBackward = {},
                        onTogglePlayback = onTogglePlayback,
                        onSkipForward = {},
                        onSelectSegment = onSelectSegment,
                        onSpeedChanged = onSpeedChanged,
                        onSpeedScopeChanged = onSpeedScopeChanged,
                        onAddBookmark = {},
                        onOpenBookmark = onOpenBookmark,
                        onStartRename = {},
                        onEditingNoteChanged = {},
                        onConfirmRename = {},
                        onCancelRename = {},
                        onDeleteBookmark = {},
                        modifier = Modifier.requiredSize(width = 320.dp, height = 420.dp)
                    )
                }
            }
        }
    }

    private val sampleBookmark = PlaybackBookmark(
        id = "bookmark",
        listenItemId = "sample",
        segmentIndex = 1,
        positionMs = 22_000L,
        note = "测试书签",
        createdAtEpochMs = 0L
    )

    private val samplePlayer = PlayerUiState(
        nowPlaying = NowPlayingItem(
            listenItemId = "sample",
            title = "夜间电台：山间来信与旅行随笔",
            subtitle = "示例作者",
            coverUrl = "",
            segmentIndex = 1,
            durationMs = 100_000L
        ),
        positionMs = 10_000L
    )
}
