package com.skincare.tracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.ui.progress.ProgressViewModel
import com.skincare.tracker.ui.routine.RoutineViewModel
import com.skincare.tracker.ui.skinlog.SkinLogViewModel

/** Constructs the screen ViewModels with [repository] injected manually (no Hilt/Dagger). */
class ViewModelFactory(private val repository: SkincareRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T = when (modelClass) {
        RoutineViewModel::class.java -> RoutineViewModel(repository) as T
        SkinLogViewModel::class.java -> SkinLogViewModel(repository) as T
        ProgressViewModel::class.java -> ProgressViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
