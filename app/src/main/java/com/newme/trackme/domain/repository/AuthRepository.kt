package com.newme.trackme.domain.repository

import android.content.Context
import com.newme.trackme.domain.model.AuthResult
import com.newme.trackme.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserProfile?>
    suspend fun getSessionOnce(): UserProfile?
    suspend fun signUpWithEmail(email: String, password: String): AuthResult<UserProfile>
    suspend fun signInWithEmail(email: String, password: String): AuthResult<UserProfile>
    suspend fun signInWithGoogle(activityContext: Context): AuthResult<UserProfile>  // ← Context added
    suspend fun signOut(): AuthResult<Unit>
    suspend fun restoreSession(): AuthResult<UserProfile?>
}