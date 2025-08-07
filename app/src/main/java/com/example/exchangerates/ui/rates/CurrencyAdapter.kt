package com.example.exchangerates.ui.rates

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.exchangerates.databinding.ItemCurrencyBinding
import com.example.exchangerates.network.Currency

class CurrencyAdapter(
    private val onItemClicked: (currency: Currency, view: View) -> Unit
) : ListAdapter<Currency, CurrencyAdapter.ViewHolder>(
    object : DiffUtil.ItemCallback<Currency>() {
        override fun areItemsTheSame(old: Currency, new: Currency) = old.code == new.code
        override fun areContentsTheSame(old: Currency, new: Currency) = old == new
    }
) {
    inner class ViewHolder(private val binding: ItemCurrencyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(currency: Currency) {

            binding.textViewCurrencyCode.text = currency.code
            binding.textViewCurrencyRate.text = "%.2f".format(currency.rate)


            itemView.setOnClickListener {
                onItemClicked(currency, itemView)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCurrencyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}