package com.skincare.tracker.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.data.repository.isValidProductName
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductsViewModel(private val repository: SkincareRepository) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.products.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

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

    fun setActive(product: Product, isActive: Boolean) {
        viewModelScope.launch { repository.updateProduct(product.copy(isActive = isActive)) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
