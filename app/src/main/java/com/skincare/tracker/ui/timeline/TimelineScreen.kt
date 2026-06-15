package com.skincare.tracker.ui.timeline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skincare.tracker.data.local.DailyLog
import java.io.File

private val SEVERITY_LABELS = listOf("None", "Mild", "Moderate", "Noticeable", "Severe", "Worst")

@Composable
fun TimelineScreen(viewModel: TimelineViewModel, onAddCheckin: () -> Unit) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCheckin) {
                Icon(Icons.Filled.Add, contentDescription = "Add check-in")
            }
        }
    ) { innerPadding ->
        if (dailyLogs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No check-ins yet. Tap + to log today's skin.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dailyLogs, key = { it.id }) { log ->
                    DailyLogCard(log)
                }
            }
        }
    }
}

@Composable
private fun DailyLogCard(log: DailyLog) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = log.date.toString(), style = MaterialTheme.typography.titleMedium)
            Text(text = "Irritation: ${SEVERITY_LABELS[log.irritation]}")
            Text(text = "Breakout: ${SEVERITY_LABELS[log.breakout]}")
            log.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                Text(text = notes, style = MaterialTheme.typography.bodySmall)
            }
            log.photoPath?.let { path ->
                AsyncImage(
                    model = File(LocalContext.current.filesDir, path),
                    contentDescription = "Check-in photo",
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}
