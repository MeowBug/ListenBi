package app.cat.listen.ui.favorites

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.ui.components.ExpressiveHeader
import app.cat.listen.ui.components.ListeningArtwork
import app.cat.listen.ui.theme.FeatureShape

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    innerPadding: PaddingValues,
    onOpenPlayer: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.selectedCollectionId != null, onBack = viewModel::returnToCollections)
    LaunchedEffect(viewModel) {
        viewModel.playbackStarted.collect { onOpenPlayer() }
    }
    FavoritesContent(
        state = state,
        innerPadding = innerPadding,
        onRefresh = viewModel::refreshVisibleCollection,
        onOpenAccount = onOpenAccount,
        onSelectCollection = viewModel::selectCollection,
        onReturn = viewModel::returnToCollections,
        onPlay = viewModel::playFromFavorite,
        modifier = modifier
    )
}

@Composable
internal fun FavoritesContent(
    state: FavoritesUiState,
    innerPadding: PaddingValues,
    onRefresh: () -> Unit,
    onOpenAccount: () -> Unit,
    onSelectCollection: (String) -> Unit,
    onReturn: () -> Unit,
    onPlay: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = state.selectedCollectionId != null
    val loading = state.isLoadingCollections || state.isLoadingItems || state.isResolvingPlayback
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 20.dp)
    ) {
        item {
            ExpressiveHeader(title = "收藏夹") {
                FilledTonalIconButton(
                    onClick = onRefresh,
                    enabled = !loading,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "刷新收藏夹")
                }
            }
        }

        if (selected) {
            item {
                CollectionHeading(
                    title = state.selectedCollectionTitle ?: "收藏内容",
                    onReturn = onReturn
                )
            }
        }

        when {
            loading -> item {
                Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when {
                            state.isResolvingPlayback -> "正在解析音频"
                            selected -> "正在读取收藏内容"
                            else -> "正在读取 Bilibili 收藏夹"
                        }
                    )
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }

            state.errorMessage != null -> item {
                FavoritesMessage(
                    title = if (state.isLoginRequired) "连接 Bilibili 账号" else "暂时无法完成操作",
                    message = state.errorMessage,
                    isError = !state.isLoginRequired,
                    action = if (state.isLoginRequired) "前往登录" else "重试",
                    onAction = if (state.isLoginRequired) onOpenAccount else onRefresh
                )
            }

            selected && state.items.isEmpty() -> item {
                FavoritesMessage("当前收藏夹为空", "切换收藏夹或刷新查看最新内容。", action = "切换收藏夹", onAction = onReturn)
            }

            !selected && state.collections.isEmpty() -> item {
                FavoritesMessage("暂无收藏夹", "检查 Bilibili 收藏或「我的」中的收藏夹显示设置。", action = "刷新", onAction = onRefresh)
            }
        }

        if (selected) {
            items(state.items, key = { it.id }) { item ->
                FavoriteItemCard(item, enabled = !loading, onClick = { onPlay(item) })
            }
        } else {
            items(state.collections, key = { it.id }) { collection ->
                CollectionCard(collection, enabled = !loading, onClick = { onSelectCollection(collection.id) })
            }
        }
    }
}

@Composable
private fun CollectionHeading(title: String, onReturn: () -> Unit) {
    Surface(
        onClick = onReturn,
        modifier = Modifier.fillMaxWidth(),
        shape = FeatureShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("切换收藏夹", style = MaterialTheme.typography.labelLarge)
                Text(title, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

@Composable
private fun FavoritesMessage(
    title: String,
    message: String,
    action: String,
    onAction: () -> Unit,
    isError: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = FeatureShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun CollectionCard(collection: FavoriteCollection, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.padding(10.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(collection.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = listOf("${collection.itemCount} 条", collection.description)
                        .filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun FavoriteItemCard(item: FavoriteItem, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ListeningArtwork(
                title = item.title,
                url = item.coverUrl,
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.medium
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val segments = if (item.isMultiPart) "${item.partCount} 段" else "单视频"
                Text(
                    text = "$segments · ${item.durationMs / 60_000L} 分钟 · ${item.uploaderName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
