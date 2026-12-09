package com.jagaduit.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Setelan ringan yang tidak perlu tabel. */
class SettingsStore(private val context: Context) {

    private val fixedBillsKey = longPreferencesKey("fixed_bills_left")

    /** Tagihan wajib yang belum dibayar bulan ini. */
    val fixedBillsLeft: Flow<Long> = context.dataStore.data.map { it[fixedBillsKey] ?: 0L }

    suspend fun setFixedBillsLeft(value: Long) {
        context.dataStore.edit { it[fixedBillsKey] = value }
    }
}
