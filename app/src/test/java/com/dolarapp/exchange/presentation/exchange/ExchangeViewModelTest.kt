package com.dolarapp.exchange.presentation.exchange

import app.cash.turbine.test
import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.domain.usecase.ConvertCurrencyUseCase
import com.dolarapp.exchange.domain.usecase.GetAvailableCurrenciesUseCase
import com.dolarapp.exchange.domain.usecase.GetExchangeRatesUseCase
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getExchangeRates: GetExchangeRatesUseCase
    private lateinit var getAvailableCurrencies: GetAvailableCurrenciesUseCase
    private lateinit var convertCurrency: ConvertCurrencyUseCase

    private val mxnRate = ExchangeRate(
        targetCurrency = Currency.MXN,
        askRate = BigDecimal("17.50"),
        bidRate = BigDecimal("17.40"),
        timestamp = Instant.now()
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getExchangeRates = mockk()
        getAvailableCurrencies = mockk()
        convertCurrency = ConvertCurrencyUseCase()

        coEvery { getAvailableCurrencies() } returns Result.success(Currency.SUPPORTED)
        coEvery { getExchangeRates(any()) } returns Result.success(listOf(mxnRate))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = ExchangeViewModel(
        getExchangeRates,
        getAvailableCurrencies,
        convertCurrency
    )

    @Test
    fun `initial load fetches currencies and rates`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.state.value.availableCurrencies shouldBe Currency.SUPPORTED
        viewModel.state.value.exchangeRate shouldBe mxnRate
        viewModel.state.value.isLoading.shouldBeFalse()
    }

    @Test
    fun `initial load shows error when rates fail`() = runTest(testDispatcher) {
        coEvery { getExchangeRates(any()) } returns Result.failure(Exception("Network error"))

        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.state.value.error shouldBe "Network error"
        viewModel.state.value.isLoading.shouldBeFalse()
    }

    @Test
    fun `UpdateUsdcAmount updates amount and calculates target`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("100"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe "100"
        viewModel.state.value.targetAmount shouldBe "1750"
        viewModel.state.value.activeField shouldBe InputField.USDC
    }

    @Test
    fun `UpdateUsdcAmount ignores invalid input`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("abc"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe ""
    }

    @Test
    fun `UpdateTargetAmount updates amount and calculates usdc`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateTargetAmount("1740"))
        advanceUntilIdle()

        viewModel.state.value.targetAmount shouldBe "1740"
        viewModel.state.value.usdcAmount shouldBe "100"
        viewModel.state.value.activeField shouldBe InputField.TARGET
    }

    @Test
    fun `SwapCurrencies swaps amounts and toggles flag`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("100"))
        advanceUntilIdle()
        val targetBefore = viewModel.state.value.targetAmount

        viewModel.onDispatch(ExchangeIntent.SwapCurrencies)
        advanceUntilIdle()

        viewModel.state.value.isSwapped.shouldBeTrue()
        viewModel.state.value.usdcAmount shouldBe targetBefore
        viewModel.state.value.targetAmount shouldBe "100"
    }

    @Test
    fun `SwapCurrencies emits haptic feedback effect`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onDispatch(ExchangeIntent.SwapCurrencies)
            advanceUntilIdle()

            awaitItem() shouldBe ExchangeEffect.HapticFeedback
        }
    }

    @Test
    fun `SelectCurrency updates currency and rate`() = runTest(testDispatcher) {
        val arsRate = ExchangeRate(
            targetCurrency = Currency.ARS,
            askRate = BigDecimal("1000"),
            bidRate = BigDecimal("990"),
            timestamp = Instant.now()
        )
        coEvery { getExchangeRates(any()) } returns Result.success(listOf(mxnRate, arsRate))

        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.SelectCurrency(Currency.ARS))
        advanceUntilIdle()

        viewModel.state.value.selectedCurrency shouldBe Currency.ARS
        viewModel.state.value.exchangeRate shouldBe arsRate
    }

    @Test
    fun `RefreshRates sets loading and fetches rates`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.state.test {
            skipItems(1)

            viewModel.onDispatch(ExchangeIntent.RefreshRates)

            val loadingState = awaitItem()
            loadingState.isLoading.shouldBeTrue()

            advanceUntilIdle()
            val loadedState = awaitItem()
            loadedState.isLoading.shouldBeFalse()
        }
    }

    @Test
    fun `DismissError clears error state`() = runTest(testDispatcher) {
        coEvery { getExchangeRates(any()) } returns Result.failure(Exception("Error"))

        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.state.value.error shouldBe "Error"

        coEvery { getExchangeRates(any()) } returns Result.success(listOf(mxnRate))
        viewModel.onDispatch(ExchangeIntent.DismissError)
        advanceUntilIdle()

        viewModel.state.value.error.shouldBeNull()
    }

    // Input validation tests

    @Test
    fun `UpdateUsdcAmount rejects input with too many digits`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // 16 digits should be rejected (max 15)
        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("1234567890123456"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe ""
    }

    @Test
    fun `UpdateUsdcAmount rejects input with too many decimal places`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // 7 decimal places should be rejected (max 6)
        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("1.1234567"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe ""
    }

    @Test
    fun `UpdateUsdcAmount accepts valid decimal input`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("123.456"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe "123.456"
    }

    @Test
    fun `calculation handles leading zeros correctly`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // "007" should be sanitized to "7" for calculation
        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("007"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe "007"
        // Target should be calculated as 7 * 17.50 = 122.5
        viewModel.state.value.targetAmount shouldBe "122.5"
    }

    @Test
    fun `calculation handles leading decimal correctly`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // ".5" should be sanitized to "0.5" for calculation
        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount(".5"))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe ".5"
        // Target should be calculated as 0.5 * 17.50 = 8.75
        viewModel.state.value.targetAmount shouldBe "8.75"
    }

    @Test
    fun `UpdateUsdcAmount accepts empty string`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount("100"))
        advanceUntilIdle()
        viewModel.onDispatch(ExchangeIntent.UpdateUsdcAmount(""))
        advanceUntilIdle()

        viewModel.state.value.usdcAmount shouldBe ""
        viewModel.state.value.targetAmount shouldBe ""
    }
}
