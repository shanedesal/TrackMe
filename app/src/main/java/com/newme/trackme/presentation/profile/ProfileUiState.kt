package com.newme.trackme.presentation.profile

import com.newme.trackme.domain.model.UserProfile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val user: UserProfile? = null,
    val isSignedOut: Boolean = false
)