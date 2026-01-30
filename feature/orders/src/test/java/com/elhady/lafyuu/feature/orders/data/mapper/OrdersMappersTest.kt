package com.elhady.lafyuu.feature.orders.data.mapper

import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrderEntryDto
import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrdersHistoryResponseDto
import com.elhady.lafyuu.feature.orders.data.remote.model.OrderHistoryEntryDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrdersMappersTest {

    @Test
    fun `order entry keeps nullable dates`() {
        val summary = GetOrderEntryDto("o-1", "CODE", null, null, "Packing", 12.5, "Credit Card").toDomain()

        assertNull(summary.createdAt)
        assertEquals(12.5, summary.totalPrice, 0.001)
    }

    @Test
    fun `history maps entries and drops blank notes`() {
        val tracking = GetOrdersHistoryResponseDto(
            orderId = "o-1",
            history = listOf(
                OrderHistoryEntryDto("Packing", "2024-04-28", "Prepared"),
                OrderHistoryEntryDto("Shipping", null, " ")
            )
        ).toDomain()

        assertEquals(listOf("Prepared", null), tracking.entries.map { it.notes })
    }

    @Test
    fun `null history gives no entries`() {
        assertTrue(GetOrdersHistoryResponseDto(history = null).toDomain().entries.isEmpty())
    }
}