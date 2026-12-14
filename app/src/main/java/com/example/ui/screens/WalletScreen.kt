package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RedeemOptionConfig
import com.example.data.RedeemRequest
import com.example.data.RewardsConfig
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.RewardGreenBannerEnd
import com.example.ui.theme.RewardGreenBannerStart
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledText
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletScreen(
    profile: UserProfile?,
    config: RewardsConfig,
    transactionsState: UiState<List<WalletTransaction>>,
    redeemRequestsState: UiState<List<RedeemRequest>>,
    busyItemId: String?,
    onSubmitRedeem: (RedeemOptionConfig, String, () -> Unit) -> Unit
) {
    val points = profile?.points ?: 0L
    val totalEarned = profile?.totalEarned ?: 0L
    val defaultDelivery = profile?.email.orEmpty()

    var selectedRedeemOption by remember { mutableStateOf<RedeemOptionConfig?>(null) }
    var deliveryInput by remember { mutableStateOf("") }
    var deliveryError by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "wallet_header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = stringResource(R.string.wallet_screen_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkDark,
                        fontSize = 29.sp
                    )

                    // Live Balance Hero Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(RewardGreenBannerStart, RewardGreenBannerEnd, Color(0xFF0E7A26))
                                )
                            )
                            .padding(22.dp)
                            .testTag("wallet_balance_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AVAILABLE BALANCE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xDDFFFFFF),
                                    letterSpacing = 1.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x33FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = points.toString(),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Coins",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xE6FFFFFF),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }

                            Surface(
                                color = Color(0x2B000000),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Lifetime Earned",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xDDFFFFFF)
                                    )
                                    Text(
                                        text = "$totalEarned Coins",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldBadgeBg
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.wallet_redeem_options),
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDark,
                        fontSize = 23.sp
                    )
                }
            }

            // Redeem Options List
            items(config.redeemOptions, key = { it.id }) { option ->
                val canAfford = points >= option.pointsCost.toLong()
                RedeemOptionCard(
                    option = option,
                    canAfford = canAfford,
                    isBusy = busyItemId == option.id,
                    onRequestClick = {
                        deliveryInput = defaultDelivery
                        deliveryError = null
                        selectedRedeemOption = option
                    }
                )
            }

            // Redeem Requests Section
            item(key = "redeem_requests_header") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.wallet_redeem_requests),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDark,
                    fontSize = 23.sp
                )
            }

            when (redeemRequestsState) {
                UiState.Loading -> {
                    item(key = "redeem_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "redeem_error") {
                        Text(
                            text = redeemRequestsState.message,
                            color = StatusCancelledText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                is UiState.Success -> {
                    val requests = redeemRequestsState.data
                    if (requests.isEmpty()) {
                        item(key = "redeem_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xEBFFFFFF),
                                border = BorderStroke(1.dp, Color(0xFFEBE4FF))
                            ) {
                                Text(
                                    text = "No redeem requests submitted yet. Earn coins and redeem your first gift card above!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(requests, key = { it.id }) { request ->
                            RedeemRequestRow(request = request, dateFormatter = dateFormatter)
                        }
                    }
                }
            }

            // Transaction History Section
            item(key = "tx_history_header") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.wallet_history),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDark,
                    fontSize = 23.sp
                )
            }

            when (transactionsState) {
                UiState.Loading -> {
                    item(key = "tx_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "tx_error") {
                        Text(
                            text = transactionsState.message,
                            color = StatusCancelledText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                is UiState.Success -> {
                    val txs = transactionsState.data
                    if (txs.isEmpty()) {
                        item(key = "tx_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xEBFFFFFF),
                                border = BorderStroke(1.dp, Color(0xFFEBE4FF))
                            ) {
                                Text(
                                    text = stringResource(R.string.wallet_empty_history),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(txs, key = { it.id }) { tx ->
                            TransactionRow(tx = tx, dateFormatter = dateFormatter)
                        }
                    }
                }
            }
        }
    }

    // Redeem Request Confirmation Dialog
    selectedRedeemOption?.let { option ->
        AlertDialog(
            onDismissRequest = { selectedRedeemOption = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Redeem ${option.valueLabel}",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${option.title} costs ${option.pointsCost} Coins. Enter your email or UPI ID for delivery:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                    OutlinedTextField(
                        value = deliveryInput,
                        onValueChange = {
                            deliveryInput = it
                            deliveryError = null
                        },
                        label = { Text("Email or UPI ID") },
                        singleLine = true,
                        isError = deliveryError != null,
                        supportingText = deliveryError?.let { msg -> { Text(msg) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_delivery_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = deliveryInput.trim()
                        if (trimmed.length < 3 || trimmed.length > 120) {
                            deliveryError = "Enter 3–120 characters (email or UPI ID)"
                            return@Button
                        }
                        onSubmitRedeem(option, trimmed) {
                            selectedRedeemOption = null
                        }
                    },
                    enabled = busyItemId == null,
                    colors = ButtonDefaults.buttonColors(containerColor = RewardGreenBannerEnd),
                    modifier = Modifier.testTag("redeem_confirm_button")
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRedeemOption = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RedeemOptionCard(
    option: RedeemOptionConfig,
    canAfford: Boolean,
    isBusy: Boolean,
    onRequestClick: () -> Unit
) {
    val (icon: ImageVector, tint: Color, bg: Color) = when (option.brandKey) {
        "google_play" -> Triple(Icons.Rounded.CardGiftcard, Color(0xFF0F9D58), Color(0xFFDCFCE7))
        "amazon" -> Triple(Icons.Rounded.ShoppingBag, Color(0xFFD97706), Color(0xFFFEF3C7))
        "upi" -> Triple(Icons.Rounded.CurrencyRupee, Color(0xFF4F46E5), Color(0xFFE8E6FF))
        "gaming" -> Triple(Icons.Rounded.Games, Color(0xFFDB2777), Color(0xFFFCE7F3))
        else -> Triple(Icons.Rounded.Redeem, BrandPrimary, Color(0xFFE8E6FF))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("redeem_option_${option.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFAFFFFFF),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFEBE4FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = option.valueLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (option.badge.isNotBlank()) {
                        Surface(color = GoldBadgeBg, shape = RoundedCornerShape(50)) {
                            Text(
                                text = option.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                Text(
                    text = "${option.pointsCost} Coins",
                    style = MaterialTheme.typography.labelMedium,
                    color = RewardGreenBannerEnd,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onRequestClick,
                enabled = canAfford && !isBusy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RewardGreenBannerEnd,
                    disabledContainerColor = Color(0xFFE5E7EB),
                    disabledContentColor = Color(0xFF6B7280)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("redeem_btn_${option.id}")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text(
                        text = stringResource(R.string.wallet_redeem_action),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RedeemRequestRow(
    request: RedeemRequest,
    dateFormatter: SimpleDateFormat
) {
    val (statusBg, statusText) = when (request.status) {
        "completed" -> StatusCompletedBg to StatusCompletedText
        "cancelled" -> StatusCancelledBg to StatusCancelledText
        else -> StatusPendingBg to StatusPendingText
    }
    val dateLabel = dateFormatter.format((request.createdAt ?: Timestamp.now()).toDate())

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFAFFFFFF),
        border = BorderStroke(1.dp, Color(0xFFEBE4FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${request.rewardTitle} (${request.rewardValue})",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark
                )
                Text(
                    text = "${request.deliveryInfo} • $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Surface(color = statusBg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = request.status.replaceFirstChar { it.uppercase() },
                        color = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "-${request.pointsCost} Coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun TransactionRow(
    tx: WalletTransaction,
    dateFormatter: SimpleDateFormat
) {
    val isRedeem = tx.type == "redeem"
    val dateLabel = dateFormatter.format((tx.createdAt ?: Timestamp.now()).toDate())

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFAFFFFFF),
        border = BorderStroke(1.dp, Color(0xFFEBE4FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isRedeem) StatusCancelledBg else StatusCompletedBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRedeem) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = if (isRedeem) StatusCancelledText else StatusCompletedText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Text(
                text = if (isRedeem) "-${tx.points}" else "+${tx.points}",
                style = MaterialTheme.typography.titleMedium,
                color = if (isRedeem) StatusCancelledText else StatusCompletedText,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
