package com.dolarapp.exchange.domain.repository

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate

interface ExchangeRepository {

    suspend fun getExchangeRates(currencies: List<String>): Result<List<ExchangeRate>>

    suspend fun getAvailableCurrencies(): Result<List<Currency>>
}
