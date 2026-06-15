package com.skincare.tracker.ui.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.TimeOfDay
import com.skincare.tracker.data.repository.productsForTimeOfDay
import com.skincare.tracker.ui.theme.MoonIcon
import com.skincare.tracker.ui.theme.SunIcon
import java.io.File

/** "My Routine": Morning/Evening tabs of products, each with a check-off for today. */
@Composable
fun RoutineScreen(viewModel: RoutineViewModel, onAddProduct: () -> Unit, onEditProduct: (Long) -> Unit) {
    val products by viewModel.products.collectAsState()
    val completedProductIds by viewModel.completedProductIds.collectAsState()
    var selectedTimeOfDay by remember { mutableStateOf(TimeOfDay.MORNING) }

    val visibleProducts = productsForTimeOfDay(products, selectedTimeOfDay)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "My Routine",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )

            TimeOfDaySegmentedControl(
                selected = selectedTimeOfDay,
                onSelected = { selectedTimeOfDay = it },
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visibleProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        timeOfDayContext = selectedTimeOfDay,
                        isCompleted = product.id in completedProductIds,
                        onClick = { onEditProduct(product.id) },
                        onToggleCompleted = { isDone -> viewModel.setCompleted(product, isDone) }
                    )
                }
            }

            Button(
                onClick = onAddProduct,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("+ Add Product")
            }
        }
    }
}

@Composable
private fun TimeOfDaySegmentedControl(
    selected: TimeOfDay,
    onSelected: (TimeOfDay) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SegmentedOption("Morning", isSelected = selected == TimeOfDay.MORNING, onClick = { onSelected(TimeOfDay.MORNING) })
        SegmentedOption("Evening", isSelected = selected == TimeOfDay.EVENING, onClick = { onSelected(TimeOfDay.EVENING) })
    }
}

@Composable
private fun SegmentedOption(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val background = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ProductCard(
    product: Product,
    timeOfDayContext: TimeOfDay,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleCompleted: (Boolean) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProductThumbnail(product)

            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.type.displayName, style = MaterialTheme.typography.titleMedium)
                val subtitle = listOfNotNull(product.brand, product.name).joinToString(" ")
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            TimeOfDayIcon(timeOfDayContext)

            CompletionCheckbox(isCompleted = isCompleted, onToggle = onToggleCompleted)
        }
    }
}

@Composable
private fun ProductThumbnail(product: Product) {
    val size = 48.dp
    if (product.imagePath != null) {
        AsyncImage(
            model = File(LocalContext.current.filesDir, product.imagePath),
            contentDescription = product.name,
            modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconForProductType(product.type),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

private fun iconForProductType(type: ProductType): ImageVector = when (type) {
    ProductType.CLEANSER -> Icons.Filled.Favorite
    ProductType.TONER -> Icons.Filled.Refresh
    ProductType.SERUM -> Icons.Filled.Star
    ProductType.TREATMENT -> Icons.Filled.Build
    ProductType.MOISTURIZER -> Icons.Filled.AccountCircle
    ProductType.SPF -> Icons.Filled.Warning
    ProductType.OTHER -> Icons.Filled.MoreVert
}

@Composable
private fun TimeOfDayIcon(timeOfDay: TimeOfDay) {
    val icon = if (timeOfDay == TimeOfDay.EVENING) MoonIcon else SunIcon
    Icon(
        imageVector = icon,
        contentDescription = if (timeOfDay == TimeOfDay.EVENING) "Evening" else "Morning",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
    )
}

@Composable
private fun CompletionCheckbox(isCompleted: Boolean, onToggle: (Boolean) -> Unit) {
    val background = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(background)
            .clickable { onToggle(!isCompleted) },
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Completed",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
