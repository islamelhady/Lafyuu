package com.elhady.lafyuu.feature.orders.data.mapper

import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrderEntryDto
import com.elhady.lafyuu.feature.orders.data.remote.model.GetOrdersHistoryResponseDto
import com.elhady.lafyuu.feature.orders.data.remote.model.OrderHistoryEntryDto
import com.elhady.lafyuu.feature.orders.domain.model.OrderHistoryEntry
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.OrderTracking

fun GetOrderEntryDto.toDomain() = OrderSummary(
    orderId = orderId,
    orderCode = orderCode,
    createdAt = createdAt,
    updatedAt = updatedAt,
    status = status,
    totalPrice = totalPrice,
    paymentMethod = paymentMethod
)

fun OrderHistoryEntryDto.toDomain() = OrderHistoryEntry(
    status = orderStatus,
    changeDate = changeDate,
    notes = notes?.takeIf { it.isNotBlank() }
)

fun GetOrdersHistoryResponseDto.toDomain() = OrderTracking(
    orderId = orderId,
    orderCode = orderCode,
    entries = history.orEmpty().map { it.toDomain() }
)