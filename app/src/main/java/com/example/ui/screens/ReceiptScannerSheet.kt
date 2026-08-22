package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.util.GoogleAiReceiptService
import com.example.data.util.ReceiptExtractionResult
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import kotlinx.coroutines.launch
import java.util.Locale

data class SampleReceipt(
    val venue: String,
    val category: String,
    val item: String,
    val price: Double,
    val place: String,
    val note: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScannerSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onApplyReceipt: (item: String, price: Double, category: String, place: String, note: String) -> Unit,
    currencySymbol: String
) {
    if (!isVisible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var isProcessing by remember { mutableStateOf(false) }
    var processingStatusText by remember { mutableStateOf("Processing with Google AI...") }
    var scannedResult by remember { mutableStateOf<ReceiptExtractionResult?>(null) }
    var showRawOcrText by remember { mutableStateOf(false) }

    // Launcher for selecting an image from the device gallery / documents
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                processingStatusText = "Analyzing receipt with Google AI (gemini-3.5-flash)..."
                val result = GoogleAiReceiptService.processReceiptUri(context, uri)
                isProcessing = false
                if (result.isSuccess) {
                    scannedResult = result.getOrNull()
                }
            }
        }
    }

    // Launcher for capturing photo directly from camera preview
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            scope.launch {
                isProcessing = true
                processingStatusText = "Transcribing receipt with Google AI OCR..."
                val result = GoogleAiReceiptService.processReceiptImage(bitmap)
                isProcessing = false
                if (result.isSuccess) {
                    scannedResult = result.getOrNull()
                }
            }
        }
    }

    val sampleReceipts = listOf(
        SampleReceipt(
            venue = "The Local Tavern",
            category = "alcohol",
            item = "Craft Pint & Cider",
            price = 12.40,
            place = "bar",
            note = "Scanned receipt: The Local Tavern"
        ),
        SampleReceipt(
            venue = "Corner Mart Shop",
            category = "tobacco",
            item = "Cigarettes Pack",
            price = 8.50,
            place = "shop",
            note = "Scanned receipt: Corner Mart"
        ),
        SampleReceipt(
            venue = "Vinoteca Wine Cellar",
            category = "alcohol",
            item = "Red Wine Bottle",
            price = 14.50,
            place = "shop",
            note = "Scanned receipt: Vinoteca"
        ),
        SampleReceipt(
            venue = "Sunset Cocktail Lounge",
            category = "alcohol",
            item = "2x Cocktails",
            price = 18.00,
            place = "bar",
            note = "Scanned receipt: Sunset Lounge"
        ),
        SampleReceipt(
            venue = "Express Fuel & Tobacco",
            category = "tobacco",
            item = "Vape Pod Refill",
            price = 13.00,
            place = "gas_station",
            note = "Scanned receipt: Express Fuel"
        )
    )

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
            // Header: Receipt Scanner + Close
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E2D4F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Google AI Receipt Scanner",
                            tint = SpotOnPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Google AI Receipt OCR",
                                color = SpotOnTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF102A43)
                            ) {
                                Text(
                                    text = "GEMINI",
                                    color = SpotOnPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Extract merchant, items, totals & category from photo",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("receipt_scanner_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Photo Capture & Upload Actions
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF334155)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = SpotOnPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = processingStatusText,
                            color = SpotOnTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E2D4F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = "Camera",
                                tint = SpotOnPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Scan Receipt Image",
                            color = SpotOnTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Extracts line items, taxes, venue & amounts instantly",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Camera Capture Button
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("receipt_scan_camera_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Camera",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Camera",
                                        color = Color(0xFF0F172A),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Gallery Upload Button
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("receipt_scan_gallery_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = "Gallery",
                                        tint = SpotOnTextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Gallery",
                                        color = SpotOnTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Extracted Result Card (Visible when scan finishes)
            AnimatedVisibility(
                visible = scannedResult != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                scannedResult?.let { result ->
                    val isAlcohol = result.category == "alcohol"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SpotOnSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, SpotOnPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Extracted",
                                        tint = SpotOnPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Google AI Extraction Success",
                                        color = SpotOnPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isAlcohol) Color(0xFF1E2D4F) else Color(0xFF2A1F18)
                                ) {
                                    Text(
                                        text = result.category.replaceFirstChar { it.uppercase() },
                                        color = if (isAlcohol) SpotOnAlcohol else SpotOnTobacco,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Merchant and Total
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = result.merchantName,
                                        color = SpotOnTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    result.merchantAddress?.let { addr ->
                                        Text(
                                            text = addr,
                                            color = SpotOnTextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                    result.dateTime?.let { dt ->
                                        Text(
                                            text = dt,
                                            color = SpotOnTextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Text(
                                    text = "$currencySymbol${String.format(Locale.US, "%.2f", result.totalAmount)}",
                                    color = SpotOnPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Itemized Lines
                            if (result.lineItems.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "ITEMIZED BREAKDOWN",
                                            color = SpotOnTextMuted,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        result.lineItems.forEach { item ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${item.quantity}x ${item.name}",
                                                    color = SpotOnTextSecondary,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    text = "$currencySymbol${String.format(Locale.US, "%.2f", item.totalPrice)}",
                                                    color = SpotOnTextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Raw OCR Text Expandable View
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRawOcrText = !showRawOcrText },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = "OCR Text",
                                        tint = SpotOnTextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (showRawOcrText) "Hide Raw OCR Transcript" else "View Raw OCR Transcript",
                                        color = SpotOnTextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            if (showRawOcrText) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF0A0F1D),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = result.rawText,
                                        color = Color(0xFF94A3B8),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            // CTA Apply Button
                            Button(
                                onClick = {
                                    onApplyReceipt(
                                        result.primaryItemName,
                                        result.totalAmount,
                                        result.category,
                                        result.placeType,
                                        result.notes
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("apply_scanned_receipt_btn")
                            ) {
                                Text(
                                    text = "Auto-Fill Expense Log (${result.primaryItemName})",
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Samples Header
            Text(
                text = "OR TEST WITH SAMPLE RECEIPT",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Sample Receipts List
            sampleReceipts.forEach { sample ->
                val isAlcohol = sample.category == "alcohol"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpotOnSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onApplyReceipt(
                                sample.item,
                                sample.price,
                                sample.category,
                                sample.place,
                                sample.note
                            )
                        }
                        .testTag("sample_receipt_${sample.venue}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = sample.venue,
                                    color = SpotOnTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isAlcohol) Color(0xFF1E2D4F) else Color(0xFF2A1F18)
                                ) {
                                    Text(
                                        text = sample.category.replaceFirstChar { it.uppercase() },
                                        color = if (isAlcohol) SpotOnAlcohol else SpotOnTobacco,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "${sample.item} · $currencySymbol${String.format(Locale.US, "%.2f", sample.price)}",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Select",
                            tint = SpotOnTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
