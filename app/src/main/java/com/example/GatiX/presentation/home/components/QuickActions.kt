package com.gatix.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.gatix.presentation.theme.AssistantColor
import com.gatix.presentation.theme.BrandBlue
import com.gatix.presentation.theme.BrandPurple
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange

private data class QuickActionItem(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
fun QuickActions(
    onTrackClick: () -> Unit,
    onPnrClick: () -> Unit,
    onBookClick: () -> Unit,
    onMapClick: () -> Unit,
    onAiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = listOf(
        QuickActionItem("Track", Icons.Default.LocationOn, BrandBlue, onTrackClick),
        QuickActionItem("PNR", Icons.Default.ReceiptLong, StatusOrange, onPnrClick),
        QuickActionItem("Booking", Icons.Default.ConfirmationNumber, StatusGreen, onBookClick),
        QuickActionItem("Map", Icons.Default.Map, BrandPurple, onMapClick),
        QuickActionItem("GatiX AI", Icons.Default.AutoAwesome, AssistantColor, onAiClick)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        actions.forEach { action ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = action.onClick)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = action.tint.copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        modifier = Modifier.padding(13.dp),
                        tint = action.tint
                    )
                }
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
