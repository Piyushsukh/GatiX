package com.example.GatiX.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.components.StatusChip
import com.gatix.presentation.components.TrainStatus
import com.gatix.presentation.theme.StatusGreen

@Composable
fun LiveJourneyCard() {

    GatiXCard {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "12951 Rajdhani Express",
                style = MaterialTheme.typography.titleMedium
            )

            StatusChip(TrainStatus.LIVE)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("16:55")
                Text("New Delhi")
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Column(horizontalAlignment = Alignment.End) {
                Text("08:35")
                Text("Mumbai Central")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Running on time",
            color = StatusGreen
        )
    }
}