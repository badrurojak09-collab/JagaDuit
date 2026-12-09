package com.jagaduit.app

import android.app.Application
import com.jagaduit.app.data.AppDatabase
import com.jagaduit.app.data.MoneyRepository
import com.jagaduit.app.data.SettingsStore

/**
 * Dependency sederhana tanpa library DI.
 * Fase 0 cukup satu database dan satu repository.
 */
class JagaDuitApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val repository: MoneyRepository by lazy { MoneyRepository(database) }
    val settings: SettingsStore by lazy { SettingsStore(this) }
}
