package com.example.moviemate.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviemate.ui.components.MovieRow
import com.example.moviemate.ui.components.LoadingState
import com.example.moviemate.ui.components.ErrorState
import com.example.moviemate.data.repo.ServiceLocator

@Composable
fun SearchScreen(locator: ServiceLocator, onMovieSelected: (Int) -> Unit, vm: SearchViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val favorites by vm.favoritesFlow().collectAsState(initial = emptyList())
    val favIds = remember(favorites) { favorites.map { it.id }.toSet() }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            label = { Text("Search movies…") }
        )

        when {
            state.isLoading -> LoadingState(Modifier.weight(1f))
            state.error != null && state.results.isEmpty() -> ErrorState(state.error ?: "Error") { vm.performSearch() }
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.results) { item ->
                    MovieRow(item = item, onClick = { item.id?.let { onMovieSelected(it) } }) {
                        val isFav = item.id?.let { favIds.contains(it) } == true
                        IconButton(onClick = { vm.toggleFavorite(item) }) {
                            if (isFav) Icon(Icons.Filled.Favorite, contentDescription = "Unmark favorite")
                            else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Mark favorite")
                        }
                    }
                }
            }
        }
    }
}
