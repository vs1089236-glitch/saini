package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FirestoreTopPayUser
import com.example.data.formatInr
import com.example.ui.UiState
import com.example.ui.components.ClickablePill
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.RubyContainer
import com.example.ui.theme.SilverSlate

@Composable
fun AdminPanelScreen(
    adminEmail: String,
    onlineUsersState: UiState<List<FirestoreTopPayUser>>,
    onCreditUser: (FirestoreTopPayUser, Long, String) -> Unit,
    onToggleBlockUser: (FirestoreTopPayUser) -> Unit,
    onExitAdmin: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, ACTIVE, BLOCKED
    var userToCredit by remember { mutableStateOf<FirestoreTopPayUser?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin Header
        item {
            LuxuryCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Vault",
                                tint = RadiantGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "TopPay Admin Panel",
                                style = MaterialTheme.typography.headlineSmall,
                                color = RadiantGold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Online Sync • ${adminEmail.ifBlank { "Verified" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldAccent
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onExitAdmin,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RubyAlert),
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Exit Admin",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        when (onlineUsersState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ChampagneGold)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    LuxuryCard {
                        Text(
                            text = "Online Directory Restricted",
                            style = MaterialTheme.typography.titleLarge,
                            color = RubyAlert
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Signed in as: ${adminEmail.ifBlank { "Unknown" }}\n${onlineUsersState.message}\n\nSign in with the Admin Google account (vishalsaini60223@gmail.com) to read and manage all online users.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSlate
                        )
                    }
                }
            }

            is UiState.Success -> {
                val allUsers = onlineUsersState.data
                val blockedCount = allUsers.count { it.blocked }
                val activeCount = allUsers.size - blockedCount
                val totalBalance = allUsers.sumOf { it.walletBalance }

                // Live Stats Card
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatTile(
                            label = "Online Users",
                            value = allUsers.size.toString(),
                            valueColor = RadiantGold,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatTile(
                            label = "Total Wallet",
                            value = formatInr(totalBalance),
                            valueColor = EmeraldAccent,
                            modifier = Modifier.weight(1.3f)
                        )
                        AdminStatTile(
                            label = "Blocked",
                            value = blockedCount.toString(),
                            valueColor = RubyAlert,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }

                // Search & Filter
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search user by name or mobile") },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = ChampagneGold)
                            },
                            singleLine = true,
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                ClickablePill(
                                    label = "All (${allUsers.size})",
                                    selected = filterMode == "ALL",
                                    onClick = { filterMode = "ALL" }
                                )
                            }
                            item {
                                ClickablePill(
                                    label = "Active ($activeCount)",
                                    selected = filterMode == "ACTIVE",
                                    onClick = { filterMode = "ACTIVE" }
                                )
                            }
                            item {
                                ClickablePill(
                                    label = "Blocked ($blockedCount)",
                                    selected = filterMode == "BLOCKED",
                                    onClick = { filterMode = "BLOCKED" }
                                )
                            }
                        }
                    }
                }

                val filteredUsers = allUsers.filter { user ->
                    val matchesFilter = when (filterMode) {
                        "ACTIVE" -> !user.blocked
                        "BLOCKED" -> user.blocked
                        else -> true
                    }
                    val q = searchQuery.trim().lowercase()
                    val matchesSearch = q.isBlank() ||
                        user.fullName.lowercase().contains(q) ||
                        user.mobileNumber.contains(q) ||
                        user.googleEmail.lowercase().contains(q)
                    matchesFilter && matchesSearch
                }

                if (filteredUsers.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text(
                                text = "No users match the current filter. Registered users appear here automatically in real time.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                    }
                } else {
                    items(filteredUsers, key = { it.mobileNumber }) { user ->
                        AdminUserBioCard(
                            user = user,
                            onCreditClick = { userToCredit = user },
                            onToggleBlockClick = { onToggleBlockUser(user) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    val creditTarget = userToCredit
    if (creditTarget != null) {
        AdminCreditDialog(
            user = creditTarget,
            onDismiss = { userToCredit = null },
            onConfirmCredit = { amount, note ->
                onCreditUser(creditTarget, amount, note)
                userToCredit = null
            }
        )
    }
}

@Composable
private fun AdminStatTile(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SilverSlate
            )
            Spacer(modifier = Modifier.height(4.dp))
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
}

@Composable
private fun AdminUserBioCard(
    user: FirestoreTopPayUser,
    onCreditClick: () -> Unit,
    onToggleBlockClick: () -> Unit
) {
    LuxuryCard(highlighted = !user.blocked) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
                Text(
                    text = "+91 ${user.mobileNumber}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ChampagneGold
                )
                if (user.googleEmail.isNotBlank()) {
                    Text(
                        text = user.googleEmail,
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverSlate
                    )
                }
            }

            Surface(
                color = if (user.blocked) RubyContainer else EmeraldContainer,
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(
                    1.dp,
                    if (user.blocked) RubyAlert.copy(alpha = 0.6f) else EmeraldAccent.copy(alpha = 0.6f)
                )
            ) {
                Text(
                    text = if (user.blocked) "BLOCKED" else "ACTIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (user.blocked) RubyAlert else EmeraldAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bio Data & Financial Grid
        Surface(
            color = ObsidianElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ObsidianCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BioMetric("Wallet Balance", formatInr(user.walletBalance), RadiantGold)
                    BioMetric("Total Deposited", formatInr(user.totalDeposited), PearlWhite)
                    BioMetric("+10% Bonus", formatInr(user.totalCommissionEarned), EmeraldAccent)
                }
                HorizontalDivider(color = ObsidianCardBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = SilverSlate,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (user.primaryBankSummary.isNotBlank()) {
                                "${user.linkedBanksCount} Bank(s) • ${user.primaryBankSummary}"
                            } else {
                                "No bank linked yet"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSlate
                        )
                    }
                    Text(
                        text = user.vipTier,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onCreditClick,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("admin_credit_${user.mobileNumber}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack
                )
            ) {
                Icon(Icons.Filled.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Credit ₹",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            OutlinedButton(
                onClick = onToggleBlockClick,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("admin_block_${user.mobileNumber}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (user.blocked) EmeraldAccent.copy(alpha = 0.7f) else RubyAlert.copy(alpha = 0.7f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (user.blocked) EmeraldAccent else RubyAlert
                )
            ) {
                Icon(
                    imageVector = if (user.blocked) Icons.Filled.VerifiedUser else Icons.Filled.Block,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (user.blocked) "Unblock" else "Block User",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun BioMetric(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SilverSlate
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun AdminCreditDialog(
    user: FirestoreTopPayUser,
    onDismiss: () -> Unit,
    onConfirmCredit: (Long, String) -> Unit
) {
    var amountText by remember { mutableStateOf("10000") }
    var noteText by remember { mutableStateOf("TopPay Admin Balance Credit") }
    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = RadiantGold,
        textContentColor = PearlWhite,
        title = {
            Column {
                Text("Credit Money to Account")
                Text(
                    text = "${user.fullName} (+91 ${user.mobileNumber})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverSlate
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Current Balance: ${formatInr(user.walletBalance)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = EmeraldAccent
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(8) },
                    label = { Text("Credit Amount (₹)") },
                    prefix = { Text("₹ ", color = ChampagneGold, fontFamily = MonoFontFamily) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.testTag("admin_credit_amount_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val presets = listOf(5_000L, 10_000L, 25_000L, 50_000L, 100_000L)
                    items(presets) { amt ->
                        ClickablePill(
                            label = "+₹${amt / 1000}K",
                            selected = amountText == amt.toString(),
                            onClick = { amountText = amt.toString() }
                        )
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Credit Note / Reason") },
                    singleLine = true,
                    colors = luxuryTextFieldColors()
                )
            }
        },
        confirmButton = {
            GoldGradientButton(
                text = "Credit ${if (parsedAmount > 0) formatInr(parsedAmount) else ""}",
                enabled = parsedAmount > 0L,
                onClick = { onConfirmCredit(parsedAmount, noteText) },
                modifier = Modifier
                    .width(160.dp)
                    .testTag("admin_confirm_credit_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverSlate)
            }
        }
    )
}
