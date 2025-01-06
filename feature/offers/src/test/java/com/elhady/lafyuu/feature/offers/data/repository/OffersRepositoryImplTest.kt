package com.elhady.lafyuu.feature.offers.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.offers.data.remote.OffersApi
import com.elhady.lafyuu.feature.offers.data.remote.model.GetAllOffersResponseDto
import com.elhady.lafyuu.feature.offers.data.remote.model.OfferDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OffersRepositoryImplTest {

    private val offersApi: OffersApi = mockk()
    private val safeApiCaller: SafeApiCaller = mockk {
        coEvery { call<Any>(any()) } coAnswers {
            AppResult.Success((firstArg() as suspend () -> Any).invoke())
        }
    }
    private val repository = OffersRepositoryImpl(offersApi, safeApiCaller)

    @Test
    fun `maps valid offers and drops invalid ones`() = runTest {
        coEvery { offersApi.getOffers(any(), any()) } returns GetAllOffersResponseDto(
            items = listOf(
                OfferDto(id = "1", name = "Summer"),
                OfferDto(id = null, name = "Broken")
            )
        )

        val result = repository.getOffers()

        assertEquals(listOf("1"), (result as AppResult.Success).data.map { it.id })
    }

    @Test
    fun `null items give an empty list`() = runTest {
        coEvery { offersApi.getOffers(any(), any()) } returns GetAllOffersResponseDto(items = null)

        val result = repository.getOffers()

        assertTrue((result as AppResult.Success).data.isEmpty())
    }
}