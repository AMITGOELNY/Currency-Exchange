package com.dolarapp.exchange.data.remote

import com.dolarapp.exchange.data.remote.model.TickerResponse
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote data source for fetching exchange rate data from the Dolar API.
 * All network calls are wrapped in Result for safe error handling.
 */
@Singleton
class RemoteDataSource @Inject constructor(
    private val api: DolarApiService
) {

    /**
     * Fetch tickers for the specified currencies.
     * @param currencies List of currency codes (e.g., ["MXN", "ARS"])
     * @return Result containing list of tickers or error
     */
    suspend fun fetchTickers(currencies: List<String>): Result<List<TickerResponse>> {
        return runCatching {
            val currenciesParam = currencies.joinToString(",")
            api.getTickers(currenciesParam)
        }
    }

    /**
     * Fetch available currencies from the API.
     * Note: This endpoint may return 404 - caller should handle with fallback.
     * @return Result containing list of currency codes or error
     */
    suspend fun fetchAvailableCurrencies(): Result<List<String>> {
        return runCatching {
            api.getAvailableCurrencies()
        }
    }
}
