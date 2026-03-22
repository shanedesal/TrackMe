package com.newme.trackme.domain.model

import com.newme.trackme.data.local.entity.UserProfileEntity

data class UserProfile(
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val createdAt: Long,
    val isSynced: Boolean = false
)

fun UserProfileEntity.toDomain() = UserProfile(
    userId      = userId,
    email       = email,
    displayName = displayName,
    avatarUrl   = avatarUrl,
    createdAt   = createdAt,
    isSynced    = isSynced
)

fun UserProfile.toEntity() = UserProfileEntity(
    userId      = userId,
    email       = email,
    displayName = displayName,
    avatarUrl   = avatarUrl,
    createdAt   = createdAt,
    isSynced    = isSynced
)