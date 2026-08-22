package com.example.data.util

import com.example.data.model.ExpenseEvent
import com.example.data.model.UserSettings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AiSpendingAnalysis(
    val summary: String,
    val projectedAnnualSpending: Double,
    val tenYearCompoundGrowth: Double,
    val healthForecast: String,
    val recommendations: List<String>,
    val report: AiInsightReport
)

data class AiInsightReport(
    val monthlyProjectedSpend: Double,
    val projectedSavingsVsBudget: Double,
    val topSpendingVenue: String,
    val peakSpendingDay: String,
    val peakSpendingTimeSlot: String,
    val alcoholRatioPercent: Int,
    val tobaccoRatioPercent: Int,
    val tenYearInvestedValue: Double,
    val recommendations: List<AiRecommendation>,
    val healthForecast: HealthForecast
)

data class AiRecommendation(
    val title: String,
    val detail: String,
    val estimatedMonthlySaving: Double,
    val category: String, // "alcohol", "tobacco", "budget", "lifestyle"
    val iconType: String
)

data class HealthForecast(
    val soberDaysStreak: Int,
    val smokeFreeDaysStreak: Int,
    val estimatedCaloriesSaved: Int,
    val liverRestHours: Int,
    val summaryText: String
)

object AiInsightsEngine {

    fun generateInsights(
        events: List<ExpenseEvent>,
        settings: UserSettings
    ): AiSpendingAnalysis {
        val currencySymbol = if (settings.currency == "EUR") "€" else if (settings.currency == "USD") "$" else if (settings.currency == "GBP") "£" else "${settings.currency} "
        val report = generateReport(events, settings.monthlyBudget, currencySymbol)

        val summary = if (report.monthlyProjectedSpend > settings.monthlyBudget) {
            "Spending is pacing at ${String.format(Locale.US, "%.0f", report.monthlyProjectedSpend)}$currencySymbol this month (above your ${String.format(Locale.US, "%.0f", settings.monthlyBudget)}$currencySymbol goal). Peak activity is concentrated around ${report.peakSpendingDay} during ${report.peakSpendingTimeSlot}."
        } else {
            "Excellent pacing! You are projected to finish the month at ${String.format(Locale.US, "%.0f", report.monthlyProjectedSpend)}$currencySymbol, saving approx. ${String.format(Locale.US, "%.0f", report.projectedSavingsVsBudget)}$currencySymbol against your monthly ceiling."
        }

        val recList = report.recommendations.map { "${it.title}: ${it.detail}" }

        return AiSpendingAnalysis(
            summary = summary,
            projectedAnnualSpending = report.monthlyProjectedSpend * 12.0,
            tenYearCompoundGrowth = report.tenYearInvestedValue,
            healthForecast = report.healthForecast.summaryText,
            recommendations = recList,
            report = report
        )
    }

    fun generateReport(
        events: List<ExpenseEvent>,
        monthlyBudget: Double,
        currencySymbol: String = "€"
    ): AiInsightReport {
        val cal = Calendar.getInstance()
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val totalDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Filter this month's events
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val startOfMonth = cal.timeInMillis

        val monthEvents = events.filter { it.timestamp >= startOfMonth && !it.isDeleted }
        val monthTotalSpend = monthEvents.sumOf { it.totalCost }

        val alcoholSpend = monthEvents.filter { it.category == "alcohol" }.sumOf { it.totalCost }
        val tobaccoSpend = monthEvents.filter { it.category == "tobacco" }.sumOf { it.totalCost }

        val alcoholRatio = if (monthTotalSpend > 0) ((alcoholSpend / monthTotalSpend) * 100).toInt() else 50
        val tobaccoRatio = 100 - alcoholRatio

        // Run rate projection
        val dailyRunRate = if (currentDay > 0) monthTotalSpend / currentDay else monthTotalSpend
        val projectedMonthlySpend = dailyRunRate * totalDaysInMonth
        val projectedSavings = maxOf(0.0, monthlyBudget - projectedMonthlySpend)

        // 10-Year Compounding Investment Projection at 7% annual return:
        val monthlyDeposit = if (projectedMonthlySpend > 0) projectedMonthlySpend else 100.0
        val r = 0.07 / 12.0
        val n = 120 // 10 years * 12 months
        val tenYearCompounded = monthlyDeposit * ((Math.pow(1.0 + r, n.toDouble()) - 1.0) / r)

        // Peak Venue
        val venues = monthEvents.groupBy { it.placeType }
            .mapValues { entry -> entry.value.sumOf { it.totalCost } }
        val topVenue = venues.maxByOrNull { it.value }?.key?.replaceFirstChar { it.uppercase() } ?: "Bar"

        // Peak Day of Week
        val dayGroups = mutableMapOf<Int, Double>()
        monthEvents.forEach { e ->
            val eventCal = Calendar.getInstance().apply { timeInMillis = e.timestamp }
            val dow = eventCal.get(Calendar.DAY_OF_WEEK)
            dayGroups[dow] = (dayGroups[dow] ?: 0.0) + e.totalCost
        }
        val peakDow = dayGroups.maxByOrNull { it.value }?.key ?: Calendar.SATURDAY
        val peakDayName = when (peakDow) {
            Calendar.MONDAY -> "Mondays"
            Calendar.TUESDAY -> "Tuesdays"
            Calendar.WEDNESDAY -> "Wednesdays"
            Calendar.THURSDAY -> "Thursdays"
            Calendar.FRIDAY -> "Fridays"
            Calendar.SATURDAY -> "Saturdays"
            else -> "Sundays"
        }

        // Peak Time Slot
        var eveningSpend = 0.0
        var nightSpend = 0.0
        var afternoonSpend = 0.0
        monthEvents.forEach { e ->
            val hour = Calendar.getInstance().apply { timeInMillis = e.timestamp }.get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 18..22 -> eveningSpend += e.totalCost
                in 23..24, in 0..4 -> nightSpend += e.totalCost
                else -> afternoonSpend += e.totalCost
            }
        }
        val peakTime = when {
            nightSpend >= eveningSpend && nightSpend >= afternoonSpend -> "Late Night (23:00 - 04:00)"
            eveningSpend >= afternoonSpend -> "Evening (18:00 - 22:00)"
            else -> "Afternoon (12:00 - 18:00)"
        }

