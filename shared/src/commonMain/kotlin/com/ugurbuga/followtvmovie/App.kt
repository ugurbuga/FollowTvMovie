package com.ugurbuga.followtvmovie

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.navigation.SystemBackHandler
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.designsystem.theme.getLeagueSpartanFontFamily
import com.ugurbuga.followtvmovie.core.designsystem.theme.getTypography
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.di.appModule
import com.ugurbuga.followtvmovie.feature.actors.ActorsRoute
import com.ugurbuga.followtvmovie.feature.actors.ActorsViewModel
import com.ugurbuga.followtvmovie.feature.discover.DiscoverRoute
import com.ugurbuga.followtvmovie.feature.discover.DiscoverViewModel
import com.ugurbuga.followtvmovie.feature.discover.SearchRoute
import com.ugurbuga.followtvmovie.feature.discover.SearchViewModel
import com.ugurbuga.followtvmovie.feature.image.ImageRoute
import com.ugurbuga.followtvmovie.feature.image.ImageViewModel
import com.ugurbuga.followtvmovie.feature.moviedetail.MovieDetailRoute
import com.ugurbuga.followtvmovie.feature.moviedetail.MovieDetailViewModel
import com.ugurbuga.followtvmovie.feature.movies.MoviesRoute
import com.ugurbuga.followtvmovie.feature.movies.MoviesViewModel
import com.ugurbuga.followtvmovie.feature.persondetail.PersonDetailRoute
import com.ugurbuga.followtvmovie.feature.persondetail.PersonDetailViewModel
import com.ugurbuga.followtvmovie.feature.settings.SettingsRoute
import com.ugurbuga.followtvmovie.feature.settings.SettingsViewModel
import com.ugurbuga.followtvmovie.feature.tvdetail.TvDetailRoute
import com.ugurbuga.followtvmovie.feature.tvdetail.TvDetailViewModel
import com.ugurbuga.followtvmovie.feature.tvshows.TvShowsRoute
import com.ugurbuga.followtvmovie.feature.tvshows.TvShowsViewModel
import com.ugurbuga.followtvmovie.feature.upcoming.SoonRoute
import com.ugurbuga.followtvmovie.feature.upcoming.SoonViewModel
import com.ugurbuga.followtvmovie.feature.video.VideoRoute
import com.ugurbuga.followtvmovie.feature.video.VideoViewModel
import com.ugurbuga.followtvmovie.navigation.AppScreen
import com.ugurbuga.inspecto.InspectoOverlay
import com.ugurbuga.previo.runtime.PrevioConfig
import com.ugurbuga.previo.runtime.PrevioOverlay
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.discover
import followtvmovie.core.designsystem.generated.resources.movies
import followtvmovie.core.designsystem.generated.resources.persons
import followtvmovie.core.designsystem.generated.resources.soon
import followtvmovie.core.designsystem.generated.resources.tv_shows
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.context.startKoin
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform

