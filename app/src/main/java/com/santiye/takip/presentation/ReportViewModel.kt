package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.repository.FullReport
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.MaterialReport
import com.santiye.takip.data.repository.PdfRepository
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.WorkerReport
import com.santiye.takip.data.repository.WorkerRepository
import com.santiye.takip.data.local.entity.WaybillType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class ReportUiState(
    val isLoading: Boolean = false,
    val pdfFile: File? = null,
    val errorMessage: String? = null,
    val startDate: String = LocalDate.now().withDayOfMonth(1)
        .format(DateTimeFormatter.ISO_LOCAL_DATE),
    val endDate: String = LocalDate.now()
        .format(DateTimeFormatter.ISO_LOCAL_DATE),
    val includeWorkers: Boolean = true,
    val includeMaterials: Boolean = true,
    val includeExpenses: Boolean = true,
    val reportType: ReportType = ReportType.FULL
)

enum class ReportType { FULL, WORKERS_ONLY, SUMMARY }

class ReportViewModel(
    private val workerRepository: WorkerRepository,
    private val pdfRepository: PdfRepository,
    private val materialRepository: MaterialRepository? = null,
    private val expenseRepository: ExpenseRepository? = null,
    private val siteRepository: SiteRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private var currentSiteId: Long = 0L

    fun setSiteId(siteId: Long) {
        currentSiteId = siteId
    }

    fun setStartDate(date: String) {
        _uiState.value = _uiState.value.copy(startDate = date)
    }

    fun setEndDate(date: String) {
        _uiState.value = _uiState.value.copy(endDate = date)
    }

    fun setReportType(type: ReportType) {
        _uiState.value = _uiState.value.copy(reportType = type)
    }

    fun toggleIncludeWorkers() {
        _uiState.value = _uiState.value.copy(
            includeWorkers = !_uiState.value.includeWorkers
        )
    }

    fun toggleIncludeMaterials() {
        _uiState.value = _uiState.value.copy(
            includeMaterials = !_uiState.value.includeMaterials
        )
    }

    fun toggleIncludeExpenses() {
        _uiState.value = _uiState.value.copy(
            includeExpenses = !_uiState.value.includeExpenses
        )
    }

    fun generateReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, pdfFile = null)
            try {
                val startDate = _uiState.value.startDate
                val endDate = _uiState.value.endDate

                // Santiye bilgisi
                val site = siteRepository?.getActiveSites()?.first()
                    ?.find { it.id == currentSiteId }
                val siteName = site?.name ?: "Santiye"
                val siteLocation = site?.location ?: ""

                // İşçi raporları
                val workers = workerRepository.getActiveWorkers().first()
                val workerReports = mutableListOf<WorkerReport>()

                workers.forEach { worker ->
                    val attendances = workerRepository.getAttendanceForReport(
                        worker.id, startDate, endDate
                    )
                    val fullDays = attendances.count { it.status == AttendanceStatus.FULL_DAY }
                    val halfDays = attendances.count { it.status == AttendanceStatus.HALF_DAY }
                    val totalAdvance = workerRepository.getTotalAdvance(
                        worker.id, startDate, endDate
                    )
                    val grossEarning = (fullDays * worker.dailyWage) +
                            (halfDays * worker.dailyWage * 0.5)
                    val netEarning = grossEarning - totalAdvance

                    workerReports.add(
                        WorkerReport(
                            worker = worker,
                            fullDays = fullDays,
                            halfDays = halfDays,
                            totalAdvance = totalAdvance,
                            netEarning = netEarning,
                            grossEarning = grossEarning,
                            team = worker.team
                        )
                    )
                }

                val totalWorkerCost = workerReports.sumOf { it.netEarning }

                // Malzeme raporları
                val materialReports = mutableListOf<MaterialReport>()
                if (_uiState.value.includeMaterials && materialRepository != null) {
                    val materials = materialRepository.getAllMaterials().first()
                        .filter { it.siteId == currentSiteId }
                    materials.forEach { material ->
                        val waybills = materialRepository.getWaybillsByMaterial(material.id).first()
                            .filter { it.date in startDate..endDate }
                        val incoming = waybills
                            .filter { it.type == WaybillType.INCOMING }
                            .sumOf { it.quantity }
                        val outgoing = waybills
                            .filter { it.type == WaybillType.OUTGOING }
                            .sumOf { it.quantity }
                        if (incoming > 0 || outgoing > 0 || material.currentStock > 0) {
                            materialReports.add(
                                MaterialReport(
                                    material = material,
                                    totalIncoming = incoming,
                                    totalOutgoing = outgoing
                                )
                            )
                        }
                    }
                }

                // Masraf verileri
                val expenses = if (_uiState.value.includeExpenses && expenseRepository != null) {
                    expenseRepository.getExpensesBySite(currentSiteId).first()
                        .filter { it.date in startDate..endDate }
                } else emptyList()

                val totalExpenseCost = expenses.sumOf { it.amount }

                // Tam rapor oluştur
                val fullReport = FullReport(
                    siteName = siteName,
                    siteLocation = siteLocation,
                    startDate = startDate,
                    endDate = endDate,
                    workerReports = workerReports,
                    materialReports = materialReports,
                    expenses = expenses,
                    totalWorkerCost = totalWorkerCost,
                    totalExpenseCost = totalExpenseCost
                )

                val file = pdfRepository.generateFullReport(fullReport)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pdfFile = file
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "PDF olusturulurken hata: ${e.message}"
                )
            }
        }
    }

    fun clearPdf() {
        _uiState.value = _uiState.value.copy(pdfFile = null, errorMessage = null)
    }

    companion object {
        fun factory(
            workerRepository: WorkerRepository,
            pdfRepository: PdfRepository,
            materialRepository: MaterialRepository? = null,
            expenseRepository: ExpenseRepository? = null,
            siteRepository: SiteRepository? = null
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ReportViewModel(
                        workerRepository,
                        pdfRepository,
                        materialRepository,
                        expenseRepository,
                        siteRepository
                    ) as T
                }
            }
        }
    }
}