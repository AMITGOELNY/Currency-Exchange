package com.dolarapp.exchange.data.remote

import com.dolarapp.exchange.data.remote.model.TickerResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for the Dolar API.
 * Base URL: https://api.dolarapp.dev/
 */
interface DolarApiService {

    /**
     * Get exchange rate tickers for specified currencies.
     * @param currencies Comma-separated currency codes (e.g., "MXN,ARS,BRL")
     * @return List of ticker responses with ask/bid rates
     */
    @GET("v1/tickers")
    suspend fun getTickers(
        @Query("currencies") currencies: String
    ): List<TickerResponse>

    /**
     * Get list of available currencies.
     * Note: This endpoint may not be available yet - use fallback if 404.
     * @return List of currency codes
     */
    @GET("v1/tickers-currencies")
    suspend fun getAvailableCurrencies(): List<String>

    companion object {
        const val BASE_URL = "https://api.dolarapp.dev/"
    }
}
