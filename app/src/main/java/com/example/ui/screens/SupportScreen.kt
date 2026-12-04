package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SupportTicketEntity
import com.example.data.TopPayConstants
import com.example.data.UserEntity
import com.example.ui.WhatsAppHelper
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SilverSlate

private val TelegramBlue = Color(0xFF2AABEE)
private val TelegramBlueDark = Color(0xFF1A84C6)

@Composable
fun SupportScreen(
    user: UserEntity,
    tickets: List<SupportTicketEntity>,
    onSubmitTicket: (String, String, () -> Unit) -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val faqs = remember {
        listOf(
            "What are the deposit limits?" to "Minimum deposit is ₹10,000 (10K) and maximum deposit is ₹1,00,000 (100K) per transaction.",
            "How do I get the +10% extra commission?" to "Select any Buy Order (10K, 12K, 16K, 20K, 25K, 30K, 50K) or custom amount, tap 'Buy Now', and tap Direct Buy Agent to message our Telegram agent (@sainishaab9076). Every verified deposit earns +10% extra commission.",
            "How do I contact Customer Support?" to "Message our official Telegram support desk (@sainishaab9076) directly or submit a support ticket below."
        )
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
                text = "Customer Support",
                style = MaterialTheme.typography.displaySmall,
                color = RadiantGold
            )
            Text(
                text = "24/7 VIP Priority Concierge • Direct Telegram Desk",
                style = MaterialTheme.typography.bodyMedium,
                color = SilverSlate
            )
        }

        // Official Telegram Support Card (sainishaab9076)
        item {
            LuxuryCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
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
                                .background(TelegramBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = TelegramBlue
                            )
                        }
                        Column {
                            Text(
                                text = "Official Telegram Support",
                                style = MaterialTheme.typography.titleLarge,
                                color = PearlWhite
                            )
                            Text(
                                text = "@${TopPayConstants.SUPPORT_TELEGRAM_ID}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TelegramBlue
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            WhatsAppHelper.copyToClipboard(
                                context,
                                "TopPay Telegram ID",
                                TopPayConstants.SUPPORT_TELEGRAM_ID
                            )
                            onCopyMessage("Telegram ID @${TopPayConstants.SUPPORT_TELEGRAM_ID} copied!")
                        },
                        modifier = Modifier.testTag("copy_telegram_id_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Telegram ID",
                            tint = ChampagneGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val opened = WhatsAppHelper.openTelegramSupport(context)
                        if (!opened) {
                            onCopyMessage("Telegram ID @${TopPayConstants.SUPPORT_TELEGRAM_ID} copied!")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("support_telegram_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TelegramBlueDark,
                        contentColor = PearlWhite
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chat on Telegram (@${TopPayConstants.SUPPORT_TELEGRAM_ID})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Priority Ticket Form
        item {
            LuxuryCard {
                Text(
                    text = "Submit Support Ticket",
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (e.g., Deposit Confirmation)") },
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_subject_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Describe your query (${user.mobileNumber})") },
                    minLines = 3,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_message_input")
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldGradientButton(
                    text = "Send to Support Desk",
                    onClick = {
                        onSubmitTicket(subject, message) {
                            subject = ""
                            message = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_support_ticket_button")
                )
            }
        }

        if (tickets.isNotEmpty()) {
            item {
                Text(
                    text = "Your Recent Tickets (${tickets.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite
                )
            }
            items(tickets, key = { it.id }) { ticket ->
                LuxuryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ticket.subject,
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlWhite,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = ticket.status.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = ticket.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate
                    )
                }
            }
        }

        item {
            Text(
                text = "Frequently Asked Questions",
                style = MaterialTheme.typography.titleLarge,
                color = PearlWhite
            )
        }

        items(faqs) { (question, answer) ->
            FaqAccordionCard(question = question, answer = answer)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FaqAccordionCard(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    LuxuryCard(
        modifier = Modifier.clickable { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                color = RadiantGold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = ChampagneGold
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = answer,
                style = MaterialTheme.typography.bodyMedium,
                color = SilverSlate,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}
