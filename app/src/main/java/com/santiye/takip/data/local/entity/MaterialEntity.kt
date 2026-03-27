package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "materials",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["siteId"])]
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val siteId: Long,
    val name: String,
    val unit: String,
    val currentStock: Double = 0.0,
    val lowStockThreshold: Double = 10.0,
    val category: String = "Genel",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()

)