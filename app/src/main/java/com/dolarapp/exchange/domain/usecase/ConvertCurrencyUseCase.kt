package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.ExchangeRate
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

class ConvertCurrencyUseCase @Inject constructor() {

    /**
     * Convert amount between USDc and target currency.
     *
     * @param amount The amount to convert
     * @param rate The exchange rate for the target currency
     * @param fromUsdc True if converting FROM USDc TO target, false if converting TO USDc FROM target
     * @return Converted amount, or null if conversion fails
     */
    operator fun invoke(
        amount: BigDecimal,
        rate: ExchangeRate,
        fromUsdc: Boolean
    ): BigDecimal? {
        if (amount < BigDecimal.ZERO) return null

        return if (fromUsdc) {
            // Converting FROM USDc TO target currency: use ask rate
            // User is "buying" target currency
            amount.multiply(rate.askRate).setScale(2, RoundingMode.HALF_UP)
        } else {
            // Converting TO USDc FROM target currency: use bid rate
            // User is "selling" target currency
            if (rate.bidRate.compareTo(BigDecimal.ZERO) == 0) return null
            amount.divide(rate.bidRate, 6, RoundingMode.HALF_UP)
        }
    }
}
