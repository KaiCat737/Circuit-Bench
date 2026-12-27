package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserWorkshop
import com.example.game.ActiveSessionState
import com.example.game.DeviceCategory
import com.example.game.GameCatalog
import com.example.game.RepairTicket
import com.example.game.ShiftSummary
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BenchCanvas
import com.example.ui.theme.BenchOutline
import com.example.ui.theme.BenchSurface
import com.example.ui.theme.BenchSurfaceElevated
import com.example.ui.theme.ComputerTint
import com.example.ui.theme.ConsoleTint
import com.example.ui.theme.InkOnAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PcbEmerald
import com.example.ui.theme.PhoneTint
import com.example.ui.theme.ScopeCyan
import com.example.ui.theme.SolderAmber

@Composable
fun BenchScreen(
    workshop: UserWorkshop,
    session: ActiveSessionState,
    onStartShift: () -> Unit,
    onOpenTicket: (String) -> Unit,
    onOpenScenarios: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onDismissSummary: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_workshop_hero_1798401489776)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (session.tickets.isEmpty()) {
                item {
                    // Hero desk banner card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BenchOutline),
                        color = BenchSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box {
                            AsyncImage(
                                model = R.drawable.img_workshop_hero_1798401489776,
                                contentDescription = "Repair bench",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Black.copy(alpha = 0.25f),
                                            0.6f to BenchSurface.copy(alpha = 0.85f),
                                            1.0f to BenchSurface
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = SolderAmber.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "SHIFT DAY ${workshop.day} READY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolderAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Open the Bench & Start Repairing",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (workshop.day <= 1L) "Phones & Laptops queued today · Consoles unlock Day 2"
                                    else "Phones, Laptops & Game Consoles queued with VIP tips",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onStartShift,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolderAmber,
                            contentColor = InkOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_shift_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START DAY ${workshop.day} SHIFT",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatCard(
                            label = "Workshop Lv",
                            value = "${workshop.workshopLevel()}",
                            accent = ScopeCyan,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Repaired",
                            value = "${workshop.totalRepaired}",
                            accent = PcbEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Best Shift",
                            value = "$${workshop.bestShiftCash}",
                            accent = SolderAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenScenarios,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BenchOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_scenarios_button")
                        ) {
                            Text("Scenarios (${GameCatalog.scenarios.size})", color = InkPrimary)
                        }
                        OutlinedButton(
                            onClick = onOpenUpgrades,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_upgrades_button")
                        ) {
                            Text("Tool Upgrades", color = SolderAmber)
                        }
                    }
                }
            } else {
                // Active Shift Queue Header
                item {
                    Surface(
                        color = BenchSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SolderAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${session.completedCount}/${session.tickets.size} tickets finished",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                Surface(
                                    color = PcbEmerald.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "+$${session.shiftEarned}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PcbEmerald,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            val prog = if (session.tickets.isNotEmpty()) {
                                session.completedCount.toFloat() / session.tickets.size.toFloat()
                            } else 0f
                            LinearProgressIndicator(
                                progress = { prog },
                                color = PcbEmerald,
                                trackColor = BenchCanvas,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                items(session.tickets, key = { it.id }) { ticket ->
                    TicketQueueCard(
                        ticket = ticket,
                        onOpen = { onOpenTicket(ticket.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        // End of Shift / Scenario Summary Dialog Overlay
        val summary = session.shiftSummary
        if (summary != null) {
            ShiftSummaryOverlay(summary = summary, onDismiss = onDismissSummary)
        }
    }
}

@Composable
private fun TicketQueueCard(
    ticket: RepairTicket,
    onOpen: () -> Unit
) {
    val (icon, tint) = deviceVisuals(ticket.category)
    val urgencyColor = when {
        ticket.completed -> PcbEmerald
        ticket.urgencyFraction > 0.5f -> PcbEmerald
        ticket.urgencyFraction > 0.25f -> SolderAmber
        else -> AlertCrimson
    }

    Surface(
        color = if (ticket.completed) BenchSurface.copy(alpha = 0.6f) else BenchSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            when {
                ticket.completed -> PcbEmerald.copy(alpha = 0.35f)
                ticket.vip -> SolderAmber.copy(alpha = 0.6f)
                else -> BenchOutline
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !ticket.completed, onClick = onOpen)
            .testTag("ticket_card_${ticket.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(tint.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (ticket.completed) Icons.Filled.CheckCircle else icon,
                        contentDescription = ticket.category.label,
                        tint = if (ticket.completed) PcbEmerald else tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = ticket.deviceName,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        if (ticket.vip && !ticket.completed) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = SolderAmber.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(5.dp)
                            ) {
                                Text(
                                    text = "VIP +35%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolderAmber,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${ticket.customerName} · ${ticket.symptom}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${ticket.basePayout}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (ticket.completed) PcbEmerald else SolderAmber
                    )
                    if (!ticket.completed) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Timer,
                                contentDescription = null,
                                tint = urgencyColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = formatTime(ticket.remainingTimeSec),
                                style = MaterialTheme.typography.labelSmall,
                                color = urgencyColor
                            )
                        }
                    } else {
                        Text(
                            text = "DELIVERED",
                            style = MaterialTheme.typography.labelSmall,
                            color = PcbEmerald
                        )
                    }
                }
            }

            if (!ticket.completed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step: ${ticket.currentStep.shortLabel} · ${ticket.faults.size} faults",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                    Surface(
                        color = SolderAmber,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Build,
                                contentDescription = null,
                                tint = InkOnAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (ticket.elapsedSec > 0) "RESUME" else "REPAIR",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkOnAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BenchSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BenchOutline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}

@Composable
private fun ShiftSummaryOverlay(
    summary: ShiftSummary,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BenchCanvas.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = BenchSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, SolderAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (i <= summary.stars) SolderAmber else BenchSurfaceElevated,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Text(
                    text = "${summary.title} Complete!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary
                )
                Text(
                    text = "${summary.completedCount}/${summary.totalTickets} devices delivered · Avg QA ${summary.avgQuality}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                Surface(
                    color = BenchSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EARNED", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text("$${summary.totalEarned}", style = MaterialTheme.typography.headlineSmall, color = SolderAmber)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("XP GAIN", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text("+${summary.totalXp}", style = MaterialTheme.typography.headlineSmall, color = PcbEmerald)
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolderAmber,
                        contentColor = InkOnAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("finish_shift_summary_button")
                ) {
                    Text("BACK TO WORKSHOP", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun deviceVisuals(category: DeviceCategory): Pair<ImageVector, Color> = when (category) {
    DeviceCategory.PHONE -> Icons.Filled.Smartphone to PhoneTint
    DeviceCategory.COMPUTER -> Icons.Filled.Computer to ComputerTint
    DeviceCategory.CONSOLE -> Icons.Filled.SportsEsports to ConsoleTint
}
