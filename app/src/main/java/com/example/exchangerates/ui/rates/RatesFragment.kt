package com.example.exchangerates.ui.rates

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exchangerates.R
import com.example.exchangerates.databinding.FragmentRatesBinding
import com.example.exchangerates.network.Currency
import org.koin.androidx.viewmodel.ext.android.viewModel

class RatesFragment : Fragment() {
    private var _binding: FragmentRatesBinding? = null
    private val binding get() = _binding!!

    private val ratesViewModel: RatesViewModel by viewModel()
    private lateinit var currencyAdapter: CurrencyAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRatesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currencyAdapter = CurrencyAdapter { currency, _ ->
            showCurrencyActionsDialog(currency)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = currencyAdapter
        }

        ratesViewModel.currencies.observe(viewLifecycleOwner) { currencies ->
            currencyAdapter.submitList(currencies)
            binding.recyclerView.visibility = if (currencies.isNullOrEmpty() && !ratesViewModel.isLoading.value!!) View.GONE else View.VISIBLE
        }

        ratesViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->

            if (isLoading && currencyAdapter.itemCount == 0) {
                binding.progressBar.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else if (!isLoading) {
                binding.progressBar.visibility = View.GONE
                if (currencyAdapter.itemCount > 0) {
                    binding.recyclerView.visibility = View.VISIBLE
                }
            }
        }


        if (ratesViewModel.currencies.value.isNullOrEmpty()) {
            ratesViewModel.loadRates()
        }
    }

    private fun showCurrencyActionsDialog(currency: Currency) {
        val items = arrayOf(
            getString(R.string.share),
            if (currency.isFavorite) getString(R.string.delete_favorites) else getString(R.string.add_to_favorites)
        )
        AlertDialog.Builder(requireContext())
            .setTitle(currency.name)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> shareCurrency(currency)
                    1 -> ratesViewModel.toggleFavoriteStatus(currency.code)
                }
            }
            .show()
    }

    private fun shareCurrency(currency: Currency) {

        val shareText = "${getString(R.string.current_rate)} ${currency.name} (${currency.code}): ${"%.4f".format(currency.rate)}"

        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }


        val chooserTitle = "Поделиться курсом ${currency.code} через"
        val shareIntent = Intent.createChooser(sendIntent, chooserTitle)

        if (shareIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(shareIntent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.recyclerView.adapter = null
        _binding = null
    }
}