package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Achievement
import com.example.data.model.AchievementCategory
import com.example.data.model.AchievementTier
import com.example.data.model.ExpenseEvent
import com.example.data.model.UserSettings
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnBronze
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDanger
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.theme.SpotOnDiamond
import com.example.ui.theme.SpotOnGold
import com.example.ui.theme.SpotOnOverBudget
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnPrimaryDark
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSilver
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnSurfaceHighlight
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import com.example.ui.theme.SpotOnWarning
import com.example.ui.util.SpotOnStrings
import com.example.ui.viewmodel.HeatmapCell
import com.example.ui.viewmodel.PeriodFilter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import com.example.data.model.UserSubscriptionState
import com.example.data.util.AiInsightsEngine
import com.example.data.util.AiSpendingAnalysis
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TrendingUp

@Composable
fun InsightsScreen(
    events: List<ExpenseEvent>,
    settings: UserSettings,
    subscriptionState: UserSubscriptionState,
    period: PeriodFilter,
    achievementCategory: AchievementCategory,
    onlyUnlocked: Boolean,
    achievements: List<Achievement>,
    heatmapCells: List<HeatmapCell>,
    onPeriodChange: (PeriodFilter) -> Unit,
    onAchievementCategoryChange: (AchievementCategory) -> Unit,
    onToggleUnlockedOnly: () -> Unit,
    onAdjustGoalsClick: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenAddons: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencySymbol = if (settings.currency == "EUR") "€" else if (settings.currency == "USD") "$" else if (settings.currency == "GBP") "£" else "${settings.currency} "

    // Filter events by period
    val now = System.currentTimeMillis()
    val cal = Calendar.getInstance()
    val filteredEvents = remember(events, period) {
        when (period) {
            PeriodFilter.WEEK -> {
                cal.timeInMillis = now
                cal.add(Calendar.DAY_OF_YEAR, -7)
                events.filter { it.timestamp >= cal.timeInMillis }
            }
            PeriodFilter.MONTH -> {
                val currentMonth = cal.get(Calendar.MONTH)
                val currentYear = cal.get(Calendar.YEAR)
                events.filter {
                    cal.timeInMillis = it.timestamp
                    cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
                }
            }
            PeriodFilter.YEAR -> {
                val currentYear = cal.get(Calendar.YEAR)
                events.filter {
                    cal.timeInMillis = it.timestamp
                    cal.get(Calendar.YEAR) == currentYear
                }
            }
        }
    }

    val totalSpent = filteredEvents.sumOf { it.totalCost }
    val alcoholSpent = filteredEvents.filter { it.category == "alcohol" }.sumOf { it.totalCost }
    val tobaccoSpent = filteredEvents.filter { it.category == "tobacco" }.sumOf { it.totalCost }

    // Run rate and forecasts
    val dayOfMonth = maxOf(1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH))
    val maxDays = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
    val dailyRunRate = if (dayOfMonth > 0) totalSpent / dayOfMonth else 0.0
    val monthEndForecast = dailyRunRate * maxDays
    val remainingBudget = maxOf(0.0, settings.monthlyBudget - totalSpent)
    val daysLeft = maxOf(1, maxDays - dayOfMonth)
    val targetDailyCap = if (remainingBudget > 0) remainingBudget / daysLeft else 0.0

    val isOverBudget = totalSpent > settings.monthlyBudget
    val overBudgetAmount = totalSpent - settings.monthlyBudget
    val usedPercentage = if (settings.monthlyBudget > 0) (totalSpent / settings.monthlyBudget * 100).toInt() else 0

    val alcoholUsedPercent = if (settings.alcoholMonthlyBudget > 0) (alcoholSpent / settings.alcoholMonthlyBudget * 100).toInt() else 0
    val tobaccoUsedPercent = if (settings.tobaccoMonthlyBudget > 0) (tobaccoSpent / settings.tobaccoMonthlyBudget * 100).toInt() else 0

    // Selected Heatmap cell dialog
    var inspectedHeatmapCell by remember { mutableStateOf<HeatmapCell?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotOnDarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Header: Insights & Analytics + Period Switcher (Week, Month, Year)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Insights & Analytics",
                        color = SpotOnTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Spending limits, pacing, and trend analytics",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp
                    )
                }

                // Period Pill Switcher
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(
                            PeriodFilter.WEEK to "Week",
                            PeriodFilter.MONTH to "Month",
                            PeriodFilter.YEAR to "Year"
                        ).forEach { (f, label) ->
                            val isSelected = period == f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) SpotOnPrimary else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onPeriodChange(f) }
                                    .testTag("period_tab_$label")
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else SpotOnTextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // AI Smart Insights & Saving Forecast (Premium / Free Preview)
        item {
            val aiAnalysis = remember(filteredEvents, settings) {
                AiInsightsEngine.generateInsights(filteredEvents, settings)
            }
            AiInsightsCard(
                analysis = aiAnalysis,
                isPremium = subscriptionState.isPremium,
                currencySymbol = currencySymbol,
                onOpenPaywall = onOpenPaywall
            )
        }

        // Specialized Interactive Health & Wealth Tools Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnAlcohol.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenAddons(0) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = SpotOnAlcohol, modifier = Modifier.size(20.dp))
                        Column {
                            Text("BAC Estimator", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Sobriety tracker", color = SpotOnTextMuted, fontSize = 10.sp)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnTobacco.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenAddons(1) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = SpotOnTobacco, modifier = Modifier.size(20.dp))
                        Column {
                            Text("10Y Wealth & Taper", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Compounding growth", color = SpotOnTextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 1. MONTHLY GOALS & LIMITS CARD
        item {
            MonthlyGoalsCard(
                totalSpent = totalSpent,
                budget = settings.monthlyBudget,
                alcoholSpent = alcoholSpent,
                alcoholBudget = settings.alcoholMonthlyBudget,
                tobaccoSpent = tobaccoSpent,
                tobaccoBudget = settings.tobaccoMonthlyBudget,
                dailyRunRate = dailyRunRate,
                monthEndForecast = monthEndForecast,
                targetDailyCap = targetDailyCap,
                isOverBudget = isOverBudget,
                overBudgetAmount = overBudgetAmount,
                usedPercentage = usedPercentage,
                alcoholUsedPercent = alcoholUsedPercent,
                tobaccoUsedPercent = tobaccoUsedPercent,
                daysLeft = daysLeft,
                currencySymbol = currencySymbol,
                onAdjustGoals = onAdjustGoalsClick
            )
        }

        // 2. ACHIEVEMENTS & MILESTONES SECTION
        item {
            AchievementsSection(
                achievements = achievements,
                selectedCategory = achievementCategory,
                onlyUnlocked = onlyUnlocked,
                onCategoryChange = onAchievementCategoryChange,
                onToggleUnlocked = onToggleUnlockedOnly,
                currencySymbol = currencySymbol
            )
        }

        // 3. KEY PATTERNS & PROJECTIONS
        item {
            KeyPatternsCard(
                dailyRunRate = dailyRunRate,
                monthEndForecast = monthEndForecast,
                budget = settings.monthlyBudget,
                events = filteredEvents,
                currencySymbol = currencySymbol
            )
        }

        // 4. DAILY SPENDING TREND (Line Chart)
        item {
            DailyTrendLineCard(
                events = filteredEvents,
                currencySymbol = currencySymbol,
                totalSpent = totalSpent
            )
        }

        // 5. CATEGORY SPLIT (Donut Chart)
        item {
            CategorySplitCard(
                totalSpent = totalSpent,
                alcoholSpent = alcoholSpent,
                tobaccoSpent = tobaccoSpent,
                currencySymbol = currencySymbol
            )
        }

        // 6. SPENDING HEATMAP  (Premium – Advanced Statistics)
        item {
            if (subscriptionState.canViewHeatmaps) {
                SpendingHeatmapCard(
                    cells = heatmapCells,
                    onCellClick = { inspectedHeatmapCell = it },
                    currencySymbol = currencySymbol
                )
            } else {
                PremiumLockedCard(
                    title = "Spending Heatmap",
                    subtitle = "See exactly when (day & hour) you spend the most. Unlock advanced statistics with Premium.",
                    onOpenPaywall = onOpenPaywall
                )
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    // Heatmap cell inspection detail dialog
    if (inspectedHeatmapCell != null) {
        val cell = inspectedHeatmapCell!!
        val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val slotNames = listOf("Morning (06:00 - 12:00)", "Afternoon (12:00 - 18:00)", "Evening (18:00 - 24:00)", "Night (00:00 - 06:00)")

        AlertDialog(
            onDismissRequest = { inspectedHeatmapCell = null },
            title = {
                Text(
                    text = "${dayNames.getOrElse(cell.dayOfWeek) { "" }} · ${slotNames.getOrElse(cell.timeSlotIndex) { "" }}",
                    color = SpotOnTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Total Spending: $currencySymbol${String.format(Locale.US, "%.2f", cell.amount)}",
                        color = SpotOnPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Purchases recorded: ${cell.count} transactions in this time window.",
                        color = SpotOnTextSecondary,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { inspectedHeatmapCell = null },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary)
                ) {
                    Text("Close")
                }
            },
            containerColor = SpotOnCardBg
        )
    }
}

@Composable
fun MonthlyGoalsCard(
    totalSpent: Double,
    budget: Double,
    alcoholSpent: Double,
    alcoholBudget: Double,
    tobaccoSpent: Double,
    tobaccoBudget: Double,
    dailyRunRate: Double,
    monthEndForecast: Double,
    targetDailyCap: Double,
    isOverBudget: Boolean,
    overBudgetAmount: Double,
    usedPercentage: Int,
    alcoholUsedPercent: Int,
    tobaccoUsedPercent: Int,
    daysLeft: Int,
    currencySymbol: String,
    onAdjustGoals: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp)
            .testTag("monthly_goals_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Target icon + title + Adjust Goals button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SpotOnSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CrisisAlert,
                            contentDescription = "Target",
                            tint = SpotOnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Monthly Goals & Limits",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$daysLeft days remaining in current month",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier
                        .clickable { onAdjustGoals() }
                        .testTag("adjust_goals_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Adjust", tint = SpotOnPrimary, modifier = Modifier.size(12.dp))
                        Text(text = "Adjust Goals", color = SpotOnPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Limit Exceeded Alert Banner
            if (isOverBudget) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2C1420),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF881337)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = SpotOnOverBudget,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Monthly Limit Exceeded ($usedPercentage%)",
                                    color = SpotOnOverBudget,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "+$currencySymbol${String.format(Locale.US, "%.2f", overBudgetAmount)} over",
                                    color = SpotOnOverBudget,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "You have spent $currencySymbol${String.format(Locale.US, "%.2f", totalSpent)} against your $currencySymbol${String.format(Locale.US, "%.2f", budget)} target. Consider pausing optional purchases for the rest of the month.",
                                color = SpotOnTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Total Monthly Goal Section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Total Monthly Goal", color = SpotOnTextMuted, fontSize = 11.sp)
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%.2f", totalSpent)} of $currencySymbol${String.format(Locale.US, "%.2f", budget)} limit",
                                color = SpotOnTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isOverBudget) Color(0xFF4C1D24) else Color(0xFF1E3A8A)
                        ) {
                            Text(
                                text = "$usedPercentage% Used",
                                color = if (isOverBudget) SpotOnOverBudget else SpotOnPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(SpotOnCardBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(minOf(1.0f, totalSpent.toFloat() / maxOf(1f, budget.toFloat())))
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isOverBudget) SpotOnOverBudget else SpotOnPrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Alert trigger at 80%", color = SpotOnTextMuted, fontSize = 10.sp)
                }
            }

            // 3 Stat KPI Boxes: Daily Run Rate | Month-End Forecast | Target Daily Cap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Run Rate
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "DAILY RUN RATE", color = SpotOnTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.2f", dailyRunRate)} / day",
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Month-End Forecast
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "MONTH FORECAST", color = SpotOnTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.2f", monthEndForecast)}",
                            color = if (monthEndForecast > budget) SpotOnOverBudget else SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Target Daily Cap
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "TARGET DAILY CAP", color = SpotOnTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.2f", targetDailyCap)} / day",
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Category Limits Split (Alcohol vs Tobacco)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Alcohol Subcard
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WineBar, contentDescription = "Alcohol", tint = SpotOnAlcohol, modifier = Modifier.size(16.dp))
                            Text(
                                text = "$alcoholUsedPercent% Used",
                                color = if (alcoholUsedPercent > 100) SpotOnOverBudget else SpotOnAlcohol,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.2f", alcoholSpent)}",
                            color = SpotOnTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: $currencySymbol${String.format(Locale.US, "%.2f", alcoholBudget)}",
                            color = SpotOnTextMuted,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(SpotOnCardBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(minOf(1f, alcoholSpent.toFloat() / maxOf(1f, alcoholBudget.toFloat())))
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(SpotOnAlcohol)
                            )
                        }
                    }
                }

                // Tobacco Subcard
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.SmokingRooms, contentDescription = "Tobacco", tint = SpotOnTobacco, modifier = Modifier.size(16.dp))
                            Text(
                                text = "$tobaccoUsedPercent% Used",
                                color = if (tobaccoUsedPercent > 100) SpotOnOverBudget else SpotOnTobacco,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.2f", tobaccoSpent)}",
                            color = SpotOnTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target: $currencySymbol${String.format(Locale.US, "%.2f", tobaccoBudget)}",
                            color = SpotOnTextMuted,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(SpotOnCardBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(minOf(1f, tobaccoSpent.toFloat() / maxOf(1f, tobaccoBudget.toFloat())))
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(SpotOnTobacco)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsSection(
    achievements: List<Achievement>,
    selectedCategory: AchievementCategory,
    onlyUnlocked: Boolean,
    onCategoryChange: (AchievementCategory) -> Unit,
    onToggleUnlocked: () -> Unit,
    currencySymbol: String
) {
    val unlockedCount = achievements.count { it.isUnlocked }

    val filteredList = achievements.filter {
        val matchCat = when (selectedCategory) {
            AchievementCategory.ALL -> true
            AchievementCategory.STREAKS -> it.category == AchievementCategory.STREAKS
            AchievementCategory.BUDGET -> it.category == AchievementCategory.BUDGET
            AchievementCategory.TRACKING -> it.category == AchievementCategory.TRACKING
        }
        val matchUnlocked = !onlyUnlocked || it.isUnlocked
        matchCat && matchUnlocked
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp)
            .testTag("achievements_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Trophy icon + Achievements & Milestones + Unlocked Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SpotOnSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Achievements",
                            tint = SpotOnGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Achievements & Milestones",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Milestones & Badges",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF2A2415),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "★", color = SpotOnGold, fontSize = 11.sp)
                        Text(
                            text = "$unlockedCount of ${achievements.size} Unlocked",
                            color = SpotOnGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Filter Tabs Row: All, Streaks, Budget, Tracking & Unlocked Only toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    AchievementCategory.ALL to "All",
                    AchievementCategory.STREAKS to "Streaks",
                    AchievementCategory.BUDGET to "Budget",
                    AchievementCategory.TRACKING to "Tracking"
                ).forEach { (cat, label) ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) SpotOnPrimary else SpotOnCardBorder
                        ),
                        modifier = Modifier.clickable { onCategoryChange(cat) }
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else SpotOnTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Unlocked Only Toggle Chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (onlyUnlocked) Color(0xFF1E3A8A) else SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (onlyUnlocked) SpotOnPrimary else SpotOnCardBorder
                    ),
                    modifier = Modifier.clickable { onToggleUnlocked() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (onlyUnlocked) {
                            Icon(Icons.Default.Check, contentDescription = "Checked", tint = SpotOnPrimary, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = "Unlocked Only",
                            color = if (onlyUnlocked) SpotOnPrimary else SpotOnTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 2-column or vertical achievement cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredList.forEach { achievement ->
                    AchievementItemCard(achievement = achievement)
                }
            }
        }
    }
}

