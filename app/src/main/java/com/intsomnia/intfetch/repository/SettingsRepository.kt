package com.intsomnia.intfetch.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val HIGH_QUALITY_KEY = booleanPreferencesKey("high_quality")
        val DOWNLOAD_LOCATION_KEY = stringPreferencesKey("download_location")
    }

    val highQualityFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[HIGH_QUALITY_KEY] ?: true
        }

    val downloadLocationFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[DOWNLOAD_LOCATION_KEY] ?: "/Storage/0/Download/IntFetch"
        }

    suspend fun setHighQuality(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HIGH_QUALITY_KEY] = enabled
        }
    }

    suspend fun setDownloadLocation(location: String) {
        context.dataStore.edit { preferences ->
            preferences[DOWNLOAD_LOCATION_KEY] = location
        }
    }
}
