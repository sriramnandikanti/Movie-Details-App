package com.example.moviemate.ui.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(locator: Any, movieId: Int, onBack: () -> Unit, vm: DetailsViewModel = viewModel()) {
    LaunchedEffect(movieId) { vm.load(movieId) }
    val state by vm.state.collectAsState()

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(state.detail?.title ?: "Details") },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            },
            actions = {
                IconButton(onClick = { vm.toggleFavorite() }) {
                    if (state.isFavorite) Icon(Icons.Filled.Favorite, contentDescription = "Unmark favorite")
                    else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Mark favorite")
                }
            }
        )
    }) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding)) { CircularProgressIndicator() }
            state.error != null -> Column(Modifier.fillMaxSize().padding(16.dp).padding(padding)) { Text(state.error ?: "Error") }
            else -> Column(Modifier.fillMaxSize().padding(16.dp).padding(padding)) {
                state.detail?.let { d ->
                    AsyncImage(
                        model = d.backdropUrl() ?: d.posterUrl(),
                        contentDescription = d.title,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(text = "${d.title} (${d.year() })", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(text = "Rating: ${String.format(Locale.US, "%.1f", d.voteAverage ?: 0f)}")
                    Spacer(Modifier.height(8.dp))
                    Text(text = d.overview ?: "No description available.")
                    Spacer(Modifier.height(16.dp))
                    Text(text = "Cast", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    LazyRow {
                        items(state.cast.size) { idx ->
                            val c = state.cast[idx]
                            Column(Modifier.width(120.dp).padding(end = 12.dp)) {
                                AsyncImage(model = c.profileUrl(), contentDescription = c.name, modifier = Modifier.height(160.dp), contentScale = ContentScale.Crop)
                                Text(text = c.name ?: "—", maxLines = 1)
                                Text(text = c.character ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
