package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonetizationConfig
import com.example.data.model.UserSubscriptionState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralSheet(
    isVisible: Boolean,
    subscriptionState: UserSubscriptionState,
    onDismiss: () -> Unit,
    onSimulateInvite: (String) -> Unit,
    onRedeemFriendCode: (String) -> Unit
) {
    if (!isVisible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var friendCodeInput by remember { mutableStateOf("") }
    var redeemMessage by remember { mutableStateOf<String?>(null) }
    var isRedeemSuccess by remember { mutableStateOf(false) }
    var copiedToClipboard by remember { mutableStateOf(false) }

    val referralLink = MonetizationConfig.REFERRAL_BASE_URL + subscriptionState.referralCode

    // Static explanatory copy for the redeem flow (toast carries the final status).
    fun submitRedeem(code: String) {
        if (code.isBlank()) {
            redeemMessage = "Please enter a code."
            isRedeemSuccess = false
            return
        }
        redeemMessage = "Applying code…"
        isRedeemSuccess = true
        onRedeemFriendCode(code.trim().uppercase())
    }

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
                                    listOf(SpotOnPrimary, SpotOnSecondary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Referral",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Refer & Earn Premium",
                            color = SpotOnTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Give friends 7 days free, get free Premium yourself!",
                            color = SpotOnTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("referral_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SpotOnTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Milestone Progress Cards
            Text(
                text = "YOUR REWARDS PROGRESS",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Milestone 1: 3 Friends = 1 Month Free
            MilestoneCard(
                title = "1 Month Premium Free",
                description = "Invite 3 friends to start tracking spending habits together.",
                currentCount = subscriptionState.referralCount,
                targetCount = MonetizationConfig.REFERRALS_FOR_1_MONTH_PREMIUM,
                isUnlocked = subscriptionState.referralCount >= MonetizationConfig.REFERRALS_FOR_1_MONTH_PREMIUM,
                badgeColor = SpotOnPrimary,
                testTag = "milestone_1_month"
            )

            // Milestone 2: 10 Friends = Lifetime Free
            MilestoneCard(
                title = "Lifetime Premium Free",
                description = "Invite 10 friends and unlock unlimited lifetime access forever!",
                currentCount = subscriptionState.referralCount,
                targetCount = MonetizationConfig.REFERRALS_FOR_LIFETIME_PREMIUM,
                isUnlocked = subscriptionState.referralCount >= MonetizationConfig.REFERRALS_FOR_LIFETIME_PREMIUM,
                badgeColor = SpotOnGold,
                testTag = "milestone_lifetime"
            )

            // User's Referral Code & Link Box
            Text(
                text = "YOUR UNIQUE INVITE CODE",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = BorderStroke(1.dp, SpotOnPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Code:",
                                color = SpotOnTextMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = subscriptionState.referralCode,
                                color = SpotOnTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Copy Code Button
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("SpotOn Referral Code", subscriptionState.referralCode)
                                    clipboard.setPrimaryClip(clip)
                                    copiedToClipboard = true
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SpotOnSurfaceHighlight)
                                    .testTag("copy_referral_code_button")
                            ) {
                                Icon(
                                    imageVector = if (copiedToClipboard) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = if (copiedToClipboard) SpotOnSuccess else SpotOnTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Share Intent Button
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Track your alcohol & tobacco spending with SpotOn! Use my invite link for 7 days free premium: $referralLink"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share SpotOn Invite"))
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SpotOnPrimary)
                                    .testTag("share_referral_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Direct Link: $referralLink",
                        color = SpotOnSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Quick Simulate Invite (for testing/demoing)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Active Referrals: ${subscriptionState.referralCount}",
                    color = SpotOnTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = {
                        val names = listOf("Alex", "David", "Sarah", "Elena", "Lucas", "Sophie")
                        val randomName = names.random()
                        onSimulateInvite(randomName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotOnSurfaceHighlight),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("simulate_referral_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = SpotOnSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+1 Invite (Simulate)",
                        color = SpotOnSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Enter a friend's code section
            Text(
                text = "HAVE A FRIEND'S CODE?",
                color = SpotOnTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SpotOnSurfaceElevated,
                border = BorderStroke(1.dp, SpotOnCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = friendCodeInput,
                            onValueChange = { friendCodeInput = it },
                            placeholder = { Text("e.g. SPOTON-5482", color = SpotOnTextMuted, fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpotOnPrimary,
                                unfocusedBorderColor = SpotOnCardBorder,
                                focusedTextColor = SpotOnTextPrimary,
                                unfocusedTextColor = SpotOnTextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("friend_code_input")
                        )

                        Button(
                            onClick = {
                                submitRedeem(friendCodeInput)
                                friendCodeInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SpotOnPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(52.dp).testTag("redeem_code_button")
                        ) {
                            Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = redeemMessage != null) {
                        if (redeemMessage != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRedeemSuccess) Icons.Default.CheckCircle else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isRedeemSuccess) SpotOnSuccess else Color.Red,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = redeemMessage!!,
                                    color = if (isRedeemSuccess) SpotOnSuccess else Color.Red,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MilestoneCard(
    title: String,
    description: String,
    currentCount: Int,
    targetCount: Int,
    isUnlocked: Boolean,
    badgeColor: Color,
    testTag: String
) {
    val progress = minOf(1f, currentCount.toFloat() / targetCount.toFloat())

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isUnlocked) Color(0xFF142921) else SpotOnSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (isUnlocked) SpotOnSuccess else SpotOnCardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.CheckCircle else Icons.Default.Star,
                        contentDescription = null,
                        tint = if (isUnlocked) SpotOnSuccess else badgeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        color = SpotOnTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isUnlocked) SpotOnSuccess else badgeColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (isUnlocked) "UNLOCKED ✓" else "$currentCount / $targetCount FRIENDS",
                        color = if (isUnlocked) Color.Black else badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = description,
                color = SpotOnTextMuted,
                fontSize = 11.sp
            )

            // Progress Bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isUnlocked) SpotOnSuccess else badgeColor,
                trackColor = SpotOnCardBorder,
            )
        }
    }
}
