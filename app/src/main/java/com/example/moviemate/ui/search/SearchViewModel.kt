package com.example.moviemate.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviemate.data.local.FavoriteMovie
import com.example.moviemate.data.remote.model.MovieItem
import com.example.moviemate.data.repo.MovieRepository
import com.example.moviemate.data.repo.ServiceLocator
import com.example.moviemate.utils.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val results: List<MovieItem> = emptyList()
)

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private val repository: MovieRepository = ServiceLocator.provideRepository(app)

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _state.value = _state.value.copy(query = newQuery)
        if (newQuery.length < 2) {
            _state.value = _state.value.copy(error = "Enter at least 2 characters", results = emptyList())
            return
        }
        debounceSearch()
    }

    private fun debounceSearch() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            performSearch()
        }
    }

    fun performSearch() {
        val q = _state.value.query.trim()
        if (q.length < 2) {
            _state.value = _state.value.copy(error = "Enter at least 2 characters", results = emptyList())
            return
        }
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val res = repository.searchMovies(q)) {
                is Result.Success -> _state.value = _state.value.copy(isLoading = false, results = res.data, error = if (res.data.isEmpty()) "No movies found" else null)
                is Result.NetworkError -> _state.value = _state.value.copy(isLoading = false, error = "Network error. Please check your connection.")
                is Result.Error -> _state.value = _state.value.copy(isLoading = false, error = res.message)
                Result.Empty -> _state.value = _state.value.copy(isLoading = false, results = emptyList())
            }
        }
    }

    fun toggleFavorite(item: MovieItem) {
        val id = item.id ?: return
        viewModelScope.launch {
            val isFav = repository.isFavorite(id)
            if (isFav) repository.removeFavorite(id) else repository.addFavorite(
                FavoriteMovie(
                    id = id,
                    title = item.title ?: "Untitled",
                    posterUrl = item.posterUrl(),
                    year = item.releaseYear()
                )
            )
        }
    }

    fun favoritesFlow() = repository.observeFavorites()
}