@Composable
fun AchievementItemCard(achievement: Achievement) {
    val tierColor = when (achievement.tier) {
        AchievementTier.BRONZE -> SpotOnBronze
        AchievementTier.SILVER -> SpotOnSilver
        AchievementTier.GOLD -> SpotOnGold
        AchievementTier.DIAMOND -> SpotOnDiamond
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SpotOnSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (achievement.isUnlocked) Color(0xFF1E2D4F) else SpotOnCardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (achievement.isUnlocked) Color(0xFF1E2D4F) else SpotOnCardBg),
                contentAlignment = Alignment.Center
            ) {
                if (achievement.isUnlocked) {
                    Icon(
                        imageVector = when (achievement.category) {
                            AchievementCategory.STREAKS -> Icons.Default.LocalFireDepartment
                            AchievementCategory.BUDGET -> Icons.Default.Shield
                            else -> Icons.Default.EmojiEvents
                        },
                        contentDescription = "Badge",
                        tint = tierColor,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = SpotOnTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = achievement.title,
                        color = SpotOnTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF1E2433)
                    ) {
                        Text(
                            text = achievement.tier.name,
                            color = tierColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = achievement.description,
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (achievement.isUnlocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = SpotOnSuccess, modifier = Modifier.size(12.dp))
                            Text(text = "Unlocked!", color = SpotOnSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "100%", color = SpotOnSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text(text = "Progress: ${achievement.progressLabel}", color = SpotOnTextMuted, fontSize = 10.sp)
                        val percent = if (achievement.maxProgress > 0) (achievement.progress.toFloat() / achievement.maxProgress * 100).toInt() else 0
                        Text(text = "$percent%", color = SpotOnTextMuted, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Progress line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SpotOnCardBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (achievement.isUnlocked) 1f else minOf(1f, achievement.progress.toFloat() / maxOf(1, achievement.maxProgress)))
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (achievement.isUnlocked) SpotOnSuccess else SpotOnPrimary)
                    )
                }
            }
        }
    }
}

