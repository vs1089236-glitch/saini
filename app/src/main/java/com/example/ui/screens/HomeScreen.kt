package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BankAccountEntity
import com.example.data.OrderEntity
import com.example.data.TopPayConstants
import com.example.data.UserEntity
import com.example.data.formatInr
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
fun HomeScreen(
    user: UserEntity,
    buyOrders: List<OrderEntity>,
    sellOrders: List<OrderEntity>,
    bankAccounts: List<BankAccountEntity>,
    selectedTierFilter: String,
    onSelectTierFilter: (String) -> Unit,
    onBuyOrderClick: (OrderEntity) -> Unit,
    onCreateCustomBuyOrder: (String) -> Unit,
    onSubmitSellOrder: (String, BankAccountEntity?) -> Unit,
    onNavigateToBankAccounts: () -> Unit,
    onNavigateToWithdraw: () -> Unit
) {
    var isSellMode by remember { mutableStateOf(false) }
    var customBuyAmount by remember { mutableStateOf("10000") }
    var sellAmount by remember { mutableStateOf("10000") }
    var selectedBankId by remember(bankAccounts) {
        mutableStateOf(bankAccounts.firstOrNull { it.isPrimary }?.id ?: bankAccounts.firstOrNull()?.id)
    }

    val tierCounts = remember(buyOrders) {
        mapOf(
            "ALL" to buyOrders.size,
            "10K" to buyOrders.count { it.tierLabel == "10K" },
            "12K" to buyOrders.count { it.tierLabel == "12K" },
            "16K" to buyOrders.count { it.tierLabel == "16K" },
            "20K" to buyOrders.count { it.tierLabel == "20K" },
            "25K" to buyOrders.count { it.tierLabel == "25K" },
            "30K" to buyOrders.count { it.tierLabel == "30K" },
            "50K" to buyOrders.count { it.tierLabel == "50K" }
        )
    }

    val filteredBuyOrders = remember(buyOrders, selectedTierFilter) {
        if (selectedTierFilter == "ALL") buyOrders
        else buyOrders.filter { it.tierLabel == selectedTierFilter }
    }

    val filterOptions = listOf("ALL", "10K", "12K", "16K", "20K", "25K", "30K", "50K")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand & Luxury Vault Balance Card
        item {
            LuxuryBalanceHeroCard(
                user = user,
                onQuickWithdraw = onNavigateToWithdraw
            )
        }

        // Prominent Money Buy / Sell Switch right on Home Screen
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ModeSwitchButton(
                        title = "Buy Money (+10%)",
                        icon = Icons.Filled.ArrowDownward,
                        selected = !isSellMode,
                        accentColor = EmeraldAccent,
                        onClick = { isSellMode = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_buy_mode_button")
                    )
                    ModeSwitchButton(
                        title = "Sell Money",
                        icon = Icons.Filled.ArrowUpward,
                        selected = isSellMode,
                        accentColor = RadiantGold,
                        onClick = { isSellMode = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_sell_mode_button")
                    )
                }
            }
        }

        if (!isSellMode) {
            // +10% Commission & Limits Highlight Banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldContainer.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(EmeraldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = EmeraldAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Earn +10% Extra Commission on Every Deposit",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldAccent
                            )
                            Text(
                                text = "Min Deposit ₹10,000 • Max Deposit ₹1,00,000 • Instant Telegram Agent (@${TopPayConstants.SUPPORT_TELEGRAM_ID})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearlWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Custom Deposit Order Builder (10K to 100K)
            item {
                val parsedCustom = customBuyAmount.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val isValidRange = parsedCustom in TopPayConstants.MIN_DEPOSIT..TopPayConstants.MAX_DEPOSIT
                val customCommission = if (isValidRange) TopPayConstants.calculateCommission(parsedCustom) else 0L

                LuxuryCard(highlighted = true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Custom Buy Deposit",
                            style = MaterialTheme.typography.titleLarge,
                            color = RadiantGold
                        )
                        Text(
                            text = "₹10K – ₹100K",
                            style = MaterialTheme.typography.labelSmall,
                            color = SilverSlate
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customBuyAmount,
                        onValueChange = { input ->
                            customBuyAmount = input.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Enter Deposit Amount (₹)") },
                        prefix = {
                            Text("₹ ", color = ChampagneGold, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_buy_amount_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isValidRange) "+10% Extra: +${formatInr(customCommission)}" else "Allowed: ₹10,000 to ₹1,00,000",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isValidRange) EmeraldAccent else RubyAlert
                        )
                        if (isValidRange) {
                            Text(
                                text = "Total: ${formatInr(parsedCustom + customCommission)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = RadiantGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldGradientButton(
                        text = "Buy Now via Direct Agent",
                        enabled = isValidRange,
                        onClick = { onCreateCustomBuyOrder(customBuyAmount) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_buy_now_button")
                    )
                }
            }

            // Auto-Generated Orders Header + Tier Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Auto-Generated Buy Orders",
                                style = MaterialTheme.typography.headlineSmall,
                                color = PearlWhite
                            )
                            Text(
                                text = "${buyOrders.size} active deposit packages ready for instant agent deal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filterOptions) { tier ->
                            val count = tierCounts[tier] ?: 0
                            val label = if (tier == "ALL") "All ($count)" else "₹$tier ($count)"
                            ClickablePill(
                                label = label,
                                selected = selectedTierFilter == tier,
                                onClick = { onSelectTierFilter(tier) },
                                modifier = Modifier.testTag("filter_chip_$tier")
                            )
                        }
                    }
                }
            }

            // Order Cards List
            items(
                items = filteredBuyOrders,
                key = { it.id }
            ) { order ->
                BuyOrderCard(
                    order = order,
                    onBuyNowClick = { onBuyOrderClick(order) }
                )
            }
        } else {
            // SELL MONEY MODE
            item {
                val selectedBank = bankAccounts.firstOrNull { it.id == selectedBankId } ?: bankAccounts.firstOrNull()
                LuxuryCard(highlighted = true) {
                    Text(
                        text = "Sell Money to Linked Bank",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RadiantGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Convert your TopPay wallet balance into direct bank payout (₹10,000 – ₹1,00,000 per order).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = sellAmount,
                        onValueChange = { sellAmount = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("Sell Amount (₹)") },
                        prefix = { Text("₹ ", color = ChampagneGold, fontFamily = MonoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_amount_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val quickSellAmounts = listOf(10_000L, 12_000L, 16_000L, 20_000L, 25_000L, 30_000L, 50_000L)
                        items(quickSellAmounts) { amt ->
                            ClickablePill(
                                label = "₹${amt / 1000}K",
                                selected = sellAmount == amt.toString(),
                                onClick = { sellAmount = amt.toString() }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Payout Bank Account",
                        style = MaterialTheme.typography.labelLarge,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (bankAccounts.isEmpty()) {
                        Surface(
                            color = RubyContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "No bank account added yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PearlWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = onNavigateToBankAccounts,
                                    border = BorderStroke(1.dp, ChampagneGold)
                                ) {
                                    Text("Add Bank", color = RadiantGold)
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            bankAccounts.forEach { bank ->
                                val isSelected = bank.id == selectedBank?.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) GoldContainer else ObsidianElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) ChampagneGold else ObsidianCardBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedBankId = bank.id }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountBalance,
                                            contentDescription = null,
                                            tint = if (isSelected) RadiantGold else SilverSlate
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bank.bankName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PearlWhite
                                            )
                                            Text(
                                                text = "${bank.accountHolderName} • ••••${bank.accountNumber.takeLast(4)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SilverSlate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    GoldGradientButton(
                        text = "Submit Sell Order",
                        onClick = { onSubmitSellOrder(sellAmount, selectedBank) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_sell_order_button")
                    )
                }
            }

            item {
                Text(
                    text = "Your Sell Orders (${sellOrders.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
            }

            if (sellOrders.isEmpty()) {
                item {
                    LuxuryCard {
                        Text(
                            text = "No sell orders placed yet. Select an amount from ₹10,000 to ₹1,00,000 above to sell your balance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverSlate
                        )
                    }
                }
            } else {
                items(sellOrders, key = { it.id }) { sellOrder ->
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = sellOrder.orderCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = formatInr(sellOrder.amount),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
                                    color = PearlWhite
                                )
                                if (sellOrder.bankSummary.isNotBlank()) {
                                    Text(
                                        text = sellOrder.bankSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SilverSlate
                                    )
                                }
                            }
                            Surface(
                                color = GoldContainer,
                                shape = RoundedCornerShape(50.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = sellOrder.status.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadiantGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LuxuryBalanceHeroCard(
    user: UserEntity,
    onQuickWithdraw: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.toppay_luxury_banner_1796381680236),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.35f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.55f),
                                ObsidianBlack.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.toppay_app_icon_1796381677460),
                            contentDescription = "TopPay",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = "TopPay Vault",
                                style = MaterialTheme.typography.titleLarge,
                                color = RadiantGold
                            )
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverSlate
                            )
                        }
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

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "AVAILABLE WALLET BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSlate
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatInr(user.walletBalance),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                    color = PearlWhite
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "+10% Bonus Earned",
                            style = MaterialTheme.typography.labelSmall,
                            color = SilverSlate
                        )
                        Text(
                            text = formatInr(user.totalCommissionEarned),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = EmeraldAccent
                        )
                    }
                    OutlinedButton(
                        onClick = onQuickWithdraw,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RadiantGold)
                    ) {
                        Text("Withdraw", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSwitchButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor.copy(alpha = 0.16f) else ObsidianElevated,
        border = BorderStroke(1.dp, if (selected) accentColor else Color.Transparent)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else SilverSlate,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) PearlWhite else SilverSlate
            )
        }
    }
}

