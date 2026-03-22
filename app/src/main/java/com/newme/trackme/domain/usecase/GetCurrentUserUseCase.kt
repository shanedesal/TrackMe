package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.model.UserProfile
import com.newme.trackme.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<UserProfile?> =
        repository.currentUser
}