@Composable
fun KeyPatternsCard(
    dailyRunRate: Double,
    monthEndForecast: Double,
    budget: Double,
    events: List<ExpenseEvent>,
    currencySymbol: String
) {
    val overBudgetDiff = monthEndForecast - budget

    // Find top place
    val topPlace = events.groupBy { it.placeType }
        .maxByOrNull { it.value.sumOf { e -> e.totalCost } }?.key?.replaceFirstChar { it.uppercase() } ?: "Bar"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "✨", fontSize = 14.sp)
                Text(
                    text = "Key Patterns & Projections",
                    color = SpotOnTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "• Current Daily Pace: $currencySymbol${String.format(Locale.US, "%.2f", dailyRunRate)}/ day. Month-End Forecast: ${if (overBudgetDiff > 0) "+$currencySymbol${String.format(Locale.US, "%.2f", overBudgetDiff)} over budget" else "Within budget limit"}.",
                    color = SpotOnTextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "• Daily Spending Trend: Peaks concentrated during weekends and evenings.",
                    color = SpotOnTextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "• Top Places & Buying Locations: $topPlace represents the highest portion of spending.",
                    color = SpotOnTextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun DailyTrendLineCard(
    events: List<ExpenseEvent>,
    currencySymbol: String,
    totalSpent: Double
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "📈", fontSize = 12.sp)
                    Text(
                        text = "Daily Spending Trend",
                        color = SpotOnTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Total: $currencySymbol${String.format(Locale.US, "%.2f", totalSpent)}",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Line Chart Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val width = size.width
                val height = size.height
                val points = listOf(
                    12f, 15f, 8f, 25f, 18f, 10f, 35f, 28f, 14f, 42f, 20f, 15f, 30f, 48f, 22f
                )
                val maxVal = 55f
                val stepX = width / (points.size - 1)

                val path = Path()
                points.forEachIndexed { i, p ->
                    val x = i * stepX
                    val y = height - (p / maxVal * height)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                // Fill area gradient
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x553B82F6), Color(0x003B82F6))
                    )
                )

                drawPath(
                    path = path,
                    color = Color(0xFF3B82F6),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw circles on peak points
                points.forEachIndexed { i, p ->
                    val x = i * stepX
                    val y = height - (p / maxVal * height)
                    if (i % 3 == 0) {
                        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(x, y))
                        drawCircle(color = Color(0xFF3B82F6), radius = 2.dp.toPx(), center = Offset(x, y))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "1st", color = SpotOnTextMuted, fontSize = 10.sp)
                Text(text = "15th", color = SpotOnTextMuted, fontSize = 10.sp)
                Text(text = "End", color = SpotOnTextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun CategorySplitCard(
    totalSpent: Double,
    alcoholSpent: Double,
    tobaccoSpent: Double,
    currencySymbol: String
) {
    val alcPercent = if (totalSpent > 0) (alcoholSpent / totalSpent * 100).toInt() else 0
    val tobPercent = if (totalSpent > 0) (tobaccoSpent / totalSpent * 100).toInt() else 0

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Category Split",
                    color = SpotOnTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Alcohol vs Tobacco",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Donut circle
                Box(
                    modifier = Modifier.size(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(90.dp)) {
                        val stroke = Stroke(width = 12.dp.toPx())
                        val alcSweep = if (totalSpent > 0) (alcoholSpent / totalSpent * 360f).toFloat() else 180f

                        // Tobacco arc
                        drawArc(
                            color = Color(0xFFF97316),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )

                        // Alcohol arc
                        drawArc(
                            color = Color(0xFF3B82F6),
                            startAngle = -90f,
                            sweepAngle = alcSweep,
                            useCenter = false,
                            style = stroke
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "TOTAL", color = SpotOnTextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$currencySymbol${String.format(Locale.US, "%.0f", totalSpent)}",
                            color = SpotOnTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Legend Column
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Alcohol Legend
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(SpotOnAlcohol))
                        Column {
                            Text(text = "Alcohol", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%.2f", alcoholSpent)} · $alcPercent%",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Tobacco Legend
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(SpotOnTobacco))
                        Column {
                            Text(text = "Tobacco", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%.2f", tobaccoSpent)} · $tobPercent%",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpendingHeatmapCard(
    cells: List<HeatmapCell>,
    onCellClick: (HeatmapCell) -> Unit,
    currencySymbol: String
) {
    val dayHeaders = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val timeRowLabels = listOf("Morning (6-12)", "Afternoon (12-18)", "Evening (18-24)", "Night (0-6)")

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Spending Heatmap",
                        color = SpotOnTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Day & Time Patterns",
                        color = SpotOnTextMuted,
                        fontSize = 10.sp
                    )
                }

                Text(
                    text = "Tap cell for details",
                    color = SpotOnTextMuted,
                    fontSize = 10.sp
                )
            }

            // Day Columns Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Time",
                    color = SpotOnTextMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.width(90.dp)
                )

                dayHeaders.forEach { d ->
                    Text(
                        text = d,
                        color = SpotOnTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4 Time Slot Rows
            timeRowLabels.forEachIndexed { slotIdx, label ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        color = SpotOnTextSecondary,
                        fontSize = 9.sp,
                        modifier = Modifier.width(90.dp)
                    )

                    for (day in 0..6) {
                        val cell = cells.find { it.dayOfWeek == day && it.timeSlotIndex == slotIdx }
                            ?: HeatmapCell(day, slotIdx, 0.0, 0)

                        val intensityColor = when {
                            cell.amount > 20.0 -> Color(0xFF2563EB)
                            cell.amount > 5.0 -> Color(0xFF1D4ED8)
                            cell.amount > 0.0 -> Color(0xFF1E3A8A)
                            else -> SpotOnSurfaceElevated
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(intensityColor)
                                .clickable { onCellClick(cell) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (cell.amount > 0) {
                                Text(
                                    text = cell.amount.toInt().toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Legend Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Find out when you spend the most on drinks & tobacco",
                    color = SpotOnTextMuted,
                    fontSize = 9.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(text = "Low", color = SpotOnTextMuted, fontSize = 9.sp)
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF1E3A8A)))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF1D4ED8)))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF2563EB)))
                    Text(text = "High", color = SpotOnTextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun AiInsightsCard(
    analysis: AiSpendingAnalysis,
    isPremium: Boolean,
    currencySymbol: String,
    onOpenPaywall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp)
            .testTag("ai_insights_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(SpotOnPrimary, SpotOnSecondary))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "AI Spending Intelligence",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Monthly projections & habit recommendations",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPremium) SpotOnSuccess.copy(alpha = 0.2f) else SpotOnGold.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isPremium) SpotOnSuccess else SpotOnGold
                    )
                ) {
                    Text(
                        text = if (isPremium) "ACTIVE ✓" else "PREMIUM",
                        color = if (isPremium) SpotOnSuccess else SpotOnGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Executive Summary Quote
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SpotOnSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnSurfaceHighlight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = analysis.summary,
                    color = SpotOnTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (isPremium) {
                // Fully unlocked AI content
                // 3 Projections / Health KPIs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Projected annual
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SpotOnSurfaceElevated,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Annual Projection", color = SpotOnTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%.0f", analysis.projectedAnnualSpending)}",
                                color = SpotOnGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // 10-Year Invested
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SpotOnSurfaceElevated,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("10-Year In S&P 500", color = SpotOnTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%,.0f", analysis.tenYearCompoundGrowth)}",
                                color = SpotOnSuccess,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Health & Recovery forecast
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF14241E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnSuccess.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SpotOnSuccess, modifier = Modifier.size(18.dp))
                        Text(
                            text = analysis.healthForecast,
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Actionable AI Recommendations List
                Text(
                    text = "ACTIONABLE SAVING RECOMMENDATIONS",
                    color = SpotOnTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    analysis.recommendations.forEach { rec ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SpotOnSurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = rec,
                                    color = SpotOnTextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Free preview banner with upgrade button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Detailed 10-Year Growth & Health Forecasts",
                                color = SpotOnTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Upgrade to Premium for €1.99/mo to unlock full AI spending analysis, personalized weekly pacing tips, and 10-year compounding calculator.",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )

                        Button(
                            onClick = onOpenPaywall,
                            colors = ButtonDefaults.buttonColors(containerColor = SpotOnGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("unlock_ai_insights_button")
                        ) {
                            Text(
                                text = "Unlock Full AI Insights & Recommendations",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun PremiumLockedCard(
    title: String,
    subtitle: String,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = BorderStroke(1.dp, SpotOnGold.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = SpotOnGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    color = SpotOnTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SpotOnGold.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "PREMIUM",
                        color = SpotOnGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = subtitle,
                color = SpotOnTextMuted,
                fontSize = 12.sp
            )

            Button(
                onClick = onOpenPaywall,
                colors = ButtonDefaults.buttonColors(containerColor = SpotOnGold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Text("Upgrade to Premium", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
