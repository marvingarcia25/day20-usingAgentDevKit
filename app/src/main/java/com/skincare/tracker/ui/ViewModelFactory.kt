package com.skincare.tracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.ui.checkin.CheckinViewModel
import com.skincare.tracker.ui.products.ProductsViewModel
import com.skincare.tracker.ui.timeline.TimelineViewModel

/** Constructs the screen ViewModels with [repository] injected manually (no Hilt/Dagger). */
class ViewModelFactory(private val repository: SkincareRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T = when (modelClass) {
        ProductsViewModel::class.java -> ProductsViewModel(repository) as T
        TimelineViewModel::class.java -> TimelineViewModel(repository) as T
        CheckinViewModel::class.java -> CheckinViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
