package com.elhady.lafyuu.feature.offers.data.mapper

import com.elhady.lafyuu.core.designsystem.icons.Offer
import com.elhady.lafyuu.feature.offers.data.remote.model.OfferDto
import com.elhady.lafyuu.feature.offers.domain.model.Offer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OffersMappersTest {

    @Test
    fun `maps a complete offer`() {
        val offer = OfferDto(id = "1", name = "Summer", description = "50% off", coverUrl = "u").toDomainOrNull()

        assertEquals(Offer("1", "Summer", "50% off", "u"), offer)
    }

    @Test
    fun `blank description and cover become null`() {
        val offer = OfferDto(id = "1", name = "Summer", description = " ", coverUrl = "").toDomainOrNull()!!

        assertNull(offer.description)
        assertNull(offer.coverUrl)
    }

    @Test
    fun `offer without id or name is dropped`() {
        assertNull(OfferDto(id = null, name = "Summer").toDomainOrNull())
        assertNull(OfferDto(id = "1", name = " ").toDomainOrNull())
    }
}