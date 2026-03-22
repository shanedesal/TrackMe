package com.newme.trackme.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.newme.trackme.BuildConfig
import com.newme.trackme.data.local.dao.UserProfileDao
import com.newme.trackme.data.local.entity.UserProfileEntity
import com.newme.trackme.domain.model.AuthResult
import com.newme.trackme.domain.model.UserProfile
import com.newme.trackme.domain.model.toDomain
import com.newme.trackme.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient,
    private val userProfileDao: UserProfileDao,
    @ApplicationContext private val context: Context
) : AuthRepository {
    private val TAG = "AuthRepository"
    // ─── Source of Truth ──────────────────────────────────────────────────────

    override val currentUser: Flow<UserProfile?> =
        userProfileDao.getProfile().map { it?.toDomain() }

    override suspend fun getSessionOnce(): UserProfile? =
        userProfileDao.getProfileOnce()?.toDomain()

    // ─── Email + Password ─────────────────────────────────────────────────────

    override suspend fun signUpWithEmail(
        email: String,
        password: String
    ): AuthResult<UserProfile> = runCatching {
        supabase.auth.signUpWith(Email) {
            this.email    = email
            this.password = password
        }
        val user = supabase.auth.currentUserOrNull()
            ?: return AuthResult.Error("Sign up succeeded but user is null")

        val profile = UserProfileEntity(
            userId      = user.id,
            email       = email,
            displayName = email.substringBefore("@"),
            avatarUrl   = null,
            createdAt   = System.currentTimeMillis(),
            isSynced    = false
        )
        userProfileDao.upsert(profile)
        AuthResult.Success(profile.toDomain())
    }.getOrElse {
        AuthResult.Error(it.message ?: "Sign up failed")
    }

    override suspend fun signInWithEmail(
        email: String,
        password: String
    ): AuthResult<UserProfile> = runCatching {
        supabase.auth.signInWith(Email) {
            this.email    = email
            this.password = password
        }
        val user = supabase.auth.currentUserOrNull()
            ?: return AuthResult.Error("Sign in succeeded but user is null")

        val profile = UserProfileEntity(
            userId      = user.id,
            email       = email,
            displayName = user.userMetadata
                ?.get("full_name")
                ?.toString()
                ?.trim('"')
                ?: email.substringBefore("@"),
            avatarUrl   = user.userMetadata
                ?.get("avatar_url")
                ?.toString()
                ?.trim('"'),
            createdAt   = System.currentTimeMillis(),
            isSynced    = false
        )
        userProfileDao.upsert(profile)
        AuthResult.Success(profile.toDomain())
    }.getOrElse {
        AuthResult.Error(it.message ?: "Sign in failed")
    }

    // ─── Native Google Sign-In ────────────────────────────────────────────────

    override suspend fun signInWithGoogle(activityContext: Context): AuthResult<UserProfile> =
        runCatching {
            // generate nonce for security
            val rawNonce    = UUID.randomUUID().toString()
            val bytes       = rawNonce.toByteArray()
            val md          = MessageDigest.getInstance("SHA-256")
            val digest      = md.digest(bytes)
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            val credentialManager = CredentialManager.create(activityContext)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(BuildConfig.SUPABASE_AUTH_EXTERNAL_GOOGLE_CLIENT_ID)  // ← Web Client ID
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = activityContext        // ← needs Activity context, not App context
            )

            val googleIdTokenCredential = GoogleIdTokenCredential
                .createFrom(result.credential.data)
            val googleIdToken = googleIdTokenCredential.idToken

            supabase.auth.signInWith(IDToken) {
                idToken  = googleIdToken
                provider = Google
                nonce    = rawNonce
            }

            val user = supabase.auth.currentUserOrNull()
                ?: return AuthResult.Error("Google sign in succeeded but user is null")

            val profile = UserProfileEntity(
                userId      = user.id,
                email       = user.email ?: "",
                displayName = user.userMetadata
                    ?.get("full_name")
                    ?.toString()
                    ?.trim('"')
                    ?: user.email?.substringBefore("@") ?: "User",
                avatarUrl   = user.userMetadata
                    ?.get("avatar_url")
                    ?.toString()
                    ?.trim('"'),
                createdAt   = System.currentTimeMillis(),
                isSynced    = false
            )
            userProfileDao.upsert(profile)
            AuthResult.Success(profile.toDomain())
        }.getOrElse { throwable ->
            // Log full stack trace for debugging
            Log.e("AuthRepository", "Google sign-in failed", throwable)

            // Return user-friendly error
            when (throwable) {
                is GetCredentialException -> AuthResult.Error(
                    "Google sign in cancelled or failed: ${throwable.message}"
                )
                is GoogleIdTokenParsingException -> AuthResult.Error(
                    "Google token parsing failed: ${throwable.message}"
                )
                else -> AuthResult.Error(throwable.message ?: "Google sign in failed")
            }
        }

    // ─── Sign Out ─────────────────────────────────────────────────────────────

    override suspend fun signOut(): AuthResult<Unit> = runCatching {
        supabase.auth.signOut()
        userProfileDao.clearProfile()
        AuthResult.Success(Unit)
    }.getOrElse {
        AuthResult.Error(it.message ?: "Sign out failed")
    }

    // ─── Session Restore ──────────────────────────────────────────────────────

    override suspend fun restoreSession(): AuthResult<UserProfile?> = runCatching {
        val session = supabase.auth.currentSessionOrNull()

        if (session != null) {
            val localProfile = userProfileDao.getProfileOnce()
            if (localProfile != null) {
                return AuthResult.Success(localProfile.toDomain())
            }
            val user = supabase.auth.currentUserOrNull()
            if (user != null) {
                val profile = UserProfileEntity(
                    userId      = user.id,
                    email       = user.email ?: "",
                    displayName = user.userMetadata
                        ?.get("full_name")
                        ?.toString()
                        ?.trim('"')
                        ?: user.email?.substringBefore("@") ?: "User",
                    avatarUrl   = user.userMetadata
                        ?.get("avatar_url")
                        ?.toString()
                        ?.trim('"'),
                    createdAt   = System.currentTimeMillis(),
                    isSynced    = false
                )
                userProfileDao.upsert(profile)
                return AuthResult.Success(profile.toDomain())
            }
        }
        AuthResult.Success(null)
    }.getOrElse {
        AuthResult.Error(it.message ?: "Session restore failed")
    }
}