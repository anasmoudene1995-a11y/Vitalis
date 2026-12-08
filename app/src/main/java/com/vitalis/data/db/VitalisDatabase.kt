package com.vitalis.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DocumentEntity::class, PassageEntity::class, PassageFtsEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class VitalisDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao
    abstract fun passageDao(): PassageDao
    abstract fun ftsDao(): FtsDao

    companion object {
        @Volatile
        private var instance: VitalisDatabase? = null

        fun get(context: Context): VitalisDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitalisDatabase::class.java,
                    "vitalis.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
