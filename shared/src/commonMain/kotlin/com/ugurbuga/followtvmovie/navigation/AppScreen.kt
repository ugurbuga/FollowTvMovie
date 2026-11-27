package com.ugurbuga.followtvmovie.navigation

sealed interface AppScreen {
    data object Discover : AppScreen
    data object TvShows : AppScreen
    data object Movies : AppScreen
    data object Persons : AppScreen
    data object Soon : AppScreen
    data object Settings : AppScreen
    data object Search : AppScreen
    data class MovieDetail(val movieId: Int) : AppScreen
    data class TvShowDetail(val tvShowId: Int) : AppScreen
    data class PersonDetail(val personId: Int) : AppScreen
    data class VideoPlayer(val videoKey: String) : AppScreen
    data class ImageViewer(val imageUrls: List<String>, val initialIndex: Int) : AppScreen
}
