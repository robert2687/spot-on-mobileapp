package com.example.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.model.AddonPack
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserSubscriptionState
import com.example.data.util.StripePaymentService
import com.example.ui.components.SpotOnPaywallContent
import com.example.ui.components.StripePaymentSheet
import com.example.ui.theme.SpotOnCardBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallModal(
    isVisible: Boolean,
    subscriptionState: UserSubscriptionState,
    onDismiss: () -> Unit,
    onSelectTier: (SubscriptionTier) -> Unit,
    onPurchaseAddon: (AddonPack) -> Unit,
    onOpenReferralSheet: () -> Unit
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showStripeSheet by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpotOnCardBg,
        dragHandle = null
    ) {
        SpotOnPaywallContent(
            subscriptionState = subscriptionState,
            onDismiss = onDismiss,
            onOpenStripeCheckout = { tier ->
                StripePaymentService.startTierCheckout(tier)
                showStripeSheet = true
            },
            onOpenAddonStripeCheckout = { addon ->
                StripePaymentService.startAddonCheckout(addon)
                showStripeSheet = true
            },
            onOpenReferralSheet = onOpenReferralSheet
        )
    }

    // Interactive Stripe Payment Sheet
    if (showStripeSheet) {
        StripePaymentSheet(
            isVisible = showStripeSheet,
            onDismiss = { showStripeSheet = false },
            onPaymentConfirmed = { tier, addon ->
                if (tier != null) {
                    onSelectTier(tier)
                }
                if (addon != null) {
                    onPurchaseAddon(addon)
                }
            }
        )
    }
}
