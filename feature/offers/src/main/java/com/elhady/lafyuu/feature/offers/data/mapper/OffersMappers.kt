package com.elhady.lafyuu.feature.offers.data.mapper

import com.elhady.lafyuu.feature.offers.data.remote.model.OfferDto
import com.elhady.lafyuu.feature.offers.domain.model.Offer

/** An offer without an id or a name cannot be keyed or shown, so it is dropped. */
fun OfferDto.toDomainOrNull(): Offer? {
    val offerId = id?.takeIf { it.isNotBlank() } ?: return null
    val offerName = name?.takeIf { it.isNotBlank() } ?: return null
    return Offer(
        id = offerId,
        name = offerName,
        description = description?.takeIf { it.isNotBlank() },
        coverUrl = coverUrl?.takeIf { it.isNotBlank() }
    )
}