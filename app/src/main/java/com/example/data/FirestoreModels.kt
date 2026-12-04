package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreTopPayUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mobileNumber: String = "",
    val fullName: String = "",
    val passwordHash: String = "",
    val walletBalance: Long = 0L,
    val totalDeposited: Long = 0L,
    val totalCommissionEarned: Long = 0L,
    val vipTier: String = "Gold Member",
    val blocked: Boolean = false,
    val linkedBanksCount: Long = 0L,
    val primaryBankSummary: String = "",
    val googleEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userMobile: String = "",
    val title: String = "",
    val category: String = "DEPOSIT",
    val amount: Long = 0L,
    val bonusAmount: Long = 0L,
    val status: String = "COMPLETED",
    val referenceCode: String = "",
    val bankSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
