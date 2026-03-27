package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.AdvanceDao
import com.santiye.takip.data.local.dao.AttendanceDao
import com.santiye.takip.data.local.dao.WorkerDao
import com.santiye.takip.data.local.entity.AdvanceEntity
import com.santiye.takip.data.local.entity.AttendanceEntity
import com.santiye.takip.data.local.entity.AttendanceStatus
import com.santiye.takip.data.local.entity.WorkerEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkerRepository @Inject constructor(
    private val workerDao: WorkerDao,
    private val attendanceDao: AttendanceDao,
    private val advanceDao: AdvanceDao
) {
    fun getActiveWorkers(): Flow<List<WorkerEntity>> =
        workerDao.getActiveWorkers()
    fun getTeams(): Flow<List<String>> = workerDao.getTeams()

    suspend fun insertWorker(worker: WorkerEntity): Long =
        workerDao.insertWorker(worker)

    suspend fun updateWorker(worker: WorkerEntity) =
        workerDao.updateWorker(worker)

    suspend fun deactivateWorker(workerId: Long) =
        workerDao.deactivateWorker(workerId)

    suspend fun getWorkerById(workerId: Long): WorkerEntity? =
        workerDao.getWorkerById(workerId)

    fun getAdvancesByWorker(workerId: Long): Flow<List<AdvanceEntity>> =
        advanceDao.getAdvancesByWorker(workerId)

    suspend fun insertAdvance(advance: AdvanceEntity): Long =
        advanceDao.insertAdvance(advance)

    suspend fun deleteAdvance(advance: AdvanceEntity) =
        advanceDao.deleteAdvance(advance)

    suspend fun getAttendanceForReport(
        workerId: Long,
        startDate: String,
        endDate: String
    ): List<AttendanceEntity> =
        attendanceDao.getAttendanceByWorkerAndDateRange(workerId, startDate, endDate)

    suspend fun getTotalAdvance(
        workerId: Long,
        startDate: String,
        endDate: String
    ): Double = advanceDao.getTotalAdvanceByWorkerAndDateRange(
        workerId, startDate, endDate
    ) ?: 0.0

    suspend fun calculateEarnings(
        workerId: Long,
        startDate: String,
        endDate: String,
        dailyWage: Double
    ): Double {
        val attendances = attendanceDao.getAttendanceByWorkerAndDateRange(
            workerId, startDate, endDate
        )
        var totalDays = 0.0
        attendances.forEach { attendance ->
            totalDays += when (attendance.status) {
                AttendanceStatus.FULL_DAY -> 1.0
                AttendanceStatus.HALF_DAY -> 0.5
                AttendanceStatus.ABSENT -> 0.0
            }
        }
        val totalAdvance = advanceDao.getTotalAdvanceByWorkerAndDateRange(
            workerId, startDate, endDate
        ) ?: 0.0
        return (totalDays * dailyWage) - totalAdvance

        fun getTeams(): Flow<List<String>> = workerDao.getTeams()

        suspend fun updateWorker(worker: WorkerEntity) = workerDao.updateWorker(worker)
    }
}