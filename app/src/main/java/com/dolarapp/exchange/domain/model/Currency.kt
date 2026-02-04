package com.dolarapp.exchange.domain.model

data class Currency(
    val code: String,
    val symbol: String,
    val flag: String
) {
    companion object {
        val USDC = Currency(code = "USDC", symbol = "$", flag = "🇺🇸")
        val MXN = Currency(code = "MXN", symbol = "$", flag = "🇲🇽")
        val ARS = Currency(code = "ARS", symbol = "$", flag = "🇦🇷")
        val BRL = Currency(code = "BRL", symbol = "R$", flag = "🇧🇷")
        val COP = Currency(code = "COP", symbol = "$", flag = "🇨🇴")

        val SUPPORTED = listOf(MXN, ARS, BRL, COP)

        fun fromCode(code: String): Currency? = when (code.uppercase()) {
            "USDC" -> USDC
            "MXN" -> MXN
            "ARS" -> ARS
            "BRL" -> BRL
            "COP" -> COP
            else -> null
        }
    }
}
