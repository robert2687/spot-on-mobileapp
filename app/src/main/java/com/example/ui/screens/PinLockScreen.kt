package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDanger
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary

@Composable
fun PinLockScreen(
    onUnlockSuccess: () -> Unit,
    verifyPin: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var enteredDigits by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    fun addDigit(d: String) {
        if (enteredDigits.length < 4) {
            val updated = enteredDigits + d
            enteredDigits = updated
            isError = false
            if (updated.length == 4) {
                if (verifyPin(updated)) {
                    onUnlockSuccess()
                } else {
                    isError = true
                    enteredDigits = ""
                }
            }
        }
    }

    fun removeDigit() {
        if (enteredDigits.isNotEmpty()) {
            enteredDigits = enteredDigits.dropLast(1)
            isError = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpotOnDarkBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SpotOnSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = if (isError) SpotOnDanger else SpotOnPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = if (isError) "Incorrect PIN, try again" else "Enter 4-Digit PIN",
                color = if (isError) SpotOnDanger else SpotOnTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // 4 Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..3) {
                    val isFilled = i < enteredDigits.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) {
                                    if (isError) SpotOnDanger else SpotOnPrimary
                                } else {
                                    SpotOnSurfaceElevated
                                }
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Number Pad Grid (1 to 9, then backspace, 0)
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(64.dp))
                            } else if (key == "DEL") {
                                Surface(
                                    shape = CircleShape,
                                    color = SpotOnSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clickable { removeDigit() }
                                        .testTag("pin_key_del")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = SpotOnTextPrimary, modifier = Modifier.size(22.dp))
                                    }
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = SpotOnSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clickable { addDigit(key) }
                                        .testTag("pin_key_$key")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            color = SpotOnTextPrimary,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
