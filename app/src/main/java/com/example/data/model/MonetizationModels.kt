package com.example.data.model

/**
 * Centralized Monetization & Pricing Configuration for SpotOn.
 *
 * All prices, referral milestones, feature gates and limits live here so the
 * product team can change pricing or rules in a single place without touching
 * UI, ViewModel or backend code.
 *
 * All prices are in EURO (€) as required by the product spec.
 */
object MonetizationConfig {

    // -------------------------------------------------------------------------
    // SUBSCRIPTION PRICING (EUR) — easy to change
    // -------------------------------------------------------------------------
    /** Premium monthly price — kept within the €1.49 – €2.49 band defined by spec. */
    const val PRICE_PREMIUM_MONTHLY = 1.99
    /** Premium annual price (~€1.25/mo equivalent, 37% saving) – presented as a discount. */
    const val PRICE_PREMIUM_YEARLY = 14.99
    /** One-time lifetime price (spec: €9.99). */
    const val PRICE_LIFETIME = 9.99
    /** Business multi-user tier (spec: €4.99/mo). */
    const val PRICE_BUSINESS_MONTHLY = 4.99

    // -------------------------------------------------------------------------
    // ONE-TIME ADD-ON PACKS (EUR)
    // -------------------------------------------------------------------------
    const val PRICE_ALCOHOL_PACK = 1.49
    const val PRICE_SMOKING_PACK = 1.49
    const val PRICE_MONTHLY_REPORT_PACK = 0.99

    // -------------------------------------------------------------------------
    // REFERRAL MILESTONES (spec-compliant)
    // -------------------------------------------------------------------------
    /** 3 referred friends → 1 month of Premium free (activated instantly). */
    const val REFERRALS_FOR_1_MONTH_PREMIUM = 3
    /** 10 referred friends → Lifetime Premium free (activated instantly). */
    const val REFERRALS_FOR_LIFETIME_PREMIUM = 10
    /** Small bonus awarded to the *new* user who enters a friend's referral code. */
    const val REFERRAL_SIGNUP_BONUS_DAYS = 7

    // -------------------------------------------------------------------------
    // FEATURE LIMITS (free vs premium vs business)
    // -------------------------------------------------------------------------
    const val FREE_MAX_GOALS = 3
    const val PREMIUM_MAX_GOALS = 10
    const val BUSINESS_MAX_GOALS = 25

    // -------------------------------------------------------------------------
    // ADS (non-intrusive)
    // -------------------------------------------------------------------------
    /** No banner ads in daily UI. Interstitial length when shown (millis). */
    const val INTERSTITIAL_AD_DURATION_MS = 5_000L
    /** CSV export is ALWAYS free. Only PDF export triggers an ad for free users. */
    const val ADS_ON_PDF_EXPORT_ONLY = true

    // -------------------------------------------------------------------------
    // REFERRAL / SHARING
    // -------------------------------------------------------------------------
    const val REFERRAL_BASE_URL = "https://spoton.app/ref/"
    const val REFERRAL_SHARE_TITLE = "SpotOn – Track smarter, spend less"
    const val REFERRAL_SHARE_TEXT =
        "Try SpotOn, the friendly spending tracker. Use my code %s and we both get Premium days free!"

    // -------------------------------------------------------------------------
    // CLOUD SYNC
    // -------------------------------------------------------------------------
    const val CLOUD_SYNC_BATCH_INTERVAL_MS = 30_000L
    const val OFFLINE_QUEUE_MAX_RETRIES = 5
}

/**
 * A user's effective entitlement tier.
 *
 * [FREE] — fully functional app (unlimited logs, CSV, basic stats, 3 goals, offline).
 * [PREMIUM_MONTHLY] / [PREMIUM_YEARLY] — recurring Premium (€1.49-€2.49 band).
 * [PREMIUM_LIFETIME] — single-purchase Premium (€9.99).
 * [BUSINESS] — small-business / multi-user plan (€4.99/mo).
 */
enum class SubscriptionTier {
    FREE,
    PREMIUM_MONTHLY,
    PREMIUM_YEARLY,
    PREMIUM_LIFETIME,
    BUSINESS;

