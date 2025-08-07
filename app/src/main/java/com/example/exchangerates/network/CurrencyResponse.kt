package com.example.exchangerates.network

data class CurrencyResponse(
    val success: Boolean,
    val terms: String?,
    val privacy: String?,
    val timestamp: Long?,
    val source: String?,
    val quotes: Map<String, Double> = emptyMap(),
    val error: ApiError?
)

data class ApiError(
    val code: Int,
    val info: String
)