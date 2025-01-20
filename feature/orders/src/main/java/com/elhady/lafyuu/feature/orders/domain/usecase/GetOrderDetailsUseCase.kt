package com.elhady.lafyuu.feature.orders.domain.usecase

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.feature.orders.domain.model.OrderDetails
import com.elhady.lafyuu.feature.orders.domain.repository.OrdersRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

/**
 * The API has no "get order" endpoint, so price and payment come from the orders list.
 * Tracking is required; the summary is best effort and never fails the details screen.
 */
class GetOrderDetailsUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(orderId: String): AppResult<OrderDetails> = coroutineScope {
        val trackingDeferred = async { repository.getOrderTracking(orderId) }
        val ordersDeferred = async { repository.getOrders() }

        val tracking = when (val result = trackingDeferred.await()) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> return@coroutineScope AppResult.Failure(error = result.error)
        }
        val summary = (ordersDeferred.await() as? AppResult.Success)
            ?.data
            ?.firstOrNull { it.orderId == orderId }

        AppResult.Success(
            OrderDetails(
                orderId = tracking.orderId ?: orderId,
                orderCode = tracking.orderCode ?: summary?.orderCode.orEmpty(),
                summary = summary,
                history = tracking.entries
            )
        )
    }
}