    /** True for any paid Premium plan (monthly, yearly or lifetime). */
    val isPremium: Boolean
        get() = this == PREMIUM_MONTHLY || this == PREMIUM_YEARLY || this == PREMIUM_LIFETIME

    /** True for the Business multi-user tier. */
    val isBusiness: Boolean
        get() = this == BUSINESS

    /** True for Lifetime Premium. */
    val isLifetime: Boolean
        get() = this == PREMIUM_LIFETIME

    /** Display name used in UI. */
    val displayName: String
        get() = when (this) {
            FREE -> "Free"
            PREMIUM_MONTHLY -> "Premium (Monthly)"
            PREMIUM_YEARLY -> "Premium (Annual)"
            PREMIUM_LIFETIME -> "Premium (Lifetime)"
            BUSINESS -> "Business Pro"
        }
}

/**
 * One-time purchase add-on packs. Each is optional and can be bought standalone
 * without a subscription. Premium subscribers get all add-ons included for free
 * (see [UserSubscriptionState.hasAddon]).
 */
enum class AddonPack(
    val id: String,
    val title: String,
    val price: Double,
    val description: String,
    val icon: String // "alcohol" | "smoke" | "report"
) {
    ALCOHOL_INSIGHTS(
        id = "addon_alcohol",
        title = "Alcohol Insights Pack",
        price = MonetizationConfig.PRICE_ALCOHOL_PACK,
        description = "BAC estimator, drink calories, hangover cost tracker and liver-recovery milestones.",
        icon = "alcohol"
    ),
    SMOKING_REDUCTION(
        id = "addon_smoking",
        title = "Smoking Reduction Pack",
        price = MonetizationConfig.PRICE_SMOKING_PACK,
        description = "Craving logs, nicotine taper planner, 10-year compound savings calculator.",
        icon = "smoke"
    ),
    MONTHLY_REPORT(
        id = "addon_report",
        title = "Monthly Report Pack",
        price = MonetizationConfig.PRICE_MONTHLY_REPORT_PACK,
        description = "Printable multi-month PDF comparisons with health & financial summaries.",
        icon = "report"
    )
}

/**
 * Visual themes. The default Dark Emerald theme is free; Neon, Gold and OLED Minimal are premium-only.
 */
enum class ThemeStyle(
    val id: String,
    val displayName: String,
    val isPremiumOnly: Boolean
) {
    DARK_EMERALD("dark_emerald", "Dark Emerald (Default)", false),
    CYBER_NEON("cyber_neon", "Cyber Neon", true),
    LUXE_GOLD("luxe_gold", "Luxe Gold", true),
    MINIMAL_OLED("minimal_oled", "Minimal OLED", true)
}

/**
 * Full snapshot of a user's monetization state. Persisted locally (SharedPreferences)
 * and optionally synced to the backend (Firestore) via CloudSyncService.
 *
 * All feature gates should be read from here (or convenience properties below)
 * rather than hard-coded in screens.
 */
