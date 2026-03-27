package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.repository.AttendanceRepository
import com.santiye.takip.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class AttendanceHistoryUiState(
    val summaries: List<DailyAttendanceSummary> = emptyList(),
    val startDate: String = LocalDate.now().withDayOfMonth(1)
        .format(DateTimeFormatter.ISO_LOCAL_DATE),
    val endDate: String = LocalDate.now()
        .format(DateTimeFormatter.ISO_LOCAL_DATE),
    val isLoading: Boolean = false
)

@HiltViewModel
class AttendanceHistoryViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val workerRepository: WorkerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceHistoryUiState())
    val uiState: StateFlow<AttendanceHistoryUiState> = _uiState.asStateFlow()

    fun setStartDate(date: String) {
        _uiState.value = _uiState.value.copy(startDate = date)
    }

    fun setEndDate(date: String) {
        _uiState.value = _uiState.value.copy(endDate = date)
    }

    fun loadHistory(siteId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val startDate = _uiState.value.startDate
            val endDate = _uiState.value.endDate

            val attendances = attendanceRepository
                .getAttendanceByDateRange(startDate, endDate).first()

            val workers = workerRepository.getActiveWorkers().first()
            val workerCount = workers.size

            // Tarihe göre grupla
            val grouped = attendances.groupBy { it.date }
            val summaries = grouped.entries
                .sortedByDescending { it.key }
                .map { (date, records) ->
                    DailyAttendanceSummary(
                        date = date,
                        fullDays = records.count { it.status == AttendanceStatus.FULL_DAY },
                        halfDays = records.count { it.status == AttendanceStatus.HALF_DAY },
                        absent = records.count { it.status == AttendanceStatus.ABSENT },
                        totalWorkers = workerCount
                    )
                }

            _uiState.value = _uiState.value.copy(
                summaries = summaries,
                isLoading = false
            )
        }
    }
}