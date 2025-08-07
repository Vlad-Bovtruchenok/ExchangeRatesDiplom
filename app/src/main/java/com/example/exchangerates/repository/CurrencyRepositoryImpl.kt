package com.example.exchangerates.repository

import com.example.exchangerates.network.Currency
import com.example.exchangerates.network.CurrencyApiService
import com.example.exchangerates.util.AppPreferences

class CurrencyRepositoryImpl(
    private val apiService: CurrencyApiService,
    private val appPreferences: AppPreferences
) : CurrencyRepository {

    private var currencyNamesMap: Map<String, String>? = null
    private var inMemoryCachedRates: List<Currency>? = null

    private suspend fun ensureCurrencyNamesLoaded(forceRefresh: Boolean = false) {

        if (!forceRefresh && currencyNamesMap != null) {
            return
        }


        if (!forceRefresh) {

            val cachedNames = appPreferences.getCurrencyNamesMap()

            if (cachedNames != null && appPreferences.isNamesCacheValid()) {
                currencyNamesMap = cachedNames
                return
            }
        }


        val listResponse = apiService.getCurrencyList()
        currencyNamesMap = listResponse.currencies!!
        appPreferences.saveCurrencyNamesMap(listResponse.currencies)
    }

    private fun getCurrencyName(code: String): String {
        return currencyNamesMap!![code.uppercase()]!!
    }

    override suspend fun getLiveRates(
        targetCurrencies: List<String>,
        forceRefreshRates: Boolean,
        forceRefreshNames: Boolean
    ): List<Currency> {

        ensureCurrencyNamesLoaded(forceRefresh = forceRefreshNames)

        if (!forceRefreshRates && appPreferences.isRatesCacheValid()) {
            inMemoryCachedRates?.let {
                return filterRatesByTarget(it, targetCurrencies)
            }
            appPreferences.getRatesList()?.let { ratesFromPrefs ->
                inMemoryCachedRates = ratesFromPrefs
                return filterRatesByTarget(ratesFromPrefs, targetCurrencies)
            }
        }


        val currenciesQueryParam = targetCurrencies.joinToString(",").ifEmpty { null }
        val ratesResponse = apiService.getLiveRates(currencies = currenciesQueryParam)


        val resultCurrencies = ratesResponse.quotes.mapNotNull { (key, rateValue) ->
            val currencyCode = key.takeLast(3).uppercase()
            if (targetCurrencies.isEmpty() || targetCurrencies.contains(currencyCode)) {
                Currency(
                    code = currencyCode,
                    name = getCurrencyName(currencyCode),
                    rate = rateValue
                )
            } else {
                null
            }
        }


        inMemoryCachedRates = resultCurrencies
        appPreferences.saveRatesList(resultCurrencies)
        appPreferences.saveLastRatesUpdateTimestamp(System.currentTimeMillis())
        return resultCurrencies
    }

    private fun filterRatesByTarget(
        ratesToFilter: List<Currency>,
        targetCurrencies: List<String>
    ): List<Currency> {
        return if (targetCurrencies.isEmpty()) {
            ratesToFilter
        } else {
            ratesToFilter.filter { targetCurrencies.contains(it.code) }
        }
    }
}