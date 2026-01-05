package com.example.bookexplorer.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookexplorer.data.model.BookDetail
import com.example.bookexplorer.data.model.BookItem
import com.example.bookexplorer.data.preferences.FavoritesManager
import com.example.bookexplorer.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BookDetailUiState {
    object Loading : BookDetailUiState()
    data class Success(
        val book: BookItem,
        val bookDetail: BookDetail,
        val isFavorite: Boolean
    ) : BookDetailUiState()
    data class Error(val message: String) : BookDetailUiState()
}

class BookDetailViewModel(
    private val repository: BookRepository,
    private val favoritesManager: FavoritesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookDetailUiState>(BookDetailUiState.Loading)
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    fun loadBookDetail(book: BookItem) {
        viewModelScope.launch {
            _uiState.value = BookDetailUiState.Loading
            repository.getBookDetail(book.workId).fold(
                onSuccess = { detail ->
                    _uiState.value = BookDetailUiState.Success(
                        book = book,
                        bookDetail = detail,
                        isFavorite = favoritesManager.isFavorite(book.workId)
                    )
                },
                onFailure = { exception ->
                    _uiState.value = BookDetailUiState.Error(
                        exception.message ?: "Failed to load book details"
                    )
                }
            )
        }
    }

    fun toggleFavorite() {
        val currentState = _uiState.value
        if (currentState is BookDetailUiState.Success) {
            val workId = currentState.book.workId
            if (currentState.isFavorite) {
                favoritesManager.removeFavorite(workId)
            } else {
                favoritesManager.addFavorite(workId)
            }
            _uiState.value = currentState.copy(
                isFavorite = !currentState.isFavorite
            )
        }
    }
}