@Composable
fun App() {
    remember {
        if (KoinPlatform.getKoinOrNull() == null) {
            startKoin {
                modules(appModule)
            }
        }
    }

    val appViewModel: AppViewModel = koinViewModel()
    val state by appViewModel.uiState.collectAsStateWithLifecycle()
    val saveableStateHolder = rememberSaveableStateHolder()
    val typography = getTypography()

    SystemBackHandler(enabled = state.canGoBack) {
        appViewModel.navigateBack()
    }

    key(state.languageMode) {
        FollowTvMovieTheme(themeMode = state.themeMode) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (state.isBottomBarVisible) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ) {
                                val activeTab = state.activeBottomTab

                                // 1. Keşfet
                                NavigationBarItem(
                                    selected = activeTab is AppScreen.Discover,
                                    onClick = { appViewModel.selectTab(AppScreen.Discover) },
                                    icon = {
                                        Icon(
                                            Icons.Default.Explore,
                                            contentDescription = stringResource(Res.string.discover)
                                        )
                                    },
                                    label = { Text(stringResource(Res.string.discover)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentPink,
                                        selectedTextColor = AccentPink,
                                        indicatorColor = AccentPink.copy(alpha = 0.15f),
                                    ),
                                )

                                // 2. Diziler
                                NavigationBarItem(
                                    selected = activeTab is AppScreen.TvShows,
                                    onClick = { appViewModel.selectTab(AppScreen.TvShows) },
                                    icon = {
                                        Icon(
                                            Icons.Default.Tv,
                                            contentDescription = stringResource(Res.string.tv_shows)
                                        )
                                    },
                                    label = { Text(stringResource(Res.string.tv_shows)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentPink,
                                        selectedTextColor = AccentPink,
                                        indicatorColor = AccentPink.copy(alpha = 0.15f),
                                    ),
                                )

                                // 3. Filmler
                                NavigationBarItem(
                                    selected = activeTab is AppScreen.Movies,
                                    onClick = { appViewModel.selectTab(AppScreen.Movies) },
                                    icon = {
                                        Icon(
                                            Icons.Default.Movie,
                                            contentDescription = stringResource(Res.string.movies)
                                        )
                                    },
                                    label = { Text(stringResource(Res.string.movies)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentPink,
                                        selectedTextColor = AccentPink,
                                        indicatorColor = AccentPink.copy(alpha = 0.15f),
                                    ),
                                )

                                // 4. Oyuncular
                                NavigationBarItem(
                                    selected = activeTab is AppScreen.Persons,
                                    onClick = { appViewModel.selectTab(AppScreen.Persons) },
                                    icon = {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = stringResource(Res.string.persons)
                                        )
                                    },
                                    label = { Text(stringResource(Res.string.persons)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentPink,
                                        selectedTextColor = AccentPink,
                                        indicatorColor = AccentPink.copy(alpha = 0.15f),
                                    ),
                                )

                                // 5. Gelecek (Soon)
                                NavigationBarItem(
                                    selected = activeTab is AppScreen.Soon,
                                    onClick = { appViewModel.selectTab(AppScreen.Soon) },
                                    icon = {
                                        Icon(
                                            Icons.Default.DateRange,
                                            contentDescription = stringResource(Res.string.soon)
                                        )
                                    },
                                    label = { Text(stringResource(Res.string.soon)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentPink,
                                        selectedTextColor = AccentPink,
                                        indicatorColor = AccentPink.copy(alpha = 0.15f),
                                    ),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        AnimatedContent(
                            targetState = state.currentScreen,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "ScreenTransition",
                            modifier = Modifier.fillMaxSize(),
                        ) { screen ->
                            val screenKey = remember(screen) {
                                when (screen) {
                                    is AppScreen.Discover -> "Discover"
                                    is AppScreen.TvShows -> "TvShows"
                                    is AppScreen.Movies -> "Movies"
                                    is AppScreen.Persons -> "Persons"
                                    is AppScreen.Soon -> "Soon"
                                    is AppScreen.Settings -> "Settings"
                                    is AppScreen.Search -> "Search"
                                    is AppScreen.MovieDetail -> "MovieDetail_${screen.movieId}"
                                    is AppScreen.TvShowDetail -> "TvShowDetail_${screen.tvShowId}"
                                    is AppScreen.PersonDetail -> "PersonDetail_${screen.personId}"
                                    is AppScreen.VideoPlayer -> "VideoPlayer_${screen.videoKey}"
                                    is AppScreen.ImageViewer -> "ImageViewer_${screen.imageUrls.hashCode()}_${screen.initialIndex}"
                                }
                            }

                            saveableStateHolder.SaveableStateProvider(key = screenKey) {
                                when (screen) {
                                    is AppScreen.Discover -> {
                                        val discoverViewModel: DiscoverViewModel = koinViewModel()
                                        DiscoverRoute(
                                            viewModel = discoverViewModel,
                                            onMovieClick = { movie -> appViewModel.selectMovie(movie.id) },
                                            onTvShowClick = { tvShow ->
                                                appViewModel.selectTvShow(
                                                    tvShow.id
                                                )
                                            },
                                            onSettingsClick = { appViewModel.openSettings() },
                                            onSearchClick = { appViewModel.openSearch() },
                                        )
                                    }

                                    is AppScreen.Search -> {
                                        val searchViewModel: SearchViewModel = koinViewModel()
                                        SearchRoute(
                                            viewModel = searchViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                            onMovieClick = { movieId ->
                                                appViewModel.selectMovie(
                                                    movieId
                                                )
                                            },
                                            onTvShowClick = { tvId -> appViewModel.selectTvShow(tvId) },
                                            onPersonClick = { personId ->
                                                appViewModel.selectPerson(
                                                    personId
                                                )
                                            },
                                        )
                                    }

                                    is AppScreen.TvShows -> {
                                        val tvShowsViewModel: TvShowsViewModel = koinViewModel()
                                        TvShowsRoute(
                                            viewModel = tvShowsViewModel,
                                            onTvShowClick = { tvId -> appViewModel.selectTvShow(tvId) },
                                        )
                                    }

                                    is AppScreen.Movies -> {
                                        val moviesViewModel: MoviesViewModel = koinViewModel()
                                        MoviesRoute(
                                            viewModel = moviesViewModel,
                                            onMovieClick = { movieId ->
                                                appViewModel.selectMovie(
                                                    movieId
                                                )
                                            },
                                        )
                                    }

                                    is AppScreen.Persons -> {
                                        val actorsViewModel: ActorsViewModel = koinViewModel()
                                        ActorsRoute(
                                            viewModel = actorsViewModel,
                                            onActorClick = { personId ->
                                                appViewModel.selectPerson(
                                                    personId
                                                )
                                            },
                                        )
                                    }

                                    is AppScreen.Soon -> {
                                        val soonViewModel: SoonViewModel = koinViewModel()
                                        SoonRoute(
                                            viewModel = soonViewModel,
                                            onMovieClick = { movieId ->
                                                appViewModel.selectMovie(
                                                    movieId
                                                )
                                            },
                                            onTvShowClick = { tvId -> appViewModel.selectTvShow(tvId) },
                                        )
                                    }

                                    is AppScreen.Settings -> {
                                        val settingsViewModel: SettingsViewModel = koinViewModel(
                                            parameters = {
                                                parametersOf(
                                                    { mode: ThemeMode ->
                                                        appViewModel.updateThemeMode(
                                                            mode
                                                        )
                                                    },
                                                    { mode: LanguageMode ->
                                                        appViewModel.updateLanguageMode(
                                                            mode
                                                        )
                                                    },
                                                )
                                            },
                                        )
                                        SettingsRoute(
                                            viewModel = settingsViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                        )
                                    }

                                    is AppScreen.MovieDetail -> {
                                        val movieDetailViewModel: MovieDetailViewModel =
                                            koinViewModel(
                                                key = "movie_detail_${screen.movieId}",
                                                parameters = { parametersOf(screen.movieId) },
                                            )
                                        MovieDetailRoute(
                                            viewModel = movieDetailViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                            onMovieClick = { id -> appViewModel.selectMovie(id) },
                                            onCastClick = { personId ->
                                                appViewModel.selectPerson(
                                                    personId
                                                )
                                            },
                                            onVideoClick = { key -> appViewModel.selectVideo(key) },
                                            onImageClick = { urls, index ->
                                                appViewModel.selectImages(
                                                    urls,
                                                    index
                                                )
                                            },
                                        )
                                    }

                                    is AppScreen.TvShowDetail -> {
                                        val tvDetailViewModel: TvDetailViewModel = koinViewModel(
                                            key = "tv_detail_${screen.tvShowId}",
                                            parameters = { parametersOf(screen.tvShowId) },
                                        )
                                        TvDetailRoute(
                                            viewModel = tvDetailViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                            onTvShowClick = { id -> appViewModel.selectTvShow(id) },
                                            onCastClick = { personId ->
                                                appViewModel.selectPerson(
                                                    personId
                                                )
                                            },
                                            onVideoClick = { key -> appViewModel.selectVideo(key) },
                                            onImageClick = { urls, index ->
                                                appViewModel.selectImages(
                                                    urls,
                                                    index
                                                )
                                            },
                                        )
                                    }

                                    is AppScreen.PersonDetail -> {
                                        val personDetailViewModel: PersonDetailViewModel =
                                            koinViewModel(
                                                key = "person_detail_${screen.personId}",
                                                parameters = { parametersOf(screen.personId) },
                                            )
                                        PersonDetailRoute(
                                            viewModel = personDetailViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                            onMovieClick = { movieId ->
                                                appViewModel.selectMovie(
                                                    movieId
                                                )
                                            },
                                            onTvShowClick = { tvId -> appViewModel.selectTvShow(tvId) },
                                        )
                                    }

                                    is AppScreen.VideoPlayer -> {
                                        val videoViewModel: VideoViewModel = koinViewModel(
                                            key = "video_${screen.videoKey}",
                                            parameters = { parametersOf(screen.videoKey) },
                                        )
                                        VideoRoute(
                                            viewModel = videoViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                        )
                                    }

                                    is AppScreen.ImageViewer -> {
                                        val imageViewModel: ImageViewModel = koinViewModel(
                                            key = "image_${screen.imageUrls.hashCode()}_${screen.initialIndex}",
                                            parameters = {
                                                parametersOf(
                                                    screen.imageUrls,
                                                    screen.initialIndex
                                                )
                                            },
                                        )
                                        ImageRoute(
                                            viewModel = imageViewModel,
                                            onBackClick = { appViewModel.navigateBack() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                val previoConfig = remember(state.themeMode) {
                    PrevioConfig(
                        title = "FollowTvMovie Previo",
                        enabled = true,
                        isDarkTheme = state.themeMode == ThemeMode.DARK,
                        typography = typography,
                    )
                }
                PrevioOverlay(config = previoConfig) {}
                InspectoOverlay(fontFamily = getLeagueSpartanFontFamily()) {}
            }
        }
    }
}

@Preview("[Test] [1] [Test] [Ugur]")
@Composable
fun UgurTest() {
    Text("UgurTest")
}
