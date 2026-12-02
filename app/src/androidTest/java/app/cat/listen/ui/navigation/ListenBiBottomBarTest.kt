package app.cat.listen.ui.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.ui.home.HomeListenItemUiModel
import app.cat.listen.testing.deviceMotionScale
import app.cat.listen.ui.theme.ListenBiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ListenBiBottomBarTest {
    @get:Rule
    val compose = createComposeRule(effectContext = deviceMotionScale())

    @Test
    fun sessionAppearsOutsideShelfAndActionsStayIndependent() {
        val route = mutableStateOf(ListenBiDestination.Home.route)
        val active = HomeListenItemUiModel(
            listenItem = ListenItem("sample", "", "夜航电台", "", "", 90_000L, 1, ListenSourceType.SINGLE_VIDEO),
            progressText = "第 1 段",
            progressFraction = 0.2f,
            isNowPlaying = true,
            isPlaying = true,
            shouldShowProgress = true
        )
        val playing = mutableStateOf(true)
        var opens = 0
        var toggles = 0
        compose.setContent {
            ListenBiTheme(dynamicColor = false) {
                ListenBiBottomBar(
                    currentRoute = route.value,
                    activeItem = active.copy(isPlaying = playing.value),
                    onNavigate = { route.value = it.route },
                    onOpenPlayer = { opens++ },
                    onTogglePlayback = {
                        toggles++
                        playing.value = !playing.value
                    }
                )
            }
        }

        assertEquals(0, compose.onAllNodesWithText("夜航电台").fetchSemanticsNodes().size)
        compose.onNodeWithText("收藏夹").performClick()
        compose.onNodeWithText("夜航电台").assertIsDisplayed()
        compose.mainClock.autoAdvance = false
        try {
            compose.onNodeWithContentDescription("暂停播放").performClick()
            compose.mainClock.advanceTimeBy(64)
            compose.onNodeWithContentDescription("继续播放").assertIsDisplayed()
            compose.onNodeWithContentDescription("暂停播放").assertDoesNotExist()
        } finally {
            compose.mainClock.autoAdvance = true
        }
        compose.onNodeWithText("夜航电台").performClick()
        compose.runOnIdle {
            assertEquals(1, opens)
            assertEquals(1, toggles)
        }
        compose.onNodeWithText("我的").performClick()
        compose.onNodeWithText("夜航电台").assertIsDisplayed()
        compose.onNodeWithText("书架").performClick()
        assertEquals(0, compose.onAllNodesWithText("夜航电台").fetchSemanticsNodes().size)
    }
}
