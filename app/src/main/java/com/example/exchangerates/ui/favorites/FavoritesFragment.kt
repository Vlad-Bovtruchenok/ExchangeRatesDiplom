package com.example.exchangerates.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exchangerates.R
import com.example.exchangerates.databinding.FragmentFavoritesBinding
import com.example.exchangerates.network.Currency
import com.example.exchangerates.ui.rates.CurrencyAdapter
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val favoritesViewModel: FavoritesViewModel by viewModel()
    private lateinit var currencyAdapter: CurrencyAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

    }


    private fun setupRecyclerView() {
        currencyAdapter = CurrencyAdapter { currency, _ ->
            showFavoriteActionsDialog(currency)
        }
        binding.recyclerViewFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = currencyAdapter
        }
    }

    private fun showFavoriteActionsDialog(currency: Currency) {
        val items = arrayOf(getString(R.string.share), getString(R.string.delete_favorites))
        AlertDialog.Builder(requireContext())
            .setTitle(currency.name)
            .setItems(items) { dialog, which ->
                when (which) {
                    0 -> shareFavoriteCurrency(currency)
                    1 -> favoritesViewModel.toggleFavoriteStatus(currency.code)
                }
            }
            .show()
    }

    private fun shareFavoriteCurrency(currency: Currency) {
        val shareText = getString(R.string.rates_from_favorites) + ": ${currency.name} (${currency.code}): ${"%.4f".format(currency.rate)}"
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Поделиться курсом ${currency.code} через")
        startActivity(shareIntent)
    }

    private fun observeViewModel() {
        favoritesViewModel.favoriteCurrencies.observe(viewLifecycleOwner) { favorites ->
            currencyAdapter.submitList(favorites)
        }

        favoritesViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressbarFavorites.visibility = if (isLoading && currencyAdapter.itemCount == 0) View.VISIBLE else View.GONE
        }

        favoritesViewModel.isEmpty.observe(viewLifecycleOwner) { isEmpty ->
            binding.textviewNoFavorites.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.recyclerViewFavorites.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.recyclerViewFavorites.adapter = null
        _binding = null
    }
}