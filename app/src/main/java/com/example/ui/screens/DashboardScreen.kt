package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseEvent
import com.example.data.model.UserSettings
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.theme.SpotOnOverBudget
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnPrimaryDark
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import com.example.ui.util.SpotOnStrings
import com.example.ui.viewmodel.DailyTrendPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    events: List<ExpenseEvent>,
    settings: UserSettings,
    daysLeftInMonth: Int,
    trendPoints: List<DailyTrendPoint>,
    onViewAllLogs: () -> Unit,
    onEditEvent: (ExpenseEvent) -> Unit,
    onManageBudgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Current month events & totals
    val thisMonthTotal = events.filter {
        // filter current month
        val now = System.currentTimeMillis()
        val cal = java.util.Calendar.getInstance()
        val currentMonth = cal.get(java.util.Calendar.MONTH)
        val currentYear = cal.get(java.util.Calendar.YEAR)
        cal.timeInMillis = it.timestamp
        cal.get(java.util.Calendar.MONTH) == currentMonth && cal.get(java.util.Calendar.YEAR) == currentYear
    }.sumOf { it.totalCost }

    val todayEvents = events.filter {
        val now = System.currentTimeMillis()
        val cal1 = java.util.Calendar.getInstance()
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = it.timestamp }
        cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR) &&
                cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR)
    }

    val todayAlcohol = todayEvents.filter { it.category == "alcohol" }.sumOf { it.totalCost }
    val todayTobacco = todayEvents.filter { it.category == "tobacco" }.sumOf { it.totalCost }

    val budget = settings.monthlyBudget
    val usedRatio = if (budget > 0) (thisMonthTotal / budget).toFloat() else 0f
    val isOverBudget = thisMonthTotal > budget
    val currencySymbol = if (settings.currency == "EUR") "€" else if (settings.currency == "USD") "$" else if (settings.currency == "GBP") "£" else "${settings.currency} "

    val recentLogs = events.take(6)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotOnDarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top spacing
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // 1. THIS MONTH CARD
        item {
            MonthlyProgressCard(
                totalAmount = thisMonthTotal,
                budget = budget,
                daysLeft = daysLeftInMonth,
                currencySymbol = currencySymbol,
                isOverBudget = isOverBudget,
                usedRatio = usedRatio,
                language = settings.language,
                onManageClick = onManageBudgetClick
            )
        }

        // 2. TODAY ROW CARD
        item {
            TodayBreakdownCard(
                alcoholAmount = todayAlcohol,
                tobaccoAmount = todayTobacco,
                currencySymbol = currencySymbol,
                language = settings.language
            )
        }

        // 3. THIRTY DAY TREND
        item {
            ThirtyDayTrendCard(
                trendPoints = trendPoints,
                currencySymbol = currencySymbol,
                language = settings.language
            )
        }

        // 4. RECENT LOGS HEADER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SpotOnStrings.get("recent_logs", settings.language),
                    color = SpotOnTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onViewAllLogs() }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${SpotOnStrings.get("view_all", settings.language)} (${events.size})",
                        color = SpotOnPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "View all",
                        tint = SpotOnPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // 5. RECENT LOGS ITEMS
        if (recentLogs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expenses logged yet. Tap + to record your first purchase!",
                        color = SpotOnTextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(recentLogs, key = { it.id }) { event ->
                RecentLogItemRow(
                    event = event,
                    currencySymbol = currencySymbol,
                    onClick = { onEditEvent(event) }
                )
            }
        }

        // Bottom spacing for nav bar
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun MonthlyProgressCard(
    totalAmount: Double,
    budget: Double,
    daysLeft: Int,
    currencySymbol: String,
    isOverBudget: Boolean,
    usedRatio: Float,
    language: String,
    onManageClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp))
            .testTag("monthly_progress_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: THIS MONTH label + Days left pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SpotOnStrings.get("this_month", language),
                    color = SpotOnTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder)
                ) {
                    Text(
                        text = "$daysLeft ${SpotOnStrings.get("days_left", language)}",
                        color = SpotOnTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Big monthly total amount
            Text(
                text = "$currencySymbol${String.format(Locale.US, "%.2f", totalAmount)}",
                color = SpotOnTextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar
            val animatedProgress by animateFloatAsState(
                targetValue = minOf(usedRatio, 1.0f),
                label = "progress_anim"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(SpotOnSurfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isOverBudget) {
                                Brush.horizontalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48)))
                            } else {
                                Brush.horizontalGradient(listOf(SpotOnPrimary, SpotOnSecondary))
                            }
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer row: goal & manage | used percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${SpotOnStrings.get("goal", language)}: $currencySymbol${String.format(Locale.US, "%.2f", budget)}",
                        color = SpotOnTextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = SpotOnStrings.get("manage", language),
                        color = SpotOnPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { onManageClick() }
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    )
                }

                val percentVal = (usedRatio * 100).toInt()
                Text(
                    text = "$percentVal% ${SpotOnStrings.get("used_percent", language)}",
                    color = if (isOverBudget) SpotOnOverBudget else SpotOnTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TodayBreakdownCard(
    alcoholAmount: Double,
    tobaccoAmount: Double,
    currencySymbol: String,
    language: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .testTag("today_breakdown_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = SpotOnStrings.get("today", language),
                color = SpotOnTextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Alcohol Column
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = SpotOnStrings.get("alcohol", language),
                        color = SpotOnAlcohol,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$currencySymbol${String.format(Locale.US, "%.2f", alcoholAmount)}",
                        color = SpotOnTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Subtle vertical divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(38.dp)
                        .background(SpotOnCardBorder)
                )

                // Tobacco Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = SpotOnStrings.get("tobacco", language),
                        color = SpotOnTobacco,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$currencySymbol${String.format(Locale.US, "%.2f", tobaccoAmount)}",
                        color = SpotOnTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ThirtyDayTrendCard(
    trendPoints: List<DailyTrendPoint>,
    currencySymbol: String,
    language: String
) {
    var selectedPoint by remember { mutableStateOf<DailyTrendPoint?>(null) }
    val maxVal = maxOf(1.0, trendPoints.maxOfOrNull { it.totalAmount } ?: 1.0)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .testTag("thirty_day_trend_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SpotOnStrings.get("thirty_day_trend", language),
                    color = SpotOnTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (selectedPoint != null) {
                    Text(
                        text = "${selectedPoint?.dateLabel}: $currencySymbol${String.format(Locale.US, "%.2f", selectedPoint?.totalAmount ?: 0.0)}",
                        color = SpotOnPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bars Chart Container
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                trendPoints.forEach { point ->
                    val barHeightRatio = (point.totalAmount / maxVal).toFloat()
                    val isSelected = selectedPoint == point

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedPoint = if (selectedPoint == point) null else point
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(maxOf(4.dp, (90 * barHeightRatio).dp))
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(
                                    if (isSelected) {
                                        Color(0xFF60A5FA)
                                    } else if (point.totalAmount > 0) {
                                        if (point.tobaccoAmount > 0 && point.alcoholAmount == 0.0) {
                                            SpotOnTobacco
                                        } else if (point.alcoholAmount > 0 && point.tobaccoAmount == 0.0) {
                                            SpotOnAlcohol
                                        } else {
                                            Color(0xFF3B82F6)
                                        }
                                    } else {
                                        SpotOnSurfaceElevated
                                    }
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Trend footer axis dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "30d ago", color = SpotOnTextMuted, fontSize = 10.sp)
                Text(text = "15d", color = SpotOnTextMuted, fontSize = 10.sp)
                Text(text = "Today", color = SpotOnTextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun RecentLogItemRow(
    event: ExpenseEvent,
    currencySymbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAlcohol = event.category == "alcohol"
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    val dateFormat = SimpleDateFormat("MMM d", Locale.US)
    val now = System.currentTimeMillis()
    val calNow = java.util.Calendar.getInstance().apply { timeInMillis = now }
    val calEvent = java.util.Calendar.getInstance().apply { timeInMillis = event.timestamp }

    val dayPrefix = when {
        calNow.get(java.util.Calendar.DAY_OF_YEAR) == calEvent.get(java.util.Calendar.DAY_OF_YEAR) -> "Today"
        calNow.get(java.util.Calendar.DAY_OF_YEAR) - calEvent.get(java.util.Calendar.DAY_OF_YEAR) == 1 -> "Yesterday"
        else -> dateFormat.format(Date(event.timestamp))
    }

    val subtitle = buildString {
        append("$dayPrefix · ${timeFormat.format(Date(event.timestamp))}")
        if (!event.note.isNullOrBlank()) {
            append(" · \"${event.note}\"")
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("recent_log_item_${event.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Category Icon Badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SpotOnSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAlcohol) Icons.Default.WineBar else Icons.Default.SmokingRooms,
                        contentDescription = event.category,
                        tint = if (isAlcohol) SpotOnAlcohol else SpotOnTobacco,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = event.subcategory + if (event.quantity > 1) " ×${event.quantity.toInt()}" else "",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Place Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SpotOnSurfaceElevated
                        ) {
                            Text(
                                text = event.placeType.replaceFirstChar { it.uppercase() },
                                color = SpotOnTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = subtitle,
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            // Price tag
            Text(
                text = "$currencySymbol${String.format(Locale.US, "%.2f", event.totalCost)}",
                color = SpotOnTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
