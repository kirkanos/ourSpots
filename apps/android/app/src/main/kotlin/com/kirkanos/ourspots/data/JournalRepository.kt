package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.DiaryEntryDto
import com.kirkanos.ourspots.network.dto.DiaryEntryInput
import com.kirkanos.ourspots.network.dto.ExpenseDto
import com.kirkanos.ourspots.network.dto.ExpenseInput
import com.kirkanos.ourspots.network.dto.FuelLogDto
import com.kirkanos.ourspots.network.dto.FuelLogInput
import com.kirkanos.ourspots.network.dto.TripStatsDto
import java.util.UUID

/** Tagebuch, Tankungen und Ausgaben einer Reise (JournalController in apps/api). */
class JournalRepository(private val api: ApiClient) {
    suspend fun listDiary(tripId: String): Result<List<DiaryEntryDto>> =
        runCatching { api.journalApi.listDiary(tripId) }

    suspend fun saveDiary(tripId: String, entryId: String?, input: DiaryEntryInput): Result<DiaryEntryDto> =
        runCatching { api.journalApi.upsertDiary(tripId, entryId ?: UUID.randomUUID().toString(), input) }

    suspend fun removeDiary(tripId: String, entryId: String): Result<Unit> =
        runCatching { api.journalApi.removeDiary(tripId, entryId) }

    suspend fun listFuel(tripId: String): Result<List<FuelLogDto>> =
        runCatching { api.journalApi.listFuel(tripId) }

    suspend fun saveFuel(tripId: String, logId: String?, input: FuelLogInput): Result<FuelLogDto> =
        runCatching { api.journalApi.upsertFuel(tripId, logId ?: UUID.randomUUID().toString(), input) }

    suspend fun removeFuel(tripId: String, logId: String): Result<Unit> =
        runCatching { api.journalApi.removeFuel(tripId, logId) }

    suspend fun listExpenses(tripId: String): Result<List<ExpenseDto>> =
        runCatching { api.journalApi.listExpenses(tripId) }

    suspend fun saveExpense(tripId: String, expenseId: String?, input: ExpenseInput): Result<ExpenseDto> =
        runCatching { api.journalApi.upsertExpense(tripId, expenseId ?: UUID.randomUUID().toString(), input) }

    suspend fun removeExpense(tripId: String, expenseId: String): Result<Unit> =
        runCatching { api.journalApi.removeExpense(tripId, expenseId) }

    suspend fun stats(tripId: String): Result<TripStatsDto> =
        runCatching { api.journalApi.stats(tripId) }
}
