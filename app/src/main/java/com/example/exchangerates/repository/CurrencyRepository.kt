package com.example.exchangerates.repository

import com.example.exchangerates.network.Currency


interface CurrencyRepository {
    suspend fun getLiveRates(
        targetCurrencies: List<String>,
        forceRefreshRates: Boolean = false,
        forceRefreshNames: Boolean = false
    ): List<Currency>
}