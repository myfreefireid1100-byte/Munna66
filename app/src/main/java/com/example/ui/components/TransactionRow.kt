package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.domain.model.TransactionDirection
import com.example.ui.theme.AppColors
import com.example.ui.theme.BkashGradient
import com.example.ui.theme.MonospaceTrxStyle
import com.example.ui.theme.NagadGradient
import com.example.ui.theme.RocketGradient
import com.example.ui.theme.UnknownGradient

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended
    val shape = RoundedCornerShape(16.dp)

    val (brandGradient, initials) = when (transaction.provider.lowercase()) {
        "bkash" -> BkashGradient to "BK"
        "nagad" -> NagadGradient to "NG"
        "rocket" -> RocketGradient to "RK"
        else -> UnknownGradient to (transaction.provider.take(2).uppercase().ifBlank { "TX" })
    }

    val isCredit = transaction.direction == TransactionDirection.CREDIT.name
    val amountPrefix = if (isCredit) "+" else "−"
    val amountColor = if (isCredit) extended.emerald else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .testTag("transaction_row_${transaction.id}")
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.03f))
            .background(color = MaterialTheme.colorScheme.surface, shape = shape)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline, shape = shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 38dp rounded square provider logo
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(brush = brandGradient, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle Column: Provider Name + Status Pill inline, TrxID below
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = transaction.provider,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusPill(status = transaction.status)
                }

                Spacer(modifier = Modifier.height(3.dp))

                val idText = if (!transaction.trxId.isNullOrBlank()) {
                    "TrxID: ${transaction.trxId}"
                } else if (!transaction.counterpartyPhone.isNullOrBlank()) {
                    "From: ${transaction.counterpartyPhone}"
                } else {
                    transaction.subType.replace("_", " ")
                }

                Text(
                    text = idText,
                    style = MonospaceTrxStyle,
                    color = extended.onSurfaceFaint
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Column: Amount + Time
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$amountPrefix Tk ${formatCurrency(transaction.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = amountColor
                    ),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = formatTimeAgo(transaction.receivedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.onSurfaceFaint,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val mins = diff / 60000L
    val hours = mins / 60L
    val days = hours / 24L

    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> java.text.SimpleDateFormat("dd MMM", java.util.Locale.US).format(java.util.Date(timestamp))
    }
}
