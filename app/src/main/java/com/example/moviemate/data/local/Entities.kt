package com.example.moviemate.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteMovie(
    @PrimaryKey val id: Int,
    val title: String,
    val posterUrl: String?,
    val year: String
)
