package com.gatix.presentation.train_details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gatix.domain.model.Locomotive
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.components.GatiXCard
import com.gatix.presentation.theme.BrandBlue
import com.gatix.presentation.theme.StatusOrange

@Composable
fun LocomotiveCard(
    locomotive: Locomotive,
    modifier: Modifier = Modifier
) {
    GatiXCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = BrandBlue.copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = if (locomotive.isElectric) Icons.Default.ElectricBolt else Icons.Default.Train,
                        contentDescription = null,
                        tint = BrandBlue,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = locomotive.locoClass,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = locomotive.model,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DataSourceBadge(label = "CLASS SPECS")
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = locomotive.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        Surface(
            color = StatusOrange.copy(alpha = 0.12f),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Class Specification vs Actual Assigned Locomotive",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = StatusOrange
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (locomotive.actualLocoNumber != null) {
                        "Assigned unit: #${locomotive.actualLocoNumber} (${locomotive.homeShed ?: "shed unknown"})"
                    } else {
                        "Actual physical locomotive number: Unavailable in sample data (only typical class shown)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(8.dp))

        SpecRow("Manufacturer", locomotive.manufacturer)
        SpecRow("Traction", "${locomotive.tractionType.label} (${if (locomotive.isElectric) "Electric" else "Diesel"})")
        locomotive.horsepower?.let { SpecRow("Horsepower", "$it HP") }
        locomotive.ratedPowerKw?.let { SpecRow("Rated Power", "$it kW") }
        SpecRow("Max Permitted Speed", "${locomotive.maxPermittedSpeedKmh} km/h (class limit)")
        SpecRow("Gauge", locomotive.gauge)
        SpecRow("Axle Configuration", "${locomotive.axleConfiguration} (${locomotive.numberOfAxles} axles)")
        SpecRow("Tractive Effort", locomotive.tractiveEffort)

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Source: ${locomotive.specificationSource}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.55f)
        )
    }
}
