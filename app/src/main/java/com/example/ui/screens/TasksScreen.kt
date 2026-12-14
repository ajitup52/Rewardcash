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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OfferConfig
import com.example.data.RewardsConfig
import com.example.data.TaskConfig
import com.example.data.UserProfile
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MegaOfferEnd
import com.example.ui.theme.NavDarkPill
import com.example.ui.theme.RewardGreenBannerEnd
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.SuperOfferStart

private enum class TaskFilter { ALL, PENDING, COMPLETED }

private sealed class UnifiedTaskItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val points: Int,
    val url: String,
    val description: String
) {
    class OfferEntry(val offer: OfferConfig) : UnifiedTaskItem(
        id = offer.id,
        title = offer.title,
        subtitle = "${offer.subtitle} Featured Offer",
        category = "Featured Offer",
        points = offer.points,
        url = offer.url,
        description = offer.description
    )

    class TaskEntry(val task: TaskConfig) : UnifiedTaskItem(
        id = task.id,
        title = "${task.appName} — ${task.title}",
        subtitle = task.category,
        category = task.category,
        points = task.points,
        url = task.url,
        description = task.description
    )
}

@Composable
fun TasksScreen(
    profile: UserProfile?,
    config: RewardsConfig,
    busyItemId: String?,
    onClaimOffer: (OfferConfig) -> Unit,
    onClaimTask: (TaskConfig) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(TaskFilter.ALL) }
    val completedIds = remember(profile?.completedTaskIds) {
        profile?.completedTaskIds?.toSet().orEmpty()
    }

    val allItems = remember(config) {
        config.offers.map { UnifiedTaskItem.OfferEntry(it) } +
            config.allTasks.map { UnifiedTaskItem.TaskEntry(it) }
    }

    val completedCount = remember(allItems, completedIds) {
        allItems.count { completedIds.contains(it.id) }
    }
    val remainingCoins = remember(allItems, completedIds) {
        allItems.filterNot { completedIds.contains(it.id) }.sumOf { it.points }
    }

    val filteredItems = remember(allItems, completedIds, selectedFilter) {
        when (selectedFilter) {
            TaskFilter.ALL -> allItems
            TaskFilter.PENDING -> allItems.filterNot { completedIds.contains(it.id) }
            TaskFilter.COMPLETED -> allItems.filter { completedIds.contains(it.id) }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tasks_header") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.tasks_screen_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkDark,
                        fontSize = 29.sp
                    )

                    // Summary Progress Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(listOf(NavDarkPill, Color(0xFF2B2466)))
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$completedCount / ${allItems.size} Completed",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "$remainingCoins coins still available to claim",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xCCFFFFFF)
                                )
                            }
                            Surface(
                                color = GoldBadgeBg,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "+$remainingCoins",
                                    color = InkDark,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaskFilterChip(
                            label = stringResource(R.string.tasks_filter_all),
                            selected = selectedFilter == TaskFilter.ALL,
                            tag = "tasks_filter_all",
                            onClick = { selectedFilter = TaskFilter.ALL }
                        )
                        TaskFilterChip(
                            label = stringResource(R.string.tasks_filter_pending),
                            selected = selectedFilter == TaskFilter.PENDING,
                            tag = "tasks_filter_pending",
                            onClick = { selectedFilter = TaskFilter.PENDING }
                        )
                        TaskFilterChip(
                            label = stringResource(R.string.tasks_filter_completed),
                            selected = selectedFilter == TaskFilter.COMPLETED,
                            tag = "tasks_filter_completed",
                            onClick = { selectedFilter = TaskFilter.COMPLETED }
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item(key = "empty_tasks") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xF5FFFFFF),
                        border = BorderStroke(1.dp, Color(0xFFE7DFFF))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = RewardGreenBannerEnd,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (selectedFilter == TaskFilter.PENDING) {
                                    "All tasks completed! Check back soon for new drops."
                                } else {
                                    "No tasks in this category yet."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val isDone = completedIds.contains(item.id)
                    val isBusy = busyItemId == item.id
                    TaskListCard(
                        item = item,
                        isCompleted = isDone,
                        isBusy = isBusy,
                        onOpenLink = { openExternalUrl(context, item.url) },
                        onClaim = {
                            when (item) {
                                is UnifiedTaskItem.OfferEntry -> onClaimOffer(item.offer)
                                is UnifiedTaskItem.TaskEntry -> onClaimTask(item.task)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskFilterChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NavDarkPill,
            selectedLabelColor = Color.White,
            containerColor = Color.White,
            labelColor = InkDark
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color(0xFFE0D7FA)
        ),
        modifier = Modifier.testTag(tag)
    )
}

@Composable
private fun TaskListCard(
    item: UnifiedTaskItem,
    isCompleted: Boolean,
    isBusy: Boolean,
    onOpenLink: () -> Unit,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFAFFFFFF),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFEBE4FF))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (item) {
                    is UnifiedTaskItem.TaskEntry -> TaskAppIconBadge(task = item.task, size = 44.dp)
                    is UnifiedTaskItem.OfferEntry -> {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (item.offer.style == "orange") MegaOfferEnd else SuperOfferStart
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = if (isCompleted) StatusCompletedBg else StatusPendingBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (isCompleted) StatusCompletedText else StatusPendingText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isCompleted) "Completed" else "Pending",
                                    color = if (isCompleted) StatusCompletedText else StatusPendingText,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }

                Surface(
                    color = GoldBadgeBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "+${item.points}",
                        color = InkDark,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenLink,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("task_open_link_${item.id}")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Task", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onClaim,
                    enabled = !isCompleted && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimary,
                        disabledContainerColor = StatusCompletedBg,
                        disabledContentColor = StatusCompletedText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("task_claim_${item.id}")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isCompleted) "Completed ✓" else "Claim +${item.points}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
