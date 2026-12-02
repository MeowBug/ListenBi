package app.cat.listen.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaybackSpeedSheet(
    currentSpeed: Float,
    appliesOnlyToCurrentBook: Boolean,
    onSpeedChanged: (Float) -> Unit,
    onAppliesOnlyToCurrentBookChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val speedLabel = formatSpeed(currentSpeed)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("播放速度", style = MaterialTheme.typography.titleLarge)
            Text(
                text = speedLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = currentSpeed.coerceIn(0.5f, 3f),
                onValueChange = { onSpeedChanged((it * 10).roundToInt() / 10f) },
                valueRange = 0.5f..3f,
                steps = 24,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "播放速度"
                        stateDescription = speedLabel
                    }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("仅用于本书", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (appliesOnlyToCurrentBook) "只保存到当前听书条目" else "保存为全局播放速度",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = appliesOnlyToCurrentBook,
                    onCheckedChange = onAppliesOnlyToCurrentBookChanged,
                    modifier = Modifier.semantics { contentDescription = "仅用于本书" }
                )
            }
        }
    }
}
