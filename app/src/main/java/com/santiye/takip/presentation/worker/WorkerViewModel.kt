package com.santiye.takip.presentation.worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AdvanceEntity
import com.santiye.takip.data.local.entity.WorkerEntity
import com.santiye.takip.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkerUiState(
    val workers: List<WorkerEntity> = emptyList(),
    val teams: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class WorkerViewModel @Inject constructor(
    private val repository: WorkerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerUiState())
    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    private val _advances = MutableStateFlow<List<AdvanceEntity>>(emptyList())
    val advances: StateFlow<List<AdvanceEntity>> = _advances.asStateFlow()

    init {
        loadWorkers()
        loadTeams()
    }

    private fun loadWorkers() {
        repository.getActiveWorkers()
            .onEach { workers ->
                _uiState.value = _uiState.value.copy(workers = workers)
            }
            .launchIn(viewModelScope)
    }

    private fun loadTeams() {
        repository.getTeams()
            .onEach { teams ->
                _uiState.value = _uiState.value.copy(teams = teams)
            }
            .launchIn(viewModelScope)
    }

    fun addWorker(
        firstName: String,
        lastName: String,
        jobTitle: String,
        dailyWage: String,
        phone: String = "",
        team: String = "Genel",
        siteId: Long,
        monthlyWage: Double = 0.0
    ) {
        if (firstName.isBlank() || lastName.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Ad ve soyad bos olamaz"
            )
            return
        }
        val wage = dailyWage.toDoubleOrNull()
        if (wage == null || wage <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Gecerli bir yevmiye tutari giriniz"
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.insertWorker(
                    WorkerEntity(
                        siteId = siteId,
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        jobTitle = jobTitle.trim(),
                        dailyWage = wage,
                        monthlyWage = monthlyWage,
                        phone = phone.trim(),
                        team = team.trim().ifBlank { "Genel" }
                    )
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "$firstName basariyla eklendi"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Hata: ${e.message}"
                )
            }
        }
    }

    fun updateWorker(worker: WorkerEntity) {
        viewModelScope.launch {
            try {
                repository.updateWorker(worker)
                _uiState.value = _uiState.value.copy(
                    successMessage = "${worker.firstName} guncellendi"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Guncelleme hatasi: ${e.message}"
                )
            }
        }
    }

    fun deactivateWorker(workerId: Long) {
        viewModelScope.launch {
            repository.deactivateWorker(workerId)
            _uiState.value = _uiState.value.copy(
                successMessage = "Isci listeden cikarildi"
            )
        }
    }

    fun loadAdvancesForWorker(workerId: Long) {
        repository.getAdvancesByWorker(workerId)
            .onEach { _advances.value = it }
            .launchIn(viewModelScope)
    }

    fun addAdvance(workerId: Long, amount: String, date: String, description: String = "") {
        val advanceAmount = amount.toDoubleOrNull()
        if (advanceAmount == null || advanceAmount <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Gecerli bir avans tutari giriniz"
            )
            return
        }
        viewModelScope.launch {
            repository.insertAdvance(
                AdvanceEntity(
                    workerId = workerId,
                    amount = advanceAmount,
                    date = date,
                    description = description
                )
            )
            _uiState.value = _uiState.value.copy(
                successMessage = "Avans kaydedildi"
            )
        }
    }

    fun deleteAdvance(advance: AdvanceEntity) {
        viewModelScope.launch {
            repository.deleteAdvance(advance)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}