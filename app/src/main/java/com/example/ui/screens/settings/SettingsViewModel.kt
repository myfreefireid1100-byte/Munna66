package com.example.ui.screens.settings

import android.app.Application
import android.content.Context
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.WebhookApi
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppPreferences
import com.example.data.worker.StatusSyncWorker
import com.example.service.ServiceController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class SettingsUiState(
    val webhookUrl: String = "",
    val secretKey: String = "",
    val deviceId: String = "",
    val forwardDebits: Boolean = false,
    val autoStartOnBoot: Boolean = true,
    val isBatteryOptimized: Boolean = false,
    val isXiaomiDevice: Boolean = com.example.util.OemBatteryHelper.isXiaomiDevice(),
    val deviceBrandName: String = com.example.util.OemBatteryHelper.getDeviceDisplayName(),
    val isTestingConnection: Boolean = false,
    val connectionTestResult: String? = null,
    val themeMode: String = "SYSTEM",
    val isCheckBalanceActive: Boolean = true,
    val isStrictBalanceReject: Boolean = true,
    val lastBalBkash: Double? = null,
    val lastBalNagad: Double? = null,
    val lastBalRocket: Double? = null,
    val lastBalUpay: Double? = null
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val db = AppDatabase.getInstance(application)

    private val _isBatteryOptimized = MutableStateFlow(false)
    private val _isTesting = MutableStateFlow(false)
    private val _testResult = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<SettingsUiState> = combine(
        listOf(
            prefs.webhookUrl,
            prefs.secretKey,
            prefs.deviceId,
            prefs.forwardDebits,
            prefs.autoStartOnBoot,
            prefs.themeMode,
            prefs.isCheckBalanceActive,
            prefs.isStrictBalanceReject,
            prefs.lastBalBkash,
            prefs.lastBalNagad,
            prefs.lastBalRocket,
            prefs.lastBalUpay,
            _isBatteryOptimized,
            _isTesting,
            _testResult
        )
    ) { args ->
        SettingsUiState(
            webhookUrl = args[0] as String,
            secretKey = args[1] as String,
            deviceId = args[2] as String,
            forwardDebits = args[3] as Boolean,
            autoStartOnBoot = args[4] as Boolean,
            themeMode = args[5] as String,
            isCheckBalanceActive = args[6] as Boolean,
            isStrictBalanceReject = args[7] as Boolean,
            lastBalBkash = args[8] as Double?,
            lastBalNagad = args[9] as Double?,
            lastBalRocket = args[10] as Double?,
            lastBalUpay = args[11] as Double?,
            isBatteryOptimized = args[12] as Boolean,
            isTestingConnection = args[13] as Boolean,
            connectionTestResult = args[14] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    init {
        checkBatteryOptimization()
    }

    fun checkBatteryOptimization() {
        val pm = getApplication<Application>().getSystemService(Context.POWER_SERVICE) as? PowerManager
        val packageName = getApplication<Application>().packageName
        val isIgnoring = pm?.isIgnoringBatteryOptimizations(packageName) ?: true
        _isBatteryOptimized.value = !isIgnoring
    }

    fun updateWebhookUrl(url: String) {
        viewModelScope.launch { prefs.setWebhookUrl(url) }
    }

    fun updateSecretKey(key: String) {
        viewModelScope.launch { prefs.setSecretKey(key) }
    }

    fun updateDeviceId(id: String) {
        viewModelScope.launch { prefs.setDeviceId(id) }
    }

    fun generateNewDeviceId() {
        val newId = "dev_${UUID.randomUUID().toString().take(8)}"
        viewModelScope.launch { prefs.setDeviceId(newId) }
    }

    fun toggleForwardDebits(enabled: Boolean) {
        viewModelScope.launch { prefs.setForwardDebits(enabled) }
    }

    fun toggleAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoStartOnBoot(enabled) }
    }

    fun toggleCheckBalance(enabled: Boolean) {
        viewModelScope.launch { prefs.setCheckBalanceActive(enabled) }
    }

    fun toggleStrictBalance(enabled: Boolean) {
        viewModelScope.launch { prefs.setStrictBalanceReject(enabled) }
    }

    fun resetAllRecordedBalances() {
        viewModelScope.launch {
            prefs.resetAllBalances()
            _testResult.value = "Recorded baseline balances reset. Next SMS will re-calibrate."
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun testWebhookConnection() {
        viewModelScope.launch {
            _isTesting.value = true
            _testResult.value = null

            val url = prefs.getWebhookUrlSync()
            val secret = prefs.getSecretKeySync()
            val devId = prefs.getDeviceIdSync()

            if (url.isBlank() || url.contains("example.com")) {
                _isTesting.value = false
                _testResult.value = "⚠️ Please set a valid real webhook endpoint URL first."
                return@launch
            }

            try {
                val api = WebhookApi.create()
                val response = api.testConnection(
                    fullUrl = url,
                    authorization = "Bearer $secret",
                    deviceId = devId
                )
                _isTesting.value = false
                if (response.isSuccessful || response.code() in 200..404) {
                    _testResult.value = "✅ Connected to endpoint (HTTP ${response.code()})"
                } else {
                    _testResult.value = "❌ Server error HTTP ${response.code()}: ${response.message()}"
                }
            } catch (e: Exception) {
                _isTesting.value = false
                _testResult.value = "❌ Connection failed: ${e.message}"
            }
        }
    }

    fun retryAllFailed() {
        viewModelScope.launch {
            val count = db.transactionDao().resetFailedTransactions()
            _testResult.value = "Queued $count failed transactions for retry."
        }
    }

    fun syncStatusesNow() {
        viewModelScope.launch {
            StatusSyncWorker.schedule(getApplication())
            _testResult.value = "Status sync job enqueued."
        }
    }

    fun restartServices() {
        viewModelScope.launch {
            ServiceController.stop(getApplication())
            ServiceController.start(getApplication())
            _testResult.value = "Restarted all 3 capture layers."
        }
    }
}
