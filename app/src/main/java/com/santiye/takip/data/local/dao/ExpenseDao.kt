package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses WHERE siteId = :siteId ORDER BY date DESC, createdAt DESC")
    fun getExpensesBySite(siteId: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE siteId = :siteId AND date = :date ORDER BY createdAt DESC")
    fun getExpensesByDate(siteId: Long, date: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE siteId = :siteId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(siteId: Long, startDate: String, endDate: String): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses WHERE siteId = :siteId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalExpense(siteId: Long, startDate: String, endDate: String): Double?

    @Query("SELECT * FROM expenses WHERE siteId = :siteId ORDER BY date DESC, createdAt DESC")
    suspend fun getAllExpensesBySite(siteId: Long): List<ExpenseEntity>
}