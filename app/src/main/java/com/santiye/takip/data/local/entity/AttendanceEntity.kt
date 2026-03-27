package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = WorkerEntity::class,
            parentColumns = ["id"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["workerId"]),
        Index(value = ["workerId", "date"], unique = true)
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workerId: Long,
    val date: String,
    val status: AttendanceStatus,
    val note: String = "",
    val isLocked: Boolean = false  // ← YENİ: Kaydedilince kilitlenir
)

enum class AttendanceStatus {
    FULL_DAY,
    HALF_DAY,
    ABSENT
}