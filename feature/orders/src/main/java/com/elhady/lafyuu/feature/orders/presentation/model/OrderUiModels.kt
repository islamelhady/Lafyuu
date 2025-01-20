package com.elhady.lafyuu.feature.orders.presentation.model

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.feature.orders.domain.model.OrderDetails
import com.elhady.lafyuu.feature.orders.domain.model.OrderStep
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.parseApiInstantOrNull
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Immutable
data class OrderUiModel(
    val orderId: String,
    val orderCode: String,
    val date: String?,
    val status: String,
    val totalPrice: Double,
    val paymentMethod: String
)

enum class PaymentMethodType { Card, PayPal, Bank, Other }

@Immutable
data class PaymentUiModel(
    val type: PaymentMethodType,
    val rawMethod: String,
    val totalPrice: String
)

@Immutable
data class TrackingEntryUiModel(
    val status: String,
    val date: String?,
    val notes: String?
)

@Immutable
data class OrderDetailsUiModel(
    val orderCode: String,
    val orderedOn: String?,
    val currentStep: OrderStep?,
    val payment: PaymentUiModel?,
    val history: List<TrackingEntryUiModel>
)

fun OrderSummary.toUiModel() = OrderUiModel(
    orderId = orderId,
    orderCode = orderCode,
    date = formatApiDate(updatedAt ?: createdAt),
    status = status,
    totalPrice = totalPrice,
    paymentMethod = paymentMethod
)

fun OrderDetails.toUiModel() = OrderDetailsUiModel(
    orderCode = orderCode,
    orderedOn = formatApiDate(summary?.createdAt),
    currentStep = currentStep,
    payment = summary?.takeIf { it.paymentMethod.isNotBlank() }?.let {
        PaymentUiModel(
            type = paymentMethodTypeOf(it.paymentMethod),
            rawMethod = it.paymentMethod,
            totalPrice = formatPrice(it.totalPrice)
        )
    },
    history = history.map {
        TrackingEntryUiModel(status = it.status, date = formatApiDate(it.changeDate), notes = it.notes)
    }
)

fun paymentMethodTypeOf(raw: String): PaymentMethodType = when {
    raw.contains("card", ignoreCase = true) -> PaymentMethodType.Card
    raw.contains("paypal", ignoreCase = true) -> PaymentMethodType.PayPal
    raw.contains("bank", ignoreCase = true) -> PaymentMethodType.Bank
    else -> PaymentMethodType.Other
}

/** Falls back to the raw text when the server value cannot be parsed. */
fun formatApiDate(
    raw: String?,
    locale: Locale = Locale.getDefault(),
    zone: ZoneId = ZoneId.systemDefault()
): String? {
    if (raw.isNullOrBlank()) return null
    val instant = parseApiInstantOrNull(raw) ?: return raw
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
        .withLocale(locale)
        .withZone(zone)
        .format(instant)
}

private fun formatPrice(amount: Double): String = String.format(Locale.US, "$%.2f", amount)