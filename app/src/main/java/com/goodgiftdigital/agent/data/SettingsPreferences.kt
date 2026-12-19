package com.goodgiftdigital.agent.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ggdDataStore: DataStore<Preferences> by preferencesDataStore(name = "ggd_agent_prefs")

data class AgentSettings(
    val confirmSensitiveActions: Boolean = true,
    val floatingAssistantVisible: Boolean = true,
    val redactSensitiveFields: Boolean = true,
    val autoInspectOnStart: Boolean = true,
    val deviceProfile: String = "Samsung Galaxy A16 (One UI)"
)

/**
 * Persists user-facing preferences locally using Jetpack DataStore.
 */
class SettingsPreferences(private val context: Context) {

    val settings: Flow<AgentSettings> = context.ggdDataStore.data.map { prefs ->
        AgentSettings(
            confirmSensitiveActions = prefs[KEY_CONFIRM_SENSITIVE] ?: true,
            floatingAssistantVisible = prefs[KEY_FLOATING_VISIBLE] ?: true,
            redactSensitiveFields = prefs[KEY_REDACT_SENSITIVE] ?: true,
            autoInspectOnStart = prefs[KEY_AUTO_INSPECT] ?: true,
            deviceProfile = prefs[KEY_DEVICE_PROFILE] ?: "Samsung Galaxy A16 (One UI)"
        )
    }

    suspend fun setConfirmSensitiveActions(enabled: Boolean) {
        context.ggdDataStore.edit { it[KEY_CONFIRM_SENSITIVE] = enabled }
    }

    suspend fun setFloatingAssistantVisible(visible: Boolean) {
        context.ggdDataStore.edit { it[KEY_FLOATING_VISIBLE] = visible }
    }

    suspend fun setRedactSensitiveFields(enabled: Boolean) {
        context.ggdDataStore.edit { it[KEY_REDACT_SENSITIVE] = enabled }
    }

    suspend fun setAutoInspectOnStart(enabled: Boolean) {
        context.ggdDataStore.edit { it[KEY_AUTO_INSPECT] = enabled }
    }

    suspend fun setDeviceProfile(profile: String) {
        context.ggdDataStore.edit { it[KEY_DEVICE_PROFILE] = profile }
    }

    companion object {
        private val KEY_CONFIRM_SENSITIVE = booleanPreferencesKey("confirm_sensitive_actions")
        private val KEY_FLOATING_VISIBLE = booleanPreferencesKey("floating_assistant_visible")
        private val KEY_REDACT_SENSITIVE = booleanPreferencesKey("redact_sensitive_fields")
        private val KEY_AUTO_INSPECT = booleanPreferencesKey("auto_inspect_on_start")
        private val KEY_DEVICE_PROFILE = stringPreferencesKey("device_profile")
    }
}
