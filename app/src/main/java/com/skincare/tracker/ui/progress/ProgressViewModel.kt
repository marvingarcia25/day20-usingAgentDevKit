package com.skincare.tracker.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.repository.ProgressPhotoGroup
import com.skincare.tracker.data.repository.ProgressTimeRange
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.data.repository.filterPhotosByRange
import com.skincare.tracker.data.repository.groupPhotosByMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Backs the Progress tab: photo grid grouped by month, filtered by a time-range selector. */
class ProgressViewModel(private val repository: SkincareRepository) : ViewModel() {

    private val _selectedRange = MutableStateFlow(ProgressTimeRange.THREE_MONTHS)
    val selectedRange: StateFlow<ProgressTimeRange> = _selectedRange.asStateFlow()

    val photoGroups: StateFlow<List<ProgressPhotoGroup>> = combine(
        repository.progressPhotos,
        _selectedRange
    ) { photos, range ->
        val today = LocalDate.now()
        groupPhotosByMonth(filterPhotosByRange(photos, range, today))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    fun selectRange(range: ProgressTimeRange) {
        _selectedRange.value = range
    }

    /** Adds a new progress photo for today, copied to [path]. */
    fun addPhoto(path: String) {
        viewModelScope.launch {
            repository.addProgressPhoto(ProgressPhoto(date = LocalDate.now(), path = path))
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
