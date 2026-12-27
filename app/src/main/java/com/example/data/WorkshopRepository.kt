package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WorkshopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun observeWorkshop(userId: String): Flow<UserWorkshop?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserWorkshop::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRepairHistory(userId: String): Flow<List<RepairRecord>> = flow {
        val path = "users/$userId/repairs"
        emitAll(
            db.collection("users").document(userId).collection("repairs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RepairRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureWorkshopExists(userId: String, defaultName: String = "Circuit Bench"): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = defaultName.trim().take(30).ifBlank { "Circuit Bench" }
                val payload = mapOf(
                    "userId" to uid,
                    "shopName" to safeName,
                    "cash" to 220L,
                    "xp" to 0L,
                    "day" to 1L,
                    "reputation" to 4.2,
                    "totalRepaired" to 0L,
                    "perfectCount" to 0L,
                    "bestShiftCash" to 0L,
                    "hapticsEnabled" to true,
                    "upgrades" to defaultUpgradesMap(),
                    "completedScenarios" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordRepairAndReward(
        userId: String,
        deviceName: String,
        deviceType: String,
        scenarioName: String,
        payout: Long,
        xpGain: Long,
        qualityScore: Int,
        durationSec: Int,
        perfect: Boolean,
        newCash: Long,
        newXp: Long,
        newReputation: Double,
        newTotalRepaired: Long,
        newPerfectCount: Long,
        newBestShiftCash: Long
    ): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeDeviceType = if (deviceType in listOf("PHONE", "COMPUTER", "CONSOLE")) deviceType else "PHONE"
            val userRef = db.collection("users").document(uid)
            val repairRef = userRef.collection("repairs").document()

            val repairPayload = mapOf(
                "deviceName" to deviceName.trim().take(60).ifBlank { "Device" },
                "deviceType" to safeDeviceType,
                "scenarioName" to scenarioName.trim().take(60).ifBlank { "Career Shift" },
                "payout" to payout.coerceIn(0L, 1_000_000L),
                "qualityScore" to qualityScore.toLong().coerceIn(0L, 100L),
                "durationSec" to durationSec.toLong().coerceIn(0L, 36_000L),
                "perfect" to perfect,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(repairRef, repairPayload)
            batch.update(
                userRef,
                mapOf(
                    "cash" to newCash.coerceIn(0L, 100_000_000L),
                    "xp" to newXp.coerceIn(0L, 100_000_000L),
                    "reputation" to newReputation.coerceIn(0.0, 5.0),
                    "totalRepaired" to newTotalRepaired.coerceIn(0L, 1_000_000L),
                    "perfectCount" to newPerfectCount.coerceIn(0L, 1_000_000L),
                    "bestShiftCash" to newBestShiftCash.coerceIn(0L, 100_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun completeShiftOrScenario(
        userId: String,
        advanceDay: Long?,
        scenarioId: String?,
        existingCompleted: List<String>,
        shiftEarnings: Long,
        bestShiftCash: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val updates = mutableMapOf<String, Any>(
                "bestShiftCash" to maxOf(shiftEarnings, bestShiftCash).coerceIn(0L, 100_000_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (advanceDay != null) {
                updates["day"] = advanceDay.coerceIn(1L, 9999L)
            }
            if (!scenarioId.isNullOrBlank()) {
                val merged = (existingCompleted + scenarioId).distinct().take(20)
                updates["completedScenarios"] = merged
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseUpgrade(
        userId: String,
        upgradeId: String,
        newLevel: Int,
        newCash: Long,
        currentUpgrades: Map<String, Long>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(upgradeId in defaultUpgradesMap().keys) { "Unknown upgrade ID: $upgradeId" }
            val safeLevel = newLevel.toLong().coerceIn(1L, 5L)
            val updatedMap = defaultUpgradesMap().toMutableMap().apply {
                putAll(currentUpgrades.filterKeys { it in defaultUpgradesMap().keys })
                put(upgradeId, safeLevel)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "cash" to newCash.coerceIn(0L, 100_000_000L),
                    "upgrades" to updatedMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun renameShop(userId: String, newName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeName = newName.trim()
            require(safeName.length in 1..30) { "Shop name must be between 1 and 30 characters" }
            db.collection("users").document(uid).update(
                mapOf(
                    "shopName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setHapticsEnabled(userId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid).update(
                mapOf(
                    "hapticsEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearRepairHistoryItem(userId: String, repairId: String): Result<Unit> {
        val path = "users/$userId/repairs/$repairId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(repairId.isNotBlank()) { "Repair ID must not be blank" }
            db.collection("users").document(uid).collection("repairs").document(repairId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
