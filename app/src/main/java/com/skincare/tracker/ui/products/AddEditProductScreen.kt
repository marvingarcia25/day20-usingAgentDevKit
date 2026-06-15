package com.skincare.tracker.ui.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductCategory
import com.skincare.tracker.data.repository.isValidProductName
import com.skincare.tracker.ui.nav.Destinations

/** Add a new product when [productId] is [Destinations.NEW_ID], otherwise edit the existing one. */
@Composable
fun AddEditProductScreen(productId: Long, viewModel: ProductsViewModel, onDone: () -> Unit) {
    val products by viewModel.products.collectAsState()
    val existingProduct = remember(productId, products) {
        products.find { it.id == productId }
    }

    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ProductCategory.OTHER) }
    var ingredients by remember { mutableStateOf(listOf<String>()) }
    var newIngredient by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }

    LaunchedEffect(existingProduct) {
        existingProduct?.let { product ->
            name = product.name
            brand = product.brand.orEmpty()
            category = product.category
            ingredients = product.ingredients
            notes = product.notes.orEmpty()
            isActive = product.isActive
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

            CategoryDropdown(selected = category, onSelected = { category = it })

            IngredientEditor(
                ingredients = ingredients,
                newIngredient = newIngredient,
                onNewIngredientChange = { newIngredient = it },
                onAddIngredient = {
                    if (newIngredient.isNotBlank()) {
                        ingredients = ingredients + newIngredient.trim()
                        newIngredient = ""
                    }
                },
                onRemoveIngredient = { ingredient -> ingredients = ingredients - ingredient }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Active")
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Button(
                enabled = isValidProductName(name),
                onClick = {
                    viewModel.saveProduct(
                        Product(
                            id = existingProduct?.id ?: 0L,
                            name = name.trim(),
                            brand = brand.ifBlank { null },
                            category = category,
                            ingredients = ingredients,
                            notes = notes.ifBlank { null },
                            isActive = isActive,
                            createdAt = existingProduct?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                    onDone()
                }
            ) {
                Text("Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(selected: ProductCategory, onSelected: (ProductCategory) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ProductCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        onSelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun IngredientEditor(
    ingredients: List<String>,
    newIngredient: String,
    onNewIngredientChange: (String) -> Unit,
    onAddIngredient: () -> Unit,
    onRemoveIngredient: (String) -> Unit
) {
    Column {
        Text("Active ingredients")
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newIngredient,
                onValueChange = onNewIngredientChange,
                label = { Text("Add ingredient") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAddIngredient) {
                Text("Add")
            }
        }
        if (ingredients.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ingredients.forEach { ingredient ->
                    AssistChip(
                        onClick = { onRemoveIngredient(ingredient) },
                        label = { Text(ingredient) }
                    )
                }
            }
        }
    }
}
