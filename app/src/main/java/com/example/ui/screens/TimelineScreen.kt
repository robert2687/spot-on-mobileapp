package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import com.example.ui.util.SpotOnStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TimelineScreen(
    events: List<ExpenseEvent>,
    settings: UserSettings,
    searchQuery: String,
    categoryFilter: String,
    periodFilter: String,
    onSearchChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onPeriodFilterChange: (String) -> Unit,
    onEditEvent: (ExpenseEvent) -> Unit,
    onDeleteEvent: (ExpenseEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencySymbol = if (settings.currency == "EUR") "€" else if (settings.currency == "USD") "$" else if (settings.currency == "GBP") "£" else "${settings.currency} "

    // Filter events
    val filteredEvents = remember(events, searchQuery, categoryFilter, periodFilter) {
        events.filter { event ->
            // Category filter
            val matchCategory = categoryFilter == "all" || event.category == categoryFilter

            // Search filter
            val matchSearch = searchQuery.isBlank() ||
                    event.subcategory.contains(searchQuery, ignoreCase = true) ||
                    event.placeType.contains(searchQuery, ignoreCase = true) ||
                    (event.note?.contains(searchQuery, ignoreCase = true) == true)

            // Period filter
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance()
            val matchPeriod = when (periodFilter) {
                "month" -> {
                    val curMonth = cal.get(Calendar.MONTH)
                    val curYear = cal.get(Calendar.YEAR)
                    cal.timeInMillis = event.timestamp
                    cal.get(Calendar.MONTH) == curMonth && cal.get(Calendar.YEAR) == curYear
                }
                "7days" -> {
                    cal.timeInMillis = now
                    cal.add(Calendar.DAY_OF_YEAR, -7)
                    event.timestamp >= cal.timeInMillis
                }
                else -> true // "all" or "custom"
            }

            matchCategory && matchSearch && matchPeriod
        }
    }

    val totalSpending = filteredEvents.sumOf { it.totalCost }

    // Group events by day label
    val groupedEvents = remember(filteredEvents) {
        val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
        val calNow = Calendar.getInstance()
        val calEvent = Calendar.getInstance()

        filteredEvents.groupBy { event ->
            calEvent.timeInMillis = event.timestamp
            when {
                calNow.get(Calendar.DAY_OF_YEAR) == calEvent.get(Calendar.DAY_OF_YEAR) &&
                        calNow.get(Calendar.YEAR) == calEvent.get(Calendar.YEAR) -> "Today"
                calNow.get(Calendar.DAY_OF_YEAR) - calEvent.get(Calendar.DAY_OF_YEAR) == 1 &&
                        calNow.get(Calendar.YEAR) == calEvent.get(Calendar.YEAR) -> "Yesterday"
                else -> dateFormat.format(Date(event.timestamp))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpotOnDarkBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Header: "Timeline", "logged purchases count", and "TOTAL €X"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Timeline",
                    color = SpotOnTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filteredEvents.size} logged purchases",
                    color = SpotOnTextMuted,
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TOTAL",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "$currencySymbol${String.format(Locale.US, "%.2f", totalSpending)}",
                    color = SpotOnTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Category Filter Tabs (All, Alcohol, Tobacco)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SpotOnSurfaceElevated)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // All Tab
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (categoryFilter == "all") SpotOnPrimary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCategoryFilterChange("all") }
                    .testTag("filter_category_all")
            ) {
                Text(
                    text = "All",
                    color = if (categoryFilter == "all") Color.White else SpotOnTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Alcohol Tab
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (categoryFilter == "alcohol") Color(0xFF1E2D4F) else Color.Transparent,
                border = if (categoryFilter == "alcohol") androidx.compose.foundation.BorderStroke(1.dp, SpotOnAlcohol) else null,
                modifier = Modifier
                    .weight(1.2f)
                    .clickable { onCategoryFilterChange("alcohol") }
                    .testTag("filter_category_alcohol")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WineBar,
                        contentDescription = "Alcohol",
                        tint = SpotOnAlcohol,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = SpotOnStrings.get("alcohol", settings.language),
                        color = if (categoryFilter == "alcohol") Color.White else SpotOnTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tobacco Tab
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (categoryFilter == "tobacco") Color(0xFF2A1F18) else Color.Transparent,
                border = if (categoryFilter == "tobacco") androidx.compose.foundation.BorderStroke(1.dp, SpotOnTobacco) else null,
                modifier = Modifier
                    .weight(1.2f)
                    .clickable { onCategoryFilterChange("tobacco") }
                    .testTag("filter_category_tobacco")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SmokingRooms,
                        contentDescription = "Tobacco",
                        tint = SpotOnTobacco,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = SpotOnStrings.get("tobacco", settings.language),
                        color = if (categoryFilter == "tobacco") Color.White else SpotOnTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Time Period Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "all" to "All Time",
                "month" to "This Month",
                "7days" to "Last 7 Days"
            ).forEach { (key, label) ->
                val isSelected = periodFilter == key
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFF1E2D4F) else SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) SpotOnPrimary else SpotOnCardBorder
                    ),
                    modifier = Modifier.clickable { onPeriodFilterChange(key) }
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) SpotOnPrimary else SpotOnTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Text Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(SpotOnStrings.get("search_hint", settings.language), color = SpotOnTextMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SpotOnTextMuted, modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = SpotOnTextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SpotOnTextPrimary,
                unfocusedTextColor = SpotOnTextPrimary,
                focusedContainerColor = SpotOnCardBg,
                unfocusedContainerColor = SpotOnCardBg,
                focusedBorderColor = SpotOnPrimary,
                unfocusedBorderColor = SpotOnCardBorder
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("timeline_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grouped Timeline List
        if (groupedEvents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No purchases found matching your filters.",
                    color = SpotOnTextMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                groupedEvents.forEach { (dayLabel, dayEvents) ->
                    val dayTotal = dayEvents.sumOf { it.totalCost }

                    // Day Group Header
                    item(key = "header_$dayLabel") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dayLabel,
                                color = SpotOnTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "dayTotal: $currencySymbol${String.format(Locale.US, "%.2f", dayTotal)}",
                                color = SpotOnTextMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Items in this Day
                    items(dayEvents, key = { it.id }) { event ->
                        TimelineItemCard(
                            event = event,
                            currencySymbol = currencySymbol,
                            onEdit = { onEditEvent(event) },
                            onDelete = { onDeleteEvent(event) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun TimelineItemCard(
    event: ExpenseEvent,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAlcohol = event.category == "alcohol"
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SpotOnCardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("timeline_item_${event.id}")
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
                            text = "${event.subcategory} $currencySymbol${String.format(Locale.US, "%.2f", event.price)}" +
                                    if (event.quantity > 1) " × ${event.quantity.toInt()}" else "",
                            color = SpotOnTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Place Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SpotOnSurfaceElevated
                        ) {
                            Text(
                                text = event.placeType.replace('_', ' ').replaceFirstChar { it.uppercase() },
                                color = SpotOnTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    val timeStr = timeFormat.format(Date(event.timestamp))
                    val noteStr = if (!event.note.isNullOrBlank()) " · \"${event.note}\"" else ""
                    Text(
                        text = "$timeStr$noteStr",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            // Right side: Total price & quick actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$currencySymbol${String.format(Locale.US, "%.2f", event.totalCost)}",
                    color = SpotOnTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 4.dp)
                )

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = SpotOnTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp).testTag("delete_item_${event.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFFB7185),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
