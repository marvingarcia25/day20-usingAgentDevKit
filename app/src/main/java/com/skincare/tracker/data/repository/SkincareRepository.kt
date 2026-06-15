package com.skincare.tracker.data.repository

import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.DailyLogDao
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductDao
import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.local.ProgressPhotoDao
import com.skincare.tracker.data.local.RoutineCompletion
import com.skincare.tracker.data.local.RoutineCompletionDao
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Single entry point for app data, wrapping the Room DAOs. */
interface SkincareRepository {
    val products: Flow<List<Product>>
    val dailyLogs: Flow<List<DailyLog>>
    val progressPhotos: Flow<List<ProgressPhoto>>

    suspend fun addProduct(product: Product): Long
    suspend fun updateProduct(product: Product)
    suspend fun deleteProduct(product: Product)

    suspend fun upsertDailyLog(dailyLog: DailyLog)
    suspend fun getDailyLogByDate(date: LocalDate): DailyLog?

    fun completedProductIdsForDate(date: LocalDate): Flow<List<Long>>
    suspend fun setRoutineCompletion(productId: Long, date: LocalDate, isDone: Boolean)

    suspend fun addProgressPhoto(photo: ProgressPhoto): Long
}

class DefaultSkincareRepository(
    private val productDao: ProductDao,
    private val dailyLogDao: DailyLogDao,
    private val routineCompletionDao: RoutineCompletionDao,
    private val progressPhotoDao: ProgressPhotoDao
) : SkincareRepository {

    override val products: Flow<List<Product>> = productDao.getAll()
    override val dailyLogs: Flow<List<DailyLog>> = dailyLogDao.getAll()
    override val progressPhotos: Flow<List<ProgressPhoto>> = progressPhotoDao.getAll()

    override suspend fun addProduct(product: Product): Long = productDao.insert(product)

    override suspend fun updateProduct(product: Product) = productDao.update(product)

    override suspend fun deleteProduct(product: Product) = productDao.delete(product)

    override suspend fun upsertDailyLog(dailyLog: DailyLog) = dailyLogDao.upsert(dailyLog)

    override suspend fun getDailyLogByDate(date: LocalDate): DailyLog? = dailyLogDao.getByDate(date)

    override fun completedProductIdsForDate(date: LocalDate): Flow<List<Long>> =
        routineCompletionDao.completedProductIdsForDate(date)

    override suspend fun setRoutineCompletion(productId: Long, date: LocalDate, isDone: Boolean) {
        if (isDone) {
            routineCompletionDao.setDone(RoutineCompletion(productId, date))
        } else {
            routineCompletionDao.setUndone(productId, date)
        }
    }

    override suspend fun addProgressPhoto(photo: ProgressPhoto): Long = progressPhotoDao.insert(photo)
}
