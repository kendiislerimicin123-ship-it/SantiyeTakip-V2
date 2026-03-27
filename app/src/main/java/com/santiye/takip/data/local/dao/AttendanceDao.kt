package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(attendance: AttendanceEntity)

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE workerId = :workerId AND date BETWEEN :startDate AND :endDate")
    suspend fun getAttendanceByWorkerAndDateRange(
        workerId: Long,
        startDate: String,
        endDate: String
    ): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE date BETWEEN :startDate AND :endDate")
    fun getAttendanceByDateRange(
        startDate: String,
        endDate: String
    ): Flow<List<AttendanceEntity>>

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND isLocked = 1")
    suspend fun isDateLocked(date: String): Int

    @Query("UPDATE attendance SET isLocked = 1 WHERE date = :date")
    suspend fun lockAttendanceForDate(date: String)

    @Query("SELECT * FROM attendance")
    suspend fun getAllAttendances(): List<AttendanceEntity>

    @Query("UPDATE attendance SET isLocked = 0 WHERE date = :date")
    suspend fun unlockAttendanceForDate(date: String)
}