package com.example.exchangerates.ui.converter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import com.example.exchangerates.databinding.FragmentConverterBinding
import com.example.exchangerates.network.Currency
import org.koin.androidx.viewmodel.ext.android.viewModel

class ConverterFragment : Fragment() {

    private var _binding: FragmentConverterBinding? = null
    private val binding get() = _binding!!
    private val converterViewModel: ConverterViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConverterBinding.inflate(inflater, container, false)
        binding.viewModel = converterViewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupSpinners()
    }

    private fun setupObservers() {
        converterViewModel.currencies.observe(viewLifecycleOwner, Observer { currencies ->
            if (currencies != null) {
                updateSpinnerAdapter(binding.spinnerFromCurrency, currencies)
                updateSpinnerAdapter(binding.spinnerToCurrency, currencies)


                converterViewModel.selectedFromCurrency.value?.let { currentFrom ->
                    val position = currencies.indexOfFirst { it.code == currentFrom.code }
                    if (position != -1) binding.spinnerFromCurrency.setSelection(position)
                } ?: run {
                    currencies.find { it.code == "EUR" }?.let { defaultFrom ->
                        converterViewModel.onFromCurrencySelected(defaultFrom)
                        binding.spinnerFromCurrency.setSelection(currencies.indexOf(defaultFrom))
                    }
                }


                converterViewModel.selectedToCurrency.value?.let { currentTo ->
                    val position = currencies.indexOfFirst { it.code == currentTo.code }
                    if (position != -1) binding.spinnerToCurrency.setSelection(position)
                } ?: run {
                    currencies.find { it.code == "USD" }?.let { defaultTo ->
                        converterViewModel.onToCurrencySelected(defaultTo)
                        binding.spinnerToCurrency.setSelection(currencies.indexOf(defaultTo))
                    }
                }
            }
        })

        converterViewModel.selectedFromCurrency.observe(viewLifecycleOwner) { currency ->
            currency?.let {
                val adapter = binding.spinnerFromCurrency.adapter as? ArrayAdapter<Currency>
                adapter?.let {
                    val position = it.getPosition(currency)
                    if (binding.spinnerFromCurrency.selectedItemPosition != position) {
                        binding.spinnerFromCurrency.setSelection(position)
                    }
                }
            }
        }

        converterViewModel.selectedToCurrency.observe(viewLifecycleOwner) { currency ->
            currency?.let {
                val adapter = binding.spinnerToCurrency.adapter as? ArrayAdapter<Currency>
                adapter?.let {
                    val position = it.getPosition(currency)
                    if (binding.spinnerToCurrency.selectedItemPosition != position) {
                        binding.spinnerToCurrency.setSelection(position)
                    }
                }
            }
        }
    }

    private fun updateSpinnerAdapter(spinner: android.widget.Spinner, currencies: List<Currency>) {
        val adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, currencies).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        spinner.adapter = adapter
    }


    private fun setupSpinners() {
        binding.spinnerFromCurrency.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selected = parent?.getItemAtPosition(position) as? Currency
                    selected?.let {
                        converterViewModel.onFromCurrencySelected(it)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spinnerToCurrency.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selected = parent?.getItemAtPosition(position) as? Currency
                    selected?.let {
                        converterViewModel.onToCurrencySelected(it)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}