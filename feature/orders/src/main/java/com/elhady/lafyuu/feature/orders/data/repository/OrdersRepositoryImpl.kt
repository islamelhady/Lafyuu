package com.elhady.lafyuu.feature.orders.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.orders.data.mapper.toDomain
import com.elhady.lafyuu.feature.orders.data.remote.OrdersApi
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.OrderTracking
import com.elhady.lafyuu.feature.orders.domain.repository.OrdersRepository
import javax.inject.Inject

class OrdersRepositoryImpl @Inject constructor(
    private val ordersApi: OrdersApi,
    private val safeApiCaller: SafeApiCaller
) : OrdersRepository {

    override suspend fun getOrders(): AppResult<List<OrderSummary>> =
        safeApiCaller.call { ordersApi.getOrders().orders.orEmpty().map { it.toDomain() } }

    override suspend fun getOrderTracking(orderId: String): AppResult<OrderTracking> =
        safeApiCaller.call { ordersApi.getOrderHistory(orderId).toDomain() }
}