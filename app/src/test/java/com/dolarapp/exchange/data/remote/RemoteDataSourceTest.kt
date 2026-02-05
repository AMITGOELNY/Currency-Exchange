package com.dolarapp.exchange.data.remote

import com.dolarapp.exchange.data.remote.model.TickerResponse
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.io.IOException

class RemoteDataSourceTest {

    private lateinit var apiService: DolarApiService
    private lateinit var dataSource: RemoteDataSource

    @Before
    fun setup() {
        apiService = mockk()
        dataSource = RemoteDataSource(apiService)
    }

    @Test
    fun `fetchTickers returns success with tickers on successful response`() = runTest {
        val tickers = listOf(
            TickerResponse(
                book = "usdc_mxn",
                ask = "17.50",
                bid = "17.45",
                createdAt = "2024-01-15T12:00:00Z"
            )
        )
        coEvery { apiService.getTickers("MXN") } returns tickers

        val result = dataSource.fetchTickers(listOf("MXN"))

        result.shouldBeSuccess()
        result.getOrNull() shouldBe tickers
    }

    @Test
    fun `fetchTickers joins multiple currencies with comma`() = runTest {
        val tickers = listOf(
            TickerResponse("usdc_mxn", "17.50", "17.45", "2024-01-15T12:00:00Z"),
            TickerResponse("usdc_ars", "1000.00", "995.00", "2024-01-15T12:00:00Z")
        )
        coEvery { apiService.getTickers("MXN,ARS") } returns tickers

        val result = dataSource.fetchTickers(listOf("MXN", "ARS"))

        result.shouldBeSuccess()
        result.getOrNull()?.size shouldBe 2
    }

    @Test
    fun `fetchTickers returns failure on network error`() = runTest {
        coEvery { apiService.getTickers(any()) } throws IOException("Network error")

        val result = dataSource.fetchTickers(listOf("MXN"))

        result.shouldBeFailure()
    }

    @Test
    fun `fetchAvailableCurrencies returns success with currency list`() = runTest {
        val currencies = listOf("MXN", "ARS", "BRL")
        coEvery { apiService.getAvailableCurrencies() } returns currencies

        val result = dataSource.fetchAvailableCurrencies()

        result.shouldBeSuccess()
        result.getOrNull() shouldBe currencies
    }

    @Test
    fun `fetchAvailableCurrencies returns failure on error`() = runTest {
        coEvery { apiService.getAvailableCurrencies() } throws IOException("Not found")

        val result = dataSource.fetchAvailableCurrencies()

        result.shouldBeFailure()
    }
}
