package com.example.data.util

import com.example.data.model.ExpenseEvent
import com.example.data.model.UserSubscriptionState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generateExecutiveSummaryText(
        events: List<ExpenseEvent>,
        currencySymbol: String,
        subscriptionState: UserSubscriptionState,
        periodName: String = "This Month"
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val reportDate = SimpleDateFormat("MMMM dd, yyyy - HH:mm", Locale.US).format(Date())

        val totalCost = events.sumOf { it.totalCost }
        val alcoholEvents = events.filter { it.category == "alcohol" }
        val tobaccoEvents = events.filter { it.category == "tobacco" }
        val alcoholCost = alcoholEvents.sumOf { it.totalCost }
        val tobaccoCost = tobaccoEvents.sumOf { it.totalCost }

        val isBusiness = subscriptionState.isBusiness

        val builder = StringBuilder()
        builder.append("===============================================================\n")
        builder.append("                 SPOTON AUDIT & FINANCIAL REPORT               \n")
        builder.append("===============================================================\n")
        builder.append("Generated: $reportDate\n")
        builder.append("Period:    $periodName\n")
        builder.append("Account:   ${if (isBusiness) subscriptionState.businessName + " (Business Pro)" else "Personal Tracker (${subscriptionState.tier.displayName})"}\n")
        builder.append("Export ID: SPOTON-PDF-${System.currentTimeMillis().toString().takeLast(6)}\n")
        builder.append("---------------------------------------------------------------\n\n")

        builder.append("1. EXECUTIVE SUMMARY\n")
        builder.append("   - Total Expenditure:      ${String.format(Locale.US, "%.2f", totalCost)} $currencySymbol\n")
        builder.append("   - Alcohol Spending:       ${String.format(Locale.US, "%.2f", alcoholCost)} $currencySymbol (${if (totalCost > 0) String.format(Locale.US, "%.1f", (alcoholCost/totalCost)*100) else "0"}%)\n")
        builder.append("   - Tobacco Spending:       ${String.format(Locale.US, "%.2f", tobaccoCost)} $currencySymbol (${if (totalCost > 0) String.format(Locale.US, "%.1f", (tobaccoCost/totalCost)*100) else "0"}%)\n")
        builder.append("   - Total Logged Items:     ${events.size} transactions\n")
        builder.append("   - Average Transaction:    ${if (events.isNotEmpty()) String.format(Locale.US, "%.2f", totalCost / events.size) else "0.00"} $currencySymbol\n\n")

        if (isBusiness) {
            val estimatedVat = totalCost * 0.20 // 20% standard VAT
            builder.append("2. BUSINESS & TAX BREAKDOWN\n")
            builder.append("   - Hospitality Cost Base:  ${String.format(Locale.US, "%.2f", totalCost - estimatedVat)} $currencySymbol (Net)\n")
            builder.append("   - Estimated Input VAT (20%): ${String.format(Locale.US, "%.2f", estimatedVat)} $currencySymbol\n")
            builder.append("   - Active Staff Terminal:  ${subscriptionState.activeStaffName}\n\n")
        }

        builder.append("3. VENUE / PURCHASE CHANNEL DISTRIBUTION\n")
        val venueGroups = events.groupBy { it.placeType }
        venueGroups.forEach { (venue, list) ->
            val vTotal = list.sumOf { it.totalCost }
            val vPercent = if (totalCost > 0) (vTotal / totalCost) * 100 else 0.0
            builder.append(String.format(Locale.US, "   - %-16s %8.2f %s (%4.1f%%) - %2d logs\n", venue.uppercase(), vTotal, currencySymbol, vPercent, list.size))
        }
        builder.append("\n")

        builder.append("4. TOP PURCHASED SUBCATEGORIES\n")
        val subGroups = events.groupBy { it.subcategory }
            .mapValues { it.value.sumOf { e -> e.totalCost } }
            .toList()
            .sortedByDescending { it.second }
            .take(6)

        subGroups.forEachIndexed { idx, (subcat, amt) ->
            builder.append(String.format(Locale.US, "   %d. %-20s %8.2f %s\n", idx + 1, subcat, amt, currencySymbol))
        }
        builder.append("\n")

        builder.append("5. DETAILED TRANSACTION LOGS\n")
        builder.append(String.format(Locale.US, "%-17s | %-8s | %-16s | %-7s | %-12s | %s\n", "Date & Time", "Type", "Item", "Qty", "Total ($currencySymbol)", "Venue/Note"))
        builder.append("-----------------------------------------------------------------------------------------\n")

        events.sortedByDescending { it.timestamp }.take(50).forEach { e ->
            val dStr = dateFormat.format(Date(e.timestamp))
            val catStr = if (e.category == "alcohol") "Alcohol" else "Tobacco"
            val itemStr = e.subcategory.take(16)
            val noteStr = if (!e.note.isNullOrBlank()) "${e.placeType} (${e.note})" else e.placeType
            builder.append(String.format(Locale.US, "%-17s | %-8s | %-16s | %-7.1f | %8.2f %-3s | %s\n", dStr, catStr, itemStr, e.quantity, e.totalCost, currencySymbol, noteStr))
        }

        if (events.size > 50) {
            builder.append("... and ${events.size - 50} more entries.\n")
        }

        builder.append("===============================================================\n")
        builder.append("              End of SpotOn Certified Export Document          \n")
        builder.append("===============================================================\n")

        return builder.toString()
    }
}
