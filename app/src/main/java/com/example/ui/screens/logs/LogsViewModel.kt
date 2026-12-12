package com.example.ui.screens.logs

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.RawSmsLogEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class LogsUiState(
    val selectedLayer: String = "All",
    val logs: List<RawSmsLogEntity> = emptyList(),
    val totalCount: Int = 0,
    val isExporting: Boolean = false,
    val exportSuccessMessage: String? = null
)

class LogsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val rawDao = db.rawSmsLogDao()

    private val _selectedLayer = MutableStateFlow("All")
    val selectedLayer = _selectedLayer

    private val _exportMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LogsUiState> = combine(
        rawDao.getAllLogs(),
        _selectedLayer,
        _exportMessage
    ) { logs, layer, msg ->
        val filtered = if (layer == "All") {
            logs
        } else {
            logs.filter { it.sourceLayer.equals(layer, ignoreCase = true) }
        }

        LogsUiState(
            selectedLayer = layer,
            logs = filtered,
            totalCount = filtered.size,
            exportSuccessMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LogsUiState()
    )

    fun onLayerSelected(layer: String) {
        _selectedLayer.value = layer
    }

    fun clearOldLogs(days: Int = 90) {
        viewModelScope.launch {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
            val deleted = rawDao.deleteLogsOlderThan(cutoff)
            _exportMessage.value = "Cleaned $deleted logs older than $days days."
        }
    }

    fun exportLogsToCsv(context: Context) {
        viewModelScope.launch {
            try {
                val logs = rawDao.getAllLogsList()
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                val csvHeader = "ID,Sender,ReceivedAt,SourceLayer,MessageHash,RawBody\n"

                val csvContent = StringBuilder(csvHeader)
                for (log in logs) {
                    val dateStr = dateFormat.format(Date(log.receivedAt))
                    val escapedBody = "\"" + log.rawBody.replace("\"", "\"\"") + "\""
                    csvContent.append("${log.id},\"${log.sender}\",\"$dateStr\",\"${log.sourceLayer}\",\"${log.messageHash}\",$escapedBody\n")
                }

                val fileName = "sms_logs_${System.currentTimeMillis()}.csv"
                val file = File(context.cacheDir, fileName)
                file.writeText(csvContent.toString())

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_SUBJECT, "SMS Receiver Raw Logs")
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(sendIntent, "Export Raw SMS Logs CSV").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                _exportMessage.value = "Exported ${logs.size} log records to CSV"
            } catch (e: Exception) {
                _exportMessage.value = "Export failed: ${e.message}"
            }
        }
    }
}
