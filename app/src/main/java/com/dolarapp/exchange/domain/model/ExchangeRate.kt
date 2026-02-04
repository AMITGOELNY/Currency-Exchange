package com.dolarapp.exchange.domain.model

import java.math.BigDecimal
import java.time.Instant

data class ExchangeRate(
    val targetCurrency: Currency,
    val askRate: BigDecimal,
    val bidRate: BigDecimal,
    val timestamp: Instant
)
