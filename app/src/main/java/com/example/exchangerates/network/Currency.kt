package com.example.exchangerates.network

data class Currency(
    val code: String,
    val name: String,
    val rate: Double,
    var isFavorite: Boolean = false
) {
    override fun toString(): String {
        return "$code - $name"
    }
}