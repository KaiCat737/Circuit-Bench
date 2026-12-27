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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepairRecord
import com.example.data.UiState
import com.example.data.UserWorkshop
import com.example.game.DeviceCategory
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BenchCanvas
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
fun ShopLogScreen(
    workshop: UserWorkshop,
    historyState: UiState<List<RepairRecord>>,
    onRenameShop: (String) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var draftName by remember(workshop.shopName) { mutableStateOf(workshop.shopName) }

    val perfectRate = if (workshop.totalRepaired > 0L) {
        ((workshop.perfectCount.toDouble() / workshop.totalRepaired.toDouble()) * 100.0).toInt()
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = BenchSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BenchOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = workshop.shopName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = InkPrimary
                            )
                            Text(
                                text = "Workshop Level ${workshop.workshopLevel()} · Day ${workshop.day}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                draftName = workshop.shopName
                                showRenameDialog = true
                            },
                            modifier = Modifier.testTag("rename_shop_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Rename shop", tint = SolderAmber)
                        }
                    }

                    // XP bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("EXPERIENCE", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text("${workshop.xpInCurrentLevel()} / 250 XP", style = MaterialTheme.typography.labelSmall, color = ScopeCyan)
                        }
                        LinearProgressIndicator(
                            progress = { workshop.xpInCurrentLevel() / 250f },
                            color = ScopeCyan,
                            trackColor = BenchCanvas,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatTile("Rating", "%.1f".format(workshop.reputation), SolderAmber, Modifier.weight(1f))
                        StatTile("Repaired", "${workshop.totalRepaired}", PcbEmerald, Modifier.weight(1f))
                        StatTile("Perfect", "$perfectRate%", ScopeCyan, Modifier.weight(1f))
                    }
                }
            }
        }

        // Settings Card
        item {
            Surface(
                color = BenchSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BenchOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.haptics_label), style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                        Text("Vibrate on screw pops, solder melts & QA locks", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    Switch(
                        checked = workshop.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        modifier = Modifier.testTag("haptics_switch")
                    )
                }
            }
        }

        item {
            Text(
                text = "COMPLETED REPAIR LOG",
                style = MaterialTheme.typography.labelMedium,
                color = ScopeCyan,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        when (historyState) {
            is UiState.Loading -> {
                item {
                    Surface(
                        color = BenchSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Syncing repair history...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = historyState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                if (historyState.data.isEmpty()) {
                    item {
                        Surface(
                            color = BenchSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BenchOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Build, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(28.dp))
                                Text(stringResource(R.string.empty_history_title), style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                Text(stringResource(R.string.empty_history_body), style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                    }
                } else {
                    items(historyState.data, key = { it.id }) { rec ->
                        val cat = enumValues<DeviceCategory>().firstOrNull { it.code == rec.deviceType }
                            ?: DeviceCategory.PHONE
                        val (icon, tint) = deviceVisuals(cat)
                        Surface(
                            color = BenchSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BenchOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(tint.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = cat.label, tint = tint, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rec.deviceName, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                        if (rec.perfect) {
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Icon(Icons.Filled.Star, contentDescription = "Perfect", tint = SolderAmber, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(
                                        text = "${rec.scenarioName} · QA ${rec.qualityScore}% · ${rec.durationSec}s",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Text(
                                    text = "+$${rec.payout}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PcbEmerald
                                )
                                IconButton(
                                    onClick = { onDeleteEntry(rec.id) },
                                    modifier = Modifier.testTag("delete_log_${rec.id}")
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete log entry", tint = InkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out), color = AlertCrimson)
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = BenchSurface,
            title = { Text(stringResource(R.string.rename_shop), color = InkPrimary) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(30) },
                    label = { Text("Workshop name") },
                    singleLine = true,
                    modifier = Modifier.testTag("rename_shop_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameShop(draftName)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolderAmber, contentColor = InkOnAccent)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BenchSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}
