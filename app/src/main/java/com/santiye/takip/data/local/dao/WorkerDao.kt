package com.santiye.takip.data.local.dao

import androidx.room.*
import com.santiye.takip.data.local.entity.WorkerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: WorkerEntity): Long

    @Update
    suspend fun updateWorker(worker: WorkerEntity)

    @Query("UPDATE workers SET isActive = 0 WHERE id = :workerId")
    suspend fun deactivateWorker(workerId: Long)

    @Query("SELECT * FROM workers WHERE isActive = 1 AND siteId = :siteId ORDER BY team ASC, firstName ASC")
    fun getActiveWorkersBySite(siteId: Long): Flow<List<WorkerEntity>>

    @Query("SELECT DISTINCT team FROM workers WHERE isActive = 1 AND siteId = :siteId ORDER BY team ASC")
    fun getTeamsBySite(siteId: Long): Flow<List<String>>

    @Query("SELECT * FROM workers WHERE id = :workerId")
    suspend fun getWorkerById(workerId: Long): WorkerEntity?

    // Geriye dönük uyumluluk
    @Query("SELECT * FROM workers WHERE isActive = 1 ORDER BY team ASC, firstName ASC")
    fun getActiveWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT DISTINCT team FROM workers WHERE isActive = 1 ORDER BY team ASC")
    fun getTeams(): Flow<List<String>>
}