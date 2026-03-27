package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.SitePhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SitePhotoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: SitePhotoEntity): Long

    @Delete
    suspend fun deletePhoto(photo: SitePhotoEntity)

    @Query("SELECT * FROM site_photos WHERE siteId = :siteId ORDER BY date DESC, createdAt DESC")
    fun getPhotosBySite(siteId: Long): Flow<List<SitePhotoEntity>>

    @Query("SELECT * FROM site_photos WHERE siteId = :siteId AND date = :date ORDER BY createdAt DESC")
    fun getPhotosByDate(siteId: Long, date: String): Flow<List<SitePhotoEntity>>

    @Query("SELECT DISTINCT date FROM site_photos WHERE siteId = :siteId ORDER BY date DESC")
    fun getPhotoDates(siteId: Long): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM site_photos WHERE siteId = :siteId")
    fun getPhotoCount(siteId: Long): Flow<Int>
}