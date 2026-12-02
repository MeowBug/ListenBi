package app.cat.listen.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cat.listen.data.model.PlaybackBookmark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarkManagementSheet(
    bookmarks: List<PlaybackBookmark>,
    editingBookmarkId: String?,
    editingBookmarkNote: String,
    onAddBookmark: () -> Unit,
    onOpenBookmark: (PlaybackBookmark) -> Unit,
    onStartRename: (PlaybackBookmark) -> Unit,
    onEditingNoteChanged: (String) -> Unit,
    onConfirmRename: () -> Unit,
    onCancelRename: () -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("书签", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = onAddBookmark) {
                Icon(Icons.Filled.Add, contentDescription = "为当前进度添加书签")
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (bookmarks.isEmpty()) {
                item {
                    Text(
                        text = "还没有书签。点击添加按钮可以保存当前进度。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
            items(bookmarks, key = { it.id }) { bookmark ->
                BookmarkCard(
                    bookmark = bookmark,
                    editing = editingBookmarkId == bookmark.id,
                    editingNote = editingBookmarkNote,
                    onClick = { onOpenBookmark(bookmark) },
                    onStartRename = { onStartRename(bookmark) },
                    onEditingNoteChanged = onEditingNoteChanged,
                    onConfirmRename = onConfirmRename,
                    onCancelRename = onCancelRename,
                    onDelete = { onDelete(bookmark.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun BookmarkCard(
    bookmark: PlaybackBookmark,
    editing: Boolean,
    editingNote: String,
    onClick: () -> Unit,
    onStartRename: () -> Unit,
    onEditingNoteChanged: (String) -> Unit,
    onConfirmRename: () -> Unit,
    onCancelRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text(bookmark.note) },
            supportingContent = {
                Text("第 ${bookmark.segmentIndex + 1} 段 · ${formatDuration(bookmark.positionMs)}")
            },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            modifier = Modifier.clickable(enabled = !editing, onClickLabel = "跳转到书签", onClick = onClick)
        )
        if (editing) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                OutlinedTextField(
                    value = editingNote,
                    onValueChange = onEditingNoteChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("书签名称") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onCancelRename) { Text("取消") }
                    Button(onClick = onConfirmRename) { Text("保存") }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onStartRename) {
                    Icon(Icons.Filled.Edit, contentDescription = "重命名书签")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除书签")
                }
            }
        }
    }
}
