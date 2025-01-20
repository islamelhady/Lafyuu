package com.elhady.lafyuu.feature.orders.domain.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.OrderTracking

interface OrdersRepository {
    suspend fun getOrders(): AppResult<List<OrderSummary>>
    suspend fun getOrderTracking(orderId: String): AppResult<OrderTracking>
}
