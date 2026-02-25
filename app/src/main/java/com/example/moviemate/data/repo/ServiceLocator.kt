package com.example.moviemate.data.repo

import android.app.Application
import androidx.room.Room
import com.example.moviemate.BuildConfig
import com.example.moviemate.data.local.AppDatabase
import com.example.moviemate.data.remote.TmdbApi
import com.example.moviemate.data.remote.createRetrofit
import okhttp3.Cache

object ServiceLocator {
    private var repository: MovieRepository? = null

    fun provideRepository(app: Application): MovieRepository {
        repository?.let { return it }

        val cache = Cache(app.cacheDir, 10L * 1024 * 1024) // 10 MB
        val api = createRetrofit(apiKey = BuildConfig.TMDB_API_KEY, cache = cache).create(TmdbApi::class.java)
        val db = Room.databaseBuilder(app, AppDatabase::class.java, "movies.db").build()
        val repo = DefaultMovieRepository(api, db.favoritesDao())
        repository = repo
        return repo
    }
}
