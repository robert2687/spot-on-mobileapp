package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddonPack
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddonPacksSheet(
    isVisible: Boolean,
    subscriptionState: UserSubscriptionState,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onUnlockPack: (AddonPack) -> Unit
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(initialTab) }

    // BAC Calculator State
    var bodyWeightKg by remember { mutableFloatStateOf(75f) }
    var drinksCount by remember { mutableFloatStateOf(3f) }
    var hoursElapsed by remember { mutableFloatStateOf(2f) }

    // Nicotine Taper & 10-Year Compounding State
    var dailyCigarettes by remember { mutableFloatStateOf(10f) }
    var costPerPack by remember { mutableFloatStateOf(5.50f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpotOnCardBg,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Specialized Add-on Packs",
                        color = SpotOnTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Interactive tools for health recovery and compounding savings",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("addon_sheet_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SpotOnTextSecondary, modifier = Modifier.size(20.dp))
                }
            }

            // Tab Switcher between BAC Estimator and Smoking Taper
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SpotOnSurfaceElevated,
                contentColor = SpotOnPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = if (selectedTab == 0) SpotOnAlcohol else SpotOnTobacco
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Alcohol BAC & Health",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Smoking Taper & 10Y",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                // ALCOHOL INSIGHTS & BAC ESTIMATOR PACK
                val isUnlocked = subscriptionState.hasAddon(AddonPack.ALCOHOL_INSIGHTS)

                if (!isUnlocked) {
                    UnlockPackBanner(
                        addon = AddonPack.ALCOHOL_INSIGHTS,
                        color = SpotOnAlcohol,
                        onUnlock = { onUnlockPack(AddonPack.ALCOHOL_INSIGHTS) }
                    )
                }

                // Interactive BAC Estimator (Widmark Formula)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = SpotOnAlcohol)
                            Text(
                                text = "Blood Alcohol Content (BAC) Estimator",
                                color = SpotOnTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Sliders: Weight, Drinks, Hours
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Body Weight", color = SpotOnTextSecondary, fontSize = 11.sp)
                                Text("${bodyWeightKg.toInt()} kg", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = bodyWeightKg,
                                onValueChange = { bodyWeightKg = it },
                                valueRange = 45f..130f,
                                colors = SliderDefaults.colors(thumbColor = SpotOnAlcohol, activeTrackColor = SpotOnAlcohol)
                            )
                        }

                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Standard Drinks (10g alcohol each)", color = SpotOnTextSecondary, fontSize = 11.sp)
                                Text("${drinksCount.toInt()} drinks", color = SpotOnAlcohol, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = drinksCount,
                                onValueChange = { drinksCount = it },
                                valueRange = 1f..12f,
                                colors = SliderDefaults.colors(thumbColor = SpotOnAlcohol, activeTrackColor = SpotOnAlcohol)
                            )
                        }

                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Hours Since First Drink", color = SpotOnTextSecondary, fontSize = 11.sp)
                                Text("${hoursElapsed.toInt()} hours", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = hoursElapsed,
                                onValueChange = { hoursElapsed = it },
                                valueRange = 0.5f..10f,
                                colors = SliderDefaults.colors(thumbColor = SpotOnAlcohol, activeTrackColor = SpotOnAlcohol)
                            )
                        }

                        // Calculated BAC Result
                        // Widmark Formula: BAC = (Drinks * 10g / (Weight * 0.68 * 1000)) * 100 - (Hours * 0.015)
                        val rawBac = ((drinksCount * 10.0) / (bodyWeightKg * 0.68 * 10.0)) - (hoursElapsed * 0.015)
                        val estimatedBac = maxOf(0.0, rawBac)
                        val hoursToSober = if (estimatedBac > 0) estimatedBac / 0.015 else 0.0

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1B2342),
                            border = BorderStroke(1.dp, SpotOnAlcohol.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("ESTIMATED BAC LEVEL", color = SpotOnTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = String.format(Locale.US, "%.3f ‰", estimatedBac),
                                    color = if (estimatedBac > 0.05) Color(0xFFFB7185) else SpotOnAlcohol,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = if (estimatedBac > 0.05) "⚠️ Above standard driving limit (0.05‰)" else "✓ Below typical driving threshold",
                                    color = if (estimatedBac > 0.05) Color(0xFFFB7185) else SpotOnSuccess,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Estimated time to reach 0.00‰: ~${String.format(Locale.US, "%.1f", hoursToSober)} hours",
                                    color = SpotOnTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // SMOKING REDUCTION & 10-YEAR COMPOUNDING PACK
                val isUnlocked = subscriptionState.hasAddon(AddonPack.SMOKING_REDUCTION)

                if (!isUnlocked) {
                    UnlockPackBanner(
                        addon = AddonPack.SMOKING_REDUCTION,
                        color = SpotOnTobacco,
                        onUnlock = { onUnlockPack(AddonPack.SMOKING_REDUCTION) }
                    )
                }

                // 10-Year Compounding Wealth Calculator
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = SpotOnTobacco)
                            Text(
                                text = "10-Year Nicotine Wealth Projection",
                                color = SpotOnTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Daily Cigarettes / Pods", color = SpotOnTextSecondary, fontSize = 11.sp)
                                Text("${dailyCigarettes.toInt()} / day", color = SpotOnTobacco, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = dailyCigarettes,
                                onValueChange = { dailyCigarettes = it },
                                valueRange = 2f..40f,
                                colors = SliderDefaults.colors(thumbColor = SpotOnTobacco, activeTrackColor = SpotOnTobacco)
                            )
                        }

                        // Compounding Math
                        val monthlyCost = (dailyCigarettes / 20f) * costPerPack * 30.41f
                        val annualCost = monthlyCost * 12f
                        val r = 0.07 / 12.0
                        val n = 120.0 // 10 years
                        val tenYearInvested = monthlyCost * ((Math.pow(1.0 + r, n) - 1.0) / r)

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2E1911),
                            border = BorderStroke(1.dp, SpotOnTobacco.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("10-YEAR S&P 500 INVESTED VALUE", color = SpotOnTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "€${String.format(Locale.US, "%,.0f", tenYearInvested)}",
                                    color = SpotOnGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Annual cash saved: €${String.format(Locale.US, "%.0f", annualCost)}/year (approx. €${String.format(Locale.US, "%.0f", monthlyCost)}/mo)",
                                    color = SpotOnTextSecondary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // 4-Week Gradual Step-Down Taper Schedule
                        Text(
                            text = "4-WEEK STEP-DOWN TAPER SCHEDULE",
                            color = SpotOnTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        val currentDaily = dailyCigarettes.toInt()
                        TaperWeekRow("Week 1 (-25%)", "${(currentDaily * 0.75).toInt()} / day", "Initial habit breaker")
                        TaperWeekRow("Week 2 (-50%)", "${(currentDaily * 0.50).toInt()} / day", "Half normal daily intake")
                        TaperWeekRow("Week 3 (-75%)", "${(currentDaily * 0.25).toInt()} / day", "Micro-dosage step")
                        TaperWeekRow("Week 4 (100% Free)", "0 / day", "Complete habit freedom 🎉")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun UnlockPackBanner(
    addon: AddonPack,
    color: Color,
    onUnlock: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Unlock ${addon.title}",
                    color = SpotOnTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "One-time purchase • €${addon.price} forever",
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(containerColor = color),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("unlock_addon_btn_${addon.id}")
            ) {
                Text("Unlock €${addon.price}", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TaperWeekRow(week: String, target: String, note: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(week, color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(note, color = SpotOnTextMuted, fontSize = 10.sp)
        }
        Text(target, color = SpotOnTobacco, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}
