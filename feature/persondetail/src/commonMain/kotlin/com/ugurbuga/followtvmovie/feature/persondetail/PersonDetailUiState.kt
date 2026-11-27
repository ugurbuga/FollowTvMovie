package com.ugurbuga.followtvmovie.feature.persondetail

import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.person.PersonDetail

data class PersonDetailUiState(
    val isLoading: Boolean = true,
    val person: PersonDetail? = null,
    val savedStatus: WatchStatus? = null,
    val showBottomSheet: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
)
