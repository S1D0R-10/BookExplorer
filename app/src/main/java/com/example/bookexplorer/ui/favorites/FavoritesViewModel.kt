package com.example.bookexplorer.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookexplorer.data.model.BookItem
import com.example.bookexplorer.data.preferences.FavoritesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class FavoritesUiState {
    object Loading : FavoritesUiState()
    data class Success(val favoriteBooks: List<BookItem>) : FavoritesUiState()
    object Empty : FavoritesUiState()
}

class FavoritesViewModel(
    private val favoritesManager: FavoritesManager,
    private val allBooks: List<BookItem>
) : ViewModel() {

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            val favoriteIds = favoritesManager.getFavorites()

            if (favoriteIds.isEmpty()) {
                _uiState.value = FavoritesUiState.Empty
            } else {
                val favoriteBooks = allBooks.filter { book ->
                    favoriteIds.contains(book.workId)
                }
                _uiState.value = if (favoriteBooks.isEmpty()) {
                    FavoritesUiState.Empty
                } else {
                    FavoritesUiState.Success(favoriteBooks)
                }
            }
        }
    }
}

