package com.example.moviemate.data.remote

import com.example.moviemate.data.remote.model.CreditsResponse
import com.example.moviemate.data.remote.model.MovieDetail
import com.example.moviemate.data.remote.model.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false
    ): SearchResponse

    @GET("movie/{id}")
    suspend fun getMovieDetails(@Path("id") id: Int): MovieDetail

    @GET("movie/{id}/credits")
    suspend fun getCredits(@Path("id") id: Int): CreditsResponse
}
