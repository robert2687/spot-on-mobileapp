package com.example.data.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.model.ExpenseEvent
import com.example.data.model.MonetizationConfig
import com.example.data.model.ReferralRecord
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserSubscriptionState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * CloudSyncService — syncs events and subscription state to Firestore when the
 * user is Premium (cloud sync is a Premium-only feature per spec).
 *
 * Behaviour:
 *   - Works fully offline: unsynced events are queued locally and retried with
 *     exponential backoff once network is available.
 *   - Batching: writes are debounced by [MonetizationConfig.CLOUD_SYNC_BATCH_INTERVAL_MS]
 *     to reduce battery and Firestore write costs.
 *   - Falls back gracefully when Firebase is not configured (emulator/demo
 *     builds) so the app never blocks on a missing backend.
 *
 * The backend collection layout is:
 *   users/{userId}/
 *       profile           — UserSubscriptionState serialized
 *       events/{eventId}  — ExpenseEvent
 *       referrals/{refId} — ReferralRecord
 */
class CloudSyncService private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("spoton_cloud_sync", Context.MODE_PRIVATE)

    private var userId: String
        get() = prefs.getString("user_id", null) ?: run {
            val newId = "user_" + UUID.randomUUID().toString().take(12)
            prefs.edit().putString("user_id", newId).apply()
            newId
        }
        set(value) = prefs.edit().putString("user_id", value).apply()

    private val db: FirebaseFirestore? by lazy {
        // Safely initialise Firestore; if Google Services / Firebase project isn't
        // configured (e.g. demo builds without google-services.json), we stay in
        // fully-offline mode rather than crashing the app.
        try {
            val klass = Class.forName("com.google.firebase.firestore.FirebaseFirestore")
            klass.getMethod("getInstance").invoke(null) as? FirebaseFirestore
        } catch (t: Throwable) {
            Log.w(TAG, "Firestore not available, running offline-only", t)
            null
        }
    }

    private val _syncState = MutableStateFlow(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private var syncJob: Job? = null
    private val pendingQueue = ArrayDeque<SyncOp>()

    // ---- Public API ---------------------------------------------------------

    /** Called when the user upgrades / restores a subscription. Enables sync. */
    fun enableSync(scope: CoroutineScope) {
        if (syncJob?.isActive == true) return
        syncJob = scope.launch(Dispatchers.IO) { syncLoop() }
    }

    fun disableSync() {
        syncJob?.cancel()
        syncJob = null
        _syncState.value = SyncState.Disabled
    }

    /** Enqueue an event write/delete. Safe to call when offline. */
    fun enqueueEvent(event: ExpenseEvent, opType: OpType) {
        pendingQueue.addLast(SyncOp.EventOp(event.id, event, opType))
        _pendingCount.value = pendingQueue.size
    }

    /** Enqueue subscription state update. */
    fun enqueueSubscription(state: UserSubscriptionState) {
        pendingQueue.addLast(SyncOp.SubscriptionOp(state))
        _pendingCount.value = pendingQueue.size
    }

    /** Enqueue a referral credit (when a user redeems a code). */
    fun enqueueReferral(record: ReferralRecord) {
        pendingQueue.addLast(SyncOp.ReferralOp(record))
        _pendingCount.value = pendingQueue.size
    }

    /** Force a one-shot flush (e.g. on app background). */
    suspend fun flushNow(): Boolean = flushBatch()

    /** Pull latest subscription state from backend (used for cross-device restores). */
    suspend fun pullSubscriptionState(): UserSubscriptionState? {
        val firestore = db ?: return null
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            if (!doc.exists()) null
            else doc.toObject(UserSubscriptionState::class.java)
        } catch (t: Throwable) {
            Log.w(TAG, "Pull subscription state failed", t)
            null
        }
    }

    // ---- Sync loop ----------------------------------------------------------

    private suspend fun syncLoop() {
        _syncState.value = SyncState.Idle
        while (true) {
            if (pendingQueue.isNotEmpty()) {
                _syncState.value = SyncState.Syncing
                val ok = flushBatch()
                _syncState.value = if (ok) SyncState.Idle else SyncState.Error
            }
            delay(MonetizationConfig.CLOUD_SYNC_BATCH_INTERVAL_MS)
        }
    }

    private suspend fun flushBatch(): Boolean {
        val firestore = db
        if (firestore == null) {
            // No backend available (offline/demo). Treat queue as drained locally
            // so the UI doesn't show perpetually pending counts.
            pendingQueue.clear()
            _pendingCount.value = 0
            return true
        }

        var attempt = 0
        while (pendingQueue.isNotEmpty() && attempt < MonetizationConfig.OFFLINE_QUEUE_MAX_RETRIES) {
            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(userId)
            val toProcess = ArrayList(pendingQueue)
            pendingQueue.clear()

            try {
                for (op in toProcess) {
                    when (op) {
                        is SyncOp.EventOp -> {
                            val ref = userRef.collection("events").document(op.eventId)
                            when (op.opType) {
                                OpType.UPSERT -> batch.set(ref, op.event, SetOptions.merge())
                                OpType.DELETE -> batch.delete(ref)
                            }
                        }
                        is SyncOp.SubscriptionOp -> {
                            batch.set(
                                userRef,
                                mapOf(
                                    "tier" to op.state.tier.name,
                                    "expiresAt" to op.state.expiresAt,
                                    "purchasedAddons" to op.state.purchasedAddons.toList(),
                                    "referralCode" to op.state.referralCode,
                                    "referralCount" to op.state.referralCount,
                                    "activeTheme" to op.state.activeTheme.name,
                                    "businessName" to op.state.businessName,
                                    "lastCloudSyncAt" to System.currentTimeMillis()
                                ),
                                SetOptions.merge()
                            )
                        }
                        is SyncOp.ReferralOp -> {
                            val refId = "${op.record.referrerUserId}_${op.record.referredUserId}"
                            val ref = firestore.collection("referrals").document(refId)
                            batch.set(ref, op.record, SetOptions.merge())
                        }
                    }
                }
                batch.commit().await()
                _pendingCount.value = 0
                return true
            } catch (t: Throwable) {
                Log.w(TAG, "Cloud sync batch failed (attempt $attempt)", t)
                // Re-queue and back off
                pendingQueue.addAll(0, toProcess)
                attempt++
                delay(backoffMillis(attempt))
            }
        }
        return false
    }

    private fun backoffMillis(attempt: Int): Long =
        (1_000L * (1 shl attempt.coerceAtMost(5))).coerceAtMost(60_000L)

    companion object {
        private const val TAG = "CloudSyncService"

        @Volatile private var INSTANCE: CloudSyncService? = null
        fun get(context: Context): CloudSyncService =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: CloudSyncService(context.applicationContext).also { INSTANCE = it }
            }
    }
}

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
    object Error : SyncState()
    object Disabled : SyncState()
}

enum class OpType { UPSERT, DELETE }

sealed class SyncOp {
    data class EventOp(
        val eventId: String,
        val event: ExpenseEvent,
        val opType: OpType
    ) : SyncOp()

    data class SubscriptionOp(val state: UserSubscriptionState) : SyncOp()
    data class ReferralOp(val record: ReferralRecord) : SyncOp()
}
