package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.ExpenseDao
import com.santiye.takip.data.local.entity.ExpenseEntity
import com.santiye.takip.data.local.entity.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao
) {
    fun getExpensesBySite(siteId: Long): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesBySite(siteId)

    fun getExpensesByDate(siteId: Long, date: String): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesByDate(siteId, date)

    fun getExpensesByDateRange(siteId: Long, startDate: String, endDate: String): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesByDateRange(siteId, startDate, endDate)

    suspend fun insertExpense(expense: ExpenseEntity) =
        expenseDao.insertExpense(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) =
        expenseDao.deleteExpense(expense)

    suspend fun getTotalExpense(siteId: Long, startDate: String, endDate: String): Double =
        expenseDao.getTotalExpense(siteId, startDate, endDate) ?: 0.0

    suspend fun getAllExpensesBySite(siteId: Long): List<ExpenseEntity> =
        expenseDao.getAllExpensesBySite(siteId)
}