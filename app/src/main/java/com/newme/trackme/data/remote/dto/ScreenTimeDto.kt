package com.newme.trackme.data.remote.dto

import com.newme.trackme.data.local.entity.ScreenTimeEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScreenTimeDto(
    val id: Long = 0,
    @SerialName("user_id")     val userId: String,
    @SerialName("package_name") val packageName: String,
    @SerialName("app_label")   val appLabel: String,
    @SerialName("usage_duration_ms") val usageDurationMs: Long,
    val date: String,
    @SerialName("last_time_used") val lastTimeUsed: Long
)

fun ScreenTimeDto.toEntity() = ScreenTimeEntity(
    packageName    = packageName,
    appLabel       = appLabel,
    usageDurationMs = usageDurationMs,
    date           = date,
    lastTimeUsed   = lastTimeUsed,
    isSynced       = true
)

fun ScreenTimeEntity.toDto(userId: String) = ScreenTimeDto(
    id             = id,
    userId         = userId,
    packageName    = packageName,
    appLabel       = appLabel,
    usageDurationMs = usageDurationMs,
    date           = date,
    lastTimeUsed   = lastTimeUsed
)