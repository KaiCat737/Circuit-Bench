package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserWorkshop
import com.example.game.GameCatalog
import com.example.game.ScenarioDefinition
import com.example.ui.theme.AlertCrimson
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
fun ScenariosScreen(
    workshop: UserWorkshop,
    onStartScenario: (ScenarioDefinition) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Workshop Scenarios",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Text(
                    text = "Special high-payout challenges testing phones, PCs, and consoles under pressure.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }

        items(GameCatalog.scenarios, key = { it.id }) { scenario ->
            val unlocked = workshop.day >= scenario.unlockDay.toLong()
            val completed = scenario.id in workshop.completedScenarios
            val diffColor = when (scenario.difficulty) {
                1 -> PcbEmerald
                2 -> SolderAmber
                else -> AlertCrimson
            }

            Surface(
                color = BenchSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        completed -> PcbEmerald.copy(alpha = 0.5f)
                        unlocked -> BenchOutline
                        else -> BenchOutline.copy(alpha = 0.4f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = diffColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = scenario.difficultyLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = diffColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${scenario.payoutMultiplier}x Pay · ${scenario.ticketCount} Jobs",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolderAmber
                            )
                        }
                        if (completed) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = PcbEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = scenario.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unlocked) InkPrimary else InkSecondary
                    )
                    Text(
                        text = scenario.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    // Category chips
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        scenario.categories.forEach { cat ->
                            val (icon, tint) = deviceVisuals(cat)
                            Surface(
                                color = tint.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tint
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onStartScenario(scenario) },
                        enabled = unlocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (completed) ScopeCyan else SolderAmber,
                            contentColor = InkOnAccent,
                            disabledContainerColor = BenchSurfaceElevated,
                            disabledContentColor = InkSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scenario_start_${scenario.id}")
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                !unlocked -> "UNLOCKS DAY ${scenario.unlockDay}"
                                completed -> "REPLAY SCENARIO"
                                else -> "PLAY SCENARIO"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
