package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.repository.ExchangeRepository
import javax.inject.Inject

class GetAvailableCurrenciesUseCase @Inject constructor(
    private val repository: ExchangeRepository
) {
    suspend operator fun invoke(): Result<List<Currency>> {
        return repository.getAvailableCurrencies()
    }
}
