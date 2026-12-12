package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppColors

@Composable
fun SyncStatusStrip(
    isActive: Boolean,
    lastSyncTimestamp: Long,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val (bgColor, borderColor, dotColor, textColor) = if (isActive) {
        listOf(
            extended.emeraldContainer,
            extended.emerald.copy(alpha = 0.25f),
            extended.emerald,
            extended.emerald
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.outline,
            extended.onSurfaceFaint,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    val syncText = if (isActive) {
        val now = System.currentTimeMillis()
        val minutesAgo = if (lastSyncTimestamp > 0) ((now - lastSyncTimestamp) / 60000L).coerceAtLeast(0) else 0
        if (minutesAgo <= 1) {
            "Listener active · sync live"
        } else {
            "Listener active · last sync ${minutesAgo}m ago"
        }
    } else {
        "Listener is OFF — no new SMS will be captured"
    }

    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .testTag("sync_status_strip")
            .fillMaxWidth()
            .background(color = bgColor, shape = shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dot
            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .scale(pulseScale)
                        .background(color = dotColor.copy(alpha = pulseAlpha), shape = CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color = dotColor, shape = CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = syncText,
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}
