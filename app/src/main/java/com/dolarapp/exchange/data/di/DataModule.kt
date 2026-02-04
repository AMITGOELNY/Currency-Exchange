package com.dolarapp.exchange.data.di

import com.dolarapp.exchange.data.repository.ExchangeRepositoryImpl
import com.dolarapp.exchange.domain.repository.ExchangeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindExchangeRepository(
        impl: ExchangeRepositoryImpl
    ): ExchangeRepository
}
