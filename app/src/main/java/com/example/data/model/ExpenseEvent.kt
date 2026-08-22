package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "events")
data class ExpenseEvent(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // "alcohol" or "tobacco"
    val subcategory: String, // "Beer", "Wine", "Pack", "Cocktail", etc.
    val price: Double,
    val quantity: Double = 1.0,
    val placeType: String = "other", // "bar", "shop", "restaurant", "home", "gas_station", "other"
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val note: String? = null,
    val receiptId: String? = null,
    val syncStatus: String = "synced", // "pending", "synced", "failed"
    val deletedAt: Long? = null, // for soft delete & undo
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalCost: Double
        get() = price * quantity

    val isDeleted: Boolean
        get() = deletedAt != null
}

data class UserSettings(
    val currency: String = "EUR",
    val privacyMode: String = "local", // "local", "cloud", "anonymized"
    val monthlyBudget: Double = 120.0,
    val alcoholMonthlyBudget: Double = 80.0,
    val tobaccoMonthlyBudget: Double = 40.0,
    val budgetAlertThresholdPercent: Int = 80,
    val pinEnabled: Boolean = false,
    val pinCode: String = "",
    val language: String = "en", // "en", "sk", "de", "es"
    val isDarkMode: Boolean = true,
    val onboardingCompleted: Boolean = true
)

data class PresetItem(
    val name: String,
    val category: String, // "alcohol" | "tobacco"
    val defaultPrice: Double,
    val defaultPlace: String = "bar"
)

enum class AchievementTier {
    BRONZE, SILVER, GOLD, DIAMOND
}

enum class AchievementCategory {
    ALL, STREAKS, BUDGET, TRACKING
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val tier: AchievementTier,
    val progress: Int,
    val maxProgress: Int,
    val isUnlocked: Boolean,
    val progressLabel: String
)
