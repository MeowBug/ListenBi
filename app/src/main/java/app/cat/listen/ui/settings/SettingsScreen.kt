package app.cat.listen.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.cat.listen.ui.components.ExpressiveHeader
import app.cat.listen.ui.theme.FeatureShape
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.data.model.FavoriteCollection
import coil.compose.AsyncImage

private const val GITHUB_URL = "https://github.com/MeowBug/ListenBi"

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.saveQrCodeImage()
        }
    }

    SettingsContent(
        state = state,
        versionName = versionName,
        innerPadding = innerPadding,
        onLogin = viewModel::startQrLogin,
        onSelectTheme = viewModel::openThemeDialog,
        onToggleBackground = viewModel::setBackgroundPlaybackEnabled,
        onToggleFilter = viewModel::setFavoriteFilterEnabled,
        onEditFilter = viewModel::openFavoriteFilterDialog,
        onOpenProject = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
        },
        modifier = modifier
    )

    if (state.isQrDialogVisible) {
        QrLoginDialog(
            qrBitmap = state.qrBitmap,
            statusText = state.qrStatusText,
            savedMessage = state.qrSavedMessage,
            isGenerating = state.isGeneratingQr,
            isPolling = state.isPollingQr,
            onSave = {
                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                    context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    viewModel.saveQrCodeImage()
                } else {
                    storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            },
            onRefresh = viewModel::startQrLogin,
            onDismiss = viewModel::closeQrDialog
        )
    }

    if (state.isFavoriteFilterDialogVisible) {
        FavoriteFilterDialog(
            collections = state.filterCollections,
            selectedIds = state.selectedFavoriteCollectionIds,
            isLoading = state.isLoadingFilterCollections,
            errorMessage = state.filterErrorMessage,
            onToggleCollection = viewModel::toggleFavoriteCollection,
            onDismiss = viewModel::closeFavoriteFilterDialog
        )
    }

    if (state.isThemeDialogVisible) {
        ThemeModeDialog(
            selectedMode = state.themeMode,
            onSelectMode = viewModel::setThemeMode,
            onDismiss = viewModel::closeThemeDialog
        )
    }
}

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    versionName: String,
    innerPadding: PaddingValues,
    onLogin: () -> Unit,
    onSelectTheme: () -> Unit,
    onToggleBackground: (Boolean) -> Unit,
    onToggleFilter: (Boolean) -> Unit,
    onEditFilter: () -> Unit,
    onOpenProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item { ExpressiveHeader(title = "我的") }
        item {
            ProfileCard(
                userName = if (state.isLoggedIn) state.userName else "Bilibili 账号",
                faceUrl = state.userFaceUrl,
                statusText = if (state.isLoggedIn) state.loginStatusText else "${state.loginStatusText} · 扫码登录",
                onClick = onLogin
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("外观与播放", style = MaterialTheme.typography.titleMedium)
                SettingRow(
                    icon = Icons.Filled.DarkMode,
                    title = "主题方案",
                    value = state.themeMode.label,
                    modifier = Modifier.clickable(onClick = onSelectTheme)
                )
                SettingRow(
                    icon = Icons.Filled.Settings,
                    title = "后台播放",
                    value = if (state.backgroundPlaybackEnabled) {
                        "离开播放器后继续播放"
                    } else {
                        "离开播放器后保存进度并暂停"
                    },
                    trailing = {
                        Switch(
                            checked = state.backgroundPlaybackEnabled,
                            onCheckedChange = onToggleBackground,
                            modifier = Modifier.semantics { contentDescription = "后台播放" }
                        )
                    }
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("收藏夹", style = MaterialTheme.typography.titleMedium)
                FavoriteFilterCard(
                    enabled = state.favoriteFilterEnabled,
                    isLoggedIn = state.isLoggedIn,
                    onEnabledChange = onToggleFilter,
                    onClick = onEditFilter,
                    selectedCount = state.selectedFavoriteCollectionIds.size
                )
            }
        }
        item {
            SettingRow(
                icon = Icons.Filled.Code,
                title = "ListenBi · 第三方听书工具",
                value = formatVersionSummary(versionName),
                modifier = Modifier.clickable(onClick = onOpenProject)
            )
        }
    }
}

internal fun formatVersionSummary(versionName: String): String {
    return "当前版本 $versionName"
}

@Composable
private fun ProfileCard(
    userName: String,
    faceUrl: String,
    statusText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "扫码登录", onClick = onClick),
        shape = FeatureShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (faceUrl.isNotBlank()) {
                AsyncImage(
                    model = faceUrl,
                    contentDescription = userName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
            } else {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.padding(12.dp))
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(Icons.Filled.QrCode, contentDescription = null, modifier = Modifier.padding(10.dp))
            }
        }
    }
}

@Composable
private fun FavoriteFilterCard(
    enabled: Boolean,
    isLoggedIn: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    selectedCount: Int,
    modifier: Modifier = Modifier
) {
    val canOpen = enabled && isLoggedIn
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (canOpen) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "收藏夹筛选", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = when {
                            !isLoggedIn -> "登录后可选择展示哪些收藏夹"
                            enabled -> "已选择 $selectedCount 个收藏夹，点击修改"
                            else -> "默认展示全部收藏夹"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onEnabledChange,
                    enabled = isLoggedIn,
                    modifier = Modifier.semantics { contentDescription = "收藏夹筛选" }
                )
            }
        }
    }
}

@Composable
private fun FavoriteFilterDialog(
    collections: List<FavoriteCollection>,
    selectedIds: Set<String>,
    isLoading: Boolean,
    errorMessage: String?,
    onToggleCollection: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "选择收藏夹") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    isLoading -> LoadingRow(text = "正在读取收藏夹")
                    errorMessage != null -> Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    collections.isEmpty() -> Text(
                        text = "暂无可选择收藏夹",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> collections.forEach { collection ->
                        FavoriteFilterRow(
                            collection = collection,
                            selected = collection.id in selectedIds,
                            onClick = { onToggleCollection(collection.id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "完成")
            }
        }
    )
}

@Composable
private fun FavoriteFilterRow(
    collection: FavoriteCollection,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = collection.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${collection.itemCount} 条",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QrLoginDialog(
    qrBitmap: android.graphics.Bitmap?,
    statusText: String,
    savedMessage: String?,
    isGenerating: Boolean,
    isPolling: Boolean,
    onSave: () -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Bilibili 扫码登录") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "登录二维码",
                        modifier = Modifier.size(220.dp)
                    )
                } else if (isGenerating) {
                    CircularProgressIndicator()
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPolling) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                savedMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSave,
                enabled = qrBitmap != null
            ) {
                Text(text = "保存到相册")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onRefresh, enabled = !isGenerating) {
                    Text(text = "刷新")
                }
                TextButton(onClick = onDismiss) {
                    Text(text = "关闭")
                }
            }
        }
    )
}

@Composable
private fun ThemeModeDialog(
    selectedMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "主题方案") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMode(mode) }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (mode == selectedMode) {
                                Icons.Filled.CheckBox
                            } else {
                                Icons.Filled.CheckBoxOutlineBlank
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    )
}

@Composable
private fun LoadingRow(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            trailing?.invoke()
        }
    }
}
