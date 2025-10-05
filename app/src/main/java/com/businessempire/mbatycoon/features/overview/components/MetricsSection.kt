package com.businessempire.mbatycoon.features.overview.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.businessempire.mbatycoon.core.domain.models.GameSpeed

@Composable
fun MetricsSection(metrics: List<Metric>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Key Metrics",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(metrics) { metric ->
                MetricCard(metric)
            }
        }
    }
}

@Composable
fun MetricCard(metric: Metric) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = metric.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = metric.value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (metric.trend > 0) 
                    Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (metric.trend > 0) 
                    Color.Green else Color.Red
            )
            Text(
                text = "${if (metric.trend > 0) "+" else ""}${metric.trend}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (metric.trend > 0) 
                    Color.Green else Color.Red
            )
        }
    }
}
}

@Composable
fun TimeControlSection(
    isPaused: Boolean,
    gameSpeed: GameSpeed,
    onPauseToggle: () -> Unit,
    onSpeedChange: (GameSpeed) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        IconButton(onClick = onPauseToggle) {
            Icon(
                imageVector = if (isPaused)
                    Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (isPaused) "Play" else "Pause"
            )
        }
        GameSpeed.values().filter { it != GameSpeed.PAUSED }.forEach { speed ->
            FilledTonalButton(
                onClick = { onSpeedChange(speed) },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (gameSpeed == speed)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = when (speed) {
                        GameSpeed.NORMAL -> "1x"
                        GameSpeed.FAST -> "5x"
                        GameSpeed.VERY_FAST -> "10x"
                        else -> ""
                    }
                )
            }
        }
    }
}

data class Metric(val label: String, val value: String, val trend: Float)