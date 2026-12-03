package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit DiaryEntryDto in packages/shared/src/types.ts. */
@Serializable
data class DiaryEntryDto(
    val id: String,
    val tripId: String,
    val date: String,
    val title: String? = null,
    val text: String? = null,
    val odometerKm: Int? = null,
    val weather: String? = null,
    val photos: List<PhotoDto> = emptyList(),
)

/** Deckungsgleich mit diaryEntryInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class DiaryEntryInput(
    val date: String,
    val title: String? = null,
    val text: String? = null,
    val odometerKm: Int? = null,
    val weather: String? = null,
)

/** Deckungsgleich mit FuelLogDto in packages/shared/src/types.ts. */
@Serializable
data class FuelLogDto(
    val id: String,
    val tripId: String,
    val date: String,
    val lat: Double? = null,
    val lon: Double? = null,
    val liters: Double,
    val pricePerL: Double? = null,
    val totalCost: Double? = null,
    val odometerKm: Int? = null,
    val isFull: Boolean = true,
)

/** Deckungsgleich mit fuelLogInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class FuelLogInput(
    val date: String,
    val lat: Double? = null,
    val lon: Double? = null,
    val liters: Double,
    val pricePerL: Double? = null,
    val totalCost: Double? = null,
    val odometerKm: Int? = null,
    val isFull: Boolean = true,
)

/** Deckungsgleich mit ExpenseDto in packages/shared/src/types.ts. */
@Serializable
data class ExpenseDto(
    val id: String,
    val tripId: String,
    val date: String,
    val category: ExpenseCategory,
    val amount: Double,
    val currency: String = "EUR",
    val note: String? = null,
)

/** Deckungsgleich mit expenseInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class ExpenseInput(
    val date: String,
    val category: ExpenseCategory,
    val amount: Double,
    val currency: String = "EUR",
    val note: String? = null,
)

@Serializable
data class ExpenseByCategory(
    val category: ExpenseCategory,
    val amount: Double,
)

/** Deckungsgleich mit TripStatsDto in packages/shared/src/types.ts. */
@Serializable
data class TripStatsDto(
    val tripId: String,
    val distanceKm: Double? = null,
    val fuelLiters: Double = 0.0,
    val fuelCost: Double = 0.0,
    val consumptionL100km: Double? = null,
    val expensesByCategory: List<ExpenseByCategory> = emptyList(),
    val otherCost: Double = 0.0,
    val totalCost: Double = 0.0,
    val costPerDay: Double? = null,
    val costPerKm: Double? = null,
    val nights: Int = 0,
    val spotCount: Int = 0,
    val averageRating: Double? = null,
    val averagePricePerNight: Double? = null,
)
