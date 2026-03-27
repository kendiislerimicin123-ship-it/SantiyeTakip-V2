package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.WaybillEntity
import com.santiye.takip.data.local.entity.WaybillType
import kotlinx.coroutines.flow.Flow

@Dao
interface WaybillDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaybill(waybill: WaybillEntity): Long

    @Delete
    suspend fun deleteWaybill(waybill: WaybillEntity)

    @Query("SELECT * FROM waybills WHERE materialId = :materialId ORDER BY date DESC")
    fun getWaybillsByMaterial(materialId: Long): Flow<List<WaybillEntity>>

    @Query("SELECT * FROM waybills WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getWaybillsByDateRange(startDate: String, endDate: String): Flow<List<WaybillEntity>>

    @Query("SELECT * FROM waybills WHERE materialId = :materialId AND type = :type ORDER BY date DESC")
    fun getWaybillsByMaterialAndType(
        materialId: Long,
        type: WaybillType
    ): Flow<List<WaybillEntity>>

    @Query("SELECT * FROM waybills")
    suspend fun getAllWaybills(): List<WaybillEntity>
}