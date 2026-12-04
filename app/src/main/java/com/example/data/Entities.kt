package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val mobileNumber: String,
    val fullName: String,
    val passwordHash: String,
    val walletBalance: Long = 0L,
    val totalDeposited: Long = 0L,
    val totalCommissionEarned: Long = 0L,
    val vipTier: String = "Gold Member",
    val blocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderCode: String,
    val type: String, // "BUY" or "SELL"
    val amount: Long,
    val tierLabel: String, // "10K", "12K", "16K", "20K", "25K", "30K", "50K", "CUSTOM"
    val commissionAmount: Long,
    val totalCredit: Long,
    val status: String, // "AVAILABLE", "WHATSAPP_OPENED", "COMPLETED", "PENDING_PAYOUT"
    val ownerMobile: String? = null,
    val bankSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bank_accounts")
data class BankAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userMobile: String,
    val accountHolderName: String,
    val bankName: String,
    val accountNumber: String,
    val ifscCode: String,
    val upiId: String = "",
    val isPrimary: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userMobile: String,
    val title: String,
    val category: String, // "DEPOSIT", "COMMISSION", "WITHDRAWAL", "SELL"
    val amount: Long,
    val bonusAmount: Long = 0L,
    val status: String, // "COMPLETED", "PROCESSING", "WHATSAPP_PENDING"
    val referenceCode: String,
    val bankSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userMobile: String,
    val subject: String,
    val message: String,
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis()
)
