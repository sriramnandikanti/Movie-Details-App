package com.example.moviemate.data.remote.model

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("page") val page: Int?,
    @SerializedName("total_results") val totalResults: Int?,
    @SerializedName("total_pages") val totalPages: Int?,
    @SerializedName("results") val results: List<MovieItem>?
)

data class MovieItem(
    @SerializedName("id") val id: Int?,
    @SerializedName("title") val title: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?
) {
    fun posterUrl(): String? = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }
    fun releaseYear(): String = releaseDate?.take(4) ?: "—"
}

data class MovieDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Float?,
    @SerializedName("release_date") val releaseDate: String?
) {
    fun posterUrl(): String? = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }
    fun backdropUrl(): String? = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" }
    fun year(): String = releaseDate?.take(4) ?: "—"

    data class CastMember(
        @SerializedName("id") val id: Int?,
        @SerializedName("name") val name: String?,
        @SerializedName("character") val character: String?,
        @SerializedName("profile_path") val profilePath: String?
    ) {
        fun profileUrl(): String? = profilePath?.let { "https://image.tmdb.org/t/p/w185$it" }
    }
}

data class CreditsResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("cast") val cast: List<MovieDetail.CastMember>?
)
