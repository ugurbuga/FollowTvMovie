package com.ugurbuga.followtvmovie

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.navigation.SystemBackHandler
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.designsystem.theme.getLeagueSpartanFontFamily
import com.ugurbuga.followtvmovie.core.designsystem.theme.getTypography
import com.ugurbuga.followtvmovie.core.domain.common.isDebug
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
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
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 1500.dp),
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (state.isBottomBarVisible) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ) {
                                    val activeTab = state.activeBottomTab
                                    state.tabOrder.forEach { tabId ->
                                        val (screen, icon, labelRes) = when (tabId) {
                                            AppTabId.DISCOVER -> Triple(AppScreen.Discover, Icons.Default.Explore, Res.string.discover)
                                            AppTabId.TV_SHOWS -> Triple(AppScreen.TvShows, Icons.Default.Tv, Res.string.tv_shows)
                                            AppTabId.MOVIES -> Triple(AppScreen.Movies, Icons.Default.Movie, Res.string.movies)
                                            AppTabId.PERSONS -> Triple(AppScreen.Persons, Icons.Default.Person, Res.string.persons)
                                            AppTabId.SOON -> Triple(AppScreen.Soon, Icons.Default.DateRange, Res.string.soon)
                                        }
                                        NavigationBarItem(
                                            selected = activeTab::class == screen::class,
                                            onClick = { appViewModel.selectTab(screen) },
                                            icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                                            label = { Text(stringResource(labelRes)) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = AccentPink,
                                                selectedTextColor = AccentPink,
                                                indicatorColor = AccentPink.copy(alpha = 0.15f),
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding()),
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
                                            androidx.compose.runtime.LaunchedEffect(state.discoverRefreshTrigger) {
                                                if (state.discoverRefreshTrigger > 0L) {
                                                    discoverViewModel.refresh()
                                                }
                                            }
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
                                                        { order: List<AppTabId> ->
                                                            appViewModel.updateTabOrder(
                                                                order
                                                            )
                                                        },
                                                        { tab: AppTabId ->
                                                            appViewModel.updateInitialTab(
                                                                tab
                                                            )
                                                        },
                                                    )
                                                },
                                            )
                                            SettingsRoute(
                                                viewModel = settingsViewModel,
                                                onBackClick = { appViewModel.closeSettings() },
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

                    if (isDebug()) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 1500.dp),
                        ) {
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
        }
    }
}
