package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE mobileNumber = :mobile LIMIT 1")
    fun observeUser(mobile: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY id ASC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders WHERE type = 'BUY' AND ownerMobile IS NULL")
    suspend fun countMarketplaceBuyOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)
}

@Dao
interface BankAccountDao {
    @Query("SELECT * FROM bank_accounts WHERE userMobile = :mobile ORDER BY isPrimary DESC, createdAt DESC")
    fun observeBankAccounts(mobile: String): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts WHERE userMobile = :mobile")
    suspend fun getBankAccountsForUser(mobile: String): List<BankAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccount(account: BankAccountEntity): Long

    @Query("UPDATE bank_accounts SET isPrimary = (id = :accountId) WHERE userMobile = :mobile")
    suspend fun setPrimaryAccount(mobile: String, accountId: Long)

    @Query("DELETE FROM bank_accounts WHERE id = :accountId AND userMobile = :mobile")
    suspend fun deleteBankAccount(mobile: String, accountId: Long)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userMobile = :mobile ORDER BY createdAt DESC, id DESC")
    fun observeTransactions(mobile: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long
}

@Dao
interface SupportTicketDao {
    @Query("SELECT * FROM support_tickets WHERE userMobile = :mobile ORDER BY createdAt DESC, id DESC")
    fun observeTickets(mobile: String): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicketEntity): Long
}
