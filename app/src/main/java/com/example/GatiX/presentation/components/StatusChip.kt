package com.gatix.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gatix.domain.model.DataSourceStatus
import com.gatix.domain.model.TrainRunningState
import com.gatix.presentation.theme.AssistantColor
import com.gatix.presentation.theme.StatusBlue
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange
import com.gatix.presentation.theme.StatusRed

enum class TrainStatus {
    ON_TIME,
    DELAYED,
    CANCELLED,
    LIVE,
    ESTIMATED;

    companion object {
        fun from(state: TrainRunningState): TrainStatus = when (state) {
            TrainRunningState.ON_TIME -> ON_TIME
            TrainRunningState.DELAYED -> DELAYED
            TrainRunningState.CANCELLED -> CANCELLED
            TrainRunningState.LIVE -> LIVE
            TrainRunningState.ESTIMATED -> ESTIMATED
        }
    }
}

@Composable
fun StatusChip(
    status: TrainStatus,
    modifier: Modifier = Modifier,
    overrideLabel: String? = null
) {
    val (defaultLabel, color) = when (status) {
        TrainStatus.ON_TIME -> "On Time" to StatusGreen
        TrainStatus.DELAYED -> "Delayed" to StatusOrange
        TrainStatus.CANCELLED -> "Cancelled" to StatusRed
        TrainStatus.LIVE -> "Live" to StatusBlue
        TrainStatus.ESTIMATED -> "Estimated" to AssistantColor
    }

    Text(
        text = overrideLabel ?: defaultLabel,
        modifier = modifier
            .background(
                color = color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun DataSourceBadge(
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = StatusOrange
) {
    Text(
        text = label,
        modifier = modifier
            .border(
                width = 1.dp,
                color = tint.copy(alpha = 0.45f),
                shape = RoundedCornerShape(6.dp)
            )
            .background(
                color = tint.copy(alpha = 0.12f),
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 7.dp, vertical = 2.dp),
        color = tint,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun DataSourceBadge(
    status: DataSourceStatus,
    modifier: Modifier = Modifier
) {
    val tint = when (status) {
        DataSourceStatus.LIVE -> StatusGreen
        DataSourceStatus.SIMULATED -> StatusBlue
        DataSourceStatus.SAMPLE_DATA -> StatusOrange
        DataSourceStatus.ESTIMATED -> AssistantColor
        DataSourceStatus.UNAVAILABLE -> StatusRed
    }
    DataSourceBadge(
        label = status.badgeLabel,
        modifier = modifier,
        tint = tint
    )
}
