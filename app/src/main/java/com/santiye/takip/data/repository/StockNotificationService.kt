package com.santiye.takip.data.repository

import android.content.Context
import com.santiye.takip.presentation.NotificationHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockNotificationService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val materialRepository: MaterialRepository,
    private val siteRepository: SiteRepository
) {
    suspend fun checkAndNotifyLowStock() {
        val sites = siteRepository.getActiveSites().first()

        sites.forEach { site ->
            val lowStockMaterials = materialRepository
                .getLowStockMaterialsBySite(site.id).first()

            lowStockMaterials.forEachIndexed { index, material ->
                NotificationHelper.sendLowStockNotification(
                    context = context,
                    materialName = material.name,
                    currentStock = material.currentStock,
                    unit = material.unit,
                    siteName = site.name,
                    notificationId = (site.id * 100 + index).toInt()
                )
            }
        }
    }
}