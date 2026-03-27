package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "site_photos")
data class SitePhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val date: String,
    val photoPath: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)