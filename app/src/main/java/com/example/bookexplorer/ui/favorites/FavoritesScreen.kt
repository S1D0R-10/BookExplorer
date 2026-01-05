package com.example.bookexplorer.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookexplorer.data.model.BookItem
import com.example.bookexplorer.ui.components.BookListItem
import com.example.bookexplorer.ui.components.EmptyStateScreen
import com.example.bookexplorer.ui.components.LoadingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onBookClick: (BookItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorite Books") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (val state = uiState) {
                is FavoritesUiState.Loading -> {
                    LoadingScreen()
                }
                is FavoritesUiState.Success -> {
                    FavoriteBooksList(
                        books = state.favoriteBooks,
                        onBookClick = onBookClick
                    )
                }
                is FavoritesUiState.Empty -> {
                    EmptyStateScreen(
                        message = "No favorite books yet.\nStart adding books to your favorites!"
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteBooksList(
    books: List<BookItem>,
    onBookClick: (BookItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(books, key = { it.key }) { book ->
            BookListItem(
                book = book,
                onClick = { onBookClick(book) }
            )
        }
    }
}

