package com.example.exchangerates.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exchangerates.network.Currency
import com.example.exchangerates.repository.CurrencyRepository
import com.example.exchangerates.util.AppPreferences
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val currencyRepository: CurrencyRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _favoriteCurrencies = MutableLiveData<List<Currency>>()
    val favoriteCurrencies: LiveData<List<Currency>> = _favoriteCurrencies

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty


    private var allRatesSnapshot: List<Currency>? = null


    private val targetCurrencyCodesForSnapshot = listOf(
        "BYN", "RUB", "USD", "EUR",
        "PLN", "GBP", "CNY", "KZT", "CHF",
        "CZK", "TRY", "GEL", "DKK", "BGN", "AUD"
    )

    init {
        loadAllRatesSnapshot()


        appPreferences.favoriteCodesFlow
            .onEach { favoriteCodes ->
                filterFavoritesFromSnapshot(favoriteCodes)
            }

            .launchIn(viewModelScope)
    }

    private fun loadAllRatesSnapshot(forceRefresh: Boolean = false) {
        if (allRatesSnapshot != null && !forceRefresh && appPreferences.isRatesCacheValid()) {
            filterFavoritesFromSnapshot(appPreferences.favoriteCodesFlow.value)
            return
        }


        _isLoading.value = true
        viewModelScope.launch {
            try {
                allRatesSnapshot = currencyRepository.getLiveRates(
                    targetCurrencyCodesForSnapshot,
                    forceRefreshRates = forceRefresh,
                    forceRefreshNames = false
                )
                filterFavoritesFromSnapshot(appPreferences.favoriteCodesFlow.value)
            } catch (e: Exception) {
                allRatesSnapshot = emptyList()
                _favoriteCurrencies.value = emptyList()
                _isEmpty.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun filterFavoritesFromSnapshot(favoriteCodes: Set<String>) {
        val currentAllRates = allRatesSnapshot
        if (currentAllRates == null) {
            return
        }

        val favorites = currentAllRates
            .filter { currency -> favoriteCodes.contains(currency.code) }
            .map { currency -> currency.copy(isFavorite = true) }

        _favoriteCurrencies.value = favorites
        _isEmpty.value = favorites.isEmpty()
    }

    //Метод для удаления/добавления в избранное
    fun toggleFavoriteStatus(currencyCode: String) {
        val isCurrentlyFavorite = appPreferences.favoriteCodesFlow.value.contains(currencyCode.uppercase())
        if (isCurrentlyFavorite) {
            appPreferences.removeFavoriteCurrency(currencyCode)
        } else {
            appPreferences.addFavoriteCurrency(currencyCode)
        }
    }

    //метод для принудительного обновления
    fun refreshData() {
        loadAllRatesSnapshot(forceRefresh = true)
    }
}
