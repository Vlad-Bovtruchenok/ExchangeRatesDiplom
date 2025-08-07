package com.example.exchangerates.network

import com.example.exchangerates.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Query

interface CurrencyApiService {
    @GET("live")
    suspend fun getLiveRates(
        @Query("access_key") apiKey: String = BuildConfig.API_KEY,
        @Query("currencies") currencies: String? = null
    ): CurrencyResponse

    @GET("list")
    suspend fun getCurrencyList(
        @Query("access_key") apiKey: String = BuildConfig.API_KEY
    ): CurrencyListResponse
}