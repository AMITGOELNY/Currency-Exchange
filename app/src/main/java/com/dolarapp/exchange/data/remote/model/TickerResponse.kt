package com.dolarapp.exchange.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for ticker response from Dolar API.
 * Example: GET /v1/tickers?currencies=MXN,ARS
 */
@Serializable
data class TickerResponse(
    @SerialName("book")
    val book: String, // e.g., "usdc_mxn"

    @SerialName("ask")
    val ask: String, // Asking price (buy target currency)

    @SerialName("bid")
    val bid: String, // Bidding price (sell target currency)

    @SerialName("created_at")
    val createdAt: String, // ISO timestamp
)
