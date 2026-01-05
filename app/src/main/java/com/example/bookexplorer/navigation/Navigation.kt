package com.example.bookexplorer.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bookexplorer.data.api.RetrofitInstance
import com.example.bookexplorer.data.model.BookItem
import com.example.bookexplorer.data.preferences.FavoritesManager
import com.example.bookexplorer.data.preferences.ThemePreferences
import com.example.bookexplorer.data.repository.BookRepository
import com.example.bookexplorer.ui.detail.BookDetailScreen
import com.example.bookexplorer.ui.detail.BookDetailViewModel
import com.example.bookexplorer.ui.favorites.FavoritesScreen
import com.example.bookexplorer.ui.favorites.FavoritesViewModel
import com.example.bookexplorer.ui.home.HomeScreen
import com.example.bookexplorer.ui.home.HomeViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object BookDetail : Screen("book_detail")
    object Favorites : Screen("favorites")
}

@Composable
fun BookExplorerNavigation(
    themePreferences: ThemePreferences,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    val repository = remember { BookRepository(RetrofitInstance.api) }
    val favoritesManager = remember { FavoritesManager(context) }

    val homeViewModel = remember { HomeViewModel(repository) }

    var selectedBook: BookItem? = null
    var allBooks: List<BookItem> = emptyList()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                themePreferences = themePreferences,
                onBookClick = { book ->
                    selectedBook = book
                    navController.navigate(Screen.BookDetail.route)
                },
                onFavoritesClick = {
                    val currentState = homeViewModel.uiState.value
                    if (currentState is com.example.bookexplorer.ui.home.HomeUiState.Success) {
                        allBooks = currentState.books
                    }
                    navController.navigate(Screen.Favorites.route)
                }
            )
        }

        composable(Screen.BookDetail.route) {
            val book = selectedBook
            if (book != null) {
                val bookDetailViewModel = remember {
                    BookDetailViewModel(repository, favoritesManager)
                }
                BookDetailScreen(
                    book = book,
                    viewModel = bookDetailViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.Favorites.route) {
            val favoritesViewModel = remember(allBooks) {
                FavoritesViewModel(favoritesManager, allBooks)
            }
            FavoritesScreen(
                viewModel = favoritesViewModel,
                onBookClick = { book ->
                    selectedBook = book
                    navController.navigate(Screen.BookDetail.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

