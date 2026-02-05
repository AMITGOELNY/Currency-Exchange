package com.dolarapp.exchange.presentation.exchange

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.domain.usecase.ConvertCurrencyUseCase
import com.dolarapp.exchange.domain.usecase.GetAvailableCurrenciesUseCase
import com.dolarapp.exchange.domain.usecase.GetExchangeRatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class ExchangeViewModel @Inject constructor(
    private val getExchangeRates: GetExchangeRatesUseCase,
    private val getAvailableCurrencies: GetAvailableCurrenciesUseCase,
    private val convertCurrency: ConvertCurrencyUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ExchangeState())
    val state: StateFlow<ExchangeState> = _state.asStateFlow()

    private val _effects = Channel<ExchangeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var exchangeRates: Map<String, ExchangeRate> = emptyMap()

    init {
        loadInitialData()
    }

    fun onIntent(intent: ExchangeIntent) {
        when (intent) {
            is ExchangeIntent.UpdateUsdcAmount -> updateUsdcAmount(intent.amount)
            is ExchangeIntent.UpdateTargetAmount -> updateTargetAmount(intent.amount)
            is ExchangeIntent.SelectCurrency -> selectCurrency(intent.currency)
            is ExchangeIntent.SwapCurrencies -> swapCurrencies()
            is ExchangeIntent.RefreshRates -> refreshRates()
            is ExchangeIntent.DismissError -> dismissError()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            // Load available currencies
            getAvailableCurrencies()
                .onSuccess { currencies ->
                    _state.update { it.copy(availableCurrencies = currencies) }
                }
                .onFailure { error ->
                    _state.update { it.copy(availableCurrencies = Currency.SUPPORTED) }
                }

            // Load exchange rates for all supported currencies
            loadExchangeRates()
        }
    }

    private suspend fun loadExchangeRates() {
        val currencies = _state.value.availableCurrencies.ifEmpty { Currency.SUPPORTED }
        val currencyCodes = currencies.map { it.code }

        getExchangeRates(currencyCodes)
            .onSuccess { rates ->
                exchangeRates = rates.associateBy { it.targetCurrency.code }
                val currentRate = exchangeRates[_state.value.selectedCurrency.code]
                _state.update {
                    it.copy(
                        isLoading = false,
                        exchangeRate = currentRate,
                        error = null
                    )
                }
                recalculateConversion()
            }
            .onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load exchange rates"
                    )
                }
                _effects.send(ExchangeEffect.ShowError(error.message ?: "Network error"))
            }
    }

    private fun updateUsdcAmount(amount: String) {
        if (!isValidInput(amount)) return

        _state.update {
            it.copy(
                usdcAmount = amount,
                activeField = InputField.USDC
            )
        }
        calculateTargetAmount(amount)
    }

    private fun updateTargetAmount(amount: String) {
        if (!isValidInput(amount)) return

        _state.update {
            it.copy(
                targetAmount = amount,
                activeField = InputField.TARGET
            )
        }
        calculateUsdcAmount(amount)
    }

    private fun selectCurrency(currency: Currency) {
        val rate = exchangeRates[currency.code]
        _state.update {
            it.copy(
                selectedCurrency = currency,
                exchangeRate = rate
            )
        }
        recalculateConversion()

        viewModelScope.launch {
            _effects.send(ExchangeEffect.HapticFeedback)
        }
    }

    private fun swapCurrencies() {
        _state.update {
            it.copy(
                isSwapped = !it.isSwapped,
                usdcAmount = it.targetAmount,
                targetAmount = it.usdcAmount,
                activeField = if (it.activeField == InputField.USDC) InputField.TARGET else InputField.USDC
            )
        }

        viewModelScope.launch {
            _effects.send(ExchangeEffect.HapticFeedback)
        }
    }

    private fun refreshRates() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            loadExchangeRates()
        }
    }

    private fun dismissError() {
        _state.update { it.copy(error = null) }
    }

    private fun calculateTargetAmount(usdcAmount: String) {
        val rate = _state.value.exchangeRate ?: return
        val amount = usdcAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO

        val converted = if (_state.value.isSwapped) {
            convertCurrency(amount, rate, fromUsdc = false)
        } else {
            convertCurrency(amount, rate, fromUsdc = true)
        }

        _state.update {
            it.copy(targetAmount = converted?.stripTrailingZeros()?.toPlainString() ?: "")
        }
    }

    private fun calculateUsdcAmount(targetAmount: String) {
        val rate = _state.value.exchangeRate ?: return
        val amount = targetAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO

        val converted = if (_state.value.isSwapped) {
            convertCurrency(amount, rate, fromUsdc = true)
        } else {
            convertCurrency(amount, rate, fromUsdc = false)
        }

        _state.update {
            it.copy(usdcAmount = converted?.stripTrailingZeros()?.toPlainString() ?: "")
        }
    }

    private fun recalculateConversion() {
        val state = _state.value
        when (state.activeField) {
            InputField.USDC -> calculateTargetAmount(state.usdcAmount)
            InputField.TARGET -> calculateUsdcAmount(state.targetAmount)
        }
    }

    private fun isValidInput(input: String): Boolean {
        if (input.isEmpty()) return true
        return input.matches(Regex("^\\d*\\.?\\d*$"))
    }
}
