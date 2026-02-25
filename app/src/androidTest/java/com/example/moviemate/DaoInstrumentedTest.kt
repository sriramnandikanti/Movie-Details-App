package com.example.moviemate

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.moviemate.data.local.AppDatabase
import com.example.moviemate.data.local.FavoriteMovie
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaoInstrumentedTest {
    private lateinit var db: AppDatabase

    @Before fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After fun tearDown() { db.close() }

    @Test fun insert_and_get_by_id() = runBlocking {
        val fav = FavoriteMovie(7, "Se7en", null, "1995")
        db.favoritesDao().insert(fav)
        val got = db.favoritesDao().getById(7)
        assertEquals("Se7en", got?.title)
    }
}
