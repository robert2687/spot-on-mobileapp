package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SpotOnDatabase
import com.example.data.model.Achievement
import com.example.data.model.AchievementCategory
import com.example.data.model.AddonPack
import com.example.data.model.BusinessStaffMember
import com.example.data.model.ExpenseEvent
import com.example.data.model.PresetItem
import com.example.data.model.SpendingGoal
import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeStyle
import com.example.data.model.UserSettings
import com.example.data.model.UserSubscriptionState
import com.example.data.repository.ExpenseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class NavigationTab {
    HOME, TIMELINE, INSIGHTS, EXPORT
}

enum class PeriodFilter {
    WEEK, MONTH, YEAR
}

data class DailyTrendPoint(
    val dayNumber: Int,
    val dateLabel: String,
    val totalAmount: Double,
    val alcoholAmount: Double,
    val tobaccoAmount: Double
)

data class HeatmapCell(
    val dayOfWeek: Int, // 0 = Mon, 6 = Sun
    val timeSlotIndex: Int, // 0 = Morning(6-12), 1 = Afternoon(12-18), 2 = Evening(18-24), 3 = Night(0-6)
    val amount: Double,
    val count: Int
)

data class ToastMessage(
    val text: String,
    val showUndo: Boolean = false,
    val actionText: String? = null
)

class SpotOnViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SpotOnDatabase.getDatabase(application)
    private val repository = ExpenseRepository(db.expenseDao(), application)

    val userSettings: StateFlow<UserSettings> = repository.userSettings
    val subscriptionState: StateFlow<UserSubscriptionState> = repository.subscriptionState
    val spendingGoals: StateFlow<List<SpendingGoal>> = repository.spendingGoals
    val businessStaff: StateFlow<List<BusinessStaffMember>> = repository.businessStaff
    val lastUndoableItem = repository.lastUndoableItem

    // Navigation and Modals State
    private val _currentTab = MutableStateFlow(NavigationTab.HOME)
    val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

    private val _showQuickAddSheet = MutableStateFlow(false)
    val showQuickAddSheet: StateFlow<Boolean> = _showQuickAddSheet.asStateFlow()

    private val _showReceiptScanner = MutableStateFlow(false)
    val showReceiptScanner: StateFlow<Boolean> = _showReceiptScanner.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _showBudgetDialog = MutableStateFlow(false)
    val showBudgetDialog: StateFlow<Boolean> = _showBudgetDialog.asStateFlow()

    private val _showPaywallSheet = MutableStateFlow(false)
    val showPaywallSheet: StateFlow<Boolean> = _showPaywallSheet.asStateFlow()

    private val _showStripePaymentSheet = MutableStateFlow(false)
    val showStripePaymentSheet: StateFlow<Boolean> = _showStripePaymentSheet.asStateFlow()

    private val _showReferralSheet = MutableStateFlow(false)
    val showReferralSheet: StateFlow<Boolean> = _showReferralSheet.asStateFlow()

    private val _showBusinessSheet = MutableStateFlow(false)
    val showBusinessSheet: StateFlow<Boolean> = _showBusinessSheet.asStateFlow()

    private val _showAddonSheet = MutableStateFlow(false)
    val showAddonSheet: StateFlow<Boolean> = _showAddonSheet.asStateFlow()

    private val _showGoalManagerDialog = MutableStateFlow(false)
    val showGoalManagerDialog: StateFlow<Boolean> = _showGoalManagerDialog.asStateFlow()

    private val _showInterstitialAd = MutableStateFlow(false)
    val showInterstitialAd: StateFlow<Boolean> = _showInterstitialAd.asStateFlow()

    private val _isPinLocked = MutableStateFlow(false)
    val isPinLocked: StateFlow<Boolean> = _isPinLocked.asStateFlow()

    private val _toastMessage = MutableStateFlow<ToastMessage?>(null)
    val toastMessage: StateFlow<ToastMessage?> = _toastMessage.asStateFlow()

    // Timeline Filter State
    private val _timelineSearch = MutableStateFlow("")
    val timelineSearch: StateFlow<String> = _timelineSearch.asStateFlow()

    private val _timelineCategoryFilter = MutableStateFlow("all") // all, alcohol, tobacco
    val timelineCategoryFilter: StateFlow<String> = _timelineCategoryFilter.asStateFlow()

    private val _timelinePeriodFilter = MutableStateFlow("all") // all, month, 7days
    val timelinePeriodFilter: StateFlow<String> = _timelinePeriodFilter.asStateFlow()

    // Insights State
    private val _insightsPeriod = MutableStateFlow(PeriodFilter.MONTH)
    val insightsPeriod: StateFlow<PeriodFilter> = _insightsPeriod.asStateFlow()

    private val _achievementFilter = MutableStateFlow(AchievementCategory.ALL)
    val achievementFilter: StateFlow<AchievementCategory> = _achievementFilter.asStateFlow()

    private val _onlyUnlockedAchievements = MutableStateFlow(false)
    val onlyUnlockedAchievements: StateFlow<Boolean> = _onlyUnlockedAchievements.asStateFlow()

    // Quick Add Form State
    private val _quickAddCategory = MutableStateFlow("alcohol")
    val quickAddCategory: StateFlow<String> = _quickAddCategory.asStateFlow()

    private val _quickAddSubcategory = MutableStateFlow("Beer")
    val quickAddSubcategory: StateFlow<String> = _quickAddSubcategory.asStateFlow()

    private val _quickAddPrice = MutableStateFlow("2.50")
    val quickAddPrice: StateFlow<String> = _quickAddPrice.asStateFlow()

    private val _quickAddQuantity = MutableStateFlow(1.0)
    val quickAddQuantity: StateFlow<Double> = _quickAddQuantity.asStateFlow()

    private val _quickAddPlace = MutableStateFlow("bar")
    val quickAddPlace: StateFlow<String> = _quickAddPlace.asStateFlow()

    private val _quickAddNote = MutableStateFlow("")
    val quickAddNote: StateFlow<String> = _quickAddNote.asStateFlow()

    private val _editingEventId = MutableStateFlow<String?>(null)
    val editingEventId: StateFlow<String?> = _editingEventId.asStateFlow()

    private var toastJob: Job? = null

    // Presets
    val alcoholPresets = listOf(
        PresetItem("Beer", "alcohol", 2.50, "bar"),
        PresetItem("Pint", "alcohol", 5.00, "bar"),
        PresetItem("Wine Glass", "alcohol", 5.00, "restaurant"),
        PresetItem("Bottle", "alcohol", 12.00, "shop"),
        PresetItem("Cocktail", "alcohol", 9.00, "bar"),
        PresetItem("6-Pack Beer", "alcohol", 8.50, "shop"),
        PresetItem("Spirits Shot", "alcohol", 4.00, "bar")
    )

    val tobaccoPresets = listOf(
        PresetItem("Pack", "tobacco", 4.50, "shop"),
        PresetItem("Cigarettes", "tobacco", 9.20, "shop"),
        PresetItem("Rolling Tobacco", "tobacco", 8.50, "shop"),
        PresetItem("Vape Pod", "tobacco", 6.50, "shop"),
        PresetItem("Cigar", "tobacco", 12.00, "shop"),
        PresetItem("Snus/Pouch", "tobacco", 5.50, "gas_station")
    )

    // Events flow from DB
    val events: StateFlow<List<ExpenseEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if (userSettings.value.pinEnabled && userSettings.value.pinCode.isNotBlank()) {
            _isPinLocked.value = true
        }
    }

    // Navigation & Modal Actions
    fun setTab(tab: NavigationTab) {
        _currentTab.value = tab
    }

    fun openQuickAdd() {
        _editingEventId.value = null
        _quickAddCategory.value = "alcohol"
        _quickAddSubcategory.value = "Beer"
        _quickAddPrice.value = "2.50"
        _quickAddQuantity.value = 1.0
        _quickAddPlace.value = "bar"
        _quickAddNote.value = ""
        _showQuickAddSheet.value = true
    }

    fun closeQuickAdd() {
        _showQuickAddSheet.value = false
        _editingEventId.value = null
    }

    fun openReceiptScanner() {
        _showReceiptScanner.value = true
    }

    fun closeReceiptScanner() {
        _showReceiptScanner.value = false
    }

    fun openSettings() {
        _showSettingsSheet.value = true
    }

    fun closeSettings() {
        _showSettingsSheet.value = false
    }

    fun openBudgetDialog() {
        _showBudgetDialog.value = true
    }

    fun closeBudgetDialog() {
        _showBudgetDialog.value = false
    }

    fun openPaywall() {
        _showPaywallSheet.value = true
    }

    fun closePaywall() {
        _showPaywallSheet.value = false
    }

    fun openStripeCheckoutForTier(tier: SubscriptionTier) {
        com.example.data.util.StripePaymentService.startTierCheckout(tier)
        _showStripePaymentSheet.value = true
    }

    fun openStripeCheckoutForAddon(addon: AddonPack) {
        com.example.data.util.StripePaymentService.startAddonCheckout(addon)
        _showStripePaymentSheet.value = true
    }

    fun closeStripePaymentSheet() {
        _showStripePaymentSheet.value = false
        com.example.data.util.StripePaymentService.resetCheckout()
    }

    fun onStripePaymentConfirmed(tier: SubscriptionTier?, addon: AddonPack?) {
        if (tier != null) {
            repository.setSubscriptionTier(tier)
            showToast("Stripe Payment Succeeded: Welcome to ${tier.displayName}!")
        }
        if (addon != null) {
            repository.purchaseAddon(addon)
            showToast("Stripe Payment Succeeded: Unlocked ${addon.title}!")
        }
    }

    fun openReferralSheet() {
        _showReferralSheet.value = true
    }

    fun closeReferralSheet() {
        _showReferralSheet.value = false
    }

    fun openBusinessSheet() {
        _showBusinessSheet.value = true
    }

    fun closeBusinessSheet() {
        _showBusinessSheet.value = false
    }

    fun openAddonSheet() {
        _showAddonSheet.value = true
    }

    fun closeAddonSheet() {
        _showAddonSheet.value = false
    }

    fun openGoalManagerDialog() {
        _showGoalManagerDialog.value = true
    }

    fun closeGoalManagerDialog() {
        _showGoalManagerDialog.value = false
    }

    fun openInterstitialAd() {
        _showInterstitialAd.value = true
    }

    fun closeInterstitialAd() {
        _showInterstitialAd.value = false
    }

    // Monetization Handlers
    fun upgradeSubscription(tier: SubscriptionTier) {
        repository.setSubscriptionTier(tier)
        showToast("Welcome to ${tier.displayName}!")
    }

    fun unlockAddon(addon: AddonPack) {
        repository.purchaseAddon(addon)
        showToast("Unlocked: ${addon.title}")
    }

    fun setActiveTheme(theme: ThemeStyle) {
        repository.setActiveTheme(theme)
        showToast("Theme changed to ${theme.displayName}")
    }

    private val _referralRedeemResult = MutableStateFlow<Pair<Boolean, String>?>(null)
    val referralRedeemResult: StateFlow<Pair<Boolean, String>?> = _referralRedeemResult.asStateFlow()

    /** Simulate a referred friend installing & signing up. Rewards activate instantly. */
    fun simulateFriendJoined(friendName: String) {
        viewModelScope.launch {
            val outcome = repository.recordFriendJoined(friendName)
            showToast(outcome.message)
        }
    }

    /** Redeem a friend's referral code. Grants 7-day Premium bonus instantly. */
    fun redeemFriendReferral(code: String) {
        viewModelScope.launch {
            val result = repository.redeemReferralCode(code)
            _referralRedeemResult.value = result
            showToast(result.second)
        }
    }

    fun consumeReferralRedeemResult() {
        _referralRedeemResult.value = null
    }

    fun updateBusinessConfig(businessName: String, staffName: String, enabled: Boolean) {
        repository.setBusinessDetails(businessName, staffName, enabled)
        showToast("Business profile updated")
    }

    fun getStaffMembers(): List<BusinessStaffMember> {
        return repository.businessStaff.value
    }

    fun getBusinessAuditReport(): String {
        return repository.exportBusinessAuditReport(events.value)
    }

    fun getExportPdf(selectedPeriod: String = "month"): String {
        return repository.exportPdfSummary(events.value, selectedPeriod)
    }

    fun addSpendingGoal(goal: SpendingGoal): Boolean {
        val success = repository.addGoal(goal)
        if (success) {
            showToast("Goal added: ${goal.title}")
        } else {
            showToast("Goal limit reached for your plan")
        }
        return success
    }

    fun removeSpendingGoal(id: String) {
        repository.removeGoal(id)
        showToast("Goal removed")
    }

    // PIN Handlers
    fun verifyPin(enteredPin: String): Boolean {
        val currentPin = userSettings.value.pinCode
        if (enteredPin == currentPin) {
            _isPinLocked.value = false
            return true
        }
        return false
    }

    fun setPin(pin: String, enabled: Boolean) {
        val updated = userSettings.value.copy(pinCode = pin, pinEnabled = enabled)
        repository.updateSettings(updated)
        if (!enabled) {
            _isPinLocked.value = false
        }
        showToast(if (enabled) "PIN Lock Enabled" else "PIN Lock Disabled")
    }

    // Quick Add Field Setters
    fun setQuickAddCategory(category: String) {
        _quickAddCategory.value = category
        if (category == "alcohol") {
            _quickAddSubcategory.value = "Beer"
            _quickAddPrice.value = "2.50"
            _quickAddPlace.value = "bar"
        } else {
            _quickAddSubcategory.value = "Pack"
            _quickAddPrice.value = "4.50"
            _quickAddPlace.value = "shop"
        }
    }

    fun selectPreset(preset: PresetItem) {
        _quickAddSubcategory.value = preset.name
        _quickAddPrice.value = String.format(Locale.US, "%.2f", preset.defaultPrice)
        _quickAddPlace.value = preset.defaultPlace
    }

    fun setQuickAddSubcategory(sub: String) {
        _quickAddSubcategory.value = sub
    }

    fun setQuickAddPrice(price: String) {
        _quickAddPrice.value = price
    }

    fun incrementQuantity() {
        _quickAddQuantity.value = _quickAddQuantity.value + 1.0
    }

    fun decrementQuantity() {
        if (_quickAddQuantity.value > 1.0) {
            _quickAddQuantity.value = _quickAddQuantity.value - 1.0
        }
    }

    fun setQuickAddPlace(place: String) {
        _quickAddPlace.value = place
    }

    fun setQuickAddNote(note: String) {
        _quickAddNote.value = note
    }

    fun applyQuickAmount(amount: Double) {
        _quickAddPrice.value = String.format(Locale.US, "%.2f", amount)
    }

    fun addAmountIncrement(delta: Double) {
        val cur = _quickAddPrice.value.toDoubleOrNull() ?: 0.0
        val next = maxOf(0.0, cur + delta)
        _quickAddPrice.value = String.format(Locale.US, "%.2f", next)
    }

    fun applyReceiptScan(item: String, price: Double, category: String, place: String, note: String) {
        _quickAddCategory.value = category
        _quickAddSubcategory.value = item
        _quickAddPrice.value = String.format(Locale.US, "%.2f", price)
        _quickAddQuantity.value = 1.0
        _quickAddPlace.value = place
        _quickAddNote.value = note
        _showQuickAddSheet.value = true
    }

    fun openEditEvent(event: ExpenseEvent) {
        _editingEventId.value = event.id
        _quickAddCategory.value = event.category
        _quickAddSubcategory.value = event.subcategory
        _quickAddPrice.value = String.format(Locale.US, "%.2f", event.price)
        _quickAddQuantity.value = event.quantity
        _quickAddPlace.value = event.placeType
        _quickAddNote.value = event.note ?: ""
        _showQuickAddSheet.value = true
    }

    fun saveCurrentPurchase() {
        val priceDouble = _quickAddPrice.value.toDoubleOrNull() ?: 0.0
        if (priceDouble <= 0.0) {
            showToast("Please enter a valid price")
            return
        }

        viewModelScope.launch {
            val editId = _editingEventId.value
            val currentStaff = subscriptionState.value.activeStaffName
            if (editId != null) {
                val existing = events.value.firstOrNull { it.id == editId }
                if (existing != null) {
                    val updated = existing.copy(
                        category = _quickAddCategory.value,
                        subcategory = _quickAddSubcategory.value,
                        price = priceDouble,
                        quantity = _quickAddQuantity.value,
                        placeType = _quickAddPlace.value,
                        note = _quickAddNote.value.ifBlank { null }
                    )
                    repository.updateEvent(updated)
                    showToast("Purchase updated")
                }
            } else {
                val newEvent = ExpenseEvent(
                    id = UUID.randomUUID().toString(),
                    timestamp = System.currentTimeMillis(),
                    category = _quickAddCategory.value,
                    subcategory = _quickAddSubcategory.value,
                    price = priceDouble,
                    quantity = _quickAddQuantity.value,
                    placeType = _quickAddPlace.value,
                    note = if (subscriptionState.value.isBusinessModeActive) {
                        "[Staff: $currentStaff] " + _quickAddNote.value.trim()
                    } else {
                        _quickAddNote.value.ifBlank { null }
                    }
                )
                repository.insertEvent(newEvent)
                showToast("Purchase logged successfully")
            }
            closeQuickAdd()
        }
    }

    fun deleteEvent(event: ExpenseEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event.id)
            showUndoToast("Deleted ${event.subcategory}", true, "Undo")
        }
    }

    fun undoLastDelete() {
        viewModelScope.launch {
            repository.undoDelete()
            showToast("Restored purchase")
        }
    }

    // Filter Setters
    fun setTimelineSearch(q: String) {
        _timelineSearch.value = q
    }

    fun setTimelineCategoryFilter(cat: String) {
        _timelineCategoryFilter.value = cat
    }

    fun setTimelinePeriodFilter(p: String) {
        _timelinePeriodFilter.value = p
    }

    fun setInsightsPeriod(p: PeriodFilter) {
        _insightsPeriod.value = p
    }

    fun setAchievementFilter(cat: AchievementCategory) {
        _achievementFilter.value = cat
    }

    fun toggleOnlyUnlockedAchievements() {
        _onlyUnlockedAchievements.value = !_onlyUnlockedAchievements.value
    }

    // Settings Updates
    fun updateMonthlyBudget(total: Double, alcohol: Double, tobacco: Double) {
        val updated = userSettings.value.copy(
            monthlyBudget = total,
            alcoholMonthlyBudget = alcohol,
            tobaccoMonthlyBudget = tobacco
        )
        repository.updateSettings(updated)
        showToast("Monthly budgets updated")
    }

    fun updateLanguage(lang: String) {
        repository.updateSettings(userSettings.value.copy(language = lang))
    }

    fun updateCurrency(curr: String) {
        repository.updateSettings(userSettings.value.copy(currency = curr))
    }

    fun updatePrivacyMode(mode: String) {
        repository.updateSettings(userSettings.value.copy(privacyMode = mode))
        showToast("Privacy mode set to ${if (mode == "local") "Local-Only" else "Encrypted Cloud"}")
    }

    fun resetWithSampleData() {
        viewModelScope.launch {
            repository.seedSampleData()
            showToast("Loaded realistic demo history")
        }
    }

    fun clearAllUserData() {
        viewModelScope.launch {
            repository.clearAllData()
            showToast("All logs and goals cleared")
        }
    }

    // Toast helpers
    private fun showToast(text: String) {
        toastJob?.cancel()
        _toastMessage.value = ToastMessage(text, false, null)
        toastJob = viewModelScope.launch {
            delay(3000)
            _toastMessage.value = null
        }
    }

    private fun showUndoToast(text: String, showUndo: Boolean, actionText: String?) {
        toastJob?.cancel()
        _toastMessage.value = ToastMessage(text, showUndo, actionText)
        toastJob = viewModelScope.launch {
            delay(5000)
            _toastMessage.value = null
        }
    }

    // Export Helpers
    fun getExportCsv(selectedPeriod: String = "month"): String {
        val filtered = when (selectedPeriod) {
            "month" -> getThisMonthEvents(events.value)
            "7days" -> getLastNDaysEvents(events.value, 7)
            else -> events.value
        }
        val builder = StringBuilder("id,timestamp_utc,iso_date,category,subcategory,unit_price,quantity,total_cost,place_type,notes\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        filtered.forEach { e ->
            builder.append("${e.id},")
            builder.append("${e.timestamp},")
            builder.append("${sdf.format(Date(e.timestamp))},")
            builder.append("${e.category},")
            builder.append("\"${e.subcategory.replace("\"", "\"\"")}\",")
            builder.append("${e.price},")
            builder.append("${e.quantity},")
            builder.append("${e.totalCost},")
            builder.append("${e.placeType},")
            builder.append("\"${(e.note ?: "").replace("\"", "\"\"")}\"\n")
        }
        return builder.toString()
    }

    fun getExportJson(selectedPeriod: String = "month"): String {
        val filtered = when (selectedPeriod) {
            "month" -> getThisMonthEvents(events.value)
            "7days" -> getLastNDaysEvents(events.value, 7)
            else -> events.value
        }
        val builder = StringBuilder("[\n")
        filtered.forEachIndexed { index, e ->
            builder.append("  {\n")
            builder.append("    \"id\": \"${e.id}\",\n")
            builder.append("    \"timestamp\": ${e.timestamp},\n")
            builder.append("    \"category\": \"${e.category}\",\n")
            builder.append("    \"subcategory\": \"${e.subcategory}\",\n")
            builder.append("    \"price\": ${e.price},\n")
            builder.append("    \"quantity\": ${e.quantity},\n")
            builder.append("    \"place\": \"${e.placeType}\",\n")
            builder.append("    \"note\": ${if (e.note != null) "\"${e.note}\"" else "null"}\n")
            builder.append("  }${if (index < filtered.size - 1) "," else ""}\n")
        }
        builder.append("]")
        return builder.toString()
    }

    // Calculations Helpers
    fun getThisMonthEvents(allEvents: List<ExpenseEvent>): List<ExpenseEvent> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val startOfMonth = cal.timeInMillis

        cal.add(Calendar.MONTH, 1)
        val endOfMonth = cal.timeInMillis

        return allEvents.filter { it.timestamp in startOfMonth until endOfMonth }
    }

    fun getTodayEvents(allEvents: List<ExpenseEvent>): List<ExpenseEvent> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfDay = cal.timeInMillis
        return allEvents.filter { it.timestamp >= startOfDay }
    }

    fun getLastNDaysEvents(allEvents: List<ExpenseEvent>, days: Int): List<ExpenseEvent> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        val start = cal.timeInMillis
        return allEvents.filter { it.timestamp >= start }
    }

    fun getDaysLeftInMonth(): Int {
        val cal = Calendar.getInstance()
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return maxOf(0, maxDays - currentDay)
    }

    fun get30DayTrend(allEvents: List<ExpenseEvent>): List<DailyTrendPoint> {
        val result = mutableListOf<DailyTrendPoint>()
        val cal = Calendar.getInstance()
        val now = System.currentTimeMillis()
        val fmt = SimpleDateFormat("d", Locale.US)

        for (i in 29 downTo 0) {
            val checkCal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val start = checkCal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
            val end = checkCal.apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59) }.timeInMillis

            val dayEvents = allEvents.filter { it.timestamp in start..end }
            val alcoholTotal = dayEvents.filter { it.category == "alcohol" }.sumOf { it.totalCost }
            val tobaccoTotal = dayEvents.filter { it.category == "tobacco" }.sumOf { it.totalCost }
            val total = alcoholTotal + tobaccoTotal

            result.add(
                DailyTrendPoint(
                    dayNumber = checkCal.get(Calendar.DAY_OF_MONTH),
                    dateLabel = fmt.format(checkCal.time),
                    totalAmount = total,
                    alcoholAmount = alcoholTotal,
                    tobaccoAmount = tobaccoTotal
                )
            )
        }
        return result
    }

    fun getHeatmapData(allEvents: List<ExpenseEvent>): List<HeatmapCell> {
        val cells = mutableListOf<HeatmapCell>()
        val cal = Calendar.getInstance()

        // 7 days (0 = Mon, 6 = Sun), 4 time slots
        for (day in 0..6) {
            for (slot in 0..3) {
                var total = 0.0
                var count = 0

                allEvents.forEach { e ->
                    cal.timeInMillis = e.timestamp
                    val dayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Monday = 0, Sunday = 6
                    val hour = cal.get(Calendar.HOUR_OF_DAY)
                    val eventSlot = when (hour) {
                        in 6..11 -> 0 // Morning (6-12)
                        in 12..17 -> 1 // Afternoon (12-18)
                        in 18..23 -> 2 // Evening (18-24)
                        else -> 3 // Night (0-6)
                    }

                    if (dayOfWeek == day && eventSlot == slot) {
                        total += e.totalCost
                        count++
                    }
                }

                cells.add(HeatmapCell(day, slot, total, count))
            }
        }
        return cells
    }

    fun getAchievements(allEvents: List<ExpenseEvent>): List<Achievement> {
        return repository.computeAchievements(allEvents, userSettings.value.monthlyBudget)
    }
}
