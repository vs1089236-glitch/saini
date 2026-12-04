package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BankAccountEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.formatInr
import com.example.ui.components.ClickablePill
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.RubyContainer
import com.example.ui.theme.SilverSlate

@Composable
fun WithdrawScreen(
    user: UserEntity,
    bankAccounts: List<BankAccountEntity>,
    transactions: List<TransactionEntity>,
    onSubmitWithdrawal: (String, BankAccountEntity?) -> Unit,
    onNavigateToBankAccounts: () -> Unit
) {
    var amountText by remember { mutableStateOf("5000") }
    var selectedBankId by remember(bankAccounts) {
        mutableStateOf(bankAccounts.firstOrNull { it.isPrimary }?.id ?: bankAccounts.firstOrNull()?.id)
    }
    val selectedBank = bankAccounts.firstOrNull { it.id == selectedBankId } ?: bankAccounts.firstOrNull()
    val withdrawals = remember(transactions) {
        transactions.filter { it.category == "WITHDRAWAL" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Withdraw Funds",
                style = MaterialTheme.typography.displaySmall,
                color = RadiantGold
            )
            Text(
                text = "Instant payout to your verified TopPay bank account",
                style = MaterialTheme.typography.bodyMedium,
                color = SilverSlate
            )
        }

        // Balance Card
        item {
            LuxuryCard(highlighted = true) {
                Text(
                    text = "WITHDRAWABLE BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSlate
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatInr(user.walletBalance),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Minimum Withdrawal: ₹1,000 • Zero Processing Fee",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldAccent
                )
            }
        }

        // Withdrawal Form
        item {
            LuxuryCard {
                Text(
                    text = "Withdrawal Amount",
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text("Amount (₹)") },
                    prefix = {
                        Text("₹ ", color = ChampagneGold, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val quickAmounts = listOf(1_000L, 5_000L, 10_000L, 25_000L)
                    items(quickAmounts) { amt ->
                        ClickablePill(
                            label = formatInr(amt),
                            selected = amountText == amt.toString(),
                            onClick = { amountText = amt.toString() }
                        )
                    }
                    item {
                        ClickablePill(
                            label = "Max",
                            selected = amountText == user.walletBalance.toString() && user.walletBalance > 0,
                            onClick = { amountText = user.walletBalance.toString() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Destination Bank Account",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlWhite
                    )
                    OutlinedButton(
                        onClick = onNavigateToBankAccounts,
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("withdraw_add_bank_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = RadiantGold
                        )
                        Text("Manage Banks", color = RadiantGold, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (bankAccounts.isEmpty()) {
                    Surface(
                        color = RubyContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "No Bank Account Linked",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlWhite
                            )
                            Text(
                                text = "Tap 'Manage Banks' above to add your bank account for payouts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bankAccounts.forEach { bank ->
                            val isSelected = bank.id == selectedBank?.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoldContainer else ObsidianElevated,
                                border = BorderStroke(1.dp, if (isSelected) ChampagneGold else ObsidianCardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedBankId = bank.id }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountBalance,
                                            contentDescription = null,
                                            tint = if (isSelected) RadiantGold else SilverSlate
                                        )
                                        Column {
                                            Text(
                                                text = bank.bankName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PearlWhite
                                            )
                                            Text(
                                                text = "${bank.accountHolderName} • ••••${bank.accountNumber.takeLast(4)} • ${bank.ifscCode}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SilverSlate
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Selected bank",
                                            tint = RadiantGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                GoldGradientButton(
                    text = "Confirm Withdrawal",
                    enabled = bankAccounts.isNotEmpty() && user.walletBalance >= 1000L,
                    onClick = { onSubmitWithdrawal(amountText, selectedBank) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_withdrawal_button")
                )
            }
        }

        // Withdrawal History
        item {
            Text(
                text = "Recent Withdrawals (${withdrawals.size})",
                style = MaterialTheme.typography.titleLarge,
                color = PearlWhite
            )
        }

        if (withdrawals.isEmpty()) {
            item {
                LuxuryCard {
                    Text(
                        text = "No withdrawal requests yet. Once submitted, payout tracking appears here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate
                    )
                }
            }
        } else {
            items(withdrawals, key = { it.id }) { tx ->
                LuxuryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tx.referenceCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Text(
                                text = formatInr(tx.amount),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = PearlWhite
                            )
                            Text(
                                text = tx.bankSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = tx.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = RadiantGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
