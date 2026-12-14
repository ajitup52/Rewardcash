package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.components.UserAvatar
import com.example.ui.components.shareReferralCode
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InviteCoralEnd
import com.example.ui.theme.InviteCoralStart
import com.example.ui.theme.NavDarkPill
import com.example.ui.theme.RewardGreenBannerEnd
import com.example.ui.theme.StatusCancelledText
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhotoUrl: String?,
    referralBonusPoints: Int,
    busyItemId: String?,
    onApplyReferralCode: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: fallbackName
    val email = profile?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
    val photoUrl = profile?.photoUrl ?: fallbackPhotoUrl
    val referralCode = profile?.referralCode?.takeIf { it.isNotBlank() } ?: "RB-LOADING"
    val points = profile?.points ?: 0L
    val totalEarned = profile?.totalEarned ?: 0L
    val tasksDone = profile?.completedTaskIds?.size ?: 0
    val referredBy = profile?.referredBy

    var friendCodeInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_title") {
                Text(
                    text = stringResource(R.string.profile_screen_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = InkDark,
                    fontSize = 29.sp
                )
            }

            // Profile Identity Card
            item(key = "profile_identity") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_identity_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFAFFFFFF),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, Color(0xFFEBE4FF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        UserAvatar(
                            photoUrl = photoUrl,
                            contentDescription = displayName,
                            size = 86.dp,
                            borderColor = BrandPrimary,
                            borderWidth = 3.dp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (email.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                        Spacer(Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileStatBox(
                                label = "Available",
                                value = "$points",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatBox(
                                label = "Total Earned",
                                value = "$totalEarned",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatBox(
                                label = "Tasks Done",
                                value = "$tasksDone",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Referral Code Card
            item(key = "referral_code_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(InviteCoralStart, InviteCoralEnd))
                        )
                        .padding(20.dp)
                        .testTag("profile_referral_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.profile_referral_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = referralCode,
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavDarkPill,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                letterSpacing = 2.sp,
                                modifier = Modifier.padding(vertical = 14.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Referral Code", referralCode))
                                    Toast.makeText(context, "Referral code copied!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavDarkPill,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_copy_referral")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.profile_copy_code))
                            }

                            Button(
                                onClick = { shareReferralCode(context, referralCode, referralBonusPoints) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBadgeBg,
                                    contentColor = InkDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_share_referral")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.profile_share_code),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Apply Friend's Referral Code Card
            item(key = "redeem_friend_referral") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFAFFFFFF),
                    border = BorderStroke(1.dp, Color(0xFFEBE4FF))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.profile_redeem_referral_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark
                        )
                        if (!referredBy.isNullOrBlank()) {
                            Surface(
                                color = StatusCompletedBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusCompletedText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Bonus claimed using code $referredBy",
                                        color = StatusCompletedText,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Enter a friend's referral code to unlock +$referralBonusPoints bonus coins instantly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = friendCodeInput,
                                    onValueChange = { friendCodeInput = it.uppercase() },
                                    placeholder = { Text("RB-XXXXXX") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_friend_code_input")
                                )
                                Button(
                                    onClick = { onApplyReferralCode(friendCodeInput) },
                                    enabled = friendCodeInput.trim().length >= 4 && busyItemId == null,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RewardGreenBannerEnd),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("profile_apply_referral_button")
                                ) {
                                    if (busyItemId == "referral_apply") {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text(stringResource(R.string.profile_apply_code))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Logout Button
            item(key = "logout_button") {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, StatusCancelledText),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusCancelledText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.profile_logout),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF6F2FF),
        border = BorderStroke(1.dp, Color(0xFFE7DFFF))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = InkDark,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }
    }
}
