package com.newme.trackme.domain.model

import com.newme.trackme.data.local.entity.ScreenTimeEntity

data class ScreenTimeEntry(
    val id: Long = 0,
    val packageName: String,
    val appLabel: String,
    val usageDurationMs: Long,
    val date: String,
    val lastTimeUsed: Long,
    val isSynced: Boolean = false
)

fun ScreenTimeEntity.toDomain() = ScreenTimeEntry(
    id              = id,
    packageName     = packageName,
    appLabel        = appLabel,
    usageDurationMs = usageDurationMs,
    date            = date,
    lastTimeUsed    = lastTimeUsed,
    isSynced        = isSynced
)

fun ScreenTimeEntry.toEntity() = ScreenTimeEntity(
    id              = id,
    packageName     = packageName,
    appLabel        = appLabel,
    usageDurationMs = usageDurationMs,
    date            = date,
    lastTimeUsed    = lastTimeUsed,
    isSynced        = isSynced
)