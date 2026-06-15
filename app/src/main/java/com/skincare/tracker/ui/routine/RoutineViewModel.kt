package com.skincare.tracker.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.data.repository.isValidProductName
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Backs the Routine tab and the Add/Edit Product screen. */
class RoutineViewModel(private val repository: SkincareRepository) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    val products: StateFlow<List<Product>> = repository.products.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    /** Product IDs already checked off for today. */
    val completedProductIds: StateFlow<List<Long>> = repository.completedProductIdsForDate(today).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    /** Toggles today's completion state for [product]. */
    fun setCompleted(product: Product, isDone: Boolean) {
        viewModelScope.launch { repository.setRoutineCompletion(product.id, today, isDone) }
    }

    /** Saves [product] if its name is non-blank; inserts when [Product.id] is 0, otherwise updates. */
    fun saveProduct(product: Product) {
        if (!isValidProductName(product.name)) return

        viewModelScope.launch {
            if (product.id == 0L) {
                repository.addProduct(product)
            } else {
                repository.updateProduct(product)
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { repository.deleteProduct(product) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
