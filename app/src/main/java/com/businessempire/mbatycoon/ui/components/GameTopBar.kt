package com.businessempire.mbatycoon.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.businessempire.mbatycoon.game.engine.Season
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

@Composable
fun GameTopBar(
    gameDate: LocalDateTime,
    companyName: String,
    cashBalance: BigDecimal,
    season: Season
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date and Season
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = getSeasonIcon(season),
                        contentDescription = season.name,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = formatGameDate(gameDate),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // Cash Balance
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = "Cash",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = formatCurrency(cashBalance),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = companyName,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun getSeasonIcon(season: Season) = when (season) {
    Season.SPRING -> Icons.Default.Nature
    Season.SUMMER -> Icons.Default.WbSunny
    Season.FALL -> Icons.Default.Eco
    Season.WINTER -> Icons.Default.AcUnit
}

private fun formatGameDate(date: LocalDateTime): String {
    return "${date.month.name} ${date.dayOfMonth}, ${date.year}"
}

private fun formatCurrency(amount: BigDecimal): String {
    return "$${amount.toString()}"
}