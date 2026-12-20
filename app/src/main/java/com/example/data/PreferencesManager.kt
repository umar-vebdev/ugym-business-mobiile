package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.uGymDataStore: DataStore<Preferences> by preferencesDataStore(name = "ugym_prefs")

class PreferencesManager(private val context: Context) {
    companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_BRANCH_ID = stringPreferencesKey("branch_id")
        val KEY_ROLE = stringPreferencesKey("user_role")
        val KEY_LANGUAGE = stringPreferencesKey("language")
    }

    val isDarkTheme: Flow<Boolean> = context.uGymDataStore.data.map { prefs ->
        prefs[KEY_DARK_THEME] ?: false
    }

    val selectedBranchId: Flow<String> = context.uGymDataStore.data.map { prefs ->
        prefs[KEY_BRANCH_ID] ?: "b1"
    }

    val activeRole: Flow<UserRole> = context.uGymDataStore.data.map { prefs ->
        val raw = prefs[KEY_ROLE] ?: UserRole.OWNER.name
        runCatching { UserRole.valueOf(raw) }.getOrDefault(UserRole.OWNER)
    }

    val language: Flow<String> = context.uGymDataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE] ?: "RU"
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.uGymDataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setBranchId(branchId: String) {
        context.uGymDataStore.edit { it[KEY_BRANCH_ID] = branchId }
    }

    suspend fun setRole(role: UserRole) {
        context.uGymDataStore.edit { it[KEY_ROLE] = role.name }
    }

    suspend fun setLanguage(language: String) {
        context.uGymDataStore.edit { it[KEY_LANGUAGE] = language }
    }
}
