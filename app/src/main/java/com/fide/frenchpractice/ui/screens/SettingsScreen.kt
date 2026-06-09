package com.fide.frenchpractice.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import com.fide.frenchpractice.data.AiMode
import com.fide.frenchpractice.model.DownloadScheduler
import com.fide.frenchpractice.model.DownloadWorker
import com.fide.frenchpractice.model.ModelConfig
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val wifiOnly by viewModel.wifiOnly.collectAsStateWithLifecycle()
    val aiMode by viewModel.aiMode.collectAsStateWithLifecycle()

    val workInfos by remember {
        DownloadScheduler.observe(context).map { it.firstOrNull() }
    }.collectAsStateWithLifecycle(initialValue = null)

    // Refresh "downloaded?" snapshot whenever the work state changes.
    var downloaded by remember { mutableStateOf(viewModel.isModelDownloaded()) }
    val state = workInfos?.state
    val progress = workInfos?.progress?.getInt(DownloadWorker.KEY_PROGRESS, 0) ?: 0
    val isRunning = state == WorkInfo.State.RUNNING || state == WorkInfo.State.ENQUEUED
    if (state == WorkInfo.State.SUCCEEDED) downloaded = viewModel.isModelDownloaded()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- AI mode ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Evaluation mode", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Offline mock works without a model. Local LLM uses the downloaded Qwen model (stub backend in this build).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = aiMode == AiMode.MOCK,
                            onClick = { viewModel.setAiMode(AiMode.MOCK) },
                            label = { Text("Offline mock") }
                        )
                        FilterChip(
                            selected = aiMode == AiMode.LOCAL_LLM,
                            onClick = { viewModel.setAiMode(AiMode.LOCAL_LLM) },
                            label = { Text("Local LLM") }
                        )
                    }
                }
            }

            // --- Model download ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Local model", style = MaterialTheme.typography.titleMedium)
                    Text(
                        ModelConfig.FILE_NAME,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        statusLine(downloaded, viewModel.downloadedBytes()),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    if (isRunning) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                        )
                        Text(
                            "Downloading… $progress%",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { DownloadScheduler.enqueue(context, wifiOnly) },
                            enabled = !isRunning && !downloaded
                        ) { Text(if (downloaded) "Downloaded" else "Download model") }

                        if (isRunning) {
                            OutlinedButton(onClick = { DownloadScheduler.cancel(context) }) {
                                Text("Cancel")
                            }
                        } else if (downloaded) {
                            OutlinedButton(onClick = {
                                viewModel.deleteModel(); downloaded = false
                            }) { Text("Delete") }
                        }
                    }
                }
            }

            // --- WiFi-only ---
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.padding(end = 12.dp)) {
                        Text("WiFi-only download", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Only download when on an unmetered network.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = wifiOnly, onCheckedChange = viewModel::setWifiOnly)
                }
            }
        }
    }
}

private fun statusLine(downloaded: Boolean, bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return when {
        downloaded -> "Status: installed (%.0f MB)".format(mb)
        bytes > 0 -> "Status: partial download (%.0f MB)".format(mb)
        else -> "Status: not downloaded"
    }
}
