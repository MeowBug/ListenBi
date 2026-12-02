package app.cat.listen.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cat.listen.ui.components.ExpressiveHeader
import app.cat.listen.ui.components.ListeningArtwork
import app.cat.listen.ui.theme.FeatureShape
import app.cat.listen.ui.theme.PlaybackButtonShape
import app.cat.listen.data.model.ListenItem

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    innerPadding: PaddingValues,
    onOpenPlayer: () -> Unit,
    onImport: () -> Unit,
    onShowSnackbar: suspend (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.uiMessages.collect { message -> onShowSnackbar(message) }
    }
    LaunchedEffect(viewModel) {
        viewModel.playerOpened.collect { onOpenPlayer() }
    }
    HomeContent(
        state = state,
        innerPadding = innerPadding,
        onImport = onImport,
        onAdd = viewModel::showAddDialog,
        onOpenItem = { item -> viewModel.play(item, openPlayer = true) },
        onToggleItem = viewModel::playOrPause,
        onExpand = viewModel::toggleExpandedItem,
        onCollapse = viewModel::collapseExpandedItem,
        onDelete = viewModel::deleteListenItem,
        modifier = modifier
    )

    if (state.isAddDialogVisible) {
        AddVideoDialog(
            input = state.videoInput,
            isAdding = state.isAddingVideo,
            errorMessage = state.addErrorMessage,
            onInputChanged = viewModel::onVideoInputChanged,
            onConfirm = viewModel::addVideoFromInput,
            onDismiss = viewModel::hideAddDialog
        )
    }
}

@Composable
internal fun HomeContent(
    state: HomeUiState,
    innerPadding: PaddingValues,
    onImport: () -> Unit,
    onAdd: () -> Unit,
    onOpenItem: (ListenItem) -> Unit,
    onToggleItem: (ListenItem) -> Unit,
    onExpand: (String) -> Unit,
    onCollapse: () -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) onCollapse()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .pointerInput(state.expandedItemId) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                    val up = waitForUpOrCancellation(pass = PointerEventPass.Final)
                    if (up != null && !up.isConsumed) {
                        onCollapse()
                    }
                }
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                ExpressiveHeader(title = "书架") {
                    FilledTonalIconButton(
                        onClick = onAdd,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "添加听书条目")
                    }
                }
            }
            if (state.isOpeningItem) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("正在解析音频", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
            }
            state.continueItem?.let { entry ->
                item(key = "continue-listening") {
                    ContinueListeningCard(entry, onOpen = { onOpenItem(entry.listenItem) })
                }
            }
            if (state.shelfItems.isEmpty()) {
                item { EmptyShelf(onAdd = onAdd, onImport = onImport) }
            } else {
                item { Text("我的条目", style = MaterialTheme.typography.titleMedium) }
                items(state.shelfItems, key = { it.listenItem.id }) { item ->
                    val isExpanded = state.expandedItemId == item.listenItem.id
                    ListenItemCard(
                        item = item,
                        expanded = isExpanded,
                        onClick = {
                            onCollapse()
                            onOpenItem(item.listenItem)
                        },
                        onLongClick = { onExpand(item.listenItem.id) },
                        onPlayClick = {
                            onCollapse()
                            onToggleItem(item.listenItem)
                        },
                        onDeleteClick = { onDelete(item.listenItem.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueListeningCard(item: HomeListenItemUiModel, onOpen: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val colors = MaterialTheme.colorScheme
    val pressedTint by animateFloatAsState(
        targetValue = if (pressed) 0.10f else 0f,
        animationSpec = tween(120),
        label = "继续收听按压颜色"
    )
    Surface(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = FeatureShape,
        color = lerp(colors.primaryContainer, colors.onPrimaryContainer, pressedTint),
        contentColor = colors.onPrimaryContainer,
        interactionSource = interactions
    ) {
        BoxWithConstraints {
            val compact = maxWidth < 330.dp || LocalDensity.current.fontScale >= 1.5f
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ListeningArtwork(
                    title = item.listenItem.title,
                    url = item.listenItem.coverUrl,
                    modifier = Modifier.size(if (compact) 56.dp else 104.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("继续收听", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = item.listenItem.title,
                        style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(item.progressText, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(if (compact) 40.dp else 50.dp)
                        .background(MaterialTheme.colorScheme.primary, PlaybackButtonShape)
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
private fun AddVideoDialog(
    input: String,
    isAdding: Boolean,
    errorMessage: String?,
    onInputChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "添加听书条目") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChanged,
                    singleLine = true,
                    label = { Text(text = "BV 号或 av 号") },
                    placeholder = { Text(text = "例如 BV1xx411c7mD 或 av170001") },
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isAdding) {
                Text(text = if (isAdding) "添加中" else "添加")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isAdding) {
                Text(text = "取消")
            }
        }
    )
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ListenItemCard(
    item: HomeListenItemUiModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlayClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false
) {
    val shape = MaterialTheme.shapes.medium
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                interactionSource = null,
                indication = ripple(),
                onClick = onClick,
                onLongClickLabel = if (expanded) "收起条目操作" else "显示条目操作",
                onLongClick = onLongClick
            ),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (item.isNowPlaying) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ListeningArtwork(
                title = item.listenItem.title,
                url = item.listenItem.coverUrl,
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.medium
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.listenItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.listenItem.authorName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.shouldShowProgress) {
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = item.progressText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            androidx.compose.material3.IconButton(onClick = onPlayClick) {
                Icon(
                    imageVector = if (item.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (item.isPlaying) "暂停" else "播放",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(180), expandFrom = Alignment.Top) + fadeIn(tween(140)),
            exit = shrinkVertically(tween(150), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
            label = "书架条目操作"
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 64.dp, end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDeleteClick, enabled = expanded) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(text = "删除")
                }
            }
        }
    }
}

@Composable
private fun EmptyShelf(onAdd: () -> Unit, onImport: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = FeatureShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("添加第一条听书内容", style = MaterialTheme.typography.headlineSmall)
            Text("从 Bilibili 收藏夹选择，或直接输入 BV / av 号。")
            Button(onClick = onImport) { Text("浏览收藏夹") }
            TextButton(onClick = onAdd) { Text("输入 BV / av 号") }
        }
    }
}
