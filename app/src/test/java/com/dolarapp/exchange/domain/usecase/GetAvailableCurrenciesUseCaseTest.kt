package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.repository.ExchangeRepository
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetAvailableCurrenciesUseCaseTest {

    private lateinit var repository: ExchangeRepository
    private lateinit var useCase: GetAvailableCurrenciesUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetAvailableCurrenciesUseCase(repository)
    }

    @Test
    fun `invoke delegates to repository and returns result`() = runTest {
        val currencies = listOf(Currency.MXN, Currency.ARS)
        coEvery { repository.getAvailableCurrencies() } returns Result.success(currencies)

        val result = useCase()

        result.shouldBeSuccess()
        result.getOrNull() shouldBe currencies
        coVerify { repository.getAvailableCurrencies() }
    }

    @Test
    fun `invoke propagates failure from repository`() = runTest {
        coEvery { repository.getAvailableCurrencies() } returns Result.failure(Exception("Error"))

        val result = useCase()

        result.shouldBeFailure()
    }
}
