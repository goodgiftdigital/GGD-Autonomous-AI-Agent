package com.goodgiftdigital.agent.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted local record of each automation command or system event.
 */
@Entity(tableName = "execution_logs")
data class ExecutionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMs: Long = System.currentTimeMillis(),
    val commandType: String,
    val target: String,
    val status: String, // SUCCESS, FAILED, BLOCKED
    val message: String
)
