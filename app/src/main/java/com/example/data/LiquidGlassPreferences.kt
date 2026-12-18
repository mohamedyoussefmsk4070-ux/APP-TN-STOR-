package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "appvault_settings"
)

data class LiquidGlassConfig(
    val enabled: Boolean = true,
    val level: Float = 0.75f
)

class LiquidGlassPreferences(private val context: Context) {

    private object Keys {
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val LIQUID_GLASS_LEVEL = floatPreferencesKey("liquid_glass_level")
    }

    val configFlow: Flow<LiquidGlassConfig> = context.applicationContext.settingsDataStore.data
        .map { prefs ->
            LiquidGlassConfig(
                enabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: true,
                level = (prefs[Keys.LIQUID_GLASS_LEVEL] ?: 0.75f).coerceIn(0.1f, 1.0f)
            )
        }

    suspend fun setEnabled(enabled: Boolean) {
        context.applicationContext.settingsDataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_ENABLED] = enabled
        }
    }

    suspend fun setLevel(level: Float) {
        context.applicationContext.settingsDataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_LEVEL] = level.coerceIn(0.1f, 1.0f)
        }
    }
}
