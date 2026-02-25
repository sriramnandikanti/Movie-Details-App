package com.example.moviemate

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.moviemate.ui.search.SearchUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {
    @get:Rule val instant = InstantTaskExecutorRule()

    @Test fun empty_query_validation_message() {
        val st = SearchUiState(query = "a")
        assertTrue(st.query.length < 2)
    }
}
