package com.example.moviemate

import com.example.moviemate.data.local.FavoriteMovie
import com.example.moviemate.data.local.FavoritesDao
import com.example.moviemate.data.remote.TmdbApi
import com.example.moviemate.data.remote.createRetrofit
import com.example.moviemate.data.repo.DefaultMovieRepository
import com.example.moviemate.utils.Result
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import okhttp3.Cache
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File

class FakeDao : FavoritesDao {
    private val map = LinkedHashMap<Int, FavoriteMovie>()
    override fun observeAll() = kotlinx.coroutines.flow.flow { emit(map.values.toList()) }
    override suspend fun getById(id: Int) = map[id]
    override suspend fun insert(favorite: FavoriteMovie) { map[favorite.id] = favorite }
    override suspend fun deleteById(id: Int) { map.remove(id) }
}

class RepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var api: TmdbApi
    private lateinit var repo: DefaultMovieRepository

    @Before fun setUp() {
        server = MockWebServer()
        server.start()
        val retrofit = createRetrofit(apiKey = "test", cache = null).newBuilder()
            .baseUrl(server.url("/"))
            .build()
        api = retrofit.create(TmdbApi::class.java)
        repo = DefaultMovieRepository(api, FakeDao())
    }

    @After fun tearDown() { server.shutdown() }

    @Test fun search_success() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            {"page":1, "total_results":1, "total_pages":1, "results":[{"id":11,"title":"Fight Club","poster_path":"/a.jpg","release_date":"1999-10-15"}]}
        """.trimIndent()))
        val res = repo.searchMovies("fight")
        assertThat(res).isInstanceOf(Result.Success::class.java)
        val data = (res as Result.Success).data
        assertThat(data).hasSize(1)
        assertThat(data[0].title).isEqualTo("Fight Club")
        assertThat(data[0].releaseYear()).isEqualTo("1999")
    }

    @Test fun search_empty() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            {"page":1, "total_results":0, "total_pages":0, "results":[]}
        """.trimIndent()))
        val res = repo.searchMovies("unknown")
        assertThat((res as Result.Success).data).isEmpty()
    }

    @Test fun details_404_maps_error() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404))
        val res = repo.getMovieDetails(999999)
        assertThat(res).isInstanceOf(Result.Error::class.java)
    }

    @Test fun favorites_add_remove() = runBlocking {
        val dao = FakeDao()
        val repo2 = DefaultMovieRepository(api, dao)
        assertThat(repo2.isFavorite(1)).isFalse()
        repo2.addFavorite(FavoriteMovie(1, "Test", null, "2024"))
        assertThat(repo2.isFavorite(1)).isTrue()
        repo2.removeFavorite(1)
        assertThat(repo2.isFavorite(1)).isFalse()
    }
}
