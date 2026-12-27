package com.example.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RepairRecord
import com.example.data.UiState
import com.example.data.UserWorkshop
import com.example.data.WorkshopRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkshopTab {
    BENCH, SCENARIOS, UPGRADES, LOG
}

data class ActiveSessionState(
    val title: String = "",
    val isScenario: Boolean = false,
    val scenarioId: String? = null,
    val tickets: List<RepairTicket> = emptyList(),
    val activeTicketId: String? = null,
    val shiftEarned: Long = 0L,
    val shiftXp: Long = 0L,
    val qualityScores: List<Int> = emptyList(),
    val lastPayout: RepairPayoutResult? = null,
    val shiftSummary: ShiftSummary? = null,
    val feedbackBanner: String? = null,
    val feedbackPositive: Boolean = true
) {
    val activeTicket: RepairTicket?
        get() = tickets.firstOrNull { it.id == activeTicketId }
    val pendingCount: Int
        get() = tickets.count { !it.completed }
    val completedCount: Int
        get() = tickets.count { it.completed }
}

class WorkshopViewModel(
    private val repository: WorkshopRepository,
    private val currentUserId: String
) : ViewModel() {

    private var timerJob: Job? = null
    private var bannerJob: Job? = null

    val workshopState: StateFlow<UiState<UserWorkshop>> = repository.observeWorkshop(currentUserId)
        .map<UserWorkshop?, UiState<UserWorkshop>> { doc ->
            UiState.Success(doc ?: UserWorkshop(userId = currentUserId))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing workshop", root)
            emit(UiState.Error(root.message ?: "Failed to load workshop profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val repairHistoryState: StateFlow<UiState<List<RepairRecord>>> = repository.observeRepairHistory(currentUserId)
        .map<List<RepairRecord>, UiState<List<RepairRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing repair history", root)
            emit(UiState.Error(root.message ?: "Failed to load repair history."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _selectedTab = MutableStateFlow(WorkshopTab.BENCH)
    val selectedTab: StateFlow<WorkshopTab> = _selectedTab.asStateFlow()

    private val _session = MutableStateFlow(ActiveSessionState())
    val session: StateFlow<ActiveSessionState> = _session.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureWorkshopExists(currentUserId)
            result.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Unable to initialize workshop cloud save."
            }
        }
    }

    private fun currentWorkshop(): UserWorkshop =
        (workshopState.value as? UiState.Success)?.data ?: UserWorkshop(userId = currentUserId)

    fun selectTab(tab: WorkshopTab) {
        _selectedTab.value = tab
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun startCareerShift() {
        val ws = currentWorkshop()
        val tickets = GameCatalog.generateShiftTickets(ws.day.toInt(), ws)
        _session.value = ActiveSessionState(
            title = "Day ${ws.day} Shift",
            isScenario = false,
            scenarioId = null,
            tickets = tickets,
            activeTicketId = null
        )
        _selectedTab.value = WorkshopTab.BENCH
        startCountdownLoop()
    }

    fun startScenario(scenario: ScenarioDefinition) {
        val ws = currentWorkshop()
        val tickets = GameCatalog.generateScenarioTickets(scenario, ws)
        _session.value = ActiveSessionState(
            title = scenario.title,
            isScenario = true,
            scenarioId = scenario.id,
            tickets = tickets,
            activeTicketId = null
        )
        _selectedTab.value = WorkshopTab.BENCH
        startCountdownLoop()
    }

    fun openTicket(ticketId: String) {
        _session.update { s ->
            if (s.tickets.any { it.id == ticketId && !it.completed }) {
                s.copy(activeTicketId = ticketId, lastPayout = null, feedbackBanner = null)
            } else s
        }
        startCountdownLoop()
    }

    fun leaveActiveTicketToQueue() {
        _session.update { it.copy(activeTicketId = null, feedbackBanner = null) }
    }

    fun dismissLastPayout() {
        val s = _session.value
        val remaining = s.pendingCount
        _session.update { it.copy(lastPayout = null, activeTicketId = null) }
        if (remaining == 0 && s.tickets.isNotEmpty()) {
            finishSession()
        }
    }

    fun dismissShiftSummary() {
        timerJob?.cancel()
        _session.value = ActiveSessionState()
    }

    // --- Interactive Workbench Actions ---

    private fun updateActiveTicket(transform: (RepairTicket) -> RepairTicket) {
        _session.update { state ->
            val activeId = state.activeTicketId ?: return@update state
            val updated = state.tickets.map { t ->
                if (t.id == activeId && !t.completed) transform(t) else t
            }
            state.copy(tickets = updated)
        }
    }

    private fun showBenchFeedback(text: String, positive: Boolean) {
        bannerJob?.cancel()
        _session.update { it.copy(feedbackBanner = text, feedbackPositive = positive) }
        bannerJob = viewModelScope.launch {
            delay(1800L)
            _session.update { it.copy(feedbackBanner = null) }
        }
    }

    fun advanceScrew(screwId: Int, deltaProgress: Float): Boolean {
        val speed = GameCatalog.driverSpeedMultiplier(currentWorkshop())
        var justRemoved = false
        updateActiveTicket { ticket ->
            if (ticket.currentStep != RepairStep.DISASSEMBLE) return@updateActiveTicket ticket
            val newScrews = ticket.screws.map { s ->
                if (s.id == screwId && !s.removed) {
                    val np = (s.progress + deltaProgress * speed).coerceIn(0f, 1f)
                    if (np >= 1f) justRemoved = true
                    s.copy(progress = np, rotationDeg = s.rotationDeg - deltaProgress * speed * 360f)
                } else s
            }
            val nextStep = if (newScrews.all { it.removed }) RepairStep.DIAGNOSE else ticket.currentStep
            ticket.copy(screws = newScrews, currentStep = nextStep)
        }
        if (justRemoved) {
            showBenchFeedback("Screw extracted to tray", true)
        }
        return justRemoved
    }

    fun probeNode(nodeId: String): ProbeNode? {
        var found: ProbeNode? = null
        updateActiveTicket { ticket ->
            if (ticket.currentStep != RepairStep.DIAGNOSE) return@updateActiveTicket ticket
            val newNodes = ticket.probeNodes.map { node ->
                if (node.id == nodeId) {
                    val probed = node.copy(probed = true)
                    found = probed
                    probed
                } else node
            }
            val nextStep = if (newNodes.all { it.probed }) RepairStep.REPAIR else ticket.currentStep
            ticket.copy(probeNodes = newNodes, currentStep = nextStep)
        }
        found?.let {
            if (it.faulty) showBenchFeedback("${it.railName}: FAULT (${it.actualReading})", false)
            else showBenchFeedback("${it.railName}: OK (${it.actualReading})", true)
        }
        return found
    }

    fun selectFault(index: Int) {
        updateActiveTicket { ticket ->
            if (index in ticket.faults.indices) ticket.copy(activeFaultIndex = index) else ticket
        }
    }

    // Soldering
    fun heatSolderStep(faultId: String, deltaSec: Float) {
        val solderLv = currentWorkshop().upgradeLevel("solder")
        val heatRate = 115f + (solderLv - 1) * 18f
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.SOLDER) {
                    val nextTemp = (f.solderTempC + heatRate * deltaSec).coerceIn(25f, 445f)
                    val scorchedNow = nextTemp >= 415f
                    f.copy(solderTempC = nextTemp, scorched = f.scorched || scorchedNow)
                } else f
            }
            ticket.copy(faults = newFaults)
        }
    }

    fun coolSolderStep(faultId: String, deltaSec: Float) {
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.SOLDER) {
                    f.copy(solderTempC = (f.solderTempC - 95f * deltaSec).coerceAtLeast(25f))
                } else f
            }
            ticket.copy(faults = newFaults)
        }
    }

    fun releaseSolderJoint(faultId: String): Boolean {
        val window = GameCatalog.solderWindow(currentWorkshop())
        var success = false
        var overheated = false
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.SOLDER) {
                    when {
                        f.solderTempC in window -> {
                            success = true
                            val center = (window.start + window.endInclusive) / 2f
                            val dist = kotlin.math.abs(f.solderTempC - center)
                            val half = (window.endInclusive - window.start) / 2f
                            val score = (100f - (dist / half) * 20f).toInt().coerceIn(78, 100)
                            f.copy(completed = true, solderQuality = score)
                        }
                        f.solderTempC > window.endInclusive -> {
                            overheated = true
                            f.copy(solderTempC = 220f, scorched = true)
                        }
                        else -> {
                            f.copy(solderTempC = (f.solderTempC - 25f).coerceAtLeast(25f))
                        }
                    }
                } else f
            }
            if (success) {
                advanceAfterFaultFix(ticket, newFaults)
            } else {
                ticket.copy(
                    faults = newFaults,
                    mistakes = if (overheated) ticket.mistakes + 1 else ticket.mistakes
                )
            }
        }
        when {
            success -> showBenchFeedback("Clean shiny solder joint!", true)
            overheated -> showBenchFeedback("Too hot! Pad scorched — let iron cool", false)
            else -> showBenchFeedback("Cold joint! Hold longer to reach ${window.start.toInt()}°C", false)
        }
        return success
    }

    // Cleaning & thermal paste
    fun scrubDust(faultId: String, amount: Float) {
        val mult = GameCatalog.cleanerMultiplier(currentWorkshop())
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.CLEAN_PASTE) {
                    f.copy(dustRemoved = (f.dustRemoved + amount * mult).coerceIn(0f, 1f))
                } else f
            }
            ticket.copy(faults = newFaults)
        }
    }

    fun applyThermalPaste(faultId: String, amount: Float): Boolean {
        val mult = GameCatalog.cleanerMultiplier(currentWorkshop())
        var finished = false
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.CLEAN_PASTE && f.dustRemoved >= 0.98f) {
                    val np = (f.pasteApplied + amount * mult).coerceIn(0f, 1f)
                    if (np >= 0.99f) {
                        finished = true
                        f.copy(pasteApplied = 1f, completed = true)
                    } else {
                        f.copy(pasteApplied = np)
                    }
                } else f
            }
            if (finished) advanceAfterFaultFix(ticket, newFaults) else ticket.copy(faults = newFaults)
        }
        if (finished) showBenchFeedback("Thermals spotless & repasted!", true)
        return finished
    }

    // Part swap
    fun removeOldPart(faultId: String) {
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.PART_SWAP) {
                    f.copy(oldRemoved = true)
                } else f
            }
            ticket.copy(faults = newFaults)
        }
        showBenchFeedback("Faulty component removed", true)
    }

    fun selectReplacementPart(faultId: String, option: String): Boolean {
        var right = false
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.PART_SWAP && f.oldRemoved) {
                    if (option == f.partName) {
                        right = true
                        f.copy(selectedPart = option)
                    } else {
                        f
                    }
                } else f
            }
            if (right) {
                ticket.copy(faults = newFaults)
            } else {
                ticket.copy(faults = newFaults, mistakes = ticket.mistakes + 1)
            }
        }
        if (right) showBenchFeedback("Correct OEM part ready — snap it in!", true)
        else showBenchFeedback("Wrong part! Check the faulty component label", false)
        return right
    }

    fun snapInNewPart(faultId: String): Boolean {
        var done = false
        updateActiveTicket { ticket ->
            val newFaults = ticket.faults.map { f ->
                if (f.id == faultId && !f.completed && f.kind == FaultKind.PART_SWAP && f.selectedPart == f.partName) {
                    done = true
                    f.copy(snappedIn = true, completed = true)
                } else f
            }
            if (done) advanceAfterFaultFix(ticket, newFaults) else ticket.copy(faults = newFaults)
        }
        if (done) showBenchFeedback("Connector seated & locked!", true)
        return done
    }

    private fun advanceAfterFaultFix(ticket: RepairTicket, updatedFaults: List<FaultTask>): RepairTicket {
        val nextIncomplete = updatedFaults.indexOfFirst { !it.completed }
        return if (nextIncomplete == -1) {
            ticket.copy(faults = updatedFaults, currentStep = RepairStep.QA_TEST)
        } else {
            ticket.copy(faults = updatedFaults, activeFaultIndex = nextIncomplete)
        }
    }

    // QA Testing
    fun toggleDevicePower() {
        updateActiveTicket { ticket ->
            if (ticket.currentStep == RepairStep.QA_TEST && !ticket.poweredOn) {
                ticket.copy(poweredOn = true)
            } else ticket
        }
        showBenchFeedback("Device booted — run diagnostic QA tests", true)
    }

    fun runQaCheck(checkId: String, amount: Float): Boolean {
        val mult = GameCatalog.qaSpeedMultiplier(currentWorkshop())
        var passedNow = false
        updateActiveTicket { ticket ->
            if (ticket.currentStep != RepairStep.QA_TEST || !ticket.poweredOn) return@updateActiveTicket ticket
            val newChecks = ticket.qaChecks.map { c ->
                if (c.id == checkId && !c.passed) {
                    val np = (c.progress + amount * mult).coerceIn(0f, 1f)
                    if (np >= 1f) {
                        passedNow = true
                        c.copy(progress = 1f, passed = true)
                    } else {
                        c.copy(progress = np)
                    }
                } else c
            }
            val nextStep = if (newChecks.all { it.passed }) RepairStep.REASSEMBLE else ticket.currentStep
            ticket.copy(qaChecks = newChecks, currentStep = nextStep)
        }
        if (passedNow) showBenchFeedback("QA check passed!", true)
        return passedNow
    }

    // Reassembly
    fun fastenReassemblyScrew() {
        var sealedNow = false
        var completedTicket: RepairTicket? = null
        updateActiveTicket { ticket ->
            if (ticket.currentStep != RepairStep.REASSEMBLE) return@updateActiveTicket ticket
            val nextCount = (ticket.reassemblyScrewsDone + 1).coerceAtMost(ticket.screws.size)
            if (nextCount >= ticket.screws.size) {
                sealedNow = true
                val done = ticket.copy(reassemblyScrewsDone = nextCount, completed = true)
                completedTicket = done
                done
            } else {
                ticket.copy(reassemblyScrewsDone = nextCount)
            }
        }
        if (sealedNow && completedTicket != null) {
            finalizeTicket(completedTicket!!)
        }
    }

    private fun finalizeTicket(ticket: RepairTicket) {
        val ws = currentWorkshop()
        val result = GameCatalog.calculatePayout(ticket, ws)
        val newShiftEarned = _session.value.shiftEarned + result.totalPayout
        val newShiftXp = _session.value.shiftXp + result.xpGain
        val newQualityScores = _session.value.qualityScores + result.qualityScore

        _session.update { s ->
            s.copy(
                shiftEarned = newShiftEarned,
                shiftXp = newShiftXp,
                qualityScores = newQualityScores,
                lastPayout = result,
                feedbackBanner = null
            )
        }

        val newRep = ((ws.reputation * 0.85) + (if (result.perfect) 5.0 else (result.qualityScore / 20.0)) * 0.15)
            .coerceIn(1.0, 5.0)
        val newCash = ws.cash + result.totalPayout
        val newXp = ws.xp + result.xpGain
        val newTotal = ws.totalRepaired + 1L
        val newPerfect = ws.perfectCount + if (result.perfect) 1L else 0L
        val newBest = maxOf(ws.bestShiftCash, newShiftEarned)

        viewModelScope.launch {
            val saveRes = repository.recordRepairAndReward(
                userId = currentUserId,
                deviceName = result.deviceName,
                deviceType = result.category.code,
                scenarioName = ticket.scenarioTitle,
                payout = result.totalPayout,
                xpGain = result.xpGain,
                qualityScore = result.qualityScore,
                durationSec = result.durationSec,
                perfect = result.perfect,
                newCash = newCash,
                newXp = newXp,
                newReputation = newRep,
                newTotalRepaired = newTotal,
                newPerfectCount = newPerfect,
                newBestShiftCash = newBest
            )
            saveRes.onFailure {
                _statusMessage.value = "Repair payout queued offline — sync failed: ${it.localizedMessage}"
            }
        }
    }

    private fun finishSession() {
        timerJob?.cancel()
        val s = _session.value
        val ws = currentWorkshop()
        val avgQ = if (s.qualityScores.isNotEmpty()) s.qualityScores.average().toInt() else 85
        val stars = when {
            avgQ >= 92 -> 3
            avgQ >= 78 -> 2
            else -> 1
        }
        val summary = ShiftSummary(
            title = s.title,
            isScenario = s.isScenario,
            scenarioId = s.scenarioId,
            completedCount = s.completedCount,
            totalTickets = s.tickets.size,
            totalEarned = s.shiftEarned,
            totalXp = s.shiftXp,
            avgQuality = avgQ,
            stars = stars
        )
        _session.update { it.copy(shiftSummary = summary, activeTicketId = null) }

        viewModelScope.launch {
            repository.completeShiftOrScenario(
                userId = currentUserId,
                advanceDay = if (!s.isScenario) ws.day + 1L else null,
                scenarioId = s.scenarioId,
                existingCompleted = ws.completedScenarios,
                shiftEarnings = s.shiftEarned,
                bestShiftCash = ws.bestShiftCash
            )
        }
    }

    private fun startCountdownLoop() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _session.value
                if (s.tickets.isEmpty() || s.shiftSummary != null) break
                val activeId = s.activeTicketId
                if (s.lastPayout != null) continue
                _session.update { state ->
                    val updated = state.tickets.map { t ->
                        if (!t.completed) {
                            val isActive = t.id == activeId
                            val dec = if (isActive) 1 else 0
                            t.copy(
                                remainingTimeSec = (t.remainingTimeSec - dec).coerceAtLeast(0),
                                elapsedSec = t.elapsedSec + if (isActive) 1 else 0
                            )
                        } else t
                    }
                    state.copy(tickets = updated)
                }
            }
        }
    }

    // --- Workshop Upgrades & Settings ---

    fun buyUpgrade(upgrade: UpgradeDefinition) {
        val ws = currentWorkshop()
        val currentLv = ws.upgradeLevel(upgrade.id)
        val cost = upgrade.costForNextLevel(currentLv) ?: return
        if (ws.cash < cost) {
            _statusMessage.value = "Need $${cost - ws.cash} more to upgrade ${upgrade.name}."
            return
        }
        viewModelScope.launch {
            val res = repository.purchaseUpgrade(
                userId = currentUserId,
                upgradeId = upgrade.id,
                newLevel = currentLv + 1,
                newCash = ws.cash - cost,
                currentUpgrades = ws.upgrades
            )
            res.onSuccess {
                _statusMessage.value = "${upgrade.name} upgraded to Lv ${currentLv + 1}!"
            }.onFailure {
                _statusMessage.value = "Upgrade failed: ${it.localizedMessage}"
            }
        }
    }

    fun renameShop(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty() || trimmed.length > 30) {
            _statusMessage.value = "Shop name must be 1–30 characters."
            return
        }
        viewModelScope.launch {
            val res = repository.renameShop(currentUserId, trimmed)
            res.onSuccess { _statusMessage.value = "Workshop renamed to $trimmed" }
                .onFailure { _statusMessage.value = "Rename failed: ${it.localizedMessage}" }
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(currentUserId, enabled)
        }
    }

    fun deleteRepairEntry(repairId: String) {
        viewModelScope.launch {
            repository.clearRepairHistoryItem(currentUserId, repairId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        bannerJob?.cancel()
    }

    private companion object {
        const val TAG = "WorkshopVM"
    }
}
