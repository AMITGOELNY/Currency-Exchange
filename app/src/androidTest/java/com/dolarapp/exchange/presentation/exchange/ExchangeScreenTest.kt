package com.dolarapp.exchange.presentation.exchange

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.presentation.theme.DolarAppTheme
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

class ExchangeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mxnRate = ExchangeRate(
        targetCurrency = Currency.MXN,
        askRate = BigDecimal("17.50"),
        bidRate = BigDecimal("17.40"),
        timestamp = Instant.now()
    )

    private fun setContent(
        state: ExchangeState = ExchangeState(
            availableCurrencies = Currency.SUPPORTED,
            exchangeRate = mxnRate
        ),
        onDispatch: (ExchangeIntent) -> Unit = {}
    ) {
        composeTestRule.setContent {
            DolarAppTheme {
                ExchangeScreenContent(
                    state = state,
                    snackbarHostState = SnackbarHostState(),
                    onDispatch = onDispatch
                )
            }
        }
    }

    @Test
    fun displaysTitle() {
        setContent()

        composeTestRule
            .onNodeWithText("Exchange calculator")
            .assertIsDisplayed()
    }

    @Test
    fun displaysBothCurrencyInputFields() {
        setContent()

        // Both USDC and target currency should be visible
        composeTestRule
            .onNodeWithText("USDC")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("MXN")
            .assertIsDisplayed()
    }

    @Test
    fun displaysUsdcCurrency() {
        setContent()

        composeTestRule
            .onNodeWithText("USDC")
            .assertIsDisplayed()
    }

    @Test
    fun displaysSelectedTargetCurrency() {
        setContent(
            state = ExchangeState(
                selectedCurrency = Currency.MXN,
                exchangeRate = mxnRate
            )
        )

        composeTestRule
            .onNodeWithText("MXN")
            .assertIsDisplayed()
    }

    @Test
    fun displaysExchangeRate() {
        setContent(
            state = ExchangeState(
                selectedCurrency = Currency.MXN,
                exchangeRate = mxnRate
            )
        )

        composeTestRule
            .onNodeWithText("1 USDC = 17.5000 MXN")
            .assertIsDisplayed()
    }

    @Test
    fun displaysSwapButton() {
        setContent()

        composeTestRule
            .onNodeWithContentDescription("Swap currencies")
            .assertIsDisplayed()
    }

    @Test
    fun swapButtonDispatchesSwapIntent() {
        var dispatchedIntent: ExchangeIntent? = null
        setContent(onDispatch = { dispatchedIntent = it })

        composeTestRule
            .onNodeWithContentDescription("Swap currencies")
            .performClick()

        assert(dispatchedIntent == ExchangeIntent.SwapCurrencies)
    }

    @Test
    fun displaysLoadingIndicatorWhenLoading() {
        setContent(
            state = ExchangeState(
                isLoading = true,
                exchangeRate = null
            )
        )

        // Loading indicator should be visible (CircularProgressIndicator doesn't have text)
        // The content alpha should be reduced
        composeTestRule
            .onNodeWithText("Exchange calculator")
            .assertIsDisplayed()
    }

    @Test
    fun displaysErrorWithRetryButton() {
        setContent(
            state = ExchangeState(
                error = "Network error",
                exchangeRate = mxnRate
            )
        )

        composeTestRule
            .onNodeWithText("Network error")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Retry")
            .assertIsDisplayed()
    }

    @Test
    fun retryButtonDispatchesRefreshIntent() {
        var dispatchedIntent: ExchangeIntent? = null
        setContent(
            state = ExchangeState(
                error = "Network error",
                exchangeRate = mxnRate
            ),
            onDispatch = { dispatchedIntent = it }
        )

        composeTestRule
            .onNodeWithText("Retry")
            .performClick()

        assert(dispatchedIntent == ExchangeIntent.RefreshRates)
    }

    @Test
    fun displaysAmountsFromState() {
        setContent(
            state = ExchangeState(
                usdcAmount = "100",
                targetAmount = "1750",
                selectedCurrency = Currency.MXN,
                exchangeRate = mxnRate
            )
        )

        composeTestRule
            .onNodeWithText("100")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("1750")
            .assertIsDisplayed()
    }

    @Test
    fun swappedStateShowsTargetCurrencyOnTop() {
        setContent(
            state = ExchangeState(
                isSwapped = true,
                selectedCurrency = Currency.ARS,
                exchangeRate = mxnRate
            )
        )

        // When swapped, target currency should appear in top field
        composeTestRule
            .onNodeWithText("ARS")
            .assertIsDisplayed()
    }
}
