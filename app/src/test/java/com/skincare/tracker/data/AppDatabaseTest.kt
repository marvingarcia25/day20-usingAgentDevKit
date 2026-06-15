package com.skincare.tracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.skincare.tracker.data.local.AppDatabase
import com.skincare.tracker.data.local.DailyLog
import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    fun `inserted product can be read back with its ingredients`() = runBlocking {
        val product = Product(
            name = "Hyaluronic Serum",
            brand = "TheOrdinary",
            category = ProductCategory.SERUM,
            ingredients = listOf("Hyaluronic Acid", "B5"),
            isActive = true
        )

        database.productDao().insert(product)

        val products = database.productDao().getAll().first()
        assertEquals(1, products.size)
        assertEquals(listOf("Hyaluronic Acid", "B5"), products.first().ingredients)
    }

    @Test
    fun `upserting a daily log twice for the same date keeps a single row`() = runBlocking {
        val date = LocalDate.of(2026, 6, 15)

        database.dailyLogDao().upsert(DailyLog(date = date, irritation = 1, breakout = 2, notes = "first"))
        database.dailyLogDao().upsert(DailyLog(date = date, irritation = 3, breakout = 4, notes = "second"))

        val logs = database.dailyLogDao().getAll().first()
        assertEquals(1, logs.size)

        val savedLog = database.dailyLogDao().getByDate(date)
        assertNotNull(savedLog)
        assertEquals(3, savedLog!!.irritation)
        assertEquals(4, savedLog.breakout)
        assertEquals("second", savedLog.notes)
    }
}
