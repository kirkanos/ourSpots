package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.DiaryEntryDto
import com.kirkanos.ourspots.network.dto.DiaryEntryInput
import com.kirkanos.ourspots.network.dto.ExpenseDto
import com.kirkanos.ourspots.network.dto.ExpenseInput
import com.kirkanos.ourspots.network.dto.FuelLogDto
import com.kirkanos.ourspots.network.dto.FuelLogInput
import com.kirkanos.ourspots.network.dto.TripStatsDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

/** Deckungsgleich mit JournalController (@Controller('trips/:tripId')) in apps/api. */
interface JournalApi {
    @GET("trips/{tripId}/diary")
    suspend fun listDiary(@Path("tripId") tripId: String): List<DiaryEntryDto>

    @PUT("trips/{tripId}/diary/{entryId}")
    suspend fun upsertDiary(
        @Path("tripId") tripId: String,
        @Path("entryId") entryId: String,
        @Body input: DiaryEntryInput,
    ): DiaryEntryDto

    @DELETE("trips/{tripId}/diary/{entryId}")
    suspend fun removeDiary(@Path("tripId") tripId: String, @Path("entryId") entryId: String)

    @GET("trips/{tripId}/fuel")
    suspend fun listFuel(@Path("tripId") tripId: String): List<FuelLogDto>

    @PUT("trips/{tripId}/fuel/{logId}")
    suspend fun upsertFuel(
        @Path("tripId") tripId: String,
        @Path("logId") logId: String,
        @Body input: FuelLogInput,
    ): FuelLogDto

    @DELETE("trips/{tripId}/fuel/{logId}")
    suspend fun removeFuel(@Path("tripId") tripId: String, @Path("logId") logId: String)

    @GET("trips/{tripId}/expenses")
    suspend fun listExpenses(@Path("tripId") tripId: String): List<ExpenseDto>

    @PUT("trips/{tripId}/expenses/{expenseId}")
    suspend fun upsertExpense(
        @Path("tripId") tripId: String,
        @Path("expenseId") expenseId: String,
        @Body input: ExpenseInput,
    ): ExpenseDto

    @DELETE("trips/{tripId}/expenses/{expenseId}")
    suspend fun removeExpense(@Path("tripId") tripId: String, @Path("expenseId") expenseId: String)

    @GET("trips/{tripId}/stats")
    suspend fun stats(@Path("tripId") tripId: String): TripStatsDto
}
