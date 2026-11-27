package com.ugurbuga.followtvmovie.feature.discover

import com.ugurbuga.followtvmovie.core.domain.search.SearchResultItem

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<SearchResultItem> = emptyList(),
    val errorMessage: String? = null,
)
