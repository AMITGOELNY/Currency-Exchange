package com.dolarapp.exchange.data.repository

import com.dolarapp.exchange.data.remote.RemoteDataSource
import com.dolarapp.exchange.data.remote.model.TickerResponse
import com.dolarapp.exchange.domain.model.Currency
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class ExchangeRepositoryImplTest {

    private lateinit var remoteDataSource: RemoteDataSource
    private lateinit var repository: ExchangeRepositoryImpl

    @Before
    fun setup() {
        remoteDataSource = mockk()
        repository = ExchangeRepositoryImpl(remoteDataSource)
    }

    @Test
    fun `getExchangeRates returns mapped exchange rates on success`() = runTest {
        val tickers = listOf(
            TickerResponse(
                book = "usdc_mxn",
                ask = "17.5000",
                bid = "17.4500",
                createdAt = "2024-01-15T12:00:00Z"
            )
        )
        coEvery { remoteDataSource.fetchTickers(listOf("MXN")) } returns Result.success(tickers)

        val result = repository.getExchangeRates(listOf("MXN"))

        result.shouldBeSuccess()
        val rates = result.getOrNull()!!
        rates.size shouldBe 1
        rates[0].targetCurrency.code shouldBe "MXN"
        rates[0].askRate shouldBe BigDecimal("17.5000")
        rates[0].bidRate shouldBe BigDecimal("17.4500")
    }

    @Test
    fun `getExchangeRates filters out unknown currencies`() = runTest {
        val tickers = listOf(
            TickerResponse("usdc_mxn", "17.50", "17.45", "2024-01-15T12:00:00Z"),
            TickerResponse("usdc_xyz", "100.00", "99.00", "2024-01-15T12:00:00Z")
        )
        coEvery { remoteDataSource.fetchTickers(any()) } returns Result.success(tickers)

        val result = repository.getExchangeRates(listOf("MXN", "XYZ"))

        result.shouldBeSuccess()
        result.getOrNull()?.size shouldBe 1
    }

    @Test
    fun `getExchangeRates propagates failure from remote data source`() = runTest {
        coEvery { remoteDataSource.fetchTickers(any()) } returns Result.failure(Exception("Network error"))

        val result = repository.getExchangeRates(listOf("MXN"))

        result.shouldBeFailure()
    }

    @Test
    fun `getAvailableCurrencies returns mapped currencies on success`() = runTest {
        coEvery { remoteDataSource.fetchAvailableCurrencies() } returns Result.success(listOf("MXN", "ARS"))

        val result = repository.getAvailableCurrencies()

        result.shouldBeSuccess()
        val currencies = result.getOrNull()!!
        currencies.size shouldBe 2
        currencies[0].code shouldBe "MXN"
        currencies[1].code shouldBe "ARS"
    }

    @Test
    fun `getAvailableCurrencies falls back to supported currencies on failure`() = runTest {
        coEvery { remoteDataSource.fetchAvailableCurrencies() } returns Result.failure(Exception("404"))

        val result = repository.getAvailableCurrencies()

        result.shouldBeSuccess()
        result.getOrNull() shouldBe Currency.SUPPORTED
    }
}
