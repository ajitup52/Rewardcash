package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.GridLineColor
import com.example.ui.theme.NavActiveMint
import com.example.ui.theme.NavDarkPill
import com.example.ui.theme.NavInactiveSlate
import com.example.ui.theme.PastelBgBottom
import com.example.ui.theme.PastelBgMid
import com.example.ui.theme.PastelBgTop

enum class RewardBeeTab(val route: String) {
    HOME("home"),
    TASKS("tasks"),
    WALLET("wallet"),
    LEADERBOARD("leaderboard"),
    PROFILE("profile")
}

/**
 * Light pastel purple/pink gradient background with a faint geometric grid pattern.
 */
@Composable
fun PastelGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PastelBgTop, PastelBgMid, PastelBgBottom)
                )
            )
            .drawBehind {
                // Soft pastel radial highlights
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55F9A8D4), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.18f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.18f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x45A5B4FC), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.65f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.88f, size.height * 0.65f)
                )

                // Faint crisp grid overlay
                val step = 34.dp.toPx()
                val stroke = 1.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(
                        color = GridLineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = stroke
                    )
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = GridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = stroke
                    )
                    y += step
                }
            },
        content = content
    )
}

fun Modifier.bounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce_scale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    contentDescription: String,
    size: Dp = 44.dp,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF04141A))
            .border(BorderStroke(borderWidth, borderColor), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_rewardbee_logo),
                error = painterResource(R.drawable.ic_rewardbee_logo),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_rewardbee_logo),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Fixed 5-item RewardBee bottom bar: Home, Tasks, Wallet, Leaderboard (3-step podium), Profile photo.
 */
