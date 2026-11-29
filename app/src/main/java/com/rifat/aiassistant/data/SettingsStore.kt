package com.rifat.aiassistant.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// API key is NEVER in code. User types it in Settings, it stays only on this phone.
private val Context.dataStore by preferencesDataStore(name = "rifat_settings")

class SettingsStore(private val context: Context) {
    private val apiKey = stringPreferencesKey("gemini_api_key")
    private val modelKey = stringPreferencesKey("gemini_model")

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { it[apiKey] = key.trim() }
    }

    suspend fun saveModel(model: String) {
        context.dataStore.edit { it[modelKey] = model }
    }

    suspend fun getApiKey(): String {
        return context.dataStore.data.map { it[apiKey] ?: "" }.first()
    }

    suspend fun getModel(): String {
        return context.dataStore.data.map { it[modelKey] ?: "gemini-2.0-flash" }.first()
    }
}
