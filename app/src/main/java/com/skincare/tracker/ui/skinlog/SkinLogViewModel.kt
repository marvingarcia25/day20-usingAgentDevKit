package com.skincare.tracker.ui.skinlog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.repository.SkincareRepository
import com.skincare.tracker.data.repository.clampSeverity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Backs the Skin Log tab: the [DailyLog] for whichever date is currently selected. */
class SkinLogViewModel(private val repository: SkincareRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _dailyLog = MutableStateFlow<DailyLog?>(null)
    val dailyLog: StateFlow<DailyLog?> = _dailyLog.asStateFlow()

    init {
        loadLogForSelectedDate()
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        loadLogForSelectedDate()
    }

    /** Replaces this date's active-ingredient chips. */
    fun updateActiveIngredients(activeIngredients: List<String>) {
        save { it.copy(activeIngredients = activeIngredients) }
    }

    /** Updates the irritation severity (0..5, clamped). */
    fun updateIrritation(irritation: Int) {
        save { it.copy(irritation = clampSeverity(irritation)) }
    }

    /** Updates the breakout severity (0..5, clamped). */
    fun updateBreakout(breakout: Int) {
        save { it.copy(breakout = clampSeverity(breakout)) }
    }

    fun updateNotes(notes: String) {
        save { it.copy(notes = notes.ifBlank { null }) }
    }

    private fun loadLogForSelectedDate() {
        val date = _selectedDate.value
        viewModelScope.launch {
            _dailyLog.value = repository.getDailyLogByDate(date) ?: emptyLogFor(date)
        }
    }

    /** Applies [update] to the current log (or an empty one for the selected date) and upserts it. */
    private fun save(update: (DailyLog) -> DailyLog) {
        val current = _dailyLog.value ?: emptyLogFor(_selectedDate.value)
        val updated = update(current)
        _dailyLog.value = updated
        viewModelScope.launch { repository.upsertDailyLog(updated) }
    }

    private fun emptyLogFor(date: LocalDate) = DailyLog(date = date, irritation = 0, breakout = 0)
}
