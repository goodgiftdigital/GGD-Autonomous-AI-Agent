package com.goodgiftdigital.agent.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository abstracting local Room execution history access.
 */
class ActivityRepository(private val dao: ExecutionLogDao) {
    val recentLogs: Flow<List<ExecutionLogEntity>> = dao.observeRecent(200)

    suspend fun record(entry: ExecutionLogEntity) {
        dao.insert(entry)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