@Composable
private fun BuyOrderCard(
    order: OrderEntity,
    onBuyNowClick: () -> Unit
) {
    val isCompleted = order.status == "COMPLETED"
    val isAgentOpened = order.status == "AGENT_OPENED"

    LuxuryCard(highlighted = !isCompleted) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = null,
                        tint = RadiantGold
                    )
                }
                Column {
                    Text(
                        text = order.orderCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = formatInr(order.amount),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PearlWhite
                    )
                }
            }

            Surface(
                color = when {
                    isCompleted -> EmeraldContainer
                    isAgentOpened -> GoldContainer
                    else -> ObsidianElevated
                },
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        isCompleted -> EmeraldAccent.copy(alpha = 0.6f)
                        isAgentOpened -> ChampagneGold.copy(alpha = 0.7f)
                        else -> ObsidianCardBorder
                    }
                )
            ) {
                Text(
                    text = when {
                        isCompleted -> "CREDITED"
                        isAgentOpened -> "AGENT CHAT"
                        else -> "${order.tierLabel} ORDER"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isCompleted -> EmeraldAccent
                        isAgentOpened -> RadiantGold
                        else -> SilverSlate
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "+10% Extra Commission",
                    style = MaterialTheme.typography.labelMedium,
                    color = SilverSlate
                )
                Text(
                    text = "+${formatInr(order.commissionAmount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EmeraldAccent
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Total Credit",
                    style = MaterialTheme.typography.labelMedium,
                    color = SilverSlate
                )
                Text(
                    text = formatInr(order.totalCredit),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RadiantGold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBuyNowClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("buy_now_${order.orderCode}"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted) ObsidianElevated else ChampagneGold,
                contentColor = if (isCompleted) SilverSlate else ObsidianBlack
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isCompleted) "View Receipt / Re-open Agent" else "Buy Now",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
