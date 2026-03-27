package com.santiye.takip.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "waybills",
    foreignKeys = [
        ForeignKey(
            entity = MaterialEntity::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["materialId"])]
)
data class WaybillEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val materialId: Long,
    val type: WaybillType,
    val quantity: Double,
    val date: String,
    val supplierName: String = "",
    val photoPath: String? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class WaybillType {
    INCOMING,
    OUTGOING
}