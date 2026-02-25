package com.example.moviemate.data.repo

import com.example.moviemate.data.local.FavoriteMovie
import com.example.moviemate.data.remote.model.MovieDetail
import com.example.moviemate.data.remote.model.MovieItem
import com.example.moviemate.utils.Result
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<MovieItem>>
    suspend fun getMovieDetails(id: Int): Result<MovieDetail>
    suspend fun getCast(id: Int): Result<List<MovieDetail.CastMember>>

    fun observeFavorites(): Flow<List<FavoriteMovie>>
    suspend fun isFavorite(id: Int): Boolean
    suspend fun addFavorite(movie: FavoriteMovie)
    suspend fun removeFavorite(id: Int)
}
