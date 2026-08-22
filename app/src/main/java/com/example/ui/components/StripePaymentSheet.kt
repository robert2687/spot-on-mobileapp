package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddonPack
import com.example.data.model.SubscriptionTier
import com.example.data.util.CardBrand
import com.example.data.util.StripeCardInput
import com.example.data.util.StripeCheckoutState
import com.example.data.util.StripePaymentMethodType
import com.example.data.util.StripePaymentService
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
import kotlinx.coroutines.launch
import java.util.Locale

// Stripe Branding Colors
val StripeBlurple = Color(0xFF635BFF)
val StripeDarkBlurple = Color(0xFF4B45D6)
val StripeAccentLight = Color(0xFF7A73FF)
val StripeSuccessGreen = Color(0xFF00D924)
val StripeBadgeBg = Color(0xFF0A2540)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StripePaymentSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onPaymentConfirmed: (tier: SubscriptionTier?, addon: AddonPack?) -> Unit
) {
    if (!isVisible) return

    val checkoutState by StripePaymentService.checkoutState.collectAsState()
    val isTestMode by StripePaymentService.isTestMode.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var postalCode by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }
    var showReceiptDialog by remember { mutableStateOf<StripeCheckoutState.Success?>(null) }
    var selectedMethod by remember { mutableStateOf(StripePaymentMethodType.CARD) }

    val detectedBrand = CardBrand.detect(cardNumber)
    val cardInput = StripeCardInput(
        number = cardNumber,
        expiry = expiry,
        cvc = cvc,
        postalCode = postalCode,
        cardholderName = cardholderName
    )

    ModalBottomSheet(
        onDismissRequest = {
            if (checkoutState !is StripeCheckoutState.Processing) {
                StripePaymentService.resetCheckout()
                onDismiss()
            }
        },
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
            // STRIPE BRAND HEADER & SECURITY BADGE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StripeBlurple,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "S",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Stripe Checkout",
                                color = SpotOnTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (isTestMode) Color(0xFF452200) else StripeBadgeBg,
                                border = BorderStroke(0.5.dp, if (isTestMode) SpotOnGold else StripeBlurple)
                            ) {
                                Text(
                                    text = if (isTestMode) "TEST MODE" else "256-BIT SSL",
                                    color = if (isTestMode) SpotOnGold else Color(0xFF68D391),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "Secured end-to-end payment gateway",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = {
                        StripePaymentService.resetCheckout()
                        onDismiss()
                    },
                    enabled = checkoutState !is StripeCheckoutState.Processing,
                    modifier = Modifier.size(32.dp).testTag("stripe_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ORDER SUMMARY CARD
            when (val state = checkoutState) {
                is StripeCheckoutState.Ready -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SpotOnSurfaceElevated,
                        border = BorderStroke(1.dp, SpotOnCardBorder),
                        modifier = Modifier.fillMaxWidth().testTag("stripe_order_summary")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.targetTitle,
                                        color = SpotOnTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (state.isSubscription) "Recurring subscription • Cancel anytime" else "One-time lifetime payment • Never billed again",
                                        color = SpotOnTextMuted,
                                        fontSize = 11.sp
                                    )
                                }

                                Text(
                                    text = "€${String.format(Locale.US, "%.2f", state.amount)}",
                                    color = SpotOnGold,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            HorizontalDivider(color = SpotOnCardBorder, thickness = 1.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = SpotOnSuccess, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "Client Secret: ${state.clientSecret.take(16)}...",
                                        color = SpotOnTextMuted,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Text(
                                    text = "Total due today",
                                    color = SpotOnTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                is StripeCheckoutState.Success -> {
                    // Celebration Banner
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0F3622),
                        border = BorderStroke(1.dp, SpotOnSuccess),
                        modifier = Modifier.fillMaxWidth().testTag("stripe_success_view")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Payment Approved",
                                tint = SpotOnSuccess,
                                modifier = Modifier.size(48.dp)
                            )

                            Text(
                                text = "Payment Succeeded!",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Your upgrade to ${state.itemName} has been instantly unlocked in your account.",
                                color = SpotOnTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Transaction ID: ${state.transactionId}",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showReceiptDialog = state },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SpotOnTextSecondary),
                                    modifier = Modifier.weight(1f).testTag("view_receipt_button")
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("View Receipt", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        StripePaymentService.resetCheckout()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnSuccess),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("stripe_done_button")
                                ) {
                                    Text("Start Using Now", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                is StripeCheckoutState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF3F131A),
                        border = BorderStroke(1.dp, Color(0xFFF43F5E)),
                        modifier = Modifier.fillMaxWidth().testTag("stripe_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFF43F5E))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Payment Failed",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.message,
                                    color = SpotOnTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                else -> {}
            }

            // Only show payment input when not yet in successful state
            if (checkoutState !is StripeCheckoutState.Success) {
                // PAYMENT METHOD TOGGLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMethodTab(
                        title = "Credit / Debit Card",
                        icon = Icons.Default.CreditCard,
                        isSelected = selectedMethod == StripePaymentMethodType.CARD,
                        onClick = { selectedMethod = StripePaymentMethodType.CARD },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_card"
                    )

                    PaymentMethodTab(
                        title = "Google Pay",
                        icon = Icons.Default.Fingerprint,
                        isSelected = selectedMethod == StripePaymentMethodType.GOOGLE_PAY,
                        onClick = { selectedMethod = StripePaymentMethodType.GOOGLE_PAY },
                        modifier = Modifier.weight(1f),
                        testTag = "tab_gpay"
                    )
                }

                // TEST MODE TOGGLE & PRESET CHIPS
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF131A2B),
                    border = BorderStroke(1.dp, SpotOnCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Sandbox Test Environment",
                                    color = SpotOnTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Switch(
                                checked = isTestMode,
                                onCheckedChange = { StripePaymentService.toggleTestMode(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = StripeBlurple
                                ),
                                modifier = Modifier.testTag("stripe_test_mode_switch")
                            )
                        }

                        if (isTestMode && selectedMethod == StripePaymentMethodType.CARD) {
                            Text(
                                text = "Quick Fill Test Cards:",
                                color = SpotOnTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StripePaymentService.testCardPresets.forEach { preset ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (preset.willSucceed) SpotOnSurfaceHighlight else Color(0xFF3B151C),
                                        border = BorderStroke(1.dp, if (preset.willSucceed) StripeBlurple.copy(alpha = 0.5f) else Color(0xFFF43F5E)),
                                        modifier = Modifier
                                            .clickable {
                                                cardNumber = preset.cardNumber
                                                expiry = preset.expiry
                                                cvc = preset.cvc
                                                postalCode = preset.postalCode
                                                cardholderName = "Alex Dev"
                                            }
                                            .testTag("test_card_${preset.title.take(6)}")
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                            Text(
                                                text = preset.title,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = preset.cardNumber,
                                                color = SpotOnTextMuted,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // PAYMENT DETAILS FORM (CARD OR GOOGLE PAY)
                if (selectedMethod == StripePaymentMethodType.CARD) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Card Number Field
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }.take(16)
                                cardNumber = StripePaymentService.formatCardNumberDisplay(clean)
                            },
                            label = { Text("Card Number") },
                            placeholder = { Text("4242 4242 4242 4242") },
                            leadingIcon = {
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = StripeBlurple)
                            },
                            trailingIcon = {
                                if (detectedBrand != CardBrand.UNKNOWN) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFF233054),
                                        modifier = Modifier.padding(end = 8.dp)
                                    ) {
                                        Text(
                                            text = detectedBrand.displayName,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            colors = stripeTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("stripe_card_number_input")
                        )

                        // Expiry and CVC Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = expiry,
                                onValueChange = { input ->
                                    val clean = input.filter { it.isDigit() }.take(4)
                                    expiry = StripePaymentService.formatExpiryDisplay(clean)
                                },
                                label = { Text("Expires (MM/YY)") },
                                placeholder = { Text("12/28") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                colors = stripeTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("stripe_card_expiry_input")
                            )

                            OutlinedTextField(
                                value = cvc,
                                onValueChange = { input ->
                                    val clean = input.filter { it.isDigit() }.take(4)
                                    cvc = clean
                                },
                                label = { Text("CVC / CVV") },
                                placeholder = { Text("123") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                colors = stripeTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("stripe_card_cvc_input")
                            )
                        }

                        // Postal Code & Name Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = postalCode,
                                onValueChange = { postalCode = it.take(10) },
                                label = { Text("Postal / ZIP") },
                                placeholder = { Text("75001") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                                colors = stripeTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.9f).testTag("stripe_card_zip_input")
                            )

                            OutlinedTextField(
                                value = cardholderName,
                                onValueChange = { cardholderName = it.take(40) },
                                label = { Text("Cardholder Name") },
                                placeholder = { Text("Jane Doe") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                                colors = stripeTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.1f).testTag("stripe_cardholder_name_input")
                            )
                        }
                    }
                } else {
                    // GOOGLE PAY VIEW
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SpotOnSurfaceElevated,
                        border = BorderStroke(1.dp, StripeBlurple.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = StripeBlurple, modifier = Modifier.size(36.dp))
                            Text(
                                text = "Express One-Touch Payment",
                                color = SpotOnTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pay directly with cards saved in your Google Account without manually typing card numbers.",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // CTA ACTION BUTTON
                val isProcessing = checkoutState is StripeCheckoutState.Processing
                val readyState = checkoutState as? StripeCheckoutState.Ready

                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (selectedMethod == StripePaymentMethodType.CARD) {
                                StripePaymentService.confirmCardPayment(cardInput) { tier, addon ->
                                    onPaymentConfirmed(tier, addon)
                                }
                            } else {
                                StripePaymentService.confirmGooglePay { tier, addon ->
                                    onPaymentConfirmed(tier, addon)
                                }
                            }
                        }
                    },
                    enabled = !isProcessing && (selectedMethod == StripePaymentMethodType.GOOGLE_PAY || cardInput.cleanNumber.length >= 15),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StripeBlurple,
                        disabledContainerColor = StripeDarkBlurple.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("stripe_submit_payment_button")
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Authorizing with Stripe...",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (readyState != null) {
                                "Pay €${String.format(Locale.US, "%.2f", readyState.amount)} with Stripe"
                            } else {
                                "Confirm Secure Payment"
                            },
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Stripe Trust & Encrypted Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = StripeSuccessGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Encrypted via Stripe PCI-DSS Level 1 Gateway • 100% Secure",
                        color = SpotOnTextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // OFFICIAL STRIPE RECEIPT DIALOG
    if (showReceiptDialog != null) {
        val receipt = showReceiptDialog!!
        val receiptText = StripePaymentService.generateReceiptText(receipt)

        AlertDialog(
            onDismissRequest = { showReceiptDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = SpotOnGold)
                    Text("Stripe Official Receipt", color = SpotOnTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF070B19),
                        border = BorderStroke(1.dp, SpotOnCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = receiptText,
                            color = SpotOnTextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Stripe Receipt", receiptText)
                        clipboard.setPrimaryClip(clip)
                        showReceiptDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StripeBlurple)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Receipt", fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReceiptDialog = null }) {
                    Text("Close", color = SpotOnTextSecondary)
                }
            },
            containerColor = SpotOnCardBg
        )
    }
}

@Composable
private fun PaymentMethodTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFF1E2648) else SpotOnSurfaceElevated,
        border = BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) StripeBlurple else SpotOnCardBorder
        ),
        modifier = modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) StripeBlurple else SpotOnTextMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                color = if (isSelected) Color.White else SpotOnTextSecondary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun stripeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StripeBlurple,
    unfocusedBorderColor = SpotOnCardBorder,
    focusedLabelColor = StripeBlurple,
    unfocusedLabelColor = SpotOnTextMuted,
    cursorColor = StripeBlurple,
    focusedTextColor = SpotOnTextPrimary,
    unfocusedTextColor = SpotOnTextPrimary,
    focusedContainerColor = Color(0xFF0E172C),
    unfocusedContainerColor = Color(0xFF0E172C)
)
