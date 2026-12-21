package com.example.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class SupportedCurrency(
    val code: String,
    val symbol: String,
    val flag: String,
    val displayName: String
) {
    UAH("UAH", "₴", "🇺🇦", "Ukrainian Hryvnia"),
    USD("USD", "$", "🇺🇸", "US Dollar"),
    EUR("EUR", "€", "🇪🇺", "Euro"),
    CZK("CZK", "Kč", "🇨🇿", "Czech Koruna");

    fun label(): String = "$flag $code ($symbol)"
    fun optionLabel(): String = "$flag $displayName ($code)"

    companion object {
        fun fromCodeOrSymbol(raw: String?): SupportedCurrency {
            if (raw == null || raw.trim().isEmpty()) return UAH
            val trimmed = raw.trim()
            return values().find {
                it.code.equals(trimmed, ignoreCase = true) ||
                it.symbol.equals(trimmed, ignoreCase = true) ||
                it.name.equals(trimmed, ignoreCase = true)
            } ?: UAH
        }
    }
}

// Extension to avoid stdlib Kotlin version mismatch issues with isNullOrBlank
private fun String?.isNull_or_blank(): Boolean {
    return this == null || this.trim().isEmpty()
}

object CurrencyService {
    // Default exchange rates relative to UAH (1 Currency Unit = X UAH)
    // 1 CZK = 2.11 UAH
    // 1 USD = 45.0 UAH
    // 1 EUR = 51.0 UAH
    // 1 UAH = 1.0 UAH
    private val defaultRatesInUah = mapOf(
        SupportedCurrency.UAH to 1.0,
        SupportedCurrency.USD to 45.0,
        SupportedCurrency.EUR to 51.0,
        SupportedCurrency.CZK to 2.11
    )

    private val _ratesInUah = MutableStateFlow(defaultRatesInUah)
    val ratesInUah: StateFlow<Map<SupportedCurrency, Double>> = _ratesInUah.asStateFlow()

    private val _baseCurrency = MutableStateFlow(SupportedCurrency.UAH)
    val baseCurrency: StateFlow<SupportedCurrency> = _baseCurrency.asStateFlow()

    fun setBaseCurrency(currency: SupportedCurrency) {
        _baseCurrency.value = currency
    }

    fun getRateInUah(currencyRaw: String?): Double {
        val curr = SupportedCurrency.fromCodeOrSymbol(currencyRaw)
        return _ratesInUah.value[curr] ?: 1.0
    }

    fun updateRateInUah(currency: SupportedCurrency, rateInUah: Double) {
        val updated = _ratesInUah.value.toMutableMap()
        updated[currency] = rateInUah
        _ratesInUah.value = updated
    }

    /**
     * Converts an amount from source currency to UAH.
     */
    fun convertToUah(amount: Double, sourceCurrencyRaw: String?): Double {
        val sourceCurr = SupportedCurrency.fromCodeOrSymbol(sourceCurrencyRaw)
        val rate = _ratesInUah.value[sourceCurr] ?: 1.0
        return amount * rate
    }

    /**
     * Converts an amount from source currency to target currency.
     */
    fun convert(amount: Double, fromCurrencyRaw: String?, toCurrencyRaw: String?): Double {
        val uahAmount = convertToUah(amount, fromCurrencyRaw)
        val targetCurr = SupportedCurrency.fromCodeOrSymbol(toCurrencyRaw)
        val targetRateInUah = _ratesInUah.value[targetCurr] ?: 1.0
        return if (targetRateInUah > 0) uahAmount / targetRateInUah else uahAmount
    }

    /**
     * Formats an amount using the symbol of the given currency.
     */
    fun format(amount: Double, currencyRaw: String?): String {
        val curr = SupportedCurrency.fromCodeOrSymbol(currencyRaw)
        val isWhole = amount % 1.0 == 0.0
        val formatStr = if (isWhole) "%,.0f" else "%,.2f"
        val formatted = String.format(Locale.US, formatStr, amount).replace(',', ' ')
        return "$formatted ${curr.symbol}"
    }

    /**
     * Formats an amount in UAH.
     */
    fun formatUah(amountInUah: Double): String {
        return format(amountInUah, "UAH")
    }
}
