package com.newme.trackme.data.repository

import com.newme.trackme.data.local.dao.StepsDao
import com.newme.trackme.data.remote.dto.toDto
import com.newme.trackme.domain.model.StepsEntry
import com.newme.trackme.domain.model.toDomain
import com.newme.trackme.domain.model.toEntity
import com.newme.trackme.domain.repository.StepsRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StepsRepositoryImpl @Inject constructor(
    private val dao: StepsDao,
    private val supabase: SupabaseClient
) : StepsRepository {

    override fun getStepsForDate(date: String): Flow<StepsEntry?> =
        dao.getByDate(date).map { it?.toDomain() }

    override fun getStepsForRange(from: String, to: String): Flow<List<StepsEntry>> =
        dao.getByDateRange(from, to).map { list -> list.map { it.toDomain() } }

    override suspend fun saveSteps(entry: StepsEntry) {
        dao.upsert(entry.toEntity())
    }

    override suspend fun syncPendingToRemote() {
        val unsynced = dao.getUnsynced()
        if (unsynced.isEmpty()) return
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        val dtos = unsynced.map { it.toDto(userId) }
        supabase.postgrest["steps"].upsert(dtos)
        dao.markSynced(unsynced.map { it.id })
    }
}