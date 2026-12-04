package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeOnlineUsersForAdmin(): Flow<Result<List<FirestoreTopPayUser>>> = flow {
        val uid = requireUserId()
        val path = "toppay_users"
        db.collection(path)
            .snapshots()
            .map { snapshot ->
                Result.success(
                    snapshot.toObjects(
                        FirestoreTopPayUser::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                emit(Result.failure(firestoreError ?: error))
            }
            .collect { emit(it) }
    }

    fun observeSingleUser(mobileNumber: String): Flow<FirestoreTopPayUser?> = flow {
        val uid = requireUserId()
        val path = "toppay_users/$mobileNumber"
        db.collection("toppay_users").document(mobileNumber)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        FirestoreTopPayUser::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                emit(null)
            }
            .collect { emit(it) }
    }

    suspend fun getOnlineUserByMobile(mobileNumber: String): Result<FirestoreTopPayUser?> {
        val path = "toppay_users/$mobileNumber"
        return try {
            requireUserId()
            val snap = db.collection("toppay_users").document(mobileNumber).get().await()
            val user = if (snap.exists()) {
                snap.toObject(
                    FirestoreTopPayUser::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createOnlineUser(user: UserEntity): Result<Unit> {
        val path = "toppay_users/${user.mobileNumber}"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email.orEmpty().take(120)
            val payload = mapOf(
                "userId" to uid,
                "mobileNumber" to user.mobileNumber,
                "fullName" to user.fullName.take(60),
                "passwordHash" to user.passwordHash,
                "walletBalance" to 0L,
                "totalDeposited" to 0L,
                "totalCommissionEarned" to 0L,
                "vipTier" to user.vipTier.take(40),
                "blocked" to false,
                "linkedBanksCount" to 0L,
                "primaryBankSummary" to "",
                "googleEmail" to email,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("toppay_users").document(user.mobileNumber).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncUserProfileFields(
        user: UserEntity,
        linkedBanksCount: Long,
        primaryBankSummary: String
    ): Result<Unit> {
        val path = "toppay_users/${user.mobileNumber}"
        return try {
            requireUserId()
            db.collection("toppay_users").document(user.mobileNumber).update(
                mapOf(
                    "fullName" to user.fullName.take(60),
                    "passwordHash" to user.passwordHash,
                    "walletBalance" to user.walletBalance,
                    "totalDeposited" to user.totalDeposited,
                    "totalCommissionEarned" to user.totalCommissionEarned,
                    "vipTier" to user.vipTier.take(40),
                    "linkedBanksCount" to linkedBanksCount.coerceIn(0L, 50L),
                    "primaryBankSummary" to primaryBankSummary.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logTransaction(tx: TransactionEntity): Result<Unit> {
        val docRef = db.collection("toppay_transactions").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "userId" to uid,
                "userMobile" to tx.userMobile,
                "title" to tx.title.take(120),
                "category" to tx.category,
                "amount" to tx.amount,
                "bonusAmount" to tx.bonusAmount,
                "status" to tx.status.take(40),
                "referenceCode" to tx.referenceCode.take(60),
                "bankSummary" to tx.bankSummary.take(120),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreditUser(
        targetUser: FirestoreTopPayUser,
        creditAmount: Long,
        note: String
    ): Result<Unit> {
        val userPath = "toppay_users/${targetUser.mobileNumber}"
        return try {
            requireUserId()
            require(creditAmount > 0L) { "Credit amount must be greater than zero." }
            val newBalance = (targetUser.walletBalance + creditAmount).coerceAtMost(100_000_000L)
            db.collection("toppay_users").document(targetUser.mobileNumber).update(
                mapOf(
                    "walletBalance" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val suffix = (System.currentTimeMillis() % 100000).toString().padStart(5, '0')
            val txRef = db.collection("toppay_transactions").document()
            txRef.set(
                mapOf(
                    "userId" to targetUser.userId,
                    "userMobile" to targetUser.mobileNumber,
                    "title" to (note.ifBlank { "Admin Credit to Wallet" }).take(120),
                    "category" to "ADMIN_CREDIT",
                    "amount" to creditAmount,
                    "bonusAmount" to 0L,
                    "status" to "COMPLETED",
                    "referenceCode" to "TP-ADM-$suffix",
                    "bankSummary" to "TopPay Admin Panel",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBlocked(
        mobileNumber: String,
        blocked: Boolean
    ): Result<Unit> {
        val path = "toppay_users/$mobileNumber"
        return try {
            requireUserId()
            db.collection("toppay_users").document(mobileNumber).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
