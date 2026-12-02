package app.cat.listen.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.testing.deviceMotionScale
import app.cat.listen.ui.theme.ListenBiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeCardActionsTest {
    @get:Rule
    val compose = createComposeRule(effectContext = deviceMotionScale())

    @Test
    fun longPressShowsActionsAndTappingOutsideCollapsesThem() {
        val expanded = mutableStateOf<String?>(null)
        val item = HomeListenItemUiModel(
            listenItem = ListenItem("sample", "", "夜航电台", "示例作者", "", 90_000L, 1, ListenSourceType.SINGLE_VIDEO),
            progressText = "",
            progressFraction = 0f,
            isNowPlaying = false,
            isPlaying = false,
            shouldShowProgress = false
        )
        var opens = 0
        var deletes = 0
        compose.setContent {
            ListenBiTheme(dynamicColor = false) {
                HomeContent(
                    state = HomeUiState(shelfItems = listOf(item), expandedItemId = expanded.value),
                    innerPadding = PaddingValues(),
                    onImport = {},
                    onAdd = {},
                    onOpenItem = { opens++ },
                    onToggleItem = {},
                    onExpand = { expanded.value = it },
                    onCollapse = { expanded.value = null },
                    onDelete = { deletes++; expanded.value = null }
                )
            }
        }

        compose.onNodeWithText("夜航电台").performTouchInput { longClick() }
        compose.onNodeWithText("删除").assertIsDisplayed()
        compose.onNodeWithText("我的条目").performTouchInput { click(center) }
        compose.onNodeWithText("删除").assertDoesNotExist()

        compose.onNodeWithText("夜航电台").performTouchInput { longClick() }
        compose.onNodeWithText("删除").performClick()
        compose.onNodeWithText("删除").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(0, opens)
            assertEquals(1, deletes)
        }
    }
}
