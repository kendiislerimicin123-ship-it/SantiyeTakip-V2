package com.santiye.takip.data.repository

import com.santiye.takip.data.local.dao.AttendanceDao
import com.santiye.takip.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val attendanceDao: AttendanceDao
) {
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceByDate(date)

    fun getAttendanceByDateRange(
        startDate: String,
        endDate: String
    ): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceByDateRange(startDate, endDate)

    suspend fun insertOrUpdate(attendance: AttendanceEntity) =
        attendanceDao.insertOrUpdate(attendance)

    suspend fun lockDate(date: String) =
        attendanceDao.lockAttendanceForDate(date)

    suspend fun getAttendanceByWorkerAndDateRange(
        workerId: Long,
        startDate: String,
        endDate: String
    ): List<AttendanceEntity> =
        attendanceDao.getAttendanceByWorkerAndDateRange(workerId, startDate, endDate)

    suspend fun unlockDate(date: String) =
        attendanceDao.unlockAttendanceForDate(date)

}