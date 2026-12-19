
package com.gatix.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class TrainStatus {
    ON_TIME,
    DELAYED,
    CANCELLED,
    LIVE,
    ESTIMATED
}

@Composable
fun StatusChip(
    status: TrainStatus,
    modifier: Modifier = Modifier
) {
    val (label, color) = when (status) {
        TrainStatus.ON_TIME -> "On Time" to Color(0xFF22C982)
        TrainStatus.DELAYED -> "Delayed" to Color(0xFFFFA63D)
        TrainStatus.CANCELLED -> "Cancelled" to Color(0xFFFF5268)
        TrainStatus.LIVE -> "Live" to Color(0xFF429BFF)
        TrainStatus.ESTIMATED -> "Estimated" to Color(0xFF9861FF)
    }

    Text(
        text = label,
        modifier = modifier
            .background(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = color,
        style = MaterialTheme.typography.labelMedium
    )
}
