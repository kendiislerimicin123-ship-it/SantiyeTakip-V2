package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExpenseCategory {
    YEMEK,
    YAKIT,
    MALZEME,
    ULASIM,
    DIGER
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val date: String,
    val amount: Double,
    val description: String,
    val category: ExpenseCategory = ExpenseCategory.DIGER,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)