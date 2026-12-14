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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaderboardEntry
import com.example.data.UiState
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.NavActiveMint
import com.example.ui.theme.NavDarkPill
import com.example.ui.theme.PodiumBronze
import com.example.ui.theme.PodiumGold
import com.example.ui.theme.PodiumSilver
import com.example.ui.theme.StatusCancelledText

@Composable
fun LeaderboardScreen(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    currentUserId: String
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (leaderboardState) {
            UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = leaderboardState.message,
                        color = StatusCancelledText,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is UiState.Success -> {
                val entries = leaderboardState.data
                val myIndex = entries.indexOfFirst { it.userId == currentUserId }
                val myEntry = if (myIndex >= 0) entries[myIndex] else null
                val topThree = entries.take(3)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "lb_header") {
                        Text(
                            text = stringResource(R.string.leaderboard_screen_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = InkDark,
                            fontSize = 29.sp
                        )
                    }

                    if (entries.isEmpty()) {
                        item(key = "lb_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFAFFFFFF),
                                border = BorderStroke(1.dp, Color(0xFFEBE4FF))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = PodiumGold,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.leaderboard_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Top 3 Winners' Podium
                        item(key = "podium") {
                            WinnersPodium(
                                first = topThree.getOrNull(0),
                                second = topThree.getOrNull(1),
                                third = topThree.getOrNull(2),
                                currentUserId = currentUserId
                            )
                        }

                        // Pinned Current User Rank Highlight
                        if (myEntry != null) {
                            item(key = "my_rank_card") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("leaderboard_my_rank"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = NavDarkPill,
                                    shadowElevation = 6.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = NavActiveMint,
                                            shape = CircleShape,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "#${myIndex + 1}",
                                                    color = NavDarkPill,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.leaderboard_your_rank),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NavActiveMint
                                            )
                                            Text(
                                                text = myEntry.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            color = GoldBadgeBg,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "${myEntry.points} pts",
                                                color = InkDark,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Full Ranked List
                        itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
                            val isMe = entry.userId == currentUserId
                            LeaderboardRow(
                                rank = index + 1,
                                entry = entry,
                                isCurrentUser = isMe
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WinnersPodium(
    first: LeaderboardEntry?,
    second: LeaderboardEntry?,
    third: LeaderboardEntry?,
    currentUserId: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_podium"),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xF5FFFFFF),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0xFFE7DFFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            PodiumStepColumn(
                rank = 2,
                entry = second,
                accentColor = PodiumSilver,
                stepHeight = 76.dp,
                isCurrentUser = second?.userId == currentUserId,
                modifier = Modifier.weight(1f)
            )
            PodiumStepColumn(
                rank = 1,
                entry = first,
                accentColor = PodiumGold,
                stepHeight = 104.dp,
                isCurrentUser = first?.userId == currentUserId,
                modifier = Modifier.weight(1.12f)
            )
            PodiumStepColumn(
                rank = 3,
                entry = third,
                accentColor = PodiumBronze,
                stepHeight = 60.dp,
                isCurrentUser = third?.userId == currentUserId,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PodiumStepColumn(
    rank: Int,
    entry: LeaderboardEntry?,
    accentColor: Color,
    stepHeight: Dp,
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (rank == 1 && entry != null) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "1st place crown",
                tint = PodiumGold,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(4.dp))
        }

        if (entry != null) {
            UserAvatar(
                photoUrl = entry.photoUrl,
                contentDescription = entry.displayName,
                size = if (rank == 1) 58.dp else 46.dp,
                borderColor = accentColor,
                borderWidth = 3.dp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isCurrentUser) "${entry.displayName} (You)" else entry.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Surface(color = GoldBadgeBg, shape = RoundedCornerShape(50)) {
                Text(
                    text = "${entry.points}",
                    color = InkDark,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        } else {
            Spacer(Modifier.height(86.dp))
        }

        // Podium pedestal
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stepHeight)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(accentColor, accentColor.copy(alpha = 0.72f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_row_$rank"),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrentUser) Color(0xFFEEF2FF) else Color(0xFAFFFFFF),
        border = BorderStroke(
            width = if (isCurrentUser) 2.dp else 1.dp,
            color = if (isCurrentUser) BrandPrimary else Color(0xFFEBE4FF)
        ),
        shadowElevation = if (isCurrentUser) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = when (rank) {
                    1 -> PodiumGold
                    2 -> PodiumSilver
                    3 -> PodiumBronze
                    else -> InkMuted
                },
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.width(36.dp)
            )
            UserAvatar(
                photoUrl = entry.photoUrl,
                contentDescription = entry.displayName,
                size = 40.dp,
                borderColor = if (isCurrentUser) BrandPrimary else Color(0xFFE5DEFA)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isCurrentUser) {
                        Surface(color = BrandPrimary, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "YOU",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${entry.tasksCompleted} tasks completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Surface(
                color = GoldBadgeBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${entry.points}",
                    color = InkDark,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
