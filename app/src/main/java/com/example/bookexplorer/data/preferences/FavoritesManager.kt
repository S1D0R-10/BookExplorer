package com.example.bookexplorer.data.preferences

import android.content.Context
import android.content.SharedPreferences

class FavoritesManager(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun addFavorite(id: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.add(id)
        saveFavorites(favorites)
    }

    fun removeFavorite(id: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.remove(id)
        saveFavorites(favorites)
    }

    fun isFavorite(id: String): Boolean {
        return getFavorites().contains(id)
    }

    fun getFavorites(): Set<String> {
        val favoritesString = sharedPreferences.getString(KEY_FAVORITES, "") ?: ""
        return if (favoritesString.isEmpty()) {
            emptySet()
        } else {
            favoritesString.split(SEPARATOR).toSet()
        }
    }

    private fun saveFavorites(favorites: Set<String>) {
        val favoritesString = favorites.joinToString(SEPARATOR)
        sharedPreferences.edit()
            .putString(KEY_FAVORITES, favoritesString)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "book_explorer_prefs"
        private const val KEY_FAVORITES = "favorites"
        private const val SEPARATOR = ","
    }
}

