package com.shadowguarda.velox.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedMediaEntity::class,
        FavoriteEntity::class,
        WatchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VeloxDatabase : RoomDatabase() {
    abstract fun veloxDao(): VeloxDao

    companion object {
        const val DB_NAME = "velox.db"

        fun create(context: Context): VeloxDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                VeloxDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
    }
}
