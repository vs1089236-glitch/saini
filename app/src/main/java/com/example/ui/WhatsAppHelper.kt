package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.OrderEntity
import com.example.data.TopPayConstants
import com.example.data.formatInr

object WhatsAppHelper {
    fun openTelegramAgentForOrder(
        context: Context,
        order: OrderEntity,
        userMobile: String
    ): Boolean {
        val text = buildString {
            append("Hello TopPay Agent, I want to complete my Buy Deposit order.\n")
            append("Order Code: ${order.orderCode}\n")
            append("Deposit Amount: ${formatInr(order.amount)}\n")
            append("10% Extra Commission: +${formatInr(order.commissionAmount)}\n")
            append("Total Credit: ${formatInr(order.totalCredit)}\n")
            append("My Registered Mobile: $userMobile")
        }
        copyToClipboard(context, "TopPay Order Details", text)
        return openTelegramSupport(context)
    }

    fun openTelegramSupport(context: Context): Boolean {
        val uri = Uri.parse(TopPayConstants.SUPPORT_TELEGRAM_URL)
        return try {
            val telegramIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("org.telegram.messenger")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(telegramIntent)
            true
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
                true
            } catch (_: Exception) {
                copyToClipboard(context, "TopPay Telegram ID", TopPayConstants.SUPPORT_TELEGRAM_ID)
                false
            }
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
