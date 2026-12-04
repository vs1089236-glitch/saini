package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BankAccountEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.formatInr
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.SilverSlate

@Composable
fun AccountScreen(
    user: UserEntity,
    bankAccounts: List<BankAccountEntity>,
    transactions: List<TransactionEntity>,
    onNavigateToBankAccounts: () -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    var showPasswordDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "My Account",
                style = MaterialTheme.typography.displaySmall,
                color = RadiantGold
            )
        }

        // VIP Profile Card
        item {
            LuxuryCard(highlighted = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(GoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PearlWhite
                        )
                        Text(
                            text = "+91 ${user.mobileNumber}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                            color = ChampagneGold
                        )
                    }
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = user.vipTier,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RadiantGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatColumn("Wallet Balance", formatInr(user.walletBalance), PearlWhite)
                    StatColumn("Total Deposited", formatInr(user.totalDeposited), RadiantGold)
                    StatColumn("+10% Commission", formatInr(user.totalCommissionEarned), EmeraldAccent)
                }
            }
        }

        // Account Management Options
        item {
            LuxuryCard(
                modifier = Modifier
                    .clickable(onClick = onNavigateToBankAccounts)
                    .testTag("account_bank_accounts_row")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = RadiantGold)
                        Column {
                            Text(
                                text = "Bank Accounts",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlWhite
                            )
                            Text(
                                text = "${bankAccounts.size} account(s) linked for Sell & Withdraw",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Bank Accounts",
                        tint = ChampagneGold
                    )
                }
            }
        }

        item {
            LuxuryCard(
                modifier = Modifier
                    .clickable { showPasswordDialog = true }
                    .testTag("account_change_password_row")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.LockReset, contentDescription = null, tint = ChampagneGold)
                        Column {
                            Text(
                                text = "Change Password",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlWhite
                            )
                            Text(
                                text = "Update your TopPay login credentials",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Change password",
                        tint = ChampagneGold
                    )
                }
            }
        }

        // Transaction Ledger
        item {
            Text(
                text = "Transaction Ledger (${transactions.size})",
                style = MaterialTheme.typography.titleLarge,
                color = PearlWhite
            )
        }

        if (transactions.isEmpty()) {
            item {
                LuxuryCard {
                    Text(
                        text = "No transactions yet. Buy a deposit order to earn +10% extra commission.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                LuxuryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlWhite
                            )
                            Text(
                                text = "${tx.referenceCode} • ${tx.bankSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverSlate
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            val sign = if (tx.category == "DEPOSIT" || tx.category == "COMMISSION") "+" else "-"
                            val color = if (tx.category == "DEPOSIT" || tx.category == "COMMISSION") EmeraldAccent else RadiantGold
                            Text(
                                text = "$sign${formatInr(tx.amount + tx.bonusAmount)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = color
                            )
                            Text(
                                text = tx.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverSlate
                            )
                        }
                    }
                }
            }
        }

        // Logout Button
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RubyAlert)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out of TopPay",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { oldPass, newPass ->
                onChangePassword(oldPass, newPass) {
                    showPasswordDialog = false
                }
            }
        )
    }
}

@Composable
private fun StatColumn(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SilverSlate
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = RadiantGold,
        textContentColor = PearlWhite,
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPass,
                    onValueChange = { currentPass = it },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = luxuryTextFieldColors()
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = luxuryTextFieldColors()
                )
            }
        },
        confirmButton = {
            GoldGradientButton(
                text = "Update",
                onClick = { onConfirm(currentPass, newPass) },
                modifier = Modifier.width(120.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverSlate)
            }
        }
    )
}
