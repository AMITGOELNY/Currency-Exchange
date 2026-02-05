package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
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
import java.math.BigDecimal
import java.time.Instant

class GetExchangeRatesUseCaseTest {

    private lateinit var repository: ExchangeRepository
    private lateinit var useCase: GetExchangeRatesUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetExchangeRatesUseCase(repository)
    }

    @Test
    fun `invoke delegates to repository and returns result`() = runTest {
        val rates = listOf(
            ExchangeRate(
                targetCurrency = Currency.MXN,
                askRate = BigDecimal("17.50"),
                bidRate = BigDecimal("17.40"),
                timestamp = Instant.now()
            )
        )
        coEvery { repository.getExchangeRates(listOf("MXN")) } returns Result.success(rates)

        val result = useCase(listOf("MXN"))

        result.shouldBeSuccess()
        result.getOrNull() shouldBe rates
        coVerify { repository.getExchangeRates(listOf("MXN")) }
    }

    @Test
    fun `invoke propagates failure from repository`() = runTest {
        coEvery { repository.getExchangeRates(any()) } returns Result.failure(Exception("Error"))

        val result = useCase(listOf("MXN"))

        result.shouldBeFailure()
    }
}
