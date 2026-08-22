package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSettings
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTobacco
import java.util.Locale

@Composable
fun BudgetEditDialog(
    isVisible: Boolean,
    settings: UserSettings,
    onDismiss: () -> Unit,
    onSave: (budget: Double, alcohol: Double, tobacco: Double) -> Unit
) {
    if (!isVisible) return

    var totalInput by remember(settings.monthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.monthlyBudget))
    }
    var alcInput by remember(settings.alcoholMonthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.alcoholMonthlyBudget))
    }
    var tobInput by remember(settings.tobaccoMonthlyBudget) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.tobaccoMonthlyBudget))
    }

    val currencySymbol = if (settings.currency == "EUR") "€" else if (settings.currency == "USD") "$" else if (settings.currency == "GBP") "£" else "${settings.currency} "

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Manage Monthly Budget & Limits",
                color = SpotOnTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Configure monthly goals. You will receive an alert at 80% usage.",
                    color = SpotOnTextMuted,
                    fontSize = 12.sp
                )

                // Total Monthly Limit
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Total Monthly Limit", color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = totalInput,
                        onValueChange = { totalInput = it },
                        leadingIcon = { Text(currencySymbol, color = SpotOnPrimary, fontWeight = FontWeight.Bold) },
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
                        modifier = Modifier.fillMaxWidth().testTag("budget_dialog_total_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Alcohol Limit
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Alcohol Target", color = SpotOnAlcohol, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = alcInput,
                            onValueChange = { alcInput = it },
                            leadingIcon = { Text(currencySymbol, color = SpotOnAlcohol, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = SpotOnTextPrimary,
                                unfocusedTextColor = SpotOnTextPrimary,
                                focusedContainerColor = SpotOnCardBg,
                                unfocusedContainerColor = SpotOnCardBg,
                                focusedBorderColor = SpotOnAlcohol,
                                unfocusedBorderColor = SpotOnCardBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("budget_dialog_alc_input")
                        )
                    }

                    // Tobacco Limit
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Tobacco Target", color = SpotOnTobacco, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = tobInput,
                            onValueChange = { tobInput = it },
                            leadingIcon = { Text(currencySymbol, color = SpotOnTobacco, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = SpotOnTextPrimary,
                                unfocusedTextColor = SpotOnTextPrimary,
                                focusedContainerColor = SpotOnCardBg,
                                unfocusedContainerColor = SpotOnCardBg,
                                focusedBorderColor = SpotOnTobacco,
                                unfocusedBorderColor = SpotOnCardBorder
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("budget_dialog_tob_input")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tot = totalInput.toDoubleOrNull() ?: 120.0
                    val alc = alcInput.toDoubleOrNull() ?: 80.0
                    val tob = tobInput.toDoubleOrNull() ?: 40.0
                    onSave(tot, alc, tob)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Goals")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SpotOnTextMuted)
            }
        },
        containerColor = SpotOnCardBg
    )
}
