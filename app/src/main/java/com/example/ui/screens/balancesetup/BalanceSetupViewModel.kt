package com.example.ui.screens.balancesetup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AppPreferences
import com.example.domain.model.Provider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BalanceSetupUiState(
    val bkashBalance: Double? = null,
    val nagadBalance: Double? = null,
    val rocketBalance: Double? = null,
    val upayBalance: Double? = null,
    val isCheckBalanceActive: Boolean = true,
    val statusMessage: String? = null
)

class BalanceSetupViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val _statusMessage = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<BalanceSetupUiState> = combine(
        listOf(
            prefs.lastBalBkash,
            prefs.lastBalNagad,
            prefs.lastBalRocket,
            prefs.lastBalUpay,
            prefs.isCheckBalanceActive,
            _statusMessage
        )
    ) { args ->
        BalanceSetupUiState(
            bkashBalance = args[0] as Double?,
            nagadBalance = args[1] as Double?,
            rocketBalance = args[2] as Double?,
            upayBalance = args[3] as Double?,
            isCheckBalanceActive = args[4] as Boolean,
            statusMessage = args[5] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BalanceSetupUiState()
    )

    fun saveBalance(provider: Provider, rawInput: String) {
        val cleaned = rawInput.trim().replace(",", "")
        val parsed = cleaned.toDoubleOrNull()
        if (parsed == null || parsed < 0.0) {
            _statusMessage.value = "Enter a valid ${provider.displayName} balance amount"
            return
        }

        viewModelScope.launch {
            prefs.setLastBalance(provider, parsed)
            _statusMessage.value = "${provider.displayName} baseline balance updated to ৳${String.format(java.util.Locale.US, "%.2f", parsed)}"
        }
    }

    fun clearBalance(provider: Provider) {
        viewModelScope.launch {
            prefs.resetBalance(provider)
            _statusMessage.value = "${provider.displayName} baseline cleared (will calibrate on next SMS)"
        }
    }

    fun toggleCheckBalance(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setCheckBalanceActive(enabled)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
