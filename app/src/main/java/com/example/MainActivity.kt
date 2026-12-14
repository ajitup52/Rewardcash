package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.RewardBeeRepository
import com.example.data.RewardsConfigLoader
import com.example.data.UiState
import com.example.data.signOutFromRewardBee
import com.example.ui.components.PastelGridBackground
import com.example.ui.components.RewardBeeBottomBar
import com.example.ui.components.RewardBeeNavigationRail
import com.example.ui.components.RewardBeeTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.RewardBeeTheme
import com.example.viewmodel.RewardBeeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RewardBeeTheme {
                RewardBeeAppRoot()
            }
        }
    }
}

@Composable
private fun RewardBeeAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            RewardBeeMainShell(firebaseUser = user)
        }
    }
}

@Composable
private fun RewardBeeMainShell(firebaseUser: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: RewardBeeViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repository = RewardBeeRepository(db)
                val config = RewardsConfigLoader.load(app)
                RewardBeeViewModel(
                    repository = repository,
                    config = config,
                    currentUserId = firebaseUser.uid,
                    firebaseUser = firebaseUser
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val redeemRequestsState by viewModel.redeemRequestsState.collectAsStateWithLifecycle()
    val busyItemId by viewModel.busyItemId.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val fallbackName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
        ?: firebaseUser.email?.substringBefore("@")
        ?: "RewardBee Member"
    val fallbackEmail = firebaseUser.email.orEmpty()
    val fallbackPhoto = firebaseUser.photoUrl?.toString()

    var selectedTab by rememberSaveable { mutableStateOf(RewardBeeTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.feedbackMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = selectedTab != RewardBeeTab.HOME) {
        selectedTab = RewardBeeTab.HOME
    }

    PastelGridBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        RewardBeeBottomBar(
                            selectedTab = selectedTab,
                            userPhotoUrl = profile?.photoUrl ?: fallbackPhoto,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        RewardBeeNavigationRail(
                            selectedTab = selectedTab,
                            userPhotoUrl = profile?.photoUrl ?: fallbackPhoto,
                            onSelectTab = { selectedTab = it }
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            RewardBeeTab.HOME -> HomeScreen(
                                profile = profile,
                                fallbackName = fallbackName,
                                fallbackPhotoUrl = fallbackPhoto,
                                config = viewModel.config,
                                busyItemId = busyItemId,
                                onOpenWallet = { selectedTab = RewardBeeTab.WALLET },
                                onOpenTasks = { selectedTab = RewardBeeTab.TASKS },
                                onOpenProfile = { selectedTab = RewardBeeTab.PROFILE },
                                onClaimOffer = viewModel::claimOffer,
                                onClaimTask = viewModel::claimTask
                            )

                            RewardBeeTab.TASKS -> TasksScreen(
                                profile = profile,
                                config = viewModel.config,
                                busyItemId = busyItemId,
                                onClaimOffer = viewModel::claimOffer,
                                onClaimTask = viewModel::claimTask
                            )

                            RewardBeeTab.WALLET -> WalletScreen(
                                profile = profile,
                                config = viewModel.config,
                                transactionsState = transactionsState,
                                redeemRequestsState = redeemRequestsState,
                                busyItemId = busyItemId,
                                onSubmitRedeem = viewModel::submitRedeemRequest
                            )

                            RewardBeeTab.LEADERBOARD -> LeaderboardScreen(
                                leaderboardState = leaderboardState,
                                currentUserId = firebaseUser.uid
                            )

                            RewardBeeTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                fallbackName = fallbackName,
                                fallbackEmail = fallbackEmail,
                                fallbackPhotoUrl = fallbackPhoto,
                                referralBonusPoints = viewModel.config.referralBonusPoints,
                                busyItemId = busyItemId,
                                onApplyReferralCode = viewModel::applyReferralCode,
                                onSignOut = {
                                    signOutFromRewardBee(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
