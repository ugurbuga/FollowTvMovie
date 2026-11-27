package com.ugurbuga.followtvmovie.core.domain.search

interface SearchRepository {
    suspend fun searchMulti(query: String, page: Int = 1): List<SearchResultItem>
}
