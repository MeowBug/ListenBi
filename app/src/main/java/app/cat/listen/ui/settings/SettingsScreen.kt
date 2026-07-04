package app.cat.listen.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Text(
                text = "我的",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            ProfileCard(statusText = state.statusText)
        }
        item {
            CookieCard(
                cookieInput = state.cookieInput,
                isChecking = state.isChecking,
                onCookieChanged = viewModel::onCookieChanged,
                onSaveCookie = viewModel::saveCookie,
                onCheckLogin = viewModel::checkLogin
            )
        }
        item {
            SettingRow(
                icon = Icons.Filled.CloudOff,
                title = "第三方工具",
                value = "非 Bilibili 官方产品"
            )
        }
        item {
            SettingRow(
                icon = Icons.Filled.Storage,
                title = "持久化配置",
                value = "Cookie 使用 DataStore 本地保存"
            )
        }
        item {
            SettingRow(
                icon = Icons.Filled.Settings,
                title = "后台播放",
                value = if (state.backgroundPlaybackEnabled) {
                    "返回播放页后继续播放"
                } else {
                    "返回播放页时保存进度并暂停"
                },
                trailing = {
                    Switch(
                        checked = state.backgroundPlaybackEnabled,
                        onCheckedChange = viewModel::setBackgroundPlaybackEnabled
                    )
                }
            )
        }
        item {
            SettingRow(
                icon = Icons.Filled.Info,
                title = "版本",
                value = "一期 API 接入版"
            )
        }
    }
}

@Composable
private fun ProfileCard(
    statusText: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "本地用户",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CookieCard(
    cookieInput: String,
    isChecking: Boolean,
    onCookieChanged: (String) -> Unit,
    onSaveCookie: () -> Unit,
    onCheckLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Bilibili Cookie",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = cookieInput,
                onValueChange = onCookieChanged,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                label = { Text(text = "手动粘贴 Cookie") },
                supportingText = {
                    Text(text = "可粘贴完整 Cookie，或只粘贴 SESSDATA 的值。仅保存在本机。")
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSaveCookie,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "保存")
                }
                Button(
                    onClick = onCheckLogin,
                    enabled = !isChecking,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = if (isChecking) "检查中" else "检查登录")
                }
            }
        }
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
    Card(modifier = modifier.fillMaxWidth()) {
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
