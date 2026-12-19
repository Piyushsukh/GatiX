package com.gatix.presentation.train_details.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gatix.domain.model.Coach
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.TrainComposition
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.theme.AssistantColor
import com.gatix.presentation.theme.BrandBlue
import com.gatix.presentation.theme.BrandPurple
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange

@Composable
fun CoachCompositionSection(
    composition: TrainComposition,
    modifier: Modifier = Modifier
) {
    var selectedCoach by remember(composition.trainNumber) {
        mutableStateOf(composition.coaches.firstOrNull())
    }

    GatiXCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Train Formation (${composition.coaches.size} units)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Engine position: ${composition.locomotivePosition}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DataSourceBadge(label = "ILLUSTRATIVE")
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Tap any coach to inspect position & details",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(composition.coaches, key = { "${it.sequencePosition}_${it.coachId}" }) { coach ->
                val isSelected = selectedCoach?.sequencePosition == coach.sequencePosition
                val accent = coachColor(coach.coachType)
                Column(
                    modifier = Modifier
                        .width(62.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) accent else accent.copy(alpha = 0.14f)
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else accent.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedCoach = coach }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (coach.coachType == CoachType.LOCO) {
                        Icon(
                            imageVector = Icons.Default.Train,
                            contentDescription = "Locomotive",
                            tint = if (isSelected) Color.White else accent
                        )
                    } else {
                        Text(
                            text = coach.coachType.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White else accent
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = coach.coachId,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "#${coach.sequencePosition}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        selectedCoach?.let { coach ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${coach.coachId} — ${coach.coachType.displayName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .background(coachColor(coach.coachType).copy(alpha = 0.18f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Pos ${coach.sequencePosition} of ${composition.coaches.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = coachColor(coach.coachType),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = coach.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    coach.seatCapacity?.let { cap ->
                        Text(
                            text = "Typical sample capacity: $cap seats/berths",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (coach.isSpecialPurpose) {
                        Text(
                            text = "Special-purpose / non-passenger unit",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = composition.note,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun coachColor(type: CoachType): Color = when (type) {
    CoachType.LOCO -> StatusOrange
    CoachType.EOG, CoachType.SLR -> Color(0xFF6B7B99)
    CoachType.PC -> Color(0xFFE07A5F)
    CoachType.A1 -> BrandPurple
    CoachType.A2, CoachType.EC -> BrandBlue
    CoachType.A3, CoachType.E3, CoachType.CC -> StatusGreen
    CoachType.SL -> AssistantColor
    CoachType.GEN, CoachType.S2 -> Color(0xFF5D8AA8)
}
