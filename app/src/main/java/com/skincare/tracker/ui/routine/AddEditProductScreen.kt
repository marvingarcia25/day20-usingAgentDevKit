package com.skincare.tracker.ui.routine

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.TimeOfDay
import com.skincare.tracker.data.photo.buildPhotoRelativePath
import com.skincare.tracker.data.photo.copyPhotoToStorage
import com.skincare.tracker.data.repository.isValidProductName
import com.skincare.tracker.ui.nav.Destinations
import java.io.File

/** Add a new product when [productId] is [Destinations.NEW_ID], otherwise edit the existing one. */
@Composable
fun AddEditProductScreen(productId: Long, viewModel: RoutineViewModel, onDone: () -> Unit) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val existingProduct = remember(productId, products) {
        products.find { it.id == productId }
    }

    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ProductType.OTHER) }
    var timeOfDay by remember { mutableStateOf(TimeOfDay.MORNING) }
    var imagePath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingProduct) {
        existingProduct?.let { product ->
            name = product.name
            brand = product.brand.orEmpty()
            type = product.type
            timeOfDay = product.timeOfDay
            imagePath = product.imagePath
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.openInputStream(uri)?.use { input ->
            val relativePath = buildPhotoRelativePath()
            imagePath = copyPhotoToStorage(input, context.filesDir, relativePath)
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
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name *") },
                isError = !isValidProductName(name) && name.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Brand") },
                modifier = Modifier.fillMaxWidth()
            )

            ProductTypeDropdown(selected = type, onSelected = { type = it })

            TimeOfDaySelector(selected = timeOfDay, onSelected = { timeOfDay = it })

            PhotoPicker(
                imagePath = imagePath,
                onPickPhoto = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            Button(
                enabled = isValidProductName(name),
                onClick = {
                    viewModel.saveProduct(
                        Product(
                            id = existingProduct?.id ?: 0L,
                            name = name.trim(),
                            brand = brand.ifBlank { null },
                            type = type,
                            timeOfDay = timeOfDay,
                            imagePath = imagePath,
                            sortOrder = existingProduct?.sortOrder ?: 0,
                            createdAt = existingProduct?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                    onDone()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }

            if (existingProduct != null) {
                OutlinedButton(
                    onClick = {
                        viewModel.deleteProduct(existingProduct)
                        onDone()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductTypeDropdown(selected: ProductType, onSelected: (ProductType) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ProductType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    onClick = {
                        onSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeOfDaySelector(selected: TimeOfDay, onSelected: (TimeOfDay) -> Unit) {
    Column {
        Text("Time of day")
        TimeOfDay.entries.forEach { option ->
            val label = when (option) {
                TimeOfDay.MORNING -> "Morning"
                TimeOfDay.EVENING -> "Evening"
                TimeOfDay.BOTH -> "Both"
            }
            TimeOfDayOption(label = label, isSelected = selected == option, onClick = { onSelected(option) })
        }
    }
}

@Composable
private fun TimeOfDayOption(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        Text(text = label)
    }
}

@Composable
private fun PhotoPicker(imagePath: String?, onPickPhoto: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        imagePath?.let { path ->
            AsyncImage(
                model = File(LocalContext.current.filesDir, path),
                contentDescription = "Product photo",
                modifier = Modifier.size(96.dp)
            )
        }
        OutlinedButton(onClick = onPickPhoto) {
            Text(if (imagePath == null) "Add photo" else "Replace photo")
        }
    }
}
