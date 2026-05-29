package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.DanceDao
import com.example.data.entity.UserEntity
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReplyEntity

@Database(
    entities = [
        UserEntity::class,
        AttendanceEntity::class,
        NotificationEntity::class,
        ReplyEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DanceDatabase : RoomDatabase() {
    abstract fun danceDao(): DanceDao

    companion object {
        @Volatile
        private var INSTANCE: DanceDatabase? = null

        fun getDatabase(context: Context): DanceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DanceDatabase::class.java,
                    "dhrona_dance_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
