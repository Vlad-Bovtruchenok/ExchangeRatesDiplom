package com.example.exchangerates.util

import android.content.Context
import android.content.SharedPreferences
import com.example.exchangerates.network.Currency
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppPreferences(context: Context) {

    private val gson = Gson()
    private val prefs: SharedPreferences =
        context.getSharedPreferences("currency_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENCY_NAMES_MAP = "currency_names_map"
        private const val KEY_LAST_NAMES_UPDATE_TIMESTAMP = "last_names_update_timestamp"
        private const val NAMES_CACHE_DURATION_MS = 7 * 24 * 60 * 60 * 1000 // 7 дней
        private const val KEY_FAVORITE_CURRENCY_CODES = "favorite_currency_codes"
        private const val KEY_LAST_RATES_UPDATE_TIMESTAMP = "last_rates_update_timestamp"
        const val RATES_CACHE_DURATION_MS = 4 * 60 * 60 * 1000L
        private const val KEY_CACHED_RATES_LIST = "cached_rates_list"
    }

    fun saveRatesList(rates: List<Currency>) {
        val json = gson.toJson(rates)
        prefs.edit().putString(KEY_CACHED_RATES_LIST, json).apply()
    }

    fun getRatesList(): List<Currency>? {
        val json = prefs.getString(KEY_CACHED_RATES_LIST, null)
        if (json != null) {
            val type = object : TypeToken<List<Currency>>() {}.type
            return try {
                val rates = gson.fromJson<List<Currency>>(json, type)
                rates
            } catch (e: Exception) {
                null
            }
        }
        return null
    }

    fun clearRatesCache() {
        prefs.edit()
            .remove(KEY_CACHED_RATES_LIST)
            .remove(KEY_LAST_RATES_UPDATE_TIMESTAMP)
            .apply()
    }

    fun saveLastRatesUpdateTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_RATES_UPDATE_TIMESTAMP, timestamp).apply()
    }

    fun getLastRatesUpdateTimestamp(): Long {
        return prefs.getLong(KEY_LAST_RATES_UPDATE_TIMESTAMP, 0L)
    }

    fun isRatesCacheValid(): Boolean {
        val lastUpdate = getLastRatesUpdateTimestamp()
        if (lastUpdate == 0L) return false
        return (System.currentTimeMillis() - lastUpdate) < RATES_CACHE_DURATION_MS
    }

    fun saveCurrencyNamesMap(namesMap: Map<String, String>) {
        val jsonString = gson.toJson(namesMap)
        prefs.edit().putString(KEY_CURRENCY_NAMES_MAP, jsonString).apply()
        prefs.edit().putLong(KEY_LAST_NAMES_UPDATE_TIMESTAMP, System.currentTimeMillis()).apply()
    }

    fun getCurrencyNamesMap(): Map<String, String>? {
        val jsonString = prefs.getString(KEY_CURRENCY_NAMES_MAP, null)
        return if (jsonString != null) {
            val type = object : TypeToken<Map<String, String>>() {}.type
            gson.fromJson(jsonString, type)
        } else {
            null
        }
    }

    fun isNamesCacheValid(): Boolean {
        val lastUpdate = prefs.getLong(KEY_LAST_NAMES_UPDATE_TIMESTAMP, 0L)
        if (lastUpdate == 0L) return false
        return (System.currentTimeMillis() - lastUpdate) < NAMES_CACHE_DURATION_MS
    }

    fun clearCurrencyNamesCache() {
        prefs.edit()
            .remove(KEY_CURRENCY_NAMES_MAP)
            .remove(KEY_LAST_NAMES_UPDATE_TIMESTAMP)
            .apply()
    }


    private val _favoriteCodesFlow = MutableStateFlow(getFavoriteCurrencyCodesInternal())

    val favoriteCodesFlow: StateFlow<Set<String>> = _favoriteCodesFlow.asStateFlow()


    private fun getFavoriteCurrencyCodesInternal(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITE_CURRENCY_CODES, emptySet()) ?: emptySet()
    }

    fun getFavoriteCurrencyCodes(): Set<String> {
        return getFavoriteCurrencyCodesInternal()
    }


    fun saveFavoriteCurrencyCodes(favoriteCodes: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITE_CURRENCY_CODES, favoriteCodes).apply()
        _favoriteCodesFlow.value = favoriteCodes
    }

    fun addFavoriteCurrency(code: String) {
        val favorites = getFavoriteCurrencyCodesInternal().toMutableSet()
        val uppercaseCode = code.uppercase()
        if (favorites.add(uppercaseCode)) {
            saveFavoriteCurrencyCodes(favorites)
        }
    }

    fun removeFavoriteCurrency(code: String) {
        val favorites = getFavoriteCurrencyCodesInternal().toMutableSet()
        val uppercaseCode = code.uppercase()
        if (favorites.remove(uppercaseCode)) {
            saveFavoriteCurrencyCodes(favorites)
        }
    }

    fun isFavorite(code: String): Boolean {

        return getFavoriteCurrencyCodesInternal().contains(code.uppercase())

    }
}