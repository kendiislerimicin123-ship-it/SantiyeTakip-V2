package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sites")
data class SiteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val location: String = "",
    val description: String = "",
    val latitude: Double = 0.0,   // ← YENİ
    val longitude: Double = 0.0,  // ← YENİ
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)