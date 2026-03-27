package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.MaterialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: MaterialEntity): Long

    @Update
    suspend fun updateMaterial(material: MaterialEntity)

    @Delete
    suspend fun deleteMaterial(material: MaterialEntity)

    @Query("SELECT * FROM materials WHERE siteId = :siteId ORDER BY name ASC")
    fun getMaterialsBySite(siteId: Long): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE currentStock <= lowStockThreshold AND siteId = :siteId")
    fun getLowStockMaterialsBySite(siteId: Long): Flow<List<MaterialEntity>>

    // Geriye dönük uyumluluk
    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE currentStock <= lowStockThreshold")
    fun getLowStockMaterials(): Flow<List<MaterialEntity>>

    @Query("UPDATE materials SET currentStock = currentStock + :quantity WHERE id = :materialId")
    suspend fun increaseStock(materialId: Long, quantity: Double)

    @Query("UPDATE materials SET currentStock = currentStock - :quantity WHERE id = :materialId")
    suspend fun decreaseStock(materialId: Long, quantity: Double)
}