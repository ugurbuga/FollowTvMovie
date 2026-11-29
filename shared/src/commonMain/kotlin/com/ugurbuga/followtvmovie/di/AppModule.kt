package com.ugurbuga.followtvmovie.di

import com.ugurbuga.followtvmovie.AppViewModel
import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.data.api.createTmdbHttpClient
import com.ugurbuga.followtvmovie.core.data.movie.DefaultMovieRepository
import com.ugurbuga.followtvmovie.core.data.repository.DefaultPersonRepository
import com.ugurbuga.followtvmovie.core.data.repository.DefaultSavedMediaRepository
import com.ugurbuga.followtvmovie.core.data.repository.DefaultSettingsRepository
import com.ugurbuga.followtvmovie.core.data.tv.DefaultTvShowRepository
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.core.domain.settings.SettingsRepository
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaItems
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaStatus
import com.ugurbuga.followtvmovie.core.domain.favorite.RemoveSavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SaveMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaRepository
import com.ugurbuga.followtvmovie.core.domain.movie.GetMovieDetail
import com.ugurbuga.followtvmovie.core.domain.movie.GetPopularMovies
import com.ugurbuga.followtvmovie.core.domain.movie.GetUpcomingMovies
import com.ugurbuga.followtvmovie.core.domain.movie.MovieRepository
import com.ugurbuga.followtvmovie.core.domain.person.GetPersonDetail
import com.ugurbuga.followtvmovie.core.domain.person.PersonRepository
import com.ugurbuga.followtvmovie.core.domain.tv.GetPopularTvShows
import com.ugurbuga.followtvmovie.core.domain.tv.GetTvShowDetail
import com.ugurbuga.followtvmovie.core.domain.tv.TvShowRepository
import com.ugurbuga.followtvmovie.feature.actors.ActorsViewModel
import com.ugurbuga.followtvmovie.feature.discover.DiscoverViewModel
import com.ugurbuga.followtvmovie.feature.image.ImageViewModel
import com.ugurbuga.followtvmovie.feature.moviedetail.MovieDetailViewModel
import com.ugurbuga.followtvmovie.feature.movies.MoviesViewModel
import com.ugurbuga.followtvmovie.feature.persondetail.PersonDetailViewModel
import com.ugurbuga.followtvmovie.feature.settings.SettingsViewModel
import com.ugurbuga.followtvmovie.feature.tvdetail.TvDetailViewModel
import com.ugurbuga.followtvmovie.feature.tvshows.TvShowsViewModel
import com.ugurbuga.followtvmovie.core.data.sync.TvShowSyncManager
import com.ugurbuga.followtvmovie.feature.upcoming.SoonViewModel
import com.ugurbuga.followtvmovie.feature.video.VideoViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

import com.ugurbuga.followtvmovie.core.data.local.getDeviceLanguage
import com.ugurbuga.followtvmovie.core.data.repository.DefaultSearchRepository
import com.ugurbuga.followtvmovie.core.domain.search.SearchMulti
import com.ugurbuga.followtvmovie.core.domain.search.SearchRepository
import com.ugurbuga.followtvmovie.feature.discover.SearchViewModel

