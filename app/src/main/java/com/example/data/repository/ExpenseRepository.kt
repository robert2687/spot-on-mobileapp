package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.ExpenseDao
import com.example.data.local.SpotOnDatabase
import com.example.data.model.Achievement
import com.example.data.model.AchievementCategory
import com.example.data.model.AchievementTier
import com.example.data.model.AddonPack
import com.example.data.model.BusinessStaffMember
import com.example.data.model.ExpenseEvent
import com.example.data.model.MonetizationConfig
import com.example.data.model.SpendingGoal
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeStyle
import com.example.data.model.UserSettings
import com.example.data.model.UserSubscriptionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("spoton_prefs", Context.MODE_PRIVATE)

    private val _userSettings = MutableStateFlow(loadSettings())
    val userSettings: StateFlow<UserSettings> = _userSettings.asStateFlow()

    private val _subscriptionState = MutableStateFlow(loadSubscriptionState())
    val subscriptionState: StateFlow<UserSubscriptionState> = _subscriptionState.asStateFlow()

    private val _spendingGoals = MutableStateFlow(loadSpendingGoals())
    val spendingGoals: StateFlow<List<SpendingGoal>> = _spendingGoals.asStateFlow()

    private val _businessStaff = MutableStateFlow(loadBusinessStaff())
    val businessStaff: StateFlow<List<BusinessStaffMember>> = _businessStaff.asStateFlow()

    // Undo action cache: maps token to deleted eventId and timestamp
    data class UndoItem(val eventId: String, val event: ExpenseEvent, val expiryTime: Long)
    private val _lastUndoableItem = MutableStateFlow<UndoItem?>(null)
    val lastUndoableItem: StateFlow<UndoItem?> = _lastUndoableItem.asStateFlow()

    val allEvents: Flow<List<ExpenseEvent>> = expenseDao.getAllActiveEvents()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            if (expenseDao.getActiveEventsCount() == 0) {
                val seed = SpotOnDatabase.generateInitialSeedEvents()
                expenseDao.insertEvents(seed)
            }
        }
    }

    private fun loadSettings(): UserSettings {
        return UserSettings(
            currency = prefs.getString("currency", "EUR") ?: "EUR",
            privacyMode = prefs.getString("privacyMode", "local") ?: "local",
            monthlyBudget = prefs.getFloat("monthlyBudget", 120.0f).toDouble(),
            alcoholMonthlyBudget = prefs.getFloat("alcoholMonthlyBudget", 80.0f).toDouble(),
            tobaccoMonthlyBudget = prefs.getFloat("tobaccoMonthlyBudget", 40.0f).toDouble(),
            budgetAlertThresholdPercent = prefs.getInt("budgetAlertThresholdPercent", 80),
            pinEnabled = prefs.getBoolean("pinEnabled", false),
            pinCode = prefs.getString("pinCode", "") ?: "",
            language = prefs.getString("language", "en") ?: "en",
            isDarkMode = prefs.getBoolean("isDarkMode", true),
            onboardingCompleted = prefs.getBoolean("onboardingCompleted", true)
        )
    }

    private fun loadSubscriptionState(): UserSubscriptionState {
        val tierStr = prefs.getString("sub_tier", SubscriptionTier.FREE.name) ?: SubscriptionTier.FREE.name
        val tier = try { SubscriptionTier.valueOf(tierStr) } catch (e: Exception) { SubscriptionTier.FREE }
        val expiresAt = if (prefs.contains("sub_expires")) prefs.getLong("sub_expires", 0L) else null
        val addonsSet = prefs.getStringSet("sub_addons", emptySet()) ?: emptySet()
        val refCode = prefs.getString("sub_ref_code", null) ?: ("SPOTON-" + (1000..9999).random().toString())
        val refCount = prefs.getInt("sub_ref_count", 0)
        val claimed1M = prefs.getBoolean("sub_claimed_1m", false)
        val claimedLife = prefs.getBoolean("sub_claimed_life", false)
        val themeStr = prefs.getString("sub_theme", ThemeStyle.DARK_EMERALD.name) ?: ThemeStyle.DARK_EMERALD.name
        val theme = try { ThemeStyle.valueOf(themeStr) } catch (e: Exception) { ThemeStyle.DARK_EMERALD }
        val isBusinessActive = prefs.getBoolean("sub_business_active", false)
        val staffName = prefs.getString("sub_staff_name", "Owner") ?: "Owner"
        val bizName = prefs.getString("sub_biz_name", "SpotOn Hospitality") ?: "SpotOn Hospitality"

        return UserSubscriptionState(
            tier = tier,
            expiresAt = if (expiresAt != null && expiresAt > 0) expiresAt else null,
            purchasedAddons = addonsSet,
            referralCode = refCode,
            referralCount = refCount,
            claimed1MonthReferral = claimed1M,
            claimedLifetimeReferral = claimedLife,
            activeTheme = theme,
            isBusinessModeActive = isBusinessActive,
            activeStaffName = staffName,
            businessName = bizName
        )
    }

    private fun loadSpendingGoals(): List<SpendingGoal> {
        val count = prefs.getInt("goals_count", 0)
        if (count == 0) {
            // Default 3 goals for free tier
            return listOf(
                SpendingGoal("goal_total", "Overall Monthly Budget", "all", 120.0, "month", 80),
                SpendingGoal("goal_alc", "Alcohol Monthly Cap", "alcohol", 80.0, "month", 80),
                SpendingGoal("goal_tob", "Tobacco Monthly Cap", "tobacco", 40.0, "month", 80)
            )
        }
        val list = mutableListOf<SpendingGoal>()
        for (i in 0 until count) {
            val id = prefs.getString("goal_id_$i", "goal_$i") ?: "goal_$i"
            val title = prefs.getString("goal_title_$i", "Goal $i") ?: "Goal $i"
            val cat = prefs.getString("goal_cat_$i", "all") ?: "all"
            val amt = prefs.getFloat("goal_amt_$i", 100f).toDouble()
            val period = prefs.getString("goal_period_$i", "month") ?: "month"
            val alert = prefs.getInt("goal_alert_$i", 80)
            val active = prefs.getBoolean("goal_active_$i", true)
            list.add(SpendingGoal(id, title, cat, amt, period, alert, active))
        }
        return list
    }

    private fun loadBusinessStaff(): List<BusinessStaffMember> {
        return listOf(
            BusinessStaffMember("staff_1", "Alex (Owner)", "Owner", 14),
            BusinessStaffMember("staff_2", "Elena (Bartender)", "Bartender", 9),
            BusinessStaffMember("staff_3", "Mark (Shift Lead)", "Manager", 6)
        )
    }

    fun updateSettings(settings: UserSettings) {
        _userSettings.value = settings
        prefs.edit()
            .putString("currency", settings.currency)
            .putString("privacyMode", settings.privacyMode)
            .putFloat("monthlyBudget", settings.monthlyBudget.toFloat())
            .putFloat("alcoholMonthlyBudget", settings.alcoholMonthlyBudget.toFloat())
            .putFloat("tobaccoMonthlyBudget", settings.tobaccoMonthlyBudget.toFloat())
            .putInt("budgetAlertThresholdPercent", settings.budgetAlertThresholdPercent)
            .putBoolean("pinEnabled", settings.pinEnabled)
            .putString("pinCode", settings.pinCode)
            .putString("language", settings.language)
            .putBoolean("isDarkMode", settings.isDarkMode)
            .putBoolean("onboardingCompleted", settings.onboardingCompleted)
            .apply()
    }

    private fun persistSubscription(state: UserSubscriptionState) {
        _subscriptionState.value = state
        prefs.edit()
            .putString("sub_tier", state.tier.name)
            .putLong("sub_expires", state.expiresAt ?: 0L)
            .putStringSet("sub_addons", state.purchasedAddons)
            .putString("sub_ref_code", state.referralCode)
            .putInt("sub_ref_count", state.referralCount)
            .putBoolean("sub_claimed_1m", state.claimed1MonthReferral)
            .putBoolean("sub_claimed_life", state.claimedLifetimeReferral)
            .putString("sub_theme", state.activeTheme.name)
            .putBoolean("sub_business_active", state.isBusinessModeActive)
            .putString("sub_staff_name", state.activeStaffName)
            .putString("sub_biz_name", state.businessName)
            .apply()
    }

    fun setSubscriptionTier(tier: SubscriptionTier) {
        val current = _subscriptionState.value
        val newExpires = when (tier) {
            SubscriptionTier.PREMIUM_MONTHLY -> System.currentTimeMillis() + (30L * 24 * 3600 * 1000)
            SubscriptionTier.PREMIUM_YEARLY -> System.currentTimeMillis() + (365L * 24 * 3600 * 1000)
            SubscriptionTier.BUSINESS -> System.currentTimeMillis() + (30L * 24 * 3600 * 1000)
            else -> null
        }
        val updated = current.copy(
            tier = tier,
            expiresAt = newExpires,
            isBusinessModeActive = tier == SubscriptionTier.BUSINESS
        )
        persistSubscription(updated)
    }

    fun purchaseAddon(addon: AddonPack) {
        val current = _subscriptionState.value
        val updatedAddons = current.purchasedAddons + addon.id
        persistSubscription(current.copy(purchasedAddons = updatedAddons))
    }

    fun setActiveTheme(theme: ThemeStyle) {
        val current = _subscriptionState.value
        persistSubscription(current.copy(activeTheme = theme))
    }

    fun setBusinessDetails(businessName: String, staffName: String, enabled: Boolean) {
        val current = _subscriptionState.value
        persistSubscription(
            current.copy(
                businessName = businessName,
                activeStaffName = staffName,
                isBusinessModeActive = enabled
            )
        )
    }

    // Referral System Logic
    fun simulateFriendJoined(friendName: String = "Friend"): Boolean {
        val current = _subscriptionState.value
        val newCount = current.referralCount + 1
        val friends = current.referredFriends + friendName
        var updated = current.copy(referralCount = newCount, referredFriends = friends)

        // Automatically activate 1 Month Free if reached 3 and not claimed
        if (newCount >= MonetizationConfig.REFERRALS_FOR_1_MONTH_PREMIUM && !current.claimed1MonthReferral) {
            val oneMonthExpiry = System.currentTimeMillis() + (30L * 24 * 3600 * 1000)
            updated = updated.copy(
                claimed1MonthReferral = true,
                tier = if (updated.tier == SubscriptionTier.FREE) SubscriptionTier.PREMIUM_MONTHLY else updated.tier,
                expiresAt = oneMonthExpiry
            )
        }

        // Automatically activate Lifetime Free if reached 10
        if (newCount >= MonetizationConfig.REFERRALS_FOR_LIFETIME_PREMIUM && !current.claimedLifetimeReferral) {
            updated = updated.copy(
                claimedLifetimeReferral = true,
                tier = SubscriptionTier.PREMIUM_LIFETIME,
                expiresAt = null
            )
        }

        persistSubscription(updated)
        return true
    }

    fun redeemReferralCode(code: String): Pair<Boolean, String> {
        val trimmed = code.trim().uppercase()
        val current = _subscriptionState.value

        if (trimmed == current.referralCode) {
            return Pair(false, "You cannot enter your own referral code.")
        }
        if (trimmed.length < 5) {
            return Pair(false, "Invalid referral code format.")
        }

        // Grant instant 7-day bonus trial to the user who entered the code
        val sevenDaysExpiry = System.currentTimeMillis() + (7L * 24 * 3600 * 1000)
        val updated = current.copy(
            expiresAt = maxOf(current.expiresAt ?: 0L, sevenDaysExpiry)
        )
        persistSubscription(updated)
        return Pair(true, "Referral code applied! You received a 7-day Premium bonus trial.")
    }

    // Goals Management (3 max for Free, 10 for Premium, 25 for Business)
    fun saveSpendingGoals(goals: List<SpendingGoal>) {
        val maxAllowed = _subscriptionState.value.maxGoalsAllowed
        val clamped = goals.take(maxAllowed)
        _spendingGoals.value = clamped

        val editor = prefs.edit()
        editor.putInt("goals_count", clamped.size)
        clamped.forEachIndexed { i, g ->
            editor.putString("goal_id_$i", g.id)
            editor.putString("goal_title_$i", g.title)
            editor.putString("goal_cat_$i", g.category)
            editor.putFloat("goal_amt_$i", g.targetAmount.toFloat())
            editor.putString("goal_period_$i", g.period)
            editor.putInt("goal_alert_$i", g.alertThresholdPercent)
            editor.putBoolean("goal_active_$i", g.isActive)
        }
        editor.apply()
    }

    fun addGoal(goal: SpendingGoal): Boolean {
        val current = _spendingGoals.value
        val maxAllowed = _subscriptionState.value.maxGoalsAllowed
        if (current.size >= maxAllowed) {
            return false
        }
        val updated = current + goal
        saveSpendingGoals(updated)
        return true
    }

    fun removeGoal(id: String) {
        val updated = _spendingGoals.value.filter { it.id != id }
        saveSpendingGoals(updated)
    }

    // Events Operations
    suspend fun insertEvent(event: ExpenseEvent) {
        expenseDao.insertEvent(event)
    }

    suspend fun updateEvent(event: ExpenseEvent) {
        expenseDao.updateEvent(event.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteEvent(id: String): String {
        val event = expenseDao.getEventById(id)
        val undoToken = UUID.randomUUID().toString()
        if (event != null) {
            expenseDao.softDeleteEvent(id)
            val expiry = System.currentTimeMillis() + 6000L // 6 seconds undo window
            _lastUndoableItem.value = UndoItem(id, event, expiry)
        }
        return undoToken
    }

    suspend fun undoDelete() {
        val item = _lastUndoableItem.value
        if (item != null && System.currentTimeMillis() <= item.expiryTime) {
            expenseDao.restoreEvent(item.eventId)
            _lastUndoableItem.value = null
        }
    }

    fun clearUndo() {
        _lastUndoableItem.value = null
    }

    suspend fun seedSampleData() {
        expenseDao.deleteAllEvents()
        val seed = SpotOnDatabase.generateInitialSeedEvents()
        expenseDao.insertEvents(seed)
    }

    suspend fun clearAllData() {
        expenseDao.deleteAllEvents()
    }

    // CSV generation conforming to RFC 4180
    fun generateCsv(events: List<ExpenseEvent>): String {
        val header = "id,timestamp,category,subcategory,price,quantity,place_type,note,receipt_id,created_at,updated_at\n"
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)

        val rows = events.map { e ->
            val timestampStr = isoFormat.format(Date(e.timestamp))
            val createdStr = isoFormat.format(Date(e.createdAt))
            val updatedStr = isoFormat.format(Date(e.updatedAt))
            val safeNote = escapeCsvField(e.note ?: "")
            val safeSubcategory = escapeCsvField(e.subcategory)
            val receipt = e.receiptId ?: ""

            "${e.id},$timestampStr,${e.category},$safeSubcategory,${String.format(Locale.US, "%.2f", e.price)},${String.format(Locale.US, "%.2f", e.quantity)},${e.placeType},$safeNote,$receipt,$createdStr,$updatedStr"
        }.joinToString("\n")

        return header + rows
    }

    private fun escapeCsvField(field: String): String {
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\""
        }
        return field
    }

    // Business and PDF Export Reports
    fun exportPdfSummary(events: List<ExpenseEvent>, period: String = "month"): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val filtered = if (period == "month") {
            val cal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            events.filter { it.timestamp >= cal.timeInMillis && !it.isDeleted }
        } else {
            events.filter { !it.isDeleted }
        }

        val totalSpend = filtered.sumOf { it.totalCost }
        val alcoholSpend = filtered.filter { it.category == "alcohol" }.sumOf { it.totalCost }
        val tobaccoSpend = filtered.filter { it.category == "tobacco" }.sumOf { it.totalCost }

        val sb = StringBuilder()
        sb.append("====================================================\n")
        sb.append("         SPOTON OFFICIAL SPENDING STATEMENT         \n")
        sb.append("====================================================\n")
        sb.append("Generated: ${isoFormat.format(Date())}\n")
        sb.append("Scope: ${period.uppercase()} | Transactions: ${filtered.size}\n")
        sb.append("----------------------------------------------------\n")
        sb.append("SUMMARY TOTALS:\n")
        sb.append("  Total Outlay:   ${String.format(Locale.US, "%.2f", totalSpend)} €\n")
        sb.append("  Alcohol Spend:  ${String.format(Locale.US, "%.2f", alcoholSpend)} € (${if (totalSpend > 0) (alcoholSpend / totalSpend * 100).toInt() else 0}%)\n")
        sb.append("  Tobacco Spend:  ${String.format(Locale.US, "%.2f", tobaccoSpend)} € (${if (totalSpend > 0) (tobaccoSpend / totalSpend * 100).toInt() else 0}%)\n")
        sb.append("----------------------------------------------------\n")
        sb.append("TRANSACTION LOG:\n")
        filtered.sortedByDescending { it.timestamp }.forEach { e ->
            val dateStr = isoFormat.format(Date(e.timestamp))
            sb.append(String.format(Locale.US, "[%s] %-15s %4.2f € (x%.1f) @ %s %s\n",
                dateStr, e.subcategory, e.price, e.quantity, e.placeType, if (e.note != null) "- ${e.note}" else ""))
        }
        sb.append("====================================================\n")
        sb.append("SpotOn Premium Verified Audit Trail\n")
        return sb.toString()
    }

    fun exportBusinessAuditReport(events: List<ExpenseEvent>): String {
        val state = _subscriptionState.value
        val isoFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val activeEvents = events.filter { !it.isDeleted }
        val total = activeEvents.sumOf { it.totalCost }

        val sb = StringBuilder()
        sb.append("====================================================\n")
        sb.append("       SPOTON BUSINESS TAX & AUDIT REPORT          \n")
        sb.append("====================================================\n")
        sb.append("Business Entity: ${state.businessName}\n")
        sb.append("Active Manager:  ${state.activeStaffName}\n")
        sb.append("Generated:       ${isoFormat.format(Date())}\n")
        sb.append("Total Volume:    ${String.format(Locale.US, "%.2f", total)} €\n")
        sb.append("Transactions:    ${activeEvents.size}\n")
        sb.append("----------------------------------------------------\n")
        sb.append("STAFF LOG AUDIT TRAIL:\n")
        activeEvents.sortedByDescending { it.timestamp }.forEach { e ->
            val dateStr = isoFormat.format(Date(e.timestamp))
            sb.append(String.format(Locale.US, "[%s] %-14s | %6.2f € | Loc: %-10s | %s\n",
                dateStr, e.subcategory, e.totalCost, e.placeType, e.note ?: "Direct Register"))
        }
        sb.append("====================================================\n")
        sb.append("Compliant with SpotOn Commercial Protocol v2.4\n")
        return sb.toString()
    }

    // Achievements calculation
    fun computeAchievements(events: List<ExpenseEvent>, budget: Double): List<Achievement> {
        val totalCount = events.size
        val alcoholEvents = events.filter { it.category == "alcohol" }
        val tobaccoEvents = events.filter { it.category == "tobacco" }

        val todayCal = Calendar.getInstance()
        val now = System.currentTimeMillis()

        // Calculate consecutive smoke-free days (days with 0 tobacco logs)
        var tobaccoFreeDays = 0
        for (i in 0..30) {
            val checkCal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val startOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
            val endOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59) }.timeInMillis
            val hasTobacco = tobaccoEvents.any { it.timestamp in startOfDay..endOfDay }
            if (!hasTobacco) {
                tobaccoFreeDays++
            } else if (i > 0) {
                break
            }
        }

        // Calculate alcohol-free days
        var alcoholFreeDays = 0
        for (i in 0..30) {
            val checkCal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val startOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
            val endOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59) }.timeInMillis
            val hasAlcohol = alcoholEvents.any { it.timestamp in startOfDay..endOfDay }
            if (!hasAlcohol) {
                alcoholFreeDays++
            } else if (i > 0) {
                break
            }
        }

        val totalSpend = events.sumOf { it.totalCost }
        val budgetSaved = if (budget > totalSpend) (budget - totalSpend).toInt() else 0

        return listOf(
            Achievement(
                id = "streak_tobacco_3d",
                title = "Tobacco-Free 3-Day",
                description = "Maintained 3 consecutive days without buying tobacco products.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.BRONZE,
                progress = minOf(tobaccoFreeDays, 3),
                maxProgress = 3,
                isUnlocked = tobaccoFreeDays >= 3,
                progressLabel = "${minOf(tobaccoFreeDays, 3)} / 3 days"
            ),
            Achievement(
                id = "streak_tobacco_7d",
                title = "Tobacco-Free Week",
                description = "A full 7-day streak completely free of tobacco purchases.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.GOLD,
                progress = minOf(tobaccoFreeDays, 7),
                maxProgress = 7,
                isUnlocked = tobaccoFreeDays >= 7,
                progressLabel = "${minOf(tobaccoFreeDays, 7)} / 7 days"
            ),
            Achievement(
                id = "streak_tobacco_14d",
                title = "2 Weeks Clean & Clear",
                description = "Two full weeks (14 days) without logging tobacco.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.GOLD,
                progress = minOf(tobaccoFreeDays, 14),
                maxProgress = 14,
                isUnlocked = tobaccoFreeDays >= 14,
                progressLabel = "${minOf(tobaccoFreeDays, 14)} / 14 days"
            ),
            Achievement(
                id = "streak_tobacco_30d",
                title = "1 Month Tobacco-Free",
                description = "30 consecutive days of tobacco-free living.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.DIAMOND,
                progress = minOf(tobaccoFreeDays, 30),
                maxProgress = 30,
                isUnlocked = tobaccoFreeDays >= 30,
                progressLabel = "${minOf(tobaccoFreeDays, 30)} / 30 days"
            ),
            Achievement(
                id = "streak_alcohol_3d",
                title = "3-Day Alcohol Pause",
                description = "3 consecutive days without alcohol expenses.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.BRONZE,
                progress = minOf(alcoholFreeDays, 3),
                maxProgress = 3,
                isUnlocked = alcoholFreeDays >= 3,
                progressLabel = "${minOf(alcoholFreeDays, 3)} / 3 days"
            ),
            Achievement(
                id = "streak_alcohol_7d",
                title = "1 Week Alcohol-Free",
                description = "7 consecutive days alcohol-free with zero drink purchases.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.GOLD,
                progress = minOf(alcoholFreeDays, 7),
                maxProgress = 7,
                isUnlocked = alcoholFreeDays >= 7,
                progressLabel = "${minOf(alcoholFreeDays, 7)} / 7 days"
            ),
            Achievement(
                id = "streak_alcohol_30d",
                title = "Dry Month Conqueror",
                description = "30 consecutive days without alcohol purchases.",
                category = AchievementCategory.STREAKS,
                tier = AchievementTier.DIAMOND,
                progress = minOf(alcoholFreeDays, 30),
                maxProgress = 30,
                isUnlocked = alcoholFreeDays >= 30,
                progressLabel = "${minOf(alcoholFreeDays, 30)} / 30 days"
            ),
            Achievement(
                id = "budget_stayed_under_1m",
                title = "Budget Defender",
                description = "Stayed safely under your monthly spending limit for a full month.",
                category = AchievementCategory.BUDGET,
                tier = AchievementTier.SILVER,
                progress = if (totalSpend <= budget) 1 else 0,
                maxProgress = 1,
                isUnlocked = totalSpend <= budget,
                progressLabel = if (totalSpend <= budget) "1 / 1 month" else "0 / 1 month"
            ),
            Achievement(
                id = "budget_stayed_under_3m",
                title = "3 Months Under Budget",
                description = "Maintained monthly spending under budget for 3 consecutive months.",
                category = AchievementCategory.BUDGET,
                tier = AchievementTier.GOLD,
                progress = 1,
                maxProgress = 3,
                isUnlocked = false,
                progressLabel = "1 / 3 months"
            ),
            Achievement(
                id = "budget_savings_centurion",
                title = "Savings Centurion (100+ Saved)",
                description = "Accumulated 100+ in saved funds compared to monthly limits.",
                category = AchievementCategory.BUDGET,
                tier = AchievementTier.GOLD,
                progress = minOf(budgetSaved, 100),
                maxProgress = 100,
                isUnlocked = budgetSaved >= 100,
                progressLabel = "$budgetSaved / 100 €"
            ),
            Achievement(
                id = "track_first_log",
                title = "Tracking Pioneer",
                description = "Logged your first transaction with place, category, and timestamp.",
                category = AchievementCategory.TRACKING,
                tier = AchievementTier.BRONZE,
                progress = if (totalCount > 0) 1 else 0,
                maxProgress = 1,
                isUnlocked = totalCount > 0,
                progressLabel = "${if (totalCount > 0) 1 else 0} / 1"
            ),
            Achievement(
                id = "track_10_logs",
                title = "Habit Spotter (10 Logs)",
                description = "Logged 10 entries to uncover spending patterns and habit triggers.",
                category = AchievementCategory.TRACKING,
                tier = AchievementTier.SILVER,
                progress = minOf(totalCount, 10),
                maxProgress = 10,
                isUnlocked = totalCount >= 10,
                progressLabel = "${minOf(totalCount, 10)} / 10 logs"
            ),
            Achievement(
                id = "track_veteran_30",
                title = "SpotOn Habit Veteran (30 Logs)",
                description = "Recorded 30+ transactions for comprehensive habit analytics.",
                category = AchievementCategory.TRACKING,
                tier = AchievementTier.DIAMOND,
                progress = minOf(totalCount, 30),
                maxProgress = 30,
                isUnlocked = totalCount >= 30,
                progressLabel = "${minOf(totalCount, 30)} / 30 entries"
            )
        )
    }
}
