package app.cat.listen.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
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
        items(state.entries, key = { "library-entry-${it.listenItem.id}" }) { entry ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = entry.listenItem.title, style = MaterialTheme.typography.titleMedium)
                    Text(text = entry.progressSummary, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "书签 ${entry.bookmarkCount} 个",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(onClick = { viewModel.play(entry.listenItem) }) {
                        Text("从这里开始收听")
                    }
                }
            }
        }
    }
}
