package com.santiye.takip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiye.takip.data.local.entity.ExpenseCategory
import com.santiye.takip.data.local.entity.ExpenseEntity
import com.santiye.takip.data.repository.ExpenseRepository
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

data class ExpenseUiState(
    val expenses: List<ExpenseEntity> = emptyList(),
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val totalToday: Double = 0.0,
    val totalThisMonth: Double = 0.0,
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    private var currentSiteId: Long = 0L

    fun loadExpenses(siteId: Long) {
        currentSiteId = siteId
        repository.getExpensesBySite(siteId)
            .onEach { expenses ->
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val totalToday = expenses
                    .filter { it.date == today }
                    .sumOf { it.amount }
                val firstOfMonth = LocalDate.now().withDayOfMonth(1)
                    .format(DateTimeFormatter.ISO_LOCAL_DATE)
                val totalThisMonth = expenses
                    .filter { it.date >= firstOfMonth }
                    .sumOf { it.amount }
                _uiState.value = _uiState.value.copy(
                    expenses = expenses,
                    totalToday = totalToday,
                    totalThisMonth = totalThisMonth
                )
            }
            .launchIn(viewModelScope)
    }

    fun addExpense(
        amount: String,
        description: String,
        category: ExpenseCategory,
        photoPath: String? = null
    ) {
        val amountDouble = amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Gecerli bir tutar girin"
            )
            return
        }
        if (description.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Aciklama bos birakilamaz"
            )
            return
        }
        viewModelScope.launch {
            repository.insertExpense(
                ExpenseEntity(
                    siteId = currentSiteId,
                    date = _uiState.value.selectedDate,
                    amount = amountDouble,
                    description = description.trim(),
                    category = category,
                    photoPath = photoPath
                )
            )
            _uiState.value = _uiState.value.copy(
                successMessage = "Masraf kaydedildi"
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun setDate(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }
}