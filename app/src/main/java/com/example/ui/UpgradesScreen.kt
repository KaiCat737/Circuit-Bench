package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserWorkshop
import com.example.game.GameCatalog
import com.example.game.UpgradeCategory
import com.example.game.UpgradeDefinition
import com.example.ui.theme.BenchOutline
import com.example.ui.theme.BenchSurface
import com.example.ui.theme.BenchSurfaceElevated
import com.example.ui.theme.InkOnAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PcbEmerald
import com.example.ui.theme.ScopeCyan
import com.example.ui.theme.SolderAmber

@Composable
fun UpgradesScreen(
    workshop: UserWorkshop,
    onBuyUpgrade: (UpgradeDefinition) -> Unit
) {
    val grouped = UpgradeCategory.entries.map { cat ->
        cat to GameCatalog.upgrades.filter { it.category == cat }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Workshop Upgrades",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Invest repair profits into pro tools and faster benches.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Surface(
                    color = SolderAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$${workshop.cash}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SolderAmber,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        grouped.forEach { (category, list) ->
            item(key = "cat_${category.name}") {
                Text(
                    text = category.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ScopeCyan,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(list, key = { it.id }) { upgrade ->
                val level = workshop.upgradeLevel(upgrade.id)
                val cost = upgrade.costForNextLevel(level)
                val maxed = cost == null
                val canAfford = cost != null && workshop.cash >= cost

                Surface(
                    color = BenchSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (maxed) PcbEmerald.copy(alpha = 0.45f) else BenchOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        (if (maxed) PcbEmerald else SolderAmber).copy(alpha = 0.14f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = upgradeIcon(upgrade.id),
                                    contentDescription = upgrade.name,
                                    tint = if (maxed) PcbEmerald else SolderAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = upgrade.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = upgrade.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        // Level pips + stat upgrade preview
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for (i in 1..5) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 18.dp, height = 6.dp)
                                            .background(
                                                color = when {
                                                    i <= level && maxed -> PcbEmerald
                                                    i <= level -> SolderAmber
                                                    else -> BenchSurfaceElevated
                                                },
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                    )
                                }
                            }
                            val currentStat = upgrade.statValuePerLevel.getOrElse(level - 1) { "" }
                            val nextStat = if (!maxed) upgrade.statValuePerLevel.getOrElse(level) { "" } else null
                            Text(
                                text = if (nextStat != null) "${upgrade.statLabel}: $currentStat → $nextStat"
                                else "${upgrade.statLabel}: $currentStat (MAX)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (maxed) PcbEmerald else ScopeCyan
                            )
                        }

                        Button(
                            onClick = { onBuyUpgrade(upgrade) },
                            enabled = canAfford && !maxed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SolderAmber,
                                contentColor = InkOnAccent,
                                disabledContainerColor = if (maxed) PcbEmerald.copy(alpha = 0.16f) else BenchSurfaceElevated,
                                disabledContentColor = if (maxed) PcbEmerald else InkSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upgrade_buy_${upgrade.id}")
                        ) {
                            Icon(
                                imageVector = if (maxed) Icons.Filled.CheckCircle else Icons.Filled.ArrowUpward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    maxed -> "MAXED OUT (LV 5)"
                                    canAfford -> "UPGRADE TO LV ${level + 1} · $$cost"
                                    else -> "NEED $$cost (LV ${level + 1})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

private fun upgradeIcon(id: String): ImageVector = when (id) {
    "driver" -> Icons.Filled.Build
    "solder" -> Icons.Filled.Whatshot
    "multimeter" -> Icons.Filled.ElectricBolt
    "cleaner" -> Icons.Filled.CleaningServices
    "mat" -> Icons.Filled.Memory
    "parts" -> Icons.Filled.Inventory2
    "qa_dock" -> Icons.Filled.Verified
    else -> Icons.Filled.Storefront
}
