package com.goodgiftdigital.agent.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExecutionLogDao {
    @Query("SELECT * FROM execution_logs ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecent(limit: Int = 200): Flow<List<ExecutionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ExecutionLogEntity)

    @Query("DELETE FROM execution_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM execution_logs")
    suspend fun clearAll()
}
