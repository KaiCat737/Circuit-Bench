package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserWorkshop(
    val userId: String = "",
    val shopName: String = "Circuit Bench",
    val cash: Long = 180L,
    val xp: Long = 0L,
    val day: Long = 1L,
    val reputation: Double = 4.2,
    val totalRepaired: Long = 0L,
    val perfectCount: Long = 0L,
    val bestShiftCash: Long = 0L,
    val hapticsEnabled: Boolean = true,
    val upgrades: Map<String, Long> = defaultUpgradesMap(),
    val completedScenarios: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun upgradeLevel(id: String): Int = (upgrades[id] ?: 1L).toInt().coerceIn(1, 5)
    fun workshopLevel(): Int = (1 + (xp / 250L).toInt()).coerceAtLeast(1)
    fun xpInCurrentLevel(): Int = (xp % 250L).toInt()
}

@Keep
@IgnoreExtraProperties
data class RepairRecord(
    @DocumentId val id: String = "",
    val deviceName: String = "",
    val deviceType: String = "PHONE",
    val scenarioName: String = "",
    val payout: Long = 0L,
    val qualityScore: Long = 0L,
    val durationSec: Long = 0L,
    val perfect: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun defaultUpgradesMap(): Map<String, Long> = mapOf(
    "driver" to 1L,
    "solder" to 1L,
    "multimeter" to 1L,
    "cleaner" to 1L,
    "mat" to 1L,
    "parts" to 1L,
    "qa_dock" to 1L,
    "express" to 1L
)
