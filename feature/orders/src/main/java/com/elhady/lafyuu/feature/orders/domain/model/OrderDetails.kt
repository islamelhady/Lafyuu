package com.elhady.lafyuu.feature.orders.domain.model

import java.time.Instant

data class OrderHistoryEntry(
    val status: String,
    val changeDate: String?,
    val notes: String?
)

/** What /api/orders/history/{orderId} returns. */
data class OrderTracking(
    val orderId: String?,
    val orderCode: String?,
    val entries: List<OrderHistoryEntry>
)

enum class OrderStep { Packing, Shipping, Arriving, Success }

/** Unknown statuses (Cancelled, Pending...) map to null instead of pretending to be "Packing". */
fun orderStepOf(status: String): OrderStep? = when {
    status.contains("success", ignoreCase = true) || status.contains("deliver", ignoreCase = true) ->
        OrderStep.Success
    status.contains("arriv", ignoreCase = true) -> OrderStep.Arriving
    status.contains("ship", ignoreCase = true) -> OrderStep.Shipping
    status.contains("pack", ignoreCase = true) -> OrderStep.Packing
    else -> null
}

data class OrderDetails(
    val orderId: String,
    val orderCode: String,
    /** Null when the order list could not be loaded or does not contain this order. */
    val summary: OrderSummary?,
    val history: List<OrderHistoryEntry>
) {
    val currentStep: OrderStep?
        get() = latestEntry()?.let { orderStepOf(it.status) }

    /** Latest by date; entries without a parsable date fall back to list order (last wins). */
    private fun latestEntry(): OrderHistoryEntry? =
        history.withIndex()
            .maxWithOrNull(
                compareBy<IndexedValue<OrderHistoryEntry>>(
                    { parseApiInstantOrNull(it.value.changeDate) ?: Instant.MIN },
                    { it.index }
                )
            )
            ?.value
}