data class UserSubscriptionState(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    /** Timestamp (epoch millis) when a time-limited subscription or reward expires.
     *  `null` for FREE and LIFETIME. */
    val expiresAt: Long? = null,
    /** Set of add-on pack IDs owned by the user (in addition to what Premium unlocks). */
    val purchasedAddons: Set<String> = emptySet(),
    /** Unique referral code the user can share. Format: SPOTON-XXXX. */
    val referralCode: String = "SPOTON-" + (1000..9999).random().toString(),
    /** Number of friends who have signed up using the user's referral code. */
    val referralCount: Int = 0,
    /** Whether the 3-friend milestone has already been granted (prevents re-granting). */
    val claimed1MonthReferral: Boolean = false,
    /** Whether the 10-friend lifetime milestone has been granted (prevents re-granting). */
    val claimedLifetimeReferral: Boolean = false,
    /** Friend display names for the referral UI list. */
    val referredFriends: List<String> = emptyList(),
    /** Active UI theme. */
    val activeTheme: ThemeStyle = ThemeStyle.DARK_EMERALD,

    // Business profile
    val isBusinessModeActive: Boolean = false,
    val activeStaffName: String = "Owner",
    val businessName: String = "My Business",

    // Cloud sync
    val isCloudSyncEnabled: Boolean = false,
    val lastCloudSyncAt: Long? = null,
    val cloudSyncPendingCount: Int = 0,

    // Support
    val isPrioritySupportEnabled: Boolean = false,

    // Owned rewards/entitlements derived outside pure tier (referrals, trials).
    /** True if the user is *effectively* a Premium user right now,
     *  considering active referral rewards, trials, or a subscription. */
    val hasActiveEntitlement: Boolean = false
) {
    /** Effective Premium status (paid tier OR active time-limited reward/trial). */
    val isPremium: Boolean
        get() = tier.isPremium || isRewardActive

    /** Effective Business status. */
    val isBusiness: Boolean
        get() = tier.isBusiness

    /** True when a time-limited reward/trial is currently active. */
    val isRewardActive: Boolean
        get() = expiresAt != null && expiresAt > System.currentTimeMillis()

    /** Days remaining until [expiresAt] (0 if none/expired). */
    val daysRemaining: Long
        get() {
            val exp = expiresAt ?: return 0L
            val ms = exp - System.currentTimeMillis()
            return if (ms <= 0) 0L else (ms / (24L * 60L * 60L * 1000L)).coerceAtLeast(1)
        }

    /** Whether a given add-on is unlocked (owned directly, or included in Premium). */
    fun hasAddon(addon: AddonPack): Boolean =
        isPremium || isBusiness || purchasedAddons.contains(addon.id)

    /** Max number of spending goals the current plan allows. */
    val maxGoalsAllowed: Int
        get() = when {
            isBusiness -> MonetizationConfig.BUSINESS_MAX_GOALS
            isPremium -> MonetizationConfig.PREMIUM_MAX_GOALS
            else -> MonetizationConfig.FREE_MAX_GOALS
        }

    // ---- Feature gates (single source of truth) ------------------------------
    val canExportPdf: Boolean get() = isPremium || isBusiness
    val canViewAiInsights: Boolean get() = isPremium || isBusiness
    val canViewAdvancedStats: Boolean get() = isPremium || isBusiness
    val canUseCloudSync: Boolean get() = isPremium || isBusiness
    val canUsePremiumThemes: Boolean get() = isPremium || isBusiness
    val canViewHeatmaps: Boolean get() = isPremium || isBusiness
    val canViewTrends: Boolean get() = true              // FREE: simple trends included
    val canExportCsv: Boolean get() = true              // FREE: always
    val unlimitedLogs: Boolean get() = true             // FREE: always (per spec)
    val canUseOfflineMode: Boolean get() = true         // FREE: always
    val canUseBusinessDashboard: Boolean get() = isBusiness
    val canUseMultiUserLogging: Boolean get() = isBusiness
    val hasPrioritySupport: Boolean get() = isPremium || isBusiness || isPrioritySupportEnabled
    val seesAdsOnPdfExport: Boolean get() = !isPremium && !isBusiness
    val seesAnyInAppAds: Boolean get() = false          // Spec: no banner/daily UI ads
}

/**
 * A user-defined spending goal / cap.
 */
data class SpendingGoal(
    val id: String,
    val title: String,
    val category: String, // "all", "alcohol", "tobacco"
    val targetAmount: Double,
    val period: String = "month", // "month", "week"
    val alertThresholdPercent: Int = 80,
    val isActive: Boolean = true
)

/**
 * Business plan staff member.
 */
data class BusinessStaffMember(
    val id: String,
    val name: String,
    val role: String, // "Owner", "Manager", "Bartender", "Cashier"
    val shiftLogsCount: Int = 0
)

/**
 * Referral record (used by backend sync module).
 */
data class ReferralRecord(
    val referrerUserId: String,
    val referredUserId: String,
    val codeUsed: String,
    val creditedAt: Long = System.currentTimeMillis(),
    val rewardGranted: Boolean = false
)
