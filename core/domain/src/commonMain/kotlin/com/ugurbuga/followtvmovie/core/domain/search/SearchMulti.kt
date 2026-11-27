package com.ugurbuga.followtvmovie.core.domain.search

class SearchMulti(
    private val searchRepository: SearchRepository,
) {
    suspend operator fun invoke(query: String, page: Int = 1): List<SearchResultItem> =
        searchRepository.searchMulti(query, page)
}
