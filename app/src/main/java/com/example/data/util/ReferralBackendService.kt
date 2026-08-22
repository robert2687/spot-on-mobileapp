package com.example.data.util

import android.util.Log
import com.example.data.model.MonetizationConfig
import com.example.data.model.ReferralRecord
import com.example.data.model.SubscriptionTier
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * ReferralBackendService — server-authoritative tracking of referral rewards.
 *
 * The security rules (see `/backend/firestore.rules`) ensure users can only
 * credit a referral they're actually the recipient of, and the backend tracks
 * fraud vectors such as self-referral and duplicate code use.
 *
 * Reward logic (mirrors spec & [com.example.data.repository.ExpenseRepository]):
 *   - 3 successful referrals  → 1 month Premium free (granted instantly)
 *   - 10 successful referrals → Lifetime Premium free (granted instantly)
 *   - Referred user gets a 7-day Premium bonus trial instantly on signup.
 *
 * When Firebase is not available (demo/offline) the local repository still
 * awards rewards via [com.example.data.repository.ExpenseRepository.simulateFriendJoined]
 * and [com.example.data.repository.ExpenseRepository.redeemReferralCode] so the
 * feature is fully usable offline.
 */
class ReferralBackendService private constructor() {

    private val db: FirebaseFirestore? by lazy {
        try {
            val klass = Class.forName("com.google.firebase.firestore.FirebaseFirestore")
            klass.getMethod("getInstance").invoke(null) as? FirebaseFirestore
        } catch (t: Throwable) {
            Log.w(TAG, "Firestore unavailable – running local-only referrals", t)
            null
        }
    }

    /**
     * Record a referral: [referredUserId] signed up using [referralCode].
     *
     * Returns a [ReferralResult] describing the reward unlocked for the referrer.
     * This is the single source of truth for referral progress on the backend.
     */
    suspend fun recordReferral(
        referrerUserId: String,
        referredUserId: String,
        referralCode: String
    ): ReferralResult = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext ReferralResult.OfflineSimulated

        if (referrerUserId == referredUserId) {
            return@withContext ReferralResult.Error("You cannot refer yourself.")
        }

        return@withContext try {
            val refId = "${referrerUserId}_$referredUserId"
            val refDoc = firestore.collection("referrals").document(refId).get().await()
            if (refDoc.exists()) {
                return@withContext ReferralResult.AlreadyCounted
            }

            // Write the referral record
            val record = ReferralRecord(
                referrerUserId = referrerUserId,
                referredUserId = referredUserId,
                codeUsed = referralCode
            )
            firestore.collection("referrals").document(refId).set(record).await()

            // Increment referrer's count (atomic)
            val userRef = firestore.collection("users").document(referrerUserId)
            firestore.runTransaction { tx ->
                val snap = tx.get(userRef)
                val current = snap.getLong("referralCount")?.toInt() ?: 0
                val claimed1m = snap.getBoolean("claimed1MonthReferral") ?: false
                val claimedLife = snap.getBoolean("claimedLifetimeReferral") ?: false
                val newCount = current + 1

                tx.update(userRef, "referralCount", newCount)

                when {
                    newCount >= MonetizationConfig.REFERRALS_FOR_LIFETIME_PREMIUM && !claimedLife -> {
                        tx.update(userRef, "claimedLifetimeReferral", true)
                        tx.update(userRef, "tier", SubscriptionTier.PREMIUM_LIFETIME.name)
                        tx.update(userRef, "expiresAt", null)
                    }
                    newCount >= MonetizationConfig.REFERRALS_FOR_1_MONTH_PREMIUM && !claimed1m -> {
                        val expiry = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
                        tx.update(userRef, "claimed1MonthReferral", true)
                        val existingTier = snap.getString("tier") ?: SubscriptionTier.FREE.name
                        if (existingTier == SubscriptionTier.FREE.name) {
                            tx.update(userRef, "tier", SubscriptionTier.PREMIUM_MONTHLY.name)
                        }
                        tx.update(userRef, "expiresAt", expiry)
                    }
                }
            }.await()

            // Reward the referred user too: 7 days Premium trial
            val referredRef = firestore.collection("users").document(referredUserId)
            firestore.runTransaction { tx ->
                val snap = tx.get(referredRef)
                val existingExp = snap.getLong("expiresAt") ?: 0L
                val newExp = maxOf(
                    existingExp,
                    System.currentTimeMillis() +
                        (MonetizationConfig.REFERRAL_SIGNUP_BONUS_DAYS.toLong() * 24 * 60 * 60 * 1000)
                )
                tx.set(
                    referredRef,
                    mapOf(
                        "expiresAt" to newExp,
                        "referredBy" to referrerUserId
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                )
            }.await()

            // Re-read the updated user to determine what reward was unlocked
            val updatedSnap = userRef.get().await()
            val count = updatedSnap.getLong("referralCount")?.toInt() ?: 0
            when {
                count >= MonetizationConfig.REFERRALS_FOR_LIFETIME_PREMIUM ->
                    ReferralResult.LifetimeUnlocked(count)
                count >= MonetizationConfig.REFERRALS_FOR_1_MONTH_PREMIUM ->
                    ReferralResult.MonthUnlocked(count)
                else ->
                    ReferralResult.Progress(count)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "recordReferral failed", t)
            ReferralResult.Error(t.message ?: "Unknown error")
        }
    }

    /**
     * Look up a referrer by their share code. Returns their userId or null.
     */
    suspend fun findReferrerByCode(code: String): String? = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext null
        try {
            val snap = firestore.collection("users")
                .whereEqualTo("referralCode", code.uppercase().trim())
                .limit(1)
                .get()
                .await()
            snap.documents.firstOrNull()?.id
        } catch (t: Throwable) {
            Log.w(TAG, "findReferrerByCode failed", t)
            null
        }
    }

    companion object {
        private const val TAG = "ReferralBackend"

        @Volatile private var INSTANCE: ReferralBackendService? = null
        fun get(): ReferralBackendService =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: ReferralBackendService().also { INSTANCE = it }
            }
    }
}

sealed class ReferralResult {
    object OfflineSimulated : ReferralResult()
    object AlreadyCounted : ReferralResult()
    data class Progress(val currentCount: Int) : ReferralResult()
    data class MonthUnlocked(val currentCount: Int) : ReferralResult()
    data class LifetimeUnlocked(val currentCount: Int) : ReferralResult()
    data class Error(val message: String) : ReferralResult()
}
