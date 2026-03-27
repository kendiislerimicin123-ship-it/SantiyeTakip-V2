package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.repository.AttendanceRepository
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.repository.WorkerRepository
import com.santiye.takip.data.repository.MaterialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DailyExpense(val date: String, val amount: Double, val label: String)
data class TeamWorkData(val teamName: String, val totalDays: Double)
data class CostComparison(val workerCost: Double, val expenseCost: Double)

data class DashboardAnalyticsState(
    val last7DaysExpenses: List<DailyExpense> = emptyList(),
    val teamWorkData: List<TeamWorkData> = emptyList(),
    val lowStockCount: Int = 0,
    val lowStockMaterials: List<String> = emptyList(),
    val costComparison: CostComparison = CostComparison(0.0, 0.0),
    val isLoading: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val attendanceRepository: AttendanceRepository,
    private val workerRepository: WorkerRepository,
    private val materialRepository: MaterialRepository
) : ViewModel() {

    private val _analyticsState = MutableStateFlow(DashboardAnalyticsState())
    val analyticsState: StateFlow<DashboardAnalyticsState> = _analyticsState.asStateFlow()

    fun loadAnalytics(siteId: Long) {
        viewModelScope.launch {
            _analyticsState.value = _analyticsState.value.copy(isLoading = true)

            val today = LocalDate.now()
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE

            // Son 7 günün harcamaları
            val last7Days = (6 downTo 0).map { i ->
                val date = today.minusDays(i.toLong())
                val dateStr = date.format(formatter)
                val label = when (i) {
                    0 -> "Bug"
                    1 -> "Dun"
                    else -> "${date.dayOfMonth}/${date.monthValue}"
                }
                Triple(dateStr, label, i)
            }

            val allExpenses = expenseRepository.getExpensesBySite(siteId).first()
            val dailyExpenses = last7Days.map { (dateStr, label, _) ->
                val amount = allExpenses
                    .filter { it.date == dateStr }
                    .sumOf { it.amount }
                DailyExpense(dateStr, amount, label)
            }

            // Ekip bazlı çalışma günleri (bu ay)
            val firstOfMonth = today.withDayOfMonth(1).format(formatter)
            val lastOfMonth = today.format(formatter)
            val workers = workerRepository.getActiveWorkers().first()
            val attendances = attendanceRepository
                .getAttendanceByDateRange(firstOfMonth, lastOfMonth).first()

            val teamWorkMap = mutableMapOf<String, Double>()
            workers.forEach { worker ->
                val workerAttendances = attendances.filter { it.workerId == worker.id }
                val days = workerAttendances.sumOf { att ->
                    when (att.status) {
                        AttendanceStatus.FULL_DAY -> 1.0
                        AttendanceStatus.HALF_DAY -> 0.5
                        else -> 0.0
                    }
                }
                if (days > 0) {
                    teamWorkMap[worker.team] = (teamWorkMap[worker.team] ?: 0.0) + days
                }
            }
            val teamWorkData = teamWorkMap.map { (team, days) ->
                TeamWorkData(team, days)
            }.sortedByDescending { it.totalDays }

            // Düşük stok malzemeleri
            val materials = materialRepository.getAllMaterials().first()
            val lowStock = materials.filter {
                it.currentStock <= it.lowStockThreshold && it.siteId == siteId
            }

            // Bu ay masraf vs işçi maliyeti
            val monthExpenseTotal = allExpenses
                .filter { it.date >= firstOfMonth }
                .sumOf { it.amount }

            val workerCostTotal = workers.sumOf { worker ->
                val workerAtt = attendances.filter { it.workerId == worker.id }
                workerAtt.sumOf { att ->
                    when (att.status) {
                        AttendanceStatus.FULL_DAY -> worker.dailyWage
                        AttendanceStatus.HALF_DAY -> worker.dailyWage * 0.5
                        else -> 0.0
                    }
                }
            }

            _analyticsState.value = DashboardAnalyticsState(
                last7DaysExpenses = dailyExpenses,
                teamWorkData = teamWorkData,
                lowStockCount = lowStock.size,
                lowStockMaterials = lowStock.map { it.name },
                costComparison = CostComparison(workerCostTotal, monthExpenseTotal),
                isLoading = false
            )
        }
    }
}