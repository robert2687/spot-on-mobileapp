package com.example.data.model

/**
 * Centralized Monetization and Pricing Configuration.
 * All prices, referral milestones, and tier parameters can be modified here easily.
 */
object MonetizationConfig {
    // Subscription Pricing (EUR)
    const val PRICE_PREMIUM_MONTHLY = 1.99
    const val PRICE_PREMIUM_YEARLY = 14.99 // ~1.25/mo (saves 37%)
    const val PRICE_LIFETIME = 9.99
    const val PRICE_BUSINESS_MONTHLY = 4.99

    // One-Time Addon Purchases (EUR)
    const val PRICE_ALCOHOL_PACK = 1.49
    const val PRICE_SMOKING_PACK = 1.49
    const val PRICE_MONTHLY_REPORT_PACK = 0.99

    // Referral System Milestones
    const val REFERRALS_FOR_1_MONTH_PREMIUM = 3
    const val REFERRALS_FOR_LIFETIME_PREMIUM = 10

    // Feature Limits
    const val FREE_MAX_GOALS = 3
    const val PREMIUM_MAX_GOALS = 10
    const val BUSINESS_MAX_GOALS = 25

    // Referral Link Base URL
    const val REFERRAL_BASE_URL = "https://spoton.app/ref/"
}

enum class SubscriptionTier {
    FREE,
    PREMIUM_MONTHLY,
    PREMIUM_YEARLY,
    PREMIUM_LIFETIME,
    BUSINESS;

    val isPremiumOrHigher: Boolean
        get() = this != FREE

    val isBusiness: Boolean
        get() = this == BUSINESS

    val isLifetime: Boolean
        get() = this == PREMIUM_LIFETIME

    val displayName: String
        get() = when (this) {
            FREE -> "Free Plan"
            PREMIUM_MONTHLY -> "Premium (Monthly)"
            PREMIUM_YEARLY -> "Premium (Annual)"
            PREMIUM_LIFETIME -> "Premium (Lifetime)"
            BUSINESS -> "Business Pro"
        }
}

enum class AddonPack(val id: String, val title: String, val price: Double, val description: String) {
    ALCOHOL_INSIGHTS(
        id = "addon_alcohol",
        title = "Alcohol Insights & BAC Pack",
        price = MonetizationConfig.PRICE_ALCOHOL_PACK,
        description = "BAC curve estimator, liver recovery milestones, drink calories & hangover cost tracker."
    ),
    SMOKING_REDUCTION(
        id = "addon_smoking",
        title = "Smoking Reduction & Taper Pack",
        price = MonetizationConfig.PRICE_SMOKING_PACK,
        description = "Craving logs, 10-year compounding savings calculator & nicotine reduction taper planner."
    ),
    MONTHLY_REPORT(
        id = "addon_report",
        title = "Executive Audit Report Pack",
        price = MonetizationConfig.PRICE_MONTHLY_REPORT_PACK,
        description = "Multi-month PDF financial comparisons with printable health impact summaries."
    )
}

enum class ThemeStyle(val id: String, val displayName: String, val isPremiumOnly: Boolean) {
    DARK_EMERALD("dark_emerald", "Dark Emerald", false),
    CYBER_NEON("cyber_neon", "Cyber Neon", true),
    LUXE_GOLD("luxe_gold", "Luxe Gold Royal", true),
    MINIMAL_OLED("minimal_oled", "Midnight OLED", true)
}

data class UserSubscriptionState(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val expiresAt: Long? = null, // null if FREE or LIFETIME
    val purchasedAddons: Set<String> = emptySet(),
    val referralCode: String = "SPOTON-" + (1000..9999).random(),
    val referralCount: Int = 0,
    val claimed1MonthReferral: Boolean = false,
    val claimedLifetimeReferral: Boolean = false,
    val referredFriends: List<String> = emptyList(),
    val activeTheme: ThemeStyle = ThemeStyle.DARK_EMERALD,
    val isBusinessModeActive: Boolean = false,
    val activeStaffName: String = "Owner",
    val businessName: String = "SpotOn Hospitality"
) {
    val isPremium: Boolean
        get() = tier.isPremiumOrHigher || hasActiveReward

    val hasActiveReward: Boolean
        get() = (expiresAt != null && expiresAt > System.currentTimeMillis())

    val isBusiness: Boolean
        get() = tier.isBusiness

    fun hasAddon(addon: AddonPack): Boolean {
        return isPremium || purchasedAddons.contains(addon.id)
    }

    val maxGoalsAllowed: Int
        get() = when {
            isBusiness -> MonetizationConfig.BUSINESS_MAX_GOALS
            isPremium -> MonetizationConfig.PREMIUM_MAX_GOALS
            else -> MonetizationConfig.FREE_MAX_GOALS
        }
}

data class SpendingGoal(
    val id: String,
    val title: String,
    val category: String, // "all", "alcohol", "tobacco"
    val targetAmount: Double,
    val period: String = "month", // "month", "week"
    val alertThresholdPercent: Int = 80,
    val isActive: Boolean = true
)

data class BusinessStaffMember(
    val id: String,
    val name: String,
    val role: String, // "Owner", "Manager", "Bartender", "Cashier"
    val shiftLogsCount: Int = 0
)
