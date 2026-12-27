package com.example.game

import kotlin.math.roundToInt

enum class DeviceCategory(val code: String, val label: String) {
    PHONE("PHONE", "Phone"),
    COMPUTER("COMPUTER", "Computer"),
    CONSOLE("CONSOLE", "Console")
}

enum class UpgradeCategory(val label: String) {
    TOOLS("Tools"),
    BENCH("Bench & Parts"),
    SHOP("Shop Expansion")
}

data class UpgradeDefinition(
    val id: String,
    val name: String,
    val category: UpgradeCategory,
    val description: String,
    val baseCost: Long,
    val costMultiplier: Double,
    val statLabel: String,
    val statValuePerLevel: List<String>
) {
    fun costForNextLevel(currentLevel: Int): Long? {
        if (currentLevel >= 5) return null
        val mult = Math.pow(costMultiplier, (currentLevel - 1).toDouble())
        return ((baseCost * mult) / 10.0).roundToInt() * 10L
    }
}

enum class RepairStep(val stepIndex: Int, val shortLabel: String, val instruction: String) {
    DISASSEMBLE(0, "Open", "Hold screws to unscrew chassis"),
    DIAGNOSE(1, "Probe", "Tap test rails with multimeter"),
    REPAIR(2, "Repair", "Fix every flagged fault"),
    QA_TEST(3, "Test", "Power on and pass QA checks"),
    REASSEMBLE(4, "Seal", "Fasten cover and deliver ticket")
}

enum class FaultKind(val label: String, val toolLabel: String) {
    SOLDER("Micro-Solder", "Solder Iron"),
    CLEAN_PASTE("Dust & Thermal", "Air + Paste"),
    PART_SWAP("Part Swap", "Parts Shelf")
}

data class ScrewItem(
    val id: Int,
    val xFraction: Float,
    val yFraction: Float,
    val progress: Float = 0f, // 0f = tight, 1f = removed
    val rotationDeg: Float = 0f
) {
    val removed: Boolean get() = progress >= 1f
}

data class ProbeNode(
    val id: String,
    val railName: String,
    val xFraction: Float,
    val yFraction: Float,
    val expectedReading: String,
    val actualReading: String,
    val faulty: Boolean,
    val probed: Boolean = false
)

data class FaultTask(
    val id: String,
    val title: String,
    val detail: String,
    val kind: FaultKind,
    val partName: String,
    val partOptions: List<String>,
    val partCost: Long,
    val xFraction: Float,
    val yFraction: Float,
    val completed: Boolean = false,
    // Solder mechanic state
    val solderTempC: Float = 25f,
    val solderQuality: Int = 0, // 0..100
    val scorched: Boolean = false,
    // Thermal/cleaning state
    val dustRemoved: Float = 0f, // 0..1
    val pasteApplied: Float = 0f, // 0..1
    // Part swap state
    val oldRemoved: Boolean = false,
    val selectedPart: String? = null,
    val snappedIn: Boolean = false
)

data class QaCheck(
    val id: String,
    val label: String,
    val metricLabel: String,
    val targetValue: String,
    val passed: Boolean = false,
    val progress: Float = 0f
)

data class RepairTicket(
    val id: String,
    val customerName: String,
    val deviceName: String,
    val category: DeviceCategory,
    val scenarioId: String,
    val scenarioTitle: String,
    val symptom: String,
    val vip: Boolean,
    val difficulty: Int, // 1..3
    val basePayout: Long,
    val totalTimeSec: Int,
    val remainingTimeSec: Int,
    val screws: List<ScrewItem>,
    val probeNodes: List<ProbeNode>,
    val faults: List<FaultTask>,
    val qaChecks: List<QaCheck>,
    val currentStep: RepairStep = RepairStep.DISASSEMBLE,
    val activeFaultIndex: Int = 0,
    val poweredOn: Boolean = false,
    val reassemblyScrewsDone: Int = 0,
    val elapsedSec: Int = 0,
    val mistakes: Int = 0,
    val completed: Boolean = false
) {
    val allScrewsOut: Boolean get() = screws.all { it.removed }
    val allProbesChecked: Boolean get() = probeNodes.all { it.probed }
    val allFaultsFixed: Boolean get() = faults.all { it.completed }
    val allQaPassed: Boolean get() = qaChecks.all { it.passed }
    val partsCostTotal: Long get() = faults.sumOf { it.partCost }
    val urgencyFraction: Float
        get() = if (totalTimeSec > 0) (remainingTimeSec.toFloat() / totalTimeSec.toFloat()).coerceIn(0f, 1f) else 0f
}

data class ScenarioDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficultyLabel: String,
    val difficulty: Int, // 1..3
    val categories: List<DeviceCategory>,
    val ticketCount: Int,
    val payoutMultiplier: Double,
    val timePerTicketBonusSec: Int,
    val unlockDay: Int
)

data class ShiftSummary(
    val title: String,
    val isScenario: Boolean,
    val scenarioId: String?,
    val completedCount: Int,
    val totalTickets: Int,
    val totalEarned: Long,
    val totalXp: Long,
    val avgQuality: Int,
    val stars: Int
)

data class RepairPayoutResult(
    val deviceName: String,
    val category: DeviceCategory,
    val basePayout: Long,
    val speedBonus: Long,
    val qualityBonus: Long,
    val partsDeduction: Long,
    val totalPayout: Long,
    val xpGain: Long,
    val qualityScore: Int,
    val durationSec: Int,
    val perfect: Boolean
)
