package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.AdvanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvance(advance: AdvanceEntity): Long

    @Delete
    suspend fun deleteAdvance(advance: AdvanceEntity)

    @Query("SELECT * FROM advances WHERE workerId = :workerId ORDER BY date DESC")
    fun getAdvancesByWorker(workerId: Long): Flow<List<AdvanceEntity>>

    @Query("SELECT SUM(amount) FROM advances WHERE workerId = :workerId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalAdvanceByWorkerAndDateRange(
        workerId: Long,
        startDate: String,
        endDate: String
    ): Double?

    @Query("SELECT * FROM advances")
    suspend fun getAllAdvances(): List<AdvanceEntity>
}