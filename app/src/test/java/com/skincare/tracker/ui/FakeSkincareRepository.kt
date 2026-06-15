package com.skincare.tracker.ui

import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.repository.SkincareRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

/** In-memory [SkincareRepository] for ViewModel tests — no Room/Robolectric needed. */
class FakeSkincareRepository : SkincareRepository {

    private val productsFlow = MutableStateFlow<List<Product>>(emptyList())
    private val dailyLogsFlow = MutableStateFlow<List<DailyLog>>(emptyList())

    override val products: StateFlow<List<Product>> = productsFlow
    override val dailyLogs: StateFlow<List<DailyLog>> = dailyLogsFlow

    val upsertedDailyLogs = mutableListOf<DailyLog>()

    private var nextProductId = 1L

    override suspend fun addProduct(product: Product): Long {
        val saved = product.copy(id = nextProductId++)
        productsFlow.value = productsFlow.value + saved
        return saved.id
    }

    override suspend fun updateProduct(product: Product) {
        productsFlow.value = productsFlow.value.map { if (it.id == product.id) product else it }
    }

    override suspend fun deleteProduct(product: Product) {
        productsFlow.value = productsFlow.value.filterNot { it.id == product.id }
    }

    override suspend fun upsertDailyLog(dailyLog: DailyLog) {
        upsertedDailyLogs.add(dailyLog)
        dailyLogsFlow.value = dailyLogsFlow.value.filterNot { it.date == dailyLog.date } + dailyLog
    }

    override suspend fun getDailyLogByDate(date: LocalDate): DailyLog? =
        dailyLogsFlow.value.find { it.date == date }
}
