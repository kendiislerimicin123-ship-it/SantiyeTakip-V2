package com.santiye.takip.presentation.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AttendanceEntity
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.local.entity.WorkerEntity
import com.santiye.takip.data.repository.AttendanceRepository
import com.santiye.takip.data.repository.PinManager
import com.santiye.takip.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class AttendanceUiState(
    val workers: List<WorkerEntity> = emptyList(),
    val attendanceMap: Map<Long, AttendanceStatus> = emptyMap(),
    val noteMap: Map<Long, String> = emptyMap(),
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isLocked: Boolean = false,
    val showUnlockDialog: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val workerRepository: WorkerRepository,
    private val pinManager: PinManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    init {
        loadWorkers()
        loadAttendanceForDate(_uiState.value.selectedDate)
    }

    private fun loadWorkers() {
        workerRepository.getActiveWorkers()
            .onEach { workers ->
                _uiState.value = _uiState.value.copy(workers = workers)
            }
            .launchIn(viewModelScope)
    }

    fun onDateSelected(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadAttendanceForDate(date)
    }

    private fun loadAttendanceForDate(date: String) {
        attendanceRepository.getAttendanceByDate(date)
            .onEach { attendances ->
                val statusMap = attendances.associate { it.workerId to it.status }
                val noteMap = attendances.associate { it.workerId to it.note }
                val isLocked = attendances.any { it.isLocked }
                _uiState.value = _uiState.value.copy(
                    attendanceMap = statusMap,
                    noteMap = noteMap,
                    isLocked = isLocked
                )
            }
            .launchIn(viewModelScope)
    }

    fun updateAttendanceStatus(workerId: Long, status: AttendanceStatus) {
        if (_uiState.value.isLocked) return
        val updatedMap = _uiState.value.attendanceMap.toMutableMap()
        updatedMap[workerId] = status
        _uiState.value = _uiState.value.copy(attendanceMap = updatedMap)
    }

    fun updateNote(workerId: Long, note: String) {
        if (_uiState.value.isLocked) return
        val updatedNotes = _uiState.value.noteMap.toMutableMap()
        updatedNotes[workerId] = note
        _uiState.value = _uiState.value.copy(noteMap = updatedNotes)
    }

    fun saveAttendance() {
        if (_uiState.value.isLocked) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Bu gun yoklamasi zaten kaydedilmis ve kilitlenmistir!"
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val date = _uiState.value.selectedDate
                val workers = _uiState.value.workers
                val attendanceMap = _uiState.value.attendanceMap
                val noteMap = _uiState.value.noteMap

                workers.forEach { worker ->
                    val status = attendanceMap[worker.id] ?: AttendanceStatus.ABSENT
                    val note = noteMap[worker.id] ?: ""
                    attendanceRepository.insertOrUpdate(
                        AttendanceEntity(
                            workerId = worker.id,
                            date = date,
                            status = status,
                            note = note,
                            isLocked = true
                        )
                    )
                }

                attendanceRepository.lockDate(date)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSaved = true,
                    isLocked = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Kaydetme sirasinda hata olustu"
                )
            }
        }
    }

    fun clearSavedFlag() {
        _uiState.value = _uiState.value.copy(isSaved = false, errorMessage = null)
    }

    fun requestUnlock() {
        _uiState.value = _uiState.value.copy(showUnlockDialog = true)
    }

    fun unlockWithPin(pin: String) {
        if (pinManager.verifyPin(pin)) {
            viewModelScope.launch {
                attendanceRepository.unlockDate(_uiState.value.selectedDate)
                _uiState.value = _uiState.value.copy(
                    isLocked = false,
                    showUnlockDialog = false
                )
            }
        } else {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Yanlis PIN! Duzeltme yetkisi reddedildi.",
                showUnlockDialog = false
            )
        }
    }

    fun dismissUnlockDialog() {
        _uiState.value = _uiState.value.copy(showUnlockDialog = false)
    }
}