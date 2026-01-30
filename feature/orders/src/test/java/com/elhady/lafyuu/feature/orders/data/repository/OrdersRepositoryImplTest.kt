package com.elhady.lafyuu.feature.orders.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.orders.data.remote.OrdersApi
import com.elhady.lafyuu.feature.orders.data.remote.model.GetAllOrdersResponseDto
import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrderEntryDto
import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrdersHistoryResponseDto
import com.elhady.lafyuu.feature.orders.data.remote.model.OrderHistoryEntryDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrdersRepositoryImplTest {

    private val ordersApi: OrdersApi = mockk()
    private val safeApiCaller: SafeApiCaller = mockk {
        coEvery { call<Any>(any()) } coAnswers {
            AppResult.Success((firstArg() as suspend () -> Any).invoke())
        }
    }
    private val repository = OrdersRepositoryImpl(ordersApi, safeApiCaller)

    @Test
    fun `getOrders maps the entries`() = runTest {
        coEvery { ordersApi.getOrders() } returns GetAllOrdersResponseDto(
            orders = listOf(GetOrderEntryDto("o-1", "CODE", null, null, "Packing", 5.0, "Paypal"))
        )

        val orders = (repository.getOrders() as AppResult.Success).data

        assertEquals("CODE", orders.single().orderCode)
    }

    @Test
    fun `null orders give an empty list`() = runTest {
        coEvery { ordersApi.getOrders() } returns GetAllOrdersResponseDto(orders = null)

        assertTrue((repository.getOrders() as AppResult.Success).data.isEmpty())
    }

    @Test
    fun `getOrderTracking maps the history`() = runTest {
        coEvery { ordersApi.getOrderHistory("o-1") } returns GetOrdersHistoryResponseDto(
            orderId = "o-1",
            orderCode = "CODE",
            history = listOf(OrderHistoryEntryDto("Packing", null, null))
        )

        val tracking = (repository.getOrderTracking("o-1") as AppResult.Success).data

        assertEquals("CODE", tracking.orderCode)
        assertEquals(1, tracking.entries.size)
    }
}