@Composable
fun RewardBeeBottomBar(
    selectedTab: RewardBeeTab,
    userPhotoUrl: String?,
    onSelectTab: (RewardBeeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xF7FFFFFF),
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, Color(0xFFEBE4FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Home
            NavPillItem(
                selected = selectedTab == RewardBeeTab.HOME,
                label = stringResource(R.string.nav_home),
                tag = "nav_tab_home",
                onClick = { onSelectTab(RewardBeeTab.HOME) }
            ) { tint ->
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = stringResource(R.string.nav_home),
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // 2. Tasks
            NavPillItem(
                selected = selectedTab == RewardBeeTab.TASKS,
                label = stringResource(R.string.nav_tasks),
                tag = "nav_tab_tasks",
                onClick = { onSelectTab(RewardBeeTab.TASKS) }
            ) { tint ->
                Icon(
                    imageVector = if (selectedTab == RewardBeeTab.TASKS) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = stringResource(R.string.nav_tasks),
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // 3. Wallet
            NavPillItem(
                selected = selectedTab == RewardBeeTab.WALLET,
                label = stringResource(R.string.nav_wallet),
                tag = "nav_tab_wallet",
                onClick = { onSelectTab(RewardBeeTab.WALLET) }
            ) { tint ->
                Icon(
                    imageVector = if (selectedTab == RewardBeeTab.WALLET) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                    contentDescription = stringResource(R.string.nav_wallet),
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // 4. Leaderboard (3-step winners' podium icon)
            val lbSelected = selectedTab == RewardBeeTab.LEADERBOARD
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(if (lbSelected) NavDarkPill else Color(0xFFEFF1F8))
                    .bounceClick { onSelectTab(RewardBeeTab.LEADERBOARD) }
                    .testTag("nav_tab_leaderboard")
                    .padding(horizontal = if (lbSelected) 14.dp else 11.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PodiumStageIcon(
                        tint = if (lbSelected) NavActiveMint else NavDarkPill,
                        modifier = Modifier.size(20.dp)
                    )
                    AnimatedVisibility(visible = lbSelected) {
                        Row {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Ranks",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 5. Profile (user's round profile photo far right)
            val profileSelected = selectedTab == RewardBeeTab.PROFILE
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .bounceClick { onSelectTab(RewardBeeTab.PROFILE) }
                    .testTag("nav_tab_profile"),
                contentAlignment = Alignment.Center
            ) {
                UserAvatar(
                    photoUrl = userPhotoUrl,
                    contentDescription = stringResource(R.string.nav_profile),
                    size = if (profileSelected) 42.dp else 38.dp,
                    borderColor = if (profileSelected) NavActiveMint else NavDarkPill,
                    borderWidth = if (profileSelected) 2.5.dp else 1.5.dp
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) NavDarkPill else Color.Transparent,
        label = "nav_pill_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) NavActiveMint else NavInactiveSlate,
        label = "nav_pill_icon"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .bounceClick(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = if (selected) 15.dp else 11.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon(iconColor)
            AnimatedVisibility(visible = selected) {
                Row {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Adaptive NavigationRail for tablet / foldable wide screens.
 */
@Composable
fun RewardBeeNavigationRail(
    selectedTab: RewardBeeTab,
    userPhotoUrl: String?,
    onSelectTab: (RewardBeeTab) -> Unit
) {
    NavigationRail(
        containerColor = Color(0xF5FFFFFF),
        header = {
            Spacer(Modifier.height(12.dp))
            UserAvatar(
                photoUrl = userPhotoUrl,
                contentDescription = stringResource(R.string.nav_profile),
                size = 44.dp,
                borderColor = BrandPrimary,
                modifier = Modifier
                    .clickable { onSelectTab(RewardBeeTab.PROFILE) }
                    .testTag("rail_profile_avatar")
            )
            Spacer(Modifier.height(12.dp))
        }
    ) {
        NavigationRailItem(
            selected = selectedTab == RewardBeeTab.HOME,
            onClick = { onSelectTab(RewardBeeTab.HOME) },
            icon = { Icon(Icons.Rounded.Home, contentDescription = stringResource(R.string.nav_home)) },
            label = { Text(stringResource(R.string.nav_home)) },
            modifier = Modifier.testTag("nav_tab_home")
        )
        NavigationRailItem(
            selected = selectedTab == RewardBeeTab.TASKS,
            onClick = { onSelectTab(RewardBeeTab.TASKS) },
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = stringResource(R.string.nav_tasks)) },
            label = { Text(stringResource(R.string.nav_tasks)) },
            modifier = Modifier.testTag("nav_tab_tasks")
        )
        NavigationRailItem(
            selected = selectedTab == RewardBeeTab.WALLET,
            onClick = { onSelectTab(RewardBeeTab.WALLET) },
            icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = stringResource(R.string.nav_wallet)) },
            label = { Text(stringResource(R.string.nav_wallet)) },
            modifier = Modifier.testTag("nav_tab_wallet")
        )
        NavigationRailItem(
            selected = selectedTab == RewardBeeTab.LEADERBOARD,
            onClick = { onSelectTab(RewardBeeTab.LEADERBOARD) },
            icon = {
                PodiumStageIcon(
                    tint = if (selectedTab == RewardBeeTab.LEADERBOARD) BrandPrimary else NavInactiveSlate,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(stringResource(R.string.nav_leaderboard)) },
            modifier = Modifier.testTag("nav_tab_leaderboard")
        )
        NavigationRailItem(
            selected = selectedTab == RewardBeeTab.PROFILE,
            onClick = { onSelectTab(RewardBeeTab.PROFILE) },
            icon = {
                UserAvatar(
                    photoUrl = userPhotoUrl,
                    contentDescription = stringResource(R.string.nav_profile),
                    size = 26.dp,
                    borderColor = if (selectedTab == RewardBeeTab.PROFILE) BrandPrimary else NavInactiveSlate,
                    borderWidth = 1.5.dp
                )
            },
            label = { Text(stringResource(R.string.nav_profile)) },
            modifier = Modifier.testTag("nav_tab_profile")
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = BrandPrimary): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun openExternalUrl(context: Context, url: String) {
    val safeUrl = url.trim()
    if (!safeUrl.startsWith("https://") && !safeUrl.startsWith("http://")) {
        Toast.makeText(context, "Invalid link configured", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No browser found to open link", Toast.LENGTH_SHORT).show()
    }
}

fun shareReferralCode(context: Context, referralCode: String, bonusPoints: Int) {
    val shareText = "Join me on RewardBee and earn coins every minute! Use my referral code $referralCode to claim $bonusPoints bonus coins."
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Join RewardBee!")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    try {
        context.startActivity(Intent.createChooser(sendIntent, "Invite friends via"))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open share menu", Toast.LENGTH_SHORT).show()
    }
}
