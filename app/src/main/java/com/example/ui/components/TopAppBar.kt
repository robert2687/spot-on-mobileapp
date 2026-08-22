package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserSubscriptionState
import com.example.ui.theme.SpotOnAlcohol
import com.example.ui.theme.SpotOnBusinessBadge
import com.example.ui.theme.SpotOnCardBg
import com.example.ui.theme.SpotOnCardBorder
import com.example.ui.theme.SpotOnDarkBg
import com.example.ui.theme.SpotOnGold
import com.example.ui.theme.SpotOnPrimary
import com.example.ui.theme.SpotOnPrimaryDark
import com.example.ui.theme.SpotOnProBadge
import com.example.ui.theme.SpotOnSecondary
import com.example.ui.theme.SpotOnSuccess
import com.example.ui.theme.SpotOnSurfaceElevated
import com.example.ui.theme.SpotOnTextMuted
import com.example.ui.theme.SpotOnTextPrimary
import com.example.ui.theme.SpotOnTextSecondary
import com.example.ui.theme.SpotOnTobacco
import com.example.ui.util.SpotOnStrings
import com.example.ui.viewmodel.NavigationTab
import com.example.ui.viewmodel.ToastMessage

@Composable
fun SpotOnTopBar(
    privacyMode: String,
    language: String,
    subscriptionState: UserSubscriptionState,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenReferral: () -> Unit,
    onOpenBusiness: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App brand with icon & tier badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("app_brand_header")
        ) {
            // Stylized 'S' logo container
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(SpotOnPrimary, SpotOnPrimaryDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "S",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }

            Text(
                text = "SpotOn",
                color = SpotOnTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            // Tier Badge
            when (subscriptionState.tier) {
                SubscriptionTier.BUSINESS -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF064E3B),
                        border = BorderStroke(1.dp, SpotOnBusinessBadge),
                        modifier = Modifier
                            .clickable { onOpenBusiness() }
                            .testTag("business_badge_header")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = SpotOnBusinessBadge, modifier = Modifier.size(12.dp))
                            Text(text = "BIZ", color = SpotOnBusinessBadge, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                SubscriptionTier.PREMIUM_MONTHLY, SubscriptionTier.PREMIUM_YEARLY, SubscriptionTier.PREMIUM_LIFETIME -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF2E200F),
                        border = BorderStroke(1.dp, SpotOnGold),
                        modifier = Modifier
                            .clickable { onOpenPaywall() }
                            .testTag("pro_badge_header")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(12.dp))
                            Text(
                                text = if (subscriptionState.tier == SubscriptionTier.PREMIUM_LIFETIME) "LIFETIME" else "PRO",
                                color = SpotOnGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                SubscriptionTier.FREE -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SpotOnSurfaceElevated,
                        border = BorderStroke(1.dp, SpotOnGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clickable { onOpenPaywall() }
                            .testTag("upgrade_badge_header")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SpotOnGold, modifier = Modifier.size(11.dp))
                            Text(text = "UPGRADE", color = SpotOnGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Action buttons: Referral / Gift, Theme toggle, Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Referral Gift Button
            IconButton(
                onClick = onOpenReferral,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SpotOnSurfaceElevated)
                    .testTag("referral_icon_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = "Refer & Earn",
                    tint = SpotOnSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Theme toggle button
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Theme",
                    tint = SpotOnTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Settings button
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = SpotOnTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SpotOnBottomNav(
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    onAddClick: () -> Unit,
    language: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SpotOnCardBg,
        border = BorderStroke(1.dp, SpotOnCardBorder),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            BottomNavItem(
                icon = Icons.Default.Home,
                label = SpotOnStrings.get("home", language),
                isSelected = currentTab == NavigationTab.HOME,
                onClick = { onTabSelected(NavigationTab.HOME) },
                testTag = "nav_home"
            )

            // Timeline Tab
            BottomNavItem(
                icon = Icons.Default.Timeline,
                label = SpotOnStrings.get("timeline", language),
                isSelected = currentTab == NavigationTab.TIMELINE,
                onClick = { onTabSelected(NavigationTab.TIMELINE) },
                testTag = "nav_timeline"
            )

            // Floating + Add Button in Center
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))
                        )
                    )
                    .border(2.dp, Color(0xFF60A5FA), CircleShape)
                    .clickable { onAddClick() }
                    .testTag("nav_add_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Purchase",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Insights Tab
            BottomNavItem(
                icon = Icons.Default.ShowChart,
                label = SpotOnStrings.get("insights", language),
                isSelected = currentTab == NavigationTab.INSIGHTS,
                onClick = { onTabSelected(NavigationTab.INSIGHTS) },
                testTag = "nav_insights"
            )

            // Export Tab
            BottomNavItem(
                icon = Icons.Default.FileDownload,
                label = SpotOnStrings.get("export", language),
                isSelected = currentTab == NavigationTab.EXPORT,
                onClick = { onTabSelected(NavigationTab.EXPORT) },
                testTag = "nav_export"
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) SpotOnPrimary else SpotOnTextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) SpotOnPrimary else SpotOnTextMuted,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ToastUndoBanner(
    toast: ToastMessage?,
    onUndoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (toast != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = BorderStroke(1.dp, SpotOnCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toast.text,
                        color = SpotOnTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    if (toast.showUndo) {
                        Button(
                            onClick = onUndoClick,
                            colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("undo_button")
                        ) {
                            Text(
                                text = toast.actionText ?: "Undo",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
