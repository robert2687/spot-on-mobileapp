package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PresetItem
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    category: String,
    subcategory: String,
    price: String,
    quantity: Double,
    place: String,
    note: String,
    currencySymbol: String,
    language: String,
    alcoholPresets: List<PresetItem>,
    tobaccoPresets: List<PresetItem>,
    onCategoryChange: (String) -> Unit,
    onPresetSelect: (PresetItem) -> Unit,
    onSubcategoryChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onIncrementQuantity: () -> Unit,
    onDecrementQuantity: () -> Unit,
    onPlaceChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onQuickAmountClick: (Double) -> Unit,
    onAmountIncrementClick: (Double) -> Unit,
    onScanReceiptClick: () -> Unit,
    onSaveClick: () -> Unit,
    isEditing: Boolean = false
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presets = if (category == "alcohol") alcoholPresets else tobaccoPresets
    val quickAmounts = listOf(2.50, 5.00, 9.00, 10.00, 20.00, 50.00)
    val places = listOf("bar", "shop", "restaurant", "home", "gas_station", "other")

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
            // Header: "Add Purchase" + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit Purchase" else SpotOnStrings.get("add_purchase", language),
                    color = SpotOnTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("quick_add_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Category Toggle Tabs (Alcohol vs Tobacco)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SpotOnSurfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Alcohol Tab
                val isAlcohol = category == "alcohol"
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isAlcohol) Color(0xFF1E2D4F) else Color.Transparent,
                    border = if (isAlcohol) androidx.compose.foundation.BorderStroke(1.dp, SpotOnPrimary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCategoryChange("alcohol") }
                        .testTag("category_alcohol_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WineBar,
                            contentDescription = "Alcohol",
                            tint = if (isAlcohol) SpotOnAlcohol else SpotOnTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = SpotOnStrings.get("alcohol", language),
                            color = if (isAlcohol) SpotOnTextPrimary else SpotOnTextMuted,
                            fontSize = 13.sp,
                            fontWeight = if (isAlcohol) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                // Tobacco Tab
                val isTobacco = category == "tobacco"
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isTobacco) Color(0xFF2A1F18) else Color.Transparent,
                    border = if (isTobacco) androidx.compose.foundation.BorderStroke(1.dp, SpotOnTobacco) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCategoryChange("tobacco") }
                        .testTag("category_tobacco_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmokingRooms,
                            contentDescription = "Tobacco",
                            tint = if (isTobacco) SpotOnTobacco else SpotOnTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = SpotOnStrings.get("tobacco", language),
                            color = if (isTobacco) SpotOnTextPrimary else SpotOnTextMuted,
                            fontSize = 13.sp,
                            fontWeight = if (isTobacco) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Quick Presets Carousel
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = SpotOnStrings.get("quick_presets", language),
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = SpotOnStrings.get("tap_to_fill", language),
                        color = SpotOnTextMuted,
                        fontSize = 11.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val isSelected = subcategory == preset.name
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFF1E2D4F) else SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .clickable { onPresetSelect(preset) }
                                .testTag("preset_${preset.name}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = preset.name,
                                    color = SpotOnTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$currencySymbol${String.format(Locale.US, "%.2f", preset.defaultPrice)}",
                                    color = if (category == "alcohol") SpotOnAlcohol else SpotOnTobacco,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Item Description Input
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = SpotOnStrings.get("item_description", language),
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = subcategory,
                    onValueChange = onSubcategoryChange,
                    placeholder = { Text("e.g. Beer, Wine, Cigarettes", color = SpotOnTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SpotOnTextPrimary,
                        unfocusedTextColor = SpotOnTextPrimary,
                        focusedContainerColor = SpotOnSurfaceElevated,
                        unfocusedContainerColor = SpotOnSurfaceElevated,
                        focusedBorderColor = SpotOnPrimary,
                        unfocusedBorderColor = SpotOnCardBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("item_description_input")
                )
            }

            // Price & Quantity Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Price field
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = SpotOnStrings.get("price", language),
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = price,
                        onValueChange = onPriceChange,
                        leadingIcon = { Text(currencySymbol, color = SpotOnTextSecondary, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SpotOnTextPrimary,
                            unfocusedTextColor = SpotOnTextPrimary,
                            focusedContainerColor = SpotOnSurfaceElevated,
                            unfocusedContainerColor = SpotOnSurfaceElevated,
                            focusedBorderColor = SpotOnPrimary,
                            unfocusedBorderColor = SpotOnCardBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("price_input")
                    )
                }

                // Quantity Stepper
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = SpotOnStrings.get("quantity", language),
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpotOnSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDecrementQuantity,
                                modifier = Modifier.size(36.dp).testTag("qty_minus")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = SpotOnTextPrimary)
                            }

                            Text(
                                text = quantity.toInt().toString(),
                                color = SpotOnTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = onIncrementQuantity,
                                modifier = Modifier.size(36.dp).testTag("qty_plus")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = SpotOnTextPrimary)
                            }
                        }
                    }
                }
            }

            // Quick Add Amounts Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "⚡", fontSize = 12.sp)
                        Text(
                            text = SpotOnStrings.get("quick_add_amounts", language),
                            color = SpotOnTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = SpotOnStrings.get("common_and_recent", language),
                        color = SpotOnTextMuted,
                        fontSize = 10.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAmounts.forEach { amount ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                            modifier = Modifier
                                .clickable { onQuickAmountClick(amount) }
                                .testTag("quick_amount_$amount")
                        ) {
                            Text(
                                text = "$currencySymbol${String.format(Locale.US, "%.2f", amount)}",
                                color = SpotOnPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Increments (+5, +10)
                    listOf(5.0, 10.0).forEach { inc ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1E2D4F),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnPrimary),
                            modifier = Modifier.clickable { onAmountIncrementClick(inc) }
                        ) {
                            Text(
                                text = "+$currencySymbol${inc.toInt()}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Place Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = SpotOnStrings.get("place", language),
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
                    places.forEach { pl ->
                        val isSelected = place == pl
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .clickable { onPlaceChange(pl) }
                                .testTag("place_chip_$pl")
                        ) {
                            Text(
                                text = pl.replace('_', ' ').replaceFirstChar { it.uppercase() },
                                color = if (isSelected) Color.White else SpotOnTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Note (Optional)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = SpotOnStrings.get("note", language),
                    color = SpotOnTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    placeholder = { Text("e.g. After work social, Dinner with friends", color = SpotOnTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SpotOnTextPrimary,
                        unfocusedTextColor = SpotOnTextPrimary,
                        focusedContainerColor = SpotOnSurfaceElevated,
                        unfocusedContainerColor = SpotOnSurfaceElevated,
                        focusedBorderColor = SpotOnPrimary,
                        unfocusedBorderColor = SpotOnCardBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("note_input")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action Buttons: Scan Receipt & Save Purchase
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Scan receipt button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(50.dp)
                        .clickable { onScanReceiptClick() }
                        .testTag("scan_receipt_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Scan",
                            tint = SpotOnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = SpotOnStrings.get("scan_receipt", language),
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Save button
                Button(
                    onClick = onSaveClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(50.dp)
                        .testTag("save_purchase_button")
                ) {
                    Text(
                        text = SpotOnStrings.get("save_purchase", language),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
