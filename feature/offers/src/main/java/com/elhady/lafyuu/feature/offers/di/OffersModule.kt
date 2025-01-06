package com.elhady.lafyuu.feature.offers.di

import com.elhady.lafyuu.feature.offers.data.remote.OffersApi
import com.elhady.lafyuu.feature.offers.data.repository.OffersRepositoryImpl
import com.elhady.lafyuu.feature.offers.domain.repository.OffersRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OffersModule {

    @Binds
    @Singleton
    abstract fun bindOffersRepository(impl: OffersRepositoryImpl): OffersRepository

    companion object {
        @Provides
        @Singleton
        fun provideOffersApi(retrofit: Retrofit): OffersApi = retrofit.create(OffersApi::class.java)
    }
}
