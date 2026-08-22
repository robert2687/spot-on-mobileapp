package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AddonPack
import com.example.data.model.SubscriptionTier
import com.example.ui.components.BudgetEditDialog
import com.example.ui.components.GoalManagerDialog
import com.example.ui.components.InterstitialAdDialog
import com.example.ui.components.SpotOnBottomNav
import com.example.ui.components.SpotOnTopBar
import com.example.ui.components.StripePaymentSheet
import com.example.ui.components.ToastUndoBanner
import com.example.ui.screens.AddonPacksSheet
import com.example.ui.screens.BusinessDashboardSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.PaywallModal
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.QuickAddSheet
import com.example.ui.screens.ReceiptScannerSheet
import com.example.ui.screens.ReferralSheet
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.viewmodel.NavigationTab
import com.example.ui.viewmodel.SpotOnViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SpotOnViewModel = viewModel()
            val subscriptionState by viewModel.subscriptionState.collectAsStateWithLifecycle()
            var isDarkMode by remember { mutableStateOf(true) }

            MyApplicationTheme(themeStyle = subscriptionState.activeTheme) {
                SpotOnApp(
                    isDarkMode = isDarkMode,
                    onToggleTheme = { isDarkMode = !isDarkMode },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun SpotOnApp(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: SpotOnViewModel = viewModel()
) {
    val context = LocalContext.current
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val subscriptionState by viewModel.subscriptionState.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isPinLocked by viewModel.isPinLocked.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    // Sheet and Dialog states
    val showQuickAddSheet by viewModel.showQuickAddSheet.collectAsStateWithLifecycle()
    val showReceiptScanner by viewModel.showReceiptScanner.collectAsStateWithLifecycle()
    val showSettingsSheet by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val showBudgetDialog by viewModel.showBudgetDialog.collectAsStateWithLifecycle()
    val showPaywallSheet by viewModel.showPaywallSheet.collectAsStateWithLifecycle()
    val showStripePaymentSheet by viewModel.showStripePaymentSheet.collectAsStateWithLifecycle()
    val showReferralSheet by viewModel.showReferralSheet.collectAsStateWithLifecycle()
    val showBusinessSheet by viewModel.showBusinessSheet.collectAsStateWithLifecycle()
    val showAddonSheet by viewModel.showAddonSheet.collectAsStateWithLifecycle()
    val showGoalManagerDialog by viewModel.showGoalManagerDialog.collectAsStateWithLifecycle()
    val showInterstitialAd by viewModel.showInterstitialAd.collectAsStateWithLifecycle()
    val spendingGoals by viewModel.spendingGoals.collectAsStateWithLifecycle()

    var addonSheetInitialTab by remember { mutableIntStateOf(0) }
    var pendingExportPeriod by remember { mutableStateOf("month") }

    // Form fields
    val quickAddCategory by viewModel.quickAddCategory.collectAsStateWithLifecycle()
    val quickAddSubcategory by viewModel.quickAddSubcategory.collectAsStateWithLifecycle()
    val quickAddPrice by viewModel.quickAddPrice.collectAsStateWithLifecycle()
    val quickAddQuantity by viewModel.quickAddQuantity.collectAsStateWithLifecycle()
    val quickAddPlace by viewModel.quickAddPlace.collectAsStateWithLifecycle()
    val quickAddNote by viewModel.quickAddNote.collectAsStateWithLifecycle()
    val editingEventId by viewModel.editingEventId.collectAsStateWithLifecycle()

    // Timeline filters
    val timelineSearch by viewModel.timelineSearch.collectAsStateWithLifecycle()
    val timelineCategoryFilter by viewModel.timelineCategoryFilter.collectAsStateWithLifecycle()
    val timelinePeriodFilter by viewModel.timelinePeriodFilter.collectAsStateWithLifecycle()
    val timelinePeriodFilterType by viewModel.timelinePeriodFilter.collectAsStateWithLifecycle()

    // Insights state
    val insightsPeriod by viewModel.insightsPeriod.collectAsStateWithLifecycle()
    val achievementFilter by viewModel.achievementFilter.collectAsStateWithLifecycle()
    val onlyUnlockedAchievements by viewModel.onlyUnlockedAchievements.collectAsStateWithLifecycle()

    val currencySymbol = if (userSettings.currency == "EUR") "€" else if (userSettings.currency == "USD") "$" else if (userSettings.currency == "GBP") "£" else "${userSettings.currency} "

    if (isPinLocked) {
        PinLockScreen(
            onUnlockSuccess = { /* state handled in ViewModel */ },
            verifyPin = { viewModel.verifyPin(it) }
        )
        return
    }

    Scaffold(
        topBar = {
            SpotOnTopBar(
                privacyMode = userSettings.privacyMode,
                language = userSettings.language,
                subscriptionState = subscriptionState,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onOpenSettings = { viewModel.openSettings() },
                onOpenPaywall = { viewModel.openPaywall() },
                onOpenReferral = { viewModel.openReferralSheet() },
                onOpenBusiness = { viewModel.openBusinessSheet() },
                onSignInClick = { viewModel.openSettings() }
            )
        },
        bottomBar = {
            SpotOnBottomNav(
                currentTab = currentTab,
                onTabSelected = { viewModel.setTab(it) },
                onAddClick = { viewModel.openQuickAdd() },
                language = userSettings.language
            )
        },
        containerColor = SpotOnDarkBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SpotOnDarkBg)
        ) {
            // Main Tab Content
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    NavigationTab.HOME -> {
                        DashboardScreen(
                            events = events,
                            settings = userSettings,
                            daysLeftInMonth = viewModel.getDaysLeftInMonth(),
                            trendPoints = viewModel.get30DayTrend(events),
                            onViewAllLogs = { viewModel.setTab(NavigationTab.TIMELINE) },
                            onEditEvent = { viewModel.openEditEvent(it) },
                            onManageBudgetClick = { viewModel.openGoalManagerDialog() }
                        )
                    }

                    NavigationTab.TIMELINE -> {
                        TimelineScreen(
                            events = events,
                            settings = userSettings,
                            searchQuery = timelineSearch,
                            categoryFilter = timelineCategoryFilter,
                            periodFilter = timelinePeriodFilter,
                            onSearchChange = { viewModel.setTimelineSearch(it) },
                            onCategoryFilterChange = { viewModel.setTimelineCategoryFilter(it) },
                            onPeriodFilterChange = { viewModel.setTimelinePeriodFilter(it) },
                            onEditEvent = { viewModel.openEditEvent(it) },
                            onDeleteEvent = { viewModel.deleteEvent(it) }
                        )
                    }

                    NavigationTab.INSIGHTS -> {
                        InsightsScreen(
                            events = events,
                            settings = userSettings,
                            subscriptionState = subscriptionState,
                            period = insightsPeriod,
                            achievementCategory = achievementFilter,
                            onlyUnlocked = onlyUnlockedAchievements,
                            achievements = viewModel.getAchievements(events),
                            heatmapCells = viewModel.getHeatmapData(events),
                            onPeriodChange = { viewModel.setInsightsPeriod(it) },
                            onAchievementCategoryChange = { viewModel.setAchievementFilter(it) },
                            onToggleUnlockedOnly = { viewModel.toggleOnlyUnlockedAchievements() },
                            onAdjustGoalsClick = { viewModel.openGoalManagerDialog() },
                            onOpenPaywall = { viewModel.openPaywall() },
                            onOpenAddons = { tabIndex ->
                                addonSheetInitialTab = tabIndex
                                viewModel.openAddonSheet()
                            }
                        )
                    }

                    NavigationTab.EXPORT -> {
                        ExportScreen(
                            language = userSettings.language,
                            subscriptionState = subscriptionState,
                            onGetCsv = { viewModel.getExportCsv(it) },
                            onGetJson = { viewModel.getExportJson(it) },
                            onGetPdfText = { viewModel.getExportPdf(it) },
                            onRequestPdfExport = { period ->
                                pendingExportPeriod = period
                                if (subscriptionState.isPremium) {
                                    // Instant export for Pro
                                    val pdfText = viewModel.getExportPdf(period)
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, pdfText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export SpotOn PDF Report"))
                                } else {
                                    // Show 5-second ad for free users
                                    viewModel.openInterstitialAd()
                                }
                            },
                            onOpenPaywall = { viewModel.openPaywall() }
                        )
                    }
                }
            }

            // Undo Toast Overlay Banner
            ToastUndoBanner(
                toast = toastMessage,
                onUndoClick = { viewModel.undoLastDelete() }
            )
        }
    }

    // Modal Bottom Sheets & Dialogs
    QuickAddSheet(
        isVisible = showQuickAddSheet,
        onDismiss = { viewModel.closeQuickAdd() },
        category = quickAddCategory,
        subcategory = quickAddSubcategory,
        price = quickAddPrice,
        quantity = quickAddQuantity,
        place = quickAddPlace,
        note = quickAddNote,
        currencySymbol = currencySymbol,
        language = userSettings.language,
        alcoholPresets = viewModel.alcoholPresets,
        tobaccoPresets = viewModel.tobaccoPresets,
        onCategoryChange = { viewModel.setQuickAddCategory(it) },
        onPresetSelect = { viewModel.selectPreset(it) },
        onSubcategoryChange = { viewModel.setQuickAddSubcategory(it) },
        onPriceChange = { viewModel.setQuickAddPrice(it) },
        onIncrementQuantity = { viewModel.incrementQuantity() },
        onDecrementQuantity = { viewModel.decrementQuantity() },
        onPlaceChange = { viewModel.setQuickAddPlace(it) },
        onNoteChange = { viewModel.setQuickAddNote(it) },
        onQuickAmountClick = { viewModel.applyQuickAmount(it) },
        onAmountIncrementClick = { viewModel.addAmountIncrement(it) },
        onScanReceiptClick = {
            viewModel.closeQuickAdd()
            viewModel.openReceiptScanner()
        },
        onSaveClick = { viewModel.saveCurrentPurchase() },
        isEditing = editingEventId != null
    )

    ReceiptScannerSheet(
        isVisible = showReceiptScanner,
        onDismiss = { viewModel.closeReceiptScanner() },
        onApplyReceipt = { item, price, category, place, note ->
            viewModel.applyReceiptScan(item, price, category, place, note)
        },
        currencySymbol = currencySymbol
    )

    SettingsSheet(
        isVisible = showSettingsSheet,
        settings = userSettings,
        subscriptionState = subscriptionState,
        onDismiss = { viewModel.closeSettings() },
        onUpdateLanguage = { viewModel.updateLanguage(it) },
        onUpdateCurrency = { viewModel.updateCurrency(it) },
        onUpdatePrivacyMode = { viewModel.updatePrivacyMode(it) },
        onUpdateMonthlyBudget = { b, a, t -> viewModel.updateMonthlyBudget(b, a, t) },
        onSetPin = { pin, enabled -> viewModel.setPin(pin, enabled) },
        onResetSampleData = { viewModel.resetWithSampleData() },
        onClearAllData = { viewModel.clearAllUserData() },
        onOpenPaywall = {
            viewModel.closeSettings()
            viewModel.openPaywall()
        },
        onOpenReferral = {
            viewModel.closeSettings()
            viewModel.openReferralSheet()
        },
        onOpenBusiness = {
            viewModel.closeSettings()
            viewModel.openBusinessSheet()
        },
        onSelectTheme = { viewModel.setActiveTheme(it) }
    )

    BudgetEditDialog(
        isVisible = showBudgetDialog,
        settings = userSettings,
        onDismiss = { viewModel.closeBudgetDialog() },
        onSave = { b, a, t -> viewModel.updateMonthlyBudget(b, a, t) }
    )

    // Monetization Paywall Modal
    PaywallModal(
        isVisible = showPaywallSheet,
        subscriptionState = subscriptionState,
        onDismiss = { viewModel.closePaywall() },
        onSelectTier = { tier -> viewModel.upgradeSubscription(tier) },
        onPurchaseAddon = { addon -> viewModel.unlockAddon(addon) },
        onOpenReferralSheet = {
            viewModel.closePaywall()
            viewModel.openReferralSheet()
        }
    )

    // Direct Stripe Payment Sheet (for one-click external triggers)
    StripePaymentSheet(
        isVisible = showStripePaymentSheet,
        onDismiss = { viewModel.closeStripePaymentSheet() },
        onPaymentConfirmed = { tier, addon ->
            viewModel.onStripePaymentConfirmed(tier, addon)
            viewModel.closeStripePaymentSheet()
        }
    )

    // Referral Sheet
    ReferralSheet(
        isVisible = showReferralSheet,
        subscriptionState = subscriptionState,
        onDismiss = { viewModel.closeReferralSheet() },
        onSimulateInvite = { friendName -> viewModel.simulateFriendJoined(friendName) },
        onRedeemFriendCode = { code -> viewModel.redeemFriendReferral(code) }
    )

    // Business Dashboard Sheet
    BusinessDashboardSheet(
        isVisible = showBusinessSheet,
        subscriptionState = subscriptionState,
        staffMembers = viewModel.getStaffMembers(),
        events = events,
        currencySymbol = currencySymbol,
        onDismiss = { viewModel.closeBusinessSheet() },
        onUpdateBusinessConfig = { bName, sName, enabled ->
            viewModel.updateBusinessConfig(bName, sName, enabled)
        },
        onExportBusinessAuditReport = {
            val report = viewModel.getBusinessAuditReport()
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, report)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export SpotOn Business Tax Audit"))
        }
    )

    // Addon Tools Sheet
    AddonPacksSheet(
        isVisible = showAddonSheet,
        subscriptionState = subscriptionState,
        initialTab = addonSheetInitialTab,
        onDismiss = { viewModel.closeAddonSheet() },
        onUnlockPack = { addon -> viewModel.unlockAddon(addon) }
    )

    // Spending Goals & Caps Dialog
    GoalManagerDialog(
        isVisible = showGoalManagerDialog,
        goals = spendingGoals,
        subscriptionState = subscriptionState,
        currencySymbol = currencySymbol,
        onDismiss = { viewModel.closeGoalManagerDialog() },
        onAddGoal = { goal -> viewModel.addSpendingGoal(goal) },
        onRemoveGoal = { id -> viewModel.removeSpendingGoal(id) },
        onOpenPaywall = { viewModel.openPaywall() }
    )

    // Interstitial Ad for Free PDF export
    InterstitialAdDialog(
        isVisible = showInterstitialAd,
        onAdCompleted = {
            viewModel.closeInterstitialAd()
            val pdfText = viewModel.getExportPdf(pendingExportPeriod)
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, pdfText)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export SpotOn PDF Report"))
        },
        onUpgradeClick = {
            viewModel.closeInterstitialAd()
            viewModel.openPaywall()
        },
        onDismiss = { viewModel.closeInterstitialAd() }
    )
}
