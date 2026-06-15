package com.skincare.tracker.data.repository

import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.DailyLogDao
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductDao
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Single entry point for product and daily-log data, wrapping the Room DAOs. */
interface SkincareRepository {
    val products: Flow<List<Product>>
    val dailyLogs: Flow<List<DailyLog>>

    suspend fun addProduct(product: Product): Long
    suspend fun updateProduct(product: Product)
    suspend fun deleteProduct(product: Product)

    suspend fun upsertDailyLog(dailyLog: DailyLog)
    suspend fun getDailyLogByDate(date: LocalDate): DailyLog?
}

class DefaultSkincareRepository(
    private val productDao: ProductDao,
    private val dailyLogDao: DailyLogDao
) : SkincareRepository {

    override val products: Flow<List<Product>> = productDao.getAll()
    override val dailyLogs: Flow<List<DailyLog>> = dailyLogDao.getAll()

    override suspend fun addProduct(product: Product): Long = productDao.insert(product)

    override suspend fun updateProduct(product: Product) = productDao.update(product)

    override suspend fun deleteProduct(product: Product) = productDao.delete(product)

    override suspend fun upsertDailyLog(dailyLog: DailyLog) = dailyLogDao.upsert(dailyLog)

    override suspend fun getDailyLogByDate(date: LocalDate): DailyLog? = dailyLogDao.getByDate(date)
}