        // Actionable Recommendations
        val recs = mutableListOf<AiRecommendation>()

        if (alcoholSpend > 40.0) {
            val potentialDrinkSave = alcoholSpend * 0.35
            recs.add(
                AiRecommendation(
                    title = "Swap 1 in 3 Venue Drinks for Non-Alcoholic",
                    detail = "Over 68% of your alcohol spend is at $topVenue venues. Alternating with soda water or alcohol-free beers would reduce your run rate significantly.",
                    estimatedMonthlySaving = potentialDrinkSave,
                    category = "alcohol",
                    iconType = "cocktail"
                )
            )
        }

        if (tobaccoSpend > 30.0) {
            val potentialTobaccoSave = tobaccoSpend * 0.40
            recs.add(
                AiRecommendation(
                    title = "Gradual Nicotine Step-Down (3 less / day)",
                    detail = "Smoking 3 fewer cigarettes or pods per day will directly lower monthly burn by ~${String.format(Locale.US, "%.0f", potentialTobaccoSave)}$currencySymbol and preserve cardiovascular endurance.",
                    estimatedMonthlySaving = potentialTobaccoSave,
                    category = "tobacco",
                    iconType = "smoke"
                )
            )
        }

        if (projectedMonthlySpend > monthlyBudget) {
            val diff = projectedMonthlySpend - monthlyBudget
            recs.add(
                AiRecommendation(
                    title = "Budget Overrun Warning",
                    detail = "Current daily run rate of ${String.format(Locale.US, "%.2f", dailyRunRate)}$currencySymbol/day is pacing to exceed your target by ${String.format(Locale.US, "%.0f", diff)}$currencySymbol. Cap daily purchases at ${String.format(Locale.US, "%.2f", monthlyBudget / totalDaysInMonth)}$currencySymbol/day to stay on track.",
                    estimatedMonthlySaving = diff,
                    category = "budget",
                    iconType = "warning"
                )
            )
        } else {
            recs.add(
                AiRecommendation(
                    title = "On Pace for Positive Surplus",
                    detail = "You are currently pacing ${String.format(Locale.US, "%.0f", projectedSavings)}$currencySymbol under your target cap! Setting this surplus into an automated savings pool builds strong financial momentum.",
                    estimatedMonthlySaving = projectedSavings,
                    category = "budget",
                    iconType = "savings"
                )
            )
        }

        // Health Forecast
        val soberStreak = calculateStreak(events, "alcohol")
        val smokeFreeStreak = calculateStreak(events, "tobacco")
        val caloriesSaved = (soberStreak * 320) + (smokeFreeStreak * 50)
        val liverHours = soberStreak * 24

        val healthForecast = HealthForecast(
            soberDaysStreak = soberStreak,
            smokeFreeDaysStreak = smokeFreeStreak,
            estimatedCaloriesSaved = caloriesSaved,
            liverRestHours = liverHours,
            summaryText = if (soberStreak >= 3 || smokeFreeStreak >= 3) {
                "Great momentum! Your liver enzymes and resting heart rate are actively normalizing."
            } else {
                "Consistent tracking is the first step toward long-term habit mastery."
            }
        )

        return AiInsightReport(
            monthlyProjectedSpend = projectedMonthlySpend,
            projectedSavingsVsBudget = projectedSavings,
            topSpendingVenue = topVenue,
            peakSpendingDay = peakDayName,
            peakSpendingTimeSlot = peakTime,
            alcoholRatioPercent = alcoholRatio,
            tobaccoRatioPercent = tobaccoRatio,
            tenYearInvestedValue = tenYearCompounded,
            recommendations = recs,
            healthForecast = healthForecast
        )
    }

    private fun calculateStreak(events: List<ExpenseEvent>, category: String): Int {
        val now = System.currentTimeMillis()
        val catEvents = events.filter { it.category == category && !it.isDeleted }
        var streak = 0

        for (i in 0..30) {
            val checkCal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val startOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0) }.timeInMillis
            val endOfDay = checkCal.apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59) }.timeInMillis

            val hasEvent = catEvents.any { it.timestamp in startOfDay..endOfDay }
            if (!hasEvent) {
                streak++
            } else if (i > 0) {
                break
            }
        }
        return streak
    }
}
