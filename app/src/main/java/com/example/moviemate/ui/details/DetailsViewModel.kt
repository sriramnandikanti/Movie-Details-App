package com.example.moviemate.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviemate.data.local.FavoriteMovie
import com.example.moviemate.data.remote.model.MovieDetail
import com.example.moviemate.data.repo.MovieRepository
import com.example.moviemate.data.repo.ServiceLocator
import com.example.moviemate.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val detail: MovieDetail? = null,
    val cast: List<MovieDetail.CastMember> = emptyList(),
    val isFavorite: Boolean = false
)

class DetailsViewModel(app: Application) : AndroidViewModel(app) {
    private val repository: MovieRepository = ServiceLocator.provideRepository(app)
    private val _state = MutableStateFlow(DetailsUiState())
    val state: StateFlow<DetailsUiState> = _state.asStateFlow()

    fun load(id: Int) {
        _state.value = DetailsUiState(isLoading = true)
        viewModelScope.launch {
            val detailRes = repository.getMovieDetails(id)
            val castRes = repository.getCast(id)
            val isFav = repository.isFavorite(id)
            val st = when (detailRes) {
                is Result.Success -> DetailsUiState(
                    isLoading = false,
                    detail = detailRes.data,
                    cast = if (castRes is Result.Success) castRes.data else emptyList(),
                    isFavorite = isFav
                )
                is Result.NetworkError -> DetailsUiState(isLoading = false, error = "Network error. Please check your connection.")
                is Result.Error -> DetailsUiState(isLoading = false, error = detailRes.message)
                Result.Empty -> DetailsUiState(isLoading = false)
            }
            _state.value = st
        }
    }

    fun toggleFavorite() {
        val d = _state.value.detail ?: return
        viewModelScope.launch {
            if (repository.isFavorite(d.id)) {
                repository.removeFavorite(d.id)
                _state.value = _state.value.copy(isFavorite = false)
            } else {
                repository.addFavorite(
                    FavoriteMovie(
                        id = d.id, title = d.title ?: "Untitled", posterUrl = d.posterUrl(), year = d.year()
                    )
                )
                _state.value = _state.value.copy(isFavorite = true)
            }
        }
    }
}
