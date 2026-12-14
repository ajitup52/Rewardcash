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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OfferConfig
import com.example.data.RewardsConfig
import com.example.data.SocialLinkConfig
import com.example.data.TaskConfig
import com.example.data.UserProfile
import com.example.ui.components.GoldCoinsBannerArt
import com.example.ui.components.RocketInviteArt
import com.example.ui.components.SocialChallengesArt
import com.example.ui.components.UserAvatar
import com.example.ui.components.bounceClick
import com.example.ui.components.openExternalUrl
import com.example.ui.components.parseHexColor
import com.example.ui.components.shareReferralCode
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.FollowPurpleEnd
import com.example.ui.theme.FollowPurpleStart
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InviteCoralEnd
import com.example.ui.theme.InviteCoralStart
import com.example.ui.theme.InvitePillCream
import com.example.ui.theme.MegaOfferEnd
import com.example.ui.theme.MegaOfferStart
import com.example.ui.theme.RewardGreenBannerEnd
import com.example.ui.theme.RewardGreenBannerStart
import com.example.ui.theme.RewardGreenPrimary
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.SuperOfferEnd
import com.example.ui.theme.SuperOfferStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackPhotoUrl: String?,
    config: RewardsConfig,
    busyItemId: String?,
    onOpenWallet: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenProfile: () -> Unit,
    onClaimOffer: (OfferConfig) -> Unit,
    onClaimTask: (TaskConfig) -> Unit
) {
    val context = LocalContext.current
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: fallbackName
    val photoUrl = profile?.photoUrl ?: fallbackPhotoUrl
    val points = profile?.points ?: 0L
    val completedIds = remember(profile?.completedTaskIds) {
        profile?.completedTaskIds?.toSet().orEmpty()
    }
    val referralCode = profile?.referralCode?.takeIf { it.isNotBlank() } ?: "RB-BEE2026"

    var activeOfferSheet by remember { mutableStateOf<OfferConfig?>(null) }
    var activeTaskSheet by remember { mutableStateOf<TaskConfig?>(null) }
    var showSocialSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HEADER: Round profile photo + username on the left
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .bounceClick { onOpenProfile() }
                        .padding(vertical = 4.dp)
                        .testTag("home_header_profile"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        photoUrl = photoUrl,
                        contentDescription = displayName,
                        size = 48.dp,
                        borderColor = Color.White,
                        borderWidth = 2.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = displayName,
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = InkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "RewardBee Member",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }

            // 2. GREEN BANNER: "Get More Reward in every minutes" with gold coins graphic
            item(key = "green_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(RewardGreenBannerStart, RewardGreenBannerEnd)
                            )
                        )
                        .bounceClick { onOpenTasks() }
                        .testTag("home_green_banner")
                ) {
                    GoldCoinsBannerArt(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(196.dp)
                            .height(142.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 20.dp, end = 140.dp, top = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "RewardBee",
                                color = RewardGreenBannerEnd,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.banner_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontSize = 23.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.banner_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xE6FFFFFF),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 3. AVAILABLE POINTS BOX & REDEEM POINTS BUTTON
            item(key = "points_and_redeem") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = RewardGreenPrimary,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, Color(0x44FFFFFF)),
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .testTag("home_points_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = points.toString(),
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = InkDark
                            )
                            Text(
                                text = stringResource(R.string.available_points_label),
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkDark,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }

                    Surface(
                        color = RewardGreenPrimary,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, Color(0x44FFFFFF)),
                        modifier = Modifier
                            .bounceClick { onOpenWallet() }
                            .testTag("home_redeem_points_button")
                    ) {
                        Text(
                            text = stringResource(R.string.redeem_points_button),
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // 4. SECTION TITLE "/EARN" + SIDE-BY-SIDE SUPER OFFER & MEGA OFFER CARDS
            item(key = "section_earn") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.section_earn),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkDark,
                        fontSize = 29.sp
                    )
                    val offers = config.offers.take(2)
                    if (offers.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            offers.forEach { offer ->
                                OfferCard(
                                    offer = offer,
                                    isCompleted = completedIds.contains(offer.id),
                                    isBusy = busyItemId == offer.id,
                                    onClick = { activeOfferSheet = offer },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 5. SECTION TITLE "/SPECIAL FOR YOU"
            item(key = "section_special_title") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.section_special_for_you),
                    style = MaterialTheme.typography.displaySmall,
                    color = InkDark,
                    fontSize = 27.sp
                )
            }

            items(config.specialTasks, key = { it.id }) { task ->
                SpecialTaskRow(
                    task = task,
                    isCompleted = completedIds.contains(task.id),
                    isBusy = busyItemId == task.id,
                    onClick = { activeTaskSheet = task }
                )
            }

            // 6. SECTION TITLE "/EASY" + INVITE CARD + FOLLOW US CARD
            item(key = "section_easy") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.section_easy),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkDark,
                        fontSize = 29.sp
                    )

                    // Red/Coral Invite Friends Card with Rocket
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(listOf(InviteCoralStart, InviteCoralEnd))
                            )
                            .bounceClick {
                                shareReferralCode(context, referralCode, config.referralBonusPoints)
                            }
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                            .testTag("home_invite_card")
                    ) {
                        RocketInviteArt(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 130.dp, height = 128.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(end = 118.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.invite_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.invite_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xCC111827),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                color = InvitePillCream,
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp,
                                modifier = Modifier.testTag("home_invite_now_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = InkDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.invite_now),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkDark
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = InkDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Dark Purple "Follow Us!" Card with Floating Social Phone Art
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(listOf(FollowPurpleStart, FollowPurpleEnd))
                            )
                            .bounceClick { showSocialSheet = true }
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                            .testTag("home_follow_card")
                    ) {
                        SocialChallengesArt(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(width = 132.dp, height = 122.dp)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(end = 122.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.follow_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 23.sp
                            )
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp,
                                modifier = Modifier.testTag("home_follow_us_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.follow_us),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = InkDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Offer Claim Sheet
    activeOfferSheet?.let { offer ->
        val alreadyClaimed = completedIds.contains(offer.id)
        ModalBottomSheet(
            onDismissRequest = { activeOfferSheet = null },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = offer.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark
                    )
                    Surface(
                        color = GoldBadgeBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "+${offer.points} Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, offer.url) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("offer_sheet_open_link")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Offer")
                    }
                    Button(
                        onClick = {
                            onClaimOffer(offer)
                            activeOfferSheet = null
                        },
                        enabled = !alreadyClaimed && busyItemId == null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RewardGreenBannerEnd),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("offer_sheet_claim_button")
                    ) {
                        Text(
                            text = if (alreadyClaimed) stringResource(R.string.claimed_label) else "Claim ${offer.points}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Interactive Task Action Sheet
    activeTaskSheet?.let { task ->
        val alreadyCompleted = completedIds.contains(task.id)
        ModalBottomSheet(
            onDismissRequest = { activeTaskSheet = null },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TaskAppIconBadge(task = task, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkDark
                        )
                        Text(
                            text = "${task.category} • ${task.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Surface(color = GoldBadgeBg, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "+${task.points}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, task.url) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("task_sheet_open_link")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Link")
                    }
                    Button(
                        onClick = {
                            onClaimTask(task)
                            activeTaskSheet = null
                        },
                        enabled = !alreadyCompleted && busyItemId == null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RewardGreenBannerEnd),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("task_sheet_claim_button")
                    ) {
                        Text(
                            text = if (alreadyCompleted) stringResource(R.string.done_label) else "Verify & Claim",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Follow Us Social Links Sheet
    if (showSocialSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSocialSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Follow RewardBee",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark
                )
                Text(
                    text = "Join our official channels for flash bonus codes and new challenges.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
                config.socialLinks.forEach { link ->
                    SocialLinkRow(
                        link = link,
                        onClick = {
                            showSocialSheet = false
                            openExternalUrl(context, link.url)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    offer: OfferConfig,
    isCompleted: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOrange = offer.style == "orange"
    val gradientColors = if (isOrange) {
        listOf(MegaOfferStart, MegaOfferEnd)
    } else {
        listOf(SuperOfferStart, SuperOfferEnd)
    }

    Box(modifier = modifier.padding(top = 6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(gradientColors))
                .bounceClick(enabled = !isBusy, onClick = onClick)
                .padding(16.dp)
                .testTag("offer_card_${offer.id}")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0x38FFFFFF),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOrange) Icons.Rounded.Stars else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = offer.title,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                Column {
                    Text(
                        text = offer.subtitle,
                        color = Color(0xEBFFFFFF),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = offer.points.toString(),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Coins",
                        color = Color(0xEBFFFFFF),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    color = if (isCompleted) Color(0xFFDCFCE7) else if (isOrange) GoldBadgeBg else Color.White,
                    shape = RoundedCornerShape(50),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = InkDark
                            )
                        } else if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = StatusCompletedText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.claimed_label),
                                color = StatusCompletedText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = offer.buttonText,
                                color = if (isOrange) InkDark else SuperOfferStart,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (isOrange) InkDark else SuperOfferStart,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (offer.badge.isNotBlank()) {
            Surface(
                color = GoldBadgeBg,
                shape = RoundedCornerShape(50),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = (-6).dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFEA580C),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = offer.badge,
                        color = InkDark,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun TaskAppIconBadge(
    task: TaskConfig,
    size: androidx.compose.ui.unit.Dp = 38.dp
) {
    val bgColor = parseHexColor(task.iconBgHex)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(11.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = task.iconLabel,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SpecialTaskRow(
    task: TaskConfig,
    isCompleted: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(enabled = !isBusy, onClick = onClick)
            .testTag("special_task_row_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFAFFFFFF),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFEDE6FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TaskAppIconBadge(task = task, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontFamily = EditorialSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = task.appName,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                color = if (isCompleted) StatusCompletedBg else GoldBadgeBg,
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 1.dp
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 66.dp)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = InkDark
                        )
                    } else if (isCompleted) {
                        Text(
                            text = stringResource(R.string.done_label),
                            color = StatusCompletedText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        Text(
                            text = task.points.toString(),
                            color = InkDark,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLinkRow(
    link: SocialLinkConfig,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .testTag("social_link_${link.id}"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8F6FF),
        border = BorderStroke(1.dp, Color(0xFFE7DFFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(link.colorHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = link.name.take(1).uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = link.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark
                )
                Text(
                    text = link.handle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Open ${link.name}",
                tint = InkMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
