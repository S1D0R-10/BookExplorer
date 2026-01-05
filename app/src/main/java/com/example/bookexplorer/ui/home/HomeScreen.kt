package com.example.bookexplorer.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookexplorer.data.model.BookItem
import com.example.bookexplorer.data.preferences.ThemeMode
import com.example.bookexplorer.data.preferences.ThemePreferences
import com.example.bookexplorer.ui.components.BookListItem
import com.example.bookexplorer.ui.components.ErrorScreen
import com.example.bookexplorer.ui.components.LoadingScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    themePreferences: ThemePreferences,
    onBookClick: (BookItem) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val themeMode by themePreferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Explorer") },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val newMode = when (themeMode) {
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.SYSTEM
                                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                            }
                            themePreferences.setThemeMode(newMode)
                        }
                    }) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(
                                        text = when (themeMode) {
                                            ThemeMode.LIGHT -> "L"
                                            ThemeMode.DARK -> "D"
                                            ThemeMode.SYSTEM -> "S"
                                        },
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = when (themeMode) {
                                    ThemeMode.LIGHT -> "Light Mode (Click for Dark)"
                                    ThemeMode.DARK -> "Dark Mode (Click for System)"
                                    ThemeMode.SYSTEM -> "System Mode (Click for Light)"
                                }
                            )
                        }
                    }

                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorites"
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
                is HomeUiState.Loading -> {
                    LoadingScreen()
                }
                is HomeUiState.Success -> {
                    BooksList(
                        books = state.books,
                        onBookClick = onBookClick
                    )
                }
                is HomeUiState.Error -> {
                    ErrorScreen(
                        message = state.message,
                        onRetry = { viewModel.loadBooks() }
                    )
                }
            }
        }
    }
}

@Composable
private fun BooksList(
    books: List<BookItem>,
    onBookClick: (BookItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (books.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = "No books found",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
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
}

