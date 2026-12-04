package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BankAccountEntity
import com.example.data.FirestoreTopPayUser
import com.example.data.OrderEntity
import com.example.data.SupportTicketEntity
import com.example.data.TopPayRepository
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.formatInr
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class TopPayUiState(
    val isInitialized: Boolean = false,
    val isAdminLoggedIn: Boolean = false,
    val activeUser: UserEntity? = null,
    val buyOrders: List<OrderEntity> = emptyList(),
    val sellOrders: List<OrderEntity> = emptyList(),
    val bankAccounts: List<BankAccountEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val onlineUsersState: UiState<List<FirestoreTopPayUser>> = UiState.Loading,
    val selectedTierFilter: String = "ALL",
    val activeOrderForWhatsApp: OrderEntity? = null,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val bannerMessage: String? = null,
    val isBannerError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class TopPayViewModel(
    private val repository: TopPayRepository,
    val currentUserId: String,
    val googleEmail: String
) : ViewModel() {

    private val localUiState = MutableStateFlow(LocalUiControls())

    private data class LocalUiControls(
        val isInitialized: Boolean = false,
        val selectedTierFilter: String = "ALL",
        val activeOrderForWhatsApp: OrderEntity? = null,
        val authLoading: Boolean = false,
        val authError: String? = null,
        val bannerMessage: String? = null,
        val isBannerError: Boolean = false
    )

    private val activeMobileFlow = repository.activeMobileFlow
    private val isAdminSessionFlow = repository.isAdminSessionFlow

    private val activeUserFlow = activeMobileFlow.flatMapLatest { mobile ->
        if (mobile.isNullOrBlank()) flowOf(null) else repository.observeUser(mobile)
    }

    private val bankAccountsFlow = activeMobileFlow.flatMapLatest { mobile ->
        if (mobile.isNullOrBlank()) flowOf(emptyList()) else repository.observeBankAccounts(mobile)
    }

    private val transactionsFlow = activeMobileFlow.flatMapLatest { mobile ->
        if (mobile.isNullOrBlank()) flowOf(emptyList()) else repository.observeTransactions(mobile)
    }

    private val supportTicketsFlow = activeMobileFlow.flatMapLatest { mobile ->
        if (mobile.isNullOrBlank()) flowOf(emptyList()) else repository.observeSupportTickets(mobile)
    }

    private val adminOnlineUsersState: StateFlow<UiState<List<FirestoreTopPayUser>>> =
        isAdminSessionFlow.flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(UiState.Loading)
            } else {
                repository.observeOnlineUsersForAdmin().map { result ->
                    result.fold(
                        onSuccess = { UiState.Success(it) },
                        onFailure = { UiState.Error(it.message ?: "Unable to load online users.") }
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val userScopedFlow = combine(
        isAdminSessionFlow,
        activeUserFlow,
        bankAccountsFlow,
        transactionsFlow,
        supportTicketsFlow
    ) { isAdmin, user, banks, txs, tickets ->
        UserScopedBundle(isAdmin, user, banks, txs, tickets)
    }

    private data class UserScopedBundle(
        val isAdmin: Boolean,
        val user: UserEntity?,
        val banks: List<BankAccountEntity>,
        val txs: List<TransactionEntity>,
        val tickets: List<SupportTicketEntity>
    )

    val uiState: StateFlow<TopPayUiState> = combine(
        localUiState,
        userScopedFlow,
        repository.observeAllOrders(),
        adminOnlineUsersState
    ) { controls, userBundle, allOrders, onlineUsers ->
        TopPayUiState(
            isInitialized = controls.isInitialized,
            isAdminLoggedIn = userBundle.isAdmin,
            activeUser = userBundle.user,
            buyOrders = allOrders.filter { it.type == "BUY" },
            sellOrders = allOrders.filter {
                it.type == "SELL" && it.ownerMobile == userBundle.user?.mobileNumber
            },
            bankAccounts = userBundle.banks,
            transactions = userBundle.txs,
            supportTickets = userBundle.tickets,
            onlineUsersState = onlineUsers,
            selectedTierFilter = controls.selectedTierFilter,
            activeOrderForWhatsApp = controls.activeOrderForWhatsApp,
            authLoading = controls.authLoading,
            authError = controls.authError,
            bannerMessage = controls.bannerMessage,
            isBannerError = controls.isBannerError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = TopPayUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            localUiState.update { it.copy(isInitialized = true) }
        }

        // Sync real-time Firestore updates (admin credit / block status) into active user's local state
        activeMobileFlow
            .flatMapLatest { mobile ->
                if (mobile.isNullOrBlank()) flowOf(null) else repository.observeOnlineUser(mobile)
            }
            .onEach { cloudUser ->
                if (cloudUser != null) {
                    repository.syncLocalUserFromCloud(cloudUser)
                }
            }
            .launchIn(viewModelScope)
    }

    fun clearAuthError() {
        localUiState.update { it.copy(authError = null) }
    }

    fun clearBannerMessage() {
        localUiState.update { it.copy(bannerMessage = null, isBannerError = false) }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        localUiState.update { it.copy(bannerMessage = message, isBannerError = isError) }
    }

    fun login(mobile: String, password: String) {
        viewModelScope.launch {
            localUiState.update { it.copy(authLoading = true, authError = null) }
            repository.login(mobile, password).fold(
                onSuccess = {
                    localUiState.update { it.copy(authLoading = false, authError = null) }
                },
                onFailure = { error ->
                    localUiState.update {
                        it.copy(authLoading = false, authError = error.message ?: "Login failed")
                    }
                }
            )
        }
    }

    fun loginAdminDirect(secretNumber: String, secretPassword: String) {
        viewModelScope.launch {
            localUiState.update { it.copy(authLoading = true, authError = null) }
            repository.loginAdminDirect(secretNumber, secretPassword).fold(
                onSuccess = {
                    localUiState.update { it.copy(authLoading = false, authError = null) }
                },
                onFailure = { error ->
                    localUiState.update {
                        it.copy(authLoading = false, authError = error.message ?: "Admin login failed")
                    }
                }
            )
        }
    }

    fun register(fullName: String, mobile: String, password: String) {
        viewModelScope.launch {
            localUiState.update { it.copy(authLoading = true, authError = null) }
            repository.register(fullName, mobile, password).fold(
                onSuccess = {
                    localUiState.update {
                        it.copy(
                            authLoading = false,
                            authError = null,
                            bannerMessage = "Welcome to TopPay VIP! Deposit ₹10K–₹100K for +10% bonus.",
                            isBannerError = false
                        )
                    }
                },
                onFailure = { error ->
                    localUiState.update {
                        it.copy(authLoading = false, authError = error.message ?: "Sign up failed")
                    }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            localUiState.update {
                it.copy(activeOrderForWhatsApp = null, bannerMessage = null, authError = null)
            }
        }
    }

    fun adminCreditUser(targetUser: FirestoreTopPayUser, creditAmount: Long, note: String) {
        viewModelScope.launch {
            repository.adminCreditUser(targetUser, creditAmount, note).fold(
                onSuccess = {
                    showMessage(
                        "Credited ${formatInr(creditAmount)} to ${targetUser.fullName} (+91 ${targetUser.mobileNumber})."
                    )
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Admin credit failed", isError = true)
                }
            )
        }
    }

    fun adminToggleBlockUser(targetUser: FirestoreTopPayUser) {
        viewModelScope.launch {
            repository.adminToggleUserBlock(targetUser).fold(
                onSuccess = { nowBlocked ->
                    val actionText = if (nowBlocked) "blocked" else "unblocked"
                    showMessage("${targetUser.fullName} has been $actionText.")
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Failed to update block status", isError = true)
                }
            )
        }
    }

    fun selectTierFilter(tier: String) {
        localUiState.update { it.copy(selectedTierFilter = tier) }
    }

    fun openBuyOrderSheet(order: OrderEntity) {
        localUiState.update { it.copy(activeOrderForWhatsApp = order) }
    }

    fun dismissBuyOrderSheet() {
        localUiState.update { it.copy(activeOrderForWhatsApp = null) }
    }

    fun createAndOpenCustomBuyOrder(amountText: String) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        val amount = amountText.filter { it.isDigit() }.toLongOrNull()
        if (amount == null) {
            showMessage("Enter a valid deposit amount between ₹10,000 and ₹1,00,000.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.createCustomBuyOrder(amount, mobile).fold(
                onSuccess = { order ->
                    localUiState.update { it.copy(activeOrderForWhatsApp = order) }
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Invalid deposit amount", isError = true)
                }
            )
        }
    }

    fun onTelegramAgentLaunched(order: OrderEntity) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.markOrderAgentInitiated(order, mobile)
            localUiState.update { state ->
                state.copy(
                    activeOrderForWhatsApp = state.activeOrderForWhatsApp?.let {
                        if (it.id == order.id) it.copy(status = "AGENT_OPENED", ownerMobile = mobile) else it
                    }
                )
            }
        }
    }

    fun confirmDepositCompleted(order: OrderEntity) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.confirmDepositAndCreditBonus(order, mobile).fold(
                onSuccess = { credited ->
                    localUiState.update {
                        it.copy(
                            activeOrderForWhatsApp = null,
                            bannerMessage = "${formatInr(credited)} credited (includes +10% extra commission)!",
                            isBannerError = false
                        )
                    }
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Could not confirm deposit", isError = true)
                }
            )
        }
    }

    fun submitSellOrder(amountText: String, bankAccount: BankAccountEntity?) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        if (bankAccount == null) {
            showMessage("Please add and select a bank account first.", isError = true)
            return
        }
        val amount = amountText.filter { it.isDigit() }.toLongOrNull()
        if (amount == null) {
            showMessage("Enter a valid sell amount between ₹10,000 and ₹1,00,000.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.createSellOrder(amount, bankAccount, mobile).fold(
                onSuccess = { order ->
                    showMessage(
                        "Sell order ${order.orderCode} for ${formatInr(order.amount)} submitted to ${bankAccount.bankName}.",
                        isError = false
                    )
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Sell order failed", isError = true)
                }
            )
        }
    }

    fun addBankAccount(
        holderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        onAdded: () -> Unit = {}
    ) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.addBankAccount(
                userMobile = mobile,
                holderName = holderName,
                bankName = bankName,
                accountNumber = accountNumber,
                ifscCode = ifscCode,
                upiId = upiId
            ).fold(
                onSuccess = {
                    showMessage("Bank account linked securely.", isError = false)
                    onAdded()
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Could not add bank account", isError = true)
                }
            )
        }
    }

    fun setPrimaryBank(accountId: Long) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.setPrimaryBankAccount(mobile, accountId)
            showMessage("Primary payout bank updated.")
        }
    }

    fun deleteBankAccount(accountId: Long) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.deleteBankAccount(mobile, accountId)
            showMessage("Bank account removed.")
        }
    }

    fun submitWithdrawal(amountText: String, bankAccount: BankAccountEntity?) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        if (bankAccount == null) {
            showMessage("Please link a bank account before withdrawing.", isError = true)
            return
        }
        val amount = amountText.filter { it.isDigit() }.toLongOrNull()
        if (amount == null) {
            showMessage("Enter a valid withdrawal amount.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.requestWithdrawal(amount, bankAccount, mobile).fold(
                onSuccess = { tx ->
                    showMessage(
                        "Withdrawal ${tx.referenceCode} (${formatInr(tx.amount)}) initiated to ${tx.bankSummary}.",
                        isError = false
                    )
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Withdrawal failed", isError = true)
                }
            )
        }
    }

    fun submitSupportTicket(subject: String, message: String, onSubmitted: () -> Unit = {}) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.submitSupportTicket(mobile, subject, message).fold(
                onSuccess = {
                    showMessage("Support request sent! Priority agent desk notified.")
                    onSubmitted()
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Could not send message", isError = true)
                }
            )
        }
    }

    fun updatePassword(currentPass: String, newPass: String, onSuccess: () -> Unit = {}) {
        val mobile = uiState.value.activeUser?.mobileNumber ?: return
        viewModelScope.launch {
            repository.updatePassword(mobile, currentPass, newPass).fold(
                onSuccess = {
                    showMessage("Password updated successfully.")
                    onSuccess()
                },
                onFailure = { err ->
                    showMessage(err.message ?: "Password update failed", isError = true)
                }
            )
        }
    }
}
