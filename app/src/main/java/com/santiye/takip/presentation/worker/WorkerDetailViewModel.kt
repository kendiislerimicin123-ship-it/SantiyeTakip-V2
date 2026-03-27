package com.santiye.takip.presentation.worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AdvanceEntity
import com.santiye.takip.data.local.entity.AttendanceEntity
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.local.entity.WorkerEntity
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

data class MonthlyReport(
    val month: String,
    val fullDays: Int,
    val halfDays: Int,
    val totalAdvance: Double,
    val grossEarning: Double,
    val netEarning: Double
)

data class WorkerDetailUiState(
    val worker: WorkerEntity? = null,
    val advances: List<AdvanceEntity> = emptyList(),
    val recentAttendance: List<AttendanceEntity> = emptyList(),
    val monthlyReports: List<MonthlyReport> = emptyList(),
    val totalEarning: Double = 0.0,
    val totalAdvance: Double = 0.0,
    val netEarning: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class WorkerDetailViewModel @Inject constructor(
    private val repository: WorkerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerDetailUiState())
    val uiState: StateFlow<WorkerDetailUiState> = _uiState.asStateFlow()

    fun loadWorker(workerId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val worker = repository.getWorkerById(workerId)
            _uiState.value = _uiState.value.copy(worker = worker)
            loadAdvances(workerId)
            loadMonthlyReports(workerId, worker)
        }

        repository.getAdvancesByWorker(workerId)
            .onEach { advances ->
                _uiState.value = _uiState.value.copy(advances = advances)
            }
            .launchIn(viewModelScope)
    }

    private fun loadAdvances(workerId: Long) {
        repository.getAdvancesByWorker(workerId)
            .onEach { advances ->
                _uiState.value = _uiState.value.copy(advances = advances)
            }
            .launchIn(viewModelScope)
    }

    private fun loadMonthlyReports(workerId: Long, worker: WorkerEntity?) {
        if (worker == null) return
        viewModelScope.launch {
            val reports = mutableListOf<MonthlyReport>()
            val today = LocalDate.now()

            // Son 6 ayı hesapla
            for (i in 0..5) {
                val targetMonth = today.minusMonths(i.toLong())
                val startDate = targetMonth.withDayOfMonth(1)
                    .format(DateTimeFormatter.ISO_LOCAL_DATE)
                val endDate = targetMonth.withDayOfMonth(
                    targetMonth.lengthOfMonth()
                ).format(DateTimeFormatter.ISO_LOCAL_DATE)

                val attendances = repository.getAttendanceForReport(
                    workerId, startDate, endDate
                )
                val fullDays = attendances.count {
                    it.status == AttendanceStatus.FULL_DAY
                }
                val halfDays = attendances.count {
                    it.status == AttendanceStatus.HALF_DAY
                }
                val totalAdvance = repository.getTotalAdvance(
                    workerId, startDate, endDate
                )
                val grossEarning = (fullDays * worker.dailyWage) +
                        (halfDays * worker.dailyWage * 0.5)
                val netEarning = grossEarning - totalAdvance

                if (attendances.isNotEmpty() || totalAdvance > 0) {
                    reports.add(
                        MonthlyReport(
                            month = targetMonth.format(
                                DateTimeFormatter.ofPattern("MMMM yyyy",
                                    java.util.Locale("tr"))
                            ),
                            fullDays = fullDays,
                            halfDays = halfDays,
                            totalAdvance = totalAdvance,
                            grossEarning = grossEarning,
                            netEarning = netEarning
                        )
                    )
                }
            }

            val totalEarning = reports.sumOf { it.grossEarning }
            val totalAdvanceAll = reports.sumOf { it.totalAdvance }
            val netEarningAll = totalEarning - totalAdvanceAll

            _uiState.value = _uiState.value.copy(
                monthlyReports = reports,
                totalEarning = totalEarning,
                totalAdvance = totalAdvanceAll,
                netEarning = netEarningAll,
                isLoading = false
            )
        }
    }
}