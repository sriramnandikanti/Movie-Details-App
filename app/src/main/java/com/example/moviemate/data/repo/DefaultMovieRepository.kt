package com.example.moviemate.data.repo

import com.example.moviemate.data.local.FavoritesDao
import com.example.moviemate.data.local.FavoriteMovie
import com.example.moviemate.data.remote.TmdbApi
import com.example.moviemate.data.remote.model.MovieDetail
import com.example.moviemate.data.remote.model.MovieItem
import com.example.moviemate.utils.Result
import com.example.moviemate.utils.safeApiCall

class DefaultMovieRepository(
    private val api: TmdbApi,
    private val dao: FavoritesDao
) : MovieRepository {

    override suspend fun searchMovies(query: String, page: Int): Result<List<MovieItem>> = safeApiCall {
        val res = api.searchMovies(query = query, page = page)
        val list = res.results?.filter { it.id != null && !it.title.isNullOrBlank() }?.map { it.copy() } ?: emptyList()
        Result.Success(list)
    }

    override suspend fun getMovieDetails(id: Int): Result<MovieDetail> = safeApiCall {
        val detail = api.getMovieDetails(id)
        Result.Success(detail)
    }

    override suspend fun getCast(id: Int): Result<List<MovieDetail.CastMember>> = safeApiCall {
        val credits = api.getCredits(id)
        Result.Success(credits.cast ?: emptyList())
    }

    override fun observeFavorites() = dao.observeAll()

    override suspend fun isFavorite(id: Int) = dao.getById(id) != null

    override suspend fun addFavorite(movie: FavoriteMovie) {
        dao.insert(movie)
    }

    override suspend fun removeFavorite(id: Int) {
        dao.deleteById(id)
    }
}
