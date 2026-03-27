package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.SiteDao
import com.santiye.takip.data.local.entity.SiteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SiteRepository @Inject constructor(
    private val siteDao: SiteDao
) {
    fun getActiveSites(): Flow<List<SiteEntity>> =
        siteDao.getActiveSites()

    suspend fun insertSite(site: SiteEntity): Long =
        siteDao.insertSite(site)

    suspend fun updateSite(site: SiteEntity) =
        siteDao.updateSite(site)

    suspend fun deactivateSite(siteId: Long) =
        siteDao.deactivateSite(siteId)

    suspend fun getSiteById(siteId: Long): SiteEntity? =
        siteDao.getSiteById(siteId)
}