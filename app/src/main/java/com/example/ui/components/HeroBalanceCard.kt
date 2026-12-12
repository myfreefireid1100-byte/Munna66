package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EyebrowStyle
import com.example.ui.theme.HeroBalanceGradient

@Composable
fun HeroBalanceCard(
    allTimeBalance: Double,
    todayBalance: Double,
    weekBalance: Double,
    transactionCount: Int,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .testTag("hero_balance_card")
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(0xFF4F46E5).copy(alpha = 0.35f),
                spotColor = Color(0xFF4338CA).copy(alpha = 0.45f)
            )
            .background(brush = HeroBalanceGradient, shape = shape)
            .padding(20.dp)
    ) {
        Column {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "APPROVED BALANCE",
                    style = EyebrowStyle,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Box(
                    modifier = Modifier
                        .background(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "All time",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Big Amount: 30sp bold
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Tk ",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 3.dp)
                )
                Text(
                    text = formatCurrency(allTimeBalance),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom mini-stats separated by translucent top border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .background(color = Color.White.copy(alpha = 0.08f), shape = RoundedCornerShape(10.dp))
                    .padding(vertical = 12.dp, horizontal = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStatItem(
                        label = "Today",
                        value = "Tk ${formatCompact(todayBalance)}"
                    )
                    MiniStatItem(
                        label = "This week",
                        value = "Tk ${formatCompact(weekBalance)}"
                    )
                    MiniStatItem(
                        label = "Total SMS",
                        value = "$transactionCount"
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatItem(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label.uppercase(),
            style = EyebrowStyle.copy(fontSize = 10.5.sp),
            color = Color.White.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

fun formatCurrency(amount: Double): String {
    return java.text.DecimalFormat("#,##0.00").format(amount)
}

fun formatCompact(amount: Double): String {
    return if (amount >= 1000) {
        java.text.DecimalFormat("#,##0").format(amount)
    } else {
        java.text.DecimalFormat("#,##0.00").format(amount)
    }
}
