package com.example.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.TransactionEntity
import com.example.ui.components.FilterChipRow
import com.example.ui.components.SearchBox
import com.example.ui.components.TransactionDetailDialog
import com.example.ui.components.TransactionRow
import com.example.ui.theme.AppColors

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val extended = AppColors.extended

    var selectedTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val filterOptions = listOf(
        "All",
        "bKash",
        "Nagad",
        "Rocket",
        "Upay",
        "Approved",
        "Pending",
        "Failed"
    )

    val windowSizeClass = com.example.ui.responsive.rememberWindowSizeClass()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = windowSizeClass.horizontalPadding)
            .testTag("transactions_screen")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Title Header
        Text(
            text = "Transactions",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${uiState.totalCount} transactions captured & indexed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search Box (Part A.5)
        SearchBox(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.onSearchQueryChange(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Chips (Part A.5)
        FilterChipRow(
            filters = filterOptions,
            selectedFilter = uiState.selectedFilter,
            onFilterSelected = { viewModel.onFilterChange(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Transactions list
        if (uiState.transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.searchQuery.isNotEmpty()) {
                        "No transactions matching '${uiState.searchQuery}'"
                    } else {
                        "No transactions under '${uiState.selectedFilter}'"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onSurfaceFaint,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.transactions, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        onClick = { selectedTransaction = tx }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    selectedTransaction?.let { tx ->
        TransactionDetailDialog(
            transaction = tx,
            onDismiss = { selectedTransaction = null },
            onRetryWebhook = { id, syncBaseline ->
                viewModel.retryFailedTransaction(id, syncBaseline)
            }
        )
    }
}
