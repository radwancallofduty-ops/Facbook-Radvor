package com.radvor.glass.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.radvor.glass.theme.GlassTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.radvorDataStore by preferencesDataStore(name = "radvor_preferences")
private val ACTIVE_THEME = stringPreferencesKey("active_theme_json")
private val SAVED_THEMES = stringPreferencesKey("saved_themes_json")

/** Lightweight local persistence: no account, cloud sync, or unnecessary database dependency. */
class ThemeStore(private val context: Context) {
    suspend fun active(): GlassTheme? = context.radvorDataStore.data.first()[ACTIVE_THEME]?.let(GlassTheme::fromJson)

    suspend fun setActive(theme: GlassTheme) {
        context.radvorDataStore.edit { it[ACTIVE_THEME] = theme.toJson() }
    }

    fun saved(): Flow<List<GlassTheme>> = context.radvorDataStore.data.map { prefs ->
        runCatching {
            val array = JSONArray(prefs[SAVED_THEMES] ?: "[]")
            (0 until array.length()).mapNotNull { GlassTheme.fromJson(array.getString(it)) }
        }.getOrDefault(emptyList())
    }

    suspend fun save(theme: GlassTheme) {
        context.radvorDataStore.edit { prefs ->
            val existing = runCatching {
                val a = JSONArray(prefs[SAVED_THEMES] ?: "[]")
                (0 until a.length()).mapNotNull { GlassTheme.fromJson(a.getString(it)) }
            }.getOrDefault(emptyList())
            val updated = (existing.filterNot { it.id == theme.id } + theme)
            prefs[SAVED_THEMES] = JSONArray().apply { updated.forEach { put(it.toJson()) } }.toString()
        }
    }

    suspend fun delete(id: String) {
        context.radvorDataStore.edit { prefs ->
            val existing = runCatching {
                val a = JSONArray(prefs[SAVED_THEMES] ?: "[]")
                (0 until a.length()).mapNotNull { GlassTheme.fromJson(a.getString(it)) }
            }.getOrDefault(emptyList())
            prefs[SAVED_THEMES] = JSONArray().apply {
                existing.filterNot { it.id == id }.forEach { put(it.toJson()) }
            }.toString()
        }
    }
}
