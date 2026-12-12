package com.example.ui.screens.dashboard

import android.app.Application
import android.content.Context
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.TransactionEntity
import com.example.data.preferences.AppPreferences
import com.example.service.ServiceController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardUiState(
    val isListenerActive: Boolean = true,
    val lastSyncTime: Long = 0L,
    val isBatteryOptimized: Boolean = false,
    val isXiaomiDevice: Boolean = com.example.util.OemBatteryHelper.isXiaomiDevice(),
    val deviceBrandName: String = com.example.util.OemBatteryHelper.getDeviceDisplayName(),
    val isOemAutostartConfirmed: Boolean = false,
    val allTimeApprovedBalance: Double = 0.0,
    val todayApprovedBalance: Double = 0.0,
    val weekApprovedBalance: Double = 0.0,
    val totalTransactions: Int = 0,
    val smsSentCount: Int = 0,
    val smsFailedCount: Int = 0,
    val pendingBalanceAllTime: Double = 0.0,
    val pendingBalanceToday: Double = 0.0,
    val recentTransactions: List<TransactionEntity> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val txDao = db.transactionDao()
    private val prefs = AppPreferences(application)

    private val startOfDayMillis: Long
        get() {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

    private val startOfWeekMillis: Long
        get() {
            val cal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

    private val _isBatteryOptimized = MutableStateFlow(false)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<DashboardUiState> = combine(
        listOf(
            prefs.isListenerActive,
            prefs.lastSyncTime,
            _isBatteryOptimized,
            prefs.isOemAutostartConfirmed,
            txDao.getApprovedBalanceAllTime(),
            txDao.getApprovedBalanceToday(startOfDayMillis),
            txDao.getApprovedBalanceThisWeek(startOfWeekMillis),
            txDao.getTotalTransactionCount(),
            txDao.getSmsSentCount(),
            txDao.getSmsFailedCount(),
            txDao.getPendingBalanceAllTime(),
            txDao.getPendingBalanceToday(startOfDayMillis),
            txDao.getRecentTransactions(5)
        )
    ) { args ->
        DashboardUiState(
            isListenerActive = args[0] as Boolean,
            lastSyncTime = args[1] as Long,
            isBatteryOptimized = args[2] as Boolean,
            isOemAutostartConfirmed = args[3] as Boolean,
            allTimeApprovedBalance = args[4] as Double,
            todayApprovedBalance = args[5] as Double,
            weekApprovedBalance = args[6] as Double,
            totalTransactions = args[7] as Int,
            smsSentCount = args[8] as Int,
            smsFailedCount = args[9] as Int,
            pendingBalanceAllTime = args[10] as Double,
            pendingBalanceToday = args[11] as Double,
            recentTransactions = args[12] as List<TransactionEntity>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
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

    fun confirmOemAutostartSetup() {
        viewModelScope.launch {
            prefs.setOemAutostartConfirmed(true)
        }
    }

    fun toggleListener(enabled: Boolean) {
        ServiceController.setMasterListenerState(getApplication(), enabled)
    }

    fun retryFailedTransaction(id: Long) {
        viewModelScope.launch {
            // Trigger retry
            com.example.domain.pipeline.SmsIngestPipeline.enqueue(
                context = getApplication(),
                sender = "bKash",
                body = "",
                sourceLayer = com.example.domain.model.SourceLayer.MANUAL_TEST
            )
        }
    }
}
