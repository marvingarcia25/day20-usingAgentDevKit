package com.skincare.tracker.ui.checkin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skincare.tracker.data.photo.buildPhotoRelativePath
import com.skincare.tracker.data.photo.copyPhotoToStorage
import com.skincare.tracker.data.repository.SEVERITY_MAX
import java.io.File
import java.time.LocalDate

/** Daily skin check-in: severity sliders, notes, and an optional photo for today's log. */
@Composable
fun CheckinScreen(viewModel: CheckinViewModel, onDone: () -> Unit) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }

    var irritation by remember { mutableStateOf(0f) }
    var breakout by remember { mutableStateOf(0f) }
    var notes by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(today) {
        viewModel.loadLogForDate(today) { existing ->
            if (existing != null) {
                irritation = existing.irritation.toFloat()
                breakout = existing.breakout.toFloat()
                notes = existing.notes.orEmpty()
                photoPath = existing.photoPath
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { input ->
            val relativePath = buildPhotoRelativePath()
            photoPath = copyPhotoToStorage(input, context.filesDir, relativePath)
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Check-in for $today")

            SeveritySlider(label = "Irritation", value = irritation, onValueChange = { irritation = it })
            SeveritySlider(label = "Breakout", value = breakout, onValueChange = { breakout = it })

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth()
            )

            photoPath?.let { path ->
                AsyncImage(
                    model = File(context.filesDir, path),
                    contentDescription = "Selected photo",
                    modifier = Modifier.size(120.dp)
                )
            }

            Button(onClick = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Text(if (photoPath == null) "Add photo" else "Replace photo")
            }

            Button(onClick = {
                viewModel.saveCheckin(
                    date = today,
                    irritation = irritation.toInt(),
                    breakout = breakout.toInt(),
                    notes = notes.ifBlank { null },
                    photoPath = photoPath
                )
                onDone()
            }) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun SeveritySlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text(text = "$label: ${value.toInt()}")
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..SEVERITY_MAX.toFloat(),
            steps = SEVERITY_MAX - 1
        )
    }
}
