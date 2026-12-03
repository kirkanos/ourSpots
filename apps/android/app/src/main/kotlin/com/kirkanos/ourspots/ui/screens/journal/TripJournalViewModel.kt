package com.kirkanos.ourspots.ui.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.JournalRepository
import com.kirkanos.ourspots.network.dto.DiaryEntryDto
import com.kirkanos.ourspots.network.dto.DiaryEntryInput
import com.kirkanos.ourspots.network.dto.ExpenseDto
import com.kirkanos.ourspots.network.dto.ExpenseInput
import com.kirkanos.ourspots.network.dto.FuelLogDto
import com.kirkanos.ourspots.network.dto.FuelLogInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripJournalUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val diary: List<DiaryEntryDto> = emptyList(),
    val fuel: List<FuelLogDto> = emptyList(),
    val expenses: List<ExpenseDto> = emptyList(),
    val savingDiary: Boolean = false,
    val diaryError: String? = null,
    val savingFuel: Boolean = false,
    val fuelError: String? = null,
    val savingExpense: Boolean = false,
    val expenseError: String? = null,
)

/** Spiegelt TripJournal.tsx: Tagebuch, Tankungen und Ausgaben einer Reise. */
class TripJournalViewModel(private val repository: JournalRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TripJournalUiState())
    val uiState: StateFlow<TripJournalUiState> = _uiState

    private var requestedTripId: String? = null
    private var tripId: String? = null

    fun load(tripId: String) {
        this.tripId = tripId
        if (requestedTripId == tripId) return
        requestedTripId = tripId
        reload()
    }

    private fun reload() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val diary = repository.listDiary(id)
            val fuel = repository.listFuel(id)
            val expenses = repository.listExpenses(id)
            if (diary.isFailure || fuel.isFailure || expenses.isFailure) {
                _uiState.update { it.copy(loading = false, error = "Tagebuch konnte nicht geladen werden.") }
                return@launch
            }
            _uiState.update {
                it.copy(
                    loading = false,
                    diary = diary.getOrDefault(emptyList()).sortedByDescending { e -> e.date },
                    fuel = fuel.getOrDefault(emptyList()).sortedByDescending { e -> e.date },
                    expenses = expenses.getOrDefault(emptyList()).sortedByDescending { e -> e.date },
                )
            }
        }
    }

    fun saveDiary(entryId: String?, input: DiaryEntryInput, onDone: () -> Unit) {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingDiary = true, diaryError = null) }
            repository.saveDiary(id, entryId, input).fold(
                onSuccess = { _uiState.update { it.copy(savingDiary = false) }; reload(); onDone() },
                onFailure = { e -> _uiState.update { it.copy(savingDiary = false, diaryError = e.message ?: "Speichern fehlgeschlagen") } },
            )
        }
    }

    fun removeDiary(entryId: String) {
        val id = tripId ?: return
        viewModelScope.launch { repository.removeDiary(id, entryId); reload() }
    }

    fun saveFuel(logId: String?, input: FuelLogInput, onDone: () -> Unit) {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingFuel = true, fuelError = null) }
            repository.saveFuel(id, logId, input).fold(
                onSuccess = { _uiState.update { it.copy(savingFuel = false) }; reload(); onDone() },
                onFailure = { e -> _uiState.update { it.copy(savingFuel = false, fuelError = e.message ?: "Speichern fehlgeschlagen") } },
            )
        }
    }

    fun removeFuel(logId: String) {
        val id = tripId ?: return
        viewModelScope.launch { repository.removeFuel(id, logId); reload() }
    }

    fun saveExpense(expenseId: String?, input: ExpenseInput, onDone: () -> Unit) {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingExpense = true, expenseError = null) }
            repository.saveExpense(id, expenseId, input).fold(
                onSuccess = { _uiState.update { it.copy(savingExpense = false) }; reload(); onDone() },
                onFailure = { e -> _uiState.update { it.copy(savingExpense = false, expenseError = e.message ?: "Speichern fehlgeschlagen") } },
            )
        }
    }

    fun removeExpense(expenseId: String) {
        val id = tripId ?: return
        viewModelScope.launch { repository.removeExpense(id, expenseId); reload() }
    }
}
