package com.example.ui.screens.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TransactionsUiState(
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val transactions: List<TransactionEntity> = emptyList(),
    val totalCount: Int = 0
)

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val txDao = db.transactionDao()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter = _selectedFilter

    val uiState: StateFlow<TransactionsUiState> = combine(
        txDao.getAllTransactions(),
        _searchQuery,
        _selectedFilter
    ) { allTx, query, filter ->
        val filtered = allTx.filter { tx ->
            val matchesFilter = when (filter) {
                "All" -> true
                "bKash" -> tx.provider.equals("bKash", ignoreCase = true)
                "Nagad" -> tx.provider.equals("Nagad", ignoreCase = true)
                "Rocket" -> tx.provider.equals("Rocket", ignoreCase = true)
                "Upay" -> tx.provider.equals("Upay", ignoreCase = true)
                "Approved" -> tx.status == "APPROVED"
                "Pending" -> tx.status == "PENDING_APPROVAL" || tx.status == "PENDING_SYNC"
                "Failed" -> tx.status == "FAILED"
                else -> true
            }

            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                val q = query.trim().lowercase()
                (tx.trxId?.lowercase()?.contains(q) == true) ||
                        (tx.counterpartyPhone?.lowercase()?.contains(q) == true) ||
                        (tx.rawMessage.lowercase().contains(q)) ||
                        (tx.provider.lowercase().contains(q)) ||
                        (tx.amount.toString().contains(q))
            }

            matchesFilter && matchesQuery
        }

        TransactionsUiState(
            searchQuery = query,
            selectedFilter = filter,
            transactions = filtered,
            totalCount = filtered.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionsUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: String) {
        _selectedFilter.value = filter
    }

    fun retryFailedTransaction(id: Long, syncBaselineBalance: Boolean = false) {
        viewModelScope.launch {
            com.example.domain.pipeline.SmsIngestPipeline.retryTransaction(
                context = getApplication(),
                transactionId = id,
                syncBaselineBalance = syncBaselineBalance
            )
        }
    }
}
