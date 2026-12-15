package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sms_receiver_prefs")

class AppPreferences(private val context: Context) {

    companion object {
        val KEY_LISTENER_ACTIVE = booleanPreferencesKey("key_listener_active")
        val KEY_WEBHOOK_URL = stringPreferencesKey("key_webhook_url")
        val KEY_SECRET_KEY = stringPreferencesKey("key_secret_key")
        val KEY_DEVICE_ID = stringPreferencesKey("key_device_id")
        val KEY_FORWARD_DEBITS = booleanPreferencesKey("key_forward_debits")
        val KEY_THEME_MODE = stringPreferencesKey("key_theme_mode")
        val KEY_LAST_SYNC_TIME = longPreferencesKey("key_last_sync_time")
        val KEY_AUTO_START_BOOT = booleanPreferencesKey("key_auto_start_boot")
        val KEY_CHECK_BALANCE = booleanPreferencesKey("key_check_balance")
        val KEY_STRICT_BALANCE_REJECT = booleanPreferencesKey("key_strict_balance_reject")
        val KEY_LAST_BAL_BKASH = stringPreferencesKey("key_last_bal_bkash")
        val KEY_LAST_BAL_NAGAD = stringPreferencesKey("key_last_bal_nagad")
        val KEY_LAST_BAL_ROCKET = stringPreferencesKey("key_last_bal_rocket")
        val KEY_LAST_BAL_UPAY = stringPreferencesKey("key_last_bal_upay")
        val KEY_OEM_AUTOSTART_CONFIRMED = booleanPreferencesKey("key_oem_autostart_confirmed")
    }

    val isOemAutostartConfirmed: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_OEM_AUTOSTART_CONFIRMED] ?: false
    }

    val isCheckBalanceActive: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_CHECK_BALANCE] ?: true
    }

    val isStrictBalanceReject: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_STRICT_BALANCE_REJECT] ?: true
    }

    val lastBalBkash: Flow<Double?> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_BAL_BKASH]?.toDoubleOrNull()
    }

    val lastBalNagad: Flow<Double?> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_BAL_NAGAD]?.toDoubleOrNull()
    }

    val lastBalRocket: Flow<Double?> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_BAL_ROCKET]?.toDoubleOrNull()
    }

    val lastBalUpay: Flow<Double?> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_BAL_UPAY]?.toDoubleOrNull()
    }

    val isListenerActive: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_LISTENER_ACTIVE] ?: true
    }

    val webhookUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_WEBHOOK_URL] ?: "https://api.example.com/webhook"
    }

    val secretKey: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECRET_KEY] ?: "sk_live_smsreceiver_default"
    }

    val deviceId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DEVICE_ID] ?: "dev_${UUID.randomUUID().toString().take(8)}"
    }

    val forwardDebits: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_FORWARD_DEBITS] ?: false
    }

    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: "LIGHT"
    }

    val lastSyncTime: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_SYNC_TIME] ?: 0L
    }

    val autoStartOnBoot: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_START_BOOT] ?: true
    }

    suspend fun setOemAutostartConfirmed(confirmed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_OEM_AUTOSTART_CONFIRMED] = confirmed
        }
    }

    suspend fun setListenerActive(active: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LISTENER_ACTIVE] = active
        }
    }

    suspend fun setWebhookUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WEBHOOK_URL] = url
        }
    }

    suspend fun setSecretKey(key: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SECRET_KEY] = key
        }
    }

    suspend fun setDeviceId(id: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEVICE_ID] = id
        }
    }

    suspend fun setForwardDebits(forward: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FORWARD_DEBITS] = forward
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    suspend fun setLastSyncTime(timeMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_SYNC_TIME] = timeMillis
        }
    }

    suspend fun setAutoStartOnBoot(autoStart: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_START_BOOT] = autoStart
        }
    }

    suspend fun getIsListenerActiveSync(): Boolean {
        return context.dataStore.data.first()[KEY_LISTENER_ACTIVE] ?: true
    }

    suspend fun getDeviceIdSync(): String {
        val existing = context.dataStore.data.first()[KEY_DEVICE_ID]
        if (existing != null) return existing
        val newId = "dev_${UUID.randomUUID().toString().take(8)}"
        setDeviceId(newId)
        return newId
    }

    suspend fun getWebhookUrlSync(): String {
        return context.dataStore.data.first()[KEY_WEBHOOK_URL] ?: "https://api.example.com/webhook"
    }

    suspend fun getSecretKeySync(): String {
        return context.dataStore.data.first()[KEY_SECRET_KEY] ?: "sk_live_smsreceiver_default"
    }

    suspend fun getForwardDebitsSync(): Boolean {
        return context.dataStore.data.first()[KEY_FORWARD_DEBITS] ?: false
    }

    suspend fun setCheckBalanceActive(active: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CHECK_BALANCE] = active
        }
    }

    suspend fun setStrictBalanceReject(strict: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_STRICT_BALANCE_REJECT] = strict
        }
    }

    suspend fun getCheckBalanceSync(): Boolean {
        return context.dataStore.data.first()[KEY_CHECK_BALANCE] ?: true
    }

    suspend fun getStrictBalanceRejectSync(): Boolean {
        return context.dataStore.data.first()[KEY_STRICT_BALANCE_REJECT] ?: true
    }

    suspend fun getLastBalance(provider: com.example.domain.model.Provider): Double? {
        val key = when (provider) {
            com.example.domain.model.Provider.BKASH -> KEY_LAST_BAL_BKASH
            com.example.domain.model.Provider.NAGAD -> KEY_LAST_BAL_NAGAD
            com.example.domain.model.Provider.ROCKET -> KEY_LAST_BAL_ROCKET
            com.example.domain.model.Provider.UPAY -> KEY_LAST_BAL_UPAY
            else -> null
        } ?: return null
        return context.dataStore.data.first()[key]?.toDoubleOrNull()
    }

    suspend fun setLastBalance(provider: com.example.domain.model.Provider, balance: Double) {
        val key = when (provider) {
            com.example.domain.model.Provider.BKASH -> KEY_LAST_BAL_BKASH
            com.example.domain.model.Provider.NAGAD -> KEY_LAST_BAL_NAGAD
            com.example.domain.model.Provider.ROCKET -> KEY_LAST_BAL_ROCKET
            com.example.domain.model.Provider.UPAY -> KEY_LAST_BAL_UPAY
            else -> null
        } ?: return
        context.dataStore.edit { prefs ->
            prefs[key] = String.format(java.util.Locale.US, "%.2f", balance)
        }
    }

    suspend fun resetBalance(provider: com.example.domain.model.Provider) {
        val key = when (provider) {
            com.example.domain.model.Provider.BKASH -> KEY_LAST_BAL_BKASH
            com.example.domain.model.Provider.NAGAD -> KEY_LAST_BAL_NAGAD
            com.example.domain.model.Provider.ROCKET -> KEY_LAST_BAL_ROCKET
            com.example.domain.model.Provider.UPAY -> KEY_LAST_BAL_UPAY
            else -> null
        } ?: return
        context.dataStore.edit { prefs ->
            prefs.remove(key)
        }
    }

    suspend fun resetAllBalances() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_LAST_BAL_BKASH)
            prefs.remove(KEY_LAST_BAL_NAGAD)
            prefs.remove(KEY_LAST_BAL_ROCKET)
            prefs.remove(KEY_LAST_BAL_UPAY)
        }
    }
}
