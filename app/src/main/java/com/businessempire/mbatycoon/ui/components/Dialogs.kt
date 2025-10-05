package com.businessempire.mbatycoon.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun DecisionDialog(
    title: String,
    description: String,
    options: List<DecisionOption>,
    onDismiss: () -> Unit,
    onSelect: (DecisionOption) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title)
        },
        text = {
            Column {
                Text(
                    text = description,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                options.forEach { option ->
                    Card(
                        onClick = { onSelect(option) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Show impacts
                            Row(
                                modifier = Modifier.padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                option.impacts.forEach { impact ->
                                    AssistChip(
                                        onClick = { },
                                        label = {
                                            Text(
                                                text = impact.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = impact.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = impact.color
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

data class DecisionOption(val title: String, val description: String, val impacts: List<Impact>)
data class Impact(val label: String, val icon: ImageVector, val color: Color)