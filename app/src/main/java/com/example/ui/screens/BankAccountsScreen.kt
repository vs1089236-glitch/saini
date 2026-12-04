package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BankAccountEntity
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.SilverSlate

@Composable
fun BankAccountsScreen(
    bankAccounts: List<BankAccountEntity>,
    onAddBankAccount: (String, String, String, String, String, () -> Unit) -> Unit,
    onSetPrimary: (Long) -> Unit,
    onDeleteBank: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var holderName by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var ifscCode by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("bank_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = RadiantGold
                )
            }
            Column {
                Text(
                    text = "Bank Accounts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PearlWhite
                )
                Text(
                    text = "Link accounts for instant Sell & Withdraw payouts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverSlate
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Add New Bank Form
            item {
                LuxuryCard(highlighted = true) {
                    Text(
                        text = "Add New Bank Account",
                        style = MaterialTheme.typography.titleLarge,
                        color = RadiantGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("Account Holder Name") },
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_holder_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("Bank Name (e.g., HDFC, SBI, ICICI)") },
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it.filter { ch -> ch.isDigit() }.take(18) },
                        label = { Text("Account Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_account_number_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = ifscCode,
                        onValueChange = { ifscCode = it.uppercase().take(11) },
                        label = { Text("IFSC Code (11 characters)") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_ifsc_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("UPI ID (Optional)") },
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_upi_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    GoldGradientButton(
                        text = "Save Bank Account",
                        onClick = {
                            onAddBankAccount(holderName, bankName, accountNumber, ifscCode, upiId) {
                                holderName = ""
                                bankName = ""
                                accountNumber = ""
                                ifscCode = ""
                                upiId = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_bank_button")
                    )
                }
            }

            item {
                Text(
                    text = "Linked Accounts (${bankAccounts.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
            }

            if (bankAccounts.isEmpty()) {
                item {
                    LuxuryCard {
                        Text(
                            text = "No bank accounts linked yet. Add your account above to enable instant Sell orders and Withdrawals.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSlate
                        )
                    }
                }
            } else {
                items(bankAccounts, key = { it.id }) { bank ->
                    LuxuryCard(highlighted = bank.isPrimary) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalance,
                                    contentDescription = null,
                                    tint = RadiantGold
                                )
                                Column {
                                    Text(
                                        text = bank.bankName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PearlWhite
                                    )
                                    Text(
                                        text = bank.accountHolderName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SilverSlate
                                    )
                                }
                            }
                            if (bank.isPrimary) {
                                Surface(
                                    color = EmeraldContainer,
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "PRIMARY",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "A/C: ${bank.accountNumber}  •  IFSC: ${bank.ifscCode}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = ChampagneGold
                        )
                        if (bank.upiId.isNotBlank()) {
                            Text(
                                text = "UPI: ${bank.upiId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!bank.isPrimary) {
                                TextButton(onClick = { onSetPrimary(bank.id) }) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold)
                                    Text(" Set Primary", color = RadiantGold)
                                }
                            }
                            IconButton(onClick = { onDeleteBank(bank.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete bank account",
                                    tint = RubyAlert
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