val appModule = module {
    // Network & Data
    single { createTmdbHttpClient() }
    single<SettingsRepository> { DefaultSettingsRepository() }
    single {
        val settingsRepository: SettingsRepository = get()
        TmdbApi(
            client = get(),
            languageProvider = {
                when (settingsRepository.getLanguageMode()) {
                    LanguageMode.ENGLISH -> "en-US"
                    LanguageMode.TURKISH -> "tr-TR"
                    LanguageMode.SPANISH -> "es-ES"
                    LanguageMode.GERMAN -> "de-DE"
                    LanguageMode.FRENCH -> "fr-FR"
                    LanguageMode.JAPANESE -> "ja-JP"
                    LanguageMode.SYSTEM -> when (getDeviceLanguage().take(2).lowercase()) {
                        "tr" -> "tr-TR"
                        "es" -> "es-ES"
                        "de" -> "de-DE"
                        "fr" -> "fr-FR"
                        "ja" -> "ja-JP"
                        else -> "en-US"
                    }
                }
            },
        )
    }
    single<MovieRepository> { DefaultMovieRepository(tmdbApi = get()) }
    single<TvShowRepository> { DefaultTvShowRepository(api = get()) }
    single<PersonRepository> { DefaultPersonRepository(api = get()) }
    single<SearchRepository> { DefaultSearchRepository(tmdbApi = get()) }
    single<SavedMediaRepository> { DefaultSavedMediaRepository() }
    single { TvShowSyncManager(savedMediaRepository = get(), tmdbApi = get()) }

    // Use Cases
    factory { GetPopularMovies(repository = get()) }
    factory { GetUpcomingMovies(repository = get()) }
    factory { GetMovieDetail(repository = get()) }
    factory { GetPopularTvShows(tvShowRepository = get()) }
    factory { GetTvShowDetail(repository = get()) }
    factory { GetPersonDetail(personRepository = get()) }
    factory { SearchMulti(searchRepository = get()) }
    factory { GetSavedMediaItems(repository = get()) }
    factory { SaveMediaItem(repository = get()) }
    factory { RemoveSavedMediaItem(repository = get()) }
    factory { GetSavedMediaStatus(repository = get()) }

    // ViewModels
    viewModel { AppViewModel(settingsRepository = get()) }
    viewModel { parameters ->
        val onThemeChanged: (ThemeMode) -> Unit = parameters.get()
        val onLanguageChanged: (LanguageMode) -> Unit = parameters.get()
        val onTabOrderChanged: (List<AppTabId>) -> Unit = parameters.get()
        val onInitialTabChanged: (AppTabId) -> Unit = parameters.get()
        SettingsViewModel(
            settingsRepository = get(),
            onThemeChanged = onThemeChanged,
            onLanguageChanged = onLanguageChanged,
            onTabOrderChanged = onTabOrderChanged,
            onInitialTabChanged = onInitialTabChanged,
        )
    }
    viewModel {
        DiscoverViewModel(
            getPopularMovies = get(),
            getUpcomingMovies = get(),
            getPopularTvShows = get(),
            closeNetwork = {},
        )
    }
    viewModel { TvShowsViewModel(getSavedMediaItems = get()) }
    viewModel { MoviesViewModel(getSavedMediaItems = get()) }
    viewModel { ActorsViewModel(getSavedMediaItems = get()) }
    viewModel { SoonViewModel(getSavedMediaItems = get(), tvShowSyncManager = get()) }
    viewModel { SearchViewModel(searchMulti = get()) }

    viewModel { parameters ->
        MovieDetailViewModel(
            movieId = parameters.get<Int>(),
            getMovieDetail = get(),
            getSavedMediaStatus = get(),
            saveMediaItem = get(),
            removeSavedMediaItem = get(),
        )
    }
    viewModel { parameters ->
        TvDetailViewModel(
            tvId = parameters.get<Int>(),
            getTvShowDetail = get(),
            getSavedMediaStatus = get(),
            saveMediaItem = get(),
            removeSavedMediaItem = get(),
        )
    }
    viewModel { parameters ->
        PersonDetailViewModel(
            personId = parameters.get<Int>(),
            getPersonDetail = get(),
            getSavedMediaStatus = get(),
            saveMediaItem = get(),
            removeSavedMediaItem = get(),
        )
    }
    viewModel { parameters ->
        VideoViewModel(videoKey = parameters.get<String>())
    }
    viewModel { parameters ->
        val imageUrls: List<String> = parameters.get()
        val initialIndex: Int = parameters.get()
        ImageViewModel(imageUrls = imageUrls, initialIndex = initialIndex)
    }
}
