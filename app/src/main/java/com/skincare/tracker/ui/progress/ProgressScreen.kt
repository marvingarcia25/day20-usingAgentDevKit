package com.skincare.tracker.ui.progress

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skincare.tracker.R
import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.photo.buildPhotoRelativePath
import com.skincare.tracker.data.photo.copyPhotoToStorage
import com.skincare.tracker.data.repository.ProgressPhotoGroup
import com.skincare.tracker.data.repository.ProgressTimeRange
import java.io.File
import java.time.format.DateTimeFormatter

private val DAY_CAPTION_FORMATTER = DateTimeFormatter.ofPattern("MMM d")
private const val GRID_COLUMNS = 3

/** "Progress Photos": a 3-column grid of photos grouped by month, filtered by a time range. */
@Composable
fun ProgressScreen(viewModel: ProgressViewModel) {
    val context = LocalContext.current
    val photoGroups by viewModel.photoGroups.collectAsState()
    val selectedRange by viewModel.selectedRange.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { input ->
            val relativePath = buildPhotoRelativePath()
            val storedPath = copyPhotoToStorage(input, context.filesDir, relativePath)
            viewModel.addPhoto(storedPath)
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add progress photo")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = "Progress Photos",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            TimeRangeSegmentedControl(
                selected = selectedRange,
                onSelected = viewModel::selectRange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            PhotoGrid(photoGroups = photoGroups, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun TimeRangeSegmentedControl(
    selected: ProgressTimeRange,
    onSelected: (ProgressTimeRange) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ProgressTimeRange.entries.forEach { range ->
            TimeRangeChip(label = rangeLabel(range), isSelected = range == selected, onClick = { onSelected(range) })
        }
    }
}

private fun rangeLabel(range: ProgressTimeRange): String = when (range) {
    ProgressTimeRange.ONE_MONTH -> "1M"
    ProgressTimeRange.THREE_MONTHS -> "3M"
    ProgressTimeRange.SIX_MONTHS -> "6M"
    ProgressTimeRange.ONE_YEAR -> "1Y"
}

@Composable
private fun TimeRangeChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val background = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PhotoGrid(photoGroups: List<ProgressPhotoGroup>, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        photoGroups.forEach { group ->
            item(span = { GridItemSpan(GRID_COLUMNS) }) {
                Text(
                    text = group.label,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            items(group.photos, key = { it.id }) { photo ->
                ProgressPhotoCell(photo)
            }
        }
    }
}

@Composable
private fun ProgressPhotoCell(photo: ProgressPhoto) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium)
        ) {
            if (photo.path != null) {
                AsyncImage(
                    model = File(LocalContext.current.filesDir, photo.path),
                    contentDescription = "Progress photo from ${photo.date}",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.placeholder_photo),
                    contentDescription = "Progress photo placeholder for ${photo.date}",
                    tint = Color.Unspecified,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Text(
            text = photo.date.format(DAY_CAPTION_FORMATTER),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
