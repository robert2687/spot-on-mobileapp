package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SpendingGoal
import com.example.data.model.UserSubscriptionState
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnGold
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnSurfaceHighlight
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import java.util.UUID

@Composable
fun GoalManagerDialog(
    isVisible: Boolean,
    goals: List<SpendingGoal>,
    subscriptionState: UserSubscriptionState,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onAddGoal: (SpendingGoal) -> Boolean,
    onRemoveGoal: (String) -> Unit,
    onOpenPaywall: () -> Unit
) {
    if (!isVisible) return

    val maxAllowed = subscriptionState.maxGoalsAllowed
    var isAddingNew by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newAmount by remember { mutableStateOf("50.0") }
    var newCategory by remember { mutableStateOf("all") }
    var limitReachedWarning by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SpotOnCardBg),
            border = BorderStroke(1.dp, SpotOnCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("goal_manager_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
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
                        Icon(Icons.Default.Flag, contentDescription = null, tint = SpotOnPrimary)
                        Text(
                            text = "Spending Goals & Caps",
                            color = SpotOnTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SpotOnSurfaceElevated,
                        border = BorderStroke(1.dp, SpotOnCardBorder)
                    ) {
                        Text(
                            text = "${goals.size} / $maxAllowed GOALS",
                            color = if (goals.size >= maxAllowed) SpotOnGold else SpotOnTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Goals List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    goals.forEach { goal ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpotOnSurfaceElevated,
                            border = BorderStroke(1.dp, SpotOnCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (goal.category) {
                                                    "alcohol" -> SpotOnAlcohol
                                                    "tobacco" -> SpotOnTobacco
                                                    else -> SpotOnPrimary
                                                }
                                            )
                                    )

                                    Column {
                                        Text(
                                            text = goal.title,
                                            color = SpotOnTextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${goal.category.uppercase()} • Alert at ${goal.alertThresholdPercent}%",
                                            color = SpotOnTextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${goal.targetAmount.toInt()} $currencySymbol/mo",
                                        color = SpotOnTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )

                                    IconButton(
                                        onClick = { onRemoveGoal(goal.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFB7185), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Add Goal Form or Button
                if (isAddingNew) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpotOnSurfaceHighlight,
                        border = BorderStroke(1.dp, SpotOnPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("NEW SPENDING CAP", color = SpotOnPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                label = { Text("Goal Name (e.g. Weekend Bar Limit)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = newAmount,
                                onValueChange = { newAmount = it },
                                label = { Text("Monthly Limit ($currencySymbol)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Category selector
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("all" to "All", "alcohol" to "Alcohol", "tobacco" to "Tobacco").forEach { (key, label) ->
                                    val isSel = newCategory == key
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSel) SpotOnPrimary else SpotOnSurfaceElevated,
                                        modifier = Modifier.clickable { newCategory = key }
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSel) Color.White else SpotOnTextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { isAddingNew = false }) {
                                    Text("Cancel", color = SpotOnTextMuted)
                                }

                                Button(
                                    onClick = {
                                        val amt = newAmount.toDoubleOrNull() ?: 50.0
                                        val title = newTitle.ifBlank { "Custom Spending Cap" }
                                        val success = onAddGoal(
                                            SpendingGoal(
                                                id = UUID.randomUUID().toString(),
                                                title = title,
                                                category = newCategory,
                                                targetAmount = amt,
                                                period = "month",
                                                alertThresholdPercent = 80
                                            )
                                        )
                                        if (success) {
                                            isAddingNew = false
                                            newTitle = ""
                                        } else {
                                            limitReachedWarning = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary)
                                ) {
                                    Text("Save Goal")
                                }
                            }
                        }
                    }
                } else {
                    if (goals.size < maxAllowed) {
                        OutlinedButton(
                            onClick = { isAddingNew = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_goal_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Custom Spending Cap")
                        }
                    }
                }

                // Premium Unlock Notice if on Free Tier and reached 3 goals
                if (!subscriptionState.isPremium && goals.size >= maxAllowed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E2D4F),
                        border = BorderStroke(1.dp, SpotOnGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                onOpenPaywall()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SpotOnGold)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Free tier limit: 3 goals reached",
                                    color = SpotOnTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Upgrade to Premium to create up to 10 custom goals and weekly budgets.",
                                    color = SpotOnGold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Close Button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnSurfaceElevated),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done", color = SpotOnTextPrimary)
                }
            }
        }
    }
}
