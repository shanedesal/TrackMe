package com.newme.trackme.data.repository

import com.newme.trackme.data.local.dao.ScreenTimeDao
import com.newme.trackme.data.remote.dto.toDto
import com.newme.trackme.domain.model.ScreenTimeEntry
import com.newme.trackme.domain.model.toDomain
import com.newme.trackme.domain.model.toEntity
import com.newme.trackme.domain.repository.ScreenTimeRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenTimeRepositoryImpl @Inject constructor(
    private val dao: ScreenTimeDao,
    private val supabase: SupabaseClient
) : ScreenTimeRepository {

    override fun getScreenTimeForDate(date: String): Flow<List<ScreenTimeEntry>> =
        dao.getByDate(date).map { list -> list.map { it.toDomain() } }

    override fun getScreenTimeForRange(from: String, to: String): Flow<List<ScreenTimeEntry>> =
        dao.getByDateRange(from, to).map { list -> list.map { it.toDomain() } }

    override fun getTotalDurationForDate(date: String): Flow<Long?> =
        dao.getTotalDurationForDate(date)

    override suspend fun saveScreenTime(entries: List<ScreenTimeEntry>) {
        // use per-entity upsert to prevent duplicate rows
        entries.forEach { entry ->
            val entity = entry.toEntity()
            dao.upsertByPackageAndDate(
                packageName     = entity.packageName,
                appLabel        = entity.appLabel,
                usageDurationMs = entity.usageDurationMs,
                date            = entity.date,
                lastTimeUsed    = entity.lastTimeUsed,
                isSynced        = entity.isSynced
            )
        }
    }

    override suspend fun syncPendingToRemote() {
        val unsynced = dao.getUnsynced()
        if (unsynced.isEmpty()) return
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        val dtos = unsynced.map { it.toDto(userId) }
        supabase.postgrest["screen_time"].upsert(dtos)
        dao.markSynced(unsynced.map { it.id })
    }
}