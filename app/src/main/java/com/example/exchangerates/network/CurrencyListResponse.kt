package com.example.exchangerates.network

data class CurrencyListResponse(
    val success: Boolean,
    val terms: String?,
    val privacy: String?,
    val currencies: Map<String, String>?
)