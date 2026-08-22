package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddonPack
import com.example.data.model.MonetizationConfig
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserSubscriptionState
import com.example.data.util.StripePaymentService
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnBusinessBadge
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnGold
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnPrimaryDark
import com.example.ui.theme.SpotOnProBadge
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnSurfaceHighlight
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import java.util.Locale

/**
 * Reusable SpotOn Paywall Component.
 * Can be used inside ModalBottomSheet, full screen views, or embedded cards.
 */
@Composable
fun SpotOnPaywallContent(
    subscriptionState: UserSubscriptionState,
    onDismiss: (() -> Unit)? = null,
    onOpenStripeCheckout: (SubscriptionTier) -> Unit,
    onOpenAddonStripeCheckout: (AddonPack) -> Unit,
    onOpenReferralSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeBenefitTab by remember { mutableIntStateOf(0) } // 0 = Pro Benefits, 1 = Business Benefits, 2 = Matrix
    var showAddons by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(SpotOnGold, SpotOnPrimary, StripeBlurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = "Upgrade",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SpotOn Premium & Business",
                            color = SpotOnTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Unlock AI Intelligence, Heatmaps & Commercial Audits",
                        color = SpotOnTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("paywall_close_icon")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // ACTIVE PLAN STATUS PILL IF ALREADY SUBSCRIBED
        if (subscriptionState.isPremium) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (subscriptionState.isBusiness) SpotOnBusinessBadge.copy(alpha = 0.2f) else SpotOnProBadge.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, if (subscriptionState.isBusiness) SpotOnBusinessBadge else SpotOnGold),
                modifier = Modifier.fillMaxWidth().testTag("active_plan_pill")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = "Current Plan: ${subscriptionState.tier.displayName}",
                                color = SpotOnTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (subscriptionState.tier.isLifetime) "Lifetime Access • No Renewal Required" else "Active Subscription",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        text = "ACTIVE",
                        color = SpotOnSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // SEPARATE CALLS-TO-ACTION (MONTHLY VS LIFETIME VS BUSINESS)
        Text(
            text = "SELECT MEMBERSHIP TIER",
            color = SpotOnTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        // 1. DEDICATED LIFETIME PURCHASE CTA CARD (Highlighted for high conversion)
        PaywallActionCard(
            badge = "BEST LONG-TERM VALUE • PAY ONCE",
            badgeColor = SpotOnGold,
            title = "Lifetime VIP Pass",
            subtitle = "One-time payment • Keep forever • Never billed again",
            price = "€${MonetizationConfig.PRICE_LIFETIME}",
            pricePeriod = "one-time",
            icon = Icons.Default.Star,
            ctaText = "Get Lifetime Access (€${MonetizationConfig.PRICE_LIFETIME})",
            ctaButtonColor = SpotOnGold,
            isHighlighted = true,
            onAction = { onOpenStripeCheckout(SubscriptionTier.PREMIUM_LIFETIME) },
            testTag = "cta_lifetime_purchase"
        )

        // 2. DEDICATED MONTHLY SUBSCRIPTION CTA CARD
        PaywallActionCard(
            badge = "FLEXIBLE MONTHLY",
            badgeColor = SpotOnPrimary,
            title = "Monthly Premium Subscription",
            subtitle = "Cancel anytime • Full Pro AI & Heatmaps • 7-day refund guarantee",
            price = "€${MonetizationConfig.PRICE_PREMIUM_MONTHLY}",
            pricePeriod = "per month",
            icon = Icons.Default.AutoAwesome,
            ctaText = "Start Monthly Subscription (€${MonetizationConfig.PRICE_PREMIUM_MONTHLY}/mo)",
            ctaButtonColor = SpotOnPrimary,
            isHighlighted = false,
            onAction = { onOpenStripeCheckout(SubscriptionTier.PREMIUM_MONTHLY) },
            testTag = "cta_monthly_subscription"
        )

        // 3. DEDICATED ANNUAL SUBSCRIPTION CTA CARD (Save 37%)
        PaywallActionCard(
            badge = "SAVE 37% • MOST POPULAR",
            badgeColor = SpotOnSecondary,
            title = "Annual Premium Pass",
            subtitle = "Billed annually • Equivalent to €1.25/month",
            price = "€${MonetizationConfig.PRICE_PREMIUM_YEARLY}",
            pricePeriod = "per year",
            icon = Icons.Default.Savings,
            ctaText = "Unlock Annual Pass (€${MonetizationConfig.PRICE_PREMIUM_YEARLY}/yr)",
            ctaButtonColor = SpotOnSecondary,
            isHighlighted = false,
            onAction = { onOpenStripeCheckout(SubscriptionTier.PREMIUM_YEARLY) },
            testTag = "cta_yearly_subscription"
        )

        // 4. DEDICATED BUSINESS PRO CTA CARD (For Venues, Shops & Bars)
        PaywallActionCard(
            badge = "FOR BARS, SHOPS & HOSPITALITY",
            badgeColor = SpotOnBusinessBadge,
            title = "Business Pro Commercial License",
            subtitle = "Multi-user staff PINs, shift logs & commercial tax audit reports",
            price = "€${MonetizationConfig.PRICE_BUSINESS_MONTHLY}",
            pricePeriod = "per month",
            icon = Icons.Default.Storefront,
            ctaText = "Activate Business License (€${MonetizationConfig.PRICE_BUSINESS_MONTHLY}/mo)",
            ctaButtonColor = SpotOnBusinessBadge,
            isHighlighted = false,
            onAction = { onOpenStripeCheckout(SubscriptionTier.BUSINESS) },
            testTag = "cta_business_subscription"
        )

        // BENEFIT HIGHLIGHT SECTION WITH TABS
        Text(
            text = "EXPLORE WHAT'S INCLUDED",
            color = SpotOnTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        // Benefit Tabs: [ Pro Benefits | Business Suite | Full Matrix ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BenefitTabButton(
                title = "Pro Benefits",
                icon = Icons.Default.AutoAwesome,
                isSelected = activeBenefitTab == 0,
                onClick = { activeBenefitTab = 0 },
                modifier = Modifier.weight(1f),
                testTag = "tab_pro_benefits"
            )

            BenefitTabButton(
                title = "Business Suite",
                icon = Icons.Default.Storefront,
                isSelected = activeBenefitTab == 1,
                onClick = { activeBenefitTab = 1 },
                modifier = Modifier.weight(1f),
                testTag = "tab_business_benefits"
            )

            BenefitTabButton(
                title = "Comparison",
                icon = Icons.Default.Timeline,
                isSelected = activeBenefitTab == 2,
                onClick = { activeBenefitTab = 2 },
                modifier = Modifier.weight(1f),
                testTag = "tab_comparison_matrix"
            )
        }

        // BENEFIT TAB CONTENT
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SpotOnSurfaceElevated,
            border = BorderStroke(1.dp, SpotOnCardBorder),
            modifier = Modifier.fillMaxWidth().animateContentSize()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeBenefitTab) {
                    0 -> {
                        // PRO BENEFITS HIGHLIGHTS
                        Text(
                            text = "PREMIUM INDIVIDUAL BENEFITS",
                            color = SpotOnGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.AutoAwesome,
                            iconTint = SpotOnGold,
                            title = "AI Spending Forecaster & Wealth Engine",
                            description = "Projects 10-year compounding investment growth if monthly savings are invested at 7% return, plus liver recovery and calorie burn forecasts."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Timeline,
                            iconTint = SpotOnSecondary,
                            title = "30-Day Heatmaps & Peak Trigger Hours",
                            description = "Identifies exact times (evening vs late night) and venues (bars vs shops) where spending spikes occur."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.PictureAsPdf,
                            iconTint = SpotOnAlcohol,
                            title = "Instant PDF Official Statements",
                            description = "Export printable monthly PDF financial statements instantly with zero interstitial ad timers."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Palette,
                            iconTint = SpotOnPrimary,
                            title = "Custom Dark Pro Themes",
                            description = "Unlock Cyber Neon, Luxe Gold Royal, and Midnight OLED themes for tailored nighttime aesthetics."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Savings,
                            iconTint = SpotOnSuccess,
                            title = "Extended Budget Goals & Alert Caps",
                            description = "Set up to 10 distinct custom spending goals with automated threshold warnings."
                        )
                    }

                    1 -> {
                        // BUSINESS BENEFITS HIGHLIGHTS
                        Text(
                            text = "COMMERCIAL BUSINESS & VENUE BENEFITS",
                            color = SpotOnBusinessBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Storefront,
                            iconTint = SpotOnBusinessBadge,
                            title = "Multi-User Staff Profiles & Shift PINs",
                            description = "Assign logs to bartenders, shift managers, or cashiers with staff attribution and audit history."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.ReceiptLong,
                            iconTint = SpotOnGold,
                            title = "Commercial Tax & VAT Audit Report",
                            description = "One-click export of formal business expense logs formatted specifically for accountants and tax filing."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Shield,
                            iconTint = SpotOnSuccess,
                            title = "Venue Batch & Register Tagging",
                            description = "Categorize purchasing runs by station, register, supplier, or venue location."
                        )

                        BenefitFeatureItem(
                            icon = Icons.Default.Savings,
                            iconTint = SpotOnSecondary,
                            title = "Up to 25 Commercial Goals & Caps",
                            description = "High-capacity tracking for enterprise inventory and weekly restocking budgets."
                        )
                    }

                    2 -> {
                        // COMPARISON MATRIX
                        Text(
                            text = "SIDE-BY-SIDE PLAN COMPARISON",
                            color = SpotOnTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )

                        ComparisonMatrixRow("Log Alcohol & Tobacco", free = "Unlimited", pro = "Unlimited", biz = "Unlimited")
                        ComparisonMatrixRow("Offline Local Storage", free = "Yes", pro = "Yes", biz = "Yes")
                        ComparisonMatrixRow("CSV Data Export", free = "Yes", pro = "Yes", biz = "Yes")
                        ComparisonMatrixRow("PDF Report Export", free = "Ad Timer", pro = "Instant", biz = "Instant + Tax VAT")
                        ComparisonMatrixRow("Spending Goals Cap", free = "3 Goals", pro = "10 Goals", biz = "25 Goals")
                        ComparisonMatrixRow("AI Spending Insights", free = "No", pro = "Full Access", biz = "Full Access")
                        ComparisonMatrixRow("Habit Heatmaps", free = "No", pro = "Full Access", biz = "Full Access")
                        ComparisonMatrixRow("Pro UI Themes", free = "No", pro = "All Themes", biz = "All Themes")
                        ComparisonMatrixRow("Multi-Staff Profiles", free = "No", pro = "No", biz = "Included")
                        ComparisonMatrixRow("Business Audit Reports", free = "No", pro = "No", biz = "Included")
                    }
                }
            }
        }

        // STRIPE SECURE PAYMENT BADGE STRIP
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0C1427),
            border = BorderStroke(1.dp, StripeBlurple.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = StripeBlurple) {
                        Text(
                            text = "STRIPE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Processed via Stripe PCI-DSS Gateway",
                        color = SpotOnTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF68D391), modifier = Modifier.size(13.dp))
                    Text(text = "256-Bit SSL", color = Color(0xFF68D391), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // REFERRAL ALTERNATIVE BANNER ("Get Free by Inviting Friends")
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF16253D),
            border = BorderStroke(1.dp, SpotOnSecondary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenReferralSheet() }
                .testTag("paywall_referral_promo")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SpotOnSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Prefer not to pay? Unlock Pro for Free!",
                        color = SpotOnTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Invite 3 friends for 1 Month Pro Free, or 10 friends for Lifetime Free.",
                        color = SpotOnTextSecondary,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = "Invite →",
                    color = SpotOnSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ONE-TIME ADDON PACKS EXPANDABLE SECTION
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SpotOnSurfaceElevated,
            border = BorderStroke(1.dp, SpotOnCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Individual Add-on Packs",
                            color = SpotOnTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "One-time purchases without subscription",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    TextButton(onClick = { showAddons = !showAddons }) {
                        Text(
                            text = if (showAddons) "Hide" else "View Packs",
                            color = SpotOnPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                AnimatedVisibility(visible = showAddons) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AddonPack.values().forEach { addon ->
                            val isPurchased = subscriptionState.hasAddon(addon)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isPurchased) Color(0xFF142921) else SpotOnSurfaceHighlight,
                                border = BorderStroke(1.dp, if (isPurchased) SpotOnSuccess else SpotOnCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = addon.title, color = SpotOnTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(text = addon.description, color = SpotOnTextMuted, fontSize = 10.sp)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (isPurchased) {
                                        Icon(Icons.Default.Check, contentDescription = "Active", tint = SpotOnSuccess)
                                    } else {
                                        Button(
                                            onClick = { onOpenAddonStripeCheckout(addon) },
                                            colors = ButtonDefaults.buttonColors(containerColor = StripeBlurple),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("buy_addon_stripe_${addon.id}")
                                        ) {
                                            Text("€${addon.price}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * Reusable Paywall Modal BottomSheet Component.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotOnPaywallModal(
    isVisible: Boolean,
    subscriptionState: UserSubscriptionState,
    onDismiss: () -> Unit,
    onOpenStripeCheckout: (SubscriptionTier) -> Unit,
    onOpenAddonStripeCheckout: (AddonPack) -> Unit,
    onOpenReferralSheet: () -> Unit
) {
    if (!isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpotOnCardBg,
        dragHandle = null
    ) {
        SpotOnPaywallContent(
            subscriptionState = subscriptionState,
            onDismiss = onDismiss,
            onOpenStripeCheckout = onOpenStripeCheckout,
            onOpenAddonStripeCheckout = onOpenAddonStripeCheckout,
            onOpenReferralSheet = onOpenReferralSheet
        )
    }
}

@Composable
private fun PaywallActionCard(
    badge: String,
    badgeColor: Color,
    title: String,
    subtitle: String,
    price: String,
    pricePeriod: String,
    icon: ImageVector,
    ctaText: String,
    ctaButtonColor: Color,
    isHighlighted: Boolean,
    onAction: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlighted) Color(0xFF1E283F) else SpotOnSurfaceElevated,
        border = BorderStroke(
            if (isHighlighted) 2.dp else 1.dp,
            if (isHighlighted) badgeColor else SpotOnCardBorder
        ),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Badge Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = badge,
                        color = Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = price,
                        color = if (isHighlighted) badgeColor else SpotOnTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = pricePeriod,
                        color = SpotOnTextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            // Title and Subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                Column {
                    Text(text = title, color = SpotOnTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = SpotOnTextSecondary, fontSize = 11.sp)
                }
            }

            // Direct Call to Action Button (Calls Stripe Checkout)
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = ctaButtonColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ctaText,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BenefitTabButton(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) SpotOnPrimary else SpotOnSurfaceElevated,
        border = BorderStroke(1.dp, if (isSelected) SpotOnPrimary else SpotOnCardBorder),
        modifier = modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else SpotOnTextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                color = if (isSelected) Color.White else SpotOnTextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun BenefitFeatureItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = iconTint.copy(alpha = 0.15f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = SpotOnTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(text = description, color = SpotOnTextMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun ComparisonMatrixRow(
    feature: String,
    free: String,
    pro: String,
    biz: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = feature, color = SpotOnTextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1.3f))
        Text(text = free, color = SpotOnTextMuted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.7f))
        Text(text = pro, color = SpotOnGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
        Text(text = biz, color = SpotOnBusinessBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1.1f))
    }
}
