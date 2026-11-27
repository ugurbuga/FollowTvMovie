package com.ugurbuga.followtvmovie.feature.discover

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow

@Preview(showBackground = true, name = "Discover")
@Composable
fun DiscoverAndroidPreview() {
    DiscoverScreen(
        state = DiscoverUiState(
            isLoading = false,
            movies = listOf(
                Movie(1, "The Dark Knight", "2008-07-18", "/qJ2tW6WMUDux911r6m7haRef0WH.jpg"),
                Movie(2, "Inception", "2010-07-15", null),
            ),
            tvShows = listOf(
                TvShow(3, "Breaking Bad", "", "2008-01-20", null, 8.9),
                TvShow(4, "Planet Earth", "", "2006-02-26", null, 8.6),
            ),
        ),
    )
}

@Preview(showBackground = true, name = "Discover Loading")
@Composable
fun DiscoverLoadingAndroidPreview() {
    DiscoverScreen(state = DiscoverUiState(isLoading = true))
}

@Preview(showBackground = true, name = "Discover Error")
@Composable
fun DiscoverErrorAndroidPreview() {
    DiscoverScreen(state = DiscoverUiState(isLoading = false, errorMessage = "Couldn't load titles."))
}
