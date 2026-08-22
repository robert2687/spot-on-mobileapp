package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSubscriptionState
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.theme.SpotOnGold
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary

@Composable
fun ExportScreen(
    language: String,
    subscriptionState: UserSubscriptionState,
    onGetCsv: (period: String) -> String,
    onGetJson: (period: String) -> String,
    onGetPdfText: (period: String) -> String,
    onRequestPdfExport: (period: String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedPeriod by remember { mutableStateOf("month") } // month, 7days, all
    var selectedFormat by remember { mutableStateOf("CSV") } // CSV, JSON, PDF
    var copyNotice by remember { mutableStateOf(false) }

    val exportData = when (selectedFormat) {
        "CSV" -> onGetCsv(selectedPeriod)
        "JSON" -> onGetJson(selectedPeriod)
        else -> onGetPdfText(selectedPeriod)
    }
    val linesCount = exportData.lines().size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpotOnDarkBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "Export & Reports",
                color = SpotOnTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Download CSV, formatted JSON, or certified PDF audit reports",
                color = SpotOnTextMuted,
                fontSize = 12.sp
            )
        }

        // Time Range & Format Selectors Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SpotOnCardBg,
            border = BorderStroke(1.dp, SpotOnCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "TIME RANGE",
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
                        "month" to "This Month",
                        "7days" to "Last 7 Days",
                        "all" to "All Time"
                    ).forEach { (p, label) ->
                        val isSelected = selectedPeriod == p
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SpotOnPrimary else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_period_$p")
                        ) {
                            Button(
                                onClick = { selectedPeriod = p },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) SpotOnPrimary else Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else SpotOnTextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EXPORT FORMAT",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    if (selectedFormat == "CSV") {
                        Text(
                            text = "✓ 100% Free • No Ads Ever",
                            color = SpotOnSuccess,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "CSV" to "CSV Data",
                        "JSON" to "JSON",
                        "PDF" to "PDF Report"
                    ).forEach { (f, label) ->
                        val isSelected = selectedFormat == f
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) (if (f == "PDF") SpotOnGold else SpotOnPrimary) else SpotOnSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) (if (f == "PDF") SpotOnGold else SpotOnPrimary) else SpotOnCardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_format_$f")
                        ) {
                            Button(
                                onClick = { selectedFormat = f },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) (if (f == "PDF") SpotOnGold else SpotOnPrimary) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.Black else SpotOnTextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Preview Box
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SpotOnCardBg,
            border = BorderStroke(1.dp, SpotOnCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DOCUMENT PREVIEW ($linesCount lines)",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = when (selectedFormat) {
                            "CSV" -> "RFC 4180 Standard"
                            "JSON" -> "Valid UTF-8 JSON"
                            else -> "Certified Audit PDF"
                        },
                        color = if (selectedFormat == "PDF") SpotOnGold else SpotOnPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Monospace scrollable preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(SpotOnSurfaceElevated, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .horizontalScroll(rememberScrollState())
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = exportData,
                        color = SpotOnTextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // PDF Policy Banner if Free
        if (selectedFormat == "PDF" && !subscriptionState.isPremium) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SpotOnSurfaceElevated,
                border = BorderStroke(1.dp, SpotOnCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = SpotOnGold)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Free PDF Export with Sponsor Message",
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Free users view a short 5-sec sponsor ad before downloading. Or upgrade to Premium for instant export.",
                            color = SpotOnTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Action Buttons: Share / Download, Copy
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    if (selectedFormat == "PDF") {
                        onRequestPdfExport(selectedPeriod)
                    } else {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, exportData)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Export SpotOn Data")
                        context.startActivity(shareIntent)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedFormat == "PDF") SpotOnGold else SpotOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("export_share_button")
            ) {
                Icon(
                    imageVector = if (selectedFormat == "PDF") Icons.Default.FileDownload else Icons.Default.Share,
                    contentDescription = "Action",
                    tint = if (selectedFormat == "PDF") Color.Black else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (selectedFormat == "PDF") "Generate & Download PDF" else "Share $selectedFormat File",
                    color = if (selectedFormat == "PDF") Color.Black else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("SpotOn Export", exportData)
                    clipboard.setPrimaryClip(clip)
                    copyNotice = true
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SpotOnCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("export_copy_button")
            ) {
                Icon(
                    imageVector = if (copyNotice) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = if (copyNotice) SpotOnSuccess else SpotOnTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (copyNotice) "Copied to Clipboard!" else "Copy to Clipboard",
                    color = SpotOnTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
