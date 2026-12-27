package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserWorkshop
import com.example.game.FaultKind
import com.example.game.ProbeNode
import com.example.game.RepairPayoutResult
import com.example.game.RepairStep
import com.example.game.RepairTicket
import com.example.game.WorkshopViewModel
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
import kotlin.math.roundToInt

@Composable
fun WorkbenchScreen(
    ticket: RepairTicket,
    workshop: UserWorkshop,
    feedbackBanner: String?,
    feedbackPositive: Boolean,
    lastPayout: RepairPayoutResult?,
    viewModel: WorkshopViewModel
) {
    val haptic = LocalHapticFeedback.current
    var lastProbed by remember(ticket.id) { mutableStateOf<ProbeNode?>(null) }

    BackHandler {
        if (lastPayout != null) viewModel.dismissLastPayout()
        else viewModel.leaveActiveTicketToQueue()
    }

    val urgencyColor by animateColorAsState(
        targetValue = when {
            ticket.urgencyFraction > 0.5f -> PcbEmerald
            ticket.urgencyFraction > 0.25f -> SolderAmber
            else -> AlertCrimson
        },
        label = "urgency_color"
    )

    val matPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_bench_mat_1798401489817)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(BenchCanvas)) {
        // ESD anti-static mat backdrop
        AsyncImage(
            model = R.drawable.img_bench_mat_1798401489817,
            contentDescription = null,
            placeholder = matPreview,
            error = matPreview,
            contentScale = ContentScale.Crop,
            alpha = 0.55f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top workbench header bar
            Surface(
                color = BenchSurface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BenchOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.leaveActiveTicketToQueue() },
                            modifier = Modifier.testTag("workbench_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to job queue",
                                tint = InkPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ticket.deviceName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                if (ticket.vip) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = SolderAmber.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            text = "VIP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SolderAmber,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${ticket.category.label} · ${ticket.symptom}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1
                            )
                        }
                        Surface(
                            color = urgencyColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, urgencyColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = urgencyColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatTime(ticket.remainingTimeSec),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = urgencyColor
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { ticket.urgencyFraction },
                        color = urgencyColor,
                        trackColor = BenchCanvas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }

            // 5-Step Workshop Pipeline Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RepairStep.entries.forEach { step ->
                    val done = step.stepIndex < ticket.currentStep.stepIndex
                    val active = step == ticket.currentStep
                    val chipColor = when {
                        done -> PcbEmerald
                        active -> SolderAmber
                        else -> BenchOutline
                    }
                    Surface(
                        color = chipColor.copy(alpha = if (active) 0.22f else if (done) 0.14f else 0.35f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, chipColor.copy(alpha = if (active || done) 0.8f else 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = step.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active || done) chipColor else InkSecondary,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp, horizontal = 2.dp)
                        )
                    }
                }
            }

            // Feedback Banner
            AnimatedVisibility(visible = feedbackBanner != null, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    color = (if (feedbackPositive) PcbEmerald else AlertCrimson).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (feedbackPositive) PcbEmerald else AlertCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackBanner ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            // Main Interactive Device PCB Stage
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 2.dp)
            ) {
                val stageW = constraints.maxWidth.toFloat()
                val stageH = constraints.maxHeight.toFloat()
                val coverRemoved = ticket.currentStep != RepairStep.DISASSEMBLE &&
                    ticket.currentStep != RepairStep.REASSEMBLE

                DevicePcbBackground(
                    category = ticket.category,
                    coverRemoved = coverRemoved,
                    poweredOn = ticket.poweredOn,
                    modifier = Modifier.fillMaxSize()
                )

                // Step-specific interactive board pins
                when (ticket.currentStep) {
                    RepairStep.DISASSEMBLE -> {
                        ticket.screws.forEach { screw ->
                            InteractiveScrewNode(
                                progress = screw.progress,
                                rotationDeg = screw.rotationDeg,
                                removed = screw.removed,
                                onHoldTick = {
                                    val popped = viewModel.advanceScrew(screw.id, 0.14f)
                                    if (popped && workshop.hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                },
                                modifier = Modifier.offset {
                                    IntOffset(
                                        (stageW * screw.xFraction).roundToInt() - with(this) { 24.dp.roundToPx() },
                                        (stageH * screw.yFraction).roundToInt() - with(this) { 24.dp.roundToPx() }
                                    )
                                }
                            )
                        }
                    }

                    RepairStep.DIAGNOSE -> {
                        val showHint = workshop.upgradeLevel("multimeter") >= 3
                        ticket.probeNodes.forEach { node ->
                            val nodeColor = when {
                                !node.probed && showHint && node.faulty -> SolderAmber
                                !node.probed -> ScopeCyan
                                node.faulty -> AlertCrimson
                                else -> PcbEmerald
                            }
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (stageW * node.xFraction).roundToInt() - with(this) { 28.dp.roundToPx() },
                                            (stageH * node.yFraction).roundToInt() - with(this) { 24.dp.roundToPx() }
                                        )
                                    }
                                    .size(56.dp, 48.dp)
                                    .clickable {
                                        if (workshop.hapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        val probed = viewModel.probeNode(node.id)
                                        if (probed != null) lastProbed = probed
                                    }
                                    .testTag("probe_node_${node.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = nodeColor.copy(alpha = if (node.probed) 0.28f else 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(2.dp, nodeColor)
                                ) {
                                    Text(
                                        text = if (node.probed) (if (node.faulty) "!" else "OK") else node.railName.take(4),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    RepairStep.REPAIR -> {
                        ticket.faults.forEachIndexed { idx, fault ->
                            val selected = idx == ticket.activeFaultIndex
                            val color = when {
                                fault.completed -> PcbEmerald
                                selected -> SolderAmber
                                else -> AlertCrimson
                            }
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (stageW * fault.xFraction).roundToInt() - with(this) { 24.dp.roundToPx() },
                                            (stageH * fault.yFraction).roundToInt() - with(this) { 24.dp.roundToPx() }
                                        )
                                    }
                                    .size(48.dp)
                                    .clickable { viewModel.selectFault(idx) }
                                    .testTag("fault_pin_${fault.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = color.copy(alpha = if (selected) 0.35f else 0.2f),
                                    shape = CircleShape,
                                    border = BorderStroke(if (selected) 2.5.dp else 1.5.dp, color),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                fault.completed -> Icons.Filled.CheckCircle
                                                fault.kind == FaultKind.SOLDER -> Icons.Filled.Whatshot
                                                fault.kind == FaultKind.CLEAN_PASTE -> Icons.Filled.CleaningServices
                                                else -> Icons.Filled.Build
                                            },
                                            contentDescription = fault.title,
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    RepairStep.QA_TEST -> {
                        val badgeColor = if (ticket.poweredOn) PcbEmerald else InkSecondary
                        Surface(
                            color = BenchCanvas.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, badgeColor),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (ticket.poweredOn) "DIAGNOSTIC MODE ACTIVE" else "STANDBY — POWER OFF",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = badgeColor
                                )
                                Text(
                                    text = "${ticket.qaChecks.count { it.passed }}/${ticket.qaChecks.size} checks passed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    RepairStep.REASSEMBLE -> {
                        Surface(
                            color = BenchCanvas.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, PcbEmerald),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = PcbEmerald,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "QA PASSED — SEAL CHASSIS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PcbEmerald
                                )
                                Text(
                                    text = "${ticket.reassemblyScrewsDone}/${ticket.screws.size} screws fastened",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Active Tool Deck
            Surface(
                color = BenchSurface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BenchOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedContent(targetState = ticket.currentStep, label = "tool_deck") { step ->
                        when (step) {
                            RepairStep.DISASSEMBLE -> {
                                val outCount = ticket.screws.count { it.removed }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Disassemble Chassis",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "$outCount/${ticket.screws.size} removed",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SolderAmber
                                        )
                                    }
                                    Text(
                                        text = "Press and hold each screw on the chassis until it backs out into the magnetic tray.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }

                            RepairStep.DIAGNOSE -> {
                                MultimeterPanel(
                                    nodes = ticket.probeNodes,
                                    lastProbed = lastProbed
                                )
                            }

                            RepairStep.REPAIR -> {
                                val fault = ticket.faults.getOrNull(ticket.activeFaultIndex)
                                    ?: ticket.faults.first()
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Fault selector chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ticket.faults.forEachIndexed { idx, item ->
                                            FilterChip(
                                                selected = idx == ticket.activeFaultIndex,
                                                onClick = { viewModel.selectFault(idx) },
                                                label = {
                                                    Text(
                                                        text = item.kind.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                leadingIcon = if (item.completed) {
                                                    {
                                                        Icon(
                                                            Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = PcbEmerald,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                } else null,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SolderAmber.copy(alpha = 0.2f),
                                                    selectedLabelColor = SolderAmber
                                                )
                                            )
                                        }
                                    }

                                    when (fault.kind) {
                                        FaultKind.SOLDER -> SolderToolPanel(
                                            fault = fault,
                                            workshop = workshop,
                                            hapticsEnabled = workshop.hapticsEnabled,
                                            onHeat = { viewModel.heatSolderStep(fault.id, it) },
                                            onCool = { viewModel.coolSolderStep(fault.id, it) },
                                            onRelease = { viewModel.releaseSolderJoint(fault.id) }
                                        )
                                        FaultKind.CLEAN_PASTE -> CleanAndPastePanel(
                                            fault = fault,
                                            hapticsEnabled = workshop.hapticsEnabled,
                                            onScrubDust = { viewModel.scrubDust(fault.id, it) },
                                            onApplyPaste = { viewModel.applyThermalPaste(fault.id, it) }
                                        )
                                        FaultKind.PART_SWAP -> PartSwapPanel(
                                            fault = fault,
                                            hapticsEnabled = workshop.hapticsEnabled,
                                            onRemoveOld = { viewModel.removeOldPart(fault.id) },
                                            onSelectPart = { viewModel.selectReplacementPart(fault.id, it) },
                                            onSnapIn = { viewModel.snapInNewPart(fault.id) }
                                        )
                                    }
                                }
                            }

                            RepairStep.QA_TEST -> {
                                QaTestPanel(
                                    ticket = ticket,
                                    hapticsEnabled = workshop.hapticsEnabled,
                                    onPowerOn = { viewModel.toggleDevicePower() },
                                    onRunCheck = { id, amt -> viewModel.runQaCheck(id, amt) }
                                )
                            }

                            RepairStep.REASSEMBLE -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Final Seal & Sign-Off (${ticket.reassemblyScrewsDone}/${ticket.screws.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary
                                    )
                                    Button(
                                        onClick = {
                                            if (workshop.hapticsEnabled) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            viewModel.fastenReassemblyScrew()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PcbEmerald,
                                            contentColor = InkOnAccent
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("seal_chassis_button")
                                    ) {
                                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (ticket.reassemblyScrewsDone + 1 >= ticket.screws.size) {
                                                "FASTEN LAST SCREW & COLLECT PAY"
                                            } else {
                                                "FASTEN SCREW (${ticket.reassemblyScrewsDone + 1}/${ticket.screws.size})"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Payout Receipt Overlay Modal
        if (lastPayout != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BenchCanvas.copy(alpha = 0.84f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = BenchSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, if (lastPayout.perfect) PcbEmerald else SolderAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (lastPayout.perfect) Icons.Filled.Star else Icons.Filled.Verified,
                            contentDescription = null,
                            tint = if (lastPayout.perfect) SolderAmber else PcbEmerald,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (lastPayout.perfect) "PERFECT REPAIR!" else "REPAIR COMPLETE",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "${lastPayout.deviceName} · QA ${lastPayout.qualityScore}% · ${lastPayout.durationSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ReceiptRow("Base Service", "+$${lastPayout.basePayout}", InkPrimary)
                        ReceiptRow("Speed Bonus", "+$${lastPayout.speedBonus}", ScopeCyan)
                        ReceiptRow("Quality Tip", "+$${lastPayout.qualityBonus}", PcbEmerald)
                        ReceiptRow("OEM Parts", "-$${lastPayout.partsDeduction}", AlertCrimson)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BenchOutline)
                        )
                        ReceiptRow("Total Earned", "$${lastPayout.totalPayout}", SolderAmber, bold = true)
                        Text(
                            text = "+${lastPayout.xpGain} Workshop XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = PcbEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.dismissLastPayout() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SolderAmber,
                                contentColor = InkOnAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("collect_payout_button")
                        ) {
                            Text("NEXT JOB", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, color: androidx.compose.ui.graphics.Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) InkPrimary else InkSecondary
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

private fun Modifier.wrapCenterAlign(): Modifier = this.padding(horizontal = 2.dp)

fun formatTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%d:%02d".format(m, s)
}
