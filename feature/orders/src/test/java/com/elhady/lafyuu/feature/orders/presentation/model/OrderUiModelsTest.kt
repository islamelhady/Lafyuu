package com.elhady.lafyuu.feature.orders.presentation.model

import com.elhady.lafyuu.feature.orders.domain.model.OrderDetails
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

class OrderUiModelsTest {

    @Test
    fun `payment method type is detected from the server text`() {
        assertEquals(PaymentMethodType.Card, paymentMethodTypeOf("Credit Card"))
        assertEquals(PaymentMethodType.PayPal, paymentMethodTypeOf("PayPal"))
        assertEquals(PaymentMethodType.Bank, paymentMethodTypeOf("Bank Transfer"))
        assertEquals(PaymentMethodType.Other, paymentMethodTypeOf("Cash on Delivery"))
    }

    @Test
    fun `dates are formatted and fall back to the raw text`() {
        assertEquals("April 28, 2024", formatApiDate("2024-04-28T10:23:11Z", Locale.US, ZoneOffset.UTC))
        assertEquals("yesterday", formatApiDate("yesterday"))
        assertNull(formatApiDate(null))
        assertNull(formatApiDate(" "))
    }

    @Test
    fun `details without a summary have no payment section`() {
        val ui = OrderDetails("o-1", "CODE", summary = null, history = emptyList()).toUiModel()

        assertNull(ui.payment)
        assertNull(ui.orderedOn)
    }

    @Test
    fun `details with a summary format the price`() {
        val summary = OrderSummary(
            "o-1",
            "CODE",
            "2024-04-28T10:00:00Z",
            null,
            "Packing",
            250.5,
            "Credit Card"
        )

        val ui = OrderDetails("o-1", "CODE", summary, emptyList()).toUiModel()

        assertEquals("$250.50", ui.payment?.totalPrice)
        assertEquals(PaymentMethodType.Card, ui.payment?.type)
    }
}