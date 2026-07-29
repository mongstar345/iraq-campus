package com.alnahrain.campus.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore extension property for app preferences
 */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

/**
 * Preference keys
 */
object PreferencesKeys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    val USER_ID = stringPreferencesKey("user_id")
    val USER_ROLE = stringPreferencesKey("user_role")
    val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
}

/**
 * Helper to get string preferences key
 */
fun stringPreferencesKey(name: String) = androidx.datastore.preferences.core.stringPreferencesKey(name)

/**
 * Repository for managing app preferences using DataStore
 */
class AppPreferencesRepository(private val context: Context) {
    
    private val dataStore = context.dataStore
    
    /**
     * Flow to observe if onboarding has been completed
     */
    val isOnboardingCompleted: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
        }
    
    /**
     * Flow to observe if this is the first launch
     */
    val isFirstLaunch: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.IS_FIRST_LAUNCH] ?: true
        }
    
    /**
     * Check if onboarding is completed (suspend function)
     */
    suspend fun isOnboardingCompletedSync(): Boolean {
        return dataStore.data.map { 
            it[PreferencesKeys.ONBOARDING_COMPLETED] ?: false 
        }.first()
    }
    
    /**
     * Set onboarding as completed
     */
    suspend fun setOnboardingCompleted() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = true
            preferences[PreferencesKeys.IS_FIRST_LAUNCH] = false
        }
    }
    
    /**
     * Set user ID
     */
    suspend fun setUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID] = userId
        }
    }
    
    /**
     * Get user ID
     */
    val userId: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.USER_ID]
        }
    
    /**
     * Set user role
     */
    suspend fun setUserRole(role: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ROLE] = role
        }
    }
    
    /**
     * Get user role
     */
    val userRole: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.USER_ROLE]
        }
    
    /**
     * Set dark mode preference
     */
    suspend fun setDarkModeEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE_ENABLED] = enabled
        }
    }
    
    /**
     * Get dark mode preference
     */
    val isDarkModeEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.DARK_MODE_ENABLED] ?: false
        }
}
