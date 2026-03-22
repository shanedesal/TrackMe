package com.newme.trackme.domain.model

import com.newme.trackme.data.local.entity.StepsEntity

data class StepsEntry(
    val id: Long = 0,
    val date: String,
    val stepCount: Int,
    val isSynced: Boolean = false
)

fun StepsEntity.toDomain() = StepsEntry(
    id        = id,
    date      = date,
    stepCount = stepCount,
    isSynced  = isSynced
)

fun StepsEntry.toEntity() = StepsEntity(
    id        = id,
    date      = date,
    stepCount = stepCount,
    isSynced  = isSynced
)