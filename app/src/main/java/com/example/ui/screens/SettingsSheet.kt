package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSettings
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDanger
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import com.example.ui.util.SpotOnStrings
import java.util.Locale

import com.example.data.model.SubscriptionTier
import com.example.data.model.ThemeStyle
import com.example.data.model.UserSubscriptionState
import com.example.ui.theme.SpotOnGold
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    isVisible: Boolean,
    settings: UserSettings,
    subscriptionState: UserSubscriptionState = UserSubscriptionState(),
    onDismiss: () -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onUpdatePrivacyMode: (String) -> Unit,
    onUpdateMonthlyBudget: (Double, Double, Double) -> Unit,
    onSetPin: (String, Boolean) -> Unit,
    onResetSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onOpenPaywall: () -> Unit = {},
    onOpenReferral: () -> Unit = {},
    onOpenBusiness: () -> Unit = {},
    onSelectTheme: (ThemeStyle) -> Unit = {}
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var budgetInput by remember(settings.monthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.monthlyBudget))
    }
    var alcBudgetInput by remember(settings.alcoholMonthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.alcoholMonthlyBudget))
    }
    var tobBudgetInput by remember(settings.tobaccoMonthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.tobaccoMonthlyBudget))
    }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SpotOnSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = SpotOnPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Settings & Preferences",
                            color = SpotOnTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Language, currency, budget & privacy controls",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("settings_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // MEMBERSHIP & SUBSCRIPTION CARD
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SpotOnSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("settings_membership_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Plan: ${subscriptionState.tier.displayName}",
                                color = SpotOnTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (subscriptionState.isPremium) "All Pro features & Unlimited capabilities unlocked" else "Free Forever — Core tracking is 100% unrestricted",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        if (!subscriptionState.isPremium) {
                            Button(
                                onClick = onOpenPaywall,
                                colors = ButtonDefaults.buttonColors(containerColor = SpotOnGold),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("settings_upgrade_button")
                            ) {
                                Text("Upgrade", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenReferral,
                            colors = ButtonDefaults.buttonColors(containerColor = SpotOnSecondary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("settings_referral_button")
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Refer Friends (${subscriptionState.referralCount})", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onOpenBusiness,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF065F46)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("settings_business_button")
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Business Mode", fontSize = 11.sp)
                        }
                    }
                }
            }

            // APP THEME SELECTOR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "APP THEME",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeStyle.values().forEach { theme ->
                        val isSelected = subscriptionState.activeTheme == theme
                        val isLocked = theme.isPremiumOnly && !subscriptionState.isPremium
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (isLocked) {
                                        onOpenPaywall()
                                    } else {
                                        onSelectTheme(theme)
                                    }
                                }
                                .testTag("theme_option_${theme.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = theme.displayName.split(" ").first(),
                                    color = if (isSelected) Color.White else SpotOnTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isLocked) {
                                    Text(
                                        text = "PRO",
                                        color = SpotOnGold,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1. LANGUAGE SELECTOR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LANGUAGE",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "en" to "English",
                        "sk" to "Slovenčina",
                        "de" to "Deutsch",
                        "es" to "Español"
                    ).forEach { (code, label) ->
                        val isSelected = settings.language == code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateLanguage(code) }
                                .testTag("language_option_$code")
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else SpotOnTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // 2. MONTHLY GOALS & BUDGETS
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MONTHLY BUDGET & LIMITS",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Total Monthly Spending Limit",
                            color = SpotOnTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedTextField(
                            value = budgetInput,
                            onValueChange = {
                                budgetInput = it
                                val b = it.toDoubleOrNull() ?: 120.0
                                val a = alcBudgetInput.toDoubleOrNull() ?: 80.0
                                val t = tobBudgetInput.toDoubleOrNull() ?: 40.0
                                onUpdateMonthlyBudget(b, a, t)
                            },
                            leadingIcon = { Text(settings.currency, color = SpotOnPrimary, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = SpotOnTextPrimary,
                                unfocusedTextColor = SpotOnTextPrimary,
                                focusedContainerColor = SpotOnCardBg,
                                unfocusedContainerColor = SpotOnCardBg,
                                focusedBorderColor = SpotOnPrimary,
                                unfocusedBorderColor = SpotOnCardBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Alcohol Target
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Alcohol Target", color = SpotOnAlcohol, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = alcBudgetInput,
                                    onValueChange = {
                                        alcBudgetInput = it
                                        val b = budgetInput.toDoubleOrNull() ?: 120.0
                                        val a = it.toDoubleOrNull() ?: 80.0
                                        val t = tobBudgetInput.toDoubleOrNull() ?: 40.0
                                        onUpdateMonthlyBudget(b, a, t)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = SpotOnTextPrimary,
                                        unfocusedTextColor = SpotOnTextPrimary,
                                        focusedContainerColor = SpotOnCardBg,
                                        unfocusedContainerColor = SpotOnCardBg,
                                        focusedBorderColor = SpotOnAlcohol,
                                        unfocusedBorderColor = SpotOnCardBorder
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Tobacco Target
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Tobacco Target", color = SpotOnTobacco, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = tobBudgetInput,
                                    onValueChange = {
                                        tobBudgetInput = it
                                        val b = budgetInput.toDoubleOrNull() ?: 120.0
                                        val a = alcBudgetInput.toDoubleOrNull() ?: 80.0
                                        val t = it.toDoubleOrNull() ?: 40.0
                                        onUpdateMonthlyBudget(b, a, t)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = SpotOnTextPrimary,
                                        unfocusedTextColor = SpotOnTextPrimary,
                                        focusedContainerColor = SpotOnCardBg,
                                        unfocusedContainerColor = SpotOnCardBg,
                                        focusedBorderColor = SpotOnTobacco,
                                        unfocusedBorderColor = SpotOnCardBorder
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 3. CURRENCY
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CURRENCY",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("EUR" to "EUR (€)", "USD" to "USD ($)", "GBP" to "GBP (£)", "CZK" to "CZK (Kč)", "PLN" to "PLN (zł)").forEach { (code, label) ->
                        val isSelected = settings.currency == code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .clickable { onUpdateCurrency(code) }
                                .testTag("currency_$code")
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else SpotOnTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 4. PRIVACY & STORAGE MODE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRIVACY & STORAGE MODE",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "local" to "Local Only (SQLite)",
                        "cloud" to "Cloud Sync (Premium)"
                    ).forEach { (mode, label) ->
                        val isSelected = settings.privacyMode == mode
                        val isCloudLocked = mode == "cloud" && !subscriptionState.canUseCloudSync
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCloudLocked -> SpotOnSurfaceElevated.copy(alpha = 0.6f)
                                isSelected -> Color(0xFF1E2D4F)
                                else -> SpotOnSurfaceElevated
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                when {
                                    isCloudLocked -> SpotOnGold.copy(alpha = 0.6f)
                                    isSelected -> SpotOnPrimary
                                    else -> SpotOnCardBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (isCloudLocked) onOpenPaywall() else onUpdatePrivacyMode(mode)
                                }
                                .testTag("privacy_mode_$mode")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (mode == "local") SpotOnSuccess else SpotOnSecondary)
                                )
                                Text(
                                    text = if (isCloudLocked) "$label 🔒" else label,
                                    color = when {
                                        isCloudLocked -> SpotOnGold
                                        isSelected -> Color.White
                                        else -> SpotOnTextSecondary
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 5. SECURITY PIN LOCK
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SECURITY PIN LOCK",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Require PIN on App Launch",
                                color = SpotOnTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (settings.pinEnabled) "PIN code active (••••)" else "No PIN protection",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Switch(
                            checked = settings.pinEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showPinDialog = true
                                } else {
                                    onSetPin("", false)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SpotOnPrimary,
                                uncheckedThumbColor = SpotOnTextMuted,
                                uncheckedTrackColor = SpotOnCardBg
                            )
                        )
                    }
                }
            }

            // 6. DATA MANAGEMENT (GDPR)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DATA MANAGEMENT (GDPR)",
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Seed sample data button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpotOnSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onResetSampleData() }
                            .testTag("seed_sample_data_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = SpotOnPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Reload Sample Data", color = SpotOnTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Clear data button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2A151C),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnDanger),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showClearDialog = true }
                            .testTag("clear_data_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = "Delete", tint = SpotOnDanger, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Wipe All Data", color = SpotOnDanger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Set PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit Security PIN", color = SpotOnTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter a 4-digit code to protect your spending privacy.", color = SpotOnTextMuted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinInput = it },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        placeholder = { Text("1234", color = SpotOnTextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SpotOnTextPrimary,
                            unfocusedTextColor = SpotOnTextPrimary,
                            focusedContainerColor = SpotOnCardBg,
                            unfocusedContainerColor = SpotOnCardBg,
                            focusedBorderColor = SpotOnPrimary,
                            unfocusedBorderColor = SpotOnCardBorder
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length == 4) {
                            onSetPin(pinInput, true)
                            showPinDialog = false
                            pinInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                    enabled = pinInput.length == 4
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel", color = SpotOnTextMuted)
                }
            },
            containerColor = SpotOnCardBg
        )
    }

    // Wipe All Data Confirmation Dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Erase All Data?", color = SpotOnDanger, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This action permanently deletes all logged purchases, budgets, and settings according to GDPR right to be forgotten.",
                    color = SpotOnTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnDanger)
                ) {
                    Text("Erase Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = SpotOnTextMuted)
                }
            },
            containerColor = SpotOnCardBg
        )
    }
}
