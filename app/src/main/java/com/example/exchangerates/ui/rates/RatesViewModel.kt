package com.example.exchangerates.ui.rates

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exchangerates.network.Currency
import com.example.exchangerates.repository.CurrencyRepository
import com.example.exchangerates.util.AppPreferences
import kotlinx.coroutines.launch


class RatesViewModel(
    private val currencyRepository: CurrencyRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {
    private val _currencies = MutableLiveData<List<Currency>>()
    val currencies: LiveData<List<Currency>> = _currencies
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading


    private val targetCurrencyCodes = listOf(
        "BYN", "RUB", "USD", "EUR",
        "PLN", "GBP", "CNY", "KZT", "CHF",
        "CZK", "TRY", "GEL", "DKK", "BGN", "AUD"
    )

    fun loadRates(forceRefreshRates: Boolean = false, forceRefreshNamesInternal: Boolean = false) {
        if (_isLoading.value == true && !forceRefreshRates && !forceRefreshNamesInternal) {
            return
        }
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val ratesFromRepo = currencyRepository.getLiveRates(
                    targetCurrencyCodes,
                    forceRefreshRates = forceRefreshRates,
                    forceRefreshNames = forceRefreshNamesInternal
                )
                val favoriteCodes = appPreferences.favoriteCodesFlow.value
                val currenciesWithFavorites = ratesFromRepo.map { currency ->
                    currency.copy(isFavorite = favoriteCodes.contains(currency.code))
                }
                _currencies.value = currenciesWithFavorites

            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavoriteStatus(currencyCode: String) {
        val currentList = _currencies.value ?: return
        val favoriteCodes = appPreferences.getFavoriteCurrencyCodes().toMutableSet()

        val isCurrentlyFavorite = favoriteCodes.contains(currencyCode)
        if (isCurrentlyFavorite) {
            appPreferences.removeFavoriteCurrency(currencyCode)
            favoriteCodes.remove(currencyCode)
        } else {
            appPreferences.addFavoriteCurrency(currencyCode)
            favoriteCodes.add(currencyCode)
        }

        val updatedList = currentList.map {
            if (it.code == currencyCode) {
                it.copy(isFavorite = !isCurrentlyFavorite)
            } else {
                it
            }
        }
        _currencies.value = updatedList
    }
}
