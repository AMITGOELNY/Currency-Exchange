package com.dolarapp.exchange.presentation.exchange

import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate

data class ExchangeState(
    val usdcAmount: String = "",
    val targetAmount: String = "",
    val selectedCurrency: Currency = Currency.MXN,
    val availableCurrencies: List<Currency> = emptyList(),
    val exchangeRate: ExchangeRate? = null,
    val isSwapped: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val activeField: InputField = InputField.USDC
)

enum class InputField {
    USDC,
    TARGET
}

sealed interface ExchangeIntent {
    data class UpdateUsdcAmount(val amount: String) : ExchangeIntent
    data class UpdateTargetAmount(val amount: String) : ExchangeIntent
    data class SelectCurrency(val currency: Currency) : ExchangeIntent
    data object SwapCurrencies : ExchangeIntent
    data object RefreshRates : ExchangeIntent
    data object DismissError : ExchangeIntent
}

sealed interface ExchangeEffect {
    data class ShowError(val message: String) : ExchangeEffect
    data object HapticFeedback : ExchangeEffect
}
