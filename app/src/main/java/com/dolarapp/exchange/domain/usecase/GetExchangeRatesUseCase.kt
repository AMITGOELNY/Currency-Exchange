package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.domain.repository.ExchangeRepository
import javax.inject.Inject

class GetExchangeRatesUseCase @Inject constructor(
    private val repository: ExchangeRepository
) {
    suspend operator fun invoke(currencies: List<String>): Result<List<ExchangeRate>> {
        return repository.getExchangeRates(currencies)
    }
}
