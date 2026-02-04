package com.dolarapp.exchange.data.repository

import com.dolarapp.exchange.data.remote.RemoteDataSource
import com.dolarapp.exchange.data.remote.model.TickerResponse
import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.domain.repository.ExchangeRepository
import java.math.BigDecimal
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExchangeRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource
) : ExchangeRepository {

    override suspend fun getExchangeRates(currencies: List<String>): Result<List<ExchangeRate>> {
        return remoteDataSource.fetchTickers(currencies)
            .map { responses -> responses.mapNotNull { it.toDomain() } }
    }

    override suspend fun getAvailableCurrencies(): Result<List<Currency>> {
        return remoteDataSource.fetchAvailableCurrencies()
            .map { codes -> codes.mapNotNull { Currency.fromCode(it) } }
            .recoverCatching {
                // Fallback to hardcoded list if API unavailable
                Currency.SUPPORTED
            }
    }

    private fun TickerResponse.toDomain(): ExchangeRate? {
        val currencyCode = extractCurrencyCode(book) ?: return null
        val currency = Currency.fromCode(currencyCode) ?: return null

        return ExchangeRate(
            targetCurrency = currency,
            askRate = BigDecimal(ask),
            bidRate = BigDecimal(bid),
            timestamp = parseTimestamp(createdAt)
        )
    }

    private fun extractCurrencyCode(book: String): String? {
        // book format: "usdc_mxn" -> extract "mxn"
        return book.split("_").getOrNull(1)?.uppercase()
    }

    private fun parseTimestamp(isoString: String): Instant {
        return runCatching { Instant.parse(isoString) }
            .getOrDefault(Instant.now())
    }
}
