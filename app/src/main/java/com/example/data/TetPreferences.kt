package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BlossomStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tetDataStore: DataStore<Preferences> by preferencesDataStore(name = "tet_countdown_prefs")

class TetPreferences(private val context: Context) {

    private object Keys {
        val SELECTED_PREVIEW_YEAR = intPreferencesKey("selected_preview_year")
        val EFFECTS_ENABLED = booleanPreferencesKey("effects_enabled")
        val BLOSSOM_STYLE = stringPreferencesKey("blossom_style")
    }

    val selectedPreviewYear: Flow<Int?> = context.tetDataStore.data.map { prefs ->
        val year = prefs[Keys.SELECTED_PREVIEW_YEAR] ?: 0
        if (year > 0) year else null
    }

    val effectsEnabled: Flow<Boolean> = context.tetDataStore.data.map { prefs ->
        prefs[Keys.EFFECTS_ENABLED] ?: true
    }

    val blossomStyle: Flow<BlossomStyle> = context.tetDataStore.data.map { prefs ->
        val raw = prefs[Keys.BLOSSOM_STYLE] ?: BlossomStyle.BOTH.name
        runCatching { BlossomStyle.valueOf(raw) }.getOrDefault(BlossomStyle.BOTH)
    }

    suspend fun setSelectedPreviewYear(year: Int?) {
        context.tetDataStore.edit { prefs ->
            prefs[Keys.SELECTED_PREVIEW_YEAR] = year ?: 0
        }
    }

    suspend fun setEffectsEnabled(enabled: Boolean) {
        context.tetDataStore.edit { prefs ->
            prefs[Keys.EFFECTS_ENABLED] = enabled
        }
    }

    suspend fun setBlossomStyle(style: BlossomStyle) {
        context.tetDataStore.edit { prefs ->
            prefs[Keys.BLOSSOM_STYLE] = style.name
        }
    }
}
