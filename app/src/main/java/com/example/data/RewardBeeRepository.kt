package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class RewardBeeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun buildReferralCode(uid: String): String {
        val cleaned = uid.uppercase(Locale.US).filter { it.isLetterOrDigit() }
        val suffix = cleaned.take(6).padEnd(6, 'X')
        return "RB-$suffix"
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "public")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<LeaderboardEntry> { it.points }
                            .thenByDescending { it.tasksCompleted }
                            .thenBy { it.displayName.lowercase(Locale.US) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WalletTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRedeemRequests(userId: String): Flow<List<RedeemRequest>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/redeemRequests"
        emitAll(
            db.collection("users").document(userId).collection("redeemRequests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RedeemRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserInitialized(firebaseUser: FirebaseUser): Result<Unit> {
        val uid = firebaseUser.uid
        val userDocRef = db.collection("users").document(uid)
        val lbDocRef = db.collection("leaderboard").document(uid)
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user mismatch during profile sync." }

            val safeName = (firebaseUser.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: firebaseUser.email?.substringBefore("@")
                ?: "RewardBee Member").take(60)
            val safeEmail = (firebaseUser.email ?: "").take(120)
            val safePhoto = firebaseUser.photoUrl?.toString()?.take(500)

            val userSnap = userDocRef.get().await()
            val lbSnap = lbDocRef.get().await()
            val batch = db.batch()

            if (!userSnap.exists()) {
                val userPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "points" to 0L,
                    "totalEarned" to 0L,
                    "referralCode" to buildReferralCode(uid),
                    "completedTaskIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(userDocRef, userPayload)
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safePhoto != null) {
                    updatePayload["photoUrl"] = safePhoto
                }
                batch.update(userDocRef, updatePayload)
            }

            if (!lbSnap.exists()) {
                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "points" to 0L,
                    "tasksCompleted" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(lbDocRef, lbPayload)
            } else {
                val lbUpdate = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safePhoto != null) {
                    lbUpdate["photoUrl"] = safePhoto
                }
                batch.update(lbDocRef, lbUpdate)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
            Result.failure(e)
        }
    }

    suspend fun claimTaskOrOffer(
        itemId: String,
        title: String,
        points: Int,
        transactionType: String
    ): Result<Unit> {
        var targetPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank() && itemId.length <= 100) { "Invalid task ID" }
            require(points in 1..5000) { "Reward points out of allowed bounds" }
            val normalizedType = if (transactionType in listOf("earn", "offer")) transactionType else "earn"

            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            val txRef = userRef.collection("transactions").document()
            targetPath = userRef.path

            val snapshot = userRef.get().await()
            val profile = snapshot.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("Profile not ready yet. Please try again.")

            if (profile.completedTaskIds.contains(itemId)) {
                return Result.failure(IllegalStateException("Reward already claimed!"))
            }
            if (profile.completedTaskIds.size >= 200) {
                return Result.failure(IllegalStateException("Maximum task history reached."))
            }

            val updatedCompleted = profile.completedTaskIds + itemId
            val newPoints = profile.points + points.toLong()
            val newTotalEarned = profile.totalEarned + points.toLong()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "points" to newPoints,
                    "totalEarned" to newTotalEarned,
                    "completedTaskIds" to updatedCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "points" to newPoints,
                    "tasksCompleted" to updatedCompleted.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(100),
                    "type" to normalizedType,
                    "points" to points.toLong(),
                    "referenceId" to itemId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, targetPath)
            Result.failure(e)
        }
    }

    suspend fun applyReferralCode(rawCode: String, bonusPoints: Int): Result<Unit> {
        var targetPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val code = rawCode.trim().uppercase(Locale.US)
            require(code.matches(Regex("^[A-Z0-9\\-]{4,20}$"))) {
                "Enter a valid referral code (4-20 letters, numbers, or hyphens)."
            }
            require(bonusPoints in 1..500) { "Invalid referral bonus" }

            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            val txRef = userRef.collection("transactions").document()
            targetPath = userRef.path

            val profile = userRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("Profile not ready yet.")

            if (!profile.referredBy.isNullOrBlank()) {
                return Result.failure(IllegalStateException("You have already claimed a referral bonus."))
            }
            if (code == profile.referralCode) {
                return Result.failure(IllegalStateException("You cannot use your own referral code."))
            }

            val newPoints = profile.points + bonusPoints.toLong()
            val newTotalEarned = profile.totalEarned + bonusPoints.toLong()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "points" to newPoints,
                    "totalEarned" to newTotalEarned,
                    "referredBy" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "points" to newPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Referral Bonus ($code)",
                    "type" to "referral",
                    "points" to bonusPoints.toLong(),
                    "referenceId" to code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, targetPath)
            Result.failure(e)
        }
    }

    suspend fun submitRedeemRequest(
        option: RedeemOptionConfig,
        deliveryInfo: String
    ): Result<Unit> {
        var targetPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/redeemRequests"
        return try {
            val uid = requireUserId()
            val cleanedDelivery = deliveryInfo.trim()
            require(cleanedDelivery.length in 3..120) {
                "Please enter a valid email or UPI ID (3-120 characters)."
            }
            require(option.pointsCost in 50..1000000) { "Invalid reward points cost" }

            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            val reqRef = userRef.collection("redeemRequests").document()
            val txRef = userRef.collection("transactions").document()
            targetPath = reqRef.path

            val profile = userRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("Profile not ready yet.")

            if (profile.points < option.pointsCost.toLong()) {
                return Result.failure(
                    IllegalStateException("Not enough points. You need ${option.pointsCost - profile.points} more coins.")
                )
            }

            val remainingPoints = profile.points - option.pointsCost.toLong()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "points" to remainingPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "points" to remainingPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                reqRef,
                mapOf(
                    "userId" to uid,
                    "rewardId" to option.id.take(64),
                    "rewardTitle" to option.title.take(100),
                    "rewardValue" to option.valueLabel.take(60),
                    "pointsCost" to option.pointsCost.toLong(),
                    "deliveryInfo" to cleanedDelivery,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Redeemed ${option.title} (${option.valueLabel})".take(100),
                    "type" to "redeem",
                    "points" to option.pointsCost.toLong(),
                    "referenceId" to option.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, targetPath)
            Result.failure(e)
        }
    }
}
