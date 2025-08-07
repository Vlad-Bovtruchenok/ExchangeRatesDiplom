package com.example.exchangerates.ui.converter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exchangerates.network.Currency
import com.example.exchangerates.repository.CurrencyRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

class ConverterViewModel(private val currencyRepository: CurrencyRepository) : ViewModel() {

    private val _currencies = MutableLiveData<List<Currency>>()
    val currencies: LiveData<List<Currency>> = _currencies

    private val _convertedAmount = MutableLiveData<BigDecimal?>()
    val convertedAmount: LiveData<BigDecimal?> = _convertedAmount

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    val amountToConvert = MutableLiveData<String>("")
    val selectedFromCurrency = MutableLiveData<Currency?>()
    val selectedToCurrency = MutableLiveData<Currency?>()

    private val API_BASE_CURRENCY_CODE = "USD"

    init {
        loadAvailableCurrencies()
    }

    private fun loadAvailableCurrencies(forceRefresh: Boolean = false) {
        _isLoading.value = true
        viewModelScope.launch {
            val allRates = currencyRepository.getLiveRates(
                targetCurrencies = emptyList(),
                forceRefreshRates = forceRefresh
            )

            val usdCurrency = allRates.find { it.code == API_BASE_CURRENCY_CODE }
            if (usdCurrency == null) {
                val ratesWithUSD = mutableListOf<Currency>()
                ratesWithUSD.addAll(allRates)
                ratesWithUSD.add(Currency(code = API_BASE_CURRENCY_CODE, name = "United States Dollar", rate = 1.0, isFavorite = false))
                _currencies.value = ratesWithUSD.sortedBy { it.code }
            } else {
                _currencies.value = allRates.sortedBy { it.code }
            }
            _isLoading.value = false
        }
    }

    fun convert() {

        val amountStr = amountToConvert.value!!
        val fromCurrency = selectedFromCurrency.value!!
        val toCurrency = selectedToCurrency.value!!

        val amount = BigDecimal(amountStr)

        if (fromCurrency.code == toCurrency.code) {
            _convertedAmount.value = amount
            return
        }

        val rateUsdFrom = fromCurrency.rate
        val rateUsdTo = toCurrency.rate

        val amountInBaseCurrency = amount.divide(BigDecimal(rateUsdFrom), 10, RoundingMode.HALF_UP)
        val result = amountInBaseCurrency.multiply(BigDecimal(rateUsdTo))
        _convertedAmount.value = result.setScale(2, RoundingMode.HALF_UP)

    }

    fun swapCurrencies() {
        val from = selectedFromCurrency.value
        val to = selectedToCurrency.value
        selectedFromCurrency.value = to
        selectedToCurrency.value = from

        if (!amountToConvert.value.isNullOrBlank()) {
            convert()
        }
    }

    fun onAmountChanged(text: CharSequence) {
        if (text.toString() != amountToConvert.value) {
            amountToConvert.value = text.toString()
        }

        if (selectedFromCurrency.value != null && selectedToCurrency.value != null && text.isNotBlank()) {
            convert()
        } else if (text.isBlank()){
            _convertedAmount.value = null
        }
    }

    fun onFromCurrencySelected(currency: Currency) {
        if (selectedFromCurrency.value != currency) {
            selectedFromCurrency.value = currency
            if (!amountToConvert.value.isNullOrBlank()) convert()
        }
    }

    fun onToCurrencySelected(currency: Currency) {
        if (selectedToCurrency.value != currency) {
            selectedToCurrency.value = currency
            if (!amountToConvert.value.isNullOrBlank()) convert()
        }
    }
}