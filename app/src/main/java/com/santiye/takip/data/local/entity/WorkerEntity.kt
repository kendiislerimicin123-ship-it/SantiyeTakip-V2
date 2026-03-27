package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workers",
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
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val siteId: Long,
    val firstName: String,
    val lastName: String,
    val jobTitle: String,
    val dailyWage: Double,
    val monthlyWage: Double = 0.0,
    val phone: String = "",
    val team: String = "Genel",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)