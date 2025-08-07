package com.example.exchangerates.di

import com.example.exchangerates.BuildConfig
import com.example.exchangerates.network.ApiConstants
import com.example.exchangerates.network.CurrencyApiService
import com.example.exchangerates.repository.CurrencyRepository
import com.example.exchangerates.repository.CurrencyRepositoryImpl
import com.example.exchangerates.ui.converter.ConverterViewModel
import com.example.exchangerates.ui.favorites.FavoritesViewModel
import com.example.exchangerates.ui.rates.RatesViewModel
import com.example.exchangerates.util.AppPreferences
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {


    single {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level =
                    if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            })
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single {
        get<Retrofit>().create(CurrencyApiService::class.java)
    }

    single<CurrencyRepository> {
        CurrencyRepositoryImpl(get(), get())
    }

    single { AppPreferences(androidContext()) }


    viewModel { RatesViewModel(get(), get()) }
    viewModel { FavoritesViewModel(get(), get()) }
    viewModel { ConverterViewModel(get()) }
}