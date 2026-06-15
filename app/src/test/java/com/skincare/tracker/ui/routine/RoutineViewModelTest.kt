package com.skincare.tracker.ui.routine

import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.TimeOfDay
import com.skincare.tracker.ui.FakeSkincareRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSkincareRepository
    private lateinit var viewModel: RoutineViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeSkincareRepository()
        viewModel = RoutineViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `products list reflects repository emissions`() = runTest {
        val collectorJob = launch { viewModel.products.collect {} }

        repository.addProduct(
            Product(name = "Gentle Cleanser", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH)
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val products = viewModel.products.value
        assertEquals(1, products.size)
        assertEquals("Gentle Cleanser", products.first().name)

        collectorJob.cancel()
    }

    @Test
    fun `saving a product with a blank name is ignored`() = runTest {
        viewModel.saveProduct(Product(name = "   ", type = ProductType.OTHER, timeOfDay = TimeOfDay.BOTH))
        testDispatcher.scheduler.advanceUntilIdle()

        val products = repository.products.first()
        assertTrue(products.isEmpty())
    }

    @Test
    fun `saving a new product adds it to the repository`() = runTest {
        viewModel.saveProduct(Product(name = "Vitamin C Serum", type = ProductType.SERUM, timeOfDay = TimeOfDay.MORNING))
        testDispatcher.scheduler.advanceUntilIdle()

        val products = repository.products.first()
        assertEquals(1, products.size)
        assertEquals("Vitamin C Serum", products.first().name)
    }

    @Test
    fun `setCompleted marks today's routine completion`() = runTest {
        val collectorJob = launch { viewModel.completedProductIds.collect {} }

        val product = Product(id = 1, name = "Cleanser", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH)
        viewModel.setCompleted(product, isDone = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(1L in viewModel.completedProductIds.value)

        viewModel.setCompleted(product, isDone = false)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(1L !in viewModel.completedProductIds.value)

        collectorJob.cancel()
    }
}
