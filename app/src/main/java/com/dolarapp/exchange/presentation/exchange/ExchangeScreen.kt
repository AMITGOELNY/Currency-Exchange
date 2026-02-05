package com.dolarapp.exchange.presentation.exchange

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dolarapp.exchange.R
import com.dolarapp.exchange.domain.model.Currency
import com.dolarapp.exchange.domain.model.ExchangeRate
import com.dolarapp.exchange.presentation.exchange.components.CurrencyBottomSheet
import com.dolarapp.exchange.presentation.exchange.components.CurrencyInputField
import com.dolarapp.exchange.presentation.exchange.components.RateShimmer
import com.dolarapp.exchange.presentation.exchange.components.SwapButton
import com.dolarapp.exchange.presentation.theme.DolarAppTheme
import kotlinx.coroutines.flow.collectLatest
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

@Composable
fun ExchangeScreen(
    viewModel: ExchangeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val view = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is ExchangeEffect.HapticFeedback -> {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }

                is ExchangeEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    ExchangeScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onDispatch = viewModel::onDispatch
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExchangeScreenContent(
    state: ExchangeState,
    snackbarHostState: SnackbarHostState,
    onDispatch: (ExchangeIntent) -> Unit
) {
    var showCurrencySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val contentAlpha by animateFloatAsState(
        targetValue = if (state.isLoading && state.exchangeRate == null) 0.5f else 1f,
        animationSpec = tween(300),
        label = "contentAlpha"
    )

    val youSendLabel = stringResource(R.string.you_send)
    val youReceiveLabel = stringResource(R.string.you_receive)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.currency_exchange_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = state.isLoading && state.exchangeRate != null,
            onRefresh = { onDispatch(ExchangeIntent.RefreshRates) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .alpha(contentAlpha),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Top input field (USDC or Target based on swap state)
                    val topCurrency = if (state.isSwapped) state.selectedCurrency else Currency.USDC
                    val topAmount = if (state.isSwapped) state.targetAmount else state.usdcAmount
                    val topLabel = youSendLabel
                    val onTopAmountChange: (String) -> Unit = if (state.isSwapped) {
                        { onDispatch(ExchangeIntent.UpdateTargetAmount(it)) }
                    } else {
                        { onDispatch(ExchangeIntent.UpdateUsdcAmount(it)) }
                    }

                    CurrencyInputField(
                        currency = topCurrency,
                        amount = topAmount,
                        onAmountChange = onTopAmountChange,
                        onCurrencyClick = if (state.isSwapped) {
                            { showCurrencySheet = true }
                        } else null,
                        label = topLabel,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Swap button
                    SwapButton(
                        onClick = { onDispatch(ExchangeIntent.SwapCurrencies) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bottom input field (Target or USDC based on swap state)
                    val bottomCurrency = if (state.isSwapped) Currency.USDC else state.selectedCurrency
                    val bottomAmount = if (state.isSwapped) state.usdcAmount else state.targetAmount
                    val bottomLabel = youReceiveLabel
                    val onBottomAmountChange: (String) -> Unit = if (state.isSwapped) {
                        { onDispatch(ExchangeIntent.UpdateUsdcAmount(it)) }
                    } else {
                        { onDispatch(ExchangeIntent.UpdateTargetAmount(it)) }
                    }

                    CurrencyInputField(
                        currency = bottomCurrency,
                        amount = bottomAmount,
                        onAmountChange = onBottomAmountChange,
                        onCurrencyClick = if (!state.isSwapped) {
                            { showCurrencySheet = true }
                        } else null,
                        label = bottomLabel,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Exchange rate display with shimmer loading
                    RateDisplay(
                        rate = state.exchangeRate,
                        currencyCode = state.selectedCurrency.code,
                        isLoading = state.isLoading
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Error with retry
                    AnimatedVisibility(
                        visible = state.error != null,
                        enter = fadeIn() + slideInVertically { it },
                        exit = fadeOut() + slideOutVertically { it }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 24.dp)
                        ) {
                            Text(
                                text = state.error ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            TextButton(onClick = { onDispatch(ExchangeIntent.RefreshRates) }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                // Initial loading overlay
                if (state.isLoading && state.exchangeRate == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    // Currency selection bottom sheet
    if (showCurrencySheet) {
        CurrencyBottomSheet(
            currencies = state.availableCurrencies.ifEmpty { Currency.SUPPORTED },
            selectedCurrency = state.selectedCurrency,
            onCurrencySelected = { currency ->
                onDispatch(ExchangeIntent.SelectCurrency(currency))
            },
            onDismiss = { showCurrencySheet = false },
            sheetState = sheetState
        )
    }
}

@Composable
private fun RateDisplay(
    rate: ExchangeRate?,
    currencyCode: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedContent(
            targetState = rate to isLoading,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "rateContent"
        ) { (currentRate, loading) ->
            when {
                currentRate != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.rate_format,
                                currentRate.askRate.setScale(4, RoundingMode.HALF_UP).toPlainString(),
                                currencyCode
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (loading) {
                                stringResource(R.string.rate_updates_automatically)
                            } else {
                                stringResource(R.string.rate_updates_automatically)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                loading -> {
                    RateShimmer()
                }
                else -> {
                    // Empty state - no rate and not loading
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ExchangeScreenPreview() {
    DolarAppTheme {
        ExchangeScreenContent(
            state = ExchangeState(
                usdcAmount = "100",
                targetAmount = "1750.00",
                selectedCurrency = Currency.MXN,
                availableCurrencies = Currency.SUPPORTED,
                exchangeRate = ExchangeRate(
                    targetCurrency = Currency.MXN,
                    askRate = BigDecimal("17.50"),
                    bidRate = BigDecimal("17.40"),
                    timestamp = Instant.now()
                )
            ),
            snackbarHostState = SnackbarHostState(),
            onDispatch = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ExchangeScreenLoadingPreview() {
    DolarAppTheme {
        ExchangeScreenContent(
            state = ExchangeState(
                isLoading = true,
                exchangeRate = null
            ),
            snackbarHostState = SnackbarHostState(),
            onDispatch = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ExchangeScreenErrorPreview() {
    DolarAppTheme {
        ExchangeScreenContent(
            state = ExchangeState(
                error = "Unable to connect. Check your internet connection.",
                exchangeRate = ExchangeRate(
                    targetCurrency = Currency.MXN,
                    askRate = BigDecimal("17.50"),
                    bidRate = BigDecimal("17.40"),
                    timestamp = Instant.now()
                )
            ),
            snackbarHostState = SnackbarHostState(),
            onDispatch = {}
        )
    }
}
