package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.TransactionStatus
import com.example.ui.theme.AppColors

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended

    val (bg, textColor) = when (status.uppercase()) {
        TransactionStatus.APPROVED.name -> extended.emeraldContainer to extended.emerald
        TransactionStatus.PENDING_APPROVAL.name, "PENDING" -> extended.amberContainer to extended.amber
        TransactionStatus.FAILED.name -> extended.roseContainer to extended.rose
        TransactionStatus.SENT.name -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    val displayLabel = when (status.uppercase()) {
        TransactionStatus.APPROVED.name -> "APPROVED"
        TransactionStatus.PENDING_APPROVAL.name, "PENDING" -> "PENDING"
        TransactionStatus.FAILED.name -> "FAILED"
        TransactionStatus.SENT.name -> "FORWARDED"
        TransactionStatus.PENDING_SYNC.name -> "SYNCING"
        else -> status.uppercase()
    }

    Box(
        modifier = modifier
            .testTag("status_pill_${status.lowercase()}")
            .background(color = bg, shape = RoundedCornerShape(percent = 50))
            .border(width = 0.5.dp, color = textColor.copy(alpha = 0.25f), shape = RoundedCornerShape(percent = 50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}
