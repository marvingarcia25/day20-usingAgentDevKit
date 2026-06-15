package com.skincare.tracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.skincare.tracker.data.local.AppDatabase
import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.local.RoutineCompletion
import com.skincare.tracker.data.local.TimeOfDay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun `inserted product can be read back`() = runBlocking {
        val product = Product(
            name = "Hyaluronic Serum",
            brand = "TheOrdinary",
            type = ProductType.SERUM,
            timeOfDay = TimeOfDay.MORNING
        )

        database.productDao().insert(product)

        val products = database.productDao().getAll().first()
        assertEquals(1, products.size)
        assertEquals("Hyaluronic Serum", products.first().name)
        assertEquals(ProductType.SERUM, products.first().type)
    }

    @Test
    fun `upserting a daily log twice for the same date keeps a single row`() = runBlocking {
        val date = LocalDate.of(2026, 6, 15)

        database.dailyLogDao().upsert(DailyLog(date = date, irritation = 1, breakout = 2, notes = "first"))
        database.dailyLogDao().upsert(
            DailyLog(date = date, irritation = 3, breakout = 4, notes = "second", activeIngredients = listOf("Niacinamide", "Retinol"))
        )

        val logs = database.dailyLogDao().getAll().first()
        assertEquals(1, logs.size)

        val savedLog = database.dailyLogDao().getByDate(date)
        assertNotNull(savedLog)
        assertEquals(3, savedLog!!.irritation)
        assertEquals(4, savedLog.breakout)
        assertEquals("second", savedLog.notes)
        assertEquals(listOf("Niacinamide", "Retinol"), savedLog.activeIngredients)
    }

    @Test
    fun `setDone then completedProductIdsForDate returns the product, setUndone removes it`() = runBlocking {
        val product = Product(name = "Cleanser", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH)
        val productId = database.productDao().insert(product)
        val date = LocalDate.of(2026, 6, 15)

        database.routineCompletionDao().setDone(RoutineCompletion(productId, date))
        assertEquals(listOf(productId), database.routineCompletionDao().completedProductIdsForDate(date).first())

        database.routineCompletionDao().setUndone(productId, date)
        assertTrue(database.routineCompletionDao().completedProductIdsForDate(date).first().isEmpty())
    }

    @Test
    fun `deleting a product cascades to its routine completions`() = runBlocking {
        val product = Product(name = "Cleanser", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH)
        val productId = database.productDao().insert(product)
        val date = LocalDate.of(2026, 6, 15)
        database.routineCompletionDao().setDone(RoutineCompletion(productId, date))

        database.productDao().delete(product.copy(id = productId))

        assertTrue(database.routineCompletionDao().completedProductIdsForDate(date).first().isEmpty())
    }

    @Test
    fun `progress photos are returned ordered by date descending`() = runBlocking {
        val older = LocalDate.of(2026, 5, 1)
        val newer = LocalDate.of(2026, 6, 1)

        database.progressPhotoDao().insert(ProgressPhoto(date = older))
        database.progressPhotoDao().insert(ProgressPhoto(date = newer))

        val photos = database.progressPhotoDao().getAll().first()
        assertEquals(listOf(newer, older), photos.map { it.date })
    }
}
