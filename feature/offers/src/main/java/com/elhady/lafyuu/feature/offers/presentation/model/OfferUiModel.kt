package com.elhady.lafyuu.feature.offers.presentation.model

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.feature.offers.domain.model.Offer

@Immutable
data class OfferUiModel(
    val id: String,
    val title: String,
    val subtitle: String?,
    val imageUrl: String?
)

fun Offer.toUiModel() = OfferUiModel(
    id = id,
    title = name,
    subtitle = description,
    imageUrl = coverUrl
)