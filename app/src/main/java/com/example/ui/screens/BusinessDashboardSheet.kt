package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BusinessStaffMember
import com.example.data.model.ExpenseEvent
import com.example.data.model.UserSubscriptionState
import com.example.ui.theme.SpotOnBusinessBadge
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDashboardSheet(
    isVisible: Boolean,
    subscriptionState: UserSubscriptionState,
    staffMembers: List<BusinessStaffMember>,
    events: List<ExpenseEvent>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onUpdateBusinessConfig: (businessName: String, staffName: String, enabled: Boolean) -> Unit,
    onExportBusinessAuditReport: () -> Unit
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var businessNameInput by remember { mutableStateOf(subscriptionState.businessName) }
    var activeStaff by remember { mutableStateOf(subscriptionState.activeStaffName) }
    var isBusinessMode by remember { mutableStateOf(subscriptionState.isBusinessModeActive) }

    val totalSpend = events.sumOf { it.totalCost }
    val netCost = totalSpend * 0.8333 // Excluding ~20% VAT
    val vatAmount = totalSpend - netCost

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(SpotOnBusinessBadge, Color(0xFF059669))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Business",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Business Mini-Dashboard",
                            color = SpotOnTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hospitality, multi-user logging & tax reports",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("business_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Business Mode Active Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = BorderStroke(1.dp, SpotOnCardBorder),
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
                            text = "Business Tagging Mode",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBusinessMode) "Active: Logging as $activeStaff" else "Disabled: Logging as Personal",
                            color = if (isBusinessMode) SpotOnBusinessBadge else SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = isBusinessMode,
                        onCheckedChange = {
                            isBusinessMode = it
                            onUpdateBusinessConfig(businessNameInput, activeStaff, it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SpotOnBusinessBadge
                        ),
                        modifier = Modifier.testTag("business_mode_switch")
                    )
                }
            }

            // Financial & Tax Summary Cards
            Text(
                text = "FINANCIAL & TAX OVERVIEW",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Gross Total
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Gross Purchases", color = SpotOnTextMuted, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.2f", totalSpend)} $currencySymbol",
                            color = SpotOnTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Estimated VAT
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Input VAT (Est. 20%)", color = SpotOnTextMuted, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.2f", vatAmount)} $currencySymbol",
                            color = SpotOnBusinessBadge,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Active Staff Switcher
            Text(
                text = "SELECT ACTIVE STAFF MEMBER",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                staffMembers.forEach { member ->
                    val isSelected = activeStaff == member.name
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF132B22) else SpotOnSurfaceElevated,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) SpotOnBusinessBadge else SpotOnCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeStaff = member.name
                                onUpdateBusinessConfig(businessNameInput, member.name, isBusinessMode)
                            }
                            .testTag("staff_select_${member.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) SpotOnBusinessBadge else SpotOnSurfaceHighlight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.Black else SpotOnTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = member.name,
                                        color = SpotOnTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Role: ${member.role} • ${member.shiftLogsCount} shift logs",
                                        color = SpotOnTextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Active", tint = SpotOnBusinessBadge)
                            }
                        }
                    }
                }
            }

            // Export Business Audit Report Button
            Button(
                onClick = onExportBusinessAuditReport,
                colors = ButtonDefaults.buttonColors(containerColor = SpotOnBusinessBadge),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("export_business_report_button")
            ) {
                Icon(Icons.Default.Description, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Export Monthly Business Tax Report",
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
