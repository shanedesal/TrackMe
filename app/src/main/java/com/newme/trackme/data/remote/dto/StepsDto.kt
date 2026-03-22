package com.newme.trackme.data.remote.dto

import com.newme.trackme.data.local.entity.StepsEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StepsDto(
    val id: Long = 0,
    @SerialName("user_id")   val userId: String,
    val date: String,
    @SerialName("step_count") val stepCount: Int
)

fun StepsDto.toEntity() = StepsEntity(
    date      = date,
    stepCount = stepCount,
    isSynced  = true
)

fun StepsEntity.toDto(userId: String) = StepsDto(
    id        = id,
    userId    = userId,
    date      = date,
    stepCount = stepCount
)