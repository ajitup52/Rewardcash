package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LeaderboardEntry
import com.example.data.OfferConfig
import com.example.data.RedeemOptionConfig
import com.example.data.RedeemRequest
import com.example.data.RewardBeeRepository
import com.example.data.RewardsConfig
import com.example.data.TaskConfig
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RewardBeeViewModel(
    private val repository: RewardBeeRepository,
    val config: RewardsConfig,
    val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    private val _busyItemId = MutableStateFlow<String?>(null)
    val busyItemId: StateFlow<String?> = _busyItemId.asStateFlow()

    private val _feedbackMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val feedbackMessages = _feedbackMessages.asSharedFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing leaderboard", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load leaderboard"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val transactionsState: StateFlow<UiState<List<WalletTransaction>>> = repository.observeTransactions(currentUserId)
        .map<List<WalletTransaction>, UiState<List<WalletTransaction>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing transactions", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val redeemRequestsState: StateFlow<UiState<List<RedeemRequest>>> = repository.observeRedeemRequests(currentUserId)
        .map<List<RedeemRequest>, UiState<List<RedeemRequest>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing redeem requests", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load redeem requests"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserInitialized(firebaseUser)
            result.onFailure { err ->
                _feedbackMessages.tryEmit(err.localizedMessage ?: "Could not sync account")
            }
        }
    }

    fun claimOffer(offer: OfferConfig) {
        if (_busyItemId.value != null) return
        viewModelScope.launch {
            _busyItemId.value = offer.id
            val result = repository.claimTaskOrOffer(
                itemId = offer.id,
                title = "${offer.title} Reward",
                points = offer.points,
                transactionType = "offer"
            )
            _busyItemId.value = null
            result.fold(
                onSuccess = {
                    _feedbackMessages.tryEmit("+${offer.points} Coins added from ${offer.title}!")
                },
                onFailure = { err ->
                    _feedbackMessages.tryEmit(err.localizedMessage ?: "Could not claim offer")
                }
            )
        }
    }

    fun claimTask(task: TaskConfig) {
        if (_busyItemId.value != null) return
        viewModelScope.launch {
            _busyItemId.value = task.id
            val result = repository.claimTaskOrOffer(
                itemId = task.id,
                title = "${task.appName} Task Reward",
                points = task.points,
                transactionType = "earn"
            )
            _busyItemId.value = null
            result.fold(
                onSuccess = {
                    _feedbackMessages.tryEmit("+${task.points} Coins unlocked for ${task.appName}!")
                },
                onFailure = { err ->
                    _feedbackMessages.tryEmit(err.localizedMessage ?: "Could not complete task")
                }
            )
        }
    }

    fun applyReferralCode(code: String) {
        if (_busyItemId.value != null) return
        viewModelScope.launch {
            _busyItemId.value = "referral_apply"
            val result = repository.applyReferralCode(
                rawCode = code,
                bonusPoints = config.referralBonusPoints
            )
            _busyItemId.value = null
            result.fold(
                onSuccess = {
                    _feedbackMessages.tryEmit("+${config.referralBonusPoints} Referral Bonus Coins credited!")
                },
                onFailure = { err ->
                    _feedbackMessages.tryEmit(err.localizedMessage ?: "Invalid referral code")
                }
            )
        }
    }

    fun submitRedeemRequest(option: RedeemOptionConfig, deliveryInfo: String, onDone: () -> Unit) {
        if (_busyItemId.value != null) return
        viewModelScope.launch {
            _busyItemId.value = option.id
            val result = repository.submitRedeemRequest(option, deliveryInfo)
            _busyItemId.value = null
            result.fold(
                onSuccess = {
                    _feedbackMessages.tryEmit("Redeem request submitted for ${option.valueLabel}!")
                    onDone()
                },
                onFailure = { err ->
                    _feedbackMessages.tryEmit(err.localizedMessage ?: "Redeem request failed")
                }
            )
        }
    }

    private companion object {
        const val TAG = "RewardBeeVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
