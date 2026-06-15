package com.skincare.tracker.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.repository.SkincareRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TimelineViewModel(repository: SkincareRepository) : ViewModel() {

    val dailyLogs: StateFlow<List<DailyLog>> = repository.dailyLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
