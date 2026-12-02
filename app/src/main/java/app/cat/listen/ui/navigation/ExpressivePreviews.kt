package app.cat.listen.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.ui.favorites.FavoritesContent
import app.cat.listen.ui.favorites.FavoritesUiState
import app.cat.listen.ui.home.HomeContent
import app.cat.listen.ui.home.HomeListenItemUiModel
import app.cat.listen.ui.home.HomeUiState
import app.cat.listen.ui.settings.SettingsContent
import app.cat.listen.ui.settings.SettingsUiState
import app.cat.listen.ui.theme.ListenBiTheme

private val sample = HomeListenItemUiModel(
    listenItem = ListenItem(
        id = "preview",
        sourceFavoriteItemId = "",
        title = "夜航电台",
        authorName = "示例作者",
        coverUrl = "",
        totalDurationMs = 4_530_000L,
        segmentCount = 3,
        sourceType = ListenSourceType.MULTI_PART_VIDEO
    ),
    progressText = "第 2/3 段 · 15/75 分钟",
    progressFraction = 0.21f,
    isNowPlaying = true,
    isPlaying = true,
    shouldShowProgress = true,
    segmentIndex = 1
)

@Preview(name = "书架", widthDp = 393, heightDp = 760)
@Preview(name = "书架 · 小屏大字", widthDp = 320, heightDp = 560, fontScale = 2f)
@Composable
private fun ExpressiveShelfPreview() {
    ShelfPreview(
        HomeUiState(
            shelfItems = listOf(
                sample,
                sample.copy(
                    listenItem = sample.listenItem.copy(id = "preview-2", title = "长安夜话"),
                    isNowPlaying = false,
                    isPlaying = false,
                    shouldShowProgress = false
                )
            ),
            continueItem = sample
        )
    )
}

@Preview(name = "书架 · 空态", widthDp = 393, heightDp = 760)
@Composable
private fun EmptyShelfPreview() {
    ShelfPreview(HomeUiState(), theme = AppThemeMode.DEFAULT)
}

@Composable
private fun ShelfPreview(state: HomeUiState, theme: AppThemeMode = AppThemeMode.NIGHT) {
    PreviewFrame(ListenBiDestination.Home, theme) { padding ->
        HomeContent(
            state = state,
            innerPadding = padding,
            onImport = {},
            onAdd = {},
            onOpenItem = {},
            onToggleItem = {},
            onExpand = {},
            onCollapse = {},
            onDelete = {}
        )
    }
}

@Preview(name = "收藏夹 · 条目", widthDp = 393, heightDp = 760)
@Composable
private fun ExpressiveFavoritesPreview() {
    FavoritesPreview(
        FavoritesUiState(
            selectedCollectionId = "preview",
            selectedCollectionTitle = "听书清单",
            collections = listOf(FavoriteCollection("preview", "听书清单", "", "", 2)),
            items = listOf(
                FavoriteItem("first", "preview", "山河与故人", "示例作者", "", 645_000L, 0L, true, 4),
                FavoriteItem("second", "preview", "落日以后", "示例作者", "", 4_320_000L, 0L, false, 1)
            )
        )
    )
}

@Preview(name = "收藏夹 · 登录", widthDp = 393, heightDp = 760)
@Composable
private fun FavoritesLoginPreview() {
    FavoritesPreview(FavoritesUiState(isLoginRequired = true, errorMessage = "请登录后读取你的收藏夹。"))
}

@Preview(name = "收藏夹 · 加载", widthDp = 393, heightDp = 760)
@Composable
private fun FavoritesLoadingPreview() {
    FavoritesPreview(FavoritesUiState(isLoadingCollections = true))
}

@Preview(name = "收藏夹 · 失败", widthDp = 393, heightDp = 760)
@Composable
private fun FavoritesErrorPreview() {
    FavoritesPreview(FavoritesUiState(errorMessage = "收藏夹请求暂时失败，请稍后重试。"))
}

@Composable
private fun FavoritesPreview(state: FavoritesUiState) {
    PreviewFrame(ListenBiDestination.Favorites) { padding ->
        FavoritesContent(state, padding, onRefresh = {}, onOpenAccount = {}, onSelectCollection = {}, onReturn = {}, onPlay = {})
    }
}

@Preview(name = "我的", widthDp = 393, heightDp = 760)
@Composable
private fun ExpressiveSettingsPreview() {
    PreviewFrame(ListenBiDestination.Profile) { padding ->
        SettingsContent(
            state = SettingsUiState(themeMode = AppThemeMode.NIGHT),
            versionName = "1.0.1",
            innerPadding = padding,
            onLogin = {},
            onSelectTheme = {},
            onToggleBackground = {},
            onToggleFilter = {},
            onEditFilter = {},
            onOpenProject = {}
        )
    }
}

@Composable
private fun PreviewFrame(
    destination: ListenBiDestination,
    theme: AppThemeMode = AppThemeMode.NIGHT,
    content: @Composable (PaddingValues) -> Unit
) {
    ListenBiTheme(themeMode = theme, dynamicColor = false) {
        Scaffold(
            bottomBar = { ListenBiBottomBar(destination.route, sample, {}, {}, {}) },
            content = content
        )
    }
}
