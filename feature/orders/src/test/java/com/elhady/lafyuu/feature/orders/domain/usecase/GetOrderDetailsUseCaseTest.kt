package com.elhady.lafyuu.feature.orders.domain.usecase

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.feature.orders.domain.model.OrderHistoryEntry
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.OrderTracking
import com.elhady.lafyuu.feature.orders.domain.repository.OrdersRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GetOrderDetailsUseCaseTest {

    private val repository: OrdersRepository = mockk()
    private val useCase = GetOrderDetailsUseCase(repository)

    private val summary =
        OrderSummary("o-1", "CODE1", "2024-04-28T10:00:00Z", null, "Shipping", 250.5, "Credit Card")
    private val other = OrderSummary("o-2", "CODE2", null, null, "Packing", 10.0, "Paypal")
    private val tracking = OrderTracking(
        orderId = "o-1",
        orderCode = "CODE1",
        entries = listOf(OrderHistoryEntry("Packing", "2024-04-28T10:00:00Z", null))
    )

    @Test
    fun `merges tracking with the matching summary`() = runTest {
        coEvery { repository.getOrderTracking("o-1") } returns AppResult.Success(tracking)
        coEvery { repository.getOrders() } returns AppResult.Success(listOf(other, summary))

        val details = (useCase("o-1") as AppResult.Success).data

        assertEquals(summary, details.summary)
        assertEquals("CODE1", details.orderCode)
        assertEquals(1, details.history.size)
    }

    @Test
    fun `a failing orders request does not fail the details`() = runTest {
        coEvery { repository.getOrderTracking("o-1") } returns AppResult.Success(tracking)
        coEvery { repository.getOrders() } returns AppResult.Failure(AppError.NoInternet)

        val details = (useCase("o-1") as AppResult.Success).data

        assertNull(details.summary)
        assertEquals(1, details.history.size)
    }

    @Test
    fun `an order missing from the list has no summary`() = runTest {
        coEvery { repository.getOrderTracking("o-1") } returns AppResult.Success(tracking)
        coEvery { repository.getOrders() } returns AppResult.Success(listOf(other))

        assertNull((useCase("o-1") as AppResult.Success).data.summary)
    }

    @Test
    fun `tracking failure fails the whole call`() = runTest {
        coEvery { repository.getOrderTracking("o-1") } returns AppResult.Failure(AppError.NotFound)
        coEvery { repository.getOrders() } returns AppResult.Success(listOf(summary))

        assertTrue(useCase("o-1") is AppResult.Failure)
    }

    @Test
    fun `order code falls back to the summary`() = runTest {
        coEvery { repository.getOrderTracking("o-1") } returns
                AppResult.Success(tracking.copy(orderCode = null))
        coEvery { repository.getOrders() } returns AppResult.Success(listOf(summary))

        assertEquals("CODE1", (useCase("o-1") as AppResult.Success).data.orderCode)
    }
}