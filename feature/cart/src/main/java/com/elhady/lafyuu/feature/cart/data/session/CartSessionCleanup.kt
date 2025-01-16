package com.elhady.lafyuu.feature.cart.data.session

import com.elhady.lafyuu.core.common.session.SessionCleanup
import com.elhady.lafyuu.feature.cart.data.repository.CartRepositoryImpl
import javax.inject.Inject

class CartSessionCleanup @Inject constructor(
    private val cartRepository: CartRepositoryImpl
) : SessionCleanup {
    override suspend fun clear() = cartRepository.clearCache()
}