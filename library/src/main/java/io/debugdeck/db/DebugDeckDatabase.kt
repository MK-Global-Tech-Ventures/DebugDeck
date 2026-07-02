package io.debugdeck.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.debugdeck.db.dao.NetworkTransactionDao
import io.debugdeck.db.entity.NetworkTransactionEntity

@Database(
    entities = [NetworkTransactionEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
internal abstract class DebugDeckDatabase : RoomDatabase() {

    abstract fun networkTransactionDao(): NetworkTransactionDao

    companion object {
        private const val DATABASE_NAME = "debugdeck.db"

        @Volatile
        private var instance: DebugDeckDatabase? = null

        fun getInstance(context: Context): DebugDeckDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): DebugDeckDatabase =
            Room.databaseBuilder(context.applicationContext, DebugDeckDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
