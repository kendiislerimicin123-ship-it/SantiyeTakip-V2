package com.santiye.takip.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.santiye.takip.data.local.dao.*
import com.santiye.takip.data.local.entity.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class BackupData(
    val version: Int = 1,
    val backupDate: String = "",
    val sites: List<SiteEntity> = emptyList(),
    val workers: List<WorkerEntity> = emptyList(),
    val attendances: List<AttendanceEntity> = emptyList(),
    val advances: List<AdvanceEntity> = emptyList(),
    val materials: List<MaterialEntity> = emptyList(),
    val waybills: List<WaybillEntity> = emptyList()
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val siteDao: SiteDao,
    private val workerDao: WorkerDao,
    private val attendanceDao: AttendanceDao,
    private val advanceDao: AdvanceDao,
    private val materialDao: MaterialDao,
    private val waybillDao: WaybillDao
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun createBackup(): File {
        val timeStamp = SimpleDateFormat(
            "yyyyMMdd_HHmmss", Locale.getDefault()
        ).format(Date())

        val backupData = BackupData(
            version = 1,
            backupDate = timeStamp,
            sites = siteDao.getActiveSites().first(),
            workers = workerDao.getActiveWorkers().first(),
            attendances = attendanceDao.getAllAttendances(),
            advances = advanceDao.getAllAdvances(),
            materials = materialDao.getAllMaterials().first(),
            waybills = waybillDao.getAllWaybills()
        )

        val json = gson.toJson(backupData)
        val backupDir = File(context.getExternalFilesDir(null), "yedekler")
        backupDir.mkdirs()

        val file = File(backupDir, "santiye_yedek_$timeStamp.json")
        file.writeText(json)
        return file
    }

    suspend fun restoreBackup(file: File): Result<String> {
        return try {
            val json = file.readText()
            val backupData = gson.fromJson(json, BackupData::class.java)

            // Sites geri yükle
            backupData.sites.forEach { site ->
                siteDao.insertSite(site)
            }
            // Workers geri yükle
            backupData.workers.forEach { worker ->
                workerDao.insertWorker(worker)
            }
            // Attendances geri yükle
            backupData.attendances.forEach { attendance ->
                attendanceDao.insertOrUpdate(attendance)
            }
            // Advances geri yükle
            backupData.advances.forEach { advance ->
                advanceDao.insertAdvance(advance)
            }
            // Materials geri yükle
            backupData.materials.forEach { material ->
                materialDao.insertMaterial(material)
            }
            // Waybills geri yükle
            backupData.waybills.forEach { waybill ->
                waybillDao.insertWaybill(waybill)
            }

            Result.success("Yedek basariyla yuklendi: ${backupData.backupDate}")
        } catch (e: Exception) {
            Result.failure(Exception("Yedek yuklenirken hata: ${e.message}"))
        }
    }

    fun getBackupFiles(): List<File> {
        val backupDir = File(context.getExternalFilesDir(null), "yedekler")
        return if (backupDir.exists()) {
            backupDir.listFiles()
                ?.filter { it.extension == "json" }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
        } else emptyList()
    }
}