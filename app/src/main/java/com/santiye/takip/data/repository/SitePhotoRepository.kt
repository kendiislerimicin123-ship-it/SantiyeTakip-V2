package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.SitePhotoDao
import com.santiye.takip.data.local.entity.SitePhotoEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SitePhotoRepository @Inject constructor(
    private val sitePhotoDao: SitePhotoDao
) {
    fun getPhotosBySite(siteId: Long): Flow<List<SitePhotoEntity>> =
        sitePhotoDao.getPhotosBySite(siteId)

    fun getPhotosByDate(siteId: Long, date: String): Flow<List<SitePhotoEntity>> =
        sitePhotoDao.getPhotosByDate(siteId, date)

    fun getPhotoDates(siteId: Long): Flow<List<String>> =
        sitePhotoDao.getPhotoDates(siteId)

    fun getPhotoCount(siteId: Long): Flow<Int> =
        sitePhotoDao.getPhotoCount(siteId)

    suspend fun insertPhoto(photo: SitePhotoEntity): Long =
        sitePhotoDao.insertPhoto(photo)

    suspend fun deletePhoto(photo: SitePhotoEntity) =
        sitePhotoDao.deletePhoto(photo)
}