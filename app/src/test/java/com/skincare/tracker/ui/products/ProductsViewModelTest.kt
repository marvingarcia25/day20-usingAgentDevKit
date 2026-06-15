package com.skincare.tracker.ui.products

import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductCategory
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
class ProductsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSkincareRepository
    private lateinit var viewModel: ProductsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeSkincareRepository()
        viewModel = ProductsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `products list reflects repository emissions`() = runTest {
        val collectorJob = launch { viewModel.products.collect {} }

        repository.addProduct(
            Product(name = "Gentle Cleanser", category = ProductCategory.CLEANSER)
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val products = viewModel.products.value
        assertEquals(1, products.size)
        assertEquals("Gentle Cleanser", products.first().name)

        collectorJob.cancel()
    }

    @Test
    fun `saving a product with a blank name is ignored`() = runTest {
        viewModel.saveProduct(Product(name = "   ", category = ProductCategory.OTHER))
        testDispatcher.scheduler.advanceUntilIdle()

        val products = repository.products.first()
        assertTrue(products.isEmpty())
    }

    @Test
    fun `saving a new product adds it to the repository`() = runTest {
        viewModel.saveProduct(Product(name = "Vitamin C Serum", category = ProductCategory.SERUM))
        testDispatcher.scheduler.advanceUntilIdle()

        val products = repository.products.first()
        assertEquals(1, products.size)
        assertEquals("Vitamin C Serum", products.first().name)
    }
}
