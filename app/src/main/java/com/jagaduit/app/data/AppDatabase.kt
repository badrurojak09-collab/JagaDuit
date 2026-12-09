package com.jagaduit.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        private const val DB_NAME = "jagaduit.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(SeedCallback)
                    .build()
                    .also { instance = it }
            }
    }
}

/** Isi kategori awal saat database pertama kali dibuat. */
private object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val seeds = listOf(
            "Makan" to "🍜",
            "Transport" to "🛵",
            "Belanja" to "🛒",
            "Hiburan" to "🎮",
            "Lainnya" to "•"
        )
        seeds.forEach { (name, emoji) ->
            db.execSQL(
                "INSERT INTO categories (name, emoji, isLockable) VALUES (?, ?, 1)",
                arrayOf<Any>(name, emoji)
            )
        }
    }
}
