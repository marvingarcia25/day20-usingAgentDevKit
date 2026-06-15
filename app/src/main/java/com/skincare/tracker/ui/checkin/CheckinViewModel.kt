package com.skincare.tracker.ui.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.data.repository.clampSeverity
import kotlinx.coroutines.launch
import java.time.LocalDate

class CheckinViewModel(private val repository: SkincareRepository) : ViewModel() {

    /** Loads the existing log for [date], if one exists, via [onLoaded]. */
    fun loadLogForDate(date: LocalDate, onLoaded: (DailyLog?) -> Unit) {
        viewModelScope.launch {
            onLoaded(repository.getDailyLogByDate(date))
        }
    }

    /** Upserts a log for [date], clamping [irritation] and [breakout] into the valid range. */
    fun saveCheckin(
        date: LocalDate,
        irritation: Int,
        breakout: Int,
        notes: String?,
        photoPath: String?
    ) {
        viewModelScope.launch {
            repository.upsertDailyLog(
                DailyLog(
                    date = date,
                    irritation = clampSeverity(irritation),
                    breakout = clampSeverity(breakout),
                    notes = notes,
                    photoPath = photoPath
                )
            )
        }
    }
}
