package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

object WhatsAppShareHelper {

    fun copyToClipboard(context: Context, text: String, label: String = "Mensaje de WhatsApp") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
    }

    /**
     * Attempts to launch WhatsApp or WhatsApp Business directly with pre-filled text,
     * falling back to wa.me web link or Android share chooser.
     * Returns true if an activity was launched, false if fallback copy happened.
     */
    fun sendToWhatsApp(context: Context, text: String): Boolean {
        val packagesToTry = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packagesToTry) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                try {
                    context.startActivity(intent)
                    return true
                } catch (_: ActivityNotFoundException) {
                    // Try next package
                }
            }
        }

        // Fallback to wa.me deep link if browser/handler exists
        try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://api.whatsapp.com/send?text=$encoded")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (webIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(webIntent)
                return true
            }
        } catch (_: Exception) {
            // Fall through to generic share sheet
        }

        // Final fallback: generic Android share chooser
        return try {
            val shareIntent = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                "Enviar mensaje"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shareIntent)
            true
        } catch (_: Exception) {
            copyToClipboard(context, text)
            false
        }
    }
}
