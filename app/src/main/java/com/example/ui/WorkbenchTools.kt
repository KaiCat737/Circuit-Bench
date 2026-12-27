package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.DeviceCategory
import com.example.game.FaultKind
import com.example.game.FaultTask
import com.example.game.GameCatalog
import com.example.game.ProbeNode
import com.example.game.QaCheck
import com.example.game.RepairTicket
import com.example.data.UserWorkshop
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BenchCanvas
import com.example.ui.theme.BenchOutline
import com.example.ui.theme.BenchSurface
import com.example.ui.theme.BenchSurfaceElevated
import com.example.ui.theme.BenchSurfaceHighest
import com.example.ui.theme.ComputerTint
import com.example.ui.theme.ConsoleTint
import com.example.ui.theme.CopperGold
import com.example.ui.theme.DustTaupe
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PcbEmerald
import com.example.ui.theme.PhoneTint
import com.example.ui.theme.ScopeCyan
import com.example.ui.theme.SilverPaste
import com.example.ui.theme.SolderAmber
import kotlinx.coroutines.delay

/**
 * Custom Canvas rendering realistic internal hardware PCBs for Phone, Computer, and Console.
 */
@Composable
fun DevicePcbBackground(
    category: DeviceCategory,
    coverRemoved: Boolean,
    poweredOn: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = when (category) {
        DeviceCategory.PHONE -> PhoneTint
        DeviceCategory.COMPUTER -> ComputerTint
        DeviceCategory.CONSOLE -> ConsoleTint
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 8.dp.toPx()

        // Outer anodized chassis
        drawRoundRect(
            color = Color(0xFF1F2833),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
        )
        drawRoundRect(
            color = if (poweredOn) accent.copy(alpha = 0.7f) else Color(0xFF3E4F61),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        if (!coverRemoved) {
            // Closed rear shell plate with brushed gradient
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF2B3745), Color(0xFF1A222B))
                ),
                topLeft = Offset(pad + 6.dp.toPx(), pad + 6.dp.toPx()),
                size = Size(w - (pad + 6.dp.toPx()) * 2, h - (pad + 6.dp.toPx()) * 2),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
            )
            when (category) {
                DeviceCategory.PHONE -> {
                    // Camera island
                    drawRoundRect(
                        color = Color(0xFF111822),
                        topLeft = Offset(w * 0.14f, h * 0.10f),
                        size = Size(w * 0.30f, h * 0.22f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                    drawCircle(color = Color(0xFF2A3B4C), radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.16f))
                    drawCircle(color = Color(0xFF2A3B4C), radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.26f))
                }
                DeviceCategory.COMPUTER -> {
                    // Vent louver slits
                    for (i in 0..8) {
                        val y = h * 0.20f + i * (h * 0.018f)
                        drawLine(
                            color = Color(0xFF111822),
                            start = Offset(w * 0.22f, y),
                            end = Offset(w * 0.78f, y),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
                DeviceCategory.CONSOLE -> {
                    // Geometric intake blades & LED strip
                    drawLine(
                        color = if (poweredOn) ScopeCyan else accent.copy(alpha = 0.45f),
                        start = Offset(w * 0.28f, h * 0.13f),
                        end = Offset(w * 0.72f, h * 0.13f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        color = Color(0xFF151C24),
                        topLeft = Offset(w * 0.20f, h * 0.25f),
                        size = Size(w * 0.60f, h * 0.50f),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                }
            }
            return@Canvas
        }

        // Open PCB emerald solder-mask board
        val innerPad = 16.dp.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0A2E25), Color(0xFF06211B), Color(0xFF0C342B))
            ),
            topLeft = Offset(innerPad, innerPad),
            size = Size(w - innerPad * 2, h - innerPad * 2),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )

        // Subtle gold PCB copper traces
        val traceColor = Color(0xFF1D6B53).copy(alpha = 0.55f)
        for (i in 1..6) {
            val y = innerPad + (h - innerPad * 2) * (i / 7f)
            drawLine(
                color = traceColor,
                start = Offset(innerPad + 12f, y),
                end = Offset(w - innerPad - 12f, y),
                strokeWidth = 1.5.dp.toPx()
            )
        }
        for (i in 1..4) {
            val x = innerPad + (w - innerPad * 2) * (i / 5f)
            drawLine(
                color = traceColor,
                start = Offset(x, innerPad + 14f),
                end = Offset(x, h - innerPad - 14f),
                strokeWidth = 1.2.dp.toPx()
            )
        }

        // Device-specific hardware components on board
        when (category) {
            DeviceCategory.PHONE -> {
                // Battery pack bay
                drawRoundRect(
                    color = Color(0xFF161D24),
                    topLeft = Offset(w * 0.14f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.44f),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(w * 0.14f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.44f),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(1.5.dp.toPx())
                )
                // Main SoC chip
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.61f, h * 0.24f),
                    size = Size(w * 0.22f, h * 0.20f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )
                // USB-C port shield
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(w * 0.39f, h * 0.80f),
                    size = Size(w * 0.22f, h * 0.08f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
            DeviceCategory.COMPUTER -> {
                // Dual copper heatpipe
                drawLine(
                    color = CopperGold.copy(alpha = 0.72f),
                    start = Offset(w * 0.22f, h * 0.30f),
                    end = Offset(w * 0.56f, h * 0.38f),
                    strokeWidth = 10.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // CPU die
                drawRoundRect(
                    color = Color(0xFF283442),
                    topLeft = Offset(w * 0.34f, h * 0.28f),
                    size = Size(w * 0.20f, h * 0.18f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Blower fan housing
                drawCircle(
                    color = Color(0xFF121820),
                    radius = w * 0.11f,
                    center = Offset(w * 0.25f, h * 0.28f)
                )
                drawCircle(
                    color = Color(0xFF475569),
                    radius = w * 0.11f,
                    center = Offset(w * 0.25f, h * 0.28f),
                    style = Stroke(2.dp.toPx())
                )
                // SODIMM RAM slot
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(w * 0.62f, h * 0.30f),
                    size = Size(w * 0.24f, h * 0.30f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                // NVMe slot
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.58f, h * 0.64f),
                    size = Size(w * 0.26f, h * 0.12f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
            DeviceCategory.CONSOLE -> {
                // Big central APU shield
                drawRoundRect(
                    color = Color(0xFF273444),
                    topLeft = Offset(w * 0.34f, h * 0.26f),
                    size = Size(w * 0.32f, h * 0.26f),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                drawRoundRect(
                    color = if (poweredOn) PcbEmerald else Color(0xFF64748B),
                    topLeft = Offset(w * 0.38f, h * 0.30f),
                    size = Size(w * 0.24f, h * 0.18f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(1.5.dp.toPx())
                )
                // HDMI anchor port at bottom
                drawRoundRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(w * 0.39f, h * 0.78f),
                    size = Size(w * 0.22f, h * 0.09f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
                // Side controller / rail modules
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = w * 0.09f,
                    center = Offset(w * 0.24f, h * 0.44f)
                )
            }
        }

        // Power-on LED indicator
        drawCircle(
            color = if (poweredOn) PcbEmerald else Color(0xFF334155),
            radius = 5.dp.toPx(),
            center = Offset(w - innerPad - 16.dp.toPx(), innerPad + 16.dp.toPx())
        )
    }
}

/**
 * Interactive Micro-Soldering Mini-Game Panel.
 */
@Composable
fun SolderToolPanel(
    fault: FaultTask,
    workshop: UserWorkshop,
    hapticsEnabled: Boolean,
    onHeat: (Float) -> Unit,
    onCool: (Float) -> Unit,
    onRelease: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val window = remember(workshop.upgrades) { GameCatalog.solderWindow(workshop) }
    val inWindow = fault.solderTempC in window
    val tooHot = fault.solderTempC > window.endInclusive

    LaunchedEffect(pressed, fault.id, fault.completed) {
        if (fault.completed) return@LaunchedEffect
        if (pressed) {
            while (true) {
                onHeat(0.05f)
                delay(50L)
            }
        } else {
            while (fault.solderTempC > 26f) {
                onCool(0.05f)
                delay(50L)
            }
        }
    }

    var wasPressed by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (wasPressed && !pressed && !fault.completed && fault.solderTempC > 80f) {
            val ok = true
            if (hapticsEnabled && ok) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            onRelease()
        }
        wasPressed = pressed
    }

    val statusColor by animateColorAsState(
        targetValue = when {
            tooHot -> AlertCrimson
            inWindow -> PcbEmerald
            fault.solderTempC > 180f -> SolderAmber
            else -> ScopeCyan
        },
        label = "solder_color"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(fault.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                Text(
                    text = "Sweet spot: ${window.start.toInt()}–${window.endInclusive.toInt()}°C",
                    style = MaterialTheme.typography.labelMedium,
                    color = PcbEmerald
                )
            }
            Surface(
                color = statusColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "${fault.solderTempC.toInt()}°C",
                    style = MaterialTheme.typography.titleMedium,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Precision temperature meter with visible emerald sweet spot
        val maxTemp = 445f
        val tempFrac = (fault.solderTempC / maxTemp).coerceIn(0f, 1f)
        val winStart = window.start / maxTemp
        val winEnd = window.endInclusive / maxTemp

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BenchCanvas)
        ) {
            drawRect(color = BenchSurfaceHighest)
            // Sweet spot emerald zone
            drawRect(
                color = PcbEmerald.copy(alpha = 0.35f),
                topLeft = Offset(size.width * winStart, 0f),
                size = Size(size.width * (winEnd - winStart), size.height)
            )
            // Current temperature fill
            drawRect(
                color = statusColor,
                topLeft = Offset(0f, 4.dp.toPx()),
                size = Size(size.width * tempFrac, size.height - 8.dp.toPx())
            )
            // Marker needle
            val nx = (size.width * tempFrac).coerceIn(4f, size.width - 4f)
            drawLine(
                color = InkPrimary,
                start = Offset(nx, 0f),
                end = Offset(nx, size.height),
                strokeWidth = 3.dp.toPx()
            )
        }

        Button(
            onClick = {},
            interactionSource = interactionSource,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (pressed) statusColor else SolderAmber,
                contentColor = InkOnAccent
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("solder_hold_button")
        ) {
            Icon(Icons.Filled.Whatshot, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    tooHot -> "RELEASE! OVERHEATING!"
                    inWindow -> "RELEASE NOW — PERFECT MELT!"
                    pressed -> "Heating iron... release in GREEN zone"
                    else -> "HOLD TO HEAT & RELEASE IN GREEN"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Interactive Dust Vacuum & Thermal Paste Spread Mini-Game.
 */
@Composable
fun CleanAndPastePanel(
    fault: FaultTask,
    hapticsEnabled: Boolean,
    onScrubDust: (Float) -> Unit,
    onApplyPaste: (Float) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val cleaningPhase = fault.dustRemoved < 0.98f

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(fault.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                Text(
                    text = if (cleaningPhase) "Step 1: Scrub back & forth to blow dust"
                    else "Step 2: Drag across CPU die to spread paste",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (cleaningPhase) SolderAmber else ScopeCyan
                )
            }
            Text(
                text = if (cleaningPhase) "${(fault.dustRemoved * 100).toInt()}%"
                else "${(fault.pasteApplied * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = if (cleaningPhase) SolderAmber else PcbEmerald
            )
        }

        // Interactive scrub/spread canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1A2530))
                .border(
                    width = 1.5.dp,
                    color = if (cleaningPhase) SolderAmber.copy(alpha = 0.5f) else ScopeCyan.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp)
                )
                .pointerInput(fault.id, cleaningPhase) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val delta = (kotlin.math.abs(dragAmount.x) + kotlin.math.abs(dragAmount.y)) / 950f
                        if (cleaningPhase) onScrubDust(delta.coerceAtLeast(0.03f))
                        else onApplyPaste(delta.coerceAtLeast(0.035f))
                    }
                }
                .pointerInput(fault.id, cleaningPhase) {
                    detectTapGestures {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (cleaningPhase) onScrubDust(0.14f)
                        else onApplyPaste(0.16f)
                    }
                }
                .testTag("clean_paste_pad"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Shiny metallic heatsink fins underneath
                val finCount = 12
                val finW = size.width / (finCount * 2f)
                for (i in 0 until finCount) {
                    drawRect(
                        color = Color(0xFF475569),
                        topLeft = Offset(finW + i * finW * 2f, 12.dp.toPx()),
                        size = Size(finW, size.height - 24.dp.toPx())
                    )
                }
                // Central silicon die
                val dieSize = 56.dp.toPx()
                val dieLeft = (size.width - dieSize) / 2f
                val dieTop = (size.height - dieSize) / 2f
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(dieLeft, dieTop),
                    size = Size(dieSize, dieSize),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Dust layer fading out as user scrubs
                val dustAlpha = (1f - fault.dustRemoved).coerceIn(0f, 1f)
                if (dustAlpha > 0.02f) {
                    drawRect(
                        color = DustTaupe.copy(alpha = dustAlpha * 0.85f),
                        size = size
                    )
                    for (i in 0..16) {
                        val px = ((i * 53) % 100) / 100f * size.width
                        val py = ((i * 37) % 100) / 100f * size.height
                        drawCircle(
                            color = Color(0xFFA8A29E).copy(alpha = dustAlpha * 0.85f),
                            radius = (6 + (i % 6) * 2).dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
                // Thermal paste shimmer coat spreading on die
                if (fault.pasteApplied > 0.02f) {
                    val spread = dieSize * (0.28f + 0.68f * fault.pasteApplied)
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFE2E8F0), SilverPaste, Color(0xFF94A3B8))
                        ),
                        topLeft = Offset((size.width - spread) / 2f, (size.height - spread) / 2f),
                        size = Size(spread, spread),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }

            Surface(
                color = BenchCanvas.copy(alpha = 0.78f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (cleaningPhase) Icons.Filled.CleaningServices else Icons.Filled.Memory,
                        contentDescription = null,
                        tint = if (cleaningPhase) SolderAmber else ScopeCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (cleaningPhase) "Swipe or tap to blast dust" else "Swipe or tap to coat paste",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

/**
 * Interactive OEM Component Swap Panel.
 */
@Composable
fun PartSwapPanel(
    fault: FaultTask,
    hapticsEnabled: Boolean,
    onRemoveOld: () -> Unit,
    onSelectPart: (String) -> Unit,
    onSnapIn: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(fault.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                Text(
                    text = "Required OEM: ${fault.partName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ScopeCyan
                )
            }
            Text(
                text = "Cost $${fault.partCost}",
                style = MaterialTheme.typography.labelMedium,
                color = SolderAmber
            )
        }

        when {
            !fault.oldRemoved -> {
                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRemoveOld()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertCrimson,
                        contentColor = InkPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("remove_old_part_button")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lift & Remove Faulty Component", style = MaterialTheme.typography.labelLarge)
                }
            }
            fault.selectedPart != fault.partName -> {
                Text(
                    text = "Pick the matching part from your shelf:",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    fault.partOptions.forEach { option ->
                        OutlinedButton(
                            onClick = {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPart(option)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BenchOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("part_option_${option.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
            else -> {
                Button(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSnapIn()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PcbEmerald,
                        contentColor = InkOnAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("snap_in_part_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Snap In & Lock Ribbon Connector", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/**
 * Interactive Digital Multimeter LCD Readout Panel for Diagnostic Step.
 */
@Composable
fun MultimeterPanel(
    nodes: List<ProbeNode>,
    lastProbed: ProbeNode?
) {
    val probedCount = nodes.count { it.probed }
    Surface(
        color = Color(0xFF0A1618),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ScopeCyan.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TRUE-RMS MULTIMETER · $probedCount/${nodes.size} RAILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ScopeCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        lastProbed == null -> "Tap each glowing test pad on the PCB"
                        lastProbed.faulty -> "${lastProbed.railName} → ${lastProbed.actualReading} (Exp ${lastProbed.expectedReading})"
                        else -> "${lastProbed.railName} → ${lastProbed.actualReading} (PASS)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = when {
                        lastProbed == null -> InkSecondary
                        lastProbed.faulty -> AlertCrimson
                        else -> PcbEmerald
                    }
                )
            }
            if (lastProbed != null) {
                Surface(
                    color = (if (lastProbed.faulty) AlertCrimson else PcbEmerald).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (lastProbed.faulty) "FAULT" else "OK",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (lastProbed.faulty) AlertCrimson else PcbEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Interactive Post-Repair QA Power & Stress Test Panel.
 */
@Composable
fun QaTestPanel(
    ticket: RepairTicket,
    hapticsEnabled: Boolean,
    onPowerOn: () -> Unit,
    onRunCheck: (String, Float) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    if (!ticket.poweredOn) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "All repairs finished! Power on to begin QA stress tests.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Button(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPowerOn()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PcbEmerald,
                    contentColor = InkOnAccent
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("power_on_qa_button")
            ) {
                Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("POWER ON DEVICE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ticket.qaChecks.forEach { check ->
                QaCheckRow(
                    check = check,
                    onTapTest = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRunCheck(check.id, 0.36f)
                    }
                )
            }
        }
    }
}

@Composable
private fun QaCheckRow(
    check: QaCheck,
    onTapTest: () -> Unit
) {
    val animatedProg by animateFloatAsState(
        targetValue = check.progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "qa_prog"
    )
    Surface(
        color = if (check.passed) PcbEmerald.copy(alpha = 0.12f) else BenchSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (check.passed) PcbEmerald.copy(alpha = 0.55f) else BenchOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !check.passed, onClick = onTapTest)
            .testTag("qa_check_${check.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (check.passed) Icons.Filled.Verified else Icons.Filled.Memory,
                        contentDescription = null,
                        tint = if (check.passed) PcbEmerald else ScopeCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(check.label, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                }
                Text(
                    text = if (check.passed) check.targetValue else "TAP TO RUN",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (check.passed) PcbEmerald else SolderAmber
                )
            }
            if (!check.passed && check.progress > 0f) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { animatedProg },
                    color = ScopeCyan,
                    trackColor = BenchCanvas,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

/**
 * Draw animated Phillips screw head that spins and backs out when held.
 */
@Composable
fun InteractiveScrewNode(
    progress: Float,
    rotationDeg: Float,
    removed: Boolean,
    onHoldTick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(pressed, removed) {
        if (pressed && !removed) {
            while (true) {
                onHoldTick()
                delay(45L)
            }
        }
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !removed,
                onClick = { if (!removed) onHoldTick() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(34.dp)) {
            val r = size.minDimension / 2f
            if (removed) {
                drawCircle(
                    color = PcbEmerald.copy(alpha = 0.25f),
                    radius = r * 0.65f
                )
                drawCircle(
                    color = PcbEmerald,
                    radius = r * 0.65f,
                    style = Stroke(1.5.dp.toPx())
                )
            } else {
                // Progress ring
                drawCircle(
                    color = BenchOutline,
                    radius = r,
                    style = Stroke(2.5.dp.toPx())
                )
                drawArc(
                    color = if (pressed) SolderAmber else ScopeCyan,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                )
                // Metallic screw head
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFCBD5E1), Color(0xFF64748B))
                    ),
                    radius = r * 0.72f
                )
                rotate(degrees = rotationDeg) {
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(center.x - r * 0.42f, center.y),
                        end = Offset(center.x + r * 0.42f, center.y),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(center.x, center.y - r * 0.42f),
                        end = Offset(center.x, center.y + r * 0.42f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
