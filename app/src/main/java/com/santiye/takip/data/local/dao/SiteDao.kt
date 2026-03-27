package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.SiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSite(site: SiteEntity): Long

    @Update
    suspend fun updateSite(site: SiteEntity)

    @Query("UPDATE sites SET isActive = 0 WHERE id = :siteId")
    suspend fun deactivateSite(siteId: Long)

    @Query("SELECT * FROM sites WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveSites(): Flow<List<SiteEntity>>

    @Query("SELECT * FROM sites WHERE id = :siteId")
    suspend fun getSiteById(siteId: Long): SiteEntity?
}