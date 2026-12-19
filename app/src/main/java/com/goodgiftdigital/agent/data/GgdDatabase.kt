package com.goodgiftdigital.agent.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ExecutionLogEntity::class], version = 1, exportSchema = false)
abstract class GgdDatabase : RoomDatabase() {
    abstract fun executionLogDao(): ExecutionLogDao

    companion object {
        @Volatile
        private var INSTANCE: GgdDatabase? = null

        fun getInstance(context: Context): GgdDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GgdDatabase::class.java,
                    "ggd_agent_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
