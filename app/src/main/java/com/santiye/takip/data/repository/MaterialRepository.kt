package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.MaterialDao
import com.santiye.takip.data.local.dao.WaybillDao
import com.santiye.takip.data.local.entity.MaterialEntity
import com.santiye.takip.data.local.entity.WaybillEntity
import com.santiye.takip.data.local.entity.WaybillType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaterialRepository @Inject constructor(
    private val materialDao: MaterialDao,
    private val waybillDao: WaybillDao
) {
    // Malzeme işlemleri
    fun getAllMaterials(): Flow<List<MaterialEntity>> =
        materialDao.getAllMaterials()

    fun getLowStockMaterials(): Flow<List<MaterialEntity>> =
        materialDao.getLowStockMaterials()

    fun getLowStockMaterialsBySite(siteId: Long): Flow<List<MaterialEntity>> =
        materialDao.getLowStockMaterialsBySite(siteId)

    suspend fun insertMaterial(material: MaterialEntity): Long =
        materialDao.insertMaterial(material)

    suspend fun updateMaterial(material: MaterialEntity) =
        materialDao.updateMaterial(material)

    suspend fun deleteMaterial(material: MaterialEntity) =
        materialDao.deleteMaterial(material)

    // İrsaliye işlemleri
    fun getWaybillsByMaterial(materialId: Long): Flow<List<WaybillEntity>> =
        waybillDao.getWaybillsByMaterial(materialId)

    fun getWaybillsByDateRange(
        startDate: String,
        endDate: String
    ): Flow<List<WaybillEntity>> =
        waybillDao.getWaybillsByDateRange(startDate, endDate)

    suspend fun insertWaybill(waybill: WaybillEntity): Long {
        val id = waybillDao.insertWaybill(waybill)
        // Stok otomatik güncelle
        when (waybill.type) {
            WaybillType.INCOMING ->
                materialDao.increaseStock(waybill.materialId, waybill.quantity)
            WaybillType.OUTGOING ->
                materialDao.decreaseStock(waybill.materialId, waybill.quantity)
        }
        return id
    }
}