package com.skincare.tracker.ui

import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.repository.SkincareRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

/** In-memory [SkincareRepository] for ViewModel tests — no Room/Robolectric needed. */
class FakeSkincareRepository : SkincareRepository {

    private val productsFlow = MutableStateFlow<List<Product>>(emptyList())
    private val dailyLogsFlow = MutableStateFlow<List<DailyLog>>(emptyList())
    private val progressPhotosFlow = MutableStateFlow<List<ProgressPhoto>>(emptyList())
    private val completedProductIdsByDate = mutableMapOf<LocalDate, MutableStateFlow<List<Long>>>()

    override val products: StateFlow<List<Product>> = productsFlow
    override val dailyLogs: StateFlow<List<DailyLog>> = dailyLogsFlow
    override val progressPhotos: StateFlow<List<ProgressPhoto>> = progressPhotosFlow

    val upsertedDailyLogs = mutableListOf<DailyLog>()

    private var nextProductId = 1L
    private var nextProgressPhotoId = 1L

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

    override fun completedProductIdsForDate(date: LocalDate): StateFlow<List<Long>> =
        completedProductIdsByDate.getOrPut(date) { MutableStateFlow(emptyList()) }

    override suspend fun setRoutineCompletion(productId: Long, date: LocalDate, isDone: Boolean) {
        val flow = completedProductIdsByDate.getOrPut(date) { MutableStateFlow(emptyList()) }
        flow.value = if (isDone) flow.value + productId else flow.value - productId
    }

    override suspend fun addProgressPhoto(photo: ProgressPhoto): Long {
        val saved = photo.copy(id = nextProgressPhotoId++)
        progressPhotosFlow.value = progressPhotosFlow.value + saved
        return saved.id
    }
}
