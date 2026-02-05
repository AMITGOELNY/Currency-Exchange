package com.dolarapp.exchange.domain.usecase

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

class ConvertCurrencyUseCaseTest {

    private lateinit var useCase: ConvertCurrencyUseCase
    private lateinit var rate: ExchangeRate

    @Before
    fun setup() {
        useCase = ConvertCurrencyUseCase()
        rate = ExchangeRate(
            targetCurrency = Currency.MXN,
            askRate = BigDecimal("17.50"),
            bidRate = BigDecimal("17.40"),
            timestamp = Instant.now()
        )
    }

    @Test
    fun `fromUsdc uses ask rate and returns 2 decimal places`() {
        val result = useCase(BigDecimal("100"), rate, fromUsdc = true)

        result shouldBe BigDecimal("1750.00")
    }

    @Test
    fun `fromUsdc handles decimal input`() {
        val result = useCase(BigDecimal("10.5"), rate, fromUsdc = true)

        result shouldBe BigDecimal("183.75")
    }

    @Test
    fun `fromUsdc returns zero for zero input`() {
        val result = useCase(BigDecimal.ZERO, rate, fromUsdc = true)

        result shouldBe BigDecimal("0.00")
    }

    @Test
    fun `toUsdc uses bid rate and returns 6 decimal places`() {
        val result = useCase(BigDecimal("1740"), rate, fromUsdc = false)

        result shouldBe BigDecimal("100.000000")
    }

    @Test
    fun `toUsdc handles small amounts`() {
        val result = useCase(BigDecimal("17.40"), rate, fromUsdc = false)

        result shouldBe BigDecimal("1.000000")
    }

    @Test
    fun `returns null for negative amount`() {
        val result = useCase(BigDecimal("-100"), rate, fromUsdc = true)

        result.shouldBeNull()
    }

    @Test
    fun `returns null when bid rate is zero`() {
        val zeroRate = rate.copy(bidRate = BigDecimal.ZERO)

        val result = useCase(BigDecimal("100"), zeroRate, fromUsdc = false)

        result.shouldBeNull()
    